package fixture.furniture;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.seating.MultiPartChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Four named parts prove that Core does not prescribe IAF's two/three-part chair schema. */
final class TallSeatExample extends MultiPartChairBlock<TallSeatExample.Part> {
	public enum Part implements IStringSerializable {
		BASE, LOWER_BACK, UPPER_BACK, CREST;
		@Override public String getName() { return this.name().toLowerCase(java.util.Locale.ROOT); }
	}
	private static final PropertyEnum<Part> PIECE = PropertyEnum.create("piece", Part.class);
	private static final List<Part> PARTS = Collections.unmodifiableList(Arrays.asList(Part.values()));
	private static final SeatDefinition SEAT = SeatDefinition.builder()
		.outline(FurnitureBounds.builder().widthPixels(10).depthPixels(10).heightPixels(8).build()).seatHeightPixels(5).build();
	private static final AxisAlignedBB BACK = FurnitureBounds.builder().widthPixels(10).depthPixels(2).centreZPixels(15).build();

	TallSeatExample() { super(Material.WOOD, 5, 2); }
	@Override public SeatDefinition getSeatDefinition() { return SEAT; }
	@Override protected PropertyEnum<Part> getChairPartProperty() { return PIECE; }
	@Override protected List<Part> getChairParts() { return PARTS; }
	@Override protected AxisAlignedBB getUpperPartBoundingBox(Part part) { return BACK; }
	@Override protected AxisAlignedBB[] getUpperPartCollisionBoxes(Part part) { return new AxisAlignedBB[] {BACK}; }

	static void verify(WorldServer world, BlockPos pos, TallSeatExample chair) {
		for (int meta = 0; meta < 16; meta++) require(chair.getMetaFromState(chair.getStateFromMeta(meta)) == meta, "Four-part metadata");
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			IBlockState root = chair.getDefaultState().withProperty(FACING, facing);
			require(world.setBlockState(pos, root, 3), "Place independent multipart seat");
			ItemStack item = UpholsteryColourHelper.createStack(chair, 1, UpholsteryColour.BLUE);
			chair.onBlockPlacedBy(world, pos, root, FakePlayerFactory.getMinecraft(world), item);
			for (int height = 0; height < 4; height++) {
				require(world.getBlockState(pos.up(height)).getValue(PIECE) == PARTS.get(height), "Child-defined vertical part list");
				require(UpholsteryColourHelper.getColour(world, pos.up(height)) == UpholsteryColour.BLUE, "Exact colour on every seat part");
			}
			world.setBlockToAir(pos.up(3));
			for (int height = 0; height < 4; height++) require(world.isAirBlock(pos.up(height)), "Whole-seat removal from custom top part");
		}
	}

	private static void require(boolean pass, String message) { if (!pass) throw new IllegalStateException(message); }
}
