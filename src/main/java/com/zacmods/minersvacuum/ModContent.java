package com.zacmods.minersvacuum;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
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

	public static final ResourceKey<Block> MINERS_VACUUM_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, MinersVacuum.id("miners_vacuum"));
	public static final ResourceKey<Item> MINERS_VACUUM_ITEM_KEY = ResourceKey.create(Registries.ITEM, MinersVacuum.id("miners_vacuum"));

	// Copies the chest's strength, map colour, sounds and flammability.
	public static final Block MINERS_VACUUM = new MinersVacuumBlock(
			BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).setId(MINERS_VACUUM_BLOCK_KEY));

	// Stacks to 1 and can't be put inside container items, like a shulker box.
	public static final Item MINERS_VACUUM_ITEM = new MinersVacuumItem(
			MINERS_VACUUM,
			new Item.Properties().stacksTo(1).useBlockDescriptionPrefix().setId(MINERS_VACUUM_ITEM_KEY));

	/** The filter row, stored on the item when a box is picked up. */
	public static final DataComponentType<ItemContainerContents> FILTER_COMPONENT =
			DataComponentType.<ItemContainerContents>builder()
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
					.build();

	public static final BlockEntityType<MinersVacuumBlockEntity> MINERS_VACUUM_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(MinersVacuumBlockEntity::new, MINERS_VACUUM).build();

	public static final MenuType<MinersVacuumMenu> MINERS_VACUUM_MENU =
			new MenuType<>(MinersVacuumMenu::new, FeatureFlags.VANILLA_SET);

	public static void register() {
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, MinersVacuum.id("filter"), FILTER_COMPONENT);
		Registry.register(BuiltInRegistries.BLOCK, MINERS_VACUUM_BLOCK_KEY, MINERS_VACUUM);
		Registry.register(BuiltInRegistries.ITEM, MINERS_VACUUM_ITEM_KEY, MINERS_VACUUM_ITEM);
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MinersVacuum.id("miners_vacuum"), MINERS_VACUUM_BLOCK_ENTITY);
		Registry.register(BuiltInRegistries.MENU, MinersVacuum.id("miners_vacuum"), MINERS_VACUUM_MENU);
	}
}
