package zone.moddev.mc.skysfurniturecore.api;

import java.util.function.Supplier;

import zone.moddev.mc.skysfurniturecore.api.block.LampBlock;
import zone.moddev.mc.skysfurniturecore.api.block.SurfaceBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.BackBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelBlock;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;

/** Builds blocks under the calling mod's name. Register the returned block and its ItemBlock normally. */
public final class FurnitureBlocks {
	private FurnitureBlocks() { }

	public static ChairBlock chair(ResourceLocation id, CreativeTabs tab, Material material, double seatHeight,
			AxisAlignedBB shape, AxisAlignedBB... collision) {
		ChairBlock chair = identify(new ChairBlock(material, id.toString(), 5, seatHeight, 2), id, tab);
		chair.setSeatShape(shape, collision);
		return chair;
	}

	public static BackBenchBlock bench(ResourceLocation id, CreativeTabs tab, Material material, double seatHeight,
			AxisAlignedBB shape, AxisAlignedBB... collision) {
		BackBenchBlock bench = identify(new BackBenchBlock(material, id.toString(), 5, false, seatHeight, 2), id, tab);
		bench.setSeatShape(shape, collision);
		return bench;
	}

	public static SurfaceBlock surface(ResourceLocation id, CreativeTabs tab, Material material, AxisAlignedBB shape) {
		return identify(new SurfaceBlock(material, shape), id, tab);
	}

	public static DrawerBlock drawers(ResourceLocation id, CreativeTabs tab, Material material,
			Supplier<? extends DrawerTile> tile, boolean paired, DrawerDefinition... drawers) {
		return identify(new DrawerBlock(material, tile, paired, drawers), id, tab);
	}

	public static LampBlock lamp(ResourceLocation id, CreativeTabs tab, Material material, int brightness, AxisAlignedBB shape) {
		return identify(new LampBlock(material, brightness, shape), id, tab);
	}

	public static BarrelBlock barrel(ResourceLocation id, CreativeTabs tab, Material material, int capacity) {
		return identify(new BarrelBlock(material, id.toString(), 10, 2, capacity), id, tab);
	}

	private static <T extends Block> T identify(T block, ResourceLocation id, CreativeTabs tab) {
		block.setRegistryName(id);
		block.setUnlocalizedName(id.getResourceDomain() + "." + id.getResourcePath());
		block.setCreativeTab(tab);
		return block;
	}
}
