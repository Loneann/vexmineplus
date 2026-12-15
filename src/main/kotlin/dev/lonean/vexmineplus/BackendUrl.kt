package dev.lonean.vexmineplus

enum class BackendUrl(private val defaultUrl: String) {
    PRODUCTION(Endpoints.PLUS_BACKEND),
    STAGING(Endpoints.PLUS_BACKEND_STAGING),
    LOCAL("http://localhost:8080");

    val url: String get() = OVERRIDE ?: defaultUrl

    override fun toString(): String {
        return url
    }

    companion object {
        private val OVERRIDE: String? =
            System.getProperty("vexmineplus.apiUrl")?.trim()?.takeIf { it.isNotEmpty() }?.trimEnd('/')
    }
}
