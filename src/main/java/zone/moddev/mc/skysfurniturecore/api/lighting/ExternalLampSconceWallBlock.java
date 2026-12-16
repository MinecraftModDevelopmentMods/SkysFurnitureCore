package zone.moddev.mc.skysfurniturecore.api.lighting;

import java.util.Random;

import zone.moddev.mc.skysfurniturecore.client.particle.LightEffectRegistry;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Wall-supported counterpart of an external-source floor mount; its geometry and effects follow the horizontal facing.
 */
public abstract class ExternalLampSconceWallBlock extends WallSealedLightMountBlock {
	/**
	 * Creates a wall-mounted holder for an external mod's removable light source.
	 * @param materialIn Minecraft material used for the block
	 * @param name legacy naming argument; registry and translation names are assigned separately by the content mod
	 * @param resistance stored blast-resistance value
	 * @param hardness stored mining-hardness value
	 */
	public ExternalLampSconceWallBlock(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
		LightEffectRegistry.tick(this.getLightDefinition(), state, world, pos, random);
	}

	@Override
	protected Block getContentBlock() {
		return this.getLightDefinition().get(LightDefinition.Link.CONTENT);
	}

	@Override
	protected Block getWallVariant() {
		return this.getLightDefinition().get(LightDefinition.Link.WALL);
	}

}
