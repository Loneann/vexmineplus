package dev.lonean.vexmineplus.mixin.compat.argentum;

//? if = 1.8.9 {
/*import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import org.embeddedt.embeddium.impl.gl.device.CommandList;
import org.embeddedt.embeddium.impl.gl.shader.GlProgram;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkShaderOptions;
import org.embeddedt.embeddium.impl.render.chunk.terrain.TerrainRenderPass;
import org.lwjgl.opengl.GL20;
import dev.lonean.vexmineplus.client.lobby.LobbySodiumWave;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.ShaderChunkRenderer", remap = false)
public class MixinCeleritasShaderChunkRendererLobby {
    @Unique
    private static final String VEXMINEPLUS_LOBBY_SHADER = "vexmineplus_lobby/blocks/block_layer_opaque";

    @Unique
    private static final String VEXMINEPLUS_WAVE_UNIFORM = "u_PolyLobbyWave";

    @Unique
    private static @Nullable MethodHandle vexmineplus$createShader;

    @Unique
    private static @Nullable MethodHandle vexmineplus$activeProgram;

    @Unique
    private final Map<ChunkShaderOptions, GlProgram<?>> vexmineplus$lobbyPrograms = new HashMap<>();

    @Unique
    private final IdentityHashMap<GlProgram<?>, Integer> vexmineplus$waveUniforms = new IdentityHashMap<>();

    @Inject(method = "compileProgram(Lorg/embeddedt/embeddium/impl/render/chunk/shader/ChunkShaderOptions;)Lorg/embeddedt/embeddium/impl/gl/shader/GlProgram;", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void vexmineplus$lobbyProgram(ChunkShaderOptions options, CallbackInfoReturnable<GlProgram<?>> cir) {
        if (!LobbySodiumWave.active()) return;
        GlProgram<?> program = vexmineplus$lobbyPrograms.get(options);
        if (program == null && !vexmineplus$lobbyPrograms.containsKey(options)) {
            program = vexmineplus$build(options);
            vexmineplus$lobbyPrograms.put(options, program);
        }
        if (program != null) cir.setReturnValue(program);
    }

    @Inject(method = "begin(Lorg/embeddedt/embeddium/impl/render/chunk/terrain/TerrainRenderPass;)V", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void vexmineplus$lobbyWave(TerrainRenderPass pass, CallbackInfo ci) {
        if (vexmineplus$waveUniforms.isEmpty() || vexmineplus$activeProgram == null || !LobbySodiumWave.active()) return;
        Integer uniform;
        try {
            uniform = vexmineplus$waveUniforms.get((GlProgram<?>) vexmineplus$activeProgram.invoke((Object) this));
        } catch (Throwable error) {
            LobbySodiumWave.fail("Celeritas active program", error);
            return;
        }
        if (uniform == null) return;
        GL20.glUniform2f(uniform, LobbySodiumWave.seconds(), LobbySodiumWave.aim());
        LobbySodiumWave.sent();
    }

    @Inject(method = "delete(Lorg/embeddedt/embeddium/impl/gl/device/CommandList;)V", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void vexmineplus$deleteLobbyPrograms(CommandList commandList, CallbackInfo ci) {
        try {
            for (GlProgram<?> program : vexmineplus$lobbyPrograms.values()) {
                if (program != null) program.delete();
            }
        } catch (Throwable error) {
            LobbySodiumWave.fail("Celeritas program cleanup", error);
        }
        vexmineplus$lobbyPrograms.clear();
        vexmineplus$waveUniforms.clear();
    }

    @Unique
    private @Nullable GlProgram<?> vexmineplus$build(ChunkShaderOptions options) {
        try {
            if (vexmineplus$createShader == null) {
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                vexmineplus$activeProgram = lookup.findGetter(lookup.lookupClass(), "activeProgram", GlProgram.class);
                vexmineplus$createShader = lookup.findVirtual(lookup.lookupClass(), "createShader", MethodType.methodType(GlProgram.class, String.class, ChunkShaderOptions.class));
            }
            GlProgram<?> program = (GlProgram<?>) vexmineplus$createShader.invoke((Object) this, VEXMINEPLUS_LOBBY_SHADER, options);
            if (!LobbySodiumWave.active()) {
                program.delete();
                return null;
            }
            int uniform = GL20.glGetUniformLocation(program.handle(), VEXMINEPLUS_WAVE_UNIFORM);
            if (uniform < 0) {
                program.delete();
                LobbySodiumWave.fail("Celeritas lobby uniform", null);
                return null;
            }
            vexmineplus$waveUniforms.put(program, uniform);
            return program;
        } catch (Throwable error) {
            LobbySodiumWave.fail("Celeritas lobby program", error);
            return null;
        }
    }
}
*///?}
