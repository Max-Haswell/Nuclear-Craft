package nc.proxy;

import nc.block.NCBlocks;
import nc.entity.EntityAntimatterBombPrimed;
import nc.entity.EntityBrian;
import nc.entity.EntityBullet;
import nc.entity.EntityEMPPrimed;
import nc.entity.EntityNuclearGrenade;
import nc.entity.EntityNuclearMonster;
import nc.entity.EntityNukePrimed;
import nc.entity.EntityPaul;
import nc.item.NCItems;
import nc.model.ModelBrian;
import nc.model.ModelNuclearMonster;
import nc.model.ModelPaul;
import nc.render.ItemRenderFusionReactor;
import nc.render.ItemRenderPistol;
import nc.render.ItemRenderFusionReactorSteam;
import nc.render.ItemRenderNuclearWorkspace;
import nc.render.ItemRenderTubing1;
import nc.render.ItemRenderTubing2;
import nc.render.RenderAntimatterBombPrimed;
import nc.render.RenderBrian;
import nc.render.RenderBullet;
import nc.render.RenderEMPPrimed;
import nc.render.RenderFusionReactor;
import nc.render.RenderFusionReactorSteam;
import nc.render.RenderNuclearMonster;
import nc.render.RenderNuclearWorkspace;
import nc.render.RenderNukePrimed;
import nc.render.RenderPaul;
import nc.render.RenderTubing1;
import nc.render.RenderTurbineRotor;
import nc.render.RenderTubing2;
import nc.tile.crafting.TileNuclearWorkspace;
import nc.update.UpdateChecker;
import nc.tile.generator.TileFusionReactor;
import nc.tile.generator.TileFusionReactorSteam;
import nc.tile.other.TileTubing1;
import nc.tile.other.TileTubing2;
import nc.tile.turbine.TileTurbine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import nc.render.entity.RenderFeralGhoul;
import nc.entity.EntityFeralGhoul;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.FMLCommonHandler;

public class ClientProxy extends CommonProxy {

	@Override
	public void registerUpdateHandler() {
		FMLCommonHandler.instance().bus().register(this);
		MinecraftForge.EVENT_BUS.register(this);
	}

	/** Refresh the mod-list description using the client language at display time. */
	@SubscribeEvent
	public void onGuiOpen(GuiOpenEvent event) {
		ModContainer container = Loader.instance().getIndexedModList().get(nc.NuclearCraft.modid);
		if (container == null || container.getMetadata() == null) return;
		String key = "nc.mod.description";
		String description = StatCollector.translateToLocal(key);
		if (key.equals(description)) {
			description = "Build complex nuclear fission and fusion reactors, particle accelerators, lots of unique machines, and much more! P.S. Our version stands out because it ports all features and blocks from the latest version of the mod and fixes dozens of bugs.";
		}
		container.getMetadata().description = description;

		String creditsKey = "nc.mod.credits";
		String credits = StatCollector.translateToLocal(creditsKey);
		if (creditsKey.equals(credits)) {
			credits = "Original NuclearCraft authors: turbodiesel4598, tomdodd4598. Thanks to all contributors and translation authors.";
		}
		container.getMetadata().credits = credits;
	}

	/** Start the local check after connecting to a singleplayer or multiplayer world. */
	@SubscribeEvent
	public void onClientConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
		if (event != null) {
			UpdateChecker.start(nc.NuclearCraft.updateCheckEnabled);
		}
	}

public void registerRenderThings() {
		// Pistol: adjust only its first-person pose; other render types use vanilla.
		MinecraftForgeClient.registerItemRenderer(NCItems.pistol, new ItemRenderPistol());

		//Nuclear Workspace
		TileEntitySpecialRenderer render = new RenderNuclearWorkspace();
		ClientRegistry.bindTileEntitySpecialRenderer(TileNuclearWorkspace.class, render);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(NCBlocks.nuclearWorkspace), new ItemRenderNuclearWorkspace(render, new TileNuclearWorkspace()));
		
		//Fusion Reactor
		TileEntitySpecialRenderer renderfusion = new RenderFusionReactor();
		ClientRegistry.bindTileEntitySpecialRenderer(TileFusionReactor.class, renderfusion);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(NCBlocks.fusionReactor), new ItemRenderFusionReactor(renderfusion, new TileFusionReactor()));
		
		//Fusion Reactor Steam
		TileEntitySpecialRenderer renderfusionSteam = new RenderFusionReactorSteam();
		ClientRegistry.bindTileEntitySpecialRenderer(TileFusionReactorSteam.class, renderfusionSteam);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(NCBlocks.fusionReactorSteam), new ItemRenderFusionReactorSteam(renderfusionSteam, new TileFusionReactorSteam()));

		//Tubing 1
		TileEntitySpecialRenderer render1 = new RenderTubing1();
		ClientRegistry.bindTileEntitySpecialRenderer(TileTubing1.class, render1);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(NCBlocks.tubing1), new ItemRenderTubing1(render1, new TileTubing1()));
				
		//Tubing 2
		TileEntitySpecialRenderer render2 = new RenderTubing2();
		ClientRegistry.bindTileEntitySpecialRenderer(TileTubing2.class, render2);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(NCBlocks.tubing2), new ItemRenderTubing2(render2, new TileTubing2()));
		
		//Turbine Rotor
		ClientRegistry.bindTileEntitySpecialRenderer(TileTurbine.class, new RenderTurbineRotor());
		
		//Nuke Primed
		RenderingRegistry.registerEntityRenderingHandler(EntityNukePrimed.class, new RenderNukePrimed());
		
		//EMP Primed
		RenderingRegistry.registerEntityRenderingHandler(EntityEMPPrimed.class, new RenderEMPPrimed());
		
		//Antimatter Bomb Primed
		RenderingRegistry.registerEntityRenderingHandler(EntityAntimatterBombPrimed.class, new RenderAntimatterBombPrimed());
		
		//Entities
		RenderingRegistry.registerEntityRenderingHandler(EntityNuclearMonster.class, new RenderNuclearMonster(new ModelNuclearMonster(), 0.3F));
		RenderingRegistry.registerEntityRenderingHandler(EntityPaul.class, new RenderPaul(new ModelPaul(), 1.0F));
		RenderingRegistry.registerEntityRenderingHandler(EntityBrian.class, new RenderBrian(new ModelBrian(), 1.0F));
		
		//Feral Ghoul: обычный и светящийся (со свечением вторым проходом)
		RenderingRegistry.registerEntityRenderingHandler(EntityFeralGhoul.class,
			new RenderFeralGhoul("feral_ghoul", null));
		RenderingRegistry.registerEntityRenderingHandler(EntityFeralGhoul.Glowing.class,
			new RenderFeralGhoul("glowing_ghoul", "glowing_ghoul_glow"));

		//Nuclear Grenade
		RenderingRegistry.registerEntityRenderingHandler(EntityNuclearGrenade.class, new RenderSnowball(NCItems.nuclearGrenadeThrown));
		
		//DU Bullet
		RenderingRegistry.registerEntityRenderingHandler(EntityBullet.class, new RenderBullet());
	}

	@Override
	public EntityPlayer getPlayerEntity(MessageContext ctx) {
		return (ctx.side.isClient() ? Minecraft.getMinecraft().thePlayer : super.getPlayerEntity(ctx));
	}

	public void registerSounds() {}

	public void registerTileEntitySpecialRenderer() {}
}
