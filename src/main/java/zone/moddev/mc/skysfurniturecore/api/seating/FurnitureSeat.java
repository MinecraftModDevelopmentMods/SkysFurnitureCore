package zone.moddev.mc.skysfurniturecore.api.seating;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Invisible occupancy entity. Existing mods can keep their own registered subclass. */
public class FurnitureSeat extends Entity {

	private BlockPos anchor = BlockPos.ORIGIN;

	/**
	 * Creates the small invisible mount entity used while a player sits.
	 * @param world containing world
	 */
	public FurnitureSeat(World world) {
		super(world);
		this.height = 0.01F;
		this.width = 0.01F;
		this.noClip = true;
	}

	/**
	 * Creates an unspawned seat anchored to a furniture block.
	 * @param world containing world
	 * @param pos immutable furniture anchor
	 * @param height sitting position above the block origin in block units
	 */
	public FurnitureSeat(World world, BlockPos pos, double height) {
		this(world);
		this.anchor = pos.toImmutable();
		this.setPosition(pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D);
	}

	/**
	 * Gets the furniture block that owns this seat.
	 * @return saved anchor position
	 */
	protected BlockPos getAnchor() {
		return this.anchor;
	}

	/**
	 * Checks the seat's furniture anchor rather than its floating-point entity position.
	 * @param pos queried block
	 * @return whether the seat belongs to that block
	 */
	public final boolean isAt(BlockPos pos) {
		return this.getAnchor().equals(pos);
	}

	@Override
	public double getMountedYOffset() {
		return 0;
	}

	@Override
	protected boolean shouldSetPosAfterLoading() {
		return false;
	}

	@Override
	public void onEntityUpdate() {
		BlockPos pos = this.getAnchor();
		if (!this.world.isRemote && (!this.isBeingRidden() || this.world.isAirBlock(pos))) {
			this.setDead();
			this.world.updateComparatorOutputLevel(pos, this.world.getBlockState(pos).getBlock());
		}
	}

	@Override protected void entityInit() { }

	@Override
	public void readEntityFromNBT(NBTTagCompound tag) {
		this.anchor = tag.hasKey("SeatAnchor", 4) ? BlockPos.fromLong(tag.getLong("SeatAnchor")) : this.getPosition();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound tag) {
		tag.setLong("SeatAnchor", this.getAnchor().toLong());
	}
}
