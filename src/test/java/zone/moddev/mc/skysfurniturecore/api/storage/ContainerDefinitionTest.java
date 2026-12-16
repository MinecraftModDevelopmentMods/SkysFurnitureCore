package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.Test;

public class ContainerDefinitionTest {

	@Test
	public void caseDepthAndInventoryAreIndependentContentChoices() {
		ContainerDefinition narrow = ContainerDefinition.builder("Linen cupboard")
			.inventoryRows(2).depthPixels(6).heightPixels(12).surfaceAtTop().build();
		CabinetTile tile = new CabinetTile(narrow) { };

		assertEquals(18, tile.getSizeInventory());
		assertEquals("Linen cupboard", tile.getName());
		assertEquals(12D / 16, tile.getSurfaceHeight(), 0);
		assertEquals(6D / 16, narrow.getBody().maxZ, 0);
		assertEquals(narrow.getBody().maxY, narrow.getSurface().getHeight(), 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void oversizedPairsAreRejectedBeforeTheyCanOverflowAVanillaWindow() {
		ContainerDefinition.builder("Too wide").inventoryRows(4).pairHorizontally().build();
	}
}
