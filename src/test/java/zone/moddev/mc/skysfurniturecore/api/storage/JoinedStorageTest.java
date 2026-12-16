package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.block.JoinedStorageBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class JoinedStorageTest {

	private static final StorageDefinition STORAGE = StorageDefinition.builder()
		.drawer(DrawerDefinition.builder("linen").frontBottomPixels(0).frontHeightPixels(4).inventoryRows(1).build())
		.drawer(DrawerDefinition.builder("tools").frontBottomPixels(4).frontHeightPixels(6).inventoryRows(2).build())
		.drawer(DrawerDefinition.builder("supplies").frontBottomPixels(10).frontHeightPixels(6).inventoryRows(3).build())
		.build();

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
		GameRegistry.registerTileEntity(Drawers.class, "coretest:joined_drawers");
	}

	@Test
	public void threeDifferentDrawersUseTheSamePairingAndOpenStateMechanisms() {
		JoinedStorageBlock block = new JoinedStorageBlock(Material.WOOD, 1, 1) {
			@Override protected StorageDefinition getStorageDefinition() { return STORAGE; }
			@Override public TileEntity createTileEntity(World world, IBlockState state) { return new Drawers(); }
		};
		Drawers left = new Drawers();
		Drawers right = new Drawers();

		assertEquals(3, block.getDrawers().length);
		assertTrue(block.getDefaultState().getPropertyKeys().contains(STORAGE.getDrawer("supplies").getOpenProperty()));
		assertEquals(18, left.getWideDrawer("linen", right).getSizeInventory());
		assertEquals(36, left.getWideDrawer("tools", right).getSizeInventory());
		assertEquals(54, left.getWideDrawer("supplies", right).getSizeInventory());
		for (int meta = 0; meta < 12; meta++) {
			assertEquals(meta, block.getMetaFromState(block.getStateFromMeta(meta)));
		}
	}

	@Test
	public void separatePlacementSurvivesSavingAndClientUpdatesWithoutChangingStoredItems() {
		Drawers tile = new Drawers();
		ItemStack book = new ItemStack(Items.BOOK, 3).setStackDisplayName("Drawer contents");
		tile.getDrawer("linen").setInventorySlotContents(2, book.copy());
		assertFalse(tile.isHorizontalJoinBlocked());
		tile.setHorizontalJoinBlocked(true);

		NBTTagCompound saved = tile.writeToNBT(new NBTTagCompound());
		Drawers reloaded = new Drawers();
		reloaded.readFromNBT(saved);
		assertTrue(reloaded.isHorizontalJoinBlocked());
		assertTrue(ItemStack.areItemStacksEqual(book, reloaded.getDrawer("linen").getStackInSlot(2)));

		Drawers client = new Drawers();
		client.handleUpdateTag(tile.getUpdateTag());
		assertTrue(client.isHorizontalJoinBlocked());
		tile.setHorizontalJoinBlocked(false);
		client.handleUpdateTag(tile.getUpdateTag());
		assertFalse(client.isHorizontalJoinBlocked());

		saved.removeTag("HorizontalJoinBlocked");
		reloaded.readFromNBT(saved);
		assertFalse(reloaded.isHorizontalJoinBlocked());
		assertTrue(ItemStack.areItemStacksEqual(book, reloaded.getDrawer("linen").getStackInSlot(2)));
	}

	private static class Drawers extends JoinedStorageTile {
		Drawers() { super(STORAGE); }
	}
}
