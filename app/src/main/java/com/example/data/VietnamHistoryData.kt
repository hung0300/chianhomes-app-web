package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class HistorySourceTag {
    OFFICIAL_HISTORY,
    ANECDOTE,
    LEGEND,
    ;

    fun label(isEn: Boolean): String = when (this) {
        OFFICIAL_HISTORY -> if (isEn) "Official History" else "Chính sử"
        ANECDOTE -> if (isEn) "Anecdote" else "Giai thoại"
        LEGEND -> if (isEn) "Legend" else "Truyền thuyết"
    }
}

enum class EraGroup {
    ANCIENT,
    MEDIEVAL,
    MODERN,
    ;

    fun label(isEn: Boolean): String = when (this) {
        ANCIENT -> if (isEn) "Founding" else "Dựng nước"
        MEDIEVAL -> if (isEn) "Dynasties" else "Trung đại"
        MODERN -> if (isEn) "Modern" else "Cận – Hiện đại"
    }
}

enum class HeritageRegion {
    HOA_LU,
    NORTH,
    CENTRAL,
    SOUTH,
    ;

    fun label(isEn: Boolean): String = when (this) {
        HOA_LU -> if (isEn) "Hoa Lu – NB" else "Hoa Lư – NB"
        NORTH -> if (isEn) "North" else "Miền Bắc"
        CENTRAL -> if (isEn) "Central" else "Miền Trung"
        SOUTH -> if (isEn) "South" else "Miền Nam"
    }
}

data class HistoryChapter(
    val id: String,
    val orderLabel: String,
    val yearSpan: String,
    val titleVi: String,
    val titleEn: String,
    val capitalVi: String,
    val capitalEn: String,
    val summaryVi: String,
    val summaryEn: String,
    val storyVi: String,
    val storyEn: String,
    val vietnamEventVi: String,
    val vietnamEventEn: String,
    val worldEventVi: String,
    val worldEventEn: String,
    val keyHighlightVi: String,
    val keyHighlightEn: String,
    val eraGroup: EraGroup = EraGroup.MEDIEVAL,
    val highlightHoaLu: Boolean = false,
    @DrawableRes val imageRes: Int,
    val galleryImages: List<Int> = listOf(imageRes),
)

data class HistoricalFigure(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val dynastyVi: String,
    val dynastyEn: String,
    val years: String,
    val roleVi: String,
    val roleEn: String,
    val sourceTag: HistorySourceTag,
    val bioVi: String,
    val bioEn: String,
    val sourceNoteVi: String,
    val sourceNoteEn: String,
    val highlightHoaLu: Boolean = false,
    @DrawableRes val imageRes: Int,
    val galleryImages: List<Int> = listOf(imageRes),
)

data class HeritageSiteArtifact(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val locationVi: String,
    val locationEn: String,
    val periodVi: String,
    val periodEn: String,
    val descriptionVi: String,
    val descriptionEn: String,
    val observationTipVi: String,
    val observationTipEn: String,
    val region: HeritageRegion,
    val isNationalTreasure: Boolean,
    val mapX: Float,
    val mapY: Float,
    @DrawableRes val imageRes: Int,
    val galleryImages: List<Int> = listOf(imageRes),
) {
    val isHoaLuNinhBinh: Boolean get() = region == HeritageRegion.HOA_LU
}

data class HistoryQuizQuestion(
    val id: String,
    val questionVi: String,
    val questionEn: String,
    val optionsVi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationVi: String,
    val explanationEn: String,
    val isHoaLuTopic: Boolean = false,
)

object VietnamHistoryData {
    val chapters: List<HistoryChapter> = VietnamHistoryChaptersData.chapters
    val figures: List<HistoricalFigure> = VietnamHistoryFiguresData.figures
    val sitesAndArtifacts: List<HeritageSiteArtifact> = VietnamHistoryHeritageData.sitesAndArtifacts
    val quizQuestions: List<HistoryQuizQuestion> = VietnamHistoryHeritageData.quizQuestions
}
