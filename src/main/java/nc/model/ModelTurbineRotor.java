package nc.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * Ротор турбины: восемь лопастей на ступице.
 *
 * Модель отдельная и очень простая: ступица-куб и крестовина лопастей.
 * Вращается не модель, а её матрица в рендерере — так дешевле, чем
 * пересобирать геометрию каждый кадр.
 */
public class ModelTurbineRotor extends ModelBase {
	
	ModelRenderer hub;
	ModelRenderer blade1;
	ModelRenderer blade2;
	ModelRenderer blade3;
	ModelRenderer blade4;
	
	public ModelTurbineRotor() {
		textureWidth = 64;
		textureHeight = 32;
		
		hub = new ModelRenderer(this, 0, 0);
		hub.addBox(0F, 0F, 0F, 4, 4, 4);
		hub.setRotationPoint(-2F, 6F, -2F);
		hub.setTextureSize(64, 32);
		hub.mirror = true;
		setRotation(hub, 0F, 0F, 0F);
		
		blade1 = new ModelRenderer(this, 0, 10);
		blade1.addBox(0F, 0F, 0F, 18, 1, 5);
		blade1.setRotationPoint(-9F, 7.5F, -2.5F);
		blade1.setTextureSize(64, 32);
		blade1.mirror = true;
		setRotation(blade1, 0F, 0F, 0F);
		
		blade2 = new ModelRenderer(this, 0, 18);
		blade2.addBox(0F, 0F, 0F, 5, 1, 18);
		blade2.setRotationPoint(-2.5F, 7.5F, -9F);
		blade2.setTextureSize(64, 32);
		blade2.mirror = true;
		setRotation(blade2, 0F, 0F, 0F);
		
		blade3 = new ModelRenderer(this, 0, 10);
		blade3.addBox(0F, 0F, 0F, 18, 1, 5);
		blade3.setRotationPoint(-9F, 7.5F, -2.5F);
		blade3.setTextureSize(64, 32);
		blade3.mirror = true;
		setRotation(blade3, 0F, 0.7853982F, 0F);
		
		blade4 = new ModelRenderer(this, 0, 18);
		blade4.addBox(0F, 0F, 0F, 5, 1, 18);
		blade4.setRotationPoint(-2.5F, 7.5F, -9F);
		blade4.setTextureSize(64, 32);
		blade4.mirror = true;
		setRotation(blade4, 0F, 0.7853982F, 0F);

	}
	
	/** Модель не умеет поворачивать кубы сама — углы задаём полям. */
	private void setRotation(ModelRenderer model, float x, float y, float z) {
		model.rotateAngleX = x;
		model.rotateAngleY = y;
		model.rotateAngleZ = z;
	}
	
	public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
		super.render(entity, f, f1, f2, f3, f4, f5);
		hub.render(f5);
		blade1.render(f5);
		blade2.render(f5);
		blade3.render(f5);
		blade4.render(f5);
	}
	
	/** Одна только модель ротора, без сущности — для TileEntity-рендера. */
	public void renderRotor(float scale) {
		hub.render(scale);
		blade1.render(scale);
		blade2.render(scale);
		blade3.render(scale);
		blade4.render(scale);
	}
}
