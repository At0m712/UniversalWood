package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.Map;

@EventBusSubscriber(modid = DynamicWoodMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DynamicWoodClient {
    public static final DynamicWoodModel CRAFTING_TABLE_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.CRAFTING_TABLE);
    public static final DynamicWoodModel BOOKSHELF_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BOOKSHELF);

    public static final Map<Direction, DynamicWoodModel> LADDER_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.NORTH),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.EAST),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.SOUTH),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.WEST)
    );
    public static final DynamicWoodModel LADDER_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.NORTH);

    public static final Map<Direction, DynamicWoodModel> BEEHIVE_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, false),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.EAST, false),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.SOUTH, false),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.WEST, false)
    );
    public static final Map<Direction, DynamicWoodModel> BEEHIVE_HONEY_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, true),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.EAST, true),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.SOUTH, true),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.WEST, true)
    );
    public static final DynamicWoodModel BEEHIVE_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, false);

    public static final Map<Direction, DynamicWoodModel> BARREL_BLOCK_MODELS = Map.of(
            Direction.UP, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, false),
            Direction.DOWN, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.DOWN, false),
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.NORTH, false),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.EAST, false),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.SOUTH, false),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.WEST, false)
    );
    public static final Map<Direction, DynamicWoodModel> BARREL_OPEN_BLOCK_MODELS = Map.of(
            Direction.UP, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, true),
            Direction.DOWN, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.DOWN, true),
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.NORTH, true),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.EAST, true),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.SOUTH, true),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.WEST, true)
    );
    public static final DynamicWoodModel BARREL_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, false);

    public static final Map<Integer, DynamicWoodModel> COMPOSTER_BLOCK_MODELS = Map.of(
            0, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 0),
            1, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 1),
            2, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 2),
            3, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 3),
            4, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 4),
            5, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 5),
            6, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 6),
            7, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 7),
            8, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 8)
    );
    public static final DynamicWoodModel COMPOSTER_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 0);

    public static final Map<Direction, DynamicWoodModel> LECTERN_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.NORTH, 0),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.EAST, 0),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.SOUTH, 0),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.WEST, 0)
    );
    public static final DynamicWoodModel LECTERN_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.NORTH, 0);

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DynamicWoodMod.CHEST_BLOCK_ENTITY_TYPE.get(), DynamicChestRenderer::new);
        event.registerBlockEntityRenderer(DynamicWoodMod.LECTERN_BLOCK_ENTITY_TYPE.get(), (BlockEntityRendererProvider<net.minecraft.world.level.block.entity.LecternBlockEntity>) LecternRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new BlockEntityWithoutLevelRenderer(
                            Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                            Minecraft.getInstance().getEntityModels()
                    ) {
                        @Override
                        public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
                            DynamicChestRenderer.renderItem(stack, poseStack, buffer, packedLight, packedOverlay);
                        }
                    };
                }
                return renderer;
            }
        }, DynamicWoodMod.CHEST_ITEM.get());
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, world, pos, tintIndex) -> {
            if (tintIndex != 0) return -1;
            ResourceLocation woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
            if (world != null && pos != null) {
                BlockEntity be = world.getBlockEntity(pos);
                if (be instanceof DynamicWoodHolder holder) {
                    woodId = holder.getWoodType();
                }
            }
            return WoodColorResolver.getTintArgb(woodId);
        }, DynamicWoodMod.BEEHIVE.get(), DynamicWoodMod.BARREL.get(), DynamicWoodMod.COMPOSTER.get(), DynamicWoodMod.LECTERN.get());
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return -1;
            ResourceLocation woodId = stack.get(ModDataComponents.getWoodType());
            return WoodColorResolver.getTintArgb(woodId != null ? woodId : DynamicWoodBlockEntity.DEFAULT_WOOD);
        }, DynamicWoodMod.BEEHIVE_ITEM.get(), DynamicWoodMod.BARREL_ITEM.get(), DynamicWoodMod.COMPOSTER_ITEM.get(), DynamicWoodMod.LECTERN_ITEM.get());
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
            ModelResourceLocation key = entry.getKey();
            ResourceLocation id = key.id();
            String variant = key.getVariant();
            boolean isItem = "inventory".equals(variant);

            if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "crafting_table"))
                    || ("visualworkbench".equals(id.getNamespace())
                        && id.getPath().contains("dynamicwood")
                        && id.getPath().contains("crafting_table"))) {
                if (isItem) CRAFTING_TABLE_MODEL.setTransformsFrom(entry.getValue());
                entry.setValue(CRAFTING_TABLE_MODEL);
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "bookshelf"))) {
                if (isItem) BOOKSHELF_MODEL.setTransformsFrom(entry.getValue());
                entry.setValue(BOOKSHELF_MODEL);
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "ladder"))) {
                if (isItem) {
                    LADDER_ITEM_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(LADDER_ITEM_MODEL);
                } else {
                    entry.setValue(LADDER_BLOCK_MODELS.getOrDefault(parseFacing(variant), LADDER_ITEM_MODEL));
                }
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "beehive"))) {
                if (isItem) {
                    BEEHIVE_ITEM_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(BEEHIVE_ITEM_MODEL);
                } else {
                    Direction facing = parseFacing(variant);
                    boolean honey = variant.contains("honey_level=5");
                    entry.setValue(honey
                            ? BEEHIVE_HONEY_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL)
                            : BEEHIVE_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL));
                }
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "barrel"))) {
                if (isItem) {
                    BARREL_ITEM_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(BARREL_ITEM_MODEL);
                } else {
                    Direction facing = parseFacing(variant);
                    boolean open = variant.contains("open=true");
                    entry.setValue(open
                            ? BARREL_OPEN_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL)
                            : BARREL_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL));
                }
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "composter"))) {
                if (isItem) {
                    COMPOSTER_ITEM_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(COMPOSTER_ITEM_MODEL);
                } else {
                    entry.setValue(COMPOSTER_BLOCK_MODELS.getOrDefault(parseLevel(variant), COMPOSTER_ITEM_MODEL));
                }
            } else if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "lectern"))) {
                if (isItem) {
                    LECTERN_ITEM_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(LECTERN_ITEM_MODEL);
                } else {
                    entry.setValue(LECTERN_BLOCK_MODELS.getOrDefault(parseFacing(variant), LECTERN_ITEM_MODEL));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> {
            DynamicWoodModel.clearAllCaches();
            WoodColorResolver.clearCache();
            DynamicChestRenderer.clearItemModelCache();
        });
    }

    private static Direction parseFacing(String variant) {
        if (variant.contains("facing=up")) return Direction.UP;
        if (variant.contains("facing=down")) return Direction.DOWN;
        if (variant.contains("facing=east")) return Direction.EAST;
        if (variant.contains("facing=south")) return Direction.SOUTH;
        if (variant.contains("facing=west")) return Direction.WEST;
        return Direction.NORTH;
    }

    private static int parseLevel(String variant) {
        for (int i = 8; i >= 1; i--) {
            if (variant.contains("level=" + i)) return i;
        }
        return 0;
    }
}
