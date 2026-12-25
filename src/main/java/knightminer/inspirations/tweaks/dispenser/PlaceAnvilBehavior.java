package knightminer.inspirations.tweaks.dispenser;

import com.mojang.serialization.MapCodec;
import knightminer.inspirations.common.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Dispensers place anvils. If the config disables it or there is no place, the next behaviors of
 * {@code dispense_behavior/anvil.json} run, the ones every vanilla block has.
 */
public class PlaceAnvilBehavior implements DispenseBehavior {
  private static final PlaceAnvilBehavior INSTANCE = new PlaceAnvilBehavior();
  public static final MapCodec<PlaceAnvilBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

  private PlaceAnvilBehavior() {}

  @Override
  public DispenseResult execute(BlockSource source, ItemStack stack) {
    if (!Config.dispensersPlaceAnvils.getAsBoolean() || !(stack.getItem() instanceof BlockItem item)) {
      return DispenseResult.failure();
    }
    Direction facing = source.state().getValue(DispenserBlock.FACING);
    BlockPos pos = source.pos().relative(facing);
    // place() gives CONSUME on the server, 1.20 compared with SUCCESS and also dropped a second anvil every time
    boolean placed = item.place(new DirectionalPlaceContext(source.level(), pos, facing, stack, facing.getOpposite())).consumesAction();
    return placed ? DispenseResult.success(stack) : DispenseResult.failure();
  }

  @Override
  public MapCodec<PlaceAnvilBehavior> codec() {
    return MAP_CODEC;
  }
}
