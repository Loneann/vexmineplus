package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import dev.lonean.vexmineplus.client.gui.pausescreen.ClientTranslationsAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

// servers often relabel pause menu buttons with glyphs from their own font, which only the vanilla screen can draw, so
// the client's own pause menu reads translations as they'd be without the server's packs
@Mixin(ClientLanguage.class)
public class MixinClientLanguageServerPacks implements ClientTranslationsAccess {
    @Unique
    private static final ThreadLocal<Map<String, String>> vexmineplus$loadingClient = new ThreadLocal<>();

    @Unique
    private Map<String, String> vexmineplus$clientTranslations = Map.of();

    @Override
    public @Nullable String vexmineplus$clientTranslation(String key) {
        return vexmineplus$clientTranslations.get(key);
    }

    @WrapMethod(method = "loadFrom")
    private static ClientLanguage vexmineplus$collectClientTranslations(ResourceManager resourceManager, List<String> languages, boolean defaultRightToLeft, Operation<ClientLanguage> original) {
        Map<String, String> client = new HashMap<>();
        vexmineplus$loadingClient.set(client);
        try {
            ClientLanguage language = original.call(resourceManager, languages, defaultRightToLeft);
            ((MixinClientLanguageServerPacks) (Object) language).vexmineplus$clientTranslations = Map.copyOf(client);
            return language;
        } finally {
            vexmineplus$loadingClient.remove();
        }
    }

    @WrapOperation(
            method = "appendFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/locale/Language;loadFromJson(Ljava/io/InputStream;Ljava/util/function/BiConsumer;)V")
    )
    private static void vexmineplus$trackClientTranslations(InputStream stream, BiConsumer<String, String> output, Operation<Void> original, @Local Resource resource) {
        Map<String, String> client = vexmineplus$loadingClient.get();
        if (client == null || vexmineplus$fromServer(resource)) {
            original.call(stream, output);
            return;
        }
        original.call(stream, (BiConsumer<String, String>) (key, value) -> {
            output.accept(key, value);
            client.put(key, value);
        });
    }

    // pack sources are registered singletons
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private static boolean vexmineplus$fromServer(Resource resource) {
        PackSource source = resource.source().location().source();
        return source == PackSource.SERVER || source == PackSource.WORLD;
    }
}
//?}
