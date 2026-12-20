package com.shortdrama.app.data

import kotlinx.coroutines.delay

private const val VIDEO_BASE = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample"

// Real YouTube videos used by the FilterTube-style stream resolver.
private val YouTubeSamples = listOf(
    "aqz-KE-bpKQ",
    "jNQXAC9IVRw",
    "9bZkp7q19f0",
    "kJQP7kiw5Fk",
    "dQw4w9WgXcQ",
    "L_jWHffIx5E",
)

private val SampleVideos = listOf(
    "$VIDEO_BASE/BigBuckBunny.mp4",
    "$VIDEO_BASE/ElephantsDream.mp4",
    "$VIDEO_BASE/ForBiggerBlazes.mp4",
    "$VIDEO_BASE/ForBiggerFun.mp4",
    "$VIDEO_BASE/ForBiggerJoyrides.mp4",
    "$VIDEO_BASE/Sintel.mp4",
)

class MockDramaRepository : DramaRepository {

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
        val lower = query.lowercase()
        return dramas.filter {
            it.title.lowercase().contains(lower) ||
                it.description.lowercase().contains(lower) ||
                it.categories.any { category -> category.lowercase().contains(lower) }
        }
    }

    override suspend fun getClips(): List<Clip> {
        delay(300)
        return buildClips()
    }

    private fun buildDramas(): List<Drama> {
        val specs = listOf(
            DramaSpec(
                id = "gumnaam-arabpati",
                title = "Gumnaam Arabpati",
                description = "Yeh kahani hai Rudra Shekhawat ki, ek powerful businessman jo apni past se bhaga hua apna naya savera banana chahta hai. Purani dushmani, naye rishte aur har pal ka koi na koi twist.",
                categories = listOf("Romance", "Drama"),
                episodeTitles = listOf(
                    "Badnaam Pehla Pehla",
                    "Bahu Wali Baat",
                    "Sachchai Ka Bojh",
                    "Sasural Ka Andhera",
                    "Intezaar Ki Raat",
                ),
            ),
            DramaSpec(
                id = "kismat-hack",
                title = "Kismat Hack",
                description = "The female lead of a tragedy novel is a genius hacker who can break any system - but the one system she cannot break is her own family's past and the secrets buried inside it.",
                categories = listOf("Mystery", "Thriller"),
                episodeTitles = listOf(
                    "Login Kuchh Bhi Ho Sakta Hai",
                    "Code Ka Raaz",
                    "Offline Bhi Online",
                    "Trace Back",
                    "Last Login",
                    "System Crash",
                ),
            ),
            DramaSpec(
                id = "mujhse-shaadi-karne-wala-kaun-tha",
                title = "Mujhse Shaadi Karne Wala Kaun Tha?",
                description = "Mujhse Shaadi Karne Wala Kaun Tha? ek kahani hai us ladki ki jisko ek ajeeb paighaam milta hai - aur har jawab uske peeche ek naya sawaal chhod jata hai.",
                categories = listOf("Mystery", "Romance"),
                episodeTitles = listOf(
                    "Anjaana Message",
                    "Sakhi Ki Saza",
                    "Aadmi Kaun?",
                    "Wada Aur Tod",
                    "Aakhri Sawaal",
                ),
            ),
            DramaSpec(
                id = "3000-crore-ka-hack",
                title = "₹3000 Crore Ka Hack",
                description = "₹3000 Crore Ka Hack ek kahani hai Anirudh ki, ek software prodigy jise ek din pata chalta hai ki uski hi company ka sabse bada system uske hi khilaf hack ho chuka hai.",
                categories = listOf("Tech", "Thriller"),
                episodeTitles = listOf(
                    "Billions Ka Bounce",
                    "Server Room",
                    "Backup Ke Niche",
                    "Number Ek",
                    "Exit Interview",
                ),
            ),
            DramaSpec(
                id = "aloo-ki-bewafai",
                title = "Aloo ki Bewafai",
                description = "Ek nukabad wale ka beta jo sapne mein sabzi bechta hai, aur uski bewafai ka raaz sabko chahiye - par sabzi bechte rehna kitna mushkil hai.",
                categories = listOf("Comedy", "Family"),
                episodeTitles = listOf(
                    "Sabzi Mandar",
                    "Aloo Ka Bazar",
                    "Rate Ki Jung",
                    "Bewafai Ka Bhes",
                    "Nayi Fasal",
                ),
            ),
            DramaSpec(
                id = "baingan-ka-badla",
                title = "Baingan ka Badla",
                description = "Ek zameen kisan ko laga ki uska baingan fasal ke saath uski zindagi bhi badal jayegi, lekin mitti ke andar chupi hui sachchai sab ko badal degi.",
                categories = listOf("Crime", "Drama"),
                episodeTitles = listOf(
                    "Beej Bota Banda",
                    "Mitti Ka Karz",
                    "Baingan Ka Badla",
                    "Sone Ki Ulti",
                    "Haar Ka Bhuja",
                    "Aakhri Fasal",
                ),
            ),
        )

        return specs.mapIndexed { index, spec ->
            val episodeCount = spec.episodeTitles.size
            val episodes = spec.episodeTitles.mapIndexed { episodeIndex, episodeTitle ->
                Episode(
                    id = "${spec.id}-ep${episodeIndex + 1}",
                    dramaId = spec.id,
                    number = episodeIndex + 1,
                    title = episodeTitle,
                    videoUrl = SampleVideos[(index + episodeIndex) % SampleVideos.size],
                    durationSec = 180 + ((index * 37 + episodeIndex * 53) % 420),
                    youtubeVideoId = YouTubeSamples[(index + episodeIndex) % YouTubeSamples.size],
                )
            }
            Drama(
                id = spec.id,
                title = spec.title,
                description = spec.description,
                thumbnailUrl = null,
                categories = spec.categories,
                episodes = episodes,
            )
        }
    }

    private fun buildClips(): List<Clip> = listOf(
        Clip("c1", "gumnaam-arabpati", "The Proposal Scene", SampleVideos[0], 1200000, YouTubeSamples[0]),
        Clip("c2", "kismat-hack", "Boss Meets Intern", SampleVideos[1], 843000, YouTubeSamples[1]),
        Clip("c3", "3000-crore-ka-hack", "Rainy Chase", SampleVideos[2], 2100000, YouTubeSamples[2]),
        Clip("c4", "mujhse-shaadi-karne-wala-kaun-tha", "First Order", SampleVideos[3], 512000, YouTubeSamples[3]),
        Clip("c5", "aloo-ki-bewafai", "Sabzi mandi", SampleVideos[4], 760000, YouTubeSamples[4]),
    )

    private data class DramaSpec(
        val id: String,
        val title: String,
        val description: String,
        val categories: List<String>,
        val episodeTitles: List<String>,
    )
}
