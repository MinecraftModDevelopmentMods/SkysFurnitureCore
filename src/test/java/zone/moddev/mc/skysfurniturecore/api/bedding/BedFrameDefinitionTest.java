package zone.moddev.mc.skysfurniturecore.api.bedding;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.End;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.Level;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.WidthPart;

import net.minecraft.util.math.AxisAlignedBB;

public class BedFrameDefinitionTest {

	@Test
	public void mattressPillowAndBoundsFollowNamedDimensions() {
		BedFrameDefinition frame = BedFrameDefinition.builder()
			.widthPixels(12)
			.depthPixels(14)
			.mattressBottomPixels(6)
			.mattressThicknessPixels(4)
			.pillowThicknessPixels(2)
			.build();
		Map<String, AxisAlignedBB> parts = frame.getModelParts(End.HEAD, WidthPart.SINGLE, Level.LOWER);
		AxisAlignedBB mattress = parts.get("mattress");
		AxisAlignedBB pillow = parts.get("pillow");
		AxisAlignedBB selection = frame.getBounds(End.HEAD, WidthPart.SINGLE);

		assertEquals(6D / 16, mattress.minY, 0);
		assertEquals(10D / 16, mattress.maxY, 0);
		assertEquals(mattress.maxY, pillow.minY, 0);
		assertEquals(pillow.maxY, selection.maxY, 0);
		assertEquals(2D / 16, selection.minX, 0);
		assertEquals(14D / 16, selection.maxX, 0);
		assertEquals(2D / 16, selection.minZ, 0);
		assertEquals(15D / 16, selection.maxZ, 0);
		assertEquals(14D / 16, parts.get("left_post").maxY, 0);
		assertEquals(1D / 16, parts.get("cover").maxY - parts.get("cover").minY, 0);
	}

	@Test
	public void depthPostsAndPillowDeriveFromWidthAndRailThickness() {
		BedFrameDefinition frame = BedFrameDefinition.builder().widthPixels(14).railThicknessPixels(0.75).build();
		Map<String, AxisAlignedBB> parts = frame.getModelParts(End.HEAD, WidthPart.SINGLE, Level.LOWER);

		assertEquals(14, frame.getDepthPixels(), 0);
		assertEquals(1.5, frame.getPostWidthPixels(), 0);
		assertEquals(3D / 16, parts.get("pillow").maxZ - parts.get("pillow").minZ, 0);
		assertEquals(parts.get("pillow").maxZ + 0.75 / 16, parts.get("cover").minZ, 0);
	}

	@Test
	public void doubleBedHalvesMeetWithoutInnerPosts() {
		BedFrameDefinition frame = BedFrameDefinition.builder().build();
		Map<String, AxisAlignedBB> left = frame.getModelParts(End.HEAD, WidthPart.LEFT, Level.LOWER);
		Map<String, AxisAlignedBB> right = frame.getModelParts(End.HEAD, WidthPart.RIGHT, Level.LOWER);

		assertFalse(left.containsKey("right_post"));
		assertFalse(right.containsKey("left_post"));
		assertEquals(1, left.get("mattress").maxX, 0);
		assertEquals(0, right.get("mattress").minX, 0);
		assertEquals(1, left.get("cover").maxX, 0);
		assertEquals(0, right.get("cover").minX, 0);
		assertSame(left, frame.getModelParts(End.HEAD, WidthPart.LEFT, Level.LOWER));
	}

	@Test
	public void canopyCopyKeepsLinenDimensionsAndExtendsItsPosts() {
		BedFrameDefinition wood = BedFrameDefinition.builder().build();
		BedFrameDefinition canopy = wood.toBuilder().canopyThicknessPixels(3).build();
		Map<String, AxisAlignedBB> upper = canopy.getModelParts(End.FOOT, WidthPart.SINGLE, Level.UPPER);

		assertFalse(wood.hasCanopy());
		assertTrue(canopy.hasCanopy());
		assertEquals(wood.getBounds(End.HEAD, WidthPart.SINGLE), canopy.getBounds(End.HEAD, WidthPart.SINGLE));
		assertEquals(13D / 16, upper.get("selection").minY, 0);
		assertEquals(1, upper.get("selection").maxY, 0);
		assertEquals(1, upper.get("left_post").maxY, 0);
		assertEquals(1, canopy.getModelParts(End.HEAD, WidthPart.SINGLE, Level.LOWER).get("left_post").maxY, 0);
		assertEquals(12D / 16, wood.getModelParts(End.HEAD, WidthPart.SINGLE, Level.LOWER).get("left_post").maxY, 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void invalidDimensionsAreRejected() {
		BedFrameDefinition.builder().widthPixels(4).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void absentCanopyCannotSupplyAnUpperShape() {
		BedFrameDefinition.builder().build().getBounds(End.HEAD, WidthPart.SINGLE, Level.UPPER);
	}

	@Test(expected = IllegalArgumentException.class)
	public void nonFiniteDimensionsAreRejected() {
		BedFrameDefinition.builder().mattressThicknessPixels(Double.NaN);
	}
}
