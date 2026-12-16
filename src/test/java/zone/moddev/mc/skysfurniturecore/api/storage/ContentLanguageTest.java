package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock.ShelfContentKind;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerBulkBarrel;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerShelfMedia;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockStorageBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelfDisplayDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelvingDefinition;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Unknown fixture keys stay visible, proving that Core does not substitute its own text. */
public class ContentLanguageTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
		GameRegistry.registerTileEntity(BarrelTile.class, "coretest:language_barrel");
	}

	@Test
	public void upholsteredNamesUseTheSuppliedColourPrefix() {
		ItemBlockUpholsteredFurniture item = new ItemBlockUpholsteredFurniture(Blocks.PLANKS)
			.colourNamePrefix("item.contenttest.colour.");
		ItemStack stack = new ItemStack(item);
		UpholsteryColourHelper.setColour(stack, UpholsteryColour.PURPLE);

		assertTrue(item.getItemStackDisplayName(stack).startsWith("item.contenttest.colour.purple "));
	}

	@Test
	public void paddedBenchNamesUseTheSuppliedFormatKey() {
		ItemBlockStorageBench item = new ItemBlockStorageBench(Blocks.PLANKS)
			.colourNamePrefix("item.contenttest.colour.")
			.paddedNameKey("item.contenttest.padded_seat");
		ItemStack stack = new ItemStack(item, 1, ItemBlockStorageBench.colourMetadata(PaddedBenchColour.BLUE));

		assertEquals("item.contenttest.padded_seat", item.getItemStackDisplayName(stack));
	}

	@Test
	public void pickerMenusUseTheContentDefinitions() {
		ShelfDisplayDefinition display = ShelfDisplayDefinition.builder()
			.bottlesAcross(2).bottleRows(1)
			.bottlePickerTitleKey("gui.contenttest.tea_cups")
			.build();
		ShelvingDefinition shelving = ShelvingDefinition.builder()
			.display(display).level("tea").surfaceHeightPixels(1).add().build();
		ShelvingUnitTile shelf = new ShelvingUnitTile(shelving) { };
		ContainerShelfMedia picker = new ContainerShelfMedia(null, null, shelf, 0, ShelfContentKind.BOTTLES);

		assertEquals("gui.contenttest.tea_cups", picker.getTitleKey());

		VesselDefinition vessel = VesselDefinition.builder().fluidCapacityBuckets(2)
			.bulkStorageTitleKey("gui.contenttest.grain_bin").allowBulkStorage().build();
		StorageBarrelTile barrel = new StorageBarrelTile(vessel) { };
		assertEquals("gui.contenttest.grain_bin", new ContainerBulkBarrel(barrel).getTitleKey());
	}

	@Test
	public void genericVesselReloadRetainsItsContentTitles() {
		VesselDefinition vessel = VesselDefinition.builder().fluidCapacityBuckets(2)
			.titleKey("container.contenttest.cask")
			.bulkStorageTitleKey("gui.contenttest.grain_bin").build();
		BarrelTile barrel = new BarrelTile(vessel);
		NBTTagCompound saved = barrel.writeToNBT(new NBTTagCompound());
		BarrelTile reloaded = new BarrelTile();
		reloaded.readFromNBT(saved);

		assertEquals("container.contenttest.cask", reloaded.getContainerNameKey());
		assertEquals("gui.contenttest.grain_bin", reloaded.getBulkStorageTitleKey());
	}
}
