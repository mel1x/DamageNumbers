package dev.melix.damagenumbers.client.mixin;

import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FontTexture.class)
abstract class FontTextureMixin {
    @Shadow @Final private boolean colored;
    @Shadow @Final private Identifier textureId;

    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/SamplerCache;getRepeat(Lcom/mojang/renderpearl/api/textures/FilterMode;)Lcom/mojang/renderpearl/api/textures/GpuSampler;"
            ),
            index = 0
    )
    private FilterMode damageNumbers$enableSmoothFontSampling(FilterMode original) {
        if (!colored && textureId.toString().contains("damage-numbers")) {
            return FilterMode.LINEAR;
        }
        return original;
    }
}
