package dev.lonean.vexmineplus.client.emotes.duo

import dev.lonean.vexmineplus.client.network.http.responses.SharedEmotePrivacy

enum class DuoEmoteRequests(internal val privacy: SharedEmotePrivacy) {
    EVERYONE(SharedEmotePrivacy.Everyone),
    FRIENDS(SharedEmotePrivacy.Friends),
    NOBODY(SharedEmotePrivacy.Nobody);

    companion object {
        fun of(privacy: SharedEmotePrivacy): DuoEmoteRequests = entries.firstOrNull { it.privacy == privacy } ?: EVERYONE
    }
}
