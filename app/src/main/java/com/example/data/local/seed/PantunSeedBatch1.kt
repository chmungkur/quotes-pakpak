package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch1 {
  private fun pantunNasihat(
    id: String,
    title: String,
    pakpak: String,
    indo: String,
    meaning: String,
    keywords: String,
    moods: List<MoodType> = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BUTUH_SEMANGAT),
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = SubCategory.PANTUN_NASIHAT,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = indo,
      meaningExplanation = meaning,
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      pantunNasihat(
        id = "pantun_nasihat_001",
        title = "Doa dan Berkat Tuhan (Mertangiang)",
        pakpak =
          "Merpola mi kuta liang,\nMerpolet mi lae mbulan.\nUlang lupa mertangiang,\nAsa dapet pasu-pasu Tuhan.",
        indo =
          "Menyadap nira ke Kuta Liang,\nMemasang jerat ke Lae Mbulan.\nJanganlah lupa berdoa kepada Yang Kuasa,\nAgar memperoleh berkat dari Tuhan.",
        meaning =
          "Mpama nasihat (peddah) dan doa (sodip) masyarakat Pakpak agar setiap usaha dan perjalanan hidup selalu diawali dengan doa kepada Tuhan.",
        keywords = "mertangiang, pasu-pasu, kuta liang, lae mbulan, sodip, peddah",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunNasihat(
        id = "pantun_nasihat_002",
        title = "Kesederhanaan dan Pengendalian Diri",
        pakpak =
          "Kabang mo nina sue-sue,\nSenggep i batang tobis.\nMangan unang mbue-mbue,\nNgeut nahan ndor habis.",
        indo =
          "Terbanglah burung sue-sue,\nHinggap di batang tebu.\nMakan janganlah berlebihan,\nIngat kelak cepat habis persediaan.",
        meaning =
          "Mpama tradisional Pakpak yang menasihati agar hidup sederhana, tahu batas kecukupan, dan tidak bersikap serakah.",
        keywords = "sederhana, tobis, pangan, hemat, peddah",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      pantunNasihat(
        id = "pantun_nasihat_003",
        title = "Bekerja Jujur dan Menjaga Amanah Adat",
        pakpak =
          "Cingkerru unang i poles,\nMengula mo dak ganan.\nMuna beru merutang oles,\nKula-kula merutang pangaan.",
        indo =
          "Janganlah berbuat curang dalam bekerja,\nBekerjalah dengan giat dan jujur di tempatnya.\nApabila pihak beru berkewajiban membawa oles,\nPihak kula-kula berkewajiban menjamu dengan pangan dan doa.",
        meaning =
          "Mpama adat yang memadukan nasihat kejujuran bekerja dengan keseimbangan tanggung jawab timbal balik antara pihak beru dan kula-kula.",
        keywords = "cingkerru, oles, beru, kula-kula, jujur, kerja",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunNasihat(
        id = "pantun_nasihat_004",
        title = "Memilih Jalan Persatuan",
        pakpak =
          "Ulang tulus dalan kirimbang,\nMella nggo lot dalan mersada,\nUlang tulus dalan lako sirang.",
        indo =
          "Jangan diteruskan jalan yang menyimpang,\nApabila sudah ada jalan untuk bersatu,\nJanganlah diteruskan jalan untuk berpisah.",
        meaning =
          "Seloka nasihat lisan Pakpak agar selalu memilih jalan kerukunan dan musyawarah dibandingkan perpecahan dalam keluarga maupun masyarakat.",
        keywords = "dalan mersada, persatuan, rukun, musyawarah, sirang",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunNasihat(
        id = "pantun_nasihat_005",
        title = "Semangat dan Adab Anak Perantau",
        pakpak =
          "Nodor dungo muna naing meranto,\nUnang ndong-dong kenah rajin asa dapet kepeng mbue.\nEnmo umpama nami kami pengranto,\nKasi pe kami i ranto tapi kami Pakpak si pande adat dekket pertamue.",
        indo =
          "Lekaslah bangun bila hendak merantau,\nJangan bermalas-malasan, rajinlah bekerja agar beroleh rezeki berlimpah.\nBeginilah umpama kami para perantau,\nMeskipun di tanah rantau, kami tetap orang Pakpak yang menjaga adat dan tata krama.",
        meaning =
          "Mpama perantau Pakpak yang menekankan etos kerja giat sekaligus menjaga kehormatan adat serta keramahan di mana pun berada.",
        keywords = "meranto, pengranto, adat, pertamue, rajin, semangat",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.TENANG_REFLEKTIF),
      ),
      pantunNasihat(
        id = "pantun_nasihat_006",
        title = "Doa Pengharapan Usaha dan Cita-Cita",
        pakpak =
          "Salak mi Penanggalen,\nLewaten ngo Kantor Bupati.\nSai soh mo karina angan-angan,\nKade sini suan, sai tekka mo menjadi.",
        indo =
          "Dari Salak menuju Penanggalen,\nMelewati halaman Kantor Bupati.\nSemoga tercapailah segala cita-cita dan angan-angan,\nApa pun yang ditanam dan diusahakan, semoga berhasil menjadi.",
        meaning =
          "Mpama pengharapan (sodip) dari wilayah Pakpak Bharat yang mendoakan keberhasilan kerja keras dan cita-cita masyarakat.",
        keywords = "salak, penanggalen, angan-angan, usaha, doa, sodip",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunNasihat(
        id = "pantun_nasihat_007",
        title = "Keselamatan Berangkat ke Ladang",
        pakpak =
          "Dua mo nina lubang ni sike,\nSada mo sibahen gerrit-gerriten.\nLaus pe ke mi ladang dike,\nSai ulang mo mbernit-berniten.",
        indo =
          "Dua jugalah lubang tangga sike,\nSatu menjadi pijakan untuk mendaki.\nPergi ke ladang mana pun engkau melangkah,\nSemoga dijauhkan dari kesusahan dan sakit.",
        meaning =
          "Mpama doa keselamatan dan pengharapan bagi sanak saudara yang bekerja di ladang maupun di tanah perantauan.",
        keywords = "lubang ni sike, ladang, doa keselamatan, sodip, kerja",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BUTUH_SEMANGAT),
      ),
      pantunNasihat(
        id = "pantun_nasihat_008",
        title = "Keselarasan dalam Bertanya dan Berunding",
        pakpak =
          "Mersora imbo i delleng,\nSipuludua singguk-guken.\nMbue pe kata sinterrem,\nKita sidua mende-mende mersiungkunen.",
        indo =
          "Bersahut-sahutan suara owa di perbukitan,\nBeriringan saling memberi tanda.\nMeskipun banyak perkataan orang di luar,\nKita berdua tetaplah berunding dan saling bertanya dengan baik.",
        meaning =
          "Mpama Pakpak yang mengajarkan pentingnya komunikasi terbuka, saling menghormati, dan musyawarah tenang tanpa terhasut kabar luar.",
        keywords = "mersora imbo, delleng, musyawarah, komunikasi, rukun",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
    )
}
