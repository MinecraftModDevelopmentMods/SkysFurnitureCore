package zone.moddev.mc.skysfurniturecore.api.upholstery;

import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;

/**
 * Item, tile and render-state color access preserving the packed block metadata layout.
 */
public final class PaddedBenchColourHelper {

	/**
	 * Item NBT key for the explicit upholstery color name.
	 */
	public static final String COLOUR_TAG = "Color";

	private PaddedBenchColourHelper() {
		throw new IllegalAccessError("This class cannot be instantiated");
	}

	/**
	 * Reads color from a bench tile without creating tiles in a render ChunkCache.
	 * @param world containing block access
	 * @param pos bench position
	 * @return saved color, or red without a compatible tile
	 */
	public static PaddedBenchColour getColour(IBlockAccess world, BlockPos pos) {
		TileEntity tileEntity;
		if (world instanceof ChunkCache) {
			tileEntity = ((ChunkCache)world).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
		} else {
			tileEntity = world.getTileEntity(pos);
		}
		return tileEntity instanceof PaddedBenchTile
				? ((PaddedBenchTile)tileEntity).getColour()
				: PaddedBenchColour.RED;
	}

	/**
	 * Updates a compatible bench tile's color and synchronizes it.
	 * @param world containing world
	 * @param pos bench position
	 * @param colour color, or null for red
	 */
	public static void setColour(World world, BlockPos pos, PaddedBenchColour colour) {
		TileEntity tileEntity = world.getTileEntity(pos);
		if (tileEntity instanceof PaddedBenchTile) {
			((PaddedBenchTile)tileEntity).setColour(colour);
		}
	}

	/**
	 * Reads the saved color tag first, then legacy item metadata; an absent stack defaults to red.
	 * @param stack furniture item
	 * @return resolved bench color
	 */
	public static PaddedBenchColour getColour(ItemStack stack) {
		if (stack != null && stack.hasTagCompound()
				&& stack.getTagCompound().hasKey(COLOUR_TAG)) {
			return PaddedBenchColour.byName(stack.getTagCompound().getString(COLOUR_TAG));
		}
		return stack == null ? PaddedBenchColour.RED
				: PaddedBenchColour.byItemMetadata(stack.getMetadata());
	}

	/**
	 * Writes a color tag in place without changing metadata.
	 * @param stack target item, or null
	 * @param colour color, or null for red
	 * @return the same stack, or null
	 */
	public static ItemStack setColour(ItemStack stack, PaddedBenchColour colour) {
		if (stack == null) {
			return null;
		}
		NBTTagCompound tag = stack.hasTagCompound()
				? stack.getTagCompound() : new NBTTagCompound();
		tag.setString(COLOUR_TAG, colour == null
				? PaddedBenchColour.RED.getSerializedName() : colour.getSerializedName());
		stack.setTagCompound(tag);
		return stack;
	}

	/**
	 * Creates a bench item with matching legacy metadata and explicit color NBT.
	 * @param block registered bench block
	 * @param count item quantity
	 * @param colour non-null color
	 * @return colored item stack
	 */
	public static ItemStack createStack(Block block, int count, PaddedBenchColour colour) {
		return setColour(new ItemStack(Item.getItemFromBlock(block), count,
				colour.getItemMetadata()), colour);
	}

	/**
	 * Adds tile color to an extended render state, leaving ordinary states unchanged.
	 * @param state current state
	 * @param world containing block access
	 * @param pos bench position
	 * @return state with the unlisted color property when supported
	 */
	public static IBlockState withRenderColour(IBlockState state, IBlockAccess world, BlockPos pos) {
		if (state instanceof IExtendedBlockState) {
			return ((IExtendedBlockState)state).withProperty(
					PaddedBenchColourProperty.COLOUR, getColour(world, pos));
		}
		return state;
	}

	/**
	 * Creates one bench drop retaining its saved color.
	 * @param block registered bench block
	 * @param world containing block access
	 * @param pos bench position
	 * @return one-item drop list
	 */
	public static List<ItemStack> getDrops(Block block, IBlockAccess world, BlockPos pos) {
		PaddedBenchColour colour = getColour(world, pos);
		return Collections.singletonList(createStack(block, 1, colour));
	}

	/**
	 * Creates a creative pick item retaining the bench color.
	 * @param block registered bench block
	 * @param world containing world
	 * @param pos bench position
	 * @param state current state
	 * @param target targeted hit
	 * @param player picking player
	 * @return colored bench item
	 */
	public static ItemStack getPickBlock(Block block, World world, BlockPos pos,
			IBlockState state, RayTraceResult target, EntityPlayer player) {
		return createStack(block, 1, getColour(world, pos));
	}
}
