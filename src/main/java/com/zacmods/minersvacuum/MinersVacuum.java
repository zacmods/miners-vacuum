package com.zacmods.minersvacuum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.zacmods.minersvacuum.client.MinersVacuumClient;

@Mod(MinersVacuum.MOD_ID)
public class MinersVacuum {
	public static final String MOD_ID = "minersvacuum";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public MinersVacuum() {
		// FMLJavaModLoadingContext.get() rather than a constructor argument: Forge 1.21 (51.x) can't pass one.
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModContent.register(modBus);

		modBus.addListener(MinersVacuum::addToCreativeTab);

		// "Crafting": sneak + right-click an allay while holding a chest.
		MinecraftForge.EVENT_BUS.addListener(MinersVacuum::onEntityInteract);

		if (FMLEnvironment.dist.isClient()) {
			MinersVacuumClient.init(modBus);
		}

		LOGGER.info("Miner's Vacuum loaded");
	}

	/** Shows the box in the Functional Blocks creative tab. */
	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ModContent.MINERS_VACUUM_ITEM.get());
		}
	}

	private static void onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
		InteractionResult result = AllayCapture.onUseEntity(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());

		if (result != InteractionResult.PASS) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}
}
