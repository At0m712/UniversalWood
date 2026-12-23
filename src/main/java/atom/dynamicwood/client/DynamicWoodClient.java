package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = DynamicWoodMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
        event.registerBlockEntityRenderer(DynamicWoodMod.LECTERN_BLOCK_ENTITY_TYPE.get(),
                (BlockEntityRendererProvider<net.minecraft.world.level.block.entity.LecternBlockEntity>) LecternRenderer::new);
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
            ResourceLocation woodId = ModDataComponents.getWoodType(stack);
            return WoodColorResolver.getTintArgb(woodId != null ? woodId : DynamicWoodBlockEntity.DEFAULT_WOOD);
        }, DynamicWoodMod.BEEHIVE_ITEM.get(), DynamicWoodMod.BARREL_ITEM.get(), DynamicWoodMod.COMPOSTER_ITEM.get(), DynamicWoodMod.LECTERN_ITEM.get());
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        for (Map.Entry<ResourceLocation, BakedModel> entry : models.entrySet()) {
            if (entry.getKey() instanceof ModelResourceLocation key) {
                String namespace = key.getNamespace();
                String path = key.getPath();
                if ("visualworkbench".equals(namespace) && path.contains("dynamicwood") && path.contains("crafting_table")) {
                    entry.setValue(CRAFTING_TABLE_MODEL);
                    continue;
                }
                if (!DynamicWoodMod.MOD_ID.equals(namespace)) continue;
                String variant = key.getVariant();
                boolean isItem = "inventory".equals(variant);

                if ("crafting_table".equals(path)) {
                    if (isItem) CRAFTING_TABLE_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(CRAFTING_TABLE_MODEL);
                } else if ("bookshelf".equals(path)) {
                    if (isItem) BOOKSHELF_MODEL.setTransformsFrom(entry.getValue());
                    entry.setValue(BOOKSHELF_MODEL);
                } else if ("ladder".equals(path)) {
                    if (isItem) {
                        LADDER_ITEM_MODEL.setTransformsFrom(entry.getValue());
                        entry.setValue(LADDER_ITEM_MODEL);
                    } else {
                        entry.setValue(LADDER_BLOCK_MODELS.getOrDefault(parseFacing(variant), LADDER_ITEM_MODEL));
                    }
                } else if ("beehive".equals(path)) {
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
                } else if ("barrel".equals(path)) {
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
                } else if ("composter".equals(path)) {
                    if (isItem) {
                        COMPOSTER_ITEM_MODEL.setTransformsFrom(entry.getValue());
                        entry.setValue(COMPOSTER_ITEM_MODEL);
                    } else {
                        entry.setValue(COMPOSTER_BLOCK_MODELS.getOrDefault(parseLevel(variant), COMPOSTER_ITEM_MODEL));
                    }
                } else if ("lectern".equals(path)) {
                    if (isItem) {
                        LECTERN_ITEM_MODEL.setTransformsFrom(entry.getValue());
                        entry.setValue(LECTERN_ITEM_MODEL);
                    } else {
                        entry.setValue(LECTERN_BLOCK_MODELS.getOrDefault(parseFacing(variant), LECTERN_ITEM_MODEL));
                    }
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
        int idx = variant.indexOf("level=");
        if (idx < 0) return 0;
        int start = idx + 6;
        int end = variant.indexOf(',', start);
        String num = (end < 0) ? variant.substring(start) : variant.substring(start, end);
        try {
            return Integer.parseInt(num.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
