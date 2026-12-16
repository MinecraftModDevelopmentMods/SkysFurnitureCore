package zone.moddev.mc.skysfurniturecore.api.storage;

import zone.moddev.mc.skysfurniturecore.api.block.StorageBarrelBlock;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

/** Optional bulk-storage adapter for a configured furniture vessel. */
public abstract class StorageBarrelTile extends BarrelTile {

	/**
	 * Creates a storage barrel with explicit fluid and presentation configuration.
	 * @param definition vessel definition
	 */
	protected StorageBarrelTile(VesselDefinition definition) { super(definition); }

	/**
	 * Creates a storage barrel with a specified tank size and default presentation.
	 * @param capacity fluid capacity in millibuckets
	 */
	protected StorageBarrelTile(int capacity) {
		super(capacity);
	}

	@Override
	public boolean isBulkBarrel() {
		if (this.isInvalid() || this.world == null || !this.world.isBlockLoaded(this.pos)
				|| this.world.getTileEntity(this.pos) != this) {
			return false;
		}

		Block block = this.world.getBlockState(this.pos).getBlock();
		return block instanceof StorageBarrelBlock && ((StorageBarrelBlock)block).supportsBulkStorage();
	}

	@Override
	public ResourceLocation getAgingVesselType() {
		return this.getBlockType() instanceof StorageBarrelBlock ? super.getAgingVesselType() : null;
	}
}
