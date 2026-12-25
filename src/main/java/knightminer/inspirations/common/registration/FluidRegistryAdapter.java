package knightminer.inspirations.common.registration;

import knightminer.inspirations.Inspirations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Supplier;

/** Fluid registration, API of Mantle 1.20's FluidRegistryAdapter (MIT, SlimeKnights) */
public class FluidRegistryAdapter extends RegistryAdapter<Fluid> {
  public FluidRegistryAdapter(RegisterEvent.RegisterHelper<Fluid> helper) {
    super(helper);
  }

  /**
   * Registers a thick fluid with the block and the bucket {@code <name>_bucket}. Source and flowing are one fluid since
   * 26.4; {@code flowing_<name>} stays as an alias for old worlds (scheduled ticks) and data packs. The temperature is
   * in the data map {@code neoforge:fluid_temperatures}.
   */
  public BaseFlowingFluid registerFluid(Supplier<? extends LiquidBlock> block, String name) {
    // all but the bucket, the flow scale and the extinguishing are the defaults the fluid type had until 26.3
    Fluid.Properties props = Fluid.Properties.of()
      .bucketItem(ResourceKey.create(Registries.ITEM, getResource(name + "_bucket")))
      .descriptionId("fluid." + Inspirations.modID + "." + name)
      .soundEvent(SoundEvents.BUCKET_FILL)
      .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      .canExtinguish(true)
      .explosionResistance(1.0F)
      .drag(0.8F)
      .fallDistanceMultiplier(0.5F)
      .pathfindable();
    BuiltInRegistries.FLUID.addAlias(getResource("flowing_" + name), getResource(name));
    return register(new ThickFluid(props, block), name);
  }

  /** Pushes entities as slowly as lava */
  private static class ThickFluid extends BaseFlowingFluid {
    ThickFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block) {
      super(properties, block);
    }

    @Override
    public double getFlowScale(Level level) {
      return 0.0023333333333333335D;
    }
  }
}
