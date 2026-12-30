package de.chatgpt.localskinchanger.mixin;

import de.chatgpt.localskinchanger.SkinStore;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void localskinchanger$replacePlayerSkin(PlayerLikeEntity player, PlayerEntityRenderState state,
                                                    float tickProgress, CallbackInfo callbackInfo) {
        if (!(player instanceof PlayerEntity playerEntity) || state.skinTextures == null) return;
        String playerName = playerEntity.getGameProfile().getName();
        Identifier localTexture = SkinStore.getTextureForPlayer(playerName, state.skinTextures);
        if (localTexture == null) return;

        SkinTextures current = state.skinTextures;
        AssetInfo.TextureAssetInfo localBody = new AssetInfo.TextureAssetInfo(localTexture, localTexture);
        state.skinTextures = new SkinTextures(
                localBody,
                current.cape(),
                current.elytra(),
                current.model(),
                false
        );
    }
}
