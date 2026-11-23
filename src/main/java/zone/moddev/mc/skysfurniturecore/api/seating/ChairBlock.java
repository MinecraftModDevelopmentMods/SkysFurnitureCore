package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.List;


import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class ChairBlock extends HorizontalFurnitureBlock {
	private static final int FIRE_SPREAD_SPEED = 5;
	private static final int FLAMMABILITY = 20;
	protected static final AxisAlignedBB BB = new AxisAlignedBB(0.1, 0.0, 0.1, 0.9, 1.6, 0.9);
	protected static final AxisAlignedBB BASEBB = new AxisAlignedBB(0.1, 0.0, 0.1, 0.9, 0.5, 0.9);
	protected static final AxisAlignedBB BACKEAST = new AxisAlignedBB(0.825, 0.6, 0.1, 0.9, 1.2, 0.9);
	protected static final AxisAlignedBB BACKNORTH = RotateBB(Rotation.Ninty, BACKEAST);
	protected static final AxisAlignedBB BACKSOUTH = RotateBB(Rotation.OneEighty, BACKEAST);
	protected static final AxisAlignedBB BACKWEST = RotateBB(Rotation.TwoSeventy, BACKEAST);
	private final double yOffset;
	private AxisAlignedBB outline = BB;
	private AxisAlignedBB[] collision;

	@Override
	public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return FLAMMABILITY;
	}

	@Override
	public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return FIRE_SPREAD_SPEED;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
			EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {

		if (worldIn.isRemote) {
			return true;
		}
		for (FurnitureSeat seat : worldIn.getEntitiesWithinAABB(FurnitureSeat.class, new AxisAlignedBB(pos).expandXyz(1))) {
			if (seat.isAt(pos)) {
				return !seat.isBeingRidden() && playerIn.startRiding(seat);
			}
		}

		FurnitureSeat seat = this.createSeat(worldIn, pos, this.yOffset);

		if (!worldIn.spawnEntity(seat) || !playerIn.startRiding(seat)) {
			seat.setDead();
			return false;
		}
		worldIn.updateComparatorOutputLevel(pos, this);

		return true;
	}

	protected FurnitureSeat createSeat(World world, BlockPos pos, double yOffset) {
		return new FurnitureSeat(world, pos, yOffset);
	}

	/** Shapes face north and are rotated to the placed block's facing. */
	public final void setSeatShape(AxisAlignedBB outline, AxisAlignedBB... collision) {
		this.outline = java.util.Objects.requireNonNull(outline);
		this.collision = collision.clone();
	}

	protected final boolean hasConfiguredSeatShape() {
		return this.collision != null;
	}

	public ChairBlock(Material materialIn, String name, float resistance, double yOffset, float hardness) {
		super(materialIn);
		this.yOffset = yOffset;
		InitChair(materialIn, name, resistance, hardness);
	}

	private void InitChair(Material materialIn, String name, float resistance, float hardness) {
		if (materialIn == Material.ROCK) {
			this.setSoundType(SoundType.STONE);
			this.setHarvestLevel("pickaxe", 0);
		}

		if (materialIn == Material.WOOD) {
			this.setSoundType(SoundType.WOOD);
			this.setHarvestLevel("axe", 0);
		}

		if (materialIn == Material.IRON) {
			this.setSoundType(SoundType.METAL);
			this.setHarvestLevel("pickaxe", 1);
		}

		this.blockResistance = resistance;
		this.blockHardness = hardness;
	}

	public ChairBlock(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn);
		this.yOffset = 0.3;
		InitChair(materialIn, name, resistance, hardness);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
			float hitZ, int meta, EntityLivingBase placer, ItemStack stack) {

		return super.getStateForPlacement(world, pos, facing, hitX, hitY, hitZ, meta, placer, stack).withProperty(FACING, placer.getHorizontalFacing());
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getHorizontalIndex();
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { FACING });
	}

	@Override
	public boolean hasComparatorInputOverride(IBlockState state)
	{
		return true;
	}

	@Override
	public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos)
	{
		for (FurnitureSeat seat : worldIn.getEntitiesWithinAABB(FurnitureSeat.class, new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D).expand(1D, 1D, 1D)))
			if (seat.isAt(pos))
				return seat.isBeingRidden() ? 1 : 0;

		return 0;
	}

	@Override
	public boolean isFullCube(IBlockState bs) {
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState bs) {
		return false;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return this.collision == null ? BB : rotateNorthBounds(this.outline, state.getValue(FACING));
	}

	@Override
	public void addCollisionBoxToList(IBlockState state, World worldIn, BlockPos pos, AxisAlignedBB entityBox,
			List<AxisAlignedBB> collidingBoxes, Entity entityIn) {

		if (!(entityIn instanceof FurnitureSeat)) {
			if (this.collision != null) {
				for (AxisAlignedBB box : this.collision) {
					addCollisionBoxToList(pos, entityBox, collidingBoxes, rotateNorthBounds(box, state.getValue(FACING)));
				}
				return;
			}
			switch(state.getValue(FACING)) {
			case NORTH:
				super.addCollisionBoxToList(pos, entityBox, collidingBoxes, BACKNORTH);
				break;
			case SOUTH:
				super.addCollisionBoxToList(pos, entityBox, collidingBoxes, BACKSOUTH);
				break;
			case WEST:
				super.addCollisionBoxToList(pos, entityBox, collidingBoxes, BACKWEST);
				break;
			default:
				super.addCollisionBoxToList(pos, entityBox, collidingBoxes, BACKEAST);
				break;
			}

			super.addCollisionBoxToList(pos, entityBox, collidingBoxes, BASEBB);
		}
	}
}
