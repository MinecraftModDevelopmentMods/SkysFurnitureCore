package zone.moddev.mc.skysfurniturecore.api.seating;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.material.Material;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

public class SeatFrameDefinitionTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void panelDepthAndMountHeightFollowNamedDimensions() {
		SeatFrameDefinition frame = SeatFrameDefinition.builder()
			.seatWidthPixels(12).seatTopHeightPixels(9).build();
		AxisAlignedBB panel = frame.getModelParts().get("seat");

		assertEquals(12D / 16, panel.maxX - panel.minX, 0);
		assertEquals(panel.maxX - panel.minX, panel.maxZ - panel.minZ, 0);
		assertEquals(8D / 16, panel.minY, 0);
		assertEquals(6D / 16, frame.getSittingHeight(), 0);
		assertEquals(0, frame.getOutline().minY, 0);
	}

	@Test
	public void joinedEndsShareTheirModelAndCollisionDimensions() {
		SeatFrameDefinition frame = SeatFrameDefinition.builder()
			.seatWidthPixels(12).seatDepthPixels(10).seatTopHeightPixels(8)
			.backHeightAboveSeatPixels(10).armHeightAboveSeatPixels(3)
			.armsOutsideSeat().cushionThicknessPixels(1).build();

		assertTrue(frame.getModelParts(BenchType.LEFT).containsKey("left_arm"));
		assertFalse(frame.getModelParts(BenchType.LEFT).containsKey("right_arm"));
		assertEquals(1, frame.getModelParts(BenchType.LEFT).get("seat").maxX, 0);
		assertEquals(0, frame.getModelParts(BenchType.MIDDLE).get("cushion").minX, 0);
		assertEquals(1, frame.getModelParts(BenchType.MIDDLE).get("cushion").maxX, 0);
		for (BenchType type : BenchType.values()) {
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				AxisAlignedBB expected = frame.getCollisions(type, facing).get(0);
				for (AxisAlignedBB box : frame.getCollisions(type, facing)) expected = expected.union(box);
				assertEquals(expected, frame.getOutline(type, facing));
				assertSame(frame.getCollisions(type, facing), frame.getCollisions(type, facing));
			}
		}
	}

	@Test
	public void southFacingArtworkRotatesCorrectlyForEveryMetadataFacing() {
		SeatFrameDefinition frame = SeatFrameDefinition.builder()
			.seatWidthPixels(14).seatDepthPixels(10).seatTopHeightPixels(8)
			.backHeightAboveSeatPixels(12).modelFacesSouth().build();
		assertEquals(20D / 16, frame.getOutline().maxY, 0);
		assertEquals(2D / 16, frame.getOutline().minZ, 0);
		assertEquals(14D / 16, frame.getModelParts().get("back").maxZ, 0);
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			assertEquals(HorizontalFurnitureBlock.rotateNorthBounds(frame.getOutline(), facing),
				frame.getOutline(BenchType.SINGLE, facing));
		}
	}

	@Test
	public void publicBenchBasesAreIndependentAndShareTheSavedMetadataCodec() {
		SeatDefinition seat = SeatDefinition.builder()
			.frame(SeatFrameDefinition.builder().seatWidthPixels(12).build()).build();
		BenchBlock bench = new BenchBlock(Material.WOOD, 5, 1) {
			@Override public SeatDefinition getSeatDefinition() { return seat; }
		};
		BackBenchBlock back = new BackBenchBlock(Material.WOOD, 5, 1) {
			@Override public SeatDefinition getSeatDefinition() { return seat; }
		};
		assertFalse(BackBenchBlock.class.isAssignableFrom(BenchBlock.class));
		assertSame(BenchBlock.TYPE, BackBenchBlock.TYPE);
		for (int metadata = 0; metadata < 16; metadata++) {
			assertEquals(metadata, bench.getMetaFromState(bench.getStateFromMeta(metadata)));
			assertEquals(metadata, back.getMetaFromState(back.getStateFromMeta(metadata)));
		}
	}

	@Test(expected = IllegalArgumentException.class)
	public void slatGapsMustLeaveRoomForTheBoards() {
		SeatFrameDefinition.builder().seatWidthPixels(6).seatSlats(4).slatGapPixels(3).build();
	}

	@Test
	public void middleSectionsUseTheCrossRailAfterTheirFeetAreRemoved() {
		SeatFrameDefinition frame = SeatFrameDefinition.builder()
			.seatWidthPixels(16).seatDepthPixels(14).seatTopHeightPixels(7)
			.crossRailBottomPixels(2).build();
		assertEquals(0, frame.getOutline(BenchType.SINGLE, EnumFacing.NORTH).minY, 0);
		assertEquals(2D / 16, frame.getOutline(BenchType.MIDDLE, EnumFacing.NORTH).minY, 0);
		assertEquals(frame.getModelParts(BenchType.MIDDLE).get("cross_rail").minY,
			frame.getOutline(BenchType.MIDDLE, EnumFacing.NORTH).minY, 0);
	}
}
