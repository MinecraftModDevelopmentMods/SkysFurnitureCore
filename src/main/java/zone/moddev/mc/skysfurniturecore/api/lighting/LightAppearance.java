package zone.moddev.mc.skysfurniturecore.api.lighting;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** A content mod can preserve metal, paint or other appearance data across light state changes. */
public interface LightAppearance {

	/**
	 * Appearance policy with ordinary listed states, no tile data and unmodified block-item drops.
	 */
	LightAppearance PLAIN = new LightAppearance() {
	};

	/**
	 * Creates the light's state container; override to add content-owned appearance properties.
	 * @param block owning light block
	 * @param properties required common listed properties, including facing
	 * @return the state container; the default uses the supplied listed properties only
	 */
	default BlockStateContainer states(Block block, IProperty<?>... properties) {
		return new BlockStateContainer(block, properties);
	}

	/**
	 * Adds initial content-owned appearance values to a newly constructed light state.
	 * @param state common initial state
	 * @return the initial state with any appearance defaults; the default returns the argument
	 */
	default IBlockState initial(IBlockState state) {
		return state;
	}

	/**
	 * Adds render-visible appearance from the world, such as a tile-stored metal.
	 * @param state listed light state
	 * @param world block access containing the light
	 * @param pos light position
	 * @return render state with appearance applied; the default returns the argument
	 */
	default IBlockState withVariant(IBlockState state, IBlockAccess world, BlockPos pos) {
		return state;
	}

	/**
	 * @return whether this appearance requires a tile entity; defaults to false
	 */
	default boolean hasTile() {
		return false;
	}

	/**
	 * @return a new appearance tile when hasTile is true; the default returns null
	 */
	default TileEntity createTile() {
		return null;
	}

	/**
	 * Adjusts mining hardness for the stored appearance material.
	 * @param world block access
	 * @param pos light position
	 * @param base content block's configured hardness
	 * @return effective hardness; the default returns base
	 */
	default float hardness(IBlockAccess world, BlockPos pos, float base) {
		return base;
	}

	/**
	 * Adjusts blast resistance for the stored appearance material.
	 * @param world block access
	 * @param pos light position
	 * @param base content block's configured resistance
	 * @return effective resistance; the default returns base
	 */
	default float resistance(IBlockAccess world, BlockPos pos, float base) {
		return base;
	}

	/**
	 * Creates one item retaining any appearance variant.
	 * @param block block whose inventory item should be returned
	 * @param world access to saved appearance data
	 * @param pos light position
	 * @return a new drop stack, or null when block is null
	 */
	default ItemStack drop(Block block, IBlockAccess world, BlockPos pos) {
		return this.drop(block, world, pos, 1);
	}

	/**
	 * Creates an appearance-aware item stack without changing the light.
	 * @param block block whose inventory item should be returned
	 * @param world access to saved appearance data
	 * @param pos light position
	 * @param count requested item count
	 * @return the drop stack; the default uses the block's plain item, or null for a null block
	 */
	default ItemStack drop(Block block, IBlockAccess world, BlockPos pos, int count) {
		return block == null ? null : new ItemStack(block, count);
	}

	/**
	 * Replaces the light using normal neighbour/client update flags while an override can carry appearance data.
	 * @param world owning world
	 * @param pos light position
	 * @param state target listed state
	 * @return whether the state replacement succeeded
	 */
	default boolean replace(World world, BlockPos pos, IBlockState state) {
		return this.replace(world, pos, state, 3);
	}

	/**
	 * Replaces the light with explicit update flags; appearance implementations can transfer tile data around the replacement.
	 * @param world owning world
	 * @param pos light position
	 * @param state target listed state
	 * @param flags Minecraft block update flags
	 * @return whether the replacement succeeded
	 */
	default boolean replace(World world, BlockPos pos, IBlockState state, int flags) {
		return world.setBlockState(pos, state, flags);
	}
}
