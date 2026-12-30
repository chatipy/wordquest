# WordQuest

A native Android word-connect puzzle game built with Kotlin and Jetpack Compose, featuring a neon-dark aesthetic, drag-and-tap letter wheel, combo multipliers, timed challenges, daily spin, 7-day streak rewards, leaderboard, synthesized audio, haptic feedback, and optional Gemini AI hints.

## Features

- **Interactive Letter Wheel**: Drag across letters with neon connecting trails (including backtracking) or tap letters to build words, plus Shuffle, Clear, and Submit controls.
- **Word Grid & Combos**: Real-time active letter preview, solved tile animations, bonus word coin rewards, and combo streak multipliers.
- **4 Challenge Difficulties**: Easy (3 letters, 60s), Medium (5 letters, 45s), Hard (6 letters, 30s), and Insane (7 letters, 20s).
- **Daily Rewards & Leaderboard**: Interactive 8-slice Daily Spin wheel, 7-Day Streak rewards, and Global/Country leaderboard.
- **Victory & Sharing**: Animated 3-star victory screen with coin/XP count-up and native Android Share Sheet support.
- **Audio, Haptics & Persistence**: Synthesized sound effects and ambient music with volume control, haptic feedback toggle, and DataStore progress saving.
- **AI Hints**: Optional Gemini API hints configured via the AI Studio Secrets panel (`GEMINI_API_KEY` in `.env.example`), with an automatic built-in clue fallback when offline or unconfigured.
