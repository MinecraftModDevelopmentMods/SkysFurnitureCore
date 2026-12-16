package zone.moddev.mc.skysfurniturecore.api.geometry;

import static org.junit.Assert.*;

import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.display.ProduceFurnitureDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightGeometry;
import zone.moddev.mc.skysfurniturecore.api.seating.BackrestDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.UpholsteredSeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.FlowerContainerDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.PlantStemDefinition;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;

public class ContentGeometryTest {

	@Test
	public void hollowVesselInfersDepthAndBaseFromItsWidthAndWall() {
		HollowVesselDefinition vessel = HollowVesselDefinition.builder()
			.widthPixels(10).heightPixels(12).wallThicknessPixels(1).build();
		assertEquals(box(3, 0, 3, 13, 12, 13), vessel.getBounds());
		assertEquals(box(4, 0, 4, 12, 1, 12), vessel.getModelParts().get("base"));
		assertEquals(box(3, 0, 3, 4, 12, 13), vessel.getModelParts().get("left"));
		assertEquals(5, vessel.getModelParts().size());
		assertSame(vessel.getBounds(), FlowerContainerDefinition.builder().shape(vessel).build().getBounds());
	}

	@Test
	public void rectangularVesselSupportsIndependentBaseThicknessAndPanelOverlap() {
		HollowVesselDefinition vessel = HollowVesselDefinition.builder()
			.widthPixels(8).depthPixels(6).heightPixels(10)
			.wallThicknessPixels(1).baseThicknessPixels(2).panelOverlapPixels(0.25).build();
		assertEquals(box(4.75, 0, 5, 11.25, 10, 6), vessel.getModelParts().get("front"));
		assertEquals(2D / 16, vessel.getModelParts().get("base").maxY, 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void vesselRejectsWallsThatFillItsInterior() {
		HollowVesselDefinition.builder().widthPixels(2).wallThicknessPixels(1).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void vesselRejectsNonFiniteDimensions() {
		HollowVesselDefinition.builder().heightPixels(Double.NaN);
	}

	@Test(expected = UnsupportedOperationException.class)
	public void publishedModelPartsCannotBeMutated() {
		HollowVesselDefinition.builder().build().getModelParts().clear();
	}

	@Test
	public void leavesMeetTheStemAndInferTheirThickness() {
		PlantStemDefinition stem = PlantStemDefinition.builder().widthPixels(0.75).topPixels(10)
			.leaf(PlantStemDefinition.Side.LEFT).bottomPixels(3).topPixels(4).reachFromCentrePixels(2).add()
			.leaf(PlantStemDefinition.Side.RIGHT).bottomPixels(6).topPixels(7).reachFromCentrePixels(3).add()
			.build();
		assertEquals(box(-0.375, 0, -0.375, 0.375, 10, 0.375), stem.getPieces().get(0));
		assertEquals(box(-2, 3, -0.25, -0.375, 4, 0.25), stem.getPieces().get(1));
		assertEquals(box(0.375, 6, -0.25, 3, 7, 0.25), stem.getPieces().get(2));
	}

	@Test(expected = IllegalArgumentException.class)
	public void leavesMustFitOnTheStem() {
		PlantStemDefinition.builder().topPixels(4)
			.leaf(PlantStemDefinition.Side.RIGHT).bottomPixels(3).topPixels(5).reachFromCentrePixels(2).add().build();
	}

	@Test
	public void multipartSeatDerivesArmsAndBackFromTheSeatPanel() {
		UpholsteredSeatDefinition seat = UpholsteredSeatDefinition.builder()
			.seatWidthPixels(12).seatTopHeightPixels(9).armWidthPixels(2)
			.armHeightAboveSeatPixels(4).backHeightAboveSeatPixels(7).build();
		assertEquals(box(2, 7, 2, 14, 9, 14), seat.getOutline());
		assertEquals(box(1, 0, 2, 3, 13, 14), seat.getModelParts().get("left_arm"));
		assertEquals(box(3, 0, 13, 13, 16, 15), seat.getModelParts().get("back"));
		assertEquals(6D / 16, seat.getSittingHeight(), 0);
		AxisAlignedBB[] collision = seat.getCollisionBoxes();
		collision[0] = null;
		assertNotNull(seat.getCollisionBoxes()[0]);
	}

	@Test
	public void backrestInfersWingsAndSupportsAnIndependentCrown() {
		BackrestDefinition back = BackrestDefinition.builder().widthPixels(14).heightPixels(12)
			.depthPixels(7).wingHeightPixels(10).crownHeightPixels(2).build();
		assertEquals(box(2, 0, 9, 14, 12, 16), back.getOutline());
		assertEquals(box(1, 0, 9, 3, 10, 16), back.getModelParts().get("left_wing"));
		assertEquals(box(3, 10, 8, 13, 12, 15), back.getModelParts().get("crown"));
	}

	@Test(expected = IllegalArgumentException.class)
	public void backrestRejectsOverlappingWings() {
		BackrestDefinition.builder().widthPixels(4).wingWidthPixels(2).build();
	}

	@Test
	public void racksReuseTheTrayAndInferTheirEmptyClickBand() {
		ProduceFurnitureDefinition tray = ProduceFurnitureDefinition.trayStack()
			.trayWidthPixels(12).trayHeightPixels(6)
			.trayModelPrefix(new ResourceLocation("example", "tray_")).build();
		ProduceFurnitureDefinition rack = ProduceFurnitureDefinition.rack().trayDefinition(tray)
			.frameWidthPixels(16).emptySocketBottomPixels(-1).emptySocketHeightPixels(3)
			.frameModelPrefix(new ResourceLocation("example", "rack_"))
			.socket().heightPixels(3).add().socket().heightPixels(14).clickBottomPixels(12).add().build();
		assertSame(tray.getTrayBounds(), rack.getTrayBounds());
		assertEquals(box(-6, -1, -6, 6, 2, 6), rack.getEmptySocketBounds());
		assertEquals(box(0, 0, 0, 16, 16, 16), rack.getFrameBounds());
		assertEquals(6D / 16, tray.height(1), 0);
		assertEquals(0, rack.slotAt(11.99 / 16));
		assertEquals(1, rack.slotAt(12D / 16));
		assertEquals(new ResourceLocation("example", "tray_oak"), rack.getTrayModel("oak"));
	}

	@Test
	public void lightRotationHonoursEveryCanonicalFacing() {
		AxisAlignedBB outline = box(1, 2, 3, 6, 9, 11);
		AxisAlignedBB target = box(0, 1, 2, 8, 10, 12);
		for (EnumFacing canonical : EnumFacing.Plane.HORIZONTAL) {
			LightGeometry geometry = LightGeometry.rotated(canonical, outline, target);
			assertEquals(outline, geometry.get(canonical).outline);
			assertEquals(target, geometry.get(canonical).clickTarget);
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				assertEquals(geometry.get(facing).outline, geometry.get(facing).collision.get(0));
			}
		}
	}

	private static AxisAlignedBB box(double x, double y, double z, double right, double top, double front) {
		return new AxisAlignedBB(x / 16, y / 16, z / 16, right / 16, top / 16, front / 16);
	}
}
