package zone.moddev.mc.skysfurniturecore.api.block;

import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** onLoad may enqueue work, but must not query a chunk before Forge has finished publishing it. */
public final class LoadedBlockActions {

	private static final Map<World, List<Action>> PENDING = new WeakHashMap<>();

	/**
	 * Queues server work for the end of a world tick, avoiding block mutation during chunk loading. Work is skipped if the position is no longer loaded.
	 * @param world server world; null and client worlds are ignored
	 * @param pos target position copied immutably
	 * @param action callback to run once when loaded
	 */
	public static void enqueue(World world, BlockPos pos, BiConsumer<World, BlockPos> action) {
		if (world == null || world.isRemote) return;
		synchronized (PENDING) {
			PENDING.computeIfAbsent(world, key -> new ArrayList<>()).add(new Action(pos.toImmutable(), action));
		}
	}

	/**
	 * Drains queued actions at the end of a server world tick.
	 * @param event Forge world-tick event
	 */
	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
		List<Action> actions;
		synchronized (PENDING) {
			actions = PENDING.remove(event.world);
		}
		if (actions == null) return;
		for (Action action : actions) {
			if (event.world.isBlockLoaded(action.pos)) action.work.accept(event.world, action.pos);
		}
	}

	private static final class Action {
		private final BlockPos pos;
		private final BiConsumer<World, BlockPos> work;

		private Action(BlockPos pos, BiConsumer<World, BlockPos> work) {
			this.pos = pos;
			this.work = work;
		}
	}
}
