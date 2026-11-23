package zone.moddev.mc.skysfurniturecore.api.vessel;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;


import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidUtil;

public class BarrelBlock extends Block {
	private final int capacity;
	private static final AxisAlignedBB BARREL_AABB = new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
		15.0D / 16.0D, 1.0D, 15.0D / 16.0D);

	public BarrelBlock(Material materialIn, String name, float resistance, float hardness) {
		this(materialIn, name, resistance, hardness, BarrelTile.CAPACITY);
	}

	public BarrelBlock(Material materialIn, String name, float resistance, float hardness, int capacity) {
		super(materialIn);
		if (capacity <= 0) throw new IllegalArgumentException("Barrel capacity must be positive");
		this.capacity = capacity;
		this.blockResistance = resistance;
		this.blockHardness = hardness;
		this.setSoundType(SoundType.WOOD);
		this.setHarvestLevel("axe", 0);

	}

	public int getBarrelCapacity() {
		return this.capacity;
	}

	public int getEmptyItemStackLimit() {
		return 16;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
			EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
		if (this.isSpecialFluidItem(heldItem) || FluidContainerTransfer.isBucketInteractionItem(heldItem)) {
			if (worldIn.isRemote) {
				return true;
			}

			BarrelTile barrel = this.getBarrelEntity(worldIn, pos);

			if (barrel == null) {
				return false;
			}

			if (this.trySpecialFluidInteraction(barrel, playerIn, hand, heldItem)) return true;

			if (FluidContainerTransfer.tryUseBucketWithTank(heldItem, barrel.getFluidHandler(), playerIn, hand)) {
				barrel.markForFluidUpdate();
				return true;
			}

			if (FluidUtil.interactWithFluidHandler(heldItem, barrel.getFluidHandler(), playerIn)) {
				barrel.markForFluidUpdate();
			}

			return true;
		}

		return this.openVesselGui(worldIn, pos, state, playerIn);
	}

	protected boolean isSpecialFluidItem(ItemStack heldItem) { return false; }

	protected boolean trySpecialFluidInteraction(BarrelTile barrel, EntityPlayer player,
			EnumHand hand, ItemStack heldItem) { return false; }

	protected boolean openVesselGui(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
		if (!world.isRemote) {
			player.openGui(zone.moddev.mc.skysfurniturecore.SkysFurnitureCore.instance, 0,
				world, pos.getX(), pos.getY(), pos.getZ());
		}
		return true;
	}

	protected BarrelTile getBarrelEntity(IBlockAccess worldIn, BlockPos pos) {
		TileEntity tileEntity = worldIn.getTileEntity(pos);
		return tileEntity instanceof BarrelTile ? (BarrelTile)tileEntity : null;
	}

	protected BlockPos getBarrelGuiPos(IBlockAccess worldIn, BlockPos pos, IBlockState state) {
		return pos;
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer,
			ItemStack stack) {
		if (worldIn.isRemote) {
			return;
		}

		BarrelTile barrel = this.getBarrelEntity(worldIn, pos);

		if (barrel != null) {
			barrel.readFromItemStack(stack);
		}
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player,
			boolean willHarvest) {
		if (willHarvest) {
			this.onBlockHarvested(world, pos, state, player);
			return true;
		}

		return super.removedByPlayer(state, world, pos, player, willHarvest);
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state,
			@Nullable TileEntity te, @Nullable ItemStack stack) {
		super.harvestBlock(worldIn, player, pos, state, te, stack);
		worldIn.setBlockToAir(pos);
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		List<ItemStack> drops = new ArrayList<>();
		Item item = Item.getItemFromBlock(this);

		if (item == null) {
			return drops;
		}

		ItemStack drop = new ItemStack(item, 1, this.damageDropped(state));
		BarrelTile barrel = this.getBarrelEntity(world, pos);

		if (barrel != null) {
			barrel.writeToItemStack(drop);
		}

		drops.add(drop);
		return drops;
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new BarrelTile(this.getBarrelCapacity());
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return BARREL_AABB;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, World worldIn, BlockPos pos) {
		return BARREL_AABB;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean hasComparatorInputOverride(IBlockState state) {
		return true;
	}

	@Override
	public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos) {
		BarrelTile barrel = this.getBarrelEntity(worldIn, pos);

		if (barrel == null || barrel.getFluidAmount() <= 0) {
			return 0;
		}

		return MathHelper.floor(barrel.getFluidAmount() * 14.0F / barrel.getCapacity()) + 1;
	}
}
