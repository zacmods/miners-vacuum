package com.zacmods.minersvacuum.test;

import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import com.zacmods.minersvacuum.MinersVacuumBlockEntity;
import com.zacmods.minersvacuum.ModContent;
import com.zacmods.minersvacuum.client.MinersVacuumScreen;

/**
 * Opens the box's screen in a real game window, to check that it opens and draws. Run with
 * {@code ./gradlew runScreenCheck}: it creates a world by itself, places a box and opens it. Prints
 * "SCREEN CHECK OK" once the screen has been drawn for a while and saved as a screenshot (in
 * run/screen-check/screenshots). Does nothing in a normal game.
 */
public class ScreenCheck implements ClientModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("minersvacuum_test");

	private AbstractWidget toPress;
	private int pressDelay;
	private volatile ServerPlayer player;
	private int worldTicks;
	private int framesDrawn;
	private boolean screenshotTaken;

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("minersvacuum.screencheck")) {
			return;
		}

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			LOGGER.info("Screen opened: {}", screen.getClass().getSimpleName());

			for (AbstractWidget widget : Screens.getButtons(screen)) {
				String text = widget.getMessage().getString();

				if (text.equals("Singleplayer") || text.equals("Create New World") || text.equals("Continue")) {
					toPress = widget;
					pressDelay = 20;
				}
			}

			if (screen instanceof MinersVacuumScreen) {
				ScreenEvents.afterRender(screen).register((drawn, graphics, mouseX, mouseY, delta) -> {
					framesDrawn++;
				});
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			pressWhenReady();
			screenshotWhenReady(client);
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> player = handler.player);
		ServerTickEvents.END_SERVER_TICK.register(server -> openBoxWhenReady());
	}

	private void pressWhenReady() {
		if (toPress == null || --pressDelay > 0) {
			return;
		}

		AbstractWidget widget = toPress;
		toPress = null;
		LOGGER.info("Pressing \"{}\"", widget.getMessage().getString());

		// The button's press method changed shape between versions, so find it by name.
		try {
			for (Method method : widget.getClass().getMethods()) {
				if (method.getName().equals("onPress") && method.getParameterCount() <= 1) {
					method.setAccessible(true);
					method.invoke(widget, method.getParameterCount() == 0 ? new Object[0] : new Object[] {null});
					return;
				}
			}

			LOGGER.error("This button can't be pressed");
		} catch (ReflectiveOperationException e) {
			LOGGER.error("Pressing failed", e);
		}
	}

	/** Takes a screenshot the same way F2 does, once the box's screen has been drawn for a while. */
	private void screenshotWhenReady(Minecraft client) {
		if (screenshotTaken || framesDrawn < 60 || !(client.screen instanceof MinersVacuumScreen)) {
			return;
		}

		screenshotTaken = true;
		Screenshot.grab(client.gameDirectory, client.getMainRenderTarget(), message -> {
			LOGGER.info("Screenshot: {}", message.getString());
			LOGGER.info("SCREEN CHECK OK");
		});
	}

	private void openBoxWhenReady() {
		if (player == null || ++worldTicks != 100) {
			return;
		}

		BlockPos pos = player.blockPosition().above(2);
		player.level().setBlockAndUpdate(pos, ModContent.MINERS_VACUUM.defaultBlockState());

		if (player.level().getBlockEntity(pos) instanceof MinersVacuumBlockEntity box) {
			box.setItem(0, new ItemStack(Items.DIAMOND, 12));
			box.setItem(26, new ItemStack(Items.IRON_INGOT, 64));
			box.getFilter().setItem(0, new ItemStack(Items.DIAMOND));
			box.getFilter().setItem(8, new ItemStack(Items.IRON_INGOT));
			player.getInventory().setItem(0, new ItemStack(Items.CHEST, 3));
			// Shows the item's model in the hotbar row of the picture.
			player.getInventory().setItem(1, new ItemStack(ModContent.MINERS_VACUUM_ITEM));
			player.openMenu(box);
		}
	}
}
