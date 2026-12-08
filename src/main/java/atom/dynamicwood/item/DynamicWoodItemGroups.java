package atom.dynamicwood.item;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.component.ModDataComponents;
import atom.dynamicwood.config.DynamicWoodConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashSet;
import java.util.Set;

public final class DynamicWoodItemGroups {
    public static final TagKey<Item> C_WOODEN_PLANKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "wooden_planks"));
    public static final TagKey<Item> C_PLANKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "planks"));

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DynamicWoodMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DYNAMIC_WOOD_TAB = CREATIVE_TABS.register(
            "dynamic_wood_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dynamicwood.dynamic_wood_tab"))
                    .icon(() -> {
                        ItemStack icon = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM.get());
                        icon.set(ModDataComponents.getWoodType(), ResourceLocation.fromNamespaceAndPath("minecraft", "spruce_planks"));
                        return icon;
                    })
                    .displayItems((parameters, output) -> {
                        Set<ResourceLocation> plankIds = new LinkedHashSet<>();

                        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.PLANKS)) {
                            ResourceLocation id = holder.unwrapKey().map(ResourceKey::location)
                                    .orElseGet(() -> BuiltInRegistries.ITEM.getKey(holder.value()));
                            plankIds.add(id);
                        }

                        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(C_WOODEN_PLANKS)) {
                            ResourceLocation id = holder.unwrapKey().map(ResourceKey::location)
                                    .orElseGet(() -> BuiltInRegistries.ITEM.getKey(holder.value()));
                            plankIds.add(id);
                        }

                        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(C_PLANKS)) {
                            ResourceLocation id = holder.unwrapKey().map(ResourceKey::location)
                                    .orElseGet(() -> BuiltInRegistries.ITEM.getKey(holder.value()));
                            plankIds.add(id);
                        }

                        if (plankIds.isEmpty()) {
                            plankIds.add(ResourceLocation.fromNamespaceAndPath("minecraft", "oak_planks"));
                        }

                        for (ResourceLocation woodId : plankIds) {
                            if (DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                                continue;
                            }

                            if (!DynamicWoodMod.isOak(woodId)) {
                                if (DynamicWoodConfig.isBlockEnabled("crafting_table")) {
                                    ItemStack craftingTable = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM.get());
                                    craftingTable.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(craftingTable);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("bookshelf")) {
                                    ItemStack bookshelf = new ItemStack(DynamicWoodMod.BOOKSHELF_ITEM.get());
                                    bookshelf.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(bookshelf);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("ladder")) {
                                    ItemStack ladder = new ItemStack(DynamicWoodMod.LADDER_ITEM.get());
                                    ladder.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(ladder);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("chest")) {
                                    ItemStack chest = new ItemStack(DynamicWoodMod.CHEST_ITEM.get());
                                    chest.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(chest);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("beehive")) {
                                    ItemStack beehive = new ItemStack(DynamicWoodMod.BEEHIVE_ITEM.get());
                                    beehive.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(beehive);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("lectern")) {
                                    ItemStack lectern = new ItemStack(DynamicWoodMod.LECTERN_ITEM.get());
                                    lectern.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(lectern);
                                }
                            }

                            if (!DynamicWoodMod.isSpruce(woodId)) {
                                if (DynamicWoodConfig.isBlockEnabled("barrel")) {
                                    ItemStack barrel = new ItemStack(DynamicWoodMod.BARREL_ITEM.get());
                                    barrel.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(barrel);
                                }

                                if (DynamicWoodConfig.isBlockEnabled("composter")) {
                                    ItemStack composter = new ItemStack(DynamicWoodMod.COMPOSTER_ITEM.get());
                                    composter.set(ModDataComponents.getWoodType(), woodId);
                                    output.accept(composter);
                                }
                            }
                        }
                    })
                    .build()
    );

    private DynamicWoodItemGroups() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
