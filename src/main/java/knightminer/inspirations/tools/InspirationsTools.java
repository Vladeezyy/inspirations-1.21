package knightminer.inspirations.tools;

import knightminer.inspirations.Inspirations;
import knightminer.inspirations.common.ModuleBase;
import knightminer.inspirations.tools.block.RedstoneChargeBlock;
import knightminer.inspirations.tools.capability.DimensionCompass;
import knightminer.inspirations.tools.entity.RedstoneArrow;
import knightminer.inspirations.tools.item.DimensionCompassItem;
import knightminer.inspirations.tools.item.RedstoneArrowItem;
import knightminer.inspirations.tools.item.RedstoneChargerItem;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import knightminer.inspirations.tools.dispenser.PlaceRedstoneChargeBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import knightminer.inspirations.common.registration.BlockRegistryAdapter;
import knightminer.inspirations.common.registration.EntityTypeRegistryAdapter;
import knightminer.inspirations.common.registration.ItemRegistryAdapter;

public class InspirationsTools extends ModuleBase {
  // items
  public static Item lock;
  public static Item key;
  public static Item redstoneCharger;
  public static Item northCompass;
  public static Item barometer;
  public static Item photometer;
  public static ArrowItem redstoneArrow;

  // The "undyed" compass is White.
  public static Item dimensionCompass;

  // blocks
  public static Block redstoneCharge;

  public static EntityType<RedstoneArrow> entRSArrow;

  @SubscribeEvent
  public void setup(FMLCommonSetupEvent event) {
    NeoForge.EVENT_BUS.register(ToolsEvents.class);
    DimensionCompass.register();
  }

  @SubscribeEvent
  public void register(RegisterEvent event) {
    event.register(Registries.BLOCK, helper -> {
      BlockRegistryAdapter registry = new BlockRegistryAdapter(helper);
      redstoneCharge = registry.make(() -> new RedstoneChargeBlock(
        Block.Properties.of().mapColor(MapColor.NONE).pushReaction(PushReaction.POPPED).strength(0).lightLevel((state) -> 2)
      ), "redstone_charge");
    });
    event.register(Registries.ITEM, helper -> {
      ItemRegistryAdapter registry = new ItemRegistryAdapter(helper);
      Item.Properties props = new Item.Properties();

      redstoneArrow = registry.make(() -> new RedstoneArrowItem(new Item.Properties().dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)), "charged_arrow");
      redstoneCharger = registry.make(() -> new RedstoneChargerItem(new Item.Properties().durability(120).repairable(Items.REDSTONE)
        .dispensed(ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Inspirations.getResource("redstone_charger")))), "redstone_charger");

      lock = registry.register(props, "lock");
      key = registry.register(props, "key");

      northCompass = registry.register(props, "north_compass");
      barometer = registry.register(props, "barometer");
      photometer = registry.register(props, "photometer");
      dimensionCompass = registry.make(() -> new DimensionCompassItem(props), "dimension_compass");
      // the enchantable shield of 1.20 replaced the vanilla item; NeoForge cannot, ShieldItemMixin does it
    });
    event.register(Registries.ENTITY_TYPE, helper -> {
      EntityTypeRegistryAdapter registry = new EntityTypeRegistryAdapter(helper);
      entRSArrow = registry.register(EntityType.Builder
                                         .<RedstoneArrow>of(RedstoneArrow::new, MobCategory.MISC)
                                         .sized(0.5F, 0.5F)
                                         .clientTrackingRange(4)
                                         .updateInterval(20),
                                     "redstone_arrow");
    });
    event.register(Registries.DISPENSE_BEHAVIOR_TYPE, helper -> helper.register(Inspirations.getResource("place_redstone_charge"), PlaceRedstoneChargeBehavior.MAP_CODEC));
    // enchantments are data in 1.21: which items take them is in the mixins (AxeItemMixin, ShieldItemMixin, EnchantmentMixin)
    DimensionCompass.registerAttachment(event);
  }
}
