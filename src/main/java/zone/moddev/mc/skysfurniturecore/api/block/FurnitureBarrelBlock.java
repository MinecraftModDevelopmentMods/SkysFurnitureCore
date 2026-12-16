package zone.moddev.mc.skysfurniturecore.api.block;

import zone.moddev.mc.skysfurniturecore.api.storage.StorageBarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelBlock;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Furniture-facing barrel base that adds the ordinary surface-host contract to storage-vessel behavior.
 */
public abstract class FurnitureBarrelBlock extends BarrelBlock {
	/**
	 * Creates a furniture vessel from its fluid and display definition.
	 * @param material Minecraft block material
	 * @param name legacy naming argument; registration assigns names separately
	 * @param resistance blast resistance configured by the block
	 * @param hardness mining hardness
	 * @param definition non-null shared furniture definition
	 */
	public FurnitureBarrelBlock(Material material, String name, float resistance, float hardness, VesselDefinition definition) {
		super(material, name, resistance, hardness, definition);

	}

	@Override
	protected final boolean trySpecialFluidInteraction(BarrelTile barrel, EntityPlayer player,
			EnumHand hand, ItemStack heldItem) {
		return barrel instanceof StorageBarrelTile
			&& this.trySpecialFluidInteraction((StorageBarrelTile)barrel, player, hand, heldItem);
	}

	/**
	 * Hook for a child mod's special fluid containers; the base handles none.
	 * @param barrel target storage vessel
	 * @param player interacting player
	 * @param hand active hand
	 * @param heldItem held container
	 * @return whether the interaction was handled
	 */
	protected boolean trySpecialFluidInteraction(StorageBarrelTile barrel, EntityPlayer player,
			EnumHand hand, ItemStack heldItem) {
		return false;
	}

	@Override
	protected StorageBarrelTile getBarrelEntity(IBlockAccess world, BlockPos pos) {
		BarrelTile barrel = super.getBarrelEntity(world, pos);
		return barrel instanceof StorageBarrelTile ? (StorageBarrelTile)barrel : null;
	}

	@Override
	public abstract TileEntity createTileEntity(World world, IBlockState state);
}
