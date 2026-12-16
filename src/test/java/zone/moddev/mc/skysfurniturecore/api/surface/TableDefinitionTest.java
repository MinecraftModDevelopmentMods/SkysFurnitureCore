package zone.moddev.mc.skysfurniturecore.api.surface;

import static org.junit.Assert.*;

import org.junit.Test;

import net.minecraft.util.math.AxisAlignedBB;

public class TableDefinitionTest {

	@Test
	public void cornerSupportsAndJoinedEdgesFollowTheChosenDimensions() {
		TableDefinition table = TableDefinition.builder().topWidthPixels(14).topHeightPixels(16)
			.topThicknessPixels(3).cornerLegWidthPixels(2).legInsetPixels(2).build();

		assertEquals(new AxisAlignedBB(1D / 16, 13D / 16, 1D / 16, 15D / 16, 1, 15D / 16), table.getTop());
		assertEquals(new AxisAlignedBB(2D / 16, 0, 2D / 16, 4D / 16, 13D / 16, 4D / 16), table.getSupports(0).get(0));
		assertEquals(4, table.getSupports(0).size());
		assertEquals(2, table.getSupports(1).size());
		assertEquals(0, table.getSupports(15).size());
		assertEquals(0, TableDefinition.joinedPanel(table.getTop(), 8).minX, 0);
	}

	@Test
	public void rectangularPedestalDesignDoesNotRequireFourLegsOrSquareTops() {
		TableDefinition table = TableDefinition.builder().topWidthPixels(12).topDepthPixels(8)
			.topHeightPixels(14).topThicknessPixels(2).pedestalWidthPixels(4).build();

		for (int mask = 0; mask < 16; mask++) {
			assertEquals(1, table.getSupports(mask).size());
			assertEquals(new AxisAlignedBB(6D / 16, 0, 6D / 16, 10D / 16, 12D / 16, 10D / 16), table.getSupports(mask).get(0));
		}
		assertEquals(4D / 16, table.getTop().minZ, 0);
	}

	@Test
	public void lowerShelfHasItsOwnHeightAndInset() {
		TableDefinition table = TableDefinition.builder().topHeightPixels(9).topThicknessPixels(2)
			.lowerShelfHeightPixels(4).lowerShelfInsetPixels(3).build();

		assertEquals(new AxisAlignedBB(3D / 16, 3D / 16, 3D / 16, 13D / 16, 4D / 16, 13D / 16), table.getLowerShelf());
	}
}
