package dev.lonean.vexmineplus

import dev.lonean.vexmineplus.client.VexminePlusSentry
import dev.lonean.vexmineplus.compat.ModConfigDefaults

//? if fabric || ornithe {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

class VexminePlusPreLaunch
//? if fabric || ornithe {
    : PreLaunchEntrypoint
//?}
{

    //? if fabric || ornithe {
    override
    //?}
    fun onPreLaunch() {
        VexminePlusSentry.markGameThread()
        VexminePlusSentry.initialize()
        ModConfigDefaults.apply()
    }

}
