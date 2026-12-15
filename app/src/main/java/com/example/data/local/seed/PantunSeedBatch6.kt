package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch6 {
  private fun pantunPakpakOnly(
    id: String,
    sub: SubCategory,
    title: String,
    pakpak: String,
    keywords: String,
    moods: List<MoodType>,
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = sub,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = "",
      meaningExplanation = "",
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      pantunPakpakOnly(
        id = "pantun_adat_018",
        sub = SubCategory.PANTUN_ADAT,
        title = "Randat Adat Si Tan Podi",
        pakpak =
          "Isuan pe Randat idi,\nasa lot buat buaten si tan podi ngi katena.\nIbahan pe adat idi,\nAsa lot ekut ekuten si tan podi ngi katena.",
        keywords = "randat, adat, ekut ekuten, tan podi, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_011",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Tadingken Gambar Man Permanohen",
        pakpak =
          "Males bulung ni page,\nsitabar man palkoh-palkohn.\nMla saut ngo ko sijahe,\ntadingken gambar man permanohen.",
        keywords = "bulung ni page, sijahe, gambar, permanohen, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_019",
        sub = SubCategory.PANTUN_ADAT,
        title = "Lolo Merdea Margana",
        pakpak =
          "Merbante mahan luah,\nAsa lot dalan kirana.\nKade ngo ndia merulah,\nMbue kita lolo merdea margana.",
        keywords = "merbante, luah, lolo, merdea margana, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_020",
        sub = SubCategory.PANTUN_ADAT,
        title = "Permanohen Adat Deket Marga",
        pakpak =
          "Pulung kita asa idoken kata,\nDengkohen rana asa kita mahangga.\nMpungta oda menadingken harta,\nPermanohenna Adat deket Marga.",
        keywords = "pulung, mpungta, adat, marga, rana, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_021",
        sub = SubCategory.PANTUN_ADAT,
        title = "Nggeluh i Kandung Adat",
        pakpak =
          "Laus mi lebbuh mengaleng randat,\nRandat perlebbuh si mahargana.\nKita nggeluh i kandung adat,\nAdat nggeluh kerna lot margana.",
        keywords = "lebbuh, randat, kandung adat, marga, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_022",
        sub = SubCategory.PANTUN_ADAT,
        title = "Teridah Deket Sipake Marganta",
        pakpak =
          "Pola i rebben i penangkih peraganta,\nMerketika lebben asa mbue pola peraganta.\nOda kita si rehen muna teridah marganta,\nOda kita kelehen muna sipake marganta.",
        keywords = "pola, peraganta, merketika, marga, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_023",
        sub = SubCategory.PANTUN_ADAT,
        title = "Kalak Pakpak Si Merdea Margana",
        pakpak =
          "Muna petelpak merbage-bage ranana,\nPerukur nggara tah kade kata sitokona.\nKalak Pakpak si Merdea Margana,\nBage anak mbara oda ndorok kijujung lupona.",
        keywords = "kalak pakpak, merdea margana, anak mbara, adat, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_024",
        sub = SubCategory.PANTUN_ADAT,
        title = "Maharga Kata ni Tendungta",
        pakpak =
          "Mbue riar uluk maharganta,\nMaharga ngo kata ni tendungta.\nUnang mbiar memake marganta,\nKarna pergeraha ngo empungta.",
        keywords = "maharga, tendungta, marga, empungta, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_025",
        sub = SubCategory.PANTUN_ADAT,
        title = "Sada Mo Kata Terberita Suku Pakpak",
        pakpak =
          "Bagimomo umpama deket rananta,\nCerita sinderang kita pedempak.\nSada mo kata sipake mo marganta,\nAsa terberita kita Suku Pakpak.",
        keywords = "umpama, pedempak, marga, suku pakpak, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_026",
        sub = SubCategory.PANTUN_ADAT,
        title = "Muat Ukur ni Beru",
        pakpak =
          "Page i rakut i tutupi nderu,\nJelma mpersah mangan oda lot rorohna.\nPande mo kita muat ukur ni beru,\nAsa beru ngkasah lako mere gegohna.",
        keywords = "page, beru, ukur ni beru, ngkasah, adat, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_027",
        sub = SubCategory.PANTUN_ADAT,
        title = "Nakan Adat Mi Kula-Kula",
        pakpak =
          "Genep mengula lotngo jambarna,\nMende i pengranaen burju mengula.\nMenet-menet ni kula-kula lotngo tambarna,\nEmbah Nakan Adat bereken mi kula-kula.",
        keywords = "jambar, kula-kula, nakan adat, mengula, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_028",
        sub = SubCategory.PANTUN_ADAT,
        title = "Menet-Menet ni Beru",
        pakpak =
          "Genep bidingduru lae ordi lot kamparna,\nMulai kan uruk soh mi lebuh kepar.\nMenet-menet ni beru oda lot tambarna,\nMenuruk-nuruk tarap teruh apar-apar.",
        keywords = "lae ordi, bidingduru, beru, apar-apar, adat, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_012",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Pedah Mpungta Pakpak Arnia",
        pakpak =
          "Enggo ndekah rebak kta karina,\nKarina kita sendalnen unang petelpak.\nBagimo pedah mpungta Pakpak arnia,\nBagima si merdalan i adat Pakpak.",
        keywords = "rebak, sendalnen, pedah, mpungta, adat pakpak, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_013",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Unang Lupa Marsodip Mi Tuhan",
        pakpak =
          "Dates delleng siraut,\niterruhna kuta tambahan.\nmella persah pe akapen si daging,\nunang lupa kita marsodip mi tuhan ta.",
        keywords = "delleng siraut, kuta tambahan, marsodip, tuhan, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_014",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Mbras Page Lambang Dukut",
        pakpak =
          "Mbras page, lambang dukut,\nMlla lot nggrah ate, ulang soh mi sukut.",
        keywords = "mbras page, lambang dukut, nggrah ate, sukut, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.HUMOR_TEGURAN),
      ),
    )
}
