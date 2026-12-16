package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.LinkedHashMap;
import java.util.Map;

import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.InvWrapper;

/**
 * Named independent drawer inventories with viewer-based open state and sided item capabilities.
 */
public abstract class DrawerTile extends TileEntity {
	private final Map<String, Drawer> drawersByKey = new LinkedHashMap<>();
	private final CombinedInvWrapper drawers;
	private final CombinedInvWrapper front;

	/**
	 * Creates each named drawer and combines their inventories for automation.
	 * @param definitions drawer definitions in stable saved/automation order
	 * @throws IllegalArgumentException if drawer keys are duplicated
	 */
	protected DrawerTile(DrawerDefinition... definitions) {
		InvWrapper[] inventories = new InvWrapper[definitions.length];
		int index = 0;
		for (DrawerDefinition definition : definitions) {
			if (this.drawersByKey.containsKey(definition.key)) {
				throw new IllegalArgumentException("Duplicate drawer " + definition.key);
			}
			Drawer drawer = new Drawer(definition);
			this.drawersByKey.put(definition.key, drawer);
			inventories[index++] = new InvWrapper(drawer);
		}
		this.drawers = new CombinedInvWrapper(inventories);
		this.front = new CombinedInvWrapper(inventories) {
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
				return stack;
			}
		};
	}

	/**
	 * Gets a named drawer's live inventory.
	 * @param key registered drawer key
	 * @return inventory, or null for an unknown key
	 */
	public IInventory getDrawer(String key) {
		return this.getDrawerContainer(key);
	}

	/**
	 * Gets a named drawer's lockable screen container.
	 * @param key registered drawer key
	 * @return container, or null for an unknown key
	 */
	protected ILockableContainer getDrawerContainer(String key) {
		return this.drawersByKey.get(key);
	}

	/**
	 * Checks whether any player currently views a named drawer.
	 * @param key registered drawer key
	 * @return whether it has viewers
	 */
	public boolean isDrawerOpen(String key) {
		Drawer drawer = this.drawersByKey.get(key);
		return drawer != null && drawer.viewers > 0;
	}

	@Override
	public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
	}

	@Override
	public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
			return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this.isFront(facing) ? this.front : this.drawers);
		}

		return super.getCapability(capability, facing);
	}

	/**
	 * Checks a capability side against the block's horizontal front.
	 * @param facing queried world side
	 * @return whether it is the front face
	 */
	protected boolean isFront(EnumFacing facing) {
		if (this.world == null || facing == null) return false;
		IBlockState state = this.world.getBlockState(this.pos);
		return state.getPropertyKeys().contains(HorizontalFurnitureBlock.FACING)
			&& state.getValue(HorizontalFurnitureBlock.FACING) == facing;
	}

	/**
	 * Sends an updated drawer display state from the server to watching clients.
	 */
	protected void syncDisplay() {
		if (this.world != null && !this.world.isRemote) {
			IBlockState state = this.world.getBlockState(this.pos);
			this.world.notifyBlockUpdate(this.pos, state, state, 2);
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		this.drawersByKey.values().forEach(drawer -> drawer.writeItems(compound, drawer.definition.inventoryTag));

		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.drawersByKey.values().forEach(drawer -> drawer.readItems(compound, drawer.definition.inventoryTag));

	}

	@Override
	public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
		return oldState.getBlock() != newState.getBlock();
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		NBTTagCompound tag = super.writeToNBT(new NBTTagCompound());
		this.drawersByKey.values().forEach(drawer -> tag.setBoolean(drawer.definition.openTag, drawer.viewers > 0));

		return tag;
	}

	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		super.readFromNBT(tag);
		this.drawersByKey.values().forEach(drawer -> drawer.viewers = tag.getBoolean(drawer.definition.openTag) ? 1 : 0);

	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
		this.handleUpdateTag(packet.getNbtCompound());
		this.world.markBlockRangeForRenderUpdate(this.pos, this.pos);
	}

	/**
	 * Copies unresolved item data from every named drawer using each drawer's configured NBT key.
	 * @return compound of unresolved drawer inventories
	 */
	public NBTTagCompound getUnresolvedItems() {
		NBTTagCompound data = new NBTTagCompound();
		this.drawersByKey.values().forEach(drawer -> drawer.inventoryData.writeUnresolved(data, drawer.definition.inventoryTag));

		return data;
	}

	/**
	 * Checks whether any drawer recovered unresolved items during its latest read.
	 * @return whether items were recovered
	 */
	public boolean hasRestoredItems() {
		return this.drawersByKey.values().stream().anyMatch(drawer -> drawer.inventoryData.hasRestoredItems());
	}

	private final class Drawer extends InventoryBasic implements ILockableContainer {
		private final StoredInventoryData inventoryData = new StoredInventoryData();
		private final DrawerDefinition definition;
		private int viewers;
		private boolean readingItems;

		Drawer(DrawerDefinition definition) {
			super(definition.title, false, definition.slots);
			this.definition = definition;
		}

		@Override
		public void markDirty() {
			super.markDirty();
			if (!this.readingItems) {
				DrawerTile.this.markDirty();
			}
		}

		@Override
		public boolean isUsableByPlayer(EntityPlayer player) {
			return DrawerTile.this.world != null && !DrawerTile.this.isInvalid()
				&& player.getEntityWorld() == DrawerTile.this.world
				&& DrawerTile.this.world.getTileEntity(DrawerTile.this.pos) == DrawerTile.this
				&& player.getDistanceSqToCenter(DrawerTile.this.pos) <= 64;
		}

		@Override
		public void openInventory(EntityPlayer player) {
			this.changeViewers(player, 1);
		}

		@Override
		public void closeInventory(EntityPlayer player) {
			this.changeViewers(player, -1);
		}

		private void changeViewers(EntityPlayer player, int delta) {
			World world = DrawerTile.this.world;
			if (world == null || world.isRemote || player.isSpectator() || DrawerTile.this.isInvalid()) {
				return;
			}

			boolean wasOpen = this.viewers > 0;
			this.viewers = Math.max(0, this.viewers + delta);

			if (wasOpen != (this.viewers > 0)) {
				DrawerTile.this.syncDisplay();
				BlockPos pos = DrawerTile.this.pos;
				world.playSound(null, pos, wasOpen ? SoundEvents.BLOCK_CHEST_CLOSE : SoundEvents.BLOCK_CHEST_OPEN,
					SoundCategory.BLOCKS, 0.35F, 1.25F);
			}
		}

		@Override
		public Container createContainer(InventoryPlayer inventory, EntityPlayer player) {
			return new ContainerChest(inventory, this, player);
		}

		@Override
		public String getGuiID() {
			return "minecraft:chest";
		}

		@Override
		public boolean isLocked() {
			return false;
		}

		@Override
		public LockCode getLockCode() {
			return LockCode.EMPTY_CODE;
		}

		@Override
		public void setLockCode(LockCode code) {
			// Drawers do not support locks.
		}

		void writeItems(NBTTagCompound data, String key) {
			this.inventoryData.write(data, key, this.getSizeInventory(), this::getStackInSlot);
		}

		void readItems(NBTTagCompound data, String key) {
			this.readingItems = true;
			try {
				this.clear();

				this.inventoryData.read(data, key, this.getSizeInventory(), this::getStackInSlot, this::setInventorySlotContents);
			} finally {
				this.readingItems = false;
			}
		}
	}
}
