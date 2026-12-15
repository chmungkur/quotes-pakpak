package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch9 {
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
        id = "pantun_kasih_020",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Katikuru i Pangkah Kayu",
        pakpak =
          "Mrbuah ngo cngkerru,\nkatikuru i pangkah kayu.\nMemang tuhu kono mbrru,\nTapi Oda kap ngklleng ateku.",
        keywords = "cngkerru, katikuru, mbrru, ngklleng ateku, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_021",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Sintedoh Ngo Aku Bamu Turang",
        pakpak =
          "Udan cegen ari sohma mi cibon ari,\nBege bergohen ngo kuap.\nMula oda ko kidah cegen nai soh cibon ari,\nBege sintedoh ngo aku bamu turang.",
        keywords = "udan cegen, cibon ari, bergohen, sintedoh, turang, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_018",
        sub = SubCategory.PANTUN_CANDA,
        title = "Kutahan Merutang Asa Mergaya",
        pakpak =
          "Kaus kutang, kaus kebaya,\nkutahan merutang, asa mergaya.\n(Wagalll)",
        keywords = "kaus kebaya, merutang, mergaya, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_022",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Dalan Ki Ranting Dalanta Sirang",
        pakpak =
          "Ku dok dln mi juma,\nkeppe dalan ki ranting.\nKudok dalan ta jumpa,\nkepe dalan ta sirang.",
        keywords = "dln mi juma, ranting, jumpa, sirang, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_028",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Lot Masana Lot Tikkina",
        pakpak =
          "Putput jangkana, put-put jangkina...\nLot Masana, lot tikkina..",
        keywords = "putput jangkana, masa, tikki, nasihat, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_019",
        sub = SubCategory.PANTUN_CANDA,
        title = "Mertandang Tong Oda Ceda",
        pakpak =
          "Tokkok si ohor ohor,\nkempanjang babo genjela.\nRokk poda tertokor,\ntapi mertandang tong oda ceda....",
        keywords = "tokkok, genjela, rokk, mertandang, oda ceda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_023",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Knah Ko Ngo Saut Bangku",
        pakpak =
          "Jarum goni mo nina, jarum sipatu,\nmlla boi, knah ko ngo saut bangku.",
        keywords = "jarum goni, jarum sipatu, saut bangku, kasih, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_040",
        sub = SubCategory.PANTUN_ADAT,
        title = "Situatua Ngo Situhuna Guru",
        pakpak =
          "Bulung rintua mo nina mahan ginaru,\nmijuma mo nina mbah sabi-sabi.\nKene situatua ngo situhuna guru,\nnalako mengajar-ajari kami..",
        keywords = "bulung rintua, ginaru, sabi-sabi, situatua, guru, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_024",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Nidok Dalan Kituba",
        pakpak =
          "Nidok dalan kituba,\nkppe dalan ki kettang.\nKudok dalanta jumpa,\nkppe dalanta sirang.",
        keywords = "kituba, kettang, jumpa, sirang, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_041",
        sub = SubCategory.PANTUN_ADAT,
        title = "Ibereken Mo Banta Umur Geddang",
        pakpak =
          "Aceh Tapak Tuan Penanggalen soh mi Kuta Kerangan,\nmaseh mo ate Tuhan ibereken mo banta umur geddang asa soh bage siniangan-angan.",
        keywords = "tapak tuan, penanggalen, kuta kerangan, umur geddang, tuhan, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_020",
        sub = SubCategory.PANTUN_CANDA,
        title = "Pangan Ginaru Tambarna",
        pakpak =
          "Gendang arab gendang rebana,\nTerakap cituk nina kelana.\nSakit kade ngo kene pana,\nPangan ginaru tambarna.",
        keywords = "gendang arab, rebana, kelana, ginaru, tambarna, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_021",
        sub = SubCategory.PANTUN_CANDA,
        title = "Keppeken Kalak Bayo",
        pakpak =
          "Laus aku mi delleng,\nkuidah sada ranjo.\nKuidah kalak lengngang,\nkeppeken kalak bayo.",
        keywords = "delleng, ranjo, lengngang, kalak bayo, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_022",
        sub = SubCategory.PANTUN_CANDA,
        title = "Ku Pungkah Nola",
        pakpak =
          "Tangkeut, ki pangkah pola.\nMak ko nggeut, ku pungkah nola..",
        keywords = "tangkeut, pangkah pola, nggeut, pungkah nola, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_025",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Unang Ikataken Nipi",
        pakpak =
          "Kacing peniti,\ntakal na merlinang linang.\nUnang ikataken nipi,\nkennah ko permaen inang.",
        keywords = "kacing peniti, merlinang linang, nipi, permaen inang, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_026",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Tading Mo Aku i Kuta En",
        pakpak =
          "Ku babal pola turang,\nkutabah mi reben reben.\nKsa nai ko laus mrsikola le turang,\ntading mo aku i kuta en.",
        keywords = "pola, turang, mrsikola, kuta, rindu, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_023",
        sub = SubCategory.PANTUN_CANDA,
        title = "Makin Ndkah Makin Mbebbahna",
        pakpak =
          "Bkune mnangkih jring,\ni benna nai mipucukna.\nNcio keppe ikrut rnggicing,\nMakin ndkah makin mbebbahna.",
        keywords = "jring, pucukna, rnggicing, mbebbahna, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
    )
}
