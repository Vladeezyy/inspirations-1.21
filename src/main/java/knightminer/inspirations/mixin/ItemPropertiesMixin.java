package knightminer.inspirations.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import knightminer.inspirations.common.registration.RegistryAdapter;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * Item side of {@link BlockPropertiesMixin}: the properties take the name the item is registered under; block items
 * made by the registry adapter are named as their block, other items as themselves (the 1.21.1 names). The description
 * id itself is set in {@link ItemMixin}.
 */
@Mixin(Item.Properties.class)
abstract class ItemPropertiesMixin {
  @Shadow
  @Nullable
  private ResourceKey<Item> id;

  @Inject(method = "itemIdOrThrow", at = @At("HEAD"))
  private void inspirations$pendingId(CallbackInfoReturnable<ResourceKey<Item>> cir) {
    Identifier pending = RegistryAdapter.pendingId();
    if (pending != null && (id == null || !id.identifier().equals(pending))) {
      id = ResourceKey.create(Registries.ITEM, pending);
    }
  }

  /**
   * Since 26.4 the name component is made from the properties when the components are bound, long after the item; items
   * share properties here, so each keeps its own name.
   */
  @ModifyReturnValue(method = "finalizeInitializer", at = @At("RETURN"))
  private DataComponentInitializers.Initializer<Item> inspirations$pendingName(DataComponentInitializers.Initializer<Item> initializer) {
    String name = RegistryAdapter.pendingItemDescription();
    return name == null ? initializer : initializer.add(DataComponents.ITEM_NAME, Component.translatable(name));
  }
}
