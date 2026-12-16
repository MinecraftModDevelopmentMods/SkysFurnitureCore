package zone.moddev.mc.skysfurniturecore.api.container;

import zone.moddev.mc.skysfurniturecore.api.block.ShelvingUnitBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.ShelvingUnitTile;

import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Label edit session targeting one named shelving level.
 */
public final class ContainerShelfLabel extends ContainerFurnitureLabel {

	/**
	 * Creates an editor for a shelf level.
	 * @param world containing world
	 * @param pos shelf position
	 * @param shelf expected shelving block
	 * @param tile shelf owner, or null for a client placeholder
	 * @param levelIndex zero-based level index
	 * @param hand hand holding a new sign
	 */
	public ContainerShelfLabel(World world, BlockPos pos, ShelvingUnitBlock shelf, ShelvingUnitTile tile,
			int levelIndex, EnumHand hand) {
		super(world, pos, shelf, tile, tile == null ? null : tile.getLevel(levelIndex).getLabel(), hand,
			(sign, text) -> shelf.writeLabel(world, pos, levelIndex, sign, text));
	}
}
