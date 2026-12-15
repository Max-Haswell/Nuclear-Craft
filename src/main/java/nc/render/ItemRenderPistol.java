package nc.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/** First-person-only pose correction for the pistol's flat item sprite. */
@SideOnly(Side.CLIENT)
public class ItemRenderPistol implements IItemRenderer {

    // A negative Z rotation raises the left-facing muzzle toward the screen center.
    private static final float AIM_LINE_ROTATION = -27.0F;
    private static final ResourceLocation ENCHANTED_GLINT =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        // Keep Forge's normal flat-item transforms; only the in-plane aim angle changes below.
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (type != ItemRenderType.EQUIPPED_FIRST_PERSON || item == null) {
            return;
        }

        IIcon icon = item.getIconIndex();
        if (icon == null) {
            return;
        }

        renderRotatedIcon(icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                icon.getIconWidth(), icon.getIconHeight(), 0.0625F);

        if (item.hasEffect(0)) {
            renderEnchantmentGlint(item);
        }
    }

    private static void renderRotatedIcon(float maxU, float minV, float minU, float maxV,
            int width, int height, float thickness) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.5F, 0.5F, 0.0F);
        GL11.glRotatef(AIM_LINE_ROTATION, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
        ItemRenderer.renderItemIn2D(Tessellator.instance, maxU, minV, minU, maxV, width, height, thickness);
        GL11.glPopMatrix();
    }

    private static void renderEnchantmentGlint(ItemStack item) {
        Minecraft minecraft = Minecraft.getMinecraft();
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        minecraft.getTextureManager().bindTexture(ENCHANTED_GLINT);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glColor4f(0.38F, 0.19F, 0.608F, 1.0F);

        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        float offset = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
        GL11.glTranslatef(offset, 0.0F, 0.0F);
        GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        renderRotatedIcon(0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);

        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        offset = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F;
        GL11.glTranslatef(-offset, 0.0F, 0.0F);
        GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        renderRotatedIcon(0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);

        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bindTexture(
                minecraft.getTextureManager().getResourceLocation(item.getItemSpriteNumber()));
    }
}
