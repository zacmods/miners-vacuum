package com.zacmods.minersvacuum.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.zacmods.minersvacuum.MinersVacuumBlockEntity;
import com.zacmods.minersvacuum.ModContent;
import com.zacmods.minersvacuum.client.MinersVacuumScreen;

/**
 * Opens the box's screen in a real game window, to check that it opens and draws. Runs with
 * {@code ./gradlew runClient -Ptests=client}: it creates a world by itself, places a box and opens it. Prints
 * "CLIENT CHECK OK" once the screen has been drawn for a while and saved as a screenshot (in run/screenshots).
 */
final class ScreenCheck {
	private static final Logger LOGGER = LoggerFactory.getLogger("clientcheck");

	private volatile ServerPlayer player;
	private int worldTicks;
	private int framesDrawn;
	private boolean screenshotTaken;

	ScreenCheck() {
		new WorldOpener();
		MinecraftForge.EVENT_BUS.addListener(this::onJoin);
		MinecraftForge.EVENT_BUS.addListener(this::onServerTick);
		MinecraftForge.EVENT_BUS.addListener(this::onScreenDrawn);
		MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
	}

	private void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer joined) {
			player = joined;
		}
	}

	private void onServerTick(TickEvent.ServerTickEvent.Post event) {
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
			player.getInventory().setItem(1, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
			player.openMenu(box);
		}
	}

	private void onScreenDrawn(ScreenEvent.Render.Post event) {
		if (event.getScreen() instanceof MinersVacuumScreen) {
			framesDrawn++;
		}
	}

	/** Takes a screenshot the same way F2 does, once the box's screen has been drawn for a while. */
	private void onClientTick(TickEvent.ClientTickEvent.Post event) {
		Minecraft client = Minecraft.getInstance();

		if (screenshotTaken || framesDrawn < 60 || !(client.screen instanceof MinersVacuumScreen screen)) {
			return;
		}

		screenshotTaken = true;
		boolean filled = screen.getMenu().getSlot(0).getItem().is(Items.DIAMOND);
		Screenshot.grab(client.gameDirectory, client.getMainRenderTarget(), message -> {
			LOGGER.info("Screenshot: {}", message.getString());
			LOGGER.info(filled ? "CLIENT CHECK OK" : "CLIENT CHECK FAILED: the screen is empty");
		});
	}
}
