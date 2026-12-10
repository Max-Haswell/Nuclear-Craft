package nc.model.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Модель гуля — перенос {@code nc.model.entity.ModelFeralGhoul} из 2.19d.
 *
 * Отличие от человека в осанке: голова выдвинута вперёд и опущена, корпус
 * наклонён, руки висят вдоль тела. Это вид «полуразложившегося» моба, и он
 * же объясняет, почему гуль бьёт сверху.
 *
 * 1.7.10-модель бипеда не знает поз рук и рукавов, поэтому из апстримной
 * модели взяты только повороты и смещения, а анимация ходьбы повторяет
 * стандартную, чтобы тело не «складывалось» на бегу.
 */
@SideOnly(Side.CLIENT)
public class ModelFeralGhoul extends ModelBiped {

	/** Угол наклона корпуса и головы вперёд, как в апстриме. */
	private static final float LEAN = 0.43633231F;
	private static final float HEAD_TILT = 0.1134464F;

	public ModelFeralGhoul() {
		super();
		this.textureWidth = 64;
		this.textureHeight = 64;

		// Голова: чуть вперёд и вниз, с «капюшоном» из второго слоя.
		this.bipedHead.setRotationPoint(0F, 3.5F, -2.2F);
		this.bipedHead.addBox(-4F, -8F, -4F, 8, 8, 8);
		this.bipedHead.setRotationPoint(0F, 3.5F, -2.2F);

		this.bipedHeadwear.setRotationPoint(0F, 3.5F, -2.2F);
		this.bipedHeadwear.addBox(-4F, -8F, -4F, 8, 8, 8, 0.4F);

		this.bipedBody.setRotationPoint(0F, 2.4F, -2.7F);
		this.bipedBody.addBox(-4F, 0F, -2F, 8, 12, 4);

		this.bipedRightArm.setRotationPoint(-4.2F, 4.4F, -1.7F);
		this.bipedRightArm.addBox(-3F, -2F, -2F, 4, 12, 4);
		this.bipedLeftArm.mirror = true;
		this.bipedLeftArm.setRotationPoint(4.2F, 4.4F, -1.7F);
		this.bipedLeftArm.addBox(-1F, -2F, -2F, 4, 12, 4);

		this.bipedRightLeg.setRotationPoint(-1.9F, 12F, 2.1F);
		this.bipedLeftLeg.mirror = true;
		this.bipedLeftLeg.setRotationPoint(1.9F, 12F, 2.1F);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
		float netHeadYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

		// Осанка накладывается поверх стандартной анимации: так руки и ноги
		// двигаются как обычно, а корпус и голова остаются гулевыми.
		this.bipedHead.rotateAngleX = HEAD_TILT + headPitch * 0.017453292F;
		this.bipedHead.rotateAngleY = netHeadYaw * 0.017453292F;
		this.bipedBody.rotateAngleX = LEAN;

		this.bipedRightArm.rotateAngleX += -0.3490658F;
		this.bipedLeftArm.rotateAngleX += -0.3490658F;
		this.bipedRightArm.rotateAngleZ = 0.1000074F;
		this.bipedLeftArm.rotateAngleZ = -0.1000074F;

		// Лёгкое покачивание рук, как в апстриме, — не даёт модели «застыть».
		this.bipedRightArm.rotateAngleZ += MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
		this.bipedLeftArm.rotateAngleZ -= MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
		this.bipedRightArm.rotateAngleX += MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
		this.bipedLeftArm.rotateAngleX -= MathHelper.sin(ageInTicks * 0.067F) * 0.05F;

		this.bipedHeadwear.rotateAngleX = this.bipedHead.rotateAngleX;
		this.bipedHeadwear.rotateAngleY = this.bipedHead.rotateAngleY;
	}
}
