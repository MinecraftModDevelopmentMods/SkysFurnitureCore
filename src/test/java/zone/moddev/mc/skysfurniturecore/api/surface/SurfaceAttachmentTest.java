package zone.moddev.mc.skysfurniturecore.api.surface;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.block.LowTableBlock;
import zone.moddev.mc.skysfurniturecore.api.block.TableTile;
import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock.ShelfContentKind;
import zone.moddev.mc.skysfurniturecore.api.storage.WallShelfTile;

import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IStringSerializable;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class SurfaceAttachmentTest {

	private enum ModelState implements IStringSerializable {
		NONE("none"), BLUE_CRYSTAL("blue_crystal");
		private final String name;
		ModelState(String name) {
			this.name = name;
		}

		@Override
		public String getName() {
			return this.name;
		}
	}

	public static final class ExampleTable extends TableTile {
	}

	public static final class ExampleShelf extends WallShelfTile {
		public ExampleShelf() {
			super(WallShelfDefinition.builder().embeddedSlots(9).build());
		}
	}

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
		GameRegistry.registerTileEntity(ExampleTable.class, "attachmenttest:table");
		GameRegistry.registerTileEntity(ExampleShelf.class, "attachmenttest:shelf");
		SurfaceAttachments.register("attachmenttest", SurfaceAttachmentDefinition.builder("blue_crystal").item(Blocks.SEA_LANTERN).lightLevel(7).allowEmbedding().build());
	}

	@Test
	public void anotherModSuppliesItsOwnModelStatesWithoutALightCatalogue() {
		SurfaceAttachmentStates<ModelState> states = new SurfaceAttachmentStates<>(ModelState.class);
		LowTableBlock table = new LowTableBlock(Material.GLASS, "test", 1, 1) {
			@Override
			protected SurfaceAttachmentStates<?> getAttachmentStates() {
				return states;
			}

			@Override
			public TableDefinition getTableDefinition() {
				return TableDefinition.builder().topHeightPixels(6).build();
			}
		};
		assertTrue(states.isEmpty(table.getDefaultState()));
		assertSame(ModelState.BLUE_CRYSTAL, states.apply(table.getDefaultState(), "blue_crystal").getValue(states.getProperty()));
		// Table joins are derived from neighbours; only the existing data-presence bit is saved in metadata.
		for (int meta = 0; meta < 16; meta++)
			assertEquals(meta & 1, table.getMetaFromState(table.getStateFromMeta(meta)));
	}

	@Test
	public void tableAndShelfKeepContentOwnedStateNamesAndExactItemData() {
		ItemStack source = new ItemStack(Blocks.SEA_LANTERN);
		source.setStackDisplayName("A different mod's crystal");
		ExampleTable table = new ExampleTable();
		assertTrue(table.setEmbeddedContent("blue_crystal", source));
		NBTTagCompound saved = table.writeToNBT(new NBTTagCompound());
		assertEquals("blue_crystal", saved.getString("EmbeddedContent"));
		ExampleTable loaded = new ExampleTable();
		loaded.readFromNBT(saved);
		assertEquals(7, loaded.getEmbeddedLightLevel());
		assertTrue(ItemStack.areItemStacksEqual(source, loaded.removeEmbeddedItem()));

		ExampleShelf shelf = new ExampleShelf();
		assertTrue(shelf.addEmbeddedContent(ShelfContentKind.ATTACHMENT, source));
		saved = shelf.writeToNBT(new NBTTagCompound());
		assertEquals("blue_crystal", saved.getString("EmbeddedKind"));
		ExampleShelf reloaded = new ExampleShelf();
		reloaded.readFromNBT(saved);
		assertEquals("blue_crystal", reloaded.getShelfContents());
		assertEquals(7, reloaded.getEmbeddedLightLevel());
		assertTrue(ItemStack.areItemStacksEqual(source, reloaded.removeLastEmbeddedItem()));
	}

	@Test
	public void anUnboundTileKeepsTheOldStateOnlyTagUntilItCanResolveItsOwner() {
		NBTTagCompound legacy = new NBTTagCompound();
		legacy.setString("EmbeddedLamp", "blue_crystal");
		ExampleShelf shelf = new ExampleShelf();
		shelf.readFromNBT(legacy);
		assertEquals("blue_crystal", shelf.writeToNBT(new NBTTagCompound()).getString("EmbeddedLamp"));
	}

	@Test
	public void heightAdjustmentBelongsToTheDescriptorAndDoesNotAlterLooseBounds() {
		SurfaceContentRegistry.Descriptor original = new SurfaceContentRegistry.Descriptor(SurfaceSetting.Category.SINGLETON, .3, .4);
		SurfaceContentRegistry.Descriptor shortened = original.withShelfLayout(ShelfLayout.SIDE_BY_SIDE).withShelfHeightScale(.7).withFittedShelfModel().withProduceTray();
		assertEquals(1, original.getShelfHeightScale(), 0);
		assertEquals(original.getBounds(net.minecraft.util.EnumFacing.NORTH), shortened.getBounds(net.minecraft.util.EnumFacing.NORTH));
		for (int index = 0; index < 2; index++) {
			ShelfLayout.Placement placement = shortened.getShelfLayout().place(index, shortened);
			assertEquals(.7, placement.scaleY, 0);
			assertEquals(.28, placement.bounds.maxY, .0000001);
		}
	}
}
