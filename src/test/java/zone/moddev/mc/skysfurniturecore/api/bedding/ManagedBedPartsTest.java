package zone.moddev.mc.skysfurniturecore.api.bedding;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;

public class ManagedBedPartsTest {

	private enum Piece implements IStringSerializable {
		FOOT, UPPER_FOOT, HEAD, UPPER_HEAD;
		@Override public String getName() { return this.name().toLowerCase(java.util.Locale.ROOT); }
	}

	private static final PropertyEnum<Piece> PIECE = PropertyEnum.create("piece", Piece.class);
	private static final BedStateDefinition STATES = BedStateDefinition.builder().parts(PIECE).build();
	private static final BedFrameDefinition FRAME = BedFrameDefinition.builder().canopyThicknessPixels(2).build();

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void hiddenPartsCopyTheOwnerSchemaAndDelegateItsCustomMetadataCodec() {
		ExampleBed owner = new ExampleBed("first");
		Block hidden = owner.getBedDefinition().getHiddenBlock("other");
		assertEquals(new ResourceLocation("example", "first_other"), hidden.getRegistryName());
		assertFalse(Block.REGISTRY.containsKey(hidden.getRegistryName()));
		assertEquals(owner.getDefaultState().getProperties(), hidden.getDefaultState().getProperties());
		for (int metadata = 0; metadata < 16; metadata++) {
			IBlockState state = hidden.getStateFromMeta(metadata);
			assertEquals(metadata, hidden.getMetaFromState(state));
			assertEquals(owner.getStateFromMeta(metadata).getProperties(), state.getProperties());
			assertTrue(state instanceof IExtendedBlockState);
			assertEquals(new java.util.HashSet<>(((IExtendedBlockState)owner.getStateFromMeta(metadata)).getUnlistedNames()),
				new java.util.HashSet<>(((IExtendedBlockState)state).getUnlistedNames()));
			MarkerTile tile = (MarkerTile)hidden.createTileEntity(null, state);
			assertSame(owner, tile.state.getBlock());
			assertEquals(state.getProperties(), tile.state.getProperties());
		}
	}

	@Test
	public void columnsUseTheManagedBlockWithoutChangingTheirLayoutOrPublicItem() {
		ExampleBed owner = new ExampleBed("second");
		BedDefinition bed = owner.getBedDefinition();
		MultipartBedBlock hidden = (MultipartBedBlock)bed.getHiddenBlock("other");
		assertFalse(hidden.getBedDefinition().isPlaceable());
		assertSame(owner, hidden.getBedDefinition().getItemBlock());
		assertSame(bed.getCells(), hidden.getBedDefinition().getCells());
		for (BedDefinition.Cell cell : bed.getCells()) {
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				assertSame(cell.getKey().startsWith("right_") ? hidden : owner, cell.getState(facing).getBlock());
				assertSame(cell, hidden.getBedDefinition().getCell(cell.getState(facing)));
			}
		}
	}

	@Test
	public void twoOwnersKeepSeparateHiddenBlocksLayoutsAndTiles() {
		ExampleBed first = new ExampleBed("one");
		ExampleBed second = new ExampleBed("two");
		MultipartBedBlock a = (MultipartBedBlock)first.getBedDefinition().getHiddenBlock("other");
		MultipartBedBlock b = (MultipartBedBlock)second.getBedDefinition().getHiddenBlock("other");
		assertNotSame(a, b);
		assertSame(first, a.getBedDefinition().getItemBlock());
		assertSame(second, b.getBedDefinition().getItemBlock());
		assertSame(first, ((MarkerTile)a.createTileEntity(null, a.getDefaultState())).state.getBlock());
		assertSame(second, ((MarkerTile)b.createTileEntity(null, b.getDefaultState())).state.getBlock());
	}

	private static final class MarkerTile extends TileEntity {
		private final IBlockState state;
		private MarkerTile(IBlockState state) { this.state = state; }
	}

	private static final class ExampleBed extends MultipartBedBlock {
		private final BedDefinition bed;

		private ExampleBed(String name) {
			super(Material.WOOD, 12, 3);
			this.bed = BedDefinition.builder(this).frame(FRAME).root("left_foot_lower")
				.hiddenBlock("other", new ResourceLocation("example", name + "_other"))
				.column("left")
					.foot(() -> state(Piece.FOOT)).head(() -> state(Piece.HEAD))
					.upperFoot(() -> state(Piece.UPPER_FOOT)).upperHead(() -> state(Piece.UPPER_HEAD)).add()
				.column("right").rightBlocks(1).hiddenBlock("other")
					.foot(() -> state(Piece.FOOT)).head(() -> state(Piece.HEAD))
					.upperFoot(() -> state(Piece.UPPER_FOOT)).upperHead(() -> state(Piece.UPPER_HEAD)).add()
				.build();
		}

		private IBlockState state(Piece piece) { return getDefaultState().withProperty(PIECE, piece); }
		@Override protected BedStateDefinition getBedStateDefinition() { return STATES; }
		@Override public BedDefinition getBedDefinition() { return this.bed; }
		@Override public IBlockState getStateFromMeta(int metadata) { return STATES.decode(getDefaultState(), metadata ^ 3); }
		@Override public int getMetaFromState(IBlockState state) { return STATES.encode(state) ^ 3; }
		@Override public TileEntity createTileEntity(World world, IBlockState state) { return new MarkerTile(state); }
	}
}
