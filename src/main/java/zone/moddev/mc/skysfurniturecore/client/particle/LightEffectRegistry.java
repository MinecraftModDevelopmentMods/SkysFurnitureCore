package zone.moddev.mc.skysfurniturecore.client.particle;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client-only art and effects are registered by the content mod. */
@SideOnly(Side.CLIENT)
public final class LightEffectRegistry {
	/**
	 * Client-side block-display callback addressed by a LightDefinition effect key.
	 */
	@FunctionalInterface
	public interface Effect {
		/**
		 * Emits cosmetic block effects for the current registered light form.
		 * @param definition content-owned light definition
		 * @param state current block state
		 * @param world client world
		 * @param pos light block position
		 * @param random display-tick random source
		 */
		void tick(LightDefinition definition, IBlockState state, World world, BlockPos pos, Random random);
	}
	private static final Map<ResourceLocation, Effect> EFFECTS = new HashMap<>();
	private LightEffectRegistry() { }
	/**
	 * Associates one callback with a content mod's effect key during client setup.
	 * @param key namespaced key used by LightDefinition.effectKey
	 * @param effect client callback for that light presentation
	 * @throws IllegalArgumentException if the key already has an effect
	 */
	public static void register(ResourceLocation key, Effect effect) {
		if (EFFECTS.putIfAbsent(key, effect) != null) throw new IllegalArgumentException("Duplicate light effect: " + key);
	}
	/**
	 * Dispatches a client display tick; an unregistered effect key produces no effects.
	 * @param definition current block's definition
	 * @param state current block state
	 * @param world client world
	 * @param pos light block position
	 * @param random display-tick random source
	 */
	public static void tick(LightDefinition definition, IBlockState state, World world, BlockPos pos, Random random) {
		Effect effect = EFFECTS.get(definition.getEffectKey());
		if (effect != null) effect.tick(definition, state, world, pos, random);
	}
}
