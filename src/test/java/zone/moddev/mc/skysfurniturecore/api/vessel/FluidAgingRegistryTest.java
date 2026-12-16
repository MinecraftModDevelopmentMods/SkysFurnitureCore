package zone.moddev.mc.skysfurniturecore.api.vessel;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import static org.junit.Assert.*;

public class FluidAgingRegistryTest {
	@BeforeClass
	public static void bootstrap() { Bootstrap.register(); }

	@Test
	public void policyNamesFollowStoredAgeWithoutMutatingTheFluid() {
		Fluid fluid = new Fluid("core_test_aged_name", new ResourceLocation("minecraft:blocks/water_still"),
			new ResourceLocation("minecraft:blocks/water_flow"));
		FluidRegistry.registerFluid(fluid);
		FluidAgingRegistry.register(fluid, new Policy() {
			@Override public String displayName(FluidStack stack) {
				return stack.tag.getInteger("Age") >= 2 ? "Mature test drink" : "Young test drink";
			}
		});
		FluidStack stack = new FluidStack(fluid, 16000);
		stack.tag = new NBTTagCompound();
		stack.tag.setInteger("Age", 2);
		NBTTagCompound before = stack.writeToNBT(new NBTTagCompound());
		assertEquals("Mature test drink", FluidAgingRegistry.getDisplayName(stack));
		assertEquals(before, stack.writeToNBT(new NBTTagCompound()));
		stack.tag.setInteger("Age", 1);
		assertEquals("Young test drink", FluidAgingRegistry.getDisplayName(stack));
	}

	@Test
	public void ordinaryFluidsAndOlderPoliciesKeepTheirLocalizedName() {
		assertEquals("", FluidAgingRegistry.getDisplayName(null));
		FluidStack water = new FluidStack(FluidRegistry.WATER, 1000);
		assertEquals(water.getLocalizedName(), FluidAgingRegistry.getDisplayName(water));
		Fluid fluid = new Fluid("core_test_default_name", new ResourceLocation("minecraft:blocks/water_still"),
			new ResourceLocation("minecraft:blocks/water_flow"));
		FluidRegistry.registerFluid(fluid);
		FluidAgingRegistry.register(fluid, new Policy());
		FluidStack stack = new FluidStack(fluid, 1000);
		assertEquals(stack.getLocalizedName(), FluidAgingRegistry.getDisplayName(stack));
	}

	private static class Policy implements FluidAgingRegistry.Policy {
		@Override public boolean age(FluidStack stack, int ticks) { return false; }
		@Override public void resetToCurrentLevel(FluidStack stack) { }
		@Override public int progress(FluidStack stack) { return 0; }
		@Override public int progressTotal(FluidStack stack) { return 0; }
		@Override public String nextLevelName(FluidStack stack) { return ""; }
		@Override public boolean canAgeFurther(FluidStack stack) { return false; }
	}
}
