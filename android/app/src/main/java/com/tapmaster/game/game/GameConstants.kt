package com.tapmaster.game.game

object GameConstants {
    const val GAME_DURATION_MS: Long = 30_000L
    const val URGENT_THRESHOLD_MS: Long = 5_000L

    const val PREFS_NAME: String = "tap_master_prefs_v1"
    const val KEY_MUTED: String = "muted"
    const val KEY_BEST_PREFIX: String = "best_"

    const val RIPPLE_DURATION_MS: Long = 340L
    const val HIT_RIPPLE_DURATION_MS: Long = 360L
    const val PARTICLE_DURATION_MS: Long = 380L
    const val FLOATING_SCORE_DURATION_MS: Long = 620L
    const val MISS_FLASH_DURATION_MS: Long = 220L
    const val TARGET_POP_IN_MS: Long = 170L

    val DIFFICULTY_ORDER: List<Difficulty> = listOf(
        Difficulty.EASY,
        Difficulty.CLASSIC,
        Difficulty.PRO,
    )

    val DIFFICULTY_CONFIGS: Map<Difficulty, DifficultyConfig> = mapOf(
        Difficulty.EASY to DifficultyConfig(
            id = Difficulty.EASY,
            label = "Easy",
            description = "Larger targets · 2.8s",
            baseSizeDp = 84f,
            minSizeDp = 70f,
            lifetimeMs = 2800L,
            bonusChance = 0.16f,
        ),
        Difficulty.CLASSIC to DifficultyConfig(
            id = Difficulty.CLASSIC,
            label = "Classic",
            description = "Balanced pace · 2.2s",
            baseSizeDp = 72f,
            minSizeDp = 58f,
            lifetimeMs = 2200L,
            bonusChance = 0.18f,
        ),
        Difficulty.PRO to DifficultyConfig(
            id = Difficulty.PRO,
            label = "Pro",
            description = "Fast & nimble · 1.5s",
            baseSizeDp = 60f,
            minSizeDp = 50f,
            lifetimeMs = 1550L,
            bonusChance = 0.22f,
        ),
    )

    val STANDARD_PALETTES: List<TargetPalette> = listOf(
        TargetPalette(
            id = "coral",
            outerHex = 0xFFFF5A36L,
            middleHex = 0xFFF8FAFCL,
            coreHex = 0xFFFF5A36L,
            ringHex = 0xFFFF8A70L,
            textHex = 0xFFFF5A36L,
        ),
        TargetPalette(
            id = "emerald",
            outerHex = 0xFF10B981L,
            middleHex = 0xFFF8FAFCL,
            coreHex = 0xFF059669L,
            ringHex = 0xFF6EE7B7L,
            textHex = 0xFF34D399L,
        ),
        TargetPalette(
            id = "sky",
            outerHex = 0xFF0EA5E9L,
            middleHex = 0xFFF8FAFCL,
            coreHex = 0xFF0284C7L,
            ringHex = 0xFF7DD3FCL,
            textHex = 0xFF38BDF8L,
        ),
        TargetPalette(
            id = "berry",
            outerHex = 0xFFEC4899L,
            middleHex = 0xFFF8FAFCL,
            coreHex = 0xFFDB2777L,
            ringHex = 0xFFF9A8D4L,
            textHex = 0xFFF472B6L,
        ),
    )

    val BONUS_PALETTE: TargetPalette = TargetPalette(
        id = "gold",
        outerHex = 0xFFF59E0BL,
        middleHex = 0xFFFFFBEBL,
        coreHex = 0xFFD97706L,
        ringHex = 0xFFFDE68AL,
        textHex = 0xFFFBBF24L,
    )

    const val PARTICLE_ALT_WHITE_HEX: Long = 0xFFF8FAFCL
    const val MISS_RIPPLE_COLOR_HEX: Long = 0xB3F87171L // rgba(248, 113, 113, 0.7)

    fun configFor(difficulty: Difficulty): DifficultyConfig =
        DIFFICULTY_CONFIGS[difficulty] ?: error("Missing DifficultyConfig for $difficulty")
}
