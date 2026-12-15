package dev.lonean.vexmineplus.client

enum class CosmeticSounds(private val label: String) {
    OFF("Off"),

    OWN("Own"),

    EVERYONE("Everyone");

    override fun toString(): String = label
}
