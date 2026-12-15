package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch3 {
  private fun pantunKasihRindu(
    id: String,
    title: String,
    pakpak: String,
    indo: String,
    meaning: String,
    keywords: String,
    moods: List<MoodType> = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = SubCategory.PANTUN_KASIH_RINDU,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = indo,
      meaningExplanation = meaning,
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      pantunKasihRindu(
        id = "pantun_kasih_001",
        title = "Hati Tetap Tertuju Kepadamu",
        pakpak =
          "Bulung ni langge-langge,\nKuidah kayu merbanggu.\nKunu turang i Sukarame,\nTapi ukurku tong ngo bamu.",
        indo =
          "Daun keladi langge-langge,\nKulihat pohon kayu berbanggu.\nMeskipun engkau berada di Sukarame,\nNamun hatiku tetap tertuju kepadamu.",
        meaning =
          "Mpama Kipeselloh Hati Daberu (pantun kasih tradisional Pakpak) yang menegaskan ketetapan hati meski terpisah jarak kampung.",
        keywords = "bulung ni langge, turang, sukarame, kasih, setia",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.SEDIH_RINDU),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_002",
        title = "Pertautan Hati dalam Jabat Tangan",
        pakpak =
          "Lambas bulung ni sukat,\nPuluk i tengah ni karangen.\nTung sempit pe nasakat,\nEnggo dosken surdukmo tangan mersijalangen.",
        indo =
          "Lebar daun keladi sukat,\nTumbuh rimbun di tengah hutan.\nSempit pun jalan yang ditempuh,\nSudah bagaikan berjabat tangan erat tanda pertautan hati.",
        meaning =
          "Mpama Kipeselloh tentang kedekatan batin dan kesungguhan menjalin silaturahmi serta kasih yang tulus.",
        keywords = "bulung ni sukat, mersijalangen, kasih, kipeselloh",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_003",
        title = "Jangan Menangis Menanti Kepulangan",
        pakpak =
          "Gatap ku si males-males,\nKu cucukken i lubang mben-ben.\nUlang ko dak tangis,\nTang roh deng aku baremben.",
        indo =
          "Sirih kupetik perlahan-lahan,\nKusisipkan rapi di celah anyaman.\nJanganlah engkau terus menangis,\nPasti kelak aku datang kembali menemuimu.",
        meaning =
          "Mpama penyejuk hati dalam tradisi berbalas pantun Pakpak untuk menghibur kekasih atau kerabat yang sedang bersedih menanti.",
        keywords = "gatap, ulang tangis, rindu, janji pulang, kasih",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_004",
        title = "Ingatan yang Tak Pernah Pudar",
        pakpak =
          "Ndaoh pe kutadingken kutangku,\nAlai sai tong ngo kuenget katangki.\nNdaoh pe kutadingken ko turang katemu,\nAlai sai tong ngo bamu rokangki.",
        indo =
          "Jauh pun kutinggalkan kampung halamanku,\nNamun selalu kuingat tutur kata dan janji itu.\nJauh pun diriku terpisah darimu wahai turang,\nTetapi hatiku tetap setia tertuju padamu.",
        meaning =
          "Mpama kesetiaan perantau yang tetap memegang janji kasih dan ingatan terhadap orang tercinta di Tanah Pakpak.",
        keywords = "ndaoh, turang, kuta, setia, rindu",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_005",
        title = "Rindu Ayah dari Hutan Kemenyan (Odong-Odong)",
        pakpak =
          "Otang kabang-kabang mi urang julu ko lebbe manuk-manuk,\nPesoh mo giam teddoh ni ate mendahi si buyung.\nI tengah rambah en ngo bapana merkemenjen,\nGiam burju-burju ia sikkola barang mi juma mendengani inangna.",
        indo =
          "Terbanglah terlebih dahulu ke daerah hulu wahai burung,\nSampaikanlah rasa rindu hati ini kepada anak tercinta.\nDi tengah belantara hutan inilah ayahnya menyadap kemenyan,\nSemoga ia tekun bersekolah serta membantu ibunya ke ladang.",
        meaning =
          "Petikan sastra lisan Odong-odong (ende-ende perkemenjen) yang melukiskan kerinduan dan doa seorang ayah kepada anak serta istrinya dari tengah hutan kemenyan.",
        keywords = "odong-odong, merkemenjen, teddoh, si buyung, rindu keluarga",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_006",
        title = "Malam Sunyi Terkenang Turang",
        pakpak =
          "Berngin en mak terpeddem matangku,\nMernenget ko sambing turang.\nKade ngo ndia dalan ngkelleng atemu,\nTaba aku le turang.",
        indo =
          "Malam ini tidak dapat terpejam mataku,\nHanya teringat kepadamu seorang wahai turang.\nApakah gerangan jalan kasih sayang di hatimu,\nKepada diriku ini wahai kekasih.",
        meaning =
          "Bait syair kerinduan dalam sastra lisan Pakpak tentang kegelisahan hati yang menantikan ketulusan kasih.",
        keywords = "berngin, turang, ngkelleng ate, rindu, kasih",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_007",
        title = "Hati Gembira Menuju Prongil dan Lae Mbilulu",
        pakpak =
          "Mella laus kita mi Prongil Julu,\nLausenta mo Namo Rambe.\nMella laus kita mi Sampuren Lae Mbilulu,\nPasti ngo kita merlolo ate.",
        indo =
          "Apabila kita pergi ke Prongil Julu,\nMenuju jugalah kita ke Namo Rambe.\nApabila kita berkunjung ke Air Terjun Lae Mbilulu,\nPastilah hati kita dipenuhi rasa gembira.",
        meaning =
          "Mpama sukacita yang mengangkat keindahan alam Prongil Julu dan Air Terjun Lae Mbilulu sebagai tempat merajut kebersamaan.",
        keywords = "prongil julu, namo rambe, lae mbilulu, merlolo ate, kampung",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.SEDIH_RINDU),
      ),
      pantunKasihRindu(
        id = "pantun_kasih_008",
        title = "Senandung Kasih Orang Tua (Ndeppur Angin)",
        pakpak =
          "Ndeppur angin i delleng, kettang rame-rame,\nNdor mo dagingmu mbellen, ulang kade-kaden.\nNdeppur angin i delleng, kettang sirakut pantar,\nNdor mo dagingmu mbellen, ulang si megar-megar.",
        indo =
          "Berhembus angin sepoi-sepoi di pegunungan dengan sejuknya,\nLekaslah tumbuh besar ragamu dan jangan bersedih.\nBerhembus angin pegunungan menyapa lantai rumah,\nLekaslah besar dan sehat tubuhmu tanpa kurang suatu apa.",
        meaning =
          "Syair tradisional menimang anak (Ndeppur Angin i Delleng) yang sarat doa kasih sayang dan harapan kesehatan dari orang tua Pakpak.",
        keywords = "ndeppur angin, delleng, anak, kasih orang tua, doa",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
    )
}
