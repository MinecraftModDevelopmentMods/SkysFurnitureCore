package zone.moddev.mc.skysfurniturecore.api.surface;

import zone.moddev.mc.skysfurniturecore.api.block.LoadedBlockActions;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Defers display repair until loaded chunks are available through the world. */
public class SurfaceReservationRepair {

	/**
	 * Defers reservation repair until the loaded server world can safely change blocks.
	 * @param world containing world
	 * @param pos host position
	 */
	public static void enqueue(World world, BlockPos pos) {
		LoadedBlockActions.enqueue(world, pos, SurfaceDisplayBlocker::restoreReservation);
	}
}
