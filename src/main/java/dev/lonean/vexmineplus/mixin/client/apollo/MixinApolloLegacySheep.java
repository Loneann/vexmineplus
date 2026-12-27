package dev.lonean.vexmineplus.mixin.client.apollo;

//? if = 1.8.9 {
/*import net.minecraft.client.render.entity.layer.SheepFurLayer;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import dev.lonean.vexmineplus.client.apollo.ApolloEntityEffects;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

// 1.8.9: the Apollo entity module's rainbow sheep, which vanilla draws for a sheep named "jeb_".
@Mixin(SheepFurLayer.class)
public class MixinApolloLegacySheep {
    @WrapOperation(method = "render(Lnet/minecraft/entity/living/mob/passive/animal/SheepEntity;FFFFFFF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/mob/passive/animal/SheepEntity;hasCustomName()Z"))
    private boolean vexmineplus$apolloRainbowNamed(SheepEntity sheep, Operation<Boolean> original) {
        return vexmineplus$rainbow(sheep) || original.call(sheep);
    }

    @WrapOperation(method = "render(Lnet/minecraft/entity/living/mob/passive/animal/SheepEntity;FFFFFFF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/mob/passive/animal/SheepEntity;getCustomName()Ljava/lang/String;"))
    private String vexmineplus$apolloRainbowName(SheepEntity sheep, Operation<String> original) {
        return vexmineplus$rainbow(sheep) ? "jeb_" : original.call(sheep);
    }

    @Unique
    private static boolean vexmineplus$rainbow(SheepEntity sheep) {
        return ApolloEntityEffects.isRainbowSheep(sheep.getId(), sheep.getUuid());
    }
}
*///?}
