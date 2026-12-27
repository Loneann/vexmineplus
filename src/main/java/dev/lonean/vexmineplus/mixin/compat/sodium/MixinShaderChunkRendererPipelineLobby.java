package dev.lonean.vexmineplus.mixin.compat.sodium;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if >= 26.2 && < 26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.oit.OitStage;
//?} else {
/^import com.mojang.blaze3d.pipeline.RenderPipeline;
^///?}
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.resources.Identifier;
import dev.lonean.vexmineplus.client.lobby.LobbySodiumUniforms;
import dev.lonean.vexmineplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinShaderChunkRendererPipelineLobby {
    //? if >= 26.2 && < 26.4 {
    /*//? if >= 26.3 {
    @Unique
    private static final String vexmineplus$BUILDER = "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline$Builder;";
    @Unique
    private static final String vexmineplus$PIPELINE = "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;";
    @Unique
    private static final String vexmineplus$SNIPPETS = "[Lcom/mojang/renderpearl/api/pipeline/RenderPipeline$Snippet;";
    //?} else {
    /^@Unique
    private static final String vexmineplus$BUILDER = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;";
    @Unique
    private static final String vexmineplus$PIPELINE = "Lcom/mojang/blaze3d/pipeline/RenderPipeline;";
    @Unique
    private static final String vexmineplus$SNIPPETS = "[Lcom/mojang/blaze3d/pipeline/RenderPipeline$Snippet;";
    ^///?}
    @Unique
    private static final String vexmineplus$IDENTIFIER = "Lnet/minecraft/resources/Identifier;";
    @Unique
    private static final String vexmineplus$SHADER = "blocks/block_layer_opaque";
    @Unique
    private static final String vexmineplus$PASS = "Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/TerrainRenderPass;";
    @Unique
    private static final String vexmineplus$OIT_STAGE = "Lnet/minecraft/client/renderer/oit/OitStage;";
    @Unique
    private static final String vexmineplus$CREATE = "createShader(Ljava/lang/String;" + vexmineplus$PASS + ")" + vexmineplus$PIPELINE;
    @Unique
    private static final String vexmineplus$CREATE_OIT = "createOITShader(Ljava/lang/String;" + vexmineplus$PASS + vexmineplus$OIT_STAGE + ")Lnet/minecraft/client/renderer/oit/OitPipelineSet;";

    @Unique
    private static final Map<TerrainRenderPass, RenderPipeline> vexmineplus$programs = new HashMap<>();
    //? if >= 26.3
    @Unique private static final Map<TerrainRenderPass, OitPipelineSet> vexmineplus$oitPrograms = new HashMap<>();
    @Unique
    private static boolean vexmineplus$building;

    //? if >= 26.3 {
    @Inject(method = "compileProgram(" + vexmineplus$PASS + vexmineplus$OIT_STAGE + ")" + vexmineplus$PIPELINE, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void vexmineplus$lobbyProgram(TerrainRenderPass pass, OitStage stage, CallbackInfoReturnable<RenderPipeline> cir) {
        if (!LobbySodiumWave.active()) return;
        RenderPipeline program = LobbySodiumUniforms.ready() ? this.vexmineplus$program(pass, stage) : null;
        LobbySodiumUniforms.bound = program != null;
        if (program != null) cir.setReturnValue(program);
    }
    //?} else {
    /^@Inject(method = "compileProgram(" + vexmineplus$PASS + ")" + vexmineplus$PIPELINE, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void vexmineplus$lobbyProgram(TerrainRenderPass pass, CallbackInfoReturnable<RenderPipeline> cir) {
        if (!LobbySodiumWave.active()) return;
        RenderPipeline program = LobbySodiumUniforms.ready() ? this.vexmineplus$program(pass) : null;
        LobbySodiumUniforms.bound = program != null;
        if (program != null) cir.setReturnValue(program);
    }
    ^///?}

    //? if >= 26.3 {
    @Unique
    private @Nullable RenderPipeline vexmineplus$program(TerrainRenderPass pass, OitStage stage) {
        try {
            RenderPipeline program;
            if (stage == null) {
                program = vexmineplus$programs.get(pass);
                if (program == null) {
                    program = (RenderPipeline) this.vexmineplus$build("createShader", new Class<?>[]{String.class, TerrainRenderPass.class}, vexmineplus$SHADER, pass);
                    vexmineplus$programs.put(pass, program);
                    LobbySodiumUniforms.built(program.getLocation());
                }
            } else {
                OitPipelineSet set = vexmineplus$oitPrograms.get(pass);
                if (set == null) {
                    set = (OitPipelineSet) this.vexmineplus$build("createOITShader", new Class<?>[]{String.class, TerrainRenderPass.class, OitStage.class}, vexmineplus$SHADER, pass, stage);
                    vexmineplus$oitPrograms.put(pass, set);
                    LobbySodiumUniforms.built(set.accumulatePipeline().getLocation());
                }
                program = set.getPipeline(stage);
            }
            if (RenderSystem.getCompiledPipelineNullable(program) != null) return program;
            LobbySodiumWave.fail("Sodium lobby pipeline " + program.getLocation() + " did not compile", null);
        } catch (Throwable error) {
            LobbySodiumWave.fail("Sodium lobby pipeline", error);
        }
        return null;
    }
    //?} else {
    /^@Unique
    private @Nullable RenderPipeline vexmineplus$program(TerrainRenderPass pass) {
        try {
            RenderPipeline program = vexmineplus$programs.get(pass);
            if (program == null) {
                program = (RenderPipeline) this.vexmineplus$build("createShader", new Class<?>[]{String.class, TerrainRenderPass.class}, vexmineplus$SHADER, pass);
                vexmineplus$programs.put(pass, program);
                LobbySodiumUniforms.built(program.getLocation());
            }
            if (RenderSystem.getDevice().precompilePipeline(program).isValid()) return program;
            LobbySodiumWave.fail("Sodium lobby pipeline " + program.getLocation() + " did not compile", null);
        } catch (Throwable error) {
            LobbySodiumWave.fail("Sodium lobby pipeline", error);
        }
        return null;
    }
    ^///?}

    @Unique
    private Object vexmineplus$build(String name, Class<?>[] types, Object... args) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle handle = lookup.unreflect(lookup.lookupClass().getDeclaredMethod(name, types)).bindTo(this);
        vexmineplus$building = true;
        try {
            return handle.invokeWithArguments(args);
        } finally {
            vexmineplus$building = false;
        }
    }

    @ModifyExpressionValue(
            method = {vexmineplus$CREATE, vexmineplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = vexmineplus$PIPELINE + "builder(" + vexmineplus$SNIPPETS + ")" + vexmineplus$BUILDER),
            remap = false,
            require = 0
    )
    private RenderPipeline.Builder vexmineplus$waveGroup(RenderPipeline.Builder builder) {
        return vexmineplus$building ? builder.withBindGroupLayout(LobbySodiumUniforms.LAYOUT) : builder;
    }

    @ModifyArg(
            method = {vexmineplus$CREATE, vexmineplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = vexmineplus$BUILDER + "withLocation(" + vexmineplus$IDENTIFIER + ")" + vexmineplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier vexmineplus$location(Identifier id) {
        return vexmineplus$building ? LobbySodiumUniforms.lobbyPipelineId(id) : id;
    }

    @ModifyArg(
            method = {vexmineplus$CREATE, vexmineplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = vexmineplus$BUILDER + "withVertexShader(" + vexmineplus$IDENTIFIER + ")" + vexmineplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier vexmineplus$vertex(Identifier id) {
        return vexmineplus$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }

    @ModifyArg(
            method = {vexmineplus$CREATE, vexmineplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = vexmineplus$BUILDER + "withFragmentShader(" + vexmineplus$IDENTIFIER + ")" + vexmineplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier vexmineplus$fragment(Identifier id) {
        return vexmineplus$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }

    //? if >= 26.3 {
    @ModifyArg(
            method = vexmineplus$CREATE_OIT,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/oit/OitPipelineSet;builder(Ljava/lang/String;" + vexmineplus$BUILDER + ")Lnet/minecraft/client/renderer/oit/OitPipelineSet$Builder;"
            ),
            index = 0,
            remap = false,
            require = 0
    )
    private String vexmineplus$oitSuffix(String suffix) {
        return vexmineplus$building ? LobbySodiumUniforms.lobbySuffix(suffix) : suffix;
    }
    //?}
    *///?}
}
