package nc.render;

import nc.model.ModelTurbineRotor;
import nc.tile.turbine.TileTurbine;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

/**
 * Рендер ротора турбины.
 *
 * Ротор крутится тем быстрее, чем длиннее вал лопаток. Угол считается по
 * времени мира, поэтому вращение не дёргается при пересылке пакетов и не
 * хранится в TileEntity — это чисто визуальная величина.
 *
 * Направление вращения совпадает с направлением взгляда контроллера, чтобы
 * лопасти смотрели в ту же сторону, что и «лицо» блока.
 */
public class RenderTurbineRotor extends TileEntitySpecialRenderer {
	
	private static final ResourceLocation texture = new ResourceLocation("nc:textures/model/turbineBlade.png");
	
	private final ModelTurbineRotor model = new ModelTurbineRotor();
	
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
		if (!(tile instanceof TileTurbine)) return;
		TileTurbine turbine = (TileTurbine) tile;
		if (turbine.blades <= 0) return;
		
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		// Лицом контроллера считаем направление метаданных, как у BlockMachine.
		switch (tile.getBlockMetadata()) {
			case 2: GL11.glRotatef(180F, 0F, 1F, 0F); break;
			case 4: GL11.glRotatef(90F, 0F, 1F, 0F); break;
			case 5: GL11.glRotatef(-90F, 0F, 1F, 0F); break;
			default: break;
		}
		
		// Обороты переводим в градусы за тик: 60 RPM — один оборот в секунду.
		float spin = (tile.getWorldObj().getTotalWorldTime() + partial) * (turbine.rpm / 20F * 6F);
		GL11.glRotatef(spin % 360F, 0F, 1F, 0F);
		GL11.glTranslatef(0F, -0.5F, 0F);
		GL11.glScalef(1F, 1F, 1F);
		
		bindTexture(texture);
		model.renderRotor(0.0625F);
		GL11.glPopMatrix();
	}
	
	/** Направление вывода энергии — по стороне блока, как у генераторов мода. */
	public static ForgeDirection facing(int meta) {
		return meta == 2 ? ForgeDirection.NORTH : meta == 3 ? ForgeDirection.SOUTH : meta == 4 ? ForgeDirection.WEST : ForgeDirection.EAST;
	}
}
