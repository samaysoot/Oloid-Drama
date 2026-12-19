package com.shortdrama.app.data

data class Drama(
    val id: String,
    val title: String,
    val genre: String,
    val episodes: Int,
    val rating: String,
    val coverUrl: String,
    val accentColor: Long,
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
    private val covers = listOf(
        "https://images.pexels.com/photos/7991378/pexels-photo-7991378.jpeg?auto=compress&cs=tinysrgb&w=800",
        "https://images.pexels.com/photos/7130475/pexels-photo-7130475.jpeg?auto=compress&cs=tinysrgb&w=800",
        "https://images.pexels.com/photos/7233777/pexels-photo-7233777.jpeg?auto=compress&cs=tinysrgb&w=800",
        "https://images.pexels.com/photos/7991579/pexels-photo-7991579.jpeg?auto=compress&cs=tinysrgb&w=800",
    )

    val dramas: List<Drama> = listOf(
        Drama("d1", "Late Night Confession", "Romance", 24, "9.2", covers[0], 0xFF8B4A2B),
        Drama("d2", "Office Contract", "Drama", 18, "8.7", covers[1], 0xFFA63D2F),
        Drama("d3", "Neon Alley Hearts", "Thriller", 32, "9.5", covers[2], 0xFF2B1A12),
        Drama("d4", "Second Chance Cafe", "Slice of life", 12, "8.9", covers[3], 0xFFE53935),
    )

    val clips: List<Clip> = listOf(
        Clip("c1", "The Proposal Scene", "Late Night Confession", 46, "1.2M"),
        Clip("c2", "Boss Meets Intern", "Office Contract", 38, "843K"),
        Clip("c3", "Rainy Chase", "Neon Alley Hearts", 52, "2.1M"),
        Clip("c4", "First Order", "Second Chance Cafe", 29, "512K"),
    )

    val downloads: List<DownloadItem> = listOf(
        DownloadItem("dl1", "Office Contract - Ep 07", 0.62f, "182 MB"),
        DownloadItem("dl2", "Rainy Chase (4K)", 0.28f, "411 MB"),
    )

    fun search(query: String): List<Drama> {
        if (query.isBlank()) return emptyList()
        val lower = query.lowercase()
        return dramas.filter {
            it.title.lowercase().contains(lower) || it.genre.lowercase().contains(lower)
        }
    }
}
