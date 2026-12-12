package nc.render.entity;

import nc.model.entity.ModelFeralGhoul;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Рендер гуля — перенос {@code nc.render.entity.RenderFeralGhoul} из 2.19d.
 *
 * Светящийся гуль отличается текстурой и подсветкой: в 1.12.2 для этого есть
 * слой {@code LayerRendererFeralGhoulGlow}, в 1.7.10 слоёв нет, поэтому
 * свечение рисуется вторым проходом с аддитивным смешиванием прямо здесь.
 */
@SideOnly(Side.CLIENT)
public class RenderFeralGhoul extends RenderBiped {

	private final ResourceLocation texture;
	/** Текстура свечения; null у обычного гуля. */
	private final ResourceLocation glow;
	/** Та же модель повторно рисуется со свечением, чтобы UV и поза совпадали. */
	private final ModelFeralGhoul ghoulModel;

	public RenderFeralGhoul(String texture, String glow) {
		this(new ModelFeralGhoul(), texture, glow);
	}

	private RenderFeralGhoul(ModelFeralGhoul model, String texture, String glow) {
		super(model, 0.5F);
		this.ghoulModel = model;
		this.texture = new ResourceLocation("nc:textures/entity/" + texture + ".png");
		this.glow = glow == null ? null : new ResourceLocation("nc:textures/entity/" + glow + ".png");
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return texture;
	}

	/**
	 * The inherited renderer calls this while the entity transform is still
	 * active. Draw the glow here, rather than after doRender has popped its
	 * matrix, so the overlay stays aligned with the moving ghoul.
	 */
	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
		float ageInTicks, float netHeadYaw, float headPitch, float scale) {
		super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
		if (glow == null) return;

		bindTexture(glow);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glDepthMask(!entity.isInvisible());

		// Match NuclearCraft's packed full-bright value for the glow map.
		int packedGlowLight = 61680;
		net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(
			net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit,
			packedGlowLight % 65536, packedGlowLight / 65536);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		ghoulModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

		int entityLight = entity.getBrightnessForRender(ageInTicks - entity.ticksExisted);
		net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(
			net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit,
			entityLight & 65535, entityLight >>> 16);
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		bindTexture(texture);
	}
}
