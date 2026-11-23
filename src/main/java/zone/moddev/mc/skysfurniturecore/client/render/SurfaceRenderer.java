package zone.moddev.mc.skysfurniturecore.client.render;

import javax.vecmath.Matrix4f;

import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.model.IPerspectiveAwareModel;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Shared client renderer, including vanilla item and block fallbacks. */
@SideOnly(Side.CLIENT)
public final class SurfaceRenderer {
	public static final float BLOCK_ITEM_SCALE = 0.55F;
	public static final float FLAT_ITEM_SCALE = 0.5F;

	private SurfaceRenderer() { }

	public static void render(ItemStack stack, SurfaceRenderContext context) {
		if (stack == null || stack.stackSize <= 0) return;
		SurfaceRenderRegistry.Renderer renderer = SurfaceRenderRegistry.get(stack);
		if (renderer == null) {
			renderDefault(stack, context);
		} else {
			renderer.render(stack, context);
		}
	}

	public static void renderDefault(ItemStack stack, SurfaceRenderContext context) {
		RenderItem renderItem = Minecraft.getMinecraft().getRenderItem();
		boolean blockItem = stack.getItem() instanceof ItemBlock;
		double itemY = blockItem
			? context.blockSurfaceY + blockItemLift(fixedPerspective(renderItem.getItemModelWithOverrides(stack, null, null)).getRight())
			: context.itemY;
		GlStateManager.pushMatrix();
		GlStateManager.translate(context.x + context.itemX, context.y + itemY, context.z + context.itemZ);
		GlStateManager.rotate(context.yaw, 0.0F, 1.0F, 0.0F);
		if (blockItem) {
			GlStateManager.scale(BLOCK_ITEM_SCALE, BLOCK_ITEM_SCALE, BLOCK_ITEM_SCALE);
		} else {
			GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
			GlStateManager.scale(FLAT_ITEM_SCALE, FLAT_ITEM_SCALE, FLAT_ITEM_SCALE);
		}
		renderItem.renderItem(stack, ItemCameraTransforms.TransformType.FIXED);
		GlStateManager.popMatrix();
	}

	public static double blockItemLift(Matrix4f fixedTransform) {
		if (fixedTransform == null) return BLOCK_ITEM_SCALE * 0.5D;

		// RenderItem centres the unit block before applying its item perspective.
		// Use the transformed vertical extent to put its base on the surface.
		double halfHeight = (Math.abs(fixedTransform.m10) + Math.abs(fixedTransform.m11)
			+ Math.abs(fixedTransform.m12)) * 0.5D;
		return BLOCK_ITEM_SCALE * (halfHeight - fixedTransform.m13);
	}

	public static Pair<? extends IBakedModel, Matrix4f> fixedPerspective(IBakedModel model) {
		ItemCameraTransforms.TransformType fixed = ItemCameraTransforms.TransformType.FIXED;
		if (model instanceof IPerspectiveAwareModel) {
			return ((IPerspectiveAwareModel)model).handlePerspective(fixed);
		}
		return Pair.of(model, new TRSRTransformation(model.getItemCameraTransforms().getTransform(fixed)).getMatrix());
	}

	public static void renderBakedItem(RenderItem renderer, ItemStack stack, IBakedModel model) {
		// RenderItem's glint sets the blend function but relies on the caller to enable blending.
		boolean enableBlend = stack.hasEffect() && !GL11.glIsEnabled(GL11.GL_BLEND);
		if (enableBlend) {
			GlStateManager.enableBlend();
		}

		try {
			renderer.renderItem(stack, model);
		} finally {
			if (enableBlend) {
				GlStateManager.disableBlend();
			}
		}
	}
}
