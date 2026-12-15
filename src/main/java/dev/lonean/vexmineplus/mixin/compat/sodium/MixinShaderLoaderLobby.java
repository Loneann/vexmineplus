//~ identifier
package dev.lonean.vexmineplus.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if sodium && < 26.2 {
/*import java.util.regex.Pattern;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader;
import net.minecraft.resources.Identifier;
import dev.lonean.vexmineplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public abstract class MixinShaderLoaderLobby {
    //? if sodium && < 26.2 {
    /*@Unique
    private static final String vexmineplus$REQUEST = "vexmineplus_lobby/";
    @Unique
    private static final String vexmineplus$NAMESPACE = "vexmineplus";
    @Unique
    private static final String vexmineplus$LOBBY = "sodium_lobby/";
    @Unique
    private static final Pattern vexmineplus$CHUNK_FADE = Pattern.compile("\\bfadeFactor\\s*=\\s*([^;]*);");

    @ModifyVariable(method = "loadShader", at = @At("HEAD"), argsOnly = true, remap = false, require = 0, expect = 0)
    private static Identifier vexmineplus$lobbyShaderId(Identifier name) {
        if (!"sodium".equals(name.getNamespace()) || !name.getPath().startsWith(vexmineplus$REQUEST)) {
            return name;
        }
        return Identifier.fromNamespaceAndPath(vexmineplus$NAMESPACE, vexmineplus$LOBBY + name.getPath().substring(vexmineplus$REQUEST.length()));
    }

    @Inject(method = "getShaderSource", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void vexmineplus$lobbyShaderSource(Identifier name, CallbackInfoReturnable<String> cir) {
        if (!vexmineplus$NAMESPACE.equals(name.getNamespace()) || !name.getPath().startsWith(vexmineplus$LOBBY)) {
            return;
        }
        String file = name.getPath().substring(vexmineplus$LOBBY.length());
        String source = ShaderLoader.getShaderSource(Identifier.fromNamespaceAndPath("sodium", "blocks/" + file));
        String patched;
        if (file.endsWith(".vsh")) {
            patched = LobbySodiumWave.patchVertex(source, LobbySodiumWave.Flavour.GL);
            if (patched != null) {
                patched = vexmineplus$CHUNK_FADE.matcher(patched).replaceAll("fadeFactor = u_PolyLobbyWave.x >= 0.0 ? 1.0 : ($1);");
            }
        } else {
            patched = LobbySodiumWave.patchFragment(source, source.contains(LobbySodiumWave.Flavour.GL_DIFFUSE.getFragmentAnchor()) ? LobbySodiumWave.Flavour.GL_DIFFUSE : LobbySodiumWave.Flavour.GL);
        }
        cir.setReturnValue(patched != null ? patched : source);
    }
    *///?}
}
