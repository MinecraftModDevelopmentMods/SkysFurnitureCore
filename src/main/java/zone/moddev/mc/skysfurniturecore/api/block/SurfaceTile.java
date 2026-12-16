package zone.moddev.mc.skysfurniturecore.api.block;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceInteractionRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSetting;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSettingHost;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/**
 * Minimal persistent surface host for blocks that only need loose item displays.
 */
public final class SurfaceTile extends TileEntity implements SurfaceSettingHost {

	private final SurfaceSetting surface = new SurfaceSetting();

	@Override public SurfaceSetting getSurfaceSetting() { return this.surface; }

	@Override
	public double getSurfaceHeight() {
		IBlockState state = this.world.getBlockState(this.pos);
		return state.getBoundingBox(this.world, this.pos).maxY;
	}

	@Override
	public void markSurfaceSettingChanged() {
		this.markDirty();
		IBlockState state = this.world.getBlockState(this.pos);
		this.world.notifyBlockUpdate(this.pos, state, state, 2);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		super.readFromNBT(tag);
		this.surface.readFromNBT(tag);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		super.writeToNBT(tag);
		this.surface.writeToNBT(tag);
		return tag;
	}

	@Override public NBTTagCompound getUpdateTag() { return this.writeToNBT(new NBTTagCompound()); }

	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager network, SPacketUpdateTileEntity packet) {
		this.readFromNBT(packet.getNbtCompound());
	}

	void dropContents() {
		for (SurfaceSetting.Slot slot : SurfaceSetting.Slot.values()) {
			SurfaceInteractionRegistry.drop(this.world, this.pos, this.surface.remove(slot));
		}
	}
}
