package com.example.data.model

enum class MainCategory(
  val code: String,
  val displayName: String,
  val description: String,
  val defaultSubCategoryCode: String,
) {
  QUOTES_PAKPAK(
    code = "QUOTES_PAKPAK",
    displayName = "Quotes Pakpak",
    description = "Ungkapan inspiratif, sapaan, perasaan, caption, dan kisah berbahasa Pakpak.",
    defaultSubCategoryCode = "BIJAK",
  ),
  UMPAMA_PAKPAK(
    code = "UMPAMA_PAKPAK",
    displayName = "Umpama Pakpak",
    description = "Umpama, perumpamaan, peribahasa, pepatah, dan filosofi adat tradisional Pakpak.",
    defaultSubCategoryCode = "UMPAMA_TRADISIONAL",
  ),
  PANTUN_PAKPAK(
    code = "PANTUN_PAKPAK",
    displayName = "Pantun Pakpak",
    description = "Pantun berima tradisional Pakpak Dairi berisi nasihat, adat, kasih, rindu kampung, dan canda.",
    defaultSubCategoryCode = "PANTUN_NASIHAT",
  );

  companion object {
    fun fromCode(code: String): MainCategory =
      entries.firstOrNull { it.code == code } ?: QUOTES_PAKPAK
  }
}

enum class SubCategory(
  val code: String,
  val mainCategory: MainCategory,
  val displayName: String,
  val orderIndex: Int,
) {
  // 15 Subkategori Quotes Pakpak
  CINTA_ROMANTIS("CINTA_ROMANTIS", MainCategory.QUOTES_PAKPAK, "Quotes Cinta dan Romantis", 1),
  MOTIVASI("MOTIVASI", MainCategory.QUOTES_PAKPAK, "Quotes Motivasi", 2),
  BIJAK("BIJAK", MainCategory.QUOTES_PAKPAK, "Quotes Bijak", 3),
  NASIHAT("NASIHAT", MainCategory.QUOTES_PAKPAK, "Quotes Nasihat", 4),
  KEHIDUPAN("KEHIDUPAN", MainCategory.QUOTES_PAKPAK, "Quotes Kehidupan", 5),
  PERSAHABATAN("PERSAHABATAN", MainCategory.QUOTES_PAKPAK, "Quotes Persahabatan", 6),
  KELUARGA("KELUARGA", MainCategory.QUOTES_PAKPAK, "Quotes Keluarga", 7),
  LUCU_HUMOR("LUCU_HUMOR", MainCategory.QUOTES_PAKPAK, "Quotes Lucu dan Humor", 8),
  SINDIRAN("SINDIRAN", MainCategory.QUOTES_PAKPAK, "Quotes Sindiran", 9),
  SEDIH_MENYENTUH("SEDIH_MENYENTUH", MainCategory.QUOTES_PAKPAK, "Quotes Sedih dan Menyentuh Hati", 10),
  CAPTION_PAKPAK("CAPTION_PAKPAK", MainCategory.QUOTES_PAKPAK, "Caption Pakpak", 11),
  KATA_KIASAN("KATA_KIASAN", MainCategory.QUOTES_PAKPAK, "Kata-Kata Kiasan Pakpak", 12),
  STORY_PAKPAK("STORY_PAKPAK", MainCategory.QUOTES_PAKPAK, "Story Pakpak", 13),
  RINDU_KAMPUNG("RINDU_KAMPUNG", MainCategory.QUOTES_PAKPAK, "Kerinduan Kampung Halaman", 14),
  SEMANGAT_PERJUANGAN("SEMANGAT_PERJUANGAN", MainCategory.QUOTES_PAKPAK, "Semangat dan Perjuangan", 15),

  // Subkategori khusus Umpama Pakpak (terpisah tegas dari Quotes & Pantun)
  UMPAMA_TRADISIONAL("UMPAMA_TRADISIONAL", MainCategory.UMPAMA_PAKPAK, "Umpama Tradisional Pakpak", 16),
  PERUMPAMAAN("PERUMPAMAAN", MainCategory.UMPAMA_PAKPAK, "Perumpamaan Pakpak", 17),
  PERIBAHASA_PEPATAH("PERIBAHASA_PEPATAH", MainCategory.UMPAMA_PAKPAK, "Peribahasa & Pepatah Pakpak", 18),
  UNGKAPAN_FILOSOFI("UNGKAPAN_FILOSOFI", MainCategory.UMPAMA_PAKPAK, "Ungkapan Filosofi & Adat", 19),

  // Subkategori khusus Pantun Pakpak
  PANTUN_NASIHAT("PANTUN_NASIHAT", MainCategory.PANTUN_PAKPAK, "Pantun Nasihat & Budi Pekerti", 20),
  PANTUN_ADAT("PANTUN_ADAT", MainCategory.PANTUN_PAKPAK, "Pantun Adat & Kekerabatan", 21),
  PANTUN_KASIH_RINDU("PANTUN_KASIH_RINDU", MainCategory.PANTUN_PAKPAK, "Pantun Kasih & Rindu Kuta", 22),
  PANTUN_CANDA("PANTUN_CANDA", MainCategory.PANTUN_PAKPAK, "Pantun Canda & Persahabatan", 23);

  companion object {
    fun byMainCategory(mainCategory: MainCategory): List<SubCategory> =
      entries.filter { it.mainCategory == mainCategory }.sortedBy { it.orderIndex }

    fun fromCode(code: String): SubCategory =
      entries.firstOrNull { it.code == code } ?: BIJAK
  }
}

enum class MoodType(
  val code: String,
  val displayName: String,
  val subtitle: String,
  val relatedSubCategories: Set<SubCategory>,
) {
  BAHAGIA_BERSYUKUR(
    code = "BAHAGIA",
    displayName = "Bahagia & Bersyukur",
    subtitle = "Senyum, doa keselamatan, dan rasa syukur",
    relatedSubCategories =
      setOf(
        SubCategory.CAPTION_PAKPAK,
        SubCategory.SEMANGAT_PERJUANGAN,
        SubCategory.PERSAHABATAN,
        SubCategory.PANTUN_ADAT,
        SubCategory.PANTUN_CANDA,
      ),
  ),
  BUTUH_SEMANGAT(
    code = "SEMANGAT",
    displayName = "Butuh Semangat",
    subtitle = "Etos kerja, ketekunan, dan daya juang",
    relatedSubCategories =
      setOf(
        SubCategory.SEMANGAT_PERJUANGAN,
        SubCategory.MOTIVASI,
        SubCategory.UMPAMA_TRADISIONAL,
        SubCategory.KATA_KIASAN,
        SubCategory.PANTUN_NASIHAT,
      ),
  ),
  SEDIH_RINDU(
    code = "RINDU",
    displayName = "Sedih & Rindu",
    subtitle = "Rindu kampung halaman (kuta) dan curahan hati",
    relatedSubCategories =
      setOf(
        SubCategory.SEDIH_MENYENTUH,
        SubCategory.RINDU_KAMPUNG,
        SubCategory.STORY_PAKPAK,
        SubCategory.PANTUN_KASIH_RINDU,
      ),
  ),
  TENANG_REFLEKTIF(
    code = "REFLEKTIF",
    displayName = "Tenang & Reflektif",
    subtitle = "Filosofi hidup, kebijaksanaan, dan budi pekerti",
    relatedSubCategories =
      setOf(
        SubCategory.BIJAK,
        SubCategory.NASIHAT,
        SubCategory.KEHIDUPAN,
        SubCategory.UNGKAPAN_FILOSOFI,
        SubCategory.PERIBAHASA_PEPATAH,
        SubCategory.PANTUN_NASIHAT,
        SubCategory.PANTUN_ADAT,
      ),
  ),
  KASIH_KELUARGA(
    code = "KELUARGA",
    displayName = "Kasih & Keluarga",
    subtitle = "Doa orang tua, kasih sayang, dan cinta tulus",
    relatedSubCategories =
      setOf(
        SubCategory.KELUARGA,
        SubCategory.CINTA_ROMANTIS,
        SubCategory.UMPAMA_TRADISIONAL,
        SubCategory.PANTUN_KASIH_RINDU,
        SubCategory.PANTUN_ADAT,
      ),
  ),
  HUMOR_TEGURAN(
    code = "TEGURAN",
    displayName = "Canda & Teguran Halus",
    subtitle = "Humor segar dan perumpamaan penyadar sikap",
    relatedSubCategories =
      setOf(
        SubCategory.LUCU_HUMOR,
        SubCategory.SINDIRAN,
        SubCategory.PERUMPAMAAN,
        SubCategory.PANTUN_CANDA,
      ),
  );

  companion object {
    fun fromCode(code: String): MoodType =
      entries.firstOrNull { it.code == code } ?: TENANG_REFLEKTIF
  }
}

enum class VerificationStatus(val code: String, val label: String) {
  TERVERIFIKASI("TERVERIFIKASI", "Terverifikasi"),
  BELUM_TERVERIFIKASI("BELUM_TERVERIFIKASI", "Belum Terverifikasi");

  companion object {
    fun fromCode(code: String): VerificationStatus =
      entries.firstOrNull { it.code == code } ?: BELUM_TERVERIFIKASI
  }
}

const val TARGET_PER_SUBCATEGORY = 200
