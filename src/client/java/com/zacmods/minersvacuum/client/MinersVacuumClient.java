package com.zacmods.minersvacuum.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import com.zacmods.minersvacuum.MinersVacuum;
import com.zacmods.minersvacuum.ModContent;

/** Client-only half of the mod. Never loaded on a dedicated server. */
@Mod(value = MinersVacuum.MOD_ID, dist = Dist.CLIENT)
public class MinersVacuumClient {
	public MinersVacuumClient(IEventBus modBus) {
		modBus.addListener(MinersVacuumClient::registerScreens);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(ModContent.MINERS_VACUUM_MENU.get(), MinersVacuumScreen::new);
	}
}
