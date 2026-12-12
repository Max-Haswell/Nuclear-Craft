package nc.model.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Модель одичавшего гуля с UV-развёрткой текстуры 64x64 из NuclearCraft 2.19d.
 * Части создаются заново с явными координатами текстуры: добавление новых
 * кубов к готовой модели ModelBiped оставляло старые кубы и обрезало рукава.
 */
@SideOnly(Side.CLIENT)
public class ModelFeralGhoul extends ModelBiped {

	private static final float LEAN = 0.43633231F;
	private static final float HEAD_TILT = 0.1134464F;

	public ModelFeralGhoul() {
		super();
		this.textureWidth = 64;
		this.textureHeight = 64;

		// Явные UV-смещения совпадают с 64x64 текстурами обычного и светящегося гуля.
		this.bipedHead = new ModelRenderer(this, 0, 0);
		this.bipedHead.setRotationPoint(0F, 3.5F, -2.2F);
		this.bipedHead.addBox(-4F, -8F, -4F, 8, 8, 8, -0.1F);

		this.bipedHeadwear = new ModelRenderer(this, 32, 0);
		this.bipedHeadwear.setRotationPoint(0F, 3.5F, -2.2F);
		this.bipedHeadwear.addBox(-4F, -8F, -4F, 8, 8, 8, 0.4F);

		this.bipedBody = new ModelRenderer(this, 16, 16);
		this.bipedBody.setRotationPoint(0F, 2.4F, -2.7F);
		this.bipedBody.addBox(-4F, 0F, -2F, 8, 12, 4, -0.2F);

		this.bipedRightLeg = new ModelRenderer(this, 0, 16);
		this.bipedRightLeg.setRotationPoint(-1.9F, 12F, 2.1F);
		this.bipedRightLeg.addBox(-2F, 0F, -2F, 4, 12, 4, -0.2F);

		this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
		this.bipedLeftLeg.mirror = true;
		this.bipedLeftLeg.setRotationPoint(1.9F, 12F, 2.1F);
		this.bipedLeftLeg.addBox(-2F, 0F, -2F, 4, 12, 4, -0.2F);

		// Длинные руки закрывают всю 16-пиксельную текстуру рукава.
		this.bipedRightArm = new ModelRenderer(this, 40, 16);
		this.bipedRightArm.setRotationPoint(-4.2F, 4.4F, -1.7F);
		this.bipedRightArm.addBox(-3F, -2F, -2F, 4, 16, 4, -0.5F);

		this.bipedLeftArm = new ModelRenderer(this, 40, 16);
		this.bipedLeftArm.mirror = true;
		this.bipedLeftArm.setRotationPoint(4.2F, 4.4F, -1.7F);
		this.bipedLeftArm.addBox(-1F, -2F, -2F, 4, 16, 4, -0.5F);
	}

	/** Рисует уже выставленную позу без повторного сброса углов — для glow-прохода. */
	public void renderCurrentPose(float scale) {
		this.bipedHead.render(scale);
		this.bipedHeadwear.render(scale);
		this.bipedBody.render(scale);
		this.bipedRightArm.render(scale);
		this.bipedLeftArm.render(scale);
		this.bipedRightLeg.render(scale);
		this.bipedLeftLeg.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
		float netHeadYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

		this.bipedHead.rotateAngleX = HEAD_TILT + headPitch * 0.017453292F;
		this.bipedHead.rotateAngleY = netHeadYaw * 0.017453292F;
		this.bipedBody.rotateAngleX = LEAN;

		this.bipedRightArm.rotateAngleX += -0.3490658F;
		this.bipedLeftArm.rotateAngleX += -0.3490658F;
		this.bipedRightArm.rotateAngleY = -0.1000074F;
		this.bipedLeftArm.rotateAngleY = 0.1000074F;
		this.bipedRightArm.rotateAngleZ = 0.1000074F;
		this.bipedLeftArm.rotateAngleZ = -0.1000074F;

		this.bipedRightArm.rotateAngleZ += MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
		this.bipedLeftArm.rotateAngleZ -= MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
		this.bipedRightArm.rotateAngleX += MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
		this.bipedLeftArm.rotateAngleX -= MathHelper.sin(ageInTicks * 0.067F) * 0.05F;

		this.bipedHeadwear.rotateAngleX = this.bipedHead.rotateAngleX;
		this.bipedHeadwear.rotateAngleY = this.bipedHead.rotateAngleY;
	}
}
