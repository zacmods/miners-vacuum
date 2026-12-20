package com.zacmods.minersvacuum.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import com.zacmods.minersvacuum.MinersVacuum;
import com.zacmods.minersvacuum.ModContent;

/** Client-only half of the mod. Never loaded on a dedicated server. */
@Mod(value = MinersVacuum.MOD_ID, dist = Dist.CLIENT)
public class MinersVacuumClient {
	private static final DependentDeferredRegister.MenuScreen SCREENS =
			DependentDeferredRegister.createMenuScreens(MinersVacuum.MOD_ID);

	public MinersVacuumClient(IEventBus modBus) {
		SCREENS.registerScreen(ModContent.MINERS_VACUUM_MENU, MinersVacuumScreen::new);
		SCREENS.register(modBus);
	}
}
