package com.example.bookforest.data.model

enum class BookGenre(
    val displayName: String,
    val treeName: String,
    val defaultCoverColor: Long
) {
    ROMAN("Roman", "Meşe", 0xFF7E3535L),
    BILIM_KURGU("Bilim Kurgu", "Çam", 0xFFBC872BL),
    SIIR("Şiir", "Kiraz Çiçeği", 0xFF684785L),
    BIYOGRAFI("Biyografi", "Akçaağaç", 0xFFB85D3BL),
    SEYAHATNAME("Seyahatname", "Palmiye", 0xFF2E6B4EL),
    AKADEMIK("Akademik", "Selvi", 0xFF335C75L);

    companion object {
        fun fromName(name: String): BookGenre {
            return entries.firstOrNull { it.name == name } ?: ROMAN
        }
    }
}

enum class ReadingStatus(val displayName: String) {
    READING("Okuduklarım"),
    TO_READ("Okuyacaklarım"),
    FINISHED("Bitirdiklerim");

    companion object {
        fun fromName(name: String): ReadingStatus {
            return entries.firstOrNull { it.name == name } ?: READING
        }
    }
}

enum class ForestLevel(
    val levelNumber: Int,
    val title: String,
    val gridSize: Int,
    val nextLevelTarget: Int?
) {
    LEVEL_1(1, "Filiz Arayış", 3, 7),
    LEVEL_2(2, "Genç Orman", 5, 19),
    LEVEL_3(3, "Kadim Orman", 7, null);

    companion object {
        fun fromHealthyTreeCount(count: Int): ForestLevel {
            return when {
                count >= 19 -> LEVEL_3
                count >= 7 -> LEVEL_2
                else -> LEVEL_1
            }
        }
    }
}
