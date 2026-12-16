package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.Test;

import net.minecraft.util.math.AxisAlignedBB;

public class PanelledFrameDefinitionTest {

	@Test
	public void squareFootprintPanelsSurfaceAndThreeDrawersDeriveFromOneFrame() {
		StorageDefinition storage = StorageDefinition.builder()
			.frame(PanelledFrameDefinition.builder().bodyWidthPixels(14).heightPixels(16).cornerFeetPixels(1).build())
			.topSurface("worktop")
			.drawer(DrawerDefinition.builder("linen").inventoryRows(1).build())
			.drawer(DrawerDefinition.builder("supplies").inventoryRows(2).build())
			.drawer(DrawerDefinition.builder("tools").inventoryRows(3).build())
			.build();

		assertEquals(14, storage.getSurface().getTopWidthPixels(), 0);
		assertEquals(14, storage.getSurface().getTopDepthPixels(), 0);
		assertEquals(16, storage.getSurface().getHeightPixels(), 0);
		assertEquals(2, storage.getFrameParts().keySet().stream().filter(key -> key.startsWith("divider_")).count());
		assertEquals(4, storage.getFrameParts().keySet().stream().filter(key -> key.startsWith("foot_")).count());

		AxisAlignedBB lower = storage.getDrawer("tools").getBody(storage);
		AxisAlignedBB middle = storage.getDrawer("supplies").getBody(storage);
		AxisAlignedBB upper = storage.getDrawer("linen").getBody(storage);
		assertEquals(11.75, (lower.maxX - lower.minX) * 16, 0);
		assertEquals((lower.maxY - lower.minY), (upper.maxY - upper.minY), 0.000001);
		assertEquals(0.75, (middle.minY - lower.maxY) * 16, 0.000001);
		assertEquals(0.75, (upper.minY - middle.maxY) * 16, 0.000001);
		assertEquals(0.5, storage.getFrame().getDividerThicknessPixels(), 0);
		assertEquals(0.125, storage.getFrame().getDrawerClearancePixels(), 0);
	}

	@Test
	public void rectangularFootlessFrameSupportsUnequalDrawerHeightsAndNoSurface() {
		StorageDefinition storage = StorageDefinition.builder()
			.frame(PanelledFrameDefinition.builder().bodyWidthPixels(16).bodyDepthPixels(8).build())
			.drawer(DrawerDefinition.builder("small").frontHeightPixels(3).build())
			.drawer(DrawerDefinition.builder("large").build())
			.build();

		assertNull(storage.getSurface());
		assertFalse(storage.getFrameParts().keySet().stream().anyMatch(key -> key.startsWith("foot_")));
		assertEquals(7, (storage.getInteriorBounds().maxZ - storage.getInteriorBounds().minZ) * 16, 0);
		AxisAlignedBB small = storage.getDrawer("small").getBody(storage);
		AxisAlignedBB large = storage.getDrawer("large").getBody(storage);
		assertEquals(3, (small.maxY - small.minY) * 16, 0);
		assertEquals(10, (large.maxY - large.minY) * 16, 0);
		assertEquals(1, storage.getFrameParts().keySet().stream().filter(key -> key.startsWith("divider_")).count());
	}

	@Test(expected = UnsupportedOperationException.class)
	public void sharedModelPartsCannotMutateRuntimeGeometry() {
		StorageDefinition.builder().frame(PanelledFrameDefinition.builder().build()).build().getFrameParts().clear();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsPanelsThatConsumeTheInterior() {
		PanelledFrameDefinition.builder().bodyWidthPixels(2).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsDrawersTooDeepForTheFrame() {
		StorageDefinition.builder().frame(PanelledFrameDefinition.builder().bodyDepthPixels(8).build())
			.drawerDepthPixels(8).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsAutomaticHeightsWithoutAFrame() {
		StorageDefinition.builder().drawer(DrawerDefinition.builder("unresolved").build()).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsStacksThatCannotFitBetweenThePanels() {
		StorageDefinition.builder().frame(PanelledFrameDefinition.builder().heightPixels(4).build())
			.drawer(DrawerDefinition.builder("upper").frontHeightPixels(2).build())
			.drawer(DrawerDefinition.builder("lower").build()).build();
	}
}
