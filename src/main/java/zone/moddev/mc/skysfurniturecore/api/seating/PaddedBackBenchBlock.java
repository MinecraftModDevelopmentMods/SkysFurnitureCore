package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.List;

import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColourHelper;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColourProperty;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchTile;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Backed bench with color stored in tile/item data rather than consuming block-state metadata.
 */
public abstract class PaddedBackBenchBlock extends BackBenchBlock {
	/**
	 * Creates a backed bench with tile-backed upholstery color.
	 * @param material Minecraft material
	 * @param resistance stored blast resistance
	 * @param hardness mining hardness
	 */
	public PaddedBackBenchBlock(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new ExtendedBlockState(this, new IProperty[] { FACING, ConnectedBenchBlock.TYPE },
				new IUnlistedProperty[] { PaddedBenchColourProperty.COLOUR });
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
		return PaddedBenchColourHelper.withRenderColour(state, world, pos);
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new PaddedBenchTile();
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos,
			EntityPlayer player, boolean willHarvest) {
		if (!willHarvest || world.isRemote) {
			return super.removedByPlayer(state, world, pos, player, willHarvest);
		}
		// The colour tile entity must still be present when Forge collects the drop.
		onBlockHarvested(world, pos, state, player);
		return true;
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state,
			TileEntity tile, ItemStack tool) {
		try {
			super.harvestBlock(world, player, pos, state, tile, tool);
		} finally {
			if (world.getBlockState(pos).getBlock() == this) {
				world.setBlockToAir(pos);
			}
		}
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		return PaddedBenchColourHelper.getDrops(this, world, pos);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world,
			BlockPos pos, EntityPlayer player) {
		return PaddedBenchColourHelper.getPickBlock(this, world, pos, state, target, player);
	}
}
