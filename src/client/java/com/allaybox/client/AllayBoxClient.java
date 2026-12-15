package com.allaybox.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

import net.fabricmc.api.ClientModInitializer;

import com.allaybox.ModContent;

public class AllayBoxClient implements ClientModInitializer {
	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		// 26.4 keeps screen constructors in a client registry; the id must match the menu type's id.
		MenuScreens.register(
				(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
				ModContent.ALLAY_BOX_MENU,
				AllayBoxScreen::new);
	}
}
