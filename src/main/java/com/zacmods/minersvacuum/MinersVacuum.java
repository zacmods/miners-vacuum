package com.zacmods.minersvacuum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;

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

	public MinersVacuum(FMLJavaModLoadingContext context) {
		ModContent.register(context.getModBusGroup());

		BuildCreativeModeTabContentsEvent.getBus(context.getModBusGroup()).addListener(MinersVacuum::addToCreativeTab);

		// "Crafting": sneak + right-click an allay while holding a chest.
		PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(MinersVacuum::onEntityInteract);

		if (FMLEnvironment.dist.isClient()) {
			MinersVacuumClient.init(context.getModBusGroup());
		}

		LOGGER.info("Miner's Vacuum loaded");
	}

	/** Shows the box in the Functional Blocks creative tab. */
	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ModContent.MINERS_VACUUM_ITEM.get());
		}
	}

	/** Returns true when the click was used up here, which stops the game handling it as well. */
	private static boolean onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
		InteractionResult result = AllayCapture.onUseEntity(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());

		if (result == InteractionResult.PASS) {
			return false;
		}

		event.setCancellationResult(result);
		return true;
	}
}
