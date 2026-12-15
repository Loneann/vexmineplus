package dev.lonean.vexmineplus.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientBrandRetriever.class)
public abstract class MixinClientBrandRetriever {
    @ModifyReturnValue(method = "getClientModName", at = @At("RETURN"))
    private static String vexmineplus$vexmineClientBrand(String original) {
        // some 1.8.9 servers block "fabric" because of ViaFabricPlus
        //? if = 1.8.9
        //if ("fabric".equals(original)) return "vexmineclient";
        return "vexmineclient (" + original + ")";
    }
}
