package com.example.feralspruce;

import com.example.feralspruce.entity.CursedOrnamentEntity;
import com.example.feralspruce.entity.FeralSpruceEntity;
import com.example.feralspruce.entity.PineNeedleEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class FeralSpruceMod implements ModInitializer {
    public static final String MOD_ID = "feralspruce";

    public static final ResourceKey<EntityType<?>> FERAL_SPRUCE_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "feral_spruce"));
    public static final ResourceKey<EntityType<?>> CURSED_ORNAMENT_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "cursed_ornament"));
    public static final ResourceKey<EntityType<?>> PINE_NEEDLE_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "pine_needle"));

    public static final EntityType<FeralSpruceEntity> FERAL_SPRUCE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            FERAL_SPRUCE_KEY,
            EntityType.Builder.of(FeralSpruceEntity::new, MobCategory.MONSTER)
                    .sized(1.4f, 3.2f)
                    .build(FERAL_SPRUCE_KEY)
    );

    public static final EntityType<CursedOrnamentEntity> CURSED_ORNAMENT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            CURSED_ORNAMENT_KEY,
            EntityType.Builder.of(CursedOrnamentEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 0.7f)
                    .build(CURSED_ORNAMENT_KEY)
    );

    public static final EntityType<PineNeedleEntity> PINE_NEEDLE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            PINE_NEEDLE_KEY,
            EntityType.Builder.<PineNeedleEntity>of(PineNeedleEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(PINE_NEEDLE_KEY)
    );

    public static final Item FERAL_SPRUCE_SPAWN_EGG = registerSpawnEgg("feral_spruce_spawn_egg", FERAL_SPRUCE);
    public static final Item CURSED_ORNAMENT_SPAWN_EGG = registerSpawnEgg("cursed_ornament_spawn_egg", CURSED_ORNAMENT);

    private static <T extends Mob> Item registerSpawnEgg(String name, EntityType<T> entityType) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        Item.Properties props = new Item.Properties().setId(itemKey).spawnEgg(entityType);
        return Registry.register(BuiltInRegistries.ITEM, itemKey, new SpawnEggItem(props));
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(FERAL_SPRUCE, FeralSpruceEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CURSED_ORNAMENT, CursedOrnamentEntity.createAttributes());

        CreativeModeEvents.modifyEntries(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.accept(FERAL_SPRUCE_SPAWN_EGG);
            entries.accept(CURSED_ORNAMENT_SPAWN_EGG);
        });
    }
}
