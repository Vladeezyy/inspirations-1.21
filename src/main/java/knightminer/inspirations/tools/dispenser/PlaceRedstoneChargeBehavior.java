package knightminer.inspirations.tools.dispenser;

import com.mojang.serialization.MapCodec;
import knightminer.inspirations.tools.InspirationsTools;
import knightminer.inspirations.tools.block.RedstoneChargeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;

/** Dispensers place a redstone charge with the redstone charger ({@code dispense_behavior/redstone_charger.json}) */
public class PlaceRedstoneChargeBehavior implements DispenseBehavior {
  private static final PlaceRedstoneChargeBehavior INSTANCE = new PlaceRedstoneChargeBehavior();
  public static final MapCodec<PlaceRedstoneChargeBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

  private PlaceRedstoneChargeBehavior() {}

  @Override
  public DispenseResult execute(BlockSource source, ItemStack stack) {
    ServerLevel world = source.level();
    Direction facing = source.state().getValue(DispenserBlock.FACING);
    BlockPos pos = source.pos().relative(facing);
    if (!world.getBlockState(pos).canBeReplaced(new DirectionalPlaceContext(world, pos, facing, ItemStack.EMPTY, facing))) {
      return DispenseResult.stoppingFailure();
    }
    world.setBlockAndUpdate(pos, InspirationsTools.redstoneCharge.defaultBlockState().setValue(RedstoneChargeBlock.FACING, facing));
    stack.hurtAndBreak(1, world, null, item -> {});
    return DispenseResult.success(stack);
  }

  @Override
  public MapCodec<PlaceRedstoneChargeBehavior> codec() {
    return MAP_CODEC;
  }
}
