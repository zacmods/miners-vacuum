package com.zacmods.minersvacuum.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import com.zacmods.minersvacuum.MinersVacuum;
import com.zacmods.minersvacuum.MinersVacuumMenu;

/** Client-only half of the mod. Never loaded on a dedicated server. */
public final class MinersVacuumClient {
	// 26.4 keeps screen constructors in a client registry; the id must match the menu type's id.
	private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> SCREENS =
			DeferredRegister.create(ClientRegistries.MENU_SCREEN, MinersVacuum.MOD_ID);

	private MinersVacuumClient() {
	}

	public static void init(BusGroup modBus) {
		MenuScreens.ScreenConstructor<MinersVacuumMenu, MinersVacuumScreen> constructor = MinersVacuumScreen::new;
		SCREENS.register("miners_vacuum", () -> constructor);
		SCREENS.register(modBus);
	}
}
