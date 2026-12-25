package knightminer.inspirations.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import knightminer.inspirations.common.Config;
import knightminer.inspirations.tweaks.client.TintedLecternRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replaces the vanilla lectern renderer by the tinted one (config tweaks.tintLecternBook). Renderers are a registry
 * since 26.4 and it takes no second entry for a vanilla id, NeoForge has no event to replace one. Runs once per
 * resource reload.
 */
@Mixin(BlockEntityRenderers.class)
public abstract class BlockEntityRenderersMixin {
  @ModifyExpressionValue(
    method = "createEntityRenderers",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"))
  private static Object inspirations$tintedLectern(Object provider, @Local BlockEntityType<?> type) {
    if (type == BlockEntityTypes.LECTERN && Config.tintLecternBook.getAsBoolean()) {
      BlockEntityRendererProvider<LecternBlockEntity, TintedLecternRenderer.State> tinted = TintedLecternRenderer::new;
      return tinted;
    }
    return provider;
  }
}
