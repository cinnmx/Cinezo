package com.example.data.sources

internal data class InternalStreamSource(
    val id: String,
    val movieUrlTemplate: String,
    val tvUrlTemplate: String,
    val sandboxed: Boolean,
    val adFreePriority: Boolean
)

/**
 * User-facing opaque stream option with zero technical details exposed.
 */
data class StreamOption(
    val index: Int,
    val sourceId: String
) {
    fun label(isArabic: Boolean): String = if (isArabic) {
        if (index == 0) "البث الرئيسي" else "بث بديل ${index + 1}"
    } else {
        if (index == 0) "Primary Stream" else "Stream ${index + 1}"
    }
}

object StreamingSourceCatalog {

    // Ordered with ad-free and fastest reliable sources first.
    // All 32 sources from the specification are preserved internally without exposing technical metadata.
    private val sources = listOf(
        InternalStreamSource(
            id = "cinezo",
            movieUrlTemplate = "https://player.cinezo.live/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://player.cinezo.live/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = true,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "helium",
            movieUrlTemplate = "https://nxsha.space/embed/movie/{tmdbId}?lang=hi&sub=en&disable_app_ad=true&server=MhPly-[Multi-Lang]",
            tvUrlTemplate = "https://nxsha.space/embed/tv/{tmdbId}/{season}/{episode}?lang=hi&sub=en&disable_app_ad=true&server=MhPly-[Multi-Lang]",
            sandboxed = true,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "vidbolt",
            movieUrlTemplate = "https://vidbolt.pro/movie/{tmdbId}",
            tvUrlTemplate = "https://vidbolt.pro/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "vidfast",
            movieUrlTemplate = "https://vidfast.vc/movie/{tmdbId}",
            tvUrlTemplate = "https://vidfast.vc/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "vidlink",
            movieUrlTemplate = "https://vidlink.pro/movie/{tmdbId}",
            tvUrlTemplate = "https://vidlink.pro/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "vidcore",
            movieUrlTemplate = "https://vidcore.org/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidcore.org/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = true
        ),
        InternalStreamSource(
            id = "vidsrc_me",
            movieUrlTemplate = "https://vidsrc.me/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.me/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "smashystream",
            movieUrlTemplate = "https://embed.smashystream.com/playere.php?tmdb={tmdbId}",
            tvUrlTemplate = "https://embed.smashystream.com/playere.php?tmdb={tmdbId}&season={season}&episode={episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "nontongo",
            movieUrlTemplate = "https://www.nontongo.win/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://www.nontongo.win/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "videasy",
            movieUrlTemplate = "https://player.videasy.net/movie/{tmdbId}",
            tvUrlTemplate = "https://player.videasy.net/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidlove",
            movieUrlTemplate = "https://player.vidlove.cc/embed/movie/{tmdbId}?autoplay=true&nextbutton=true&download=true",
            tvUrlTemplate = "https://player.vidlove.cc/embed/tv/{tmdbId}/{season}/{episode}?autoplay=true&nextbutton=true&download=true",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "autoembed",
            movieUrlTemplate = "https://player.autoembed.cc/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://player.autoembed.cc/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "multiembed",
            movieUrlTemplate = "https://multiembed.mov/?video_id={tmdbId}&tmdb=1",
            tvUrlTemplate = "https://multiembed.mov/?video_id={tmdbId}&tmdb=1&s={season}&e={episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_to",
            movieUrlTemplate = "https://vidsrc.to/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.to/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "embed_su",
            movieUrlTemplate = "https://embed.su/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://embed.su/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "two_embed",
            movieUrlTemplate = "https://www.2embed.cc/embed/{tmdbId}",
            tvUrlTemplate = "https://www.2embed.cc/embedtv/{tmdbId}&s={season}&e={episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "moviesapi",
            movieUrlTemplate = "https://moviesapi.club/movie/{tmdbId}",
            tvUrlTemplate = "https://moviesapi.club/tv/{tmdbId}-{season}-{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_pro",
            movieUrlTemplate = "https://vidsrc.pro/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.pro/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_cc",
            movieUrlTemplate = "https://vidsrc.cc/v2/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.cc/v2/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_icu",
            movieUrlTemplate = "https://vidsrc.icu/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.icu/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidify",
            movieUrlTemplate = "https://player.vidify.top/embed/movie/{tmdbId}?autoplay=true",
            tvUrlTemplate = "https://player.vidify.top/embed/tv/{tmdbId}/{season}/{episode}?autoplay=true",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "moviee",
            movieUrlTemplate = "https://moviee.tv/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://moviee.tv/embed/tv/{tmdbId}?s={season}&e={episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidbinge",
            movieUrlTemplate = "https://vidbinge.dev/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidbinge.dev/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vixsrc",
            movieUrlTemplate = "https://vixsrc.to/movie/{tmdbId}",
            tvUrlTemplate = "https://vixsrc.to/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "superembed",
            movieUrlTemplate = "https://superembed.stream/movie?tmdb=1&id={tmdbId}",
            tvUrlTemplate = "https://superembed.stream/tv?tmdb=1&id={tmdbId}&season={season}&episode={episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_rip",
            movieUrlTemplate = "https://vidsrc.rip/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.rip/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_net",
            movieUrlTemplate = "https://vidsrc.net/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.net/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "autoembed_co",
            movieUrlTemplate = "https://autoembed.co/movie/tmdb/{tmdbId}",
            tvUrlTemplate = "https://autoembed.co/tv/tmdb/{tmdbId}-{season}-{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "warezcdn",
            movieUrlTemplate = "https://embed.warezcdn.link/movie/{tmdbId}",
            tvUrlTemplate = "https://embed.warezcdn.link/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_in",
            movieUrlTemplate = "https://vidsrc.in/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.in/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "vidsrc_pm",
            movieUrlTemplate = "https://vidsrc.pm/embed/movie/{tmdbId}",
            tvUrlTemplate = "https://vidsrc.pm/embed/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        ),
        InternalStreamSource(
            id = "cinejoy",
            movieUrlTemplate = "https://cinejoy.pk/watch/movie/{tmdbId}",
            tvUrlTemplate = "https://cinejoy.pk/watch/tv/{tmdbId}/{season}/{episode}",
            sandboxed = false,
            adFreePriority = false
        )
    )

    val streamOptions: List<StreamOption> = sources.mapIndexed { index, src ->
        StreamOption(index = index, sourceId = src.id)
    }

    // Prioritized subset for fast offline stream sniffing
    val downloadResolverOrder: List<String> = listOf(
        "vidlove", "cinezo", "vidcore", "vidlink", "vidfast", "vidbolt",
        "videasy", "vixsrc", "vidify", "vidbinge", "embed_su", "vidsrc_cc", "vidsrc_me"
    )

    internal fun buildUrl(
        sourceIndex: Int,
        tmdbId: Int,
        season: Int?,
        episode: Int?
    ): String {
        val source = sources.getOrElse(sourceIndex) { sources.first() }
        return buildUrlForSource(source, tmdbId, season, episode)
    }

    internal fun buildUrlById(
        sourceId: String,
        tmdbId: Int,
        season: Int?,
        episode: Int?
    ): String? {
        val source = sources.firstOrNull { it.id == sourceId } ?: return null
        return buildUrlForSource(source, tmdbId, season, episode)
    }

    private fun buildUrlForSource(
        source: InternalStreamSource,
        tmdbId: Int,
        season: Int?,
        episode: Int?
    ): String {
        return if (season != null && episode != null) {
            source.tvUrlTemplate
                .replace("{tmdbId}", tmdbId.toString())
                .replace("{season}", season.toString())
                .replace("{episode}", episode.toString())
        } else {
            source.movieUrlTemplate.replace("{tmdbId}", tmdbId.toString())
        }
    }

    fun buildYoutubeTrailerUrl(youtubeKey: String): String {
        return "https://www.youtube-nocookie.com/embed/$youtubeKey?autoplay=1&controls=1&modestbranding=1&rel=0&iv_load_policy=3&enablejsapi=1"
    }
}
