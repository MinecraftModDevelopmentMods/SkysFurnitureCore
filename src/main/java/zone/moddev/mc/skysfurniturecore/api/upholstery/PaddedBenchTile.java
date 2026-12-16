package zone.moddev.mc.skysfurniturecore.api.upholstery;

import zone.moddev.mc.skysfurniturecore.api.block.LoadedBlockActions;
import zone.moddev.mc.skysfurniturecore.api.seating.ConnectedBenchBlock;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Persistent color component for upholstered furniture, defaulting untagged saves to red.
 */
public class PaddedBenchTile extends TileEntity {

	private PaddedBenchColour colour = PaddedBenchColour.RED;

	@Override
	public void onLoad() {
		super.onLoad();
		// Chunk publication must finish before inspecting saved bench joins.
		LoadedBlockActions.enqueue(this.world, this.pos, (world, pos) -> {
			IBlockState state = world.getBlockState(pos);
			if (state.getBlock() instanceof ConnectedBenchBlock) {
				((ConnectedBenchBlock)state.getBlock()).refreshConnections(world, pos);
			}
		});
	}

	/**
	 * Gets the saved upholstery color.
	 * @return stored color, or red for missing data
	 */
	public PaddedBenchColour getColour() {
		return this.colour == null ? PaddedBenchColour.RED : this.colour;
	}

	/**
	 * Changes saved bench color and sends a block update when attached to a world.
	 * @param colour new color, or null for red
	 */
	public void setColour(PaddedBenchColour colour) {
		PaddedBenchColour next = colour == null ? PaddedBenchColour.RED : colour;
		if (this.getColour() == next) {
			return;
		}

		this.colour = next;
		this.markDirty();
		if (this.world != null && this.pos != null) {
			IBlockState state = this.world.getBlockState(this.pos);
			this.world.notifyBlockUpdate(this.pos, state, state, 3);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.colour = compound.hasKey(PaddedBenchColourHelper.COLOUR_TAG)
				? PaddedBenchColour.byName(compound.getString(PaddedBenchColourHelper.COLOUR_TAG))
				: PaddedBenchColour.RED;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setString(PaddedBenchColourHelper.COLOUR_TAG,
				this.getColour().getSerializedName());
		return compound;
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		return this.writeToNBT(new NBTTagCompound());
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		this.readFromNBT(tag);
	}

	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager networkManager, SPacketUpdateTileEntity packet) {
		this.readFromNBT(packet.getNbtCompound());
		if (this.world != null && this.pos != null) {
			this.world.markBlockRangeForRenderUpdate(this.pos, this.pos);
		}
	}

	@Override
	public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
		return oldState.getBlock() != newState.getBlock();
	}
}
