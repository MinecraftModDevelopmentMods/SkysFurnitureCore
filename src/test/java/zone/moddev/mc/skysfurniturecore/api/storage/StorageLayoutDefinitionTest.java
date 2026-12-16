package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;

import net.minecraft.util.math.AxisAlignedBB;

public class StorageLayoutDefinitionTest {

	private static StorageLayoutDefinition.Builder layout() {
		return StorageLayoutDefinition.builder().appearance(FurnitureAppearance.builder()
			.woodTexture("minecraft:blocks/planks_oak").handleTexture("minecraft:blocks/iron_block").build());
	}

	@Test
	public void differentCountsAndRowHeightsDeriveGeometryWithoutTheWardrobeDesign() {
		StorageLayoutDefinition layout = layout().columns(2)
			.row("drawers").heightPixels(6).row("cupboard").heightPixels(18)
			.cell(StorageCellDefinition.drawer("left").row("drawers").column(0).build())
			.cell(StorageCellDefinition.drawer("right").row("drawers").column(1).inventoryRows(2).build())
			.cell(StorageCellDefinition.cupboard("wide").row("cupboard").columnsWide(2).chestCapacity(4).doubleDoors().build())
			.build();

		assertEquals(2, layout.getColumns());
		assertEquals(2, layout.getHeightBlocks());
		assertEquals(3, layout.getCells().size());
		assertSame(layout.getAppearance(), layout.getStorage().getAppearance());
		assertEquals(108, layout.getStorage().getDrawer("wide").getSlots());
		assertEquals(18, layout.getStorage().getDrawer("right").getSlots());
		AxisAlignedBB left = layout.getStorage().getDrawer("left").getBody(layout.getStorage());
		AxisAlignedBB right = layout.getStorage().getDrawer("right").getBody(layout.getStorage());
		assertTrue(left.maxX < right.minX);
		assertEquals(0, layout.getStorage().getDrawer("wide").getTravel(layout.getStorage()), 0);
		assertTrue(layout.getCellPanels("wide", true).stream().anyMatch(panel -> panel.getQuarterTurn() == -1));
		assertTrue(layout.getCellPanels("wide", true).stream().anyMatch(panel -> panel.getQuarterTurn() == 1));
		assertTrue(layout.getCellPanels("wide", true).stream().anyMatch(panel -> panel.getBounds().maxZ > 1));
	}

	@Test
	public void hingeBoundsAreExactForBothSidesAndSharedByRendering() {
		AxisAlignedBB leaf = new AxisAlignedBB(0, 0, 0.9, 1, 2, 1);
		StoragePanel left = new StoragePanel(leaf, Part.WOOD, "left", -1, 0, 1);
		StoragePanel right = new StoragePanel(leaf, Part.WOOD, "right", 1, 1, 1);
		assertEquals(new AxisAlignedBB(0, 0, 1, 0.1, 2, 2).maxZ, left.getBounds().maxZ, 0.000001);
		assertEquals(0, left.getBounds().minX, 0.000001);
		assertEquals(0.9, right.getBounds().minX, 0.000001);
		assertEquals(2, right.getBounds().maxZ, 0.000001);
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsOverlappingCells() {
		layout().row("row").heightBlocks(1)
			.cell(StorageCellDefinition.drawer("one").row("row").build())
			.cell(StorageCellDefinition.drawer("two").row("row").build()).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsUnassignedColumns() {
		layout().columns(2).row("row").heightBlocks(1)
			.cell(StorageCellDefinition.drawer("one").row("row").build()).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsUnknownRows() {
		layout().row("row").heightBlocks(1).cell(StorageCellDefinition.drawer("one").row("missing").build()).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void savedSlotIndicesStayWithinTheExistingByteEncoding() {
		StorageCellDefinition.cupboard("too_large").row("row").chestCapacity(9).build();
	}
}
