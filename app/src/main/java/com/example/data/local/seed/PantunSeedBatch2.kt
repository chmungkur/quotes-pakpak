package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch2 {
  private fun pantunAdat(
    id: String,
    title: String,
    pakpak: String,
    indo: String,
    meaning: String,
    keywords: String,
    moods: List<MoodType> = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.TENANG_REFLEKTIF),
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = SubCategory.PANTUN_ADAT,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = indo,
      meaningExplanation = meaning,
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      pantunAdat(
        id = "pantun_adat_001",
        title = "Persatuan Suku Pakpak (Lubang ni Sige)",
        pakpak =
          "Sada mo nina lubang ni sige,\nSada mamo mahan ngerit-ngeriten.\nSai mersada mo kita karina,\nNalako ki pe maju suku nta en.",
        indo =
          "Satulah lubang tangga sige,\nSatu pula pegangan merangkai kebersamaan.\nSemoga bersatu padulah kita semuanya,\nDemi kemajuan suku dan budaya kita ini.",
        meaning =
          "Mpama adat yang lazim dibacakan dalam pembukaan acara budaya dan musyawarah Pakpak sebagai seruan persatuan antarsuak dan antarmarga.",
        keywords = "lubang ni sige, mersada, persatuan, adat pakpak, suku",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunAdat(
        id = "pantun_adat_002",
        title = "Sehati Di Mana Pun Berada",
        pakpak =
          "Kabang mo nina kaliki,\nSenggep i babo pola.\nManang i dike pe kita bagendari,\nDak mersada mo atenta.",
        indo =
          "Terbanglah burung kaliki,\nHinggap di atas pohon enau.\nDi mana pun kita berada sekarang,\nBiarlah hati dan niat kita tetap bersatu.",
        meaning =
          "Pasangan mpama persatuan adat Pakpak yang menegaskan ikatan batin dan kekeluargaan meski terpisah jarak.",
        keywords = "kaliki, pola, mersada ate, kekeluargaan, adat",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_003",
        title = "Doa Berkat Tuhan Debata (Tuppak Simerpara)",
        pakpak =
          "Tuppak simerpara,\nRuah-ruah dahan parira.\nMenumpak Tuhan Debata,\nNjuah-njuah kita karina.",
        indo =
          "Atas pertolongan Yang Maha Kuasa,\nMelimpah suburlah penghidupan bagai dahan petai.\nTuhan Debata memberi restu,\nSemoga sehat dan sejahteralah kita semua (njuah-njuah).",
        meaning =
          "Mpama doa (sodip) penutup tutur kata adat Pakpak untuk memohon berkat keselamatan dan kesejahteraan seluruh hadirin.",
        keywords = "tuppak simerpara, tuhan debata, njuah-njuah, sodip, adat",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_004",
        title = "Memuliakan Kula-Kula dalam Adat",
        pakpak =
          "Ndarngap cilendung i bena sampula,\nSinderang mardang i nggara ari.\nPande mo beru kipesangap kula-kula,\nSai nahan ibere pasu-pasu asa kenan cinari.",
        indo =
          "Subur rimbun tanaman di pangkal sampula,\nSaat menugal ladang di terik hari.\nPandai-pandailah pihak beru memuliakan kula-kula,\nKelak dilimpahkan berkat agar tercapai rezeki yang dicari.",
        meaning =
          "Mpama tatanan kekerabatan Sulang Silima yang mengajarkan pihak beru menghormati kula-kula sebagai sumber doa restu adat.",
        keywords = "kula-kula, beru, pasu-pasu, sulang silima, adat",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_005",
        title = "Menghormati Leluhur (Empung)",
        pakpak =
          "Tudungna bulung i udan ndarngap,\nLae mpedas ngo peridinna.\nEmpungta surung sipesangap,\nBelkas memasu-masu mo tendina.",
        indo =
          "Bertudung daun di tengah hujan lebat,\nAir mengalir deras di pemandian.\nLeluhur dan orang tua kita senantiasa kita hormati,\nKiranya restu kebaikan memberkati jiwa kita semua.",
        meaning =
          "Mpama adat Pakpak tentang penghormatan kepada leluhur dan sesepuh sebagai penjaga nilai moral keluarga.",
        keywords = "empung, tendi, bulung, pasu-pasu, adat, leluhur",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunAdat(
        id = "pantun_adat_006",
        title = "Umpama Merdea Marga",
        pakpak =
          "Unang mbiar memake marganta,\nKarna pergeraha ngo empungta.\nBagimomo umpama dekket rananta,\nCerita sinderang kita pedempak.",
        indo =
          "Janganlah takut memakai marga kita,\nKarena terhormat dan bermartabatlah leluhur kita.\nDemikianlah umpama beserta tutur kata kita,\nKisah kebersamaan selagi kita saling bertatap muka.",
        meaning =
          "Mpama Merdea Marga yang menumbuhkan rasa bangga generasi Pakpak terhadap marga dan silsilah leluhurnya.",
        keywords = "merdea marga, marga, empung, martabat, adat",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunAdat(
        id = "pantun_adat_007",
        title = "Tutur Adat Kula-Kula dan Merberu",
        pakpak =
          "Manuk jagur takuak nggang sorana,\nSorana terbege soh mi biding duru.\nKami anak Singgabur ki baing umpama,\nUmpama nami adat kula-kula merberu.",
        indo =
          "Ayam jantan jagur berkokok lantang suaranya,\nSuaranya terdengar sampai ke tepian luar.\nKami putra-putri Singgabur merangkai umpama,\nUmpama kami tentang adat kula-kula dan beru.",
        meaning =
          "Mpama pembuka tutur kata dalam pertemuan adat antara pihak kula-kula dan beru.",
        keywords = "manuk jagur, singgabur, kula-kula, merberu, adat",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_008",
        title = "Penutup Tutur Merberu Sideban",
        pakpak =
          "Mersora imbo i tiki rumabi,\nI pakpaki kayu mahan seban.\nBagimo lebbe umpama nami,\nKami Pakpak merberu sideban.",
        indo =
          "Bersuara owa di dahan rumabi,\nDikupasi kayu menjadi kayu bakar.\nBegitulah dahulu umpama dari kami,\nKami masyarakat Pakpak dalam ikatan kekerabatan.",
        meaning =
          "Mpama penutup yang lazim diucapkan dalam dialog adat atau penyambutan keluarga besar Pakpak.",
        keywords = "mersora imbo, merberu sideban, umpama, adat pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_009",
        title = "Doa Umur Panjang dan Keselamatan",
        pakpak =
          "Kerajaan urukna mbellang,\nSukarame arah rebeen.\nSai tekka mo umurta nggeddang,\nSai ulang mo kade-kadeen.",
        indo =
          "Wilayah Kerajaan luas terbentang bukitnya,\nSukaramai berada di arah lereng sebelah.\nSemoga sampailah umur kita panjang sejahtera,\nSemoga dijauhkan dari segala kesusahan dan malapetaka.",
        meaning =
          "Mpama sodip yang menyebut wilayah adat Pakpak Bharat untuk mendoakan umur panjang dan keselamatan bersama.",
        keywords = "kerajaan, sukarame, umur panjang, sodip, doa adat",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_010",
        title = "Umpasa Merbayo Pengantin (Saling Menguatkan)",
        pakpak =
          "Tungkuk galuh sileuh,\nPerduhapen Lae Tinada.\nTungkuk mengapus eluh,\nPerbuaten sisomada.",
        indo =
          "Tangkai pisang yang subur melengkung,\nBeralir air dari Perduhapen menuju Tinada.\nSaling menyeka air mata dalam suka dan duka,\nDemikianlah perbuatan baik dalam berumah tangga.",
        meaning =
          "Mpama yang dibacakan dalam upacara adat Merbayo dan peneguhan pengantin Pakpak agar pasangan saling menguatkan dalam suka maupun duka.",
        keywords = "merbayo, pengantin, lae tinada, perduhapen, rumah tangga",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_011",
        title = "Doa Kemakmuran Rumah Tangga (Cibon Ari Udan)",
        pakpak =
          "Cibon ari udan,\nMi rumah kita merjujung page.\nPidon mendahi Tuhan,\nNjuah-njuah kita karina bagi ma dapet gabe.",
        indo =
          "Mendung hari bertanda turun hujan,\nPulang ke rumah sambil menjunjung hasil padi.\nMemohon doa ke hadirat Tuhan,\nSemoga sejahtera kita semua serta memperoleh berkat keturunan dan rezeki.",
        meaning =
          "Umpama penutup pemberkatan pernikahan adat Pakpak yang mengharapkan kebahagiaan, rezeki, dan keselamatan bagi pengantin beserta keluarga.",
        keywords = "cibon ari udan, merbayo, page, njuah-njuah, gabe, doa",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunAdat(
        id = "pantun_adat_012",
        title = "Perjamuan Pelleng dan Kesepakatan",
        pakpak =
          "Mangan pelleng imbang lako merjuang,\nDengan mermang-mang ibagas ate mende.\nMerpakkat si ue-uen si ekut-ekuten,\nNina rana siketan delleng merrutang kettang.",
        indo =
          "Menyantap nasi pelleng bekal untuk berjuang,\nBermusyawarah dengan ketulusan hati yang baik.\nSepakat seia sekata saling mengikuti dan menopang,\nDemikian tutur kata adat dari dataran tinggi pegunungan.",
        meaning =
          "Ungkapan adat dalam perjamuan pelleng sebagai penguat semangat dan kesepakatan keluarga sebelum menempuh tugas penting.",
        keywords = "pelleng, merpakkat, musyawarah, adat, semangat",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.KASIH_KELUARGA),
      ),
      pantunAdat(
        id = "pantun_adat_013",
        title = "Identitas Turun-Temurun Tanah Kelahiran",
        pakpak =
          "Kuta mpung, kuta bapa,\nKuta bapa, kutaku ma.\nSikali mpung kalak Pakpak,\nAku pe ngekut ma.",
        indo =
          "Kampung kakek adalah kampung ayah,\nKampung ayah adalah kampung halamanku jua.\nSekali leluhurku adalah orang Pakpak,\nAku pun tetap setia menjunjung jati diri Pakpak.",
        meaning =
          "Mpama klasik tentang kesetiaan menjaga akar budaya, marga, dan tanah kelahiran yang diwariskan dari leluhur.",
        keywords = "kuta mpung, bapa, identitas, kalak pakpak, adat",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunAdat(
        id = "pantun_adat_014",
        title = "Persaudaraan Perantau Salak dan Sidikalang",
        pakpak =
          "Salak Sidikalang, Medan Jakarta,\nManang kade pe dok deba.\nKita kin ngo asa kita,\nNdaoh mo sakit ndaoh rubat, asa dak tong nggelluh persadaenta.",
        indo =
          "Dari Salak dan Sidikalang hingga Medan dan Jakarta,\nBagaimanapun kata orang di luar sana.\nKita tetaplah saudara satu rumpun,\nJauhkanlah penyakit dan pertengkaran agar persatuan kita tetap hidup.",
        meaning =
          "Mpama persaudaraan anak Pakpak perantau yang menjaga kerukunan antara yang tinggal di kampung dan yang merantau jauh.",
        keywords = "salak, sidikalang, persadaen, rukun, perantau",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunAdat(
        id = "pantun_adat_015",
        title = "Keutamaan Pihak Berru dalam Adat Merbayo",
        pakpak =
          "Tellu batang buluh,\nTelluna mogor-ogor.\nTellu berru nampuhun,\nSada poda tertokor.",
        indo =
          "Tiga batang bambu berdiri sejajar,\nKetiganya kukuh berdampingan.\nTiga pihak berru dalam ikatan adat,\nSatu pun tak ternilai dan tak tergantikan dengan harta.",
        meaning =
          "Umpama adat Merbayo yang menggambarkan tingginya nilai penghormatan terhadap kerabat berru yang tidak dapat diukur dengan uang.",
        keywords = "tellu batang buluh, berru, merbayo, adat, kehormatan",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
    )
}
