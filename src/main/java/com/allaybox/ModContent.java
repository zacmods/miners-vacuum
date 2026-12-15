package com.allaybox;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

/**
 * Everything the mod registers: the block, its item, its block entity type and its menu type.
 */
public final class ModContent {
	private ModContent() {
	}

	public static final ResourceKey<Block> ALLAY_BOX_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, AllayBox.id("allay_box"));
	public static final ResourceKey<Item> ALLAY_BOX_ITEM_KEY = ResourceKey.create(Registries.ITEM, AllayBox.id("allay_box"));

	// Copies the chest's strength, map colour, sounds and flammability.
	public static final Block ALLAY_BOX = new AllayBoxBlock(
			BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).setId(ALLAY_BOX_BLOCK_KEY));

	public static final Item ALLAY_BOX_ITEM = new BlockItem(
			ALLAY_BOX,
			new Item.Properties().useBlockDescriptionPrefix().setId(ALLAY_BOX_ITEM_KEY));

	public static final BlockEntityType<AllayBoxBlockEntity> ALLAY_BOX_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(AllayBoxBlockEntity::new, ALLAY_BOX).build();

	public static final MenuType<AllayBoxMenu> ALLAY_BOX_MENU =
			new MenuType<>(AllayBoxMenu::new, FeatureFlags.VANILLA_SET);

	public static void register() {
		Registry.register(BuiltInRegistries.BLOCK, ALLAY_BOX_BLOCK_KEY, ALLAY_BOX);
		Registry.register(BuiltInRegistries.ITEM, ALLAY_BOX_ITEM_KEY, ALLAY_BOX_ITEM);
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, AllayBox.id("allay_box"), ALLAY_BOX_BLOCK_ENTITY);
		Registry.register(BuiltInRegistries.MENU, AllayBox.id("allay_box"), ALLAY_BOX_MENU);
	}
}
