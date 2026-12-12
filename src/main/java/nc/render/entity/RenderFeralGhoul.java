package nc.render.entity;

import nc.entity.EntityFeralGhoul;
import nc.model.entity.ModelFeralGhoul;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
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

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		super.doRender(entity, x, y, z, yaw, partialTicks);
		if (glow == null || !(entity instanceof EntityFeralGhoul)) return;
		// Аддитивный проход: текстура свечения накладывается поверх тела и
		// светится в темноте, как в апстриме.
		bindTexture(glow);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glDepthMask(!entity.isInvisible());
		// Полный свет: свечение не должно зависеть от освещения пещеры.
		net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(
			net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit, 61680F, 61680F);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		ghoulModel.renderCurrentPose(0.0625F);
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}
}
