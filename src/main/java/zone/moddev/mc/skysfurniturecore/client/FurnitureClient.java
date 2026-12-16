package zone.moddev.mc.skysfurniturecore.client;

import zone.moddev.mc.skysfurniturecore.api.block.FlowerContainerTile;
import zone.moddev.mc.skysfurniturecore.api.item.FireResistantItemEntity;
import zone.moddev.mc.skysfurniturecore.api.block.TableTile;
import zone.moddev.mc.skysfurniturecore.api.storage.BottleRackTile;
import zone.moddev.mc.skysfurniturecore.api.storage.CabinetTile;
import zone.moddev.mc.skysfurniturecore.api.storage.CrateTile;
import zone.moddev.mc.skysfurniturecore.api.storage.GridStorageTile;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageBarrelTile;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageGuiHandler;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageTile;
import zone.moddev.mc.skysfurniturecore.api.storage.ToolRackTile;
import zone.moddev.mc.skysfurniturecore.api.storage.WallShelfTile;
import zone.moddev.mc.skysfurniturecore.api.surface.KnownFoodDisplayTile;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiBarrel;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiBulkBarrel;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiCrate;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiFurnitureLabel;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiShelfMedia;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiStorageCell;
import zone.moddev.mc.skysfurniturecore.client.model.PaddedBenchModelLoader;
import zone.moddev.mc.skysfurniturecore.client.model.UpholsteryModelLoader;
import zone.moddev.mc.skysfurniturecore.client.render.FlowerPotSurfaceRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.FurnitureLabelRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.GridStorageRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceFurnitureRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityBarrelRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityBottleRackRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityCrateRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityGlassVaseRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityShelvingUnitRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.TileEntityToolRackRenderer;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Shared screens and renderers are registered once, regardless of the number of content mods. */
@SideOnly(Side.CLIENT)
public final class FurnitureClient {

	private FurnitureClient() {
	}

	/** Multipart JSON selects its parts from the actual state, so all states share one baked model. */
	public static void registerMultipartModel(Block block) {
		IProperty<?>[] properties = block.getBlockState().getProperties().toArray(new IProperty<?>[0]);
		ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(properties).build());
	}

	/**
	 * Registers Core's model loaders, storage screens, tile renderers and resource-event handlers. Call only during client initialization.
	 */
	public static void register() {
		RenderingRegistry.registerEntityRenderingHandler(FireResistantItemEntity.class,
			manager -> new RenderEntityItem(manager, Minecraft.getMinecraft().getRenderItem()));
		ModelLoaderRegistry.registerLoader(PaddedBenchModelLoader.INSTANCE);
		ModelLoaderRegistry.registerLoader(UpholsteryModelLoader.INSTANCE);

		StorageGuiHandler.setClientFactories(GuiBarrel::new, GuiShelfMedia::new, GuiFurnitureLabel::new);
		StorageGuiHandler.setBulkBarrelScreen(GuiBulkBarrel::new);
		StorageGuiHandler.setCrateScreen(GuiCrate::new);
		StorageGuiHandler.setCellScreen(GuiStorageCell::new);
		ClientRegistry.bindTileEntitySpecialRenderer(GridStorageTile.class,
			new GridStorageRenderer());

		ClientRegistry.bindTileEntitySpecialRenderer(BottleRackTile.class, new TileEntityBottleRackRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(ToolRackTile.class, new TileEntityToolRackRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(StorageBarrelTile.class, new TileEntityBarrelRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(CrateTile.class, new TileEntityCrateRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(FlowerContainerTile.class, new TileEntityGlassVaseRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(CabinetTile.class, new SurfaceFurnitureRenderer<CabinetTile>());
		ClientRegistry.bindTileEntitySpecialRenderer(StorageTile.class, new SurfaceFurnitureRenderer<StorageTile>());
		ClientRegistry.bindTileEntitySpecialRenderer(TableTile.class, new SurfaceFurnitureRenderer<TableTile>());
		ClientRegistry.bindTileEntitySpecialRenderer(WallShelfTile.class, new SurfaceFurnitureRenderer<WallShelfTile>());

		ClientRegistry.bindTileEntitySpecialRenderer(KnownFoodDisplayTile.class,
			new SurfaceFurnitureRenderer<KnownFoodDisplayTile>(0.0D));
		FurnitureLabelRenderer.register();
		TileEntityShelvingUnitRenderer.register();
		FlowerPotSurfaceRenderer.register();
	}
}
