package com.zacmods.minersvacuum.test;

import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import com.zacmods.minersvacuum.MinersVacuumBlockEntity;
import com.zacmods.minersvacuum.ModContent;
import com.zacmods.minersvacuum.client.MinersVacuumScreen;

/**
 * Opens the box's screen in a real game window, to check that it opens and draws. Run with
 * {@code ./gradlew runScreenCheck}: it creates a world by itself, places a box and opens it. Prints
 * "SCREEN CHECK OK" once the screen has been drawn for a while.
 */
@Mod(value = "minersvacuum_test", dist = Dist.CLIENT)
public class ScreenCheck {
	private static final Logger LOGGER = LoggerFactory.getLogger("minersvacuum_test");

	private AbstractWidget toPress;
	private int pressDelay;
	private volatile ServerPlayer player;
	private int worldTicks;
	private int framesDrawn;

	public ScreenCheck() {
		if (!Boolean.getBoolean("minersvacuum.screencheck")) {
			return;
		}

		NeoForge.EVENT_BUS.addListener(this::onScreenOpened);
		NeoForge.EVENT_BUS.addListener(this::onClientTick);
		NeoForge.EVENT_BUS.addListener(this::onJoin);
		NeoForge.EVENT_BUS.addListener(this::onServerTick);
		NeoForge.EVENT_BUS.addListener(this::onScreenDrawn);
	}

	private void onScreenOpened(ScreenEvent.Init.Post event) {
		Screen screen = event.getScreen();
		LOGGER.info("Screen opened: {}", screen.getClass().getSimpleName());

		for (var listener : event.getListenersList()) {
			if (listener instanceof AbstractWidget widget) {
				String text = widget.getMessage().getString();

				if (text.equals("Singleplayer") || text.equals("Create New World") || text.equals("Continue")) {
					toPress = widget;
					pressDelay = 20;
				}
			}
		}
	}

	private void onClientTick(ClientTickEvent.Post event) {
		if (toPress == null || --pressDelay > 0) {
			return;
		}

		AbstractWidget widget = toPress;
		toPress = null;
		LOGGER.info("Pressing \"{}\"", widget.getMessage().getString());

		try {
			for (Method method : widget.getClass().getMethods()) {
				if (method.getName().equals("onPress") && method.getParameterCount() == 1) {
					method.setAccessible(true);
					method.invoke(widget, new Object[] {null});
					return;
				}
			}

			LOGGER.error("This button can't be pressed");
		} catch (ReflectiveOperationException e) {
			LOGGER.error("Pressing failed", e);
		}
	}

	private void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer joined) {
			player = joined;
		}
	}

	private void onServerTick(ServerTickEvent.Post event) {
		if (player == null || ++worldTicks != 100) {
			return;
		}

		BlockPos pos = player.blockPosition().above(2);
		player.level().setBlockAndUpdate(pos, ModContent.MINERS_VACUUM.get().defaultBlockState());

		if (player.level().getBlockEntity(pos) instanceof MinersVacuumBlockEntity box) {
			box.setItem(0, new ItemStack(Items.DIAMOND, 12));
			box.setItem(26, new ItemStack(Items.IRON_INGOT, 64));
			box.getFilter().setItem(0, new ItemStack(Items.DIAMOND));
			box.getFilter().setItem(8, new ItemStack(Items.IRON_INGOT));
			player.getInventory().setItem(0, new ItemStack(Items.CHEST, 3));
			player.openMenu(box);
		}
	}

	private void onScreenDrawn(ScreenEvent.Render.Post event) {
		if (event.getScreen() instanceof MinersVacuumScreen && ++framesDrawn == 60) {
			LOGGER.info("SCREEN CHECK OK");
		}
	}
}
