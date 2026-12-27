package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import dev.lonean.vexmineplus.client.VexminePlusBadge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if < 26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(value = PlayerTabOverlay.class, priority = 1500)
public class MixinPlayerTabOverlay {
    @WrapOperation(
            //? if >= 26.1 {
            //~ if >= 26.4 'extractRenderState' -> 'extractContents'
            method = "extractContents",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            )
            //?} elif >= 1.21.8 {
            /*method = "render",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            )
            *///?} else {
            /*method = "render",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"
            )
            *///?}
    )
    //? if >= 26.1 {
    private void vexmineplus$tabBadge(
            GuiGraphicsExtractor graphics,
            Font font,
            Component name,
            int x,
            int y,
            int color,
            Operation<Void> original,
            @Local PlayerInfo info
    ) {
        int offset = 0;
        if (vexmineplus$badged(info)) {
            if (font.width(name) + VexminePlusBadge.BADGE_ADVANCE <= vexmineplus$nameColumn) {
                VexminePlusBadge.blitTab(graphics, x, y);
                offset = VexminePlusBadge.BADGE_ADVANCE;
            } else VexminePlusBadge.blitTabHead(graphics, x - VexminePlusBadge.TAB_HEAD_ADVANCE, y);
        }
        original.call(graphics, font, name, x + offset, y, color);
    }
    //?} elif >= 1.21.8 {
    /*private void vexmineplus$tabBadge(
        GuiGraphics graphics,
        Font font,
        Component name,
        int x,
        int y,
        int color,
        Operation<Void> original,
        @Local PlayerInfo info
    ) {
        int offset = 0;
        if (vexmineplus$badged(info)) {
            if (font.width(name) + VexminePlusBadge.BADGE_ADVANCE <= vexmineplus$nameColumn) {
                VexminePlusBadge.blitTab(graphics, x, y);
                offset = VexminePlusBadge.BADGE_ADVANCE;
            } else VexminePlusBadge.blitTabHead(graphics, x - VexminePlusBadge.TAB_HEAD_ADVANCE, y);
        }
        original.call(graphics, font, name, x + offset, y, color);
    }
    *///?} else {
    /*private int vexmineplus$tabBadge(
        GuiGraphics graphics,
        Font font,
        Component name,
        int x,
        int y,
        int color,
        Operation<Integer> original,
        @Local PlayerInfo info
    ) {
        int offset = 0;
        if (vexmineplus$badged(info)) {
            if (font.width(name) + VexminePlusBadge.BADGE_ADVANCE <= vexmineplus$nameColumn) {
                VexminePlusBadge.blitTab(graphics, x, y);
                offset = VexminePlusBadge.BADGE_ADVANCE;
            } else VexminePlusBadge.blitTabHead(graphics, x - VexminePlusBadge.TAB_HEAD_ADVANCE, y);
        }
        return original.call(graphics, font, name, x + offset, y, color);
    }
    *///?}

    @WrapOperation(
            //? if >= 26.1 {
            //~ if >= 26.4 'extractRenderState' -> 'extractContents'
            method = "extractContents",
            //?} else {
            /*method = "render",
            *///?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I",
                    ordinal = 0
            )
    )
    private int vexmineplus$tabBadgeWidth(Font font, FormattedText text, Operation<Integer> original, @Local PlayerInfo info) {
        int width = original.call(font, text);
        if (VexminePlusBadge.tabLayoutDirty && !vexmineplus$foundGlyphs) vexmineplus$foundGlyphs = VexminePlusBadge.usesServerGlyphs(text);
        if (vexmineplus$badged(info)) vexmineplus$badgedNameWidth = Math.max(vexmineplus$badgedNameWidth, width + VexminePlusBadge.BADGE_ADVANCE);
        return width;
    }

    @ModifyVariable(
            //? if >= 26.1 {
            //~ if >= 26.4 'extractRenderState' -> 'extractContents'
            method = "extractContents",
            //?} else {
            /*method = "render",
            *///?}
            at = @At("STORE"),
            ordinal = 0
    )
    private boolean vexmineplus$widenForBadge(boolean showHead, @Local(ordinal = 2) LocalIntRef maxNameWidth) {
        if (VexminePlusBadge.tabLayoutDirty) {
            vexmineplus$serverLayout = vexmineplus$foundGlyphs;
            vexmineplus$foundGlyphs = false;
            VexminePlusBadge.tabLayoutDirty = false;
        }
        vexmineplus$vanillaNameWidth = maxNameWidth.get();
        // boards drawn with custom glyphs are aligned to vanilla's column width
        if (!showHead || !vexmineplus$serverLayout) maxNameWidth.set(Math.max(maxNameWidth.get(), vexmineplus$badgedNameWidth));
        vexmineplus$badgedNameWidth = 0;
        return showHead;
    }

    @ModifyVariable(
            //? if >= 26.1 {
            //~ if >= 26.4 'extractRenderState' -> 'extractContents'
            method = "extractContents",
            //?} else {
            /*method = "render",
            *///?}
            at = @At("STORE"),
            ordinal = 8
    )
    private int vexmineplus$measureNameColumn(int columnWidth, @Local(ordinal = 7) int scoreWidth, @Local(ordinal = 0) boolean showHead, @Local(ordinal = 2) LocalIntRef maxNameWidth) {
        // scores are placed after the widest name, so undo the widening a screen capped column has no room for
        int overflow = (showHead ? VexminePlusBadge.TAB_HEAD_ADVANCE : 0) + maxNameWidth.get() + scoreWidth + 13 - columnWidth;
        if (overflow > 0) maxNameWidth.set(Math.max(vexmineplus$vanillaNameWidth, maxNameWidth.get() - overflow));
        // the column is vanilla's width here, so the badge may not fit
        vexmineplus$nameColumn = showHead && vexmineplus$serverLayout ? columnWidth - scoreWidth - VexminePlusBadge.TAB_HEAD_ADVANCE - 13 : Integer.MAX_VALUE;
        return columnWidth;
    }

    @Unique
    private boolean vexmineplus$foundGlyphs;

    @Unique
    private boolean vexmineplus$serverLayout;

    @Unique
    private int vexmineplus$vanillaNameWidth;

    @Unique
    private int vexmineplus$badgedNameWidth;

    @Unique
    private int vexmineplus$nameColumn;

    @Unique
    private static boolean vexmineplus$badged(PlayerInfo info) {
        return info != null && VexminePlusBadge.shouldBadgeTab(info);
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import java.util.Arrays;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Objective;
import dev.lonean.vexmineplus.client.VexminePlusBadge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = PlayerTabOverlay.class, priority = 1500)
public class MixinPlayerTabOverlay {
    @WrapOperation(
        method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I", ordinal = 0)
    )
    private int vexmineplus$tabBadgeWidth(Font font, String text, Operation<Integer> original, @Local PlayerInfo info) {
        int width = original.call(font, text);
        // every online player is measured, but only the first 80 are drawn
        if (vexmineplus$measuredRows++ >= 80) return width;
        if (VexminePlusBadge.tabLayoutDirty && !vexmineplus$foundGlyphs) vexmineplus$foundGlyphs = VexminePlusBadge.usesServerGlyphs(text);
        if (vexmineplus$badged(info)) vexmineplus$badgedNameWidth = Math.max(vexmineplus$badgedNameWidth, width + VexminePlusBadge.BADGE_ADVANCE);
        return width;
    }

    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 0)
    private boolean vexmineplus$widenForBadge(boolean showHead, @Local(ordinal = 1) LocalIntRef maxNameWidth) {
        if (VexminePlusBadge.tabLayoutDirty) {
            vexmineplus$serverLayout = vexmineplus$foundGlyphs;
            vexmineplus$foundGlyphs = false;
            VexminePlusBadge.tabLayoutDirty = false;
        }
        vexmineplus$vanillaNameWidth = maxNameWidth.get();
        // boards drawn with custom glyphs are aligned to vanilla's column width
        if (!showHead || !vexmineplus$serverLayout) maxNameWidth.set(Math.max(maxNameWidth.get(), vexmineplus$badgedNameWidth));
        vexmineplus$badgedNameWidth = 0;
        vexmineplus$measuredRows = 0;
        return showHead;
    }

    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 7)
    private int vexmineplus$measureNameColumn(int columnWidth, @Local(ordinal = 6) int scoreWidth, @Local(ordinal = 0) boolean showHead, @Local(ordinal = 1) LocalIntRef maxNameWidth) {
        // scores are placed after the widest name, so undo the widening a screen capped column has no room for
        int overflow = (showHead ? VexminePlusBadge.TAB_HEAD_ADVANCE : 0) + maxNameWidth.get() + scoreWidth + 13 - columnWidth;
        if (overflow > 0) maxNameWidth.set(Math.max(vexmineplus$vanillaNameWidth, maxNameWidth.get() - overflow));
        // the column is vanilla's width here, so the badge may not fit
        vexmineplus$nameColumn = showHead && vexmineplus$serverLayout ? columnWidth - scoreWidth - VexminePlusBadge.TAB_HEAD_ADVANCE - 13 : Integer.MAX_VALUE;
        return columnWidth;
    }

    @WrapOperation(
        method = "render",
        at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;drawWithShadow(Ljava/lang/String;FFI)I", ordinal = 1),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;drawWithShadow(Ljava/lang/String;FFI)I", ordinal = 2)
        }
    )
    private int vexmineplus$tabBadge(Font font, String text, float x, float y, int color, Operation<Integer> original, @Local PlayerInfo info) {
        int offset = 0;
        if (vexmineplus$badged(info)) {
            if (font.width(text) + VexminePlusBadge.BADGE_ADVANCE <= vexmineplus$nameColumn) {
                vexmineplus$queueBadge((int) x, (int) y, 0);
                offset = VexminePlusBadge.BADGE_ADVANCE;
            } else vexmineplus$queueBadge((int) x - VexminePlusBadge.TAB_HEAD_ADVANCE, (int) y, 1);
        }
        return original.call(font, text, x + offset, y, color);
    }

    // argentum batches the backgrounds until render returns, so draw badges after its wrapper
    @WrapMethod(method = "render", order = 2000)
    private void vexmineplus$drawBadges(int width, Scoreboard scoreboard, Objective objective, Operation<Void> original) {
        vexmineplus$badgeCount = 0;
        try {
            original.call(width, scoreboard, objective);
        } finally {
            for (int i = 0; i < vexmineplus$badgeCount; i++) {
                int x = vexmineplus$badges[i * 3];
                int y = vexmineplus$badges[i * 3 + 1];
                if (vexmineplus$badges[i * 3 + 2] != 0) VexminePlusBadge.blitTabHead(x, y);
                else VexminePlusBadge.blitTab(x, y);
            }
            vexmineplus$badgeCount = 0;
        }
    }

    @Unique
    private int[] vexmineplus$badges = new int[48];

    @Unique
    private int vexmineplus$badgeCount;

    @Unique
    private void vexmineplus$queueBadge(int x, int y, int onHead) {
        int index = vexmineplus$badgeCount++ * 3;
        if (index + 2 >= vexmineplus$badges.length) vexmineplus$badges = Arrays.copyOf(vexmineplus$badges, vexmineplus$badges.length * 2);
        vexmineplus$badges[index] = x;
        vexmineplus$badges[index + 1] = y;
        vexmineplus$badges[index + 2] = onHead;
    }

    @Unique
    private boolean vexmineplus$foundGlyphs;

    @Unique
    private boolean vexmineplus$serverLayout;

    @Unique
    private int vexmineplus$measuredRows;

    @Unique
    private int vexmineplus$vanillaNameWidth;

    @Unique
    private int vexmineplus$badgedNameWidth;

    @Unique
    private int vexmineplus$nameColumn;

    @Unique
    private static boolean vexmineplus$badged(PlayerInfo info) {
        return info != null && VexminePlusBadge.shouldBadgeTab(info);
    }
}
*///?}
