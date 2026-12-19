package com.shortdrama.app.data

data class Drama(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String? = null,
)

data class Clip(
    val id: String,
    val title: String,
    val dramaTitle: String,
    val durationSeconds: Int,
    val views: String,
)

data class DownloadItem(
    val id: String,
    val title: String,
    val progress: Float,
    val sizeLabel: String,
)

object DramaRepository {
    val dramas: List<Drama> = listOf(
        Drama(
            id = "gumnaam-arabpati",
            title = "Gumnaam Arabpati",
            description = "Yeh kahani hai Rudra Shekhawat ki, ek powerful...",
        ),
        Drama(
            id = "kismat-hack",
            title = "Kismat Hack",
            description = "The female lead of a tragedy novel is...",
        ),
        Drama(
            id = "mujhse-shaadi-karne-wala-kaun-tha",
            title = "Mujhse Shaadi Karne Wala Kaun Tha?",
            description = "Mujhse Shaadi Karne Wala Kaun Tha? ek kahani...",
        ),
        Drama(
            id = "3000-crore-ka-hack",
            title = "₹3000 Crore Ka Hack",
            description = "₹3000 Crore Ka Hack ek kahani hai Anirudh ki, ek...",
        ),
    )

    val clips: List<Clip> = listOf(
        Clip("c1", "The Proposal Scene", "Gumnaam Arabpati", 46, "1.2M"),
        Clip("c2", "Boss Meets Intern", "Kismat Hack", 38, "843K"),
        Clip("c3", "Rainy Chase", "₹3000 Crore Ka Hack", 52, "2.1M"),
        Clip("c4", "First Order", "Mujhse Shaadi Karne Wala Kaun Tha?", 29, "512K"),
    )

    val downloads: List<DownloadItem> = listOf(
        DownloadItem("dl1", "Gumnaam Arabpati - Ep 07", 0.62f, "182 MB"),
        DownloadItem("dl2", "Rainy Chase (4K)", 0.28f, "411 MB"),
    )

    fun search(query: String): List<Drama> {
        if (query.isBlank()) return emptyList()
        val lower = query.lowercase()
        return dramas.filter {
            it.title.lowercase().contains(lower) || it.description.lowercase().contains(lower)
        }
    }
}
