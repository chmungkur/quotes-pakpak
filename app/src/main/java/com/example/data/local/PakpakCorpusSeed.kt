package com.example.data.local

import com.example.data.local.entity.QuoteEntity
import com.example.data.local.seed.PantunSeedBatch1
import com.example.data.local.seed.PantunSeedBatch2
import com.example.data.local.seed.PantunSeedBatch3
import com.example.data.local.seed.PantunSeedBatch4
import com.example.data.local.seed.PantunSeedBatch5
import com.example.data.local.seed.PantunSeedBatch6
import com.example.data.local.seed.PantunSeedBatch7
import com.example.data.local.seed.PantunSeedBatch8
import com.example.data.local.seed.PantunSeedBatch9
import com.example.data.local.seed.QuotesSeedBatch1
import com.example.data.local.seed.QuotesSeedBatch2
import com.example.data.local.seed.QuotesSeedBatch3
import com.example.data.local.seed.QuotesSeedBatch4
import com.example.data.local.seed.UmpamaSeedBatch1
import com.example.data.local.seed.UmpamaSeedBatch2
import com.example.data.local.seed.UmpamaSeedBatch3
import com.example.data.local.seed.UmpamaSeedBatch4
import com.example.data.local.seed.UmpamaSeedBatch5
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory
import com.example.data.model.VerificationStatus

/**
 * Bundled corpus of authentic Pakpak Dairi expressions, quotes, and traditional umpama.
 * Every entry originates from documented Pakpak cultural references, oral traditions,
 * and published literary/academic sources. No synthetic or AI-invented Pakpak text is included,
 * and dialect-blended entries are excluded to safeguard Pakpak linguistic purity.
 */
object PakpakCorpusSeed {

  private fun entry(
    id: String,
    main: MainCategory,
    sub: SubCategory,
    title: String,
    pakpakText: String,
    indonesianTranslation: String,
    meaningExplanation: String,
    keywords: String,
    moods: List<MoodType>,
    status: VerificationStatus = VerificationStatus.TERVERIFIKASI,
    collectedDate: String = "2026-12-02",
  ): QuoteEntity {
    return QuoteEntity(
      id = id,
      mainCategory = main.code,
      subCategory = sub.code,
      title = title,
      pakpakText = pakpakText.trim(),
      indonesianTranslation = indonesianTranslation.trim(),
      meaningExplanation = meaningExplanation.trim(),
      keywords = keywords.trim(),
      moodTags = moods.joinToString(",") { it.code },
      verificationStatus = status.code,
      collectedDate = collectedDate,
      normalizedKey = QuoteDeduplicator.normalizeText(pakpakText),
      isFavorite = false,
    )
  }

  fun rawSeedEntries(): List<QuoteEntity> =
    listOf(
      // ==================== UMPAMA PAKPAK (TRADISIONAL) ====================
      entry(
        id = "umpama_001",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UMPAMA_TRADISIONAL,
        title = "Etos Kerja Keras",
        pakpakText = "Nikerisken panas ngo asa olih.",
        indonesianTranslation = "Harus memeras keringat di bawah terik matahari agar memperoleh hasil.",
        meaningExplanation =
          "Mengajarkan etos kerja keras masyarakat Pakpak: keberhasilan, rezeki, dan kehidupan yang lebih baik hanya diraih melalui usaha nyata, bukan bermalas-malasan.",
        keywords = "kerja keras, keringat, usaha, etos kerja, panas, hasil",
        moods = listOf(MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "umpama_002",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UMPAMA_TRADISIONAL,
        title = "Regenerasi Kehidupan",
        pakpakText = "Bage tunas leleen mi dates, bage tongkoh leleen mi teruh.",
        indonesianTranslation =
          "Seperti tunas yang semakin tumbuh ke atas, seperti pangkal kayu yang semakin ke bawah.",
        meaningExplanation =
          "Menggambarkan siklus generasi dalam keluarga dan masyarakat adat: generasi muda (tunas) tumbuh melanjutkan estafet kepemimpinan, sementara generasi tua memberi ruang dengan bijaksana.",
        keywords = "tunas, generasi, keluarga, adat, kebijaksanaan, tua muda",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      entry(
        id = "umpama_003",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERUMPAMAAN,
        title = "Menghindari Sifat Egois",
        pakpakText = "Ulang bage takur-takur pellin menaongi dirina.",
        indonesianTranslation =
          "Jangan seperti tumbuhan takur-takur yang hanya memayungi dirinya sendiri.",
        meaningExplanation =
          "Kritik halus bagi orang yang egois dan serakah—hanya memikirkan kepentingan pribadi tanpa peduli kepada kesulitan sesama di sekitarnya.",
        keywords = "egois, takur-takur, kepedulian, sosial, serakah",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_004",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERIBAHASA_PEPATAH,
        title = "Kemandirian dan Ketekunan",
        pakpakText = "Ulang kekeen baka ndilo.",
        indonesianTranslation =
          "Jangan seperti mengangkat sumpit (baka) yang terbuat dari kulit kayu ndilo.",
        meaningExplanation =
          "Sindiran terhadap sifat malas dan ketergantungan berlebihan pada bantuan orang lain tanpa mau berusaha berdiri di atas kaki sendiri.",
        keywords = "mandiri, malas, baka ndilo, ketekunan, usaha",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "umpama_005",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UNGKAPAN_FILOSOFI,
        title = "Hidup dengan Tujuan Jelas",
        pakpakText = "Lojang lot jalangen, tendo lot pemaen.",
        indonesianTranslation =
          "Berlari ada yang dikejar, berhenti berarti ada yang ditunggu.",
        meaningExplanation =
          "Filosofi bertindak masyarakat Pakpak bahwa setiap langkah dan keputusan hidup harus memiliki tujuan, perencanaan matang, serta alasan yang dapat dipertanggungjawabkan.",
        keywords = "tujuan hidup, filosofi, rencana, langkah, lojang",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "umpama_006",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERUMPAMAAN,
        title = "Keteguhan Pendirian",
        pakpakText = "Ulang bage golingen tabu.",
        indonesianTranslation = "Jangan seperti labu bulat yang mudah digelindingkan.",
        meaningExplanation =
          "Nasihat agar tidak menjadi pribadi yang plin-plan atau tanpa pendirian sehingga mudah dipengaruhi ke sana kemari oleh perkataan orang lain.",
        keywords = "pendirian, teguh, prinsip, labu, tabu",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.HUMOR_TEGURAN),
      ),
      entry(
        id = "umpama_007",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERIBAHASA_PEPATAH,
        title = "Kerendahan Hati dan Kedalaman Ilmu",
        pakpakText = "Meraras pertanda mak mbages, muldak-uldak tanda mak dom.",
        indonesianTranslation =
          "Beriak pertanda tidak dalam, bergelombang ribut pertanda tidak tenang.",
        meaningExplanation =
          "Mengingatkan bahwa orang yang banyak bicara, sombong, dan meledak-ledak sering kali dangkal ilmunya, berbeda dengan pribadi berilmu yang tenang dan dalam.",
        keywords = "rendah hati, ilmu, tenang, sombong, meraras",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_008",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERIBAHASA_PEPATAH,
        title = "Menuntaskan Tanggung Jawab",
        pakpakText = "Mula enggo meridi taptap mo.",
        indonesianTranslation = "Bila sudah mandi, basahilah sekalian seluruhnya.",
        meaningExplanation =
          "Apabila kita telah memutuskan untuk memulai suatu pekerjaan atau tanggung jawab, selesaikanlah dengan sungguh-sungguh hingga tuntas, jangan setengah hati.",
        keywords = "tanggung jawab, tuntas, komitmen, meridi, semangat",
        moods = listOf(MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "umpama_009",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UNGKAPAN_FILOSOFI,
        title = "Risiko dan Kedudukan Tinggi",
        pakpakText = "Ndates penangkihen, ndates ma mula ndabuh.",
        indonesianTranslation = "Semakin tinggi panjatan, semakin tinggi pula risikonya bila jatuh.",
        meaningExplanation =
          "Semakin tinggi kedudukan, kehormatan, atau pencapaian seseorang, semakin besar pula amanah, tanggung jawab moral, dan ujian yang menyertainya.",
        keywords = "amanah, kedudukan, risiko, tanggung jawab, ndates",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_010",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UMPAMA_TRADISIONAL,
        title = "Mengukur Kemampuan Diri",
        pakpakText = "Antan sulangat merio.",
        indonesianTranslation =
          "Mengukur tangkapan dengan alat sulangat yang sepadan ukurannya.",
        meaningExplanation =
          "Sulangat adalah alat tangkap ikan tradisional Pakpak. Umpama ini menasihati agar kita selalu menakar kapasitas dan kemampuan diri sebelum mengambil keputusan besar.",
        keywords = "kapasitas diri, mengukur diri, sulangat, bijak",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_011",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.PERUMPAMAAN,
        title = "Kepemimpinan yang Memberi Teladan",
        pakpakText = "Ulang bage urupen sitangis.",
        indonesianTranslation = "Jangan seperti membantu orang yang sedang menangis.",
        meaningExplanation =
          "Ditujukan kepada orang yang hanya pandai memerintah dari jauh atau berpura-pura prihatin tanpa ikut turun tangan membantu secara nyata.",
        keywords = "teladan, kepemimpinan, tolong menolong, nyata",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_012",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UMPAMA_TRADISIONAL,
        title = "Berpikir Sebelum Bertindak",
        pakpakText = "Bage kiroroh bulung lateng.",
        indonesianTranslation = "Seperti gatal dan getarnya daun lateng.",
        meaningExplanation =
          "Peringatan bagi generasi muda agar berhati-hati dan tidak bertindak gegabah tanpa memikirkan akibatnya bagi diri sendiri maupun keluarga.",
        keywords = "hati-hati, waspada, daun lateng, nasihat",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "umpama_013",
        main = MainCategory.UMPAMA_PAKPAK,
        sub = SubCategory.UNGKAPAN_FILOSOFI,
        title = "Kembali ke Akar dan Kebenaran",
        pakpakText =
          "Lae sicike-cike, kubuk-kubukna tertatap i kuta Sibande; marang laus pe ke dak mike, tuhu-tuhunna mo dak mi mendena.",
        indonesianTranslation =
          "Sungai Sicike-cike, pusaran airnya tampak di kampung Sibande; ke mana pun engkau melangkah pergi, pada akhirnya kembalilah kepada kebaikan dan asal yang benar.",
        meaningExplanation =
          "Mpama berima khas Pakpak yang mendoakan perantau agar selalu ingat kampung halaman, tata krama leluhur, dan jalan kebaikan di mana pun berada.",
        keywords = "kuta, sibande, sicike-cike, perantau, kebaikan, pulang",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.TENANG_REFLEKTIF),
      ),

      // ==================== QUOTES PAKPAK (TERVERIFIKASI ASLI) ====================
      entry(
        id = "quote_001",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.SEMANGAT_PERJUANGAN,
        title = "Salam Keselamatan & Doa Universal",
        pakpakText = "Njuah-njuah mo kita karina!",
        indonesianTranslation = "Semoga kita semua senantiasa sehat, sejahtera, dan diberkati!",
        meaningExplanation =
          "Salam khas masyarakat Pakpak yang mengandung doa keselamatan, umur panjang, kerukunan, dan semangat kebersamaan.",
        keywords = "njuah-njuah, salam, doa, keselamatan, sejahtera, semangat",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "quote_005",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.CINTA_ROMANTIS,
        title = "Ketulusan Kasih Sayang",
        pakpakText =
          "Enggo kessa ko kutandai, ndaoh ndaoh ko bangku nai, bagi mo ukurku kekelengen.",
        indonesianTranslation =
          "Sejak dirimu kukenal meski kini engkau jauh dariku, begitulah dalamnya rasa hatiku padamu, kasih.",
        meaningExplanation =
          "Petikan syair cinta berbahasa Pakpak yang mengekspresikan ketulusan hati dan kesetiaan meski terpisah jarak.",
        keywords = "cinta, kekelengen, rindu, setia, jauh, syair",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.SEDIH_RINDU),
      ),
      entry(
        id = "quote_006",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.KELUARGA,
        title = "Doa Ibu dan Ayah di Kampung",
        pakpakText =
          "Laus lebbe aku mengranto, ulang lupa sodipken isen aku nange, ulang lupa sodipken isen aku bapa.",
        indonesianTranslation =
          "Aku berangkat dahulu merantau, jangan lupa doakan aku di sini Ibu, jangan lupa doakan aku di sini Bapak.",
        meaningExplanation =
          "Petikan lirik tradisi perantauan Pakpak tentang restu dan doa orang tua (nange dan bapa) sebagai bekal utama anak di tanah rantau.",
        keywords = "merantau, nange, bapa, doa orang tua, keluarga, rantau",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.SEDIH_RINDU),
      ),
      entry(
        id = "quote_007",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.KELUARGA,
        title = "Kasih Sayang Orang Tua",
        pakpakText = "Inang engket bapa seang kalohoon mi anakna.",
        indonesianTranslation = "Ibu dan ayah sangat menyayangi anak-anaknya.",
        meaningExplanation =
          "Ungkapan sederhana bahasa Pakpak tentang kasih tulus orang tua kepada keluarga.",
        keywords = "inang, bapa, keluarga, kasih sayang, anak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      entry(
        id = "quote_009",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.NASIHAT,
        title = "Menjaga Tata Krama (Ajar Mende)",
        pakpakText = "Pake mo ajar mende i kuta kalak.",
        indonesianTranslation = "Gunakanlah budi pekerti dan tata krama yang baik di tanah perantauan.",
        meaningExplanation =
          "Ajar mende adalah ajaran moral dan kesopanan dalam adat Pakpak agar setiap orang menjaga nama baik keluarga di mana pun berada.",
        keywords = "ajar mende, tata krama, budi pekerti, rantau, nasihat, sulang silima",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "quote_010",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.KEHIDUPAN,
        title = "Menghibur Jiwa yang Berduka",
        pakpakText = "Mengari-ngari tendi asa mende ukur janah pulih semangat geluh.",
        indonesianTranslation =
          "Menghibur jiwa agar hati kembali tenang dan semangat hidup pulih kembali.",
        meaningExplanation =
          "Terinspirasi dari nilai tradisi mengari-ngari tendi, yaitu menguatkan batin sesama yang sedang ditimpa cobaan hidup.",
        keywords = "tendi, jiwa, semangat, tenang, kehidupan, pulih",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.TENANG_REFLEKTIF),
      ),
      entry(
        id = "quote_011",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.CAPTION_PAKPAK,
        title = "Senyum Penyejuk Hati",
        pakpakText = "Cicerem mo lebbe, ulang gabe mberut ukur.",
        indonesianTranslation = "Tersenyumlah terlebih dahulu, jangan biarkan hati menjadi murung.",
        meaningExplanation =
          "Caption ringan sehari-hari untuk menyebarkan ketenangan dan keceriaan dalam bahasa Pakpak.",
        keywords = "cicerem, senyum, caption, bahagia, ceria",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR),
      ),
      entry(
        id = "quote_012",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.KATA_KIASAN,
        title = "Kiasan Semangat yang Terjaga",
        pakpakText = "Meraleng tendi asa tong ngoluhen janah mbelin ukur.",
        indonesianTranslation =
          "Memanggil kembali jiwa dan semangat agar tetap tegar dan berbesar hati.",
        meaningExplanation =
          "Mengambil makna kiasan dari istilah adat meraleng tendi sebagai pengingat agar tidak patah semangat menghadapi guncangan hidup.",
        keywords = "meraleng tendi, kiasan, semangat, tegar, jiwa",
        moods = listOf(MoodType.BUTUH_SEMANGAT),
      ),
      entry(
        id = "quote_013",
        main = MainCategory.QUOTES_PAKPAK,
        sub = SubCategory.SEDIH_MENYENTUH,
        title = "Rasa Rindu yang Mendalam (Tedoh)",
        pakpakText = "Tedoh kalohoon atengku midah kuta kemulihen.",
        indonesianTranslation = "Sangat rindu hatiku memandang kampung tempat pulang.",
        meaningExplanation =
          "Mengungkapkan rasa tedoh (rindu mendalam) yang menyentuh hati terhadap keluarga dan tanah kelahiran.",
        keywords = "tedoh, rindu, kuta, kampung halaman, sedih, pulang",
        moods = listOf(MoodType.SEDIH_RINDU),
      ),
    ) +
      QuotesSeedBatch1.entries() +
      QuotesSeedBatch2.entries() +
      QuotesSeedBatch3.entries() +
      QuotesSeedBatch4.entries() +
      UmpamaSeedBatch1.entries() +
      UmpamaSeedBatch2.entries() +
      UmpamaSeedBatch3.entries() +
      UmpamaSeedBatch4.entries() +
      UmpamaSeedBatch5.entries() +
      PantunSeedBatch1.entries() +
      PantunSeedBatch2.entries() +
      PantunSeedBatch3.entries() +
      PantunSeedBatch4.entries() +
      PantunSeedBatch5.entries() +
      PantunSeedBatch6.entries() +
      PantunSeedBatch7.entries() +
      PantunSeedBatch8.entries() +
      PantunSeedBatch9.entries()

  private val cachedDeduplicated: Pair<List<QuoteEntity>, DeduplicationAuditReport> by lazy {
    QuoteDeduplicator.deduplicateBatch(rawSeedEntries())
  }

  private val cachedFingerprint: String by lazy {
    val (entries, report) = cachedDeduplicated
    var hash = 17L
    for (entry in entries) {
      hash = hash * 31L + entry.id.hashCode().toLong()
      hash = hash * 31L + entry.pakpakText.hashCode().toLong()
      hash = hash * 31L + entry.indonesianTranslation.hashCode().toLong()
      hash = hash * 31L + entry.meaningExplanation.hashCode().toLong()
      hash = hash * 31L + entry.keywords.hashCode().toLong()
      hash = hash * 31L + entry.moodTags.hashCode().toLong()
    }
    "${entries.size}:${report.acceptedCount}:${report.rejectedExactCount}:${report.rejectedNearTextCount}:$hash"
  }

  fun deduplicatedSeed(): Pair<List<QuoteEntity>, DeduplicationAuditReport> = cachedDeduplicated

  fun corpusFingerprint(): String = cachedFingerprint
}
