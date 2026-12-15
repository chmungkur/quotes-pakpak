package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch7 {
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
        id = "pantun_adat_029",
        sub = SubCategory.PANTUN_ADAT,
        title = "Pegagan Kuta ni Empung",
        pakpak =
          "Pegagan Kuta ni Empung,\nSidikalang kuta ni Inang.\nNtah idike pe kita marpulung,\nSai njuah-njuah mo kita karina.",
        keywords = "pegagan, sidikalang, marpulung, njuah-njuah, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_006",
        sub = SubCategory.PANTUN_CANDA,
        title = "Purmaenna Beru Kalak Kepar",
        pakpak =
          "Pote i giling campur belacan kimpal,\nKundul mangan i belagen apar-apar.\nKate ni inang asa can kenah kawin mi impal,\nBakune mo diri kundul purmaenna beru kalak kepar.",
        keywords = "belacan, impal, purmaen, beru, apar-apar, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_030",
        sub = SubCategory.PANTUN_ADAT,
        title = "Perange Deket Ngkasah Beru Pakpak",
        pakpak =
          "Iambasken tanganna lako tumatak,\nNenehna merlangkah karina serempak.\nOde pe kami mer beru Pakpak,\nTapi Perangena dkt ngkasahna pas bage beru Pakpak.",
        keywords = "tumatak, beru pakpak, ngkasah, adat, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_031",
        sub = SubCategory.PANTUN_ADAT,
        title = "Purmaen Pande Tumatak",
        pakpak =
          "Menoto rambah mahan juma page,\nKenah tumaktak sambil menuan rondat.\nPerlolo janah ramah ngo Purmaenmu nange,\nPande tumatak deket jelma peradat.",
        keywords = "juma page, rondat, purmaen, nange, tumatak, peradat, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_015",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Ajar Nange Deket Pedah Mende",
        pakpak =
          "Muna kirana kenah rana mersepuh,\nSorana hanjar pas bage jelma merende.\nKita Karina sai ndekkah nggelluh,\nBere kami ajar Nange dkt pedah mende.",
        keywords = "rana mersepuh, merende, ajar nange, pedah mende, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_032",
        sub = SubCategory.PANTUN_ADAT,
        title = "Tong Ngo i Berru ni Puhun",
        pakpak =
          "Merdalan misimpang jambu,\nkennah belusen tanoh tumburen.\nBerru nisepe iembah kono mijabu,\ntongngoi berru nipuhun.",
        keywords = "simpang jambu, tanoh tumburen, jabu, berru nipuhun, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_016",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Burju Mo Kita Mersikola",
        pakpak =
          "Merbulung nina pola,\natang kapea jadi sebban.\nAsa brju mo kta mrsikola,\nasa kasea kita kaduan.",
        keywords = "pola, kapea, mrsikola, kasea, kaduan, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_033",
        sub = SubCategory.PANTUN_ADAT,
        title = "Pekundulken Adat i Julu Soh Mi Jehe",
        pakpak =
          "Malum mo karina si milas ndaoh kinipogos,\nKerna kita Pakpak pande pekundulken adat i julu nai soh mi jehe.",
        keywords = "kinipogos, adat, julu, jehe, pakpak, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_017",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Dukak-Dukakna Ndates Sikolana",
        pakpak =
          "Menggoris kapea mi rambah i gember juma,\nMuna enggo cibon sue-sue merdenging sorana,\nKasape ulanta mi sabah deket mi juma,\nTapi kita Pakpak mahangga karna dukak-dukakna ndates sikolana.",
        keywords = "kapea, juma, sabah, mahangga, sikola, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_018",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Dalan Ndaoh Tulus-Tulusen",
        pakpak =
          "Nggala Page Mahan Tak-Taken,\nGatap Tanoh Merdahan-Dahan.\nNggetap Kessam Si Angan-Angan,\nDalan Ndaoh Tulus-Tulusen.",
        keywords = "nggala page, gatap, angan-angan, dalan ndaoh, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_007",
        sub = SubCategory.PANTUN_CANDA,
        title = "Lalap Menandangi Simerbaju",
        pakpak =
          "Laus mijehe mijulu,\noda giam merbaju.\nEnggo moningin merkempu,\nlalap menandangi simerbaju.",
        keywords = "jehe, julu, merkempu, simerbaju, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_034",
        sub = SubCategory.PANTUN_ADAT,
        title = "Mpihir Mo Tendi",
        pakpak =
          "Mpihir mo batu cendi,\nmpihir mamo batu sitmpeak.\nMpihir mo tendi,\njanah ampe nang kini beak.",
        keywords = "batu cendi, tendi, mpihir, kini beak, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_019",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Si Ndaoh i Pe Jadi Dessing",
        pakpak =
          "Tongkoh I napa2,\nPangkohen kayu getcing.\nKum toko bas perkata,\nSi ndaoh I pe jd dessing.",
        keywords = "kayu getcing, perkata, ndaoh, dessing, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_020",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Enget Ke Ma Marang Merkade",
        pakpak =
          "Ngkabang mo Rnggisa,\nSnggep ibnna page.\nUlang pllin mangan kssa mbisa,\nEnget ke ma marang mrkade.",
        keywords = "rnggisa, page, mangan, mrkade, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_canda_008",
        sub = SubCategory.PANTUN_CANDA,
        title = "Terangen Deng i Soki-Soki",
        pakpak =
          "Terang ngonina bulan,\ntapi terangen deng i soki-soki.\nMberu pe ko turang,\nTapi ibetoh ko poda mersori.",
        keywords = "bulan, soki-soki, turang, mersori, canda, pantun pakpak",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_035",
        sub = SubCategory.PANTUN_ADAT,
        title = "Maseh Mo Ate Tuhan",
        pakpak =
          "Aceh tapaktuan,\ntanohna pilih pilihen.\nMaseh mo ate Tuhan,\nAsa ipedaoh mo persilihen banta nai,,,Amen",
        keywords = "tapaktuan, maseh ate tuhan, persilihen, doa, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_012",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Pucuk Bincoli Merdengan Paku",
        pakpak =
          "Kade lemlen page mu,\nPucuk bincoli merdengan paku.\nIse mang klleng atemu,\nBgi simerung kidah daging mu.",
        keywords = "page, pucuk bincoli, klleng ate, daging, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.SEDIH_RINDU),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_036",
        sub = SubCategory.PANTUN_ADAT,
        title = "Kennah Dos Ngo Rokanta",
        pakpak =
          "Singgabur ngket simbara,\nsarupa ngi napa-napa.\nManang kadepe ninta,\nkennah dosngo rokanta.",
        keywords = "singgabur, simbara, napa-napa, dos rokan, pantun pakpak",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.TENANG_REFLEKTIF),
      ),
      pantunPakpakOnly(
        id = "pantun_adat_037",
        sub = SubCategory.PANTUN_ADAT,
        title = "Dak Tong Nggelluh Persadaenta",
        pakpak =
          "Batu merikkit bekkas menuan sukat,\nBulung Galuh mahan permanganenta.\nNdaoh mo sakit ndaoh rubat,\nAsa dak tong nggelluh persadaenta.",
        keywords = "batu merikkit, sukat, bulung galuh, persadaenta, pantun pakpak",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_kasih_013",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "i Bulan Mata Merdmu",
        pakpak =
          "Dulang daling kikembu,\nmersarut sisorigala.\nIbulan mata merdmu,\ni laut dunut mrsada.",
        keywords = "kikembu, bulan, mata merdmu, mrsada, pantun pakpak",
        moods = listOf(MoodType.SEDIH_RINDU, MoodType.KASIH_KELUARGA),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_021",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Nggara Ko Ari Laus Mi Juma",
        pakpak =
          "Kabang ko lali,\nseggep ibatang pola.\nNggara ko ari,\nasa laus diri mijuma.",
        keywords = "lali, batang pola, nggara ari, juma, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_022",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Idike Pe Merbekkas Ulang Lupa Mertangiang",
        pakpak =
          "Kubuat mo nina lingkuas,\nku baing ibabo kirang.\nIdike pe kita merbekkas,\nulang lupa mrtangiang.",
        keywords = "lingkuas, kirang, merbekkas, mrtangiang, pantun pakpak",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantunPakpakOnly(
        id = "pantun_nasihat_023",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Saut Mo Angan-Angan Dekket Rejekki",
        pakpak =
          "Raut mo nina icekep tangan,\nitakilken mikayu tmbiski.\nSaut mo nina nemmu angan-angan,\nbage ate dekket rejekki.",
        keywords = "raut, tmbiski, angan-angan, rejekki, pantun pakpak",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.BAHAGIA_BERSYUKUR),
      ),
    )
}
