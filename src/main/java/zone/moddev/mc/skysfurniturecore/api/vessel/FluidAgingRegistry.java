package zone.moddev.mc.skysfurniturecore.api.vessel;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Optional ageing policy for a generic, non-craftable fluid-vessel base. */
public final class FluidAgingRegistry {

	/**
	 * Fluid-owned aging behavior. Implementations store their progress in the supplied fluid stack's NBT; Core supplies the sealed-vessel timing.
	 */
	public interface Policy {
		/**
		 * Formats the fluid's current state for vessel screens and item tooltips without changing its age.
		 * @param stack fluid with policy-owned NBT
		 * @return display name, including any relevant aging level; defaults to the fluid's localized name
		 */
		default String displayName(FluidStack stack) { return stack.getLocalizedName(); }

		/**
		 * Advances aging on the live stored fluid.
		 * @param stack mutable fluid and aging NBT
		 * @param ticks elapsed sealed ticks to apply
		 * @return whether the stack changed and requires synchronization
		 */
		boolean age(FluidStack stack, int ticks);
		/**
		 * Discards partial progress while preserving the fluid's completed aging level.
		 * @param stack mutable fluid and aging NBT
		 */
		void resetToCurrentLevel(FluidStack stack);
		/**
		 * Reads progress within the current aging level.
		 * @param stack fluid with policy-owned NBT
		 * @return elapsed ticks
		 */
		int progress(FluidStack stack);
		/**
		 * Reads the duration of the current aging level.
		 * @param stack fluid with policy-owned NBT
		 * @return required ticks
		 */
		int progressTotal(FluidStack stack);
		/**
		 * Gets the next aging level's display text.
		 * @param stack fluid with policy-owned NBT
		 * @return next level name, or an empty string when complete
		 */
		String nextLevelName(FluidStack stack);
		/**
		 * Checks whether another aging level remains.
		 * @param stack fluid with policy-owned NBT
		 * @return whether sealed aging can advance
		 */
		boolean canAgeFurther(FluidStack stack);
	}

	private static final Map<Fluid, Policy> POLICIES = new IdentityHashMap<>();
	private static final List<Function<FluidStack, Policy>> PROVIDERS = new ArrayList<>();
	private static boolean frozen;

	private FluidAgingRegistry() { }

	/**
	 * Registers one policy for a fluid before initialization closes.
	 * @param fluid fluid identity
	 * @param policy aging implementation
	 * @throws IllegalStateException if null, duplicated or registered after freeze
	 */
	public static synchronized void register(Fluid fluid, Policy policy) {
		if (frozen || fluid == null || policy == null || POLICIES.containsKey(fluid)) {
			throw new IllegalStateException("Invalid or duplicate fluid ageing policy");
		}
		POLICIES.put(fluid, policy);
	}

	/**
	 * Closes policy and provider registration after addon contributions.
	 */
	public static synchronized void freeze() { frozen = true; }

	/** Installs a staged-ageing adapter whose catalogue is complete before worlds load. */
	public static synchronized void registerProvider(Function<FluidStack, Policy> provider) {
		if (frozen || provider == null) throw new IllegalStateException("Invalid or late ageing provider");
		PROVIDERS.add(provider);
	}

	/**
	 * Looks up an exact fluid policy first, then asks registered providers in order.
	 * @param stack fluid to inspect, possibly null
	 * @return first applicable policy, or null
	 */
	public static synchronized Policy find(FluidStack stack) {
		if (stack == null || stack.getFluid() == null) return null;
		Policy policy = POLICIES.get(stack.getFluid());
		if (policy != null) return policy;
		for (Function<FluidStack, Policy> provider : PROVIDERS) {
			policy = provider.apply(stack);
			if (policy != null) return policy;
		}
		return null;
	}

	/**
	 * Uses a fluid's aging policy to name its current state, falling back to its ordinary localized name.
	 * @param stack fluid to describe, possibly null
	 * @return display name, or an empty string when no fluid is supplied
	 */
	public static String getDisplayName(FluidStack stack) {
		if (stack == null || stack.getFluid() == null) return "";
		Policy policy = find(stack);
		return policy == null ? stack.getLocalizedName() : policy.displayName(stack);
	}

	/**
	 * Copies a fluid stack and removes partial progress through its aging policy.
	 * @param stack source fluid, or null
	 * @return independent copy at its completed level, or null
	 */
	public static FluidStack copyAtCurrentLevel(FluidStack stack) {
		if (stack == null) return null;
		FluidStack copy = stack.copy();
		Policy policy = find(copy);
		if (policy != null) policy.resetToCurrentLevel(copy);
		return copy;
	}
}
