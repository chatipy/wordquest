package com.siteliv.gamewordquest.model

import androidx.compose.ui.graphics.Color
import com.siteliv.gamewordquest.ui.theme.AmberAccent
import com.siteliv.gamewordquest.ui.theme.EmeraldAccent
import com.siteliv.gamewordquest.ui.theme.OrangeAccent
import com.siteliv.gamewordquest.ui.theme.RoseAccent

enum class GameView {
    MAIN,
    LEADERBOARD,
    DAILY_SPIN,
    VICTORY,
    DAILY_STREAK,
    DIFFICULTY_SELECT,
    SETTINGS
}

enum class Difficulty(
    val displayLabel: String,
    val description: String,
    val accentColor: Color
) {
    EASY("Easy", "3 Letters • 60s Timer", EmeraldAccent),
    MEDIUM("Medium", "5 Letters • 45s Timer", AmberAccent),
    HARD("Hard", "6 Letters • 30s Timer", OrangeAccent),
    INSANE("Insane", "7 Letters • 20s Timer", RoseAccent)
}

data class Player(
    val id: String,
    val name: String,
    val rank: Int,
    val points: Int,
    val level: Int,
    val avatar: String,
    val country: String,
    val league: String
)

data class LevelData(
    val id: Int,
    val difficulty: Difficulty,
    val letters: List<String>,
    val words: List<String>,
    val baseTime: Int
)

enum class PopupTone {
    PRIMARY,
    COMBO,
    BONUS
}

data class PopupMessage(
    val id: Long,
    val text: String,
    val tone: PopupTone
)

data class GameUiState(
    val view: GameView = GameView.MAIN,
    val currentLevel: Int = 42,
    val coins: Int = 1250,
    val xp: Int = 1850,
    val solvedWords: List<String> = emptyList(),
    val foundBonusWords: List<String> = emptyList(),
    val activeWord: String = "",
    val timer: Int = 45,
    val isError: Boolean = false,
    val combo: Int = 0,
    val popupMessage: PopupMessage? = null,
    val hintText: String? = null,
    val isLoadingHint: Boolean = false,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.3f,
    val hapticsEnabled: Boolean = true,
    val currentStreakDay: Int = 3
) {
    val currentLevelData: LevelData
        get() = WordQuestData.LEVELS.firstOrNull { it.id == currentLevel } ?: WordQuestData.LEVELS.first()

    val victoryCoinsEarned: Int
        get() = when (currentLevelData.difficulty) {
            Difficulty.INSANE -> 150
            Difficulty.HARD -> 75
            else -> 25
        }
}

object WordQuestData {
    val LEVELS: List<LevelData> = listOf(
        LevelData(
            id = 1,
            difficulty = Difficulty.EASY,
            letters = listOf("C", "A", "T"),
            words = listOf("CAT", "ACT"),
            baseTime = 60
        ),
        LevelData(
            id = 42,
            difficulty = Difficulty.MEDIUM,
            letters = listOf("S", "T", "A", "R", "E"),
            words = listOf("STAR", "STARE", "RATE", "TEAR", "ART", "EAT", "SEA"),
            baseTime = 45
        ),
        LevelData(
            id = 43,
            difficulty = Difficulty.HARD,
            letters = listOf("F", "O", "R", "E", "S", "T"),
            words = listOf("FOREST", "FORTE", "STORE", "TREE", "FREE", "SOFT", "REST"),
            baseTime = 30
        ),
        LevelData(
            id = 44,
            difficulty = Difficulty.INSANE,
            letters = listOf("P", "L", "A", "N", "E", "T", "S"),
            words = listOf(
                "PLANETS", "PLANET", "PLANES", "PLANS", "PLANE",
                "PLATE", "PANTS", "PANEL", "LEAST", "STALE"
            ),
            baseTime = 20
        )
    )

    val LEADERBOARD: List<Player> = listOf(
        Player("1", "Alex_Zen", 1, 52100, 95, "https://picsum.photos/seed/p1/100/100", "🇺🇸", "Grandmaster"),
        Player("2", "MarcusV", 2, 48290, 92, "https://picsum.photos/seed/p2/100/100", "🇧🇷", "Elite"),
        Player("3", "Elena_Q", 3, 45920, 90, "https://picsum.photos/seed/p3/100/100", "🇷🇺", "Elite"),
        Player("4", "Hiroshi.K", 4, 42800, 88, "https://picsum.photos/seed/p4/100/100", "🇯🇵", "Pro"),
        Player("5", "Dev_Sarah", 5, 41250, 85, "https://picsum.photos/seed/p5/100/100", "🇬🇧", "Pro")
    )
}
