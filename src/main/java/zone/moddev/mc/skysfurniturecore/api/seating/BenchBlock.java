package zone.moddev.mc.skysfurniturecore.api.seating;

import net.minecraft.block.material.Material;

/** Content supplies the seat design; connected placement and metadata are shared. */
public abstract class BenchBlock extends ConnectedBenchBlock {

	/**
	 * Creates a backless connected bench.
	 * @param material Minecraft material
	 * @param resistance stored blast resistance
	 * @param hardness mining hardness
	 */
	protected BenchBlock(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
	}
}