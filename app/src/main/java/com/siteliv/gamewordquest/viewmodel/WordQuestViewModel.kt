package com.siteliv.gamewordquest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.siteliv.gamewordquest.audio.SoundEngine
import com.siteliv.gamewordquest.data.GeminiHintService
import com.siteliv.gamewordquest.data.PreferencesRepository
import com.siteliv.gamewordquest.model.Difficulty
import com.siteliv.gamewordquest.model.GameUiState
import com.siteliv.gamewordquest.model.GameView
import com.siteliv.gamewordquest.model.PopupMessage
import com.siteliv.gamewordquest.model.PopupTone
import com.siteliv.gamewordquest.model.WordQuestData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WordQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    val soundEngine = SoundEngine(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var popupJob: Job? = null
    private var hintJob: Job? = null
    private var errorJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = prefsRepo.loadInitial()
            val levelData = WordQuestData.LEVELS.firstOrNull { it.id == saved.currentLevel }
                ?: WordQuestData.LEVELS[1]
            soundEngine.configure(
                musicEnabled = saved.musicEnabled,
                musicVolume = saved.musicVolume,
                hapticsEnabled = saved.hapticsEnabled
            )
            _uiState.update {
                it.copy(
                    currentLevel = levelData.id,
                    coins = saved.coins,
                    xp = saved.xp,
                    timer = levelData.baseTime,
                    musicEnabled = saved.musicEnabled,
                    musicVolume = saved.musicVolume,
                    hapticsEnabled = saved.hapticsEnabled,
                    view = if (!saved.seenStreakToday) GameView.DAILY_STREAK else GameView.MAIN
                )
            }
            if (!saved.seenStreakToday) {
                prefsRepo.markStreakSeen()
            }
        }
        startTimerLoop()
    }

    private fun startTimerLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.view == GameView.MAIN && state.timer > 0) {
                        state.copy(timer = (state.timer - 1).coerceAtLeast(0))
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun navigate(view: GameView) {
        soundEngine.playClick()
        _uiState.update { it.copy(view = view) }
    }

    fun updateActiveWord(word: String) {
        _uiState.update { it.copy(activeWord = word) }
    }

    fun playLetterTouch() {
        soundEngine.playClick()
    }

    fun onWordComplete(word: String) {
        val current = _uiState.value
        val levelData = current.currentLevelData
        _uiState.update { it.copy(activeWord = "") }

        if (word in levelData.words && word !in current.solvedWords) {
            val newSolved = current.solvedWords + word
            val newCombo = current.combo + 1
            val comboBonus = if (newCombo > 1) newCombo * 5 else 0
            val baseCoin = 10
            val newCoins = current.coins + baseCoin + comboBonus

            _uiState.update {
                it.copy(
                    solvedWords = newSolved,
                    coins = newCoins,
                    combo = newCombo
                )
            }
            persistProgress(newCoins, current.xp, current.currentLevel)
            soundEngine.playSuccess()

            if (newCombo > 1) {
                triggerPopup("🔥 COMBO x$newCombo! +${baseCoin + comboBonus} 🪙", PopupTone.COMBO)
            } else {
                triggerPopup("AWESOME! +$baseCoin 🪙", PopupTone.PRIMARY)
            }

            if (newSolved.size == levelData.words.size) {
                soundEngine.playVictory()
                viewModelScope.launch {
                    delay(800L)
                    _uiState.update { it.copy(view = GameView.VICTORY) }
                }
            }
        } else if (
            word.length >= 3 &&
            word !in current.foundBonusWords &&
            word !in levelData.words &&
            word !in current.solvedWords
        ) {
            val newCoins = current.coins + 25
            _uiState.update {
                it.copy(
                    foundBonusWords = it.foundBonusWords + word,
                    coins = newCoins,
                    combo = 0
                )
            }
            persistProgress(newCoins, current.xp, current.currentLevel)
            soundEngine.playSuccess()
            triggerPopup("💎 BONUS WORD: $word (+25 🪙)", PopupTone.BONUS)
        } else {
            soundEngine.playError()
            _uiState.update { it.copy(isError = true, combo = 0) }
            errorJob?.cancel()
            errorJob = viewModelScope.launch {
                delay(500L)
                _uiState.update { it.copy(isError = false) }
            }
        }
    }

    fun retryLevelTimer() {
        soundEngine.playClick()
        val baseTime = _uiState.value.currentLevelData.baseTime
        _uiState.update { it.copy(timer = baseTime) }
    }

    fun nextLevel() {
        soundEngine.playClick()
        val current = _uiState.value
        val levels = WordQuestData.LEVELS
        val currentIndex = levels.indexOfFirst { it.id == current.currentLevel }
        val nextLevelData = levels.getOrNull(currentIndex + 1) ?: levels.first()
        val rewardCoins = if (current.currentLevelData.difficulty == Difficulty.INSANE) 100 else 25
        val newCoins = current.coins + rewardCoins
        val newXp = current.xp + 150

        _uiState.update {
            it.copy(
                currentLevel = nextLevelData.id,
                solvedWords = emptyList(),
                foundBonusWords = emptyList(),
                activeWord = "",
                combo = 0,
                timer = nextLevelData.baseTime,
                coins = newCoins,
                xp = newXp,
                hintText = null,
                view = GameView.MAIN
            )
        }
        persistProgress(newCoins, newXp, nextLevelData.id)
    }

    fun selectDifficulty(difficulty: Difficulty) {
        soundEngine.playClick()
        val targetLevel = WordQuestData.LEVELS.firstOrNull { it.difficulty == difficulty }
            ?: WordQuestData.LEVELS.first()
        val current = _uiState.value
        _uiState.update {
            it.copy(
                currentLevel = targetLevel.id,
                solvedWords = emptyList(),
                foundBonusWords = emptyList(),
                activeWord = "",
                combo = 0,
                timer = targetLevel.baseTime,
                hintText = null,
                view = GameView.MAIN
            )
        }
        persistProgress(current.coins, current.xp, targetLevel.id)
    }

    fun requestHint() {
        soundEngine.playClick()
        val current = _uiState.value
        if (current.coins < 100 || current.isLoadingHint) return
        val levelData = current.currentLevelData
        val newCoins = current.coins - 100

        _uiState.update { it.copy(coins = newCoins, isLoadingHint = true) }
        persistProgress(newCoins, current.xp, current.currentLevel)

        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            val hint = GeminiHintService.getHint(
                letters = levelData.letters,
                solvedWords = current.solvedWords,
                targetWords = levelData.words
            )
            _uiState.update { it.copy(hintText = hint, isLoadingHint = false) }
            delay(5000L)
            _uiState.update { it.copy(hintText = null) }
        }
    }

    fun claimStreak() {
        soundEngine.playClick()
        val current = _uiState.value
        val newCoins = current.coins + 50
        _uiState.update {
            it.copy(
                coins = newCoins,
                view = GameView.MAIN
            )
        }
        persistProgress(newCoins, current.xp, current.currentLevel)
    }

    fun onSpinWin(amount: Int) {
        soundEngine.playSuccess()
        val current = _uiState.value
        val newCoins = current.coins + amount
        _uiState.update { it.copy(coins = newCoins) }
        persistProgress(newCoins, current.xp, current.currentLevel)
        viewModelScope.launch {
            delay(1000L)
            _uiState.update {
                if (it.view == GameView.DAILY_SPIN) it.copy(view = GameView.MAIN) else it
            }
        }
    }

    fun awardBragBonus() {
        soundEngine.playSuccess()
        val current = _uiState.value
        val newCoins = current.coins + 50
        _uiState.update { it.copy(coins = newCoins) }
        persistProgress(newCoins, current.xp, current.currentLevel)
    }

    fun toggleMusic() {
        val newState = !_uiState.value.musicEnabled
        _uiState.update { it.copy(musicEnabled = newState) }
        soundEngine.setMusicEnabled(newState)
        viewModelScope.launch { prefsRepo.setMusicEnabled(newState) }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(musicVolume = clamped) }
        soundEngine.setMusicVolume(clamped)
        viewModelScope.launch { prefsRepo.setMusicVolume(clamped) }
    }

    fun toggleHaptics() {
        val newState = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = newState) }
        soundEngine.setHapticsEnabled(newState)
        if (newState) soundEngine.vibrateTap(20L)
        viewModelScope.launch { prefsRepo.setHapticsEnabled(newState) }
    }

    private fun triggerPopup(text: String, tone: PopupTone) {
        popupJob?.cancel()
        val id = System.currentTimeMillis()
        _uiState.update { it.copy(popupMessage = PopupMessage(id, text, tone)) }
        popupJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { state ->
                if (state.popupMessage?.id == id) state.copy(popupMessage = null) else state
            }
        }
    }

    private fun persistProgress(coins: Int, xp: Int, level: Int) {
        viewModelScope.launch {
            prefsRepo.saveProgress(coins, xp, level)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
