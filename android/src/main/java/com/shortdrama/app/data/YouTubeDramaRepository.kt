package com.shortdrama.app.data

import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Catalog of real short dramas that are streamed from YouTube.
 *
 * Every drama / episode / clip points at a real YouTube video id. The player
 * resolves that id through the FilterTube-style InnerTube resolver, and the
 * direct MP4 sample is only used as a fallback when the resolution fails.
 */
class YouTubeDramaRepository : DramaRepository {

    private val dramas: List<Drama> = buildDramas()

    override suspend fun getHomeDramas(): List<Drama> {
        delay(600)
        return dramas
    }

    override suspend fun getDrama(id: String): Drama? {
        delay(400)
        return dramas.firstOrNull { it.id == id }
    }

    override suspend fun search(query: String): List<Drama> {
        delay(300)
        if (query.isBlank()) return emptyList()
        val lower = query.trim().lowercase()
        val terms = lower.split(" ").filter { it.isNotBlank() }
        return dramas.filter { drama ->
            terms.all { term -> drama.matches(term) }
        }
    }

    override suspend fun getClips(): List<Clip> {
        delay(300)
        return buildClips()
    }

    private fun Drama.matches(term: String): Boolean {
        if (title.lowercase().contains(term)) return true
        if (description.lowercase().contains(term)) return true
        if (categories.any { it.lowercase().contains(term) }) return true
        if (episodes.any { it.title.lowercase().contains(term) }) return true
        return false
    }

    private fun buildDramas(): List<Drama> = listOf(
        drama(
            id = "badla",
            title = "Badla",
            description = "Jab kisi ka badla lena ho toh har faisla mehnga padta hai. Is kahani mein ek aisi ladti hai jiska saamra uske hi sabse qareebi bande se ho jata hai - aur har episode mein naya twist.",
            categories = listOf("Revenge", "Drama"),
            episodes = listOf(
                EpisodeSpec("Badla - Shuruat", "t9JcuBSZUT8", 975),
                EpisodeSpec("Badla Ka Aakhri Faisla", "U4ad6xQkl-A", 5214),
                EpisodeSpec("Billionaire Boyfriend Ka Badla", "DdyBdMZUJIs", 5073),
                EpisodeSpec("Driver Nikla Billionaire", "FD3O8VG4Q0A", 6682),
            ),
        ),
        drama(
            id = "hidden-love",
            title = "Chhupa Hua Pyaar",
            description = "Pyaar chhupane wale logon ke beech se kuch rishte bante hain jo dheere dheere khatam hone wale hote hain. Chhupa hua pyaar - Episode 1 se lekar Episode 5 tak ki kahani.",
            categories = listOf("Romance", "Drama"),
            episodes = listOf(
                EpisodeSpec("Chhupa Hua Pyaar - Episode 1", "rPavUBU_IlM", 186),
                EpisodeSpec("Chhupa Hua Pyaar - Episode 2", "GCSYVU97zB0", 322),
                EpisodeSpec("Chhupa Hua Pyaar - Episode 5", "f5py8rFFm4k", 204),
                EpisodeSpec("Junoon Ishq Ka", "9dKyFn57Ovc", 589),
            ),
        ),
        drama(
            id = "billionaire-love",
            title = "Billionaire Love Story",
            description = "Contract marriage se shuru hua rishta, aur har episode mein naya naya surprise. Paisa hi asli pyar nahi hota - yeh kahani uss sachai ko dikhati hai.",
            categories = listOf("Romance", "Billionaire"),
            episodes = listOf(
                EpisodeSpec("Contract With A Billionaire", "Ccfd22oXg9k", 4001),
                EpisodeSpec("Wrong Date Table", "xqtSPlIC1nc", 9205),
                EpisodeSpec("Bowl Of Noodles Ka Wada", "X3Osv6pxMKs", 6530),
            ),
        ),
        drama(
            id = "love-under-arrest",
            title = "Love Under Arrest",
            description = "Pyaar aur safai ke beech ka khel. Yahan har character apni jaan khatre mein daalta hai aur har episode ka ant hota hai ek naye sawaal ke saath.",
            categories = listOf("Romance", "Thriller"),
            episodes = listOf(
                EpisodeSpec("Love Under Arrest - Episode 1", "Mcu3GSBu0bw", 953),
                EpisodeSpec("Kahani Pehle Pyaar Ki - Episode 1", "LEQ7jFL3BKo", 1635),
                EpisodeSpec("Kahani Pehle Pyaar Ki - Episode 111", "9X9cFMrPvU0", 1350),
                EpisodeSpec("Kahani Pehle Pyaar Ki - Episode 120", "XKWcf368zPs", 1349),
            ),
        ),
        drama(
            id = "meri-sanki-dulhaniya",
            title = "Meri Sanki Dulhaniya",
            description = "Ghar ki saans aur samajh dono ki duara pehchaan rahi hai. Is family drama mein har ghar ka apna raaz hai aur har episode naya tension le kar aata hai.",
            categories = listOf("Family", "Romance"),
            episodes = listOf(
                EpisodeSpec("Meri Sanki Dulhaniya - Episode 1", "WvrgI4tGrT8", 896),
                EpisodeSpec("50 Crore Ki Car Gift", "6XA7R-E5DXk", 3615),
            ),
        ),
        drama(
            id = "great-pardafaash",
            title = "The Great Pardafaash",
            description = "Ek chhupa hua ghar, ek chhupi hui sachai aur ek garib naujawan jise koi pehchan nahi paata. Hidden heir, love aur betrayal - teenon ka khel.",
            categories = listOf("Mystery", "Drama"),
            episodes = listOf(
                EpisodeSpec("The Great Pardafaash", "53d7u4ZU0UQ", 1145),
                EpisodeSpec("Unspoken Truth", "GbKr9fiuDWA", 5216),
            ),
        ),
        drama(
            id = "jadui-healer",
            title = "Jadui Healer",
            description = "Ek healer jise duniya jaanti hai, magar uska apna ilaaj koi nahi jaanta. Fantasy aur drama ka yeh combination har episode mein naya raaz kholta hai.",
            categories = listOf("Fantasy", "Drama"),
            episodes = listOf(
                EpisodeSpec("Jadui Healer - Full Episodes", "kUOhLanxyi4", 5664),
                EpisodeSpec("Baatein", "jr6hcfUy71g", 1236),
            ),
        ),
        drama(
            id = "raja-sahab",
            title = "Raja Sahab",
            description = "Raja ya bhikari - yeh sawaal har pal ka hai. Is kahani mein ek aadmi apni pehchaan se lekar jugal jiya hai aur har episode mein naya khela hota hai.",
            categories = listOf("Drama", "Family"),
            episodes = listOf(
                EpisodeSpec("Raja Sahab - Full Episode", "gu73lzGzWIc", 3388),
            ),
        ),
        drama(
            id = "anika-shivaay",
            title = "Anika aur Shivaay",
            description = "Ek sweet rom com jisme ghar ke do logon ke beech pyaar bhi hai aur maze bhi. Har scene mein hansi aur thodi si tangi dono.",
            categories = listOf("Comedy", "Romance"),
            episodes = listOf(
                EpisodeSpec("Anika aur Shivaay - Episode 1", "BDPHfe1w4AA", 1769),
                EpisodeSpec("A Saree Story", "HaE_GR7Yx30", 931),
            ),
        ),
        drama(
            id = "crorepati-peon",
            title = "Crorepati Peon",
            description = "Ek chhota sa peon, aur uske haath mein crore ka hisaab. Comedy aur drama ka yeh andaaz dikhata hai ki kismat bhi kabhi kabhi galti kar deti hai.",
            categories = listOf("Comedy", "Drama"),
            episodes = listOf(
                EpisodeSpec("Crorepati Peon - Full Episode", "Lo23qbgMBXo", 4359),
                EpisodeSpec("Part 2", "MNrP6qrLwz0", 2170),
                EpisodeSpec("Instant Khichdi - Episode 2", "TIOMNWALfVg", 1184),
            ),
        ),
        drama(
            id = "garib-badla",
            title = "Garib Ka Badla",
            description = "Insult ka badla lene ke liye jo kuch bhi ho jaaye. Garib aur ameer ke beech ka yeh khel har episode mein tez hota hai.",
            categories = listOf("Thriller", "Drama"),
            episodes = listOf(
                EpisodeSpec("Garib Samajh Ke Kiya Insult", "5M3k1nkTbLQ", 5851),
                EpisodeSpec("Tera Boss Mera Naukar", "7POsGbC1YD8", 5000),
                EpisodeSpec("Time Travel To Age 20", "RelkqqEgWiI", 7319),
            ),
        ),
        drama(
            id = "khaani",
            title = "Khaani",
            description = "Ek khaani jisme rishton ka kharcha hai aur har khaane ke saath naya sachai ka parda khulta hai.",
            categories = listOf("Family", "Drama"),
            episodes = listOf(
                EpisodeSpec("Khaani - Best Scene", "Y13AbkllBfY", 287),
                EpisodeSpec("Jaadui Gufa Mein Duniya", "WBHBfUNEIso", 1235),
            ),
        ),
        drama(
            id = "obsession",
            title = "Obsession",
            description = "Jab pyaar sirf pyaar na rahe. Is thriller mein har character apni obsession ka qaid ban jata hai aur har scene mein suspense badhta hai.",
            categories = listOf("Thriller", "Crime"),
            episodes = listOf(
                EpisodeSpec("Obsession - A Short Film", "J2Ev52QVtaQ", 1050),
                EpisodeSpec("Sorry - Hindi Drama Short Film", "ZemzCajR_9Y", 1144),
            ),
        ),
    )

    private fun buildClips(): List<Clip> = listOf(
        clip("c1", "hidden-love", "Pehla Pyaar", "rPavUBU_IlM", 186, 1_284_000),
        clip("c2", "hidden-love", "Chhupa Hua Pyaar", "GCSYVU97zB0", 322, 843_000),
        clip("c3", "hidden-love", "Aakhri Sachchai", "f5py8rFFm4k", 204, 512_000),
        clip("c4", "great-pardafaash", "Junoon Ishq Ka", "9dKyFn57Ovc", 589, 2_100_000),
        clip("c5", "khaani", "Khaani Ka Best Scene", "Y13AbkllBfY", 287, 760_000),
        clip("c6", "love-under-arrest", "Rishqiyaan", "x1Iu53oDz2Y", 586, 1_640_000),
        clip("c7", "billionaire-love", "Runaway Wife", "SHA-x9h1pyk", 560, 940_000),
        clip("c8", "anika-shivaay", "Manoharji Ki Nimmi", "fJeKTc9sbDs", 804, 1_120_000),
        clip("c9", "crorepati-peon", "Kuch Toh Gadbad Hai", "iU5vbodePBY", 817, 690_000),
        clip("c10", "anika-shivaay", "A Saree Story", "HaE_GR7Yx30", 931, 1_380_000),
        clip("c11", "meri-sanki-dulhaniya", "Modern Parivaar", "-PwumQ6UlYE", 870, 470_000),
        clip("c12", "crorepati-peon", "Instant Khichdi", "TIOMNWALfVg", 1184, 1_760_000),
        clip("c13", "obsession", "Sorry", "ZemzCajR_9Y", 1144, 620_000),
        clip("c14", "garib-badla", "Pintu", "eXspc58hyMI", 1715, 1_910_000),
        clip("c15", "jadui-healer", "Baatein", "jr6hcfUy71g", 1236, 880_000),
        clip("c16", "anika-shivaay", "Anika aur Shivaay", "BDPHfe1w4AA", 1769, 2_350_000),
        clip("c17", "jadui-healer", "Jaadui Gufa Mein Duniya", "WBHBfUNEIso", 1235, 1_050_000),
        clip("c18", "great-pardafaash", "The Great Pardafaash", "53d7u4ZU0UQ", 1145, 1_480_000),
    )

    private fun drama(
        id: String,
        title: String,
        description: String,
        categories: List<String>,
        episodes: List<EpisodeSpec>,
    ): Drama = Drama(
        id = id,
        title = title,
        description = description,
        thumbnailUrl = thumbnail(episodes.first().videoId),
        categories = categories,
        episodes = episodes.mapIndexed { index, spec ->
            Episode(
                id = "$id-ep${index + 1}",
                dramaId = id,
                number = index + 1,
                title = spec.title,
                videoUrl = fallbackUrl(index),
                durationSec = spec.durationSec,
                thumbnailUrl = thumbnail(spec.videoId),
                youtubeVideoId = spec.videoId,
            )
        },
    )

    private data class EpisodeSpec(
        val title: String,
        val videoId: String,
        val durationSec: Int,
    )

    private fun clip(
        id: String,
        dramaId: String,
        title: String,
        videoId: String,
        durationSec: Int,
        likeCount: Int,
    ): Clip = Clip(
        id = id,
        dramaId = dramaId,
        title = title,
        videoUrl = fallbackUrl(abs(id.hashCode())),
        durationSec = durationSec,
        likeCount = likeCount,
        thumbnailUrl = thumbnail(videoId),
        youtubeVideoId = videoId,
    )

    private fun thumbnail(videoId: String): String = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

    private fun fallbackUrl(seed: Int): String = SampleVideos[seed % SampleVideos.size]

    private companion object {
        val SampleVideos = listOf(
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
        )
    }
}
