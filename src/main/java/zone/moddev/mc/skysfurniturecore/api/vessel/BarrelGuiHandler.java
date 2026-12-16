package zone.moddev.mc.skysfurniturecore.api.vessel;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

/**
 * Routes barrel GUI requests to a server container or a client-supplied screen factory.
 */
public final class BarrelGuiHandler implements IGuiHandler {

	/**
	 * Client screen factory passed from client initialization so dedicated-server code need not reference a GUI class.
	 */
	public interface ClientFactory {
		/**
		 * Constructs the client screen for a vessel.
		 * @param tile target vessel
		 * @param player local player
		 * @return client screen instance
		 */
		Object open(BarrelTile tile, EntityPlayer player);
	}

	private final ClientFactory screen;

	/**
	 * Creates the GUI router with its client screen factory.
	 * @param screen client-side factory
	 */
	public BarrelGuiHandler(ClientFactory screen) { this.screen = screen; }

	@Override
	public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
		return id == 0 && tile instanceof BarrelTile && ((BarrelTile)tile).isUsableByPlayer(player)
			? new BarrelContainer((BarrelTile)tile, player.inventory) : null;
	}

	@Override
	public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
		return id == 0 && this.screen != null && tile instanceof BarrelTile ? this.screen.open((BarrelTile)tile, player) : null;
	}
}
