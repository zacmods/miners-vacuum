package com.zacmods.minersvacuum.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import com.zacmods.minersvacuum.ModContent;

/** Client-only half of the mod. Never loaded on a dedicated server. */
public final class MinersVacuumClient {
	private MinersVacuumClient() {
	}

	public static void init(BusGroup modBus) {
		FMLClientSetupEvent.getBus(modBus).addListener(MinersVacuumClient::onClientSetup);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		// Mods load side by side here, so the shared screen list is changed on the main thread.
		event.enqueueWork(() -> MenuScreens.register(ModContent.MINERS_VACUUM_MENU.get(), MinersVacuumScreen::new));
	}
}
