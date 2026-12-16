package zone.moddev.mc.skysfurniturecore.api.storage;

import zone.moddev.mc.skysfurniturecore.api.block.StorageBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceLights;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceReservationRepair;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSetting;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSetting.Slot;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSettingHost;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.util.EnumFacing;

/** Shared drawer data and an optional placement surface; the content mod retains its tile identity. */
public abstract class StorageTile extends DrawerTile implements SurfaceSettingHost {

	private final SurfaceSetting surface = new SurfaceSetting();
	private final SurfaceDefinition definition;
	private final StorageDefinition storageDefinition;

	/**
	 * Creates named storage cells and an optional placement surface.
	 * @param storage storage and geometry definition
	 */
	protected StorageTile(StorageDefinition storage) {
		super(storage.getDrawers());
		this.storageDefinition = storage;
		this.definition = storage.getSurface();
	}

	/**
	 * Gets the configuration shared by block, tile and model.
	 * @return storage definition
	 */
	public final StorageDefinition getStorageDefinition() {
		return this.storageDefinition;
	}

	@Override
	public void onLoad() {
		super.onLoad();
		if (this.definition != null) {
			SurfaceReservationRepair.enqueue(this.world, this.pos);
		}
	}

	@Override
	protected boolean isFront(EnumFacing facing) {
		IBlockState state = this.world == null ? null : this.world.getBlockState(this.pos);
		return facing != null && state != null && state.getBlock() instanceof StorageBlock
			&& state.getValue(StorageBlock.FACING) == facing;
	}

	@Override
	public SurfaceSetting getSurfaceSetting() {
		return this.surface;
	}

	@Override
	public double getSurfaceHeight() {
		return this.definition == null ? 0 : this.definition.getHeight();
	}

	@Override
	public double getSurfaceOffsetX() {
		return this.definition == null ? 0 : this.definition.getOffsetX(this.getFacing());
	}

	@Override
	public double getSurfaceOffsetZ() {
		return this.definition == null ? 0 : this.definition.getOffsetZ(this.getFacing());
	}

	private EnumFacing getFacing() {
		IBlockState state = this.world == null ? null : this.world.getBlockState(this.pos);
		return state != null && state.getPropertyKeys().contains(StorageBlock.FACING)
			? state.getValue(StorageBlock.FACING) : EnumFacing.SOUTH;
	}

	/**
	 * Gets the brightest light emitted by this tile's loose surface items.
	 * @return emitted light level from 0 to 15
	 */
	public int getDisplayLight() {
		int light = 0;

		for (Slot slot : Slot.values()) {
			light = Math.max(light, SurfaceLights.getLight(this.surface.getItem(slot)));
		}

		return light;
	}

	@Override
	public void markSurfaceSettingChanged() {
		this.markDirty();
		this.syncDisplay();

		if (this.world != null) {
			this.world.checkLight(this.pos);
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		this.surface.writeToNBT(compound);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.surface.readFromNBT(compound);
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		NBTTagCompound tag = super.getUpdateTag();
		this.surface.writeToNBT(tag);
		return tag;
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		super.handleUpdateTag(tag);
		this.surface.readFromNBT(tag);
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		this.world.checkLight(this.pos);
	}
}
