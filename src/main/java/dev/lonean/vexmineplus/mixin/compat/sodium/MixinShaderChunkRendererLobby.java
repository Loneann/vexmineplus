package dev.lonean.vexmineplus.mixin.compat.sodium;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if sodium && < 26.2 {
/*import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat2v;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import dev.lonean.vexmineplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinShaderChunkRendererLobby {
    //? if sodium && < 26.2 {
    /*@Unique
    private static final Logger vexmineplus$LOGGER = LogManager.getLogger("VexminePlus/Lobby");
    @Unique
    private static final String vexmineplus$LOBBY_PATH = "vexmineplus_lobby/block_layer_opaque";
    @Unique
    private static final String vexmineplus$WAVE_UNIFORM = "u_PolyLobbyWave";

    @Unique
    private static boolean vexmineplus$resolved;
    @Unique
    private static @Nullable MethodHandle vexmineplus$createShader;
    @Unique
    private static @Nullable MethodHandle vexmineplus$activeProgram;

    @Unique
    private final Map<ChunkShaderOptions, GlProgram<ChunkShaderInterface>> vexmineplus$lobbyPrograms = new HashMap<>();
    @Unique
    private final IdentityHashMap<GlProgram<ChunkShaderInterface>, GlUniformFloat2v> vexmineplus$waveUniforms = new IdentityHashMap<>();

    @Unique
    private static boolean vexmineplus$resolve() {
        if (!vexmineplus$resolved) {
            vexmineplus$resolved = true;
            try {
                Method create = ShaderChunkRenderer.class.getDeclaredMethod("createShader", String.class, ChunkShaderOptions.class);
                create.setAccessible(true);
                Field active = ShaderChunkRenderer.class.getDeclaredField("activeProgram");
                active.setAccessible(true);
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                vexmineplus$activeProgram = lookup.unreflectGetter(active);
                vexmineplus$createShader = lookup.unreflect(create);
            } catch (Throwable error) {
                vexmineplus$createShader = null;
                vexmineplus$activeProgram = null;
                LobbySodiumWave.fail("Sodium's ShaderChunkRenderer has no createShader(String, ChunkShaderOptions) or activeProgram", error);
            }
        }
        return vexmineplus$createShader != null;
    }

    @Inject(method = "compileProgram(Lnet/caffeinemc/mods/sodium/client/render/chunk/shader/ChunkShaderOptions;)Lnet/caffeinemc/mods/sodium/client/gl/shader/GlProgram;", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void vexmineplus$lobbyProgram(ChunkShaderOptions options, CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir) {
        if (!LobbySodiumWave.active()) {
            return;
        }
        GlProgram<ChunkShaderInterface> program = this.vexmineplus$lobbyPrograms.get(options);
        if (program == null) {
            program = this.vexmineplus$buildLobbyProgram(options);
        }
        if (program != null) {
            cir.setReturnValue(program);
        }
    }

    @Unique
    // Sodium's createShader returns a program for the chunk shader interface
    @SuppressWarnings("unchecked")
    private @Nullable GlProgram<ChunkShaderInterface> vexmineplus$buildLobbyProgram(ChunkShaderOptions options) {
        MethodHandle createShader = vexmineplus$resolve() ? vexmineplus$createShader : null;
        if (createShader == null) {
            return null;
        }
        GlProgram<ChunkShaderInterface> program;
        GlUniformFloat2v wave;
        try {
            Object built = createShader.invoke((Object) this, vexmineplus$LOBBY_PATH, options);
            program = (GlProgram<ChunkShaderInterface>) built;
            wave = program.bindUniformOptional(vexmineplus$WAVE_UNIFORM, GlUniformFloat2v::new);
        } catch (Throwable error) {
            LobbySodiumWave.fail("building the lobby chunk program", error);
            return null;
        }
        if (wave == null || !LobbySodiumWave.active()) {
            program.delete();
            if (wave == null) {
                LobbySodiumWave.fail("the lobby chunk program has no " + vexmineplus$WAVE_UNIFORM, null);
            }
            return null;
        }
        this.vexmineplus$lobbyPrograms.put(options, program);
        this.vexmineplus$waveUniforms.put(program, wave);
        vexmineplus$LOGGER.info("Built Sodium lobby chunk program for pass {}", options.pass());
        return program;
    }

    @Inject(method = "begin", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void vexmineplus$lobbyWave(CallbackInfo ci) {
        if (this.vexmineplus$waveUniforms.isEmpty() || vexmineplus$activeProgram == null) {
            return;
        }
        Object active;
        try {
            active = vexmineplus$activeProgram.invoke((Object) this);
        } catch (Throwable error) {
            return;
        }
        GlUniformFloat2v wave = this.vexmineplus$waveUniforms.get(active);
        if (wave != null) {
            wave.set(LobbySodiumWave.seconds(), LobbySodiumWave.aim());
            LobbySodiumWave.sent();
        }
    }

    @Inject(method = "delete", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void vexmineplus$deleteLobbyPrograms(CallbackInfo ci) {
        this.vexmineplus$lobbyPrograms.values().forEach(GlProgram::delete);
        this.vexmineplus$lobbyPrograms.clear();
        this.vexmineplus$waveUniforms.clear();
    }
    *///?}
}
