package zone.moddev.mc.skysfurniturecore;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceInteractionRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.VanillaSurfaceBottles;
import zone.moddev.mc.skysfurniturecore.api.surface.VanillaSurfaceFoods;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceRenderRegistry;
import zone.moddev.mc.skysfurniturecore.client.render.VanillaFoodRenderer;
import zone.moddev.mc.skysfurniturecore.api.seating.FurnitureSeat;
import zone.moddev.mc.skysfurniturecore.api.block.SurfaceTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelAgingRegistry;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelBulkStorage;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelGuiHandler;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.FluidAgingRegistry;
import zone.moddev.mc.skysfurniturecore.client.render.CoreBarrelScreen;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceTileRenderer;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = SkysFurnitureCore.MODID, name = "Skys Furniture Core", useMetadata = true,
	acceptedMinecraftVersions = "[1.10.2]")
public final class SkysFurnitureCore {
	public static final String MODID = "skysfurniturecore";
	@Mod.Instance(MODID)
	public static SkysFurnitureCore instance;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		EntityRegistry.registerModEntity(FurnitureSeat.class, MODID + ":seat", 0, this, 80, 1, false);
		GameRegistry.registerTileEntity(SurfaceTile.class, MODID + ":surface");
		GameRegistry.registerTileEntity(BarrelTile.class, MODID + ":barrel");
		VanillaSurfaceFoods.register();
		VanillaSurfaceBottles.register();
		BarrelGuiHandler.ClientFactory screen = event.getSide().isClient() ? Client.register() : null;
		NetworkRegistry.INSTANCE.registerGuiHandler(this, new BarrelGuiHandler(screen));
	}

	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		SurfaceContentRegistry.freeze();
		SurfaceInteractionRegistry.freeze();
		BarrelAgingRegistry.freeze();
		BarrelBulkStorage.freeze();
		FluidAgingRegistry.freeze();
		if (event.getSide().isClient()) {
			SurfaceRenderRegistry.freeze();
		}
	}

	@SideOnly(Side.CLIENT)
	private static final class Client {
		static BarrelGuiHandler.ClientFactory register() {
			VanillaFoodRenderer.register();
			ClientRegistry.bindTileEntitySpecialRenderer(SurfaceTile.class, new SurfaceTileRenderer());
			return (tile, player) -> new CoreBarrelScreen(tile, player.inventory);
		}
	}
}
