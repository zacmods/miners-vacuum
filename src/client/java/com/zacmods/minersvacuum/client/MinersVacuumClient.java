package com.zacmods.minersvacuum.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.fabricmc.api.ClientModInitializer;

import com.zacmods.minersvacuum.ModContent;

public class MinersVacuumClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModContent.MINERS_VACUUM_MENU, MinersVacuumScreen::new);
	}
}
