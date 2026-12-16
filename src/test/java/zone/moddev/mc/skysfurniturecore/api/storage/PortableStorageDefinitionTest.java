package zone.moddev.mc.skysfurniturecore.api.storage;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.BeforeClass;
import net.minecraft.init.Bootstrap;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class PortableStorageDefinitionTest {

	@BeforeClass
	public static void bootstrap() { Bootstrap.register(); }

	@Test
	public void differentCrateLayoutKeepsEverySlotAndExactItemData() {
		ContainerDefinition definition = ContainerDefinition.builder("Small travel chest")
			.inventoryRows(3).inventoryColumns(5).build();
		CrateTile crate = new CrateTile(definition) { };
		ItemStack item = new ItemStack(Items.IRON_PICKAXE, 1, 47).setStackDisplayName("Travel tool");
		crate.getInventory().setInventorySlotContents(14, item);

		crate.setSealed(true);
		NBTTagCompound data = crate.writeDropData();
		CrateTile loaded = new CrateTile(definition) { };
		loaded.readFromNBT(data);
		assertEquals(15, loaded.getInventory().getSizeInventory());
		assertEquals(item.writeToNBT(new NBTTagCompound()), loaded.getInventory().getStackInSlot(14).writeToNBT(new NBTTagCompound()));
	}
}
