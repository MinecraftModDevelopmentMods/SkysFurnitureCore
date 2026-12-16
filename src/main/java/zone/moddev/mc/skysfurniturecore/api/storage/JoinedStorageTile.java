package zone.moddev.mc.skysfurniturecore.api.storage;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.nbt.NBTTagCompound;

/** Any named compartments can be paired; both blocks keep their own saved inventory. */
public abstract class JoinedStorageTile extends StorageTile {
	private boolean horizontalJoinBlocked;

	/**
	 * Creates storage that may combine matching drawers with a horizontal partner.
	 * @param storage named drawers and surface definition
	 */
	protected JoinedStorageTile(StorageDefinition storage) {
		super(storage);
	}

	/**
	 * Checks whether this placed unit opts out of automatic horizontal pairing.
	 * @return true for units placed while sneaking; vertical stacking is unaffected
	 */
	public boolean isHorizontalJoinBlocked() {
		return this.horizontalJoinBlocked;
	}

	/**
	 * Saves and synchronises this unit's horizontal pairing preference.
	 * @param blocked whether automatic horizontal joins are disabled
	 */
	public void setHorizontalJoinBlocked(boolean blocked) {
		if (this.horizontalJoinBlocked == blocked) return;
		this.horizontalJoinBlocked = blocked;
		this.markDirty();
		this.syncDisplay();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setBoolean("HorizontalJoinBlocked", this.horizontalJoinBlocked);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.horizontalJoinBlocked = compound.getBoolean("HorizontalJoinBlocked");
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		NBTTagCompound tag = super.getUpdateTag();
		tag.setBoolean("HorizontalJoinBlocked", this.horizontalJoinBlocked);
		return tag;
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		super.handleUpdateTag(tag);
		this.horizontalJoinBlocked = tag.getBoolean("HorizontalJoinBlocked");
	}

	/**
	 * Combines this unit's drawer with the right partner's matching drawer, preserving left-to-right slot order.
	 * @param key shared drawer key
	 * @param right right-hand partner
	 * @return combined live inventory
	 */
	public IInventory getWideDrawer(String key, JoinedStorageTile right) {
		return new InventoryLargeChest(this.getStorageDefinition().getDrawer(key).getTitle(),
			this.getDrawerContainer(key), right.getDrawerContainer(key));
	}
}
