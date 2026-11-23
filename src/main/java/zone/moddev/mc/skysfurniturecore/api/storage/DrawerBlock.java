package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.Objects;
import java.util.function.Supplier;

import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceInteractionRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSetting;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSettingHost;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSettingInteraction;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;

/** Storage with configurable drawer positions and optional double-width drawers. */
public class DrawerBlock extends HorizontalFurnitureBlock {
	public static final PropertyInteger PAIR = PropertyInteger.create("pair", 0, 2);
	private final Supplier<? extends DrawerTile> tile;
	private final DrawerDefinition[] drawers;
	private final boolean paired;

	public DrawerBlock(Material material, Supplier<? extends DrawerTile> tile, boolean paired, DrawerDefinition... drawers) {
		super(material);
		this.tile = Objects.requireNonNull(tile);
		this.paired = paired;
		this.drawers = drawers.clone();
		if (paired) {
			for (DrawerDefinition drawer : drawers) {
				if (drawer.slots > 27) throw new IllegalArgumentException("A paired drawer may use up to 27 slots per block");
			}
		}
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(PAIR, 0));
	}

	@Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, PAIR); }
	@Override public boolean hasTileEntity(IBlockState state) { return true; }
	@Override public TileEntity createTileEntity(World world, IBlockState state) { return this.tile.get(); }

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getHorizontalIndex() | state.getValue(PAIR) << 2;
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta & 3)).withProperty(PAIR, Math.min(meta >> 2, 2));
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float x, float y, float z,
			int meta, EntityLivingBase placer, ItemStack stack) {
		return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}

	@Override
	public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
		if (world.isRemote || !this.paired || state.getValue(PAIR) != 0) return;
		if (!this.pair(world, pos, state, 1)) this.pair(world, pos, state, 2);
	}

	private boolean pair(World world, BlockPos pos, IBlockState state, int side) {
		BlockPos partner = partnerPosition(pos, state, side);
		if (!world.isBlockLoaded(partner)) return false;
		IBlockState next = world.getBlockState(partner);
		if (!matches(state, next) || next.getValue(PAIR) != 0) return false;
		world.setBlockState(partner, next.withProperty(PAIR, 3 - side), 2);
		world.setBlockState(pos, state.withProperty(PAIR, side), 2);
		return true;
	}

	private static boolean matches(IBlockState state, IBlockState other) {
		return state.getBlock() == other.getBlock() && state.getValue(FACING) == other.getValue(FACING);
	}

	private static BlockPos partnerPosition(BlockPos pos, IBlockState state, int side) {
		EnumFacing facing = state.getValue(FACING);
		return pos.offset(side == 1 ? facing.rotateY() : facing.rotateYCCW());
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block changed) {
		int side = state.getValue(PAIR);
		if (world.isRemote || side == 0) return;
		BlockPos partner = partnerPosition(pos, state, side);
		if (!world.isBlockLoaded(partner)) return;
		IBlockState next = world.getBlockState(partner);
		if (!matches(state, next) || next.getValue(PAIR) != 3 - side) {
			world.setBlockState(pos, state.withProperty(PAIR, 0), 2);
		}
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
			ItemStack held, EnumFacing side, float x, float y, float z) {
		if (player.isSneaking()) return false;
		TileEntity tileEntity = world.getTileEntity(pos);
		if (side == EnumFacing.UP && tileEntity instanceof SurfaceSettingHost) {
			return SurfaceSettingInteraction.handle((SurfaceSettingHost)tileEntity, player, hand, held, x, z, null, true)
				!= SurfaceSettingInteraction.Result.NOT_HANDLED;
		}
		if (side != state.getValue(FACING) || !(tileEntity instanceof DrawerTile)) return false;
		for (DrawerDefinition drawer : this.drawers) {
			AxisAlignedBB hit = rotateNorthBounds(drawer.handle, side).expandXyz(0.001D);
			if (hit.isVecInside(new net.minecraft.util.math.Vec3d(x, y, z))) {
				if (!world.isRemote) player.displayGUIChest(openDrawer(world, pos, state, (DrawerTile)tileEntity, drawer));
				return true;
			}
		}
		return false;
	}

	private IInventory openDrawer(World world, BlockPos pos, IBlockState state, DrawerTile tile, DrawerDefinition drawer) {
		ILockableContainer inventory = tile.getDrawerContainer(drawer.key);
		int side = state.getValue(PAIR);
		if (side != 0) {
			BlockPos partner = partnerPosition(pos, state, side);
			if (world.isBlockLoaded(partner)) {
				IBlockState other = world.getBlockState(partner);
				TileEntity otherTile = world.getTileEntity(partner);
				if (matches(state, other) && other.getValue(PAIR) == 3 - side && otherTile instanceof DrawerTile) {
					ILockableContainer neighbor = ((DrawerTile)otherTile).getDrawerContainer(drawer.key);
					return side == 1 ? new InventoryLargeChest(drawer.title, inventory, neighbor)
						: new InventoryLargeChest(drawer.title, neighbor, inventory);
				}
			}
		}
		return inventory;
	}

	@Override
	public void breakBlock(World world, BlockPos pos, IBlockState state) {
		TileEntity tile = world.getTileEntity(pos);
		if (!world.isRemote && tile instanceof DrawerTile) {
			for (DrawerDefinition drawer : this.drawers) {
				InventoryHelper.dropInventoryItems(world, pos, ((DrawerTile)tile).getDrawer(drawer.key));
			}

			if (tile instanceof SurfaceSettingHost) {
				SurfaceSetting setting = ((SurfaceSettingHost)tile).getSurfaceSetting();
				for (SurfaceSetting.Slot slot : SurfaceSetting.Slot.values()) {
					SurfaceInteractionRegistry.drop(world, pos, setting.remove(slot));
				}
			}
		}
		super.breakBlock(world, pos, state);
	}
}
