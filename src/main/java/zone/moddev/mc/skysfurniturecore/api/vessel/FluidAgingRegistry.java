package zone.moddev.mc.skysfurniturecore.api.vessel;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Optional ageing policy for a generic, non-craftable fluid-vessel base. */
public final class FluidAgingRegistry {
	public interface Policy {
		boolean age(FluidStack stack, int ticks);
		void resetToCurrentLevel(FluidStack stack);
		int progress(FluidStack stack);
		int progressTotal(FluidStack stack);
		String nextLevelName(FluidStack stack);
		boolean canAgeFurther(FluidStack stack);
	}

	private static final Map<Fluid, Policy> POLICIES = new IdentityHashMap<>();
	private static final List<Function<FluidStack, Policy>> PROVIDERS = new ArrayList<>();
	private static boolean frozen;

	private FluidAgingRegistry() { }

	public static synchronized void register(Fluid fluid, Policy policy) {
		if (frozen || fluid == null || policy == null || POLICIES.containsKey(fluid)) {
			throw new IllegalStateException("Invalid or duplicate fluid ageing policy");
		}
		POLICIES.put(fluid, policy);
	}

	public static synchronized void freeze() { frozen = true; }

	/** Installs a staged-ageing adapter whose catalogue is complete before worlds load. */
	public static synchronized void registerProvider(Function<FluidStack, Policy> provider) {
		if (frozen || provider == null) throw new IllegalStateException("Invalid or late ageing provider");
		PROVIDERS.add(provider);
	}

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

	public static FluidStack copyAtCurrentLevel(FluidStack stack) {
		if (stack == null) return null;
		FluidStack copy = stack.copy();
		Policy policy = find(copy);
		if (policy != null) policy.resetToCurrentLevel(copy);
		return copy;
	}
}
