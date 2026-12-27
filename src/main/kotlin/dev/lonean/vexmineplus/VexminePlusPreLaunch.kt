package dev.lonean.vexmineplus

import dev.lonean.vexmineplus.client.VexminePlusSentry
import dev.lonean.vexmineplus.compat.ModConfigDefaults

//? if fabric || ornithe {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

//? if fabric || ornithe {
class VexminePlusPreLaunch : PreLaunchEntrypoint {
//?} else
/*class VexminePlusPreLaunch {*/

    //? if fabric || ornithe {
    override
    //?}
    fun onPreLaunch() {
        VexminePlusSentry.markGameThread()
        VexminePlusSentry.initialize()
        ModConfigDefaults.apply()
    }
}
