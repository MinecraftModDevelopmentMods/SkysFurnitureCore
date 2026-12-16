package zone.moddev.mc.skysfurniturecore.api.vessel;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

/** Register during initialization, after the input and output stacks have been registered. */
public final class BarrelAgingRegistry {

	private static final Map<ResourceLocation, BarrelRecipe> RECIPES = new LinkedHashMap<>();
	private static boolean frozen;

	private BarrelAgingRegistry() { }

	/**
	 * Registers a batch recipe before the registry is frozen. Recipe IDs must be unique.
	 * @param recipe validated recipe to register
	 * @throws IllegalStateException if null, duplicated or registered after freeze
	 */
	public static synchronized void register(BarrelRecipe recipe) {
		if (frozen || recipe == null || RECIPES.containsKey(recipe.id)) {
			throw new IllegalStateException("Invalid, duplicate or late barrel recipe registration");
		}
		RECIPES.put(recipe.id, recipe);
	}

	/**
	 * Closes batch recipe registration after all content mods have contributed their recipes.
	 */
	public static synchronized void freeze() { frozen = true; }

	static synchronized BarrelRecipe get(ResourceLocation id) { return RECIPES.get(id); }

	static synchronized boolean hasRecipes(ResourceLocation vessel) {
		return RECIPES.values().stream().anyMatch(recipe -> recipe.vessel.equals(vessel));
	}

	static synchronized boolean acceptsIngredient(ResourceLocation vessel, FluidStack fluid, ItemStack ingredient) {
		for (BarrelRecipe recipe : RECIPES.values()) {
			if (recipe.vessel.equals(vessel) && recipe.acceptsIngredient(fluid, ingredient)) return true;
		}
		return false;
	}

	static synchronized Selection select(ResourceLocation vessel, FluidStack fluid, ItemStack ingredient) {
		BarrelRecipe selected = null;
		for (BarrelRecipe recipe : RECIPES.values()) {
			if (recipe.vessel.equals(vessel) && recipe.matches(fluid, ingredient)) {
				if (selected != null) return new Selection(null, true);
				selected = recipe;
			}
		}
		return new Selection(selected, false);
	}

	static final class Selection {
		final BarrelRecipe recipe;
		final boolean conflict;

		private Selection(BarrelRecipe recipe, boolean conflict) {
			this.recipe = recipe;
			this.conflict = conflict;
		}
	}
}
