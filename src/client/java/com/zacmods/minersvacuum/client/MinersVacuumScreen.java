package com.zacmods.minersvacuum.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import com.zacmods.minersvacuum.MinersVacuumMenu;

/**
 * Built from pieces of the vanilla large-chest texture, so it looks like a normal chest:
 * three storage rows, a labelled gap, the filter row (tinted allay blue), then the inventory.
 */
public class MinersVacuumScreen extends AbstractContainerScreen<MinersVacuumMenu> {
	private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final int TEXTURE_SIZE = 256;
	private static final int WIDTH = 176;

	private static final int TOP_HEIGHT = 71;       // title + 3 storage rows
	private static final int GAP_Y = TOP_HEIGHT;    // where the "Filter" label sits
	private static final int GAP_HEIGHT = 12;
	private static final int FILTER_ROW_Y = GAP_Y + GAP_HEIGHT;          // 83
	private static final int BOTTOM_Y = FILTER_ROW_Y + 18;               // 101

	private static final int FILTER_TINT = 0x4060D8FF;
	private static final int LABEL_COLOR = 0xFF404040;

	private static final Component FILTER_LABEL = Component.translatable("gui.minersvacuum.filter");

	public MinersVacuumScreen(MinersVacuumMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, MinersVacuumMenu.IMAGE_HEIGHT);
		this.inventoryLabelY = MinersVacuumMenu.IMAGE_HEIGHT - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);

		int x = this.leftPos;
		int y = this.topPos;

		// Title bar and the three storage rows.
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, 0, 0, WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
		// Plain strip for the "Filter" label (borrowed from the blank area above the inventory).
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y + GAP_Y, 0, 126, WIDTH, GAP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
		// One more row of slots for the filter.
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y + FILTER_ROW_Y, 0, 17, WIDTH, 18, TEXTURE_SIZE, TEXTURE_SIZE);
		// Player inventory and hotbar.
		graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y + BOTTOM_Y, 0, 126, WIDTH, 96, TEXTURE_SIZE, TEXTURE_SIZE);

		// Tint the filter slots so they read as different from storage.
		for (int col = 0; col < 9; col++) {
			int sx = x + MinersVacuumMenu.SLOT_X + col * 18;
			int sy = y + MinersVacuumMenu.FILTER_Y;
			graphics.fill(sx, sy, sx + 16, sy + 16, FILTER_TINT);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		graphics.text(this.font, FILTER_LABEL, this.titleLabelX, GAP_Y + 2, LABEL_COLOR, false);
	}
}
