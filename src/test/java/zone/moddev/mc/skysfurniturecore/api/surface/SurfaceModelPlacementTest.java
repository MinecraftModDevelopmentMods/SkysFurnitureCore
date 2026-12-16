package zone.moddev.mc.skysfurniturecore.api.surface;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

public class SurfaceModelPlacementTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
		VanillaShelfDisplay.register();
	}

	@Test
	public void allVanillaBucketsUseTheirAuthoredVolumeOnLooseSurfaces() {
		for (Item item : new Item[]{Items.BUCKET, Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.MILK_BUCKET}) {
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				AxisAlignedBB bounds = SurfaceContentRegistry.describe(new ItemStack(item)).getBounds(facing);
				assertEquals(0, bounds.minY, 0);
				assertEquals(6.4D / 16, bounds.maxY, 0.000001D);
				assertEquals((facing.getAxis() == EnumFacing.Axis.X ? 6.8D : 7.2D) / 16, bounds.maxX - bounds.minX, 0.000001D);
			}
		}
	}

	@Test
	public void loosePlacementDoesNotApplyTheShelfsDepthOrCapacityLimits() {
		SurfaceContentRegistry.Descriptor bucket = VanillaShelfDisplay.WATER_BUCKET.getShelfModel();
		ShelfLayout.Placement pose = ShelfLayout.onSurface(bucket);
		assertEquals(1, pose.scale, 0);
		assertEquals(0, pose.x, 0);
		assertEquals(0, pose.z, 0);
		assertEquals(bucket.getBounds(EnumFacing.NORTH), pose.bounds);
	}

	@Test
	public void bucketNameAndItemDataSurviveSurfaceSerialization() {
		ItemStack original = new ItemStack(Items.WATER_BUCKET).setStackDisplayName("Water for the inn");
		original.getTagCompound().setInteger("Provenance", 73);
		SurfaceSetting setting = new SurfaceSetting();
		setting.setSingleItem(original, EnumFacing.WEST);
		NBTTagCompound tag = new NBTTagCompound();
		setting.writeToNBT(tag);
		SurfaceSetting restored = new SurfaceSetting();
		restored.readFromNBT(tag);
		assertTrue(ItemStack.areItemStacksEqual(original, restored.getItem(SurfaceSetting.Slot.CENTER)));
		assertEquals(EnumFacing.WEST, restored.getFacing(SurfaceSetting.Slot.CENTER));
	}
}
