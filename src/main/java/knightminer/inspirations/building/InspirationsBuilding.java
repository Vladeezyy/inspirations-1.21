package knightminer.inspirations.building;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import knightminer.inspirations.library.InspirationsRegistry;
import knightminer.inspirations.building.block.EnlightenedBushBlock;
import knightminer.inspirations.building.block.GlassDoorBlock;
import knightminer.inspirations.building.block.GrowableFlowerBlock;
import knightminer.inspirations.building.block.MulchBlock;
import knightminer.inspirations.building.block.PathBlock;
import knightminer.inspirations.building.block.RopeBlock;
import knightminer.inspirations.building.block.ShelfBlock;
import knightminer.inspirations.building.block.entity.EnlightenedBushBlockEntity;
import knightminer.inspirations.building.block.entity.ShelfBlockEntity;
import knightminer.inspirations.building.block.menu.ShelfContainerMenu;
import knightminer.inspirations.building.block.type.BushType;
import knightminer.inspirations.building.block.type.FlowerType;
import knightminer.inspirations.building.block.type.MulchType;
import knightminer.inspirations.building.block.type.PathType;
import knightminer.inspirations.building.block.type.ShelfType;
import knightminer.inspirations.building.item.ShelfItem;
import knightminer.inspirations.common.Config;
import knightminer.inspirations.common.ModuleBase;
import knightminer.inspirations.common.item.DyeableItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import knightminer.inspirations.common.registration.BlockEntityTypeRegistryAdapter;
import knightminer.inspirations.common.registration.BlockRegistryAdapter;
import knightminer.inspirations.common.registration.ContainerTypeRegistryAdapter;
import knightminer.inspirations.common.registration.ItemRegistryAdapter;
import knightminer.inspirations.common.registration.EnumObject;

import java.util.function.Supplier;

/**
 * Module containing all the building blocks
 */
public class InspirationsBuilding extends ModuleBase {
  // blocks
  public static RopeBlock rope;
  public static RopeBlock vine;
  public static Block glassDoor;
  public static Block glassTrapdoor;
  // enum
  public static EnumObject<ShelfType,ShelfBlock> shelf = EnumObject.empty();
  public static EnumObject<MulchType,MulchBlock> mulch = EnumObject.empty();
  public static EnumObject<PathType,PathBlock> path = EnumObject.empty();
  public static EnumObject<BushType,EnlightenedBushBlock> enlightenedBush = EnumObject.empty();
  // flowers
  public static EnumObject<FlowerType,GrowableFlowerBlock> flower = EnumObject.empty();
  public static EnumObject<FlowerType,FlowerPotBlock> flowerPot = EnumObject.empty();

  // items
  public static Item glassDoorItem;
  public static Item redstoneBook;
  // emum
  public static DyeableItem coloredBook;

  // Tile Entities
  public static BlockEntityType<ShelfBlockEntity> shelfTileEntity;
  public static BlockEntityType<EnlightenedBushBlockEntity> enlightenedBushTileEntity;

  // Container Types
  public static MenuType<ShelfContainerMenu> shelfContainer;

  @SubscribeEvent
  void register(RegisterEvent event) {
    event.register(Registries.BLOCK, helper -> {
      BlockRegistryAdapter registry = new BlockRegistryAdapter(helper);

      // normal shelf uses a less regular naming
      BlockBehaviour.Properties shelfProps = Block.Properties.of().mapColor(MapColor.WOOD).ignitedByLava().instrument(NoteBlockInstrument.BASS).strength(2.0F, 5.0F).sound(BlockSoundSets.WOOD).noOcclusion();
      shelf = new EnumObject.Builder<ShelfType,ShelfBlock>(ShelfType.class)
          .put(ShelfType.NORMAL, registry.make(() -> new ShelfBlock(shelfProps), "shelf"))
          .putAll(registry.registerEnum(type -> new ShelfBlock(shelfProps), ShelfType.FANCY, "shelf"))
          .build();
      rope = registry.make(() -> new RopeBlock(Items.STICK,
              Block.Properties.of().mapColor(MapColor.PODZOL).ignitedByLava().sound(BlockSoundSets.WOOL).strength(0.5F)
      ), "rope");
      vine = registry.make(() -> new RopeBlock(Items.BAMBOO,
              Block.Properties.of().mapColor(MapColor.PLANT).ignitedByLava().sound(BlockSoundSets.GRASS).strength(0.5F)
      ), "vine");
      // iron bars are climbable through a mixin (ClimbableIronBarsMixin), NeoForge cannot replace vanilla blocks

      BlockBehaviour.Properties glassDoorProps = Block.Properties.of().mapColor(MapColor.NONE).instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(BlockSoundSets.GLASS).noOcclusion();
      glassDoor = registry.make(() -> new GlassDoorBlock(glassDoorProps), "glass_door");
      glassTrapdoor = registry.make(() -> new TrapDoorBlock(GlassDoorBlock.GLASS_TYPE, glassDoorProps), "glass_trapdoor");

      mulch = registry.registerEnum(type -> new MulchBlock(
              Properties.of().mapColor(type.getColor()).ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WET_GRASS).strength(0.6F)
      ), MulchType.values(), "mulch");
      path = registry.registerEnum(type -> new PathBlock(
              Block.Properties.of().mapColor(type.getColor()).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 10F), type.getShape()
      ), PathType.values(), "path");
      enlightenedBush = registry.registerEnum(type -> new EnlightenedBushBlock(
              Block.Properties.of().mapColor(type.getMapColor()).lightLevel(state -> 15).strength(0.2F).sound(BlockSoundSets.GRASS).noOcclusion(), type.getColor()
      ), BushType.values(), "enlightened_bush");

      // flowers, have no base name
      BlockBehaviour.Properties flowerProps = Block.Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.POPPED).strength(0F).sound(BlockSoundSets.GRASS).noCollision();
      flower = new EnumObject.Builder<FlowerType,GrowableFlowerBlock>(FlowerType.class)
          .put(FlowerType.CYAN, registry.make(() -> new GrowableFlowerBlock(MobEffects.SLOW_FALLING, 4, null, flowerProps), "cyan_flower"))
          .put(FlowerType.SYRINGA, registry.make(() -> new GrowableFlowerBlock(MobEffects.HUNGER, 8, (DoublePlantBlock)Blocks.LILAC, flowerProps), "syringa"))
          .put(FlowerType.PAEONIA, registry.make(() -> new GrowableFlowerBlock(MobEffects.WATER_BREATHING, 5, (DoublePlantBlock)Blocks.PEONY, flowerProps), "paeonia"))
          .put(FlowerType.ROSE, registry.make(() -> new GrowableFlowerBlock(MobEffects.HASTE, 7, (DoublePlantBlock)Blocks.ROSE_BUSH, flowerProps), "rose"))
          .build();

      // flower pots
      Supplier<FlowerPotBlock> emptyPot = () -> (FlowerPotBlock)Blocks.FLOWER_POT;
      Block.Properties props = Block.Properties.ofFullCopy(Blocks.FLOWER_POT);
      flowerPot = registry.registerEnum(type -> {
        // create pot and register it with the vanilla pot.
        Block plant = flower.get(type);
        // NeoForge 26.3 finds the full pots of the empty pot by itself
        return new FlowerPotBlock(emptyPot, () -> plant, props);
      }, "potted", FlowerType.values());
    });
    event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
      BlockEntityTypeRegistryAdapter registry = new BlockEntityTypeRegistryAdapter(helper);

      shelfTileEntity = registry.register(ShelfBlockEntity::new, shelf, "bookshelf");
      enlightenedBushTileEntity = registry.register(EnlightenedBushBlockEntity::new, enlightenedBush, "enlightened_bush");
    });
    event.register(Registries.MENU, helper -> {
      ContainerTypeRegistryAdapter registry = new ContainerTypeRegistryAdapter(helper);
      shelfContainer = registry.registerType(ShelfContainerMenu::new, "shelf");
    });
    event.register(Registries.ITEM, helper -> {
      ItemRegistryAdapter registry = new ItemRegistryAdapter(helper);
      // common props
      Item.Properties props = new Item.Properties();

      coloredBook = registry.make(() -> new DyeableItem(props), "colored_book");
      redstoneBook = registry.register(props, "redstone_book");

      // item blocks
      registry.registerBlockItem(shelf, block -> new ShelfItem(block, props));
      registry.registerBlockItem(rope, props);
      registry.registerBlockItem(vine, props);

      registry.registerBlockItem(mulch, props);
      registry.registerBlockItem(path, props);
      registry.registerBlockItem(flower, props);
      registry.registerBlockItem(enlightenedBush, props);

      glassDoorItem = registry.registerBlockItem(glassDoor, p -> new DoubleHighBlockItem(glassDoor, props));
      registry.registerBlockItem(glassTrapdoor, props);
    });
  }

  @SubscribeEvent
  void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(Capabilities.Item.BLOCK, shelfTileEntity, (shelf, side) -> VanillaContainerWrapper.of(shelf.getInventory()));
  }


  @SubscribeEvent
  void init(FMLCommonSetupEvent event) {
    // 1.20 had this listener static on the module, which is registered as an instance on the mod bus, so it never ran
    NeoForge.EVENT_BUS.addListener(InspirationsBuilding::loadLoot);
    // books on shelves come from a tag, cached per item
    NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent tags) -> InspirationsRegistry.clearBookCache());
  }

  private static void loadLoot(LootTableLoadEvent event) {
    // Add the drops for the small flowers.
    flower.forEach((type, plant) -> {
      if (type != FlowerType.CYAN) {
        plant.injectLoot(event);
      }
    });
  }

  /** Compost chances (30, 50, 65 %) and the shelf fuel (300 ticks, as wood blocks) are item components since 26.3 */
  @SubscribeEvent
  void defaultComponents(ModifyDefaultComponentsEvent event) {
    for (Block bush : enlightenedBush.values()) {
      compostable(event, bush, ContextIntProviders.COMPOSTABLE_LOW);
    }
    compostable(event, vine, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM);
    for (Block plant : flower.values()) {
      compostable(event, plant, ContextIntProviders.COMPOSTABLE_MEDIUM);
    }
    for (Block block : shelf.values()) {
      event.modify(block, (components, context, item) -> components.set(DataComponents.COOKING_FUEL,
        new CookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)));
    }
  }

  /** Makes the item of the block compostable with the given layer chance */
  public static void compostable(ModifyDefaultComponentsEvent event, ItemLike item, ResourceKey<ContextIntProvider> layers) {
    event.modify(item, (components, context, it) -> components.set(DataComponents.COMPOSTABLE, new Compostable(layers)));
  }
}
