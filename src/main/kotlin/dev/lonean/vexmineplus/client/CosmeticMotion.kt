package dev.lonean.vexmineplus.client

enum class CosmeticMotion(private val label: String) {
    FULL("Full"),

    REDUCED("Reduced"),

    OFF("Off");

    override fun toString(): String = label
}
