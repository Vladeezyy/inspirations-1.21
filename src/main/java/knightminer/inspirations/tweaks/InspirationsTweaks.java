package knightminer.inspirations.tweaks;

import net.minecraft.core.component.DataComponents;
import java.util.List;
import knightminer.inspirations.Inspirations;
import knightminer.inspirations.building.InspirationsBuilding;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumables;
import com.google.common.collect.ImmutableSet;
import knightminer.inspirations.common.InspirationsCommons;
import knightminer.inspirations.common.ModuleBase;
import knightminer.inspirations.tweaks.block.BlockCropBlock;
import knightminer.inspirations.tweaks.block.CactusCropBlock;
import knightminer.inspirations.tweaks.block.FittedCarpetBlock;
import knightminer.inspirations.tweaks.block.SugarCaneCropBlock;
import knightminer.inspirations.tweaks.block.WetHopperBlock;
import knightminer.inspirations.tweaks.util.SmoothGrowthListener;
import net.minecraft.core.dispenser.DispenseBehavior;
import knightminer.inspirations.tweaks.dispenser.PlaceAnvilBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import knightminer.inspirations.common.registration.BlockRegistryAdapter;
import knightminer.inspirations.common.registration.ItemRegistryAdapter;
import knightminer.inspirations.common.registration.EnumObject;


public class InspirationsTweaks extends ModuleBase {
  // blocks
  public static BlockCropBlock cactus;
  public static BlockCropBlock sugarCane;
  public static HopperBlock wetHopper;
  public static HopperBlock dryHopper;
  // enum
  public static EnumObject<DyeColor,FittedCarpetBlock> fitCarpets = EnumObject.empty();
  public static EnumObject<DyeColor,Block> flatCarpets = EnumObject.empty();

  // items
  public static Item sugarCaneSeeds;
  public static Item cactusSeeds;
  public static Item heartbeet;


  @SubscribeEvent
  void register(RegisterEvent event) {
    event.register(Registries.BLOCK, helper -> {
      BlockRegistryAdapter registry = new BlockRegistryAdapter(helper);

      // vanilla carpets turn into fitted carpets through a mixin (WoolCarpetBlockMixin), NeoForge cannot replace them
      EnumObject.Builder<DyeColor,Block> flatBuilder = new EnumObject.Builder<>(DyeColor.class);
      EnumObject.Builder<DyeColor,FittedCarpetBlock> fittedBuilder = new EnumObject.Builder<>(DyeColor.class);
      for (DyeColor color : DyeColor.values()) {
        Block original = InspirationsCommons.VANILLA_CARPETS.get(color);
        // named like the vanilla carpet
        Block.Properties props = Block.Properties.ofFullCopy(original).overrideDescription(original.getDescriptionId());
        flatBuilder.put(color, original);
        // bounding box messes with sprinting on stairs, so disable
        fittedBuilder.put(color, registry.make(() -> new FittedCarpetBlock(color, props.noCollision()), color.getSerializedName() + "_fitted_carpet"));
      }
      flatCarpets = flatBuilder.build();
      fitCarpets = fittedBuilder.build();

      // the vanilla hopper takes water through a mixin (HopperBlockMixin) and turns into this block
      dryHopper = (HopperBlock) Blocks.HOPPER;
      wetHopper = registry.make(() -> new WetHopperBlock(Block.Properties.ofFullCopy(Blocks.HOPPER).overrideDescription(Blocks.HOPPER.getDescriptionId())), "wet_hopper");

      cactus = registry.make(() -> new CactusCropBlock(() -> Blocks.CACTUS, BlockBehaviour.Properties.ofFullCopy(Blocks.CACTUS)), "cactus");
      sugarCane = registry.make(() -> new SugarCaneCropBlock(() -> Blocks.SUGAR_CANE, BlockBehaviour.Properties.ofFullCopy(Blocks.SUGAR_CANE)), "sugar_cane");
    });
    event.register(Registries.ITEM, helper -> {
      ItemRegistryAdapter registry = new ItemRegistryAdapter(helper);
      Item.Properties props = new Item.Properties();

      // items named as themselves, not as the block (ItemNameBlockItem before 1.21.2)
      cactusSeeds = registry.make(() -> new BlockItem(cactus, props), "cactus_seeds");
      sugarCaneSeeds = registry.make(() -> new BlockItem(sugarCane, props), "sugar_cane_seeds");
      heartbeet = registry.register(
        new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(2.4f).build(),
          Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 100), 1)).build()),
        "heartbeet");
    });
    event.register(Registries.DISPENSE_BEHAVIOR_TYPE, helper -> helper.register(Inspirations.getResource("place_anvil"), PlaceAnvilBehavior.MAP_CODEC));
    event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
      // The wet hopper keeps the hopper block entity. It's an immutable set, so we need to replace it entirely.
      synchronized (BlockEntityTypes.HOPPER) {
        BlockEntityTypes.HOPPER.validBlocks = new ImmutableSet.Builder<Block>()
            .addAll(BlockEntityTypes.HOPPER.validBlocks)
            .add(wetHopper)
            .build();
      }
    });
  }

  @SubscribeEvent
  public void setup(FMLCommonSetupEvent event) {
    NeoForge.EVENT_BUS.addListener(new SmoothGrowthListener(Blocks.CACTUS, cactus));
    NeoForge.EVENT_BUS.addListener(new SmoothGrowthListener(Blocks.SUGAR_CANE, sugarCane));
    // 1.20 had this listener static on the module, which is registered as an instance on the mod bus, so it never ran
    NeoForge.EVENT_BUS.addListener(InspirationsTweaks::loadLoot);
  }




  private static void loadLoot(LootTableLoadEvent event) {
    addToVanillaLoot(event, "entities/cave_spider");
    addToVanillaLoot(event, "entities/skeleton");
  }

  /** Compost chances are item components since 26.3; 80 % for heartbeets is the mod's own chance provider */
  @SubscribeEvent
  void defaultComponents(ModifyDefaultComponentsEvent event) {
    InspirationsBuilding.compostable(event, cactusSeeds, ContextIntProviders.COMPOSTABLE_LOW);
    InspirationsBuilding.compostable(event, sugarCaneSeeds, ContextIntProviders.COMPOSTABLE_LOW);
    InspirationsBuilding.compostable(event, heartbeet, ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Inspirations.getResource("compostable/heartbeet")));
    // dispenser behaviors are data and an item component since 26.4
    ResourceKey<List<DispenseBehavior>> anvil = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Inspirations.getResource("anvil"));
    for (Block block : List.of(Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL)) {
      event.modify(block, (components, context, item) -> components.set(DataComponents.DISPENSE_BEHAVIOR, context.getOrThrow(anvil)));
    }
  }
}
