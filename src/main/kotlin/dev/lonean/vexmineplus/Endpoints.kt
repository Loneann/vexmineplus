package dev.lonean.vexmineplus

/**
 * Every web address VexminePlus talks to, kept in step with VexmineClient's
 * `packages/vexmine_common/src/constants.rs`.
 *
 * TEMPORARY UPSTREAM: Lonean's data and status servers are not up yet, so the
 * featured servers, bad-mod lists, terms version, modpack changelog and service status
 * still come from Polyfrost, exactly as in VexmineClient. To switch one over, point it
 * at the Lonean address in the comment next to it.
 */
object Endpoints {
    const val PLUS_BACKEND = "https://plus.lonean.dev"
    const val PLUS_BACKEND_STAGING = "https://plus-staging.lonean.dev"

    const val TERMS = "https://lonean.dev/legal/terms"
    const val PRIVACY = "https://lonean.dev/legal/privacy"
    const val DISCORD = "https://discord.com/invite/lonean"
    const val BLOG = "https://lonean.dev/blog"
    const val BLOG_FEED = "https://lonean.dev/rss.xml"

    /** TEMPORARY: becomes https://data-v2.lonean.dev with [DATA_DIR] "/vexmine" */
    const val DATA = "https://data-v2.polyfrost.org"
    const val DATA_DIR = "/oneclient"

    /** TEMPORARY: becomes https://status.lonean.dev */
    const val STATUS_PAGE = "https://status.polyfrost.org"
    const val STATUS_HOST = "status.polyfrost.org"

    /** TEMPORARY: becomes Lonean's own copy of the modpack changelog */
    const val MODPACK_CHANGELOG =
        "https://raw.githubusercontent.com/Polyfrost/DataStorageV2/main/data/oneclient/MODPACK_CHANGELOG.md"

    /**
     * Hosts that need the user's consent to the Terms before any request. Lonean's own
     * services plus the Polyfrost ones still in temporary use above.
     */
    val GATED_DOMAINS = listOf("lonean.dev", "polyfrost.org")
}
