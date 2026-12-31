package com.example.data

import androidx.compose.ui.graphics.Color

data class BhedSkinAnimal(
    val id: String,
    val name: String,
    val hindiName: String,
    val emoji: String,
    val basePower: Int,
    val badgeColor: Color
)

object BhedYudhCatalog {
    const val DRAW_COST_COINS = 40
    const val WIN_REWARD_COINS = 250

    // Exact 9 animals in exact order from user spec
    val allAnimals: List<BhedSkinAnimal> = listOf(
        BhedSkinAnimal("bhed", "Bhed", "भेड़", "", basePower = 12, badgeColor = Color(0xFF81C784)),
        BhedSkinAnimal("sher", "Sher", "शेर", "", basePower = 20, badgeColor = Color(0xFFFFB74D)),
        BhedSkinAnimal("bandar", "Bandar", "बंदर", "", basePower = 14, badgeColor = Color(0xFFA1887F)),
        BhedSkinAnimal("kutta", "Kutta", "कुत्ता", "", basePower = 15, badgeColor = Color(0xFF90CAF9)),
        BhedSkinAnimal("billi", "Billi", "बिल्ली", "", basePower = 13, badgeColor = Color(0xFFF48FB1)),
        BhedSkinAnimal("hathi", "Hathi", "हाथी", "", basePower = 24, badgeColor = Color(0xFFB0BEC5)),
        BhedSkinAnimal("bakri", "Bakri", "बकरी", "", basePower = 12, badgeColor = Color(0xFFDCE775)),
        BhedSkinAnimal("murga", "Murga", "मुर्गा", "", basePower = 11, badgeColor = Color(0xFFEF9A9A)),
        BhedSkinAnimal("suar", "Suar", "सुअर", "", basePower = 16, badgeColor = Color(0xFFF8BBD0))
    )

    // Left-side 5 lane spawn buttons in exact user order
    val laneButtons: List<BhedSkinAnimal> = allAnimals.take(5)

    val defaultUnlockedIds: Set<String> = setOf("bhed")

    fun findById(id: String): BhedSkinAnimal =
        allAnimals.find { it.id == id } ?: allAnimals.first()
}
