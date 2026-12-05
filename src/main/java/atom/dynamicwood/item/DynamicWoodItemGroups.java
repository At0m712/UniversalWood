package atom.dynamicwood.item;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.component.ModDataComponents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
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

import java.util.LinkedHashSet;
import java.util.Set;

public final class DynamicWoodItemGroups {
    public static final TagKey<Item> C_WOODEN_PLANKS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "wooden_planks"));
    public static final TagKey<Item> C_PLANKS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "planks"));

    public static final CreativeModeTab DYNAMIC_WOOD_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            new ResourceLocation(DynamicWoodMod.MOD_ID, "dynamic_wood_tab"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.dynamicwood.dynamic_wood_tab"))
                    .icon(() -> {
                        ItemStack icon = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM);
                        ModDataComponents.setWoodType(icon, new ResourceLocation("minecraft", "spruce_planks"));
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
                            plankIds.add(new ResourceLocation("minecraft", "oak_planks"));
                        }

                        for (ResourceLocation woodId : plankIds) {
                            if (!DynamicWoodMod.isOak(woodId)) {
                                ItemStack craftingTable = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM);
                                ModDataComponents.setWoodType(craftingTable, woodId);
                                output.accept(craftingTable);

                                ItemStack bookshelf = new ItemStack(DynamicWoodMod.BOOKSHELF_ITEM);
                                ModDataComponents.setWoodType(bookshelf, woodId);
                                output.accept(bookshelf);

                                ItemStack ladder = new ItemStack(DynamicWoodMod.LADDER_ITEM);
                                ModDataComponents.setWoodType(ladder, woodId);
                                output.accept(ladder);

                                ItemStack chest = new ItemStack(DynamicWoodMod.CHEST_ITEM);
                                ModDataComponents.setWoodType(chest, woodId);
                                output.accept(chest);

                                ItemStack beehive = new ItemStack(DynamicWoodMod.BEEHIVE_ITEM);
                                ModDataComponents.setWoodType(beehive, woodId);
                                output.accept(beehive);
                            }

                            if (!DynamicWoodMod.isSpruce(woodId)) {
                                ItemStack barrel = new ItemStack(DynamicWoodMod.BARREL_ITEM);
                                ModDataComponents.setWoodType(barrel, woodId);
                                output.accept(barrel);
                            }
                        }
                    })
                    .build()
    );

    private DynamicWoodItemGroups() {
    }

    public static void initialize() {
    }
}
