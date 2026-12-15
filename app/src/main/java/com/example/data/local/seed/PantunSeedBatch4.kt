package com.example.data.local.seed

import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory

internal object PantunSeedBatch4 {
  private fun pantunCanda(
    id: String,
    title: String,
    pakpak: String,
    indo: String,
    meaning: String,
    keywords: String,
    moods: List<MoodType> = listOf(MoodType.HUMOR_TEGURAN, MoodType.BAHAGIA_BERSYUKUR),
  ): QuoteEntity =
    seedEntry(
      id = id,
      main = MainCategory.PANTUN_PAKPAK,
      sub = SubCategory.PANTUN_CANDA,
      title = title,
      pakpakText = pakpak,
      indonesianTranslation = indo,
      meaningExplanation = meaning,
      keywords = keywords,
      moods = moods,
    )

  fun entries(): List<QuoteEntity> =
    listOf(
      pantunCanda(
        id = "pantun_canda_001",
        title = "Malu Bertandang Saat Kantong Tipis",
        pakpak =
          "Tokkok si ohor-ohor,\nKain panjang i babo ganjela.\nRokok poda tertokor,\nLaus mertandang pe nggo mela.",
        indo =
          "Tempat tembakau si ohor-ohor,\nKain panjang di atas bantal.\nRokok pun tiada terbeli,\nHendak pergi bertamu pun jadilah malu.",
        meaning =
          "Mpama jenaka pergaulan anak muda Pakpak yang menyindir secara lucu keadaan serba terbatas saat hendak pergi bertandang.",
        keywords = "mertandang, mela, tertokor, jenaka, canda",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunCanda(
        id = "pantun_canda_002",
        title = "Sentilan Halus Soal Janji Tempo Hari",
        pakpak =
          "Ketang ketare ketang kutiri,\nRupa benangmu mergele-gele.\nNda kucari nda kupikiri,\nRanamu bari nggo bakune?",
        indo =
          "Rotan ketare rotan kutiri,\nRupanya benangmu terpilin-pilin.\nBukan tidak kucari bukan tidak kupikirkan,\nNamun bagaimana dengan perkataanmu tempo hari?",
        meaning =
          "Mpama berbalas pantun muda-mudi yang menyentil secara jenaka namun halus mengenai ucapan atau janji yang belum jelas kelanjutannya.",
        keywords = "ketang ketare, rana, janji, berbalas pantun, canda",
        moods = listOf(MoodType.HUMOR_TEGURAN),
      ),
      pantunCanda(
        id = "pantun_canda_003",
        title = "Kelakar Padi Subur dan Kasih Sayang",
        pakpak =
          "Kade mo lemlem pagemu,\nPucuk bincoli mo kabir-kabiren.\nKade mo kelleng atemu,\nAnak maholi man pabing-abingen.",
        indo =
          "Betapa subur menghijau padimu,\nPucuk bincoli melambai-lambai.\nApakah gerangan tanda kasih di hatimu,\nAnak rupawan yang elok menjadi tempat menumpahkan kasih.",
        meaning =
          "Petikan bait lagu rakyat riang Cikala Le Pongpong (ciptaan Daulat Padang) berirama pantun jenaka dalam pergaulan muda-mudi Pakpak.",
        keywords = "cikala le pongpong, page, bincoli, kelakar, pantun riang",
        moods = listOf(MoodType.BAHAGIA_BERSYUKUR, MoodType.HUMOR_TEGURAN),
      ),
    )
}
