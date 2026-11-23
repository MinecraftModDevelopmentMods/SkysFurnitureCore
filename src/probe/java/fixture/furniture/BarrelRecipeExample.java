package fixture.furniture;

import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelAgingRegistry;
import zone.moddev.mc.skysfurniturecore.api.vessel.BarrelRecipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "corerecipeexample", version = "1", dependencies = "required-after:skysfurniturecore")
public final class BarrelRecipeExample {
	static Fluid milk;
	static Fluid spentLiquor;

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		milk = registerFluid("milk");
		spentLiquor = registerFluid("corefixture_spent_liquor");

		ItemStack curd = new ItemStack(Items.SLIME_BALL);
		curd.setStackDisplayName("Curd");
		BarrelAgingRegistry.register(new BarrelRecipe(new ResourceLocation("corerecipeexample", "curd"), BarrelRecipe.BARREL,
			new FluidStack(milk, 1000), null, 4, null, curd));

		ItemStack hide = new ItemStack(Items.RABBIT_HIDE, 2);
		hide.setStackDisplayName("Prepared Hide");
		BarrelAgingRegistry.register(new BarrelRecipe(new ResourceLocation("corerecipeexample", "tanning"), BarrelRecipe.BARREL,
			new FluidStack(FluidRegistry.WATER, 1000), hide, 6, new FluidStack(spentLiquor, 500), new ItemStack(Items.LEATHER)));
	}

	private static Fluid registerFluid(String name) {
		ResourceLocation water = new ResourceLocation("minecraft", "blocks/water_still");
		FluidRegistry.registerFluid(new Fluid(name, water, water));
		return FluidRegistry.getFluid(name);
	}
}
