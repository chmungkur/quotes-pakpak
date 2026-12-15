package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch8 {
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
        id = "pantun_canda_009",
        sub = SubCategory.PANTUN_CANDA,
        title = "Kabang Mo Renggisa",
        pakpak =
          "Kabang mo renggisa,\nseggep i nggala page.\nKi pangan ngo kssa kami mbisa,\npemere poda kade.",
        keywords = "renggisa, nggala page, pangan, pemere, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_014",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Randat Rundut Kttang Mertali Tali",
        pakpak =
          "Randat rundut,\nkttang mertali tali.\nRarat ukur,\noda kinan mencari.",
        keywords = "randat rundut, kttang, rarat ukur, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_024",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Asa Ndor Ko Mersikkola",
        pakpak =
          "Ndpur angin i delleng,\nmogor ogor pucuk ni pola.\nNdor mo daging mu mbellen,\nasa ndor ko mersikkola.",
        keywords = "ndpur angin, delleng, pucuk ni pola, mersikkola, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_010",
        sub = SubCategory.PANTUN_CANDA,
        title = "Kata i Pekata-Kata",
        pakpak =
          "Pangkah i pepangkah-pangkah,\ni palkoh i palui,\nkata i pekata-kata,\nenggo pe ibettoh tong i cilalui.",
        keywords = "pangkah, palkoh, kata, cilalui, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_011",
        sub = SubCategory.PANTUN_CANDA,
        title = "Sibande Mi Perbuluhen",
        pakpak =
          "Sibande mi Perbuluhen rambana medori-dori,\nApi rarat soh mi onan Traju.\nSipande ngo aku nemuken tambah ma janah maholi,\ntapi lalap oda kinaen simerbaju.\n(Nah,..kaltu? kadenan deng ndia kurang ti?)",
        keywords = "sibande, perbuluhen, traju, maholi, simerbaju, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_015",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Kabang Leang-Leang",
        pakpak =
          "Kabang leang-leang,\nseggep i bas tanggiang.\nLaus aku meang-eang,\nnggrah ate inang..",
        keywords = "leang-leang, tanggiang, inang, nggrah ate, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_012",
        sub = SubCategory.PANTUN_CANDA,
        title = "Mertandang Mi Jambu",
        pakpak =
          "Mertandang nina mi jambu,\nmerembah kreta sogun.\nTah pe oda mberru,\nkenah ko ngo siukat nakan.",
        keywords = "mertandang, jambu, kreta sogun, siukat nakan, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_016",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Sada Ko Ngo Nomor Satuna",
        pakpak =
          "Cike-cike mbue batuna,\nlada sere tambah gula batu na.\nIse pe oda lot guna na,\nsada ko ngo nomor satuna.",
        keywords = "cike-cike, lada sere, gula batu, nomor satuna, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_025",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Beru Pradat Menuturi Dukak",
        pakpak =
          "Naniulango asa dapet,\nnibaen gabe jadi.\nNajolo ncapet,\nunangma soh bagendari.\nNi taki2 beru pradat,\nasa dukakpe kaduan boi menuturi.",
        keywords = "naniulango, beru pradat, dukak, menuturi, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_026",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Mi Juma Ndor Berangkat",
        pakpak =
          "Hangke inang ni jengkat,\nKasah Inang Ni Nduma.\nMi juma ndor berangkat,\nasa imo dalan ta beak karina.",
        keywords = "jengkat, nduma, juma, beak karina, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_038",
        sub = SubCategory.PANTUN_ADAT,
        title = "Roh Mo Kita Mertukar Umpama",
        pakpak =
          "Laus memuat karsap,\nlako roroh mardang ijuma.\nMlla ntedoh ukurta gennep,\nrohmo kita mrtukar umpama.",
        keywords = "karsap, mardang, juma, tedoh ukur, umpama, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_013",
        sub = SubCategory.PANTUN_CANDA,
        title = "Pema Mo Aku i Jembaten",
        pakpak =
          "Mangan roroh bulung gadong,\ndengan na cina blacan.\nNan roh aq cibon,\npema mo aku i jembaten.",
        keywords = "bulung gadong, blacan, cibon, jembaten, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_017",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Sirang Nola Sikelleng Ate",
        pakpak =
          "Ndates sidlleng raja,\nItruhna si lae langge.\nKumrna knincor bapa..\nSirang nola sikelleng ate.",
        keywords = "delleng raja, lae langge, knincor bapa, sikelleng ate, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_039",
        sub = SubCategory.PANTUN_ADAT,
        title = "Asa Ndekkah Mo Kita Karina Nggelluh",
        pakpak =
          "Tuppak simervara,\nperkelangenna mo nambunga buluh.\nMenumpak Tuhan Debata,\nasa ndekkah mo kita karina nggelluh.",
        keywords = "tuppak simervara, nambunga buluh, tuhan debata, nggelluh, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_027",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Dua Lubang ni Sige Kenan Kininduma",
        pakpak =
          "Dua lubang ni sige,\nsada mahan gerit-gerriten,\nsada nai ulang cuba-cuba.\nTah soh pe ke mi ladang dike,\nUlang mo mbernit-mberniten,\nNinganna kenan kininduma.",
        keywords = "lubang ni sige, ladang, mbernit, kininduma, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_018",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Kudok Dalan Ta Jumpa Kepe Dalanta Sirang",
        pakpak =
          "Kudok dalan mi juma,\nkepe dalan kiseban.\nKudok dalan ta jumpa,\nkepe dalanta sirang.",
        keywords = "juma, kiseban, jumpa, sirang, rindu, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_014",
        sub = SubCategory.PANTUN_CANDA,
        title = "Menter Ma Mo Iembah Kalak",
        pakpak =
          "Salu pola mbahen mi boanG,\nmi santar merembah salaK.\nModal deng poda suang,\nmenter ma mo iembah kalaK.",
        keywords = "boang, santar, salak, modal, iembah kalak, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_019",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Kennah Ko Ngo Man Permaen Inang",
        pakpak =
          "Kancingku kancing peniti,\nku kancingken merlinang-linang.\nEnggo i kataken nipi,\nkennah ko ngo nina man permaen inang.",
        keywords = "kancing peniti, nipi, permaen, inang, kasih, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_015",
        sub = SubCategory.PANTUN_CANDA,
        title = "Tuhu Ngo Si Mberru",
        pakpak =
          "Buah buah cingkerru,\nBuah na mahan bura bura.\nTuhu ngo si mberru,\nSalah na ko nggo tua-tua.",
        keywords = "cingkerru, bura bura, mberru, tua-tua, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_016",
        sub = SubCategory.PANTUN_CANDA,
        title = "Tuhu Mberu Janah Bagak Ko Impal",
        pakpak =
          "Tutun ibabo nderu lako baingen ibabo kembal,\nKayu ara itabah janah ilapui.\nTuhu mberu janah bagak ko impal,\nTapi kasa oda ise kiakkui?",
        keywords = "nderu, kembal, kayu ara, impal, bagak, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_017",
        sub = SubCategory.PANTUN_CANDA,
        title = "Lot Deng Bru Sitakar",
        pakpak =
          "Man kade mnutu-nutu,\nlot deng ngo beras si takkar.\nMankade bru brutu,\nlot deng bru sitakar.",
        keywords = "beras, takkar, bru brutu, bru sitakar, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
    )
}
