package dev.lonean.vexmineplus.client.cosmetics.capes

enum class CapeProvider(val id: String, val displayName: String) {
    VEXMINEPLUS("vexmineplus", "VexminePlus"),
    VEXMINE_CAPES("vexmine-capes", "Vexmine Capes"),
    MOJANG("mojang", "Minecraft"),
    WYNNTILS("wynntils", "Wynntils");

    companion object {
        fun of(id: String?): CapeProvider? = entries.firstOrNull { it.id == id }
    }
}

enum class CapeTier { MANAGE, SHOW_HIDE, VIEW_ONLY }

data class CapeChoice(val provider: CapeProvider, val id: String?)
