package zone.moddev.mc.skysfurniturecore.api.upholstery;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;

/**
 * Item, tile and render-state color access preserving the packed block metadata layout.
 */
public final class UpholsteryColourHelper {

	/**
	 * Item NBT key for the explicit upholstery color name.
	 */
	public static final String COLOUR_TAG = "Color";
	private UpholsteryColourHelper() { }

	/**
	 * Reads explicit color NBT before legacy metadata; an absent stack defaults to red.
	 * @param stack furniture item
	 * @return resolved color
	 */
	public static UpholsteryColour getColour(ItemStack stack) {
		if (stack == null) return UpholsteryColour.RED;
		if (stack.hasTagCompound() && stack.getTagCompound().hasKey(COLOUR_TAG))
			return UpholsteryColour.byName(stack.getTagCompound().getString(COLOUR_TAG));
		return UpholsteryColour.byItemMetadata(stack.getMetadata());
	}

	/**
	 * Writes color NBT in place without changing metadata.
	 * @param stack target item, or null
	 * @param colour color, or null for red
	 * @return the same stack, or null
	 */
	public static ItemStack setColour(ItemStack stack, UpholsteryColour colour) {
		if (stack == null) return null;
		NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		tag.setString(COLOUR_TAG, (colour == null ? UpholsteryColour.RED : colour).getSerializedName());
		stack.setTagCompound(tag);
		return stack;
	}

	/**
	 * Creates furniture with matching item metadata and explicit color NBT.
	 * @param block registered furniture block
	 * @param count item quantity
	 * @param colour color, or null for red
	 * @return colored item stack
	 */
	public static ItemStack createStack(Block block, int count, UpholsteryColour colour) {
		UpholsteryColour resolved = colour == null ? UpholsteryColour.RED : colour;
		return setColour(new ItemStack(Item.getItemFromBlock(block), count, resolved.getItemMetadata()), resolved);
	}

	/**
	 * Reads color from an upholstery tile without creating render-cache tiles.
	 * @param world containing block access
	 * @param pos furniture position
	 * @return saved color, or red without a compatible tile
	 */
	public static UpholsteryColour getColour(IBlockAccess world, BlockPos pos) {
		TileEntity tile = world instanceof ChunkCache
				? ((ChunkCache)world).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK)
				: world.getTileEntity(pos);
		return tile instanceof UpholsteryTile
				? ((UpholsteryTile)tile).getColour() : UpholsteryColour.RED;
	}

	/**
	 * Updates a compatible upholstery tile and synchronizes its color.
	 * @param world containing world
	 * @param pos furniture position
	 * @param colour color, or null for red
	 */
	public static void setColour(World world, BlockPos pos, UpholsteryColour colour) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof UpholsteryTile) ((UpholsteryTile)tile).setColour(colour);
	}

	/**
	 * Adds tile color to an extended render state, leaving ordinary states unchanged.
	 * @param state current state
	 * @param world containing block access
	 * @param pos furniture position
	 * @return extended color state when supported
	 */
	public static IBlockState withRenderColour(IBlockState state, IBlockAccess world, BlockPos pos) {
		if (state instanceof IExtendedBlockState)
			return ((IExtendedBlockState)state).withProperty(UpholsteryColourProperty.COLOUR,
					getColour(world, pos));
		return state;
	}
}
