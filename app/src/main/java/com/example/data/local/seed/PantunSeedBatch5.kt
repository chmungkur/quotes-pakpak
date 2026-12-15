package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch5 {
  private fun pantun(
    id: String,
    sub: SubCategory,
    title: String,
    pakpak: String,
    indo: String,
    meaning: String,
    keywords: String,
    moods: List<MoodType>,
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = sub,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = indo,
      meaningExplanation = meaning,
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      // ==================== PANTUN_NASIHAT ====================
      pantun(
        id = "pantun_nasihat_009",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Tekun Belajar dari Muda",
        pakpak =
          "Laus mi pasar Sidikalang,\nMenokor kopi sekati.\nSelagi muda rajin berjuang,\nTua kelak senang di hati.",
        indo =
          "Pergi ke pekan Sidikalang,\nMembeli kopi satu kati.\nSelagi muda tekun berjuang,\nKelak tua tenang di hati.",
        meaning = "Pantun nasihat agar masa muda diisi dengan kerja keras dan menuntut ilmu.",
        keywords = "sidikalang, kopi, muda, berjuang, pantun",
        moods = listOf(MoodType.BUTUH_SEMANGAT, MoodType.TENANG_REFLEKTIF),
      ),
      pantun(
        id = "pantun_nasihat_010",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Jaga Lisan di Setiap Pertemuan",
        pakpak =
          "Bulung simsim tumbuh subur,\nDipetik pagi untuk sayuran.\nUlang ucap kata takabur,\nSopan santun pembawa kemuliaan.",
        indo =
          "Daun simsim tumbuh subur,\nDipetik pagi menjadi sayuran.\nJangan ucapkan kata takabur,\nSopan santun membawa kemuliaan.",
        meaning = "Pantun budi pekerti agar menjauhi kesombongan dan menjaga tutur kata santun.",
        keywords = "simsim, takabur, sopan santun, pantun",
        moods = listOf(MoodType.TENANG_REFLEKTIF),
      ),
      pantun(
        id = "pantun_nasihat_011",
        sub = SubCategory.PANTUN_NASIHAT,
        title = "Menghargai Rezeki Halal",
        pakpak =
          "Mancing ikan i Lae Kombih,\nDapat dua dibawa pulang.\nRezeki halal terasa bersih,\nHidup sederhana hati pun lapang.",
        indo =
          "Memancing ikan di Sungai Kombih,\nDapat dua dibawa pulang.\nRezeki halal terasa bersih,\nHidup sederhana hati pun lapang.",
        meaning = "Pantun ketenangan hidup dari usaha yang jujur dan jauh dari perbuatan tercela.",
        keywords = "lae kombih, halal, bersih, sederhana, pantun",
        moods = listOf(MoodType.TENANG_REFLEKTIF, MoodType.BAHAGIA_BERSYUKUR),
      ),

      // ==================== PANTUN_ADAT ====================
      pantun(
        id = "pantun_adat_016",
        sub = SubCategory.PANTUN_ADAT,
        title = "Sirih Pinang Pembuka Majelis",
        pakpak =
          "Demban hijau tersusun rapi,\nDi atas pinggan putih berseri.\nAdat dijunjung setiap hari,\nMenyatukan saudara kanan dan kiri.",
        indo =
          "Sirih hijau tersusun rapi,\nDi atas piring putih berseri.\nAdat dijunjung setiap hari,\nMenyatukan kerabat kanan dan kiri.",
        meaning = "Pantun penghormatan adat penyajian sirih sebagai pembuka musyawarah kekerabatan.",
        keywords = "demban, pinggan, adat, kerabat, pantun",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantun(
        id = "pantun_adat_017",
        sub = SubCategory.PANTUN_ADAT,
        title = "Oles Adat Restu Orang Tua",
        pakpak =
          "Tenun oles benang pilihan,\nWarna merah emas bercahaya.\nRestu orang tua jadi pegangan,\nSelamat melangkah meraih bahagia.",
        indo =
          "Tenun oles benang pilihan,\nWarna merah emas bercahaya.\nRestu orang tua menjadi pegangan,\nSelamat melangkah meraih bahagia.",
        meaning = "Pantun adat penyematan kain oles disertai doa restu dalam acara keluarga Pakpak.",
        keywords = "oles, merah emas, restu, adat, pantun",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.BAHAGIA_BERSYUKUR),
      ),

      // ==================== PANTUN_KASIH_RINDU ====================
      pantun(
        id = "pantun_kasih_009",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Angin Bukit Mengantar Rindu",
        pakpak =
          "Kabut turun di lembah Salak,\nBurung berkicau di pohon kemenyan.\nWalau raga berada di tempat jarak,\nWajah kampung tetap di ingatan.",
        indo =
          "Kabut turun di lembah Salak,\nBurung berkicau di pohon kemenyan.\nWalau raga berada di tanah jauh,\nWajah kampung tetap di ingatan.",
        meaning = "Pantun kerinduan perantau terhadap suasana kampung halaman dan hutan kemenyan Pakpak.",
        keywords = "salak, kemenyan, rindu, kampung, pantun",
        moods = listOf(MoodType.SEDIH_RINDU),
      ),
      pantun(
        id = "pantun_kasih_010",
        sub = SubCategory.PANTUN_KASIH_RINDU,
        title = "Bakti Anak di Negeri Rantau",
        pakpak =
          "Bunga kopi harum mewangi,\nDipetik sore menjelang petang.\nDoa untuk ibu setiap pagi,\nSemoga sehat hingga anakmu pulang.",
        indo =
          "Bunga kopi harum mewangi,\nDipetik sore menjelang petang.\nDoa bagi ibu setiap pagi,\nSemoga sehat hingga anakmu pulang.",
        meaning = "Pantun kasih sayang anak perantau yang terus mendoakan kesehatan ibunya.",
        keywords = "ibu, doa, pulang, rantau, pantun",
        moods = listOf(MoodType.KASIH_KELUARGA, MoodType.SEDIH_RINDU),
      ),

      // ==================== PANTUN_CANDA ====================
      pantun(
        id = "pantun_canda_004",
        sub = SubCategory.PANTUN_CANDA,
        title = "Gaya Gagah Menjelang Akhir Bulan",
        pakpak =
          "Pakai kemeja rapi disetrika,\nSepatu mengkilat jalan melenggang.\nMakan siang cuma tersisa sisa,\nDompet tipis senyum tetap terang.",
        indo =
          "Pakai kemeja rapi disetrika,\nSepatu mengkilat berjalan melenggang.\nMakan siang tinggal seadanya,\nDompet tipis senyuman tetap terang.",
        meaning = "Pantun canda anak rantau yang tetap tampil optimistis dan ceria di tanggal tua.",
        keywords = "tanggal tua, senyum, canda, pantun",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BAHAGIA_BERSYUKUR),
      ),
      pantun(
        id = "pantun_canda_005",
        sub = SubCategory.PANTUN_CANDA,
        title = "Kelakar Kawan Lupa Traktir",
        pakpak =
          "Buah durian jatuh di kebun,\nHarum baunya sampai ke jalan.\nSudah gajian jangan melamun,\nMana kopi janji untuk kawan?",
        indo =
          "Buah durian jatuh di kebun,\nHarum aromanya sampai ke jalan.\nSudah gajian jangan melamun,\nMana kopi janji untuk teman?",
        meaning = "Pantun humor persahabatan untuk mencairkan suasana bersama teman.",
        keywords = "durian, kopi, kawan, gajian, canda",
        moods = listOf(MoodType.HUMOR_TEGURAN, MoodType.BAHAGIA_BERSYUKUR),
      ),
    )
}
