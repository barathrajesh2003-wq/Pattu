package com.example.data.model

enum class LanguageCategory(
    val id: String,
    val nativeLabel: String,
    val englishLabel: String,
    val countryCode: String,
    val discoveryQueries: List<String>
) {
    ALL(
        id = "all",
        nativeLabel = "All",
        englishLabel = "Global Mix",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Anirudh Ravichander",
            "Arijit Singh",
            "The Weeknd",
            "Sid Sriram",
            "Sushin Shyam",
            "BTS"
        )
    ),
    MY_REPO(
        id = "repo",
        nativeLabel = "SONG Repo",
        englishLabel = "GitHub Crate",
        countryCode = "IN",
        discoveryQueries = emptyList()
    ),
    TAMIL(
        id = "tamil",
        nativeLabel = "தமிழ்",
        englishLabel = "Tamil",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Anirudh Ravichander tamil",
            "A.R. Rahman tamil",
            "Yuvan Shankar Raja",
            "Ilaiyaraaja"
        )
    ),
    HINDI(
        id = "hindi",
        nativeLabel = "हिन्दी",
        englishLabel = "Hindi",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Arijit Singh",
            "Pritam bollywood",
            "Shreya Ghoshal",
            "Vishal Mishra"
        )
    ),
    ENGLISH(
        id = "english",
        nativeLabel = "English",
        englishLabel = "English",
        countryCode = "US",
        discoveryQueries = listOf(
            "The Weeknd",
            "Dua Lipa",
            "Coldplay",
            "Billie Eilish"
        )
    ),
    TELUGU(
        id = "telugu",
        nativeLabel = "తెలుగు",
        englishLabel = "Telugu",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Sid Sriram telugu",
            "Devi Sri Prasad",
            "Thaman S",
            "Anirudh telugu"
        )
    ),
    MALAYALAM(
        id = "malayalam",
        nativeLabel = "മലയാളം",
        englishLabel = "Malayalam",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Sushin Shyam",
            "Hesham Abdul Wahab",
            "Vineeth Sreenivasan",
            "K.S. Chithra malayalam"
        )
    ),
    PUNJABI(
        id = "punjabi",
        nativeLabel = "ਪੰਜਾਬੀ",
        englishLabel = "Punjabi",
        countryCode = "IN",
        discoveryQueries = listOf(
            "Diljit Dosanjh",
            "AP Dhillon",
            "Karan Aujla"
        )
    ),
    KOREAN(
        id = "korean",
        nativeLabel = "한국어",
        englishLabel = "K-Pop",
        countryCode = "KR",
        discoveryQueries = listOf(
            "BTS",
            "BLACKPINK",
            "NewJeans"
        )
    ),
    SPANISH(
        id = "spanish",
        nativeLabel = "Español",
        englishLabel = "Spanish",
        countryCode = "ES",
        discoveryQueries = listOf(
            "Bad Bunny",
            "Rosalia",
            "Shakira"
        )
    )
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val language: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationMs: Long,
    val localAudioPath: String? = null,
    val localArtworkPath: String? = null,
    val fileSizeBytes: Long = 0L,
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val isLocalImport: Boolean = false,
    val downloadedAt: Long = 0L
) {
    val hasValidLocalAudio: Boolean
        get() = !localAudioPath.isNullOrBlank() && java.io.File(localAudioPath).exists()

    val effectiveArtworkModel: Any?
        get() = when {
            !localArtworkPath.isNullOrBlank() && java.io.File(localArtworkPath).exists() ->
                java.io.File(localArtworkPath)
            artworkUrl.isNotBlank() -> artworkUrl
            else -> null
        }
}

sealed interface DownloadStatus {
    data object Idle : DownloadStatus
    data class Downloading(val progress: Float) : DownloadStatus
    data object Completed : DownloadStatus
    data class Failed(val message: String) : DownloadStatus
}
