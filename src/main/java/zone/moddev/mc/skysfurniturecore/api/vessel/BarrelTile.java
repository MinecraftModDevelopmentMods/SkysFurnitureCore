package zone.moddev.mc.skysfurniturecore.api.vessel;

import javax.annotation.Nullable;

import zone.moddev.mc.skysfurniturecore.api.storage.FurnitureLabel;


import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class BarrelTile extends TileEntity implements ITickable, net.minecraftforge.fluids.IFluidHandler {
	public static final int CAPACITY = 16 * Fluid.BUCKET_VOLUME;
	public static final int FIELD_AGE_PROGRESS = 0;
	public static final int FIELD_AGE_PROGRESS_TOTAL = 1;
	public static final int FIELD_SEALED = 2;
	public static final String TANK_TAG = "Tank";

	private static final String SEALED_TAG = "Sealed";
	private static final String LABEL_TAG = "BarrelLabel";

	private final FluidTank tank;
	private final IFluidHandler sealedFluidHandler = new SealedBarrelFluidHandler();
	private final BarrelBulkStorage bulkStorage = new BarrelBulkStorage(this);
	private final BarrelBatch batch = new BarrelBatch(this);
	private final FurnitureLabel label = new FurnitureLabel();
	private EnumFacing labelFacing = EnumFacing.NORTH;
	private boolean sealed;
	private int clientAgeProgress;
	private int clientAgeProgressTotal;

	public BarrelTile() {
		this(CAPACITY);
	}

	public BarrelTile(int capacity) {
		this.tank = new BarrelFluidTank(this, capacity);
		this.tank.setTileEntity(this);
	}

	@Override
	public void update() {
		if (this.world == null || this.world.isRemote || !this.isSealed()) {
			return;
		}

		FluidStack fluid = this.getFluidDirect();
		if (this.hasActiveBatch()) {
			this.batch.tick(fluid);
			return;
		}

		FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(fluid);
		if (policy == null || !policy.canAgeFurther(fluid)) {
			return;
		}
		if (policy.age(fluid, 1)) {
			this.markForFluidUpdate();
		} else if (this.world.getTotalWorldTime() % 20L == 0L) {
			this.markDirty();
		}
	}

	public IFluidHandler getFluidHandler() {
		return this.sealedFluidHandler;
	}

	public BarrelBulkStorage getBulkStorage() {
		return this.bulkStorage;
	}

	public FurnitureLabel getBarrelLabel() {
		return this.label;
	}

	public EnumFacing getLabelFacing() {
		return this.labelFacing;
	}

	public boolean writeLabel(EnumFacing facing, ItemStack sign, String text) {
		if (!FurnitureLabel.isSign(sign) || !facing.getAxis().isHorizontal()) {
			return false;
		}

		if (this.label.getSign() == null) {
			this.labelFacing = facing;
		}
		this.label.set(sign, text);
		this.markForContentsUpdate();
		return true;
	}

	public ItemStack removeLabel() {
		ItemStack sign = this.label.remove();
		this.markForContentsUpdate();
		return sign;
	}

	public boolean isBulkBarrel() { return false; }

	/** Return null for appliances with their own processing rules. */
	public ResourceLocation getAgingVesselType() { return BarrelRecipe.BARREL; }

	/** Registering a recipe for this vessel type enables batch processing. */
	public boolean isBatchProcessingEnabled() {
		ResourceLocation vessel = this.getAgingVesselType();
		return vessel != null && BarrelAgingRegistry.hasRecipes(vessel);
	}

	public ItemStackHandler getBatchInventory() { return this.batch.inventory(); }
	public String getBatchStatus() { return this.hasActiveBatch() ? this.batch.status() : ""; }
	public boolean hasBatchItems() { return this.batch.hasItems(); }

	private boolean hasActiveBatch() {
		return this.batch.ownsSeal() && this.isBatchProcessingEnabled();
	}

	public boolean canAddBatchIngredient(ItemStack stack) {
		return this.getAgingVesselType() != null && !this.isSealed()
			&& this.bulkStorage.getCount() == 0
			&& BarrelAgingRegistry.acceptsIngredient(this.getAgingVesselType(), this.getFluidDirect(), stack);
	}

	@Nullable
	public FluidStack getFluid() {
		FluidStack fluid = this.tank.getFluid();
		return fluid == null ? null : fluid.copy();
	}

	@Nullable
	protected FluidStack getFluidDirect() {
		return this.tank.getFluid();
	}

	public int getFluidAmount() {
		return this.tank.getFluidAmount();
	}

	public int getCapacity() {
		return this.tank.getCapacity();
	}

	protected void setFluid(@Nullable FluidStack fluid) {
		if (fluid != null && fluid.amount > 0 && this.bulkStorage.getCount() > 0) {
			return;
		}

		this.tank.setFluid(fluid == null ? null : fluid.copy());
		this.sanitizeFluid();
		this.markForFluidUpdate();
	}

	public String getContainerNameKey() {
		return "container.skysfurniturecore.barrel";
	}

	public boolean isEmpty() {
		return this.getFluidAmount() <= 0;
	}

	public boolean isSealed() {
		return this.sealed && !this.isEmpty();
	}

	public boolean canSeal() {
		return !this.sealed && this.getFluidAmount() > 0;
	}

	public void setSealed(boolean sealed) {
		if (sealed && !this.sealed && !this.canSeal()) {
			return;
		}

		if (this.sealed == sealed) {
			return;
		}

		boolean opening = this.sealed && !sealed;
		this.sealed = sealed;

		if (sealed && this.isBatchProcessingEnabled()) {
			FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(this.getFluidDirect());
			this.batch.seal(this.getAgingVesselType(), this.getFluidDirect(),
				policy != null && policy.canAgeFurther(this.getFluidDirect()));
		} else if (opening) {
			this.batch.open();
			FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(this.getFluidDirect());
			if (policy != null) policy.resetToCurrentLevel(this.getFluidDirect());
		}

		this.markForFluidUpdate();
	}

	public void toggleSealed() {
		this.setSealed(!this.sealed);
	}

	public int getAgeProgress() {
		if (this.world != null && this.world.isRemote) {
			return this.clientAgeProgress;
		}

		if (this.hasActiveBatch()) return this.batch.elapsed();
		FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(this.getFluidDirect());
		return policy == null ? 0 : policy.progress(this.getFluidDirect());
	}

	public int getAgeProgressTotal() {
		if (this.world != null && this.world.isRemote) {
			return this.clientAgeProgressTotal;
		}

		if (this.hasActiveBatch()) return this.batch.duration();
		FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(this.getFluidDirect());
		return policy == null ? 0 : policy.progressTotal(this.getFluidDirect());
	}

	public String getNextAgeLevelName() {
		FluidStack fluid = this.getFluid();
		FluidAgingRegistry.Policy policy = FluidAgingRegistry.find(fluid);
		return policy == null ? "" : policy.nextLevelName(fluid);
	}

	public boolean isUsableByPlayer(EntityPlayer player) {
		return this.world.getTileEntity(this.pos) != this ? false
			: player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D,
				this.pos.getZ() + 0.5D) <= 64.0D;
	}

	public static boolean isAllowedFluid(@Nullable FluidStack fluid) {
		return fluid != null && fluid.getFluid() != null;
	}

	@Nullable
	public static FluidStack getFluidFromItemStack(ItemStack stack) {
		NBTTagCompound tankTag = getTankTag(stack);
		return tankTag == null ? null : FluidStack.loadFluidStackFromNBT(tankTag);
	}

	public static boolean hasBatchData(ItemStack stack) {
		return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(BarrelBatch.TAG, 10);
	}

	public void writeToItemStack(ItemStack stack) {
		if (stack == null) {
			return;
		}

		NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();

		if (this.isEmpty()) {
			removeTankTag(stack);
			tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		} else {
			tag.setTag(TANK_TAG, this.tank.writeToNBT(new NBTTagCompound()));
		}

		if (this.sealed && !this.isEmpty()) {
			tag.setBoolean(SEALED_TAG, true);
		} else {
			tag.removeTag(SEALED_TAG);
		}
		this.batch.write(tag);

		if (tag.hasNoTags()) {
			stack.setTagCompound(null);
			return;
		}

		stack.setTagCompound(tag);
	}

	public void readFromItemStack(ItemStack stack) {
		if (this.bulkStorage.getCount() > 0) {
			return;
		}

		this.batch.read(stack != null && stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound());
		NBTTagCompound tankTag = getTankTag(stack);

		if (tankTag == null) {
			this.tank.setFluid(null);
		} else {
			this.tank.readFromNBT(tankTag);
		}

		this.sanitizeFluid();
		this.sealed = stack != null && stack.hasTagCompound() && stack.getTagCompound().getBoolean(SEALED_TAG);
		this.clearSealIfEmpty();
		this.markForFluidUpdate();
	}

	public void markForFluidUpdate() {
		this.markForContentsUpdate();
	}

	void markForContentsUpdate() {
		this.markDirty();

		if (this.world != null && !this.world.isRemote && this.pos != null) {
			IBlockState state = this.world.getBlockState(this.pos);
			this.world.notifyBlockUpdate(this.pos, state, state, 3);
			this.world.updateComparatorOutputLevel(this.pos, state.getBlock());
		}
	}

	@Override
	public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
			return this.itemPort(facing) != null;
		}

		return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
			|| super.hasCapability(capability, facing);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
			return (T)this.itemPort(facing);
		}

		if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
			return (T)this.getFluidHandler();
		}

		return super.getCapability(capability, facing);
	}

	private IItemHandler itemPort(EnumFacing facing) {
		if ((this.getFluidAmount() > 0 || this.hasBatchItems()) && this.isBatchProcessingEnabled()) {
			if (facing == EnumFacing.UP) return this.batch.input();
			if (facing == EnumFacing.DOWN) return this.batch.output();
			return null;
		}
		return this.isBulkBarrel() ? this.bulkStorage.getPort(facing) : null;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);

		if (this.getClass() == BarrelTile.class && compound.getInteger("VesselCapacity") > 0) {
			this.tank.setCapacity(compound.getInteger("VesselCapacity"));
		}
		if (compound.hasKey(TANK_TAG, 10)) {
			this.tank.readFromNBT(compound.getCompoundTag(TANK_TAG));
		} else {
			this.tank.setFluid(null);
		}

		this.sanitizeFluid();
		this.sealed = compound.getBoolean(SEALED_TAG);
		this.clearSealIfEmpty();
		this.bulkStorage.readFromNBT(compound);
		this.batch.read(compound);
		NBTTagCompound labelTag = compound.getCompoundTag(LABEL_TAG);
		this.label.readFromNBT(labelTag);
		this.labelFacing = labelTag.hasKey("Facing", 1) ? EnumFacing.getHorizontal(labelTag.getByte("Facing")) : EnumFacing.NORTH;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		if (this.getClass() == BarrelTile.class && this.getCapacity() != CAPACITY) {
			compound.setInteger("VesselCapacity", this.getCapacity());
		}
		compound.setTag(TANK_TAG, this.tank.writeToNBT(new NBTTagCompound()));
		compound.setBoolean(SEALED_TAG, this.sealed && !this.isEmpty());
		this.bulkStorage.writeToNBT(compound);
		this.batch.write(compound);
		if (this.label.getSign() != null) {
			NBTTagCompound labelTag = new NBTTagCompound();
			this.label.writeToNBT(labelTag);
			labelTag.setByte("Facing", (byte)this.labelFacing.getHorizontalIndex());
			compound.setTag(LABEL_TAG, labelTag);
		} else {
			compound.removeTag(LABEL_TAG);
		}
		return compound;
	}

	public int getField(int id) {
		switch (id) {
		case FIELD_AGE_PROGRESS:
			return this.getAgeProgress();
		case FIELD_AGE_PROGRESS_TOTAL:
			return this.getAgeProgressTotal();
		case FIELD_SEALED:
			return this.isSealed() ? 1 : 0;
		default:
			return 0;
		}
	}

	public void setField(int id, int value) {
		switch (id) {
		case FIELD_AGE_PROGRESS:
			this.clientAgeProgress = value;
			break;
		case FIELD_AGE_PROGRESS_TOTAL:
			this.clientAgeProgressTotal = value;
			break;
		case FIELD_SEALED:
			this.sealed = value != 0;
			break;
		default:
			break;
		}
	}

	public int getFieldCount() {
		return 3;
	}

	@Override
	public int fill(EnumFacing from, FluidStack resource, boolean doFill) {
		return this.getFluidHandler().fill(resource, doFill);
	}

	@Override
	@Nullable
	public FluidStack drain(EnumFacing from, FluidStack resource, boolean doDrain) {
		return this.getFluidHandler().drain(resource, doDrain);
	}

	@Override
	@Nullable
	public FluidStack drain(EnumFacing from, int maxDrain, boolean doDrain) {
		return this.getFluidHandler().drain(maxDrain, doDrain);
	}

	@Override
	public boolean canFill(EnumFacing from, Fluid fluid) {
		return fluid != null && this.getFluidHandler().fill(new FluidStack(fluid, 1), false) > 0;
	}

	@Override
	public boolean canDrain(EnumFacing from, Fluid fluid) {
		return fluid != null && this.getFluidHandler().drain(new FluidStack(fluid, 1), false) != null;
	}

	@Override
	public FluidTankInfo[] getTankInfo(EnumFacing from) {
		FluidStack fluid = this.getFluidDirect();
		return new FluidTankInfo[] {
			new FluidTankInfo(fluid == null ? null : fluid.copy(), this.getCapacity()) };
	}

	@Override
	public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
		return oldState.getBlock() != newState.getBlock();
	}

	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
		this.readFromNBT(pkt.getNbtCompound());
		this.refreshRender();
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		return this.writeToNBT(new NBTTagCompound());
	}

	private void sanitizeFluid() {
		FluidStack fluid = this.tank.getFluid();

		if (fluid == null) {
			this.clearSealIfEmpty();
			return;
		}

		if (!isAllowedFluid(fluid) || fluid.amount <= 0) {
			this.tank.setFluid(null);
			this.clearSealIfEmpty();
			return;
		}

		if (fluid.amount > this.tank.getCapacity()) {
			fluid.amount = this.tank.getCapacity();
		}
	}

	private void clearSealIfEmpty() {
		if (this.sealed && this.getFluidAmount() <= 0) {
			this.sealed = false;
		}
	}

	private void refreshRender() {
		if (this.world != null && this.world.isRemote && this.pos != null) {
			this.world.markBlockRangeForRenderUpdate(this.pos, this.pos);
		}
	}

	@Nullable
	private static NBTTagCompound getTankTag(ItemStack stack) {
		return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(TANK_TAG, 10)
			? stack.getTagCompound().getCompoundTag(TANK_TAG) : null;
	}

	private static void removeTankTag(ItemStack stack) {
		if (stack == null || !stack.hasTagCompound()) {
			return;
		}

		stack.getTagCompound().removeTag(TANK_TAG);

		if (stack.getTagCompound().hasNoTags()) {
			stack.setTagCompound(null);
		}
	}

	private final class SealedBarrelFluidHandler implements IFluidHandler {
		@Override
		public IFluidTankProperties[] getTankProperties() {
			return BarrelTile.this.bulkStorage.getCount() > 0
				? new IFluidTankProperties[0] : BarrelTile.this.tank.getTankProperties();
		}

		@Override
		public int fill(FluidStack resource, boolean doFill) {
			boolean staleSeal = BarrelTile.this.sealed && BarrelTile.this.isEmpty();

			if (BarrelTile.this.bulkStorage.getCount() > 0 || BarrelTile.this.sealed && !staleSeal) {
				return 0;
			}

			int filled = BarrelTile.this.tank.fill(resource, doFill);

			if (doFill && staleSeal && filled > 0) {
				BarrelTile.this.sealed = false;
				BarrelTile.this.markForFluidUpdate();
			}

			return filled;
		}

		@Override
		@Nullable
		public FluidStack drain(FluidStack resource, boolean doDrain) {
			return BarrelTile.this.sealed ? null : BarrelTile.this.tank.drain(resource, doDrain);
		}

		@Override
		@Nullable
		public FluidStack drain(int maxDrain, boolean doDrain) {
			return BarrelTile.this.sealed ? null : BarrelTile.this.tank.drain(maxDrain, doDrain);
		}
	}

	private static class BarrelFluidTank extends FluidTank {
		private final BarrelTile owner;

		BarrelFluidTank(BarrelTile owner, int capacity) {
			super(capacity);
			this.owner = owner;
		}

		@Override
		public boolean canFillFluidType(FluidStack fluid) {
			return BarrelTile.isAllowedFluid(fluid);
		}

		@Override
		protected void onContentsChanged() {
			this.owner.markForFluidUpdate();
		}
	}
}
