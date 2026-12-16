package zone.moddev.mc.skysfurniturecore.api.surface;

import static org.junit.Assert.*;
import org.junit.BeforeClass;
import org.junit.Test;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.registry.GameRegistry;
import zone.moddev.mc.skysfurniturecore.api.storage.ShelvingUnitTile;

public class ShelvingDefinitionTest {
	private static final ShelvingDefinition DESIGN = ShelvingDefinition.builder().depthPixels(12)
		.level("breakfast").savedTag("BreakfastContents").surfaceHeightPixels(1).add()
		.level("lunch").surfaceHeightPixels(6).add()
		.level("supper").surfaceHeightPixels(11).add().build();

	public static class PantryTile extends ShelvingUnitTile {
		public PantryTile() { super(DESIGN); }
	}

	@BeforeClass public static void bootstrap() {
		Bootstrap.register();
		GameRegistry.registerTileEntity(PantryTile.class, "coretest:pantry");
	}

	@Test public void eachNamedLevelHasItsOwnExactSavedItemsAndHeight() {
		PantryTile tile = new PantryTile();
		for (int index = 0; index < tile.getLevels().size(); index++) {
			ItemStack bread = new ItemStack(Items.BREAD).setStackDisplayName("Meal " + index);
			tile.getLevel(index).getSurfaceSetting().setSingleItem(bread, net.minecraft.util.EnumFacing.EAST);
		}
		NBTTagCompound saved = tile.writeToNBT(new NBTTagCompound());
		assertTrue(saved.hasKey("BreakfastContents"));
		assertFalse(saved.hasKey("LowerShelf"));
		assertFalse(saved.hasKey("UpperShelf"));
		PantryTile loaded = new PantryTile();
		loaded.readFromNBT(saved);
		assertEquals(3, loaded.getLevels().size());
		for (int index = 0; index < loaded.getLevels().size(); index++) {
			assertEquals("Meal " + index, loaded.getLevel(index).getSurfaceSetting().getCompatibilityItem().getDisplayName());
			assertEquals((1 + index * 5) / 16D, loaded.getLevel(index).getSurfaceHeight(), 0);
		}
		assertSame(loaded.getLevel(1), loaded.getLevel("lunch"));
		assertEquals(2, DESIGN.levelAt(0.9));
	}

	@Test(expected = IllegalArgumentException.class)
	public void duplicateSaveTagsAreRejected() {
		ShelvingDefinition.builder().level("a").savedTag("same").surfaceHeightPixels(1).add()
			.level("b").savedTag("same").surfaceHeightPixels(9).add().build();
	}
}
