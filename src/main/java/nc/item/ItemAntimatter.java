package nc.item;

import nc.NuclearCraft;
import nc.util.NCExplosionConfig;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;

public class ItemAntimatter extends ItemNC {

	public ItemAntimatter(String nam, String... lines) {
		super("", nam, lines);
	}

	public boolean onEntityItemUpdate(EntityItem entityItem) {
		if (entityItem == null || !entityItem.onGround) return false;

		int x = (int) Math.floor(entityItem.posX);
		int y = (int) Math.floor(entityItem.posY);
		int z = (int) Math.floor(entityItem.posZ);

		if (NCExplosionConfig.antimatterItemCanGrief()) {
			int radius = (int)(0.2D * NuclearCraft.explosionRadius);
			int radiusSquared = radius * radius;
			for (int i = -radius; i <= radius; i++) {
				for (int j = -radius; j <= radius; j++) {
					for (int k = -radius; k <= radius; k++) {
						if (i * i + j * j + k * k <= radiusSquared
								&& entityItem.worldObj.getBlock(x + i, y + j, z + k) != Blocks.bedrock) {
							entityItem.worldObj.setBlockToAir(x + i, y + j, z + k);
						}
					}
				}
			}
		}

		entityItem.worldObj.playSoundEffect(entityItem.posX, entityItem.posY, entityItem.posZ, "random.explode", 4.0F, 1.0F);
		entityItem.worldObj.playSoundEffect(entityItem.posX, entityItem.posY, entityItem.posZ, "nc:shield2", 12.0F, 1.0F);
		entityItem.setDead();
		return true;
    }
}
