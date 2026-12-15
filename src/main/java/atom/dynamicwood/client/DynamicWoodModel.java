package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import com.mojang.math.OctahedralGroup;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.MeshBuilder;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public class DynamicWoodModel implements BakedModel, FabricBakedModel {
    public enum FurnitureType {
        CRAFTING_TABLE,
        BOOKSHELF,
        LADDER,
        BEEHIVE,
        BARREL,
        COMPOSTER,
        LECTERN
    }

    public record ModelCacheKey(ResourceLocation woodId, Direction facing, int variant) {
    }

    public record CachedModelData(
            @Nullable Mesh blockMesh,
            @Nullable Mesh itemMesh,
            List<BakedQuad> fallbackQuads,
            TextureAtlasSprite particleSprite
    ) {
    }

    private static final List<DynamicWoodModel> REGISTERED_MODELS = new CopyOnWriteArrayList<>();
    private static final FaceBakery FACE_BAKERY = new FaceBakery();
    private static final float EPSILON = 0.008f;

    private static final ItemTransforms CUBE_TRANSFORMS = new ItemTransforms(
            new ItemTransform(new Vector3f(75, 45, 0), new Vector3f(0, 2.5f / 16f, 0), new Vector3f(0.375f, 0.375f, 0.375f)),
            new ItemTransform(new Vector3f(75, 45, 0), new Vector3f(0, 2.5f / 16f, 0), new Vector3f(0.375f, 0.375f, 0.375f)),
            new ItemTransform(new Vector3f(0, 45, 0), new Vector3f(0, 0, 0), new Vector3f(0.4f, 0.4f, 0.4f)),
            new ItemTransform(new Vector3f(0, 225, 0), new Vector3f(0, 0, 0), new Vector3f(0.4f, 0.4f, 0.4f)),
            ItemTransform.NO_TRANSFORM,
            new ItemTransform(new Vector3f(30, 225, 0), new Vector3f(0, 0, 0), new Vector3f(0.625f, 0.625f, 0.625f)),
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 3f / 16f, 0), new Vector3f(0.25f, 0.25f, 0.25f)),
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 0, 0), new Vector3f(0.5f, 0.5f, 0.5f))
    );

    private static final ItemTransforms LADDER_TRANSFORMS = new ItemTransforms(
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 3f / 16f, 1f / 16f), new Vector3f(0.55f, 0.55f, 0.55f)),
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 3f / 16f, 1f / 16f), new Vector3f(0.55f, 0.55f, 0.55f)),
            new ItemTransform(new Vector3f(0, -90, 25), new Vector3f(1.13f / 16f, 3.2f / 16f, 1.13f / 16f), new Vector3f(0.68f, 0.68f, 0.68f)),
            new ItemTransform(new Vector3f(0, -90, 25), new Vector3f(1.13f / 16f, 3.2f / 16f, 1.13f / 16f), new Vector3f(0.68f, 0.68f, 0.68f)),
            ItemTransform.NO_TRANSFORM,
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 0, 0), new Vector3f(1.0f, 1.0f, 1.0f)),
            new ItemTransform(new Vector3f(0, 0, 0), new Vector3f(0, 2f / 16f, 0), new Vector3f(0.5f, 0.5f, 0.5f)),
            new ItemTransform(new Vector3f(0, 180, 0), new Vector3f(0, 0, 0), new Vector3f(1.0f, 1.0f, 1.0f))
    );

    private final FurnitureType furnitureType;
    private final @Nullable Direction blockFacing;
    private final int blockVariant;
    private final ConcurrentHashMap<ModelCacheKey, CachedModelData> cache = new ConcurrentHashMap<>();
    private @Nullable ItemTransforms customTransforms;

    public DynamicWoodModel(FurnitureType furnitureType) {
        this(furnitureType, null, 0);
    }

    public DynamicWoodModel(FurnitureType furnitureType, @Nullable Direction blockFacing) {
        this(furnitureType, blockFacing, 0);
    }

    public DynamicWoodModel(FurnitureType furnitureType, @Nullable Direction blockFacing, boolean blockFlag) {
        this(furnitureType, blockFacing, blockFlag ? 1 : 0);
    }

    public DynamicWoodModel(FurnitureType furnitureType, @Nullable Direction blockFacing, int blockVariant) {
        this.furnitureType = furnitureType;
        this.blockFacing = blockFacing;
        this.blockVariant = blockVariant;
        REGISTERED_MODELS.add(this);
    }

    public static void clearAllCaches() {
        for (DynamicWoodModel model : REGISTERED_MODELS) {
            model.cache.clear();
        }
    }

    public void setTransformsFrom(@Nullable BakedModel model) {
        if (model != null) {
            this.customTransforms = model.getTransforms();
        }
    }

    private CachedModelData getOrBuildModelData(ModelCacheKey key) {
        ResourceLocation safeWoodId = (key.woodId() != null) ? key.woodId() : DynamicWoodBlockEntity.DEFAULT_WOOD;
        Direction safeFacing = (key.facing() != null) ? key.facing() : Direction.NORTH;
        ModelCacheKey safeKey = new ModelCacheKey(safeWoodId, safeFacing, key.variant());
        return cache.computeIfAbsent(safeKey, this::buildModelData);
    }

    private CachedModelData buildModelData(ModelCacheKey key) {
        return switch (furnitureType) {
            case LADDER -> buildLadderModelData(key.woodId(), key.facing());
            case BEEHIVE -> buildBeehiveModelData(key.woodId(), key.facing(), key.variant() != 0);
            case BARREL -> buildBarrelModelData(key.woodId(), key.facing(), key.variant() != 0);
            case COMPOSTER -> buildComposterModelData(key.woodId(), key.variant());
            case LECTERN -> buildLecternModelData(key.woodId(), key.facing());
            default -> buildCubeModelData(key.woodId());
        };
    }

    private BakedQuad bakeQuad(Vector3f from, Vector3f to, float[] uvs, TextureAtlasSprite sprite, Direction dir, ModelState state, int tintIndex) {
        return bakeQuad(from, to, uvs, 0, sprite, dir, state, tintIndex, null);
    }

    private BakedQuad bakeQuad(Vector3f from, Vector3f to, float[] uvs, int uvRotation, TextureAtlasSprite sprite, Direction dir, ModelState state, int tintIndex) {
        return bakeQuad(from, to, uvs, uvRotation, sprite, dir, state, tintIndex, null);
    }

    private BakedQuad bakeQuad(Vector3f from, Vector3f to, float[] uvs, int uvRotation, TextureAtlasSprite sprite, Direction dir, ModelState state, int tintIndex, @Nullable BlockElementRotation rot) {
        BlockElementFace face = new BlockElementFace(dir, tintIndex, "", new BlockFaceUV(uvs, uvRotation));
        return FACE_BAKERY.bakeQuad(from, to, face, sprite, dir, state, rot, true);
    }

    private CachedModelData buildComposterModelData(ResourceLocation woodId, int level) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);

        TextureAtlasSprite sideSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_side_base"), ResourceLocation.withDefaultNamespace("block/composter_side")) : null;
        TextureAtlasSprite topSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_top_base"), ResourceLocation.withDefaultNamespace("block/composter_top")) : null;
        TextureAtlasSprite bottomSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_bottom_base"), ResourceLocation.withDefaultNamespace("block/composter_bottom")) : null;

        if (!isValidSprite(sideSprite)) sideSprite = plankSprite;
        if (!isValidSprite(topSprite)) topSprite = plankSprite;
        if (!isValidSprite(bottomSprite)) bottomSprite = plankSprite;

        List<BakedQuad> allQuads = new ArrayList<>();
        ModelState state = BlockModelRotation.X0_Y0;

        // Floor
        Vector3f fFrom = new Vector3f(0, 0, 0), fTo = new Vector3f(16, 2, 16);
        allQuads.add(bakeQuad(fFrom, fTo, new float[]{0, 0, 16, 16}, bottomSprite, Direction.UP, state, 0));
        allQuads.add(bakeQuad(fFrom, fTo, new float[]{0, 0, 16, 16}, bottomSprite, Direction.DOWN, state, 0));

        // West wall
        Vector3f wFrom = new Vector3f(0, 0, 0), wTo = new Vector3f(2, 16, 16);
        allQuads.add(bakeQuad(wFrom, wTo, new float[]{0, 0, 2, 16}, topSprite, Direction.UP, state, 0));
        allQuads.add(bakeQuad(wFrom, wTo, new float[]{14, 0, 16, 16}, sideSprite, Direction.NORTH, state, 0));
        allQuads.add(bakeQuad(wFrom, wTo, new float[]{0, 0, 2, 16}, sideSprite, Direction.SOUTH, state, 0));
        allQuads.add(bakeQuad(wFrom, wTo, new float[]{0, 0, 16, 16}, sideSprite, Direction.WEST, state, 0));
        allQuads.add(bakeQuad(wFrom, wTo, new float[]{0, 0, 16, 16}, sideSprite, Direction.EAST, state, 0));

        // East wall
        Vector3f eFrom = new Vector3f(14, 0, 0), eTo = new Vector3f(16, 16, 16);
        allQuads.add(bakeQuad(eFrom, eTo, new float[]{14, 0, 16, 16}, topSprite, Direction.UP, state, 0));
        allQuads.add(bakeQuad(eFrom, eTo, new float[]{0, 0, 2, 16}, sideSprite, Direction.NORTH, state, 0));
        allQuads.add(bakeQuad(eFrom, eTo, new float[]{14, 0, 16, 16}, sideSprite, Direction.SOUTH, state, 0));
        allQuads.add(bakeQuad(eFrom, eTo, new float[]{0, 0, 16, 16}, sideSprite, Direction.WEST, state, 0));
        allQuads.add(bakeQuad(eFrom, eTo, new float[]{0, 0, 16, 16}, sideSprite, Direction.EAST, state, 0));

        // North wall
        Vector3f nFrom = new Vector3f(2, 0, 0), nTo = new Vector3f(14, 16, 2);
        allQuads.add(bakeQuad(nFrom, nTo, new float[]{2, 0, 14, 2}, topSprite, Direction.UP, state, 0));
        allQuads.add(bakeQuad(nFrom, nTo, new float[]{2, 0, 14, 16}, sideSprite, Direction.NORTH, state, 0));
        allQuads.add(bakeQuad(nFrom, nTo, new float[]{2, 0, 14, 16}, sideSprite, Direction.SOUTH, state, 0));

        // South wall
        Vector3f sFrom = new Vector3f(2, 0, 14), sTo = new Vector3f(14, 16, 16);
        allQuads.add(bakeQuad(sFrom, sTo, new float[]{2, 14, 14, 16}, topSprite, Direction.UP, state, 0));
        allQuads.add(bakeQuad(sFrom, sTo, new float[]{2, 0, 14, 16}, sideSprite, Direction.NORTH, state, 0));
        allQuads.add(bakeQuad(sFrom, sTo, new float[]{2, 0, 14, 16}, sideSprite, Direction.SOUTH, state, 0));

        if (level > 0 && atlas != null) {
            TextureAtlasSprite contentSprite = resolveAtlasSprite(atlas,
                    ResourceLocation.withDefaultNamespace(level >= ComposterBlock.READY ? "block/composter_ready" : "block/composter_compost"),
                    null);
            if (isValidSprite(contentSprite)) {
                float topY = (level >= ComposterBlock.READY) ? 15.0f : (1.0f + Math.min(level, 7) * 2.0f);
                allQuads.add(bakeQuad(new Vector3f(2, 0, 2), new Vector3f(14, topY, 14), new float[]{2, 2, 14, 14}, contentSprite, Direction.UP, state, -1));
            }
        }

        int tintArgb = WoodColorResolver.getTintArgb(woodId);
        Mesh mesh = buildMesh(allQuads, BlendMode.SOLID, false, tintArgb);
        return new CachedModelData(mesh, mesh, allQuads, plankSprite);
    }

    private CachedModelData buildLecternModelData(ResourceLocation woodId, Direction facing) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);

        TextureAtlasSprite baseSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_base_base"), ResourceLocation.withDefaultNamespace("block/lectern_base")) : null;
        TextureAtlasSprite frontSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_front_base"), ResourceLocation.withDefaultNamespace("block/lectern_front")) : null;
        TextureAtlasSprite sidesSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_sides_base"), ResourceLocation.withDefaultNamespace("block/lectern_sides")) : null;
        TextureAtlasSprite topSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_top_base"), ResourceLocation.withDefaultNamespace("block/lectern_top")) : null;

        if (!isValidSprite(baseSprite)) baseSprite = plankSprite;
        if (!isValidSprite(frontSprite)) frontSprite = plankSprite;
        if (!isValidSprite(sidesSprite)) sidesSprite = plankSprite;
        if (!isValidSprite(topSprite)) topSprite = plankSprite;

        List<BakedQuad> allQuads = new ArrayList<>();
        ModelState state = getLadderRotation(facing);

        // 1. Base
        Vector3f bFrom = new Vector3f(0, 0, 0), bTo = new Vector3f(16, 2, 16);
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 14, 16, 16}, 0, baseSprite, Direction.NORTH, state, 0, null));
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 6, 16, 8}, 0, baseSprite, Direction.EAST, state, 0, null));
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 6, 16, 8}, 0, baseSprite, Direction.SOUTH, state, 0, null));
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 6, 16, 8}, 0, baseSprite, Direction.WEST, state, 0, null));
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 0, 16, 16}, 180, baseSprite, Direction.UP, state, 0, null));
        allQuads.add(bakeQuad(bFrom, bTo, new float[]{0, 0, 16, 16}, 0, plankSprite, Direction.DOWN, state, -1, null));

        // 2. Center Post
        Vector3f pFrom = new Vector3f(4, 2, 4), pTo = new Vector3f(12, 15, 12);
        allQuads.add(bakeQuad(pFrom, pTo, new float[]{0, 0, 8, 13}, 0, frontSprite, Direction.NORTH, state, 0, null));
        allQuads.add(bakeQuad(pFrom, pTo, new float[]{2, 16, 15, 8}, 90, sidesSprite, Direction.EAST, state, 0, null));
        allQuads.add(bakeQuad(pFrom, pTo, new float[]{8, 3, 16, 16}, 0, frontSprite, Direction.SOUTH, state, 0, null));
        allQuads.add(bakeQuad(pFrom, pTo, new float[]{2, 8, 15, 16}, 90, sidesSprite, Direction.WEST, state, 0, null));

        // 3. Tilted Top
        Vector3f tFrom = new Vector3f(0.0125f, 12, 3), tTo = new Vector3f(15.9875f, 16, 16);
        BlockElementRotation topRot = new BlockElementRotation(new Vector3f(0.5f, 0.5f, 0.5f), Direction.Axis.X, -22.5f, false);
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 0, 16, 4}, 0, sidesSprite, Direction.NORTH, state, 0, topRot));
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 4, 13, 8}, 0, sidesSprite, Direction.EAST, state, 0, topRot));
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 4, 16, 8}, 0, sidesSprite, Direction.SOUTH, state, 0, topRot));
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 4, 13, 8}, 0, sidesSprite, Direction.WEST, state, 0, topRot));
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 1, 16, 14}, 180, topSprite, Direction.UP, state, 0, topRot));
        allQuads.add(bakeQuad(tFrom, tTo, new float[]{0, 0, 16, 13}, 0, plankSprite, Direction.DOWN, state, -1, topRot));

        int tintArgb = WoodColorResolver.getTintArgb(woodId);
        Mesh mesh = buildMesh(allQuads, BlendMode.SOLID, false, tintArgb);
        return new CachedModelData(mesh, mesh, allQuads, plankSprite);
    }

    private CachedModelData buildBarrelModelData(ResourceLocation woodId, Direction facing, boolean open) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);

        TextureAtlasSprite sideBase = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_side_base"), ResourceLocation.withDefaultNamespace("block/barrel_side")) : null;
        TextureAtlasSprite sideOverlay = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_side_overlay"), null) : null;
        TextureAtlasSprite bottomBase = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_bottom_base"), ResourceLocation.withDefaultNamespace("block/barrel_bottom")) : null;
        TextureAtlasSprite topBase = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, open ? "block/barrel_top_open_base" : "block/barrel_top_base"), ResourceLocation.withDefaultNamespace(open ? "block/barrel_top_open" : "block/barrel_top")) : null;
        TextureAtlasSprite topOverlay = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, open ? "block/barrel_top_open_overlay" : "block/barrel_top_overlay"), null) : null;

        if (!isValidSprite(sideBase)) sideBase = plankSprite;
        if (!isValidSprite(bottomBase)) bottomBase = plankSprite;
        if (!isValidSprite(topBase)) topBase = plankSprite;

        List<BakedQuad> solidQuads = new ArrayList<>();
        List<BakedQuad> cutoutQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();
        float[] fullUvs = new float[]{0, 0, 16, 16};
        ModelState state = BlockModelRotation.X0_Y0;
        Direction safeFacing = (facing != null) ? facing : Direction.UP;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite baseSprite;
            TextureAtlasSprite overlaySprite = null;
            int rot = 0;

            if (dir == safeFacing) {
                baseSprite = topBase;
                overlaySprite = topOverlay;
            } else if (dir == safeFacing.getOpposite()) {
                baseSprite = bottomBase;
            } else {
                baseSprite = sideBase;
                overlaySprite = sideOverlay;
                rot = getBarrelSideRotation(safeFacing, dir);
            }

            BakedQuad baseQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, rot, baseSprite, dir, state, 0);
            solidQuads.add(baseQ);
            allQuads.add(baseQ);

            if (isValidSprite(overlaySprite)) {
                BakedQuad overlayQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, rot, overlaySprite, dir, state, -1);
                cutoutQuads.add(overlayQ);
                allQuads.add(overlayQ);
            }
        }

        int tintArgb = WoodColorResolver.getTintArgb(woodId);
        Mesh mesh = buildMeshLayered(solidQuads, cutoutQuads, true, tintArgb);
        return new CachedModelData(mesh, mesh, allQuads, plankSprite);
    }

    private static int getBarrelSideRotation(Direction facing, Direction face) {
        return switch (facing) {
            case UP -> 0;
            case DOWN -> 180;
            case NORTH -> switch (face) {
                case EAST -> 270;
                case WEST -> 90;
                default -> 0;
            };
            case SOUTH -> switch (face) {
                case EAST -> 90;
                case WEST -> 270;
                default -> 180;
            };
            case EAST -> switch (face) {
                case NORTH -> 90;
                case SOUTH -> 270;
                case UP -> 90;
                case DOWN -> 270;
                default -> 0;
            };
            case WEST -> switch (face) {
                case NORTH -> 270;
                case SOUTH -> 90;
                case UP -> 270;
                case DOWN -> 90;
                default -> 0;
            };
        };
    }

    private @Nullable Mesh buildMesh(List<BakedQuad> quads, BlendMode blendMode, boolean cull, @Nullable Integer tintArgb) {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        if (renderer == null) return null;
        RenderMaterial mat = renderer.materialFinder().blendMode(blendMode).find();
        MeshBuilder builder = renderer.meshBuilder();
        QuadEmitter emitter = builder.getEmitter();
        for (BakedQuad q : quads) {
            emitter.fromVanilla(q, mat, cull ? q.getDirection() : null);
            if (tintArgb != null && q.getTintIndex() == 0) {
                emitter.color(tintArgb, tintArgb, tintArgb, tintArgb);
                emitter.colorIndex(-1);
            }
            emitter.emit();
        }
        return builder.build();
    }

    private @Nullable Mesh buildMeshLayered(List<BakedQuad> solidQuads, List<BakedQuad> cutoutQuads, boolean cull, @Nullable Integer tintArgb) {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        if (renderer == null) return null;
        RenderMaterial solidMat = renderer.materialFinder().blendMode(BlendMode.SOLID).find();
        RenderMaterial cutoutMat = renderer.materialFinder().blendMode(BlendMode.CUTOUT).find();
        MeshBuilder builder = renderer.meshBuilder();
        QuadEmitter emitter = builder.getEmitter();
        for (BakedQuad q : solidQuads) {
            emitter.fromVanilla(q, solidMat, cull ? q.getDirection() : null);
            if (tintArgb != null && q.getTintIndex() == 0) {
                emitter.color(tintArgb, tintArgb, tintArgb, tintArgb);
                emitter.colorIndex(-1);
            }
            emitter.emit();
        }
        for (BakedQuad q : cutoutQuads) {
            emitter.fromVanilla(q, cutoutMat, cull ? q.getDirection() : null);
            emitter.emit();
        }
        return builder.build();
    }

    private CachedModelData buildBeehiveModelData(ResourceLocation woodId, Direction facing, boolean honey) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);

        TextureAtlasSprite endSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_end_base"), ResourceLocation.withDefaultNamespace("block/beehive_end")) : null;
        TextureAtlasSprite sideSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_side_base"), ResourceLocation.withDefaultNamespace("block/beehive_side")) : null;
        TextureAtlasSprite frontSprite = (atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_front_base"), ResourceLocation.withDefaultNamespace("block/beehive_front")) : null;
        TextureAtlasSprite honeyOverlay = (honey && atlas != null) ? resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_front_honey_overlay"), null) : null;

        if (!isValidSprite(endSprite)) endSprite = plankSprite;
        if (!isValidSprite(sideSprite)) sideSprite = plankSprite;
        if (!isValidSprite(frontSprite)) frontSprite = plankSprite;

        List<BakedQuad> solidQuads = new ArrayList<>();
        List<BakedQuad> cutoutQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();
        float[] fullUvs = new float[]{0, 0, 16, 16};
        ModelState state = BlockModelRotation.X0_Y0;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite baseSprite = (dir == Direction.UP || dir == Direction.DOWN) ? endSprite : (dir == facing ? frontSprite : sideSprite);
            boolean hasHoneyOverlay = honey && dir == facing && isValidSprite(honeyOverlay);
            if (!hasHoneyOverlay) {
                BakedQuad q = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, baseSprite, dir, state, 0);
                solidQuads.add(q);
                allQuads.add(q);
            } else {
                BakedQuad baseQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, baseSprite, dir, state, 0);
                solidQuads.add(baseQ);
                allQuads.add(baseQ);

                BakedQuad overlayQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, honeyOverlay, dir, state, -1);
                cutoutQuads.add(overlayQ);
                allQuads.add(overlayQ);
            }
        }

        int tintArgb = WoodColorResolver.getTintArgb(woodId);
        Mesh mesh = buildMeshLayered(solidQuads, cutoutQuads, true, tintArgb);
        return new CachedModelData(mesh, mesh, allQuads, plankSprite);
    }

    private ModelState getLadderRotation(Direction facing) {
        if (facing == null) return BlockModelRotation.X0_Y0;
        return switch (facing) {
            case EAST -> BlockModelRotation.X0_Y90;
            case SOUTH -> BlockModelRotation.X0_Y180;
            case WEST -> BlockModelRotation.X0_Y270;
            default -> BlockModelRotation.X0_Y0;
        };
    }

    private static final ResourceLocation VANILLA_LADDER_SPRITE = ResourceLocation.withDefaultNamespace("block/ladder");
    private static final ResourceLocation VANILLA_OAK_PLANKS_SPRITE = ResourceLocation.withDefaultNamespace("block/oak_planks");

    private CachedModelData buildLadderModelData(ResourceLocation woodId, Direction facing) {
        boolean oak = DynamicWoodMod.isOak(woodId);
        TextureAtlasSprite plankSprite = oak ? null : resolvePlankSprite(woodId);

        List<BakedQuad> vanillaQuads = collectVanillaLadderQuads(facing);
        if (!vanillaQuads.isEmpty() && (oak || vanillaQuads.size() > 2)) {
            List<BakedQuad> adapted = new ArrayList<>(vanillaQuads.size());
            for (BakedQuad q : vanillaQuads) {
                adapted.add(oak ? q : remapLadderQuad(q, plankSprite));
            }
            List<BakedQuad> itemQuads = buildAdaptedLadderItemQuads(facing, adapted, oak, plankSprite);
            TextureAtlasSprite particle = oak ? vanillaQuads.get(0).getSprite() : plankSprite;
            return new CachedModelData(buildMesh(adapted, BlendMode.CUTOUT, false, null), buildMesh(itemQuads, BlendMode.CUTOUT, false, null), adapted, particle);
        }

        ModelState modelState = getLadderRotation(facing);
        List<BakedQuad> blockQuads = new ArrayList<>();

        if (oak) {
            TextureAtlas atlas = getBlockAtlas();
            TextureAtlasSprite ladderSprite = (atlas != null) ? atlas.getSprite(VANILLA_LADDER_SPRITE) : null;
            if (!isValidSprite(ladderSprite)) ladderSprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);

            Vector3f from = new Vector3f(0, 0, 15.2f);
            Vector3f to = new Vector3f(16, 16, 15.2f);
            blockQuads.add(bakeQuad(from, to, new float[]{0, 0, 16, 16}, ladderSprite, Direction.NORTH, modelState, -1));
            blockQuads.add(bakeQuad(from, to, new float[]{16, 0, 0, 16}, ladderSprite, Direction.SOUTH, modelState, -1));

            List<BakedQuad> itemQuads = buildLadder3DItemQuads(ladderSprite);
            return new CachedModelData(buildMesh(blockQuads, BlendMode.CUTOUT, false, null), buildMesh(itemQuads, BlendMode.CUTOUT, false, null), blockQuads, ladderSprite);
        }
        Vector3f railLeftFrom = new Vector3f(2, 0, 15.2f);
        Vector3f railLeftTo = new Vector3f(4, 16, 15.2f);
        blockQuads.add(bakeQuad(railLeftFrom, railLeftTo, new float[]{2, 0, 4, 16}, plankSprite, Direction.NORTH, modelState, -1));
        blockQuads.add(bakeQuad(railLeftFrom, railLeftTo, new float[]{14, 0, 12, 16}, plankSprite, Direction.SOUTH, modelState, -1));

        Vector3f railRightFrom = new Vector3f(12, 0, 15.2f);
        Vector3f railRightTo = new Vector3f(14, 16, 15.2f);
        blockQuads.add(bakeQuad(railRightFrom, railRightTo, new float[]{12, 0, 14, 16}, plankSprite, Direction.NORTH, modelState, -1));
        blockQuads.add(bakeQuad(railRightFrom, railRightTo, new float[]{4, 0, 2, 16}, plankSprite, Direction.SOUTH, modelState, -1));

        int[][] rungs = {{13, 15, 1, 3}, {9, 11, 5, 7}, {5, 7, 9, 11}, {1, 3, 13, 15}};
        for (int[] r : rungs) {
            float y0 = r[0], y1 = r[1], v0 = r[2], v1 = r[3];
            blockQuads.add(bakeQuad(new Vector3f(1, y0, 15.2f), new Vector3f(2, y1, 15.2f), new float[]{1, v0, 2, v1}, plankSprite, Direction.NORTH, modelState, -1));
            blockQuads.add(bakeQuad(new Vector3f(1, y0, 15.2f), new Vector3f(2, y1, 15.2f), new float[]{15, v0, 14, v1}, plankSprite, Direction.SOUTH, modelState, -1));
            blockQuads.add(bakeQuad(new Vector3f(4, y0, 15.2f), new Vector3f(12, y1, 15.2f), new float[]{4, v0, 12, v1}, plankSprite, Direction.NORTH, modelState, -1));
            blockQuads.add(bakeQuad(new Vector3f(4, y0, 15.2f), new Vector3f(12, y1, 15.2f), new float[]{12, v0, 4, v1}, plankSprite, Direction.SOUTH, modelState, -1));
            blockQuads.add(bakeQuad(new Vector3f(14, y0, 15.2f), new Vector3f(15, y1, 15.2f), new float[]{14, v0, 15, v1}, plankSprite, Direction.NORTH, modelState, -1));
            blockQuads.add(bakeQuad(new Vector3f(14, y0, 15.2f), new Vector3f(15, y1, 15.2f), new float[]{2, v0, 1, v1}, plankSprite, Direction.SOUTH, modelState, -1));
        }

        List<BakedQuad> itemQuads = buildLadder3DItemQuads(plankSprite);
        return new CachedModelData(buildMesh(blockQuads, BlendMode.CUTOUT, false, null), buildMesh(itemQuads, BlendMode.CUTOUT, false, null), blockQuads, plankSprite);
    }

    private List<BakedQuad> collectVanillaLadderQuads(Direction facing) {
        try {
            BlockState vanillaState = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing != null ? facing : Direction.NORTH);
            BakedModel vanillaModel = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(vanillaState);
            if (vanillaModel != null && !(vanillaModel instanceof DynamicWoodModel)) {
                List<BakedQuad> out = new ArrayList<>();
                RandomSource rand = RandomSource.create(42L);
                out.addAll(vanillaModel.getQuads(vanillaState, null, rand));
                for (Direction dir : Direction.values()) {
                    out.addAll(vanillaModel.getQuads(vanillaState, dir, rand));
                }
                return out;
            }
        } catch (Exception ignored) {
        }
        return List.of();
    }

    private List<BakedQuad> buildAdaptedLadderItemQuads(Direction currentFacing, List<BakedQuad> currentQuads, boolean oak, @Nullable TextureAtlasSprite plankSprite) {
        List<BakedQuad> northQuads = currentQuads;
        if (currentFacing != Direction.NORTH) {
            List<BakedQuad> rawNorth = collectVanillaLadderQuads(Direction.NORTH);
            if (!rawNorth.isEmpty()) {
                northQuads = new ArrayList<>(rawNorth.size());
                for (BakedQuad q : rawNorth) {
                    northQuads.add(oak ? q : remapLadderQuad(q, plankSprite));
                }
            }
        }
        if (northQuads.size() > 2) {
            float minZ = Float.POSITIVE_INFINITY;
            float maxZ = Float.NEGATIVE_INFINITY;
            for (BakedQuad q : northQuads) {
                int[] verts = q.getVertices();
                for (int v = 0; v < 4; v++) {
                    float z = Float.intBitsToFloat(verts[v * 8 + 2]);
                    if (z < minZ) minZ = z;
                    if (z > maxZ) maxZ = z;
                }
            }
            float zShift = 0.5f - (minZ + maxZ) * 0.5f;
            List<BakedQuad> centered = new ArrayList<>(northQuads.size());
            for (BakedQuad q : northQuads) {
                int[] verts = q.getVertices().clone();
                for (int v = 0; v < 4; v++) {
                    float z = Float.intBitsToFloat(verts[v * 8 + 2]) + zShift;
                    verts[v * 8 + 2] = Float.floatToRawIntBits(z);
                }
                centered.add(new BakedQuad(verts, q.getTintIndex(), q.getDirection(), q.getSprite(), q.isShade()));
            }
            return centered;
        }
        TextureAtlasSprite sprite = plankSprite;
        if (sprite == null) {
            TextureAtlas atlas = getBlockAtlas();
            sprite = (atlas != null) ? atlas.getSprite(VANILLA_LADDER_SPRITE) : null;
            if (!isValidSprite(sprite)) sprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);
        }
        return buildLadder3DItemQuads(sprite);
    }

    private static BakedQuad remapLadderQuad(BakedQuad q, TextureAtlasSprite plankSprite) {
        TextureAtlasSprite oldSprite = q.getSprite();
        ResourceLocation oldName = oldSprite.contents().name();
        boolean isLadderWood = oldName.equals(VANILLA_LADDER_SPRITE)
                || oldName.equals(VANILLA_OAK_PLANKS_SPRITE)
                || oldName.getPath().contains("ladder");
        if (!isLadderWood) {
            return q;
        }
        int[] verts = q.getVertices().clone();
        float u0 = oldSprite.getU0(), uSpan = oldSprite.getU1() - u0;
        float v0 = oldSprite.getV0(), vSpan = oldSprite.getV1() - v0;
        float nu0 = plankSprite.getU0(), nuSpan = plankSprite.getU1() - nu0;
        float nv0 = plankSprite.getV0(), nvSpan = plankSprite.getV1() - nv0;
        for (int v = 0; v < 4; v++) {
            float u = Float.intBitsToFloat(verts[v * 8 + 4]);
            float vv = Float.intBitsToFloat(verts[v * 8 + 5]);
            float relU = (uSpan != 0f) ? Math.max(0f, Math.min(1f, (u - u0) / uSpan)) : 0f;
            float relV = (vSpan != 0f) ? Math.max(0f, Math.min(1f, (vv - v0) / vSpan)) : 0f;
            verts[v * 8 + 4] = Float.floatToRawIntBits(nu0 + relU * nuSpan);
            verts[v * 8 + 5] = Float.floatToRawIntBits(nv0 + relV * nvSpan);
        }
        return new BakedQuad(verts, -1, q.getDirection(), plankSprite, q.isShade());
    }

    private List<BakedQuad> buildLadder3DItemQuads(TextureAtlasSprite sprite) {
        List<BakedQuad> itemQuads = new ArrayList<>();
        float z0 = 7.5f, z1 = 8.5f;
        ModelState itemRot = BlockModelRotation.X0_Y0;

        Vector3f lrFrom = new Vector3f(2, 0, z0), lrTo = new Vector3f(4, 16, z1);
        itemQuads.add(bakeQuad(lrFrom, lrTo, new float[]{2, 0, 4, 16}, sprite, Direction.SOUTH, itemRot, -1));
        itemQuads.add(bakeQuad(lrFrom, lrTo, new float[]{14, 0, 12, 16}, sprite, Direction.NORTH, itemRot, -1));
        itemQuads.add(bakeQuad(lrFrom, lrTo, new float[]{2, 0, 4, 1}, sprite, Direction.UP, itemRot, -1));
        itemQuads.add(bakeQuad(lrFrom, lrTo, new float[]{2, 15, 4, 16}, sprite, Direction.DOWN, itemRot, -1));
        itemQuads.add(bakeQuad(lrFrom, lrTo, new float[]{2, 0, 3, 16}, sprite, Direction.WEST, itemRot, -1));

        float[][] lrGaps = {{0, 1, 15, 16}, {3, 5, 11, 13}, {7, 9, 7, 9}, {11, 13, 3, 5}, {15, 16, 0, 1}};
        for (float[] g : lrGaps) {
            itemQuads.add(bakeQuad(new Vector3f(2, g[0], z0), new Vector3f(4, g[1], z1), new float[]{3, g[2], 4, g[3]}, sprite, Direction.EAST, itemRot, -1));
        }

        Vector3f rrFrom = new Vector3f(12, 0, z0), rrTo = new Vector3f(14, 16, z1);
        itemQuads.add(bakeQuad(rrFrom, rrTo, new float[]{12, 0, 14, 16}, sprite, Direction.SOUTH, itemRot, -1));
        itemQuads.add(bakeQuad(rrFrom, rrTo, new float[]{4, 0, 2, 16}, sprite, Direction.NORTH, itemRot, -1));
        itemQuads.add(bakeQuad(rrFrom, rrTo, new float[]{12, 0, 14, 1}, sprite, Direction.UP, itemRot, -1));
        itemQuads.add(bakeQuad(rrFrom, rrTo, new float[]{12, 15, 14, 16}, sprite, Direction.DOWN, itemRot, -1));
        itemQuads.add(bakeQuad(rrFrom, rrTo, new float[]{13, 0, 14, 16}, sprite, Direction.EAST, itemRot, -1));

        for (float[] g : lrGaps) {
            itemQuads.add(bakeQuad(new Vector3f(12, g[0], z0), new Vector3f(14, g[1], z1), new float[]{12, g[2], 13, g[3]}, sprite, Direction.WEST, itemRot, -1));
        }

        int[][] rungs = {{13, 15, 1, 3}, {9, 11, 5, 7}, {5, 7, 9, 11}, {1, 3, 13, 15}};
        for (int[] r : rungs) {
            float y0 = r[0], y1 = r[1], v0 = r[2], v1 = r[3];
            Vector3f tLFrom = new Vector3f(1, y0, z0), tLTo = new Vector3f(2, y1, z1);
            itemQuads.add(bakeQuad(tLFrom, tLTo, new float[]{1, v0, 2, v1}, sprite, Direction.SOUTH, itemRot, -1));
            itemQuads.add(bakeQuad(tLFrom, tLTo, new float[]{15, v0, 14, v1}, sprite, Direction.NORTH, itemRot, -1));
            itemQuads.add(bakeQuad(tLFrom, tLTo, new float[]{1, v0, 2, v0 + 1}, sprite, Direction.UP, itemRot, -1));
            itemQuads.add(bakeQuad(tLFrom, tLTo, new float[]{1, v1 - 1, 2, v1}, sprite, Direction.DOWN, itemRot, -1));
            itemQuads.add(bakeQuad(tLFrom, tLTo, new float[]{1, v0, 2, v1}, sprite, Direction.WEST, itemRot, -1));

            Vector3f cFrom = new Vector3f(4, y0, z0), cTo = new Vector3f(12, y1, z1);
            itemQuads.add(bakeQuad(cFrom, cTo, new float[]{4, v0, 12, v1}, sprite, Direction.SOUTH, itemRot, -1));
            itemQuads.add(bakeQuad(cFrom, cTo, new float[]{12, v0, 4, v1}, sprite, Direction.NORTH, itemRot, -1));
            itemQuads.add(bakeQuad(cFrom, cTo, new float[]{4, v0, 12, v0 + 1}, sprite, Direction.UP, itemRot, -1));
            itemQuads.add(bakeQuad(cFrom, cTo, new float[]{4, v1 - 1, 12, v1}, sprite, Direction.DOWN, itemRot, -1));

            Vector3f tRFrom = new Vector3f(14, y0, z0), tRTo = new Vector3f(15, y1, z1);
            itemQuads.add(bakeQuad(tRFrom, tRTo, new float[]{14, v0, 15, v1}, sprite, Direction.SOUTH, itemRot, -1));
            itemQuads.add(bakeQuad(tRFrom, tRTo, new float[]{2, v0, 1, v1}, sprite, Direction.NORTH, itemRot, -1));
            itemQuads.add(bakeQuad(tRFrom, tRTo, new float[]{14, v0, 15, v0 + 1}, sprite, Direction.UP, itemRot, -1));
            itemQuads.add(bakeQuad(tRFrom, tRTo, new float[]{14, v1 - 1, 15, v1}, sprite, Direction.DOWN, itemRot, -1));
            itemQuads.add(bakeQuad(tRFrom, tRTo, new float[]{14, v0, 15, v1}, sprite, Direction.EAST, itemRot, -1));
        }

        return itemQuads;
    }

    private CachedModelData buildCubeModelData(ResourceLocation woodId) {
        if (DynamicWoodMod.isOak(woodId)) {
            return buildOakModelData();
        }

        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        List<BakedQuad> solidQuads = new ArrayList<>();
        List<BakedQuad> cutoutQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();
        float[] fullUvs = new float[]{0, 0, 16, 16};
        ModelState state = BlockModelRotation.X0_Y0;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite overlaySprite = resolveOverlaySprite(dir);
            if (overlaySprite == null) {
                BakedQuad q = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, plankSprite, dir, state, -1);
                solidQuads.add(q);
                allQuads.add(q);
            } else {
                BakedQuad baseQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, plankSprite, dir, state, -1);
                solidQuads.add(baseQ);
                allQuads.add(baseQ);

                BakedQuad overlayQ = bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, overlaySprite, dir, state, -1);
                cutoutQuads.add(overlayQ);
                allQuads.add(overlayQ);
            }
        }

        Mesh mesh = buildMeshLayered(solidQuads, cutoutQuads, true, null);
        return new CachedModelData(mesh, mesh, allQuads, plankSprite);
    }

    private CachedModelData buildOakModelData() {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite particleSprite = (furnitureType == FurnitureType.CRAFTING_TABLE)
                ? (atlas != null ? atlas.getSprite(ResourceLocation.withDefaultNamespace("block/crafting_table_front")) : null)
                : (atlas != null ? atlas.getSprite(ResourceLocation.withDefaultNamespace("block/bookshelf")) : null);
        if (!isValidSprite(particleSprite)) {
            particleSprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);
        }

        List<BakedQuad> solidQuads = new ArrayList<>();
        float[] fullUvs = new float[]{0, 0, 16, 16};
        ModelState state = BlockModelRotation.X0_Y0;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite faceSprite = resolveOakFaceSprite(dir);
            if (!isValidSprite(faceSprite)) faceSprite = particleSprite;
            solidQuads.add(bakeQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), fullUvs, faceSprite, dir, state, -1));
        }

        Mesh mesh = buildMesh(solidQuads, BlendMode.SOLID, true, null);
        return new CachedModelData(mesh, mesh, solidQuads, particleSprite);
    }

    private @Nullable TextureAtlasSprite resolveOakFaceSprite(Direction dir) {
        TextureAtlas atlas = getBlockAtlas();
        if (atlas == null) return null;
        if (furnitureType == FurnitureType.CRAFTING_TABLE) {
            return switch (dir) {
                case UP -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/crafting_table_top"), null);
                case NORTH, WEST -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/crafting_table_front"), null);
                case SOUTH, EAST -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/crafting_table_side"), null);
                case DOWN -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/oak_planks"), null);
            };
        } else {
            return switch (dir) {
                case NORTH, SOUTH, EAST, WEST -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/bookshelf"), null);
                case UP, DOWN -> resolveAtlasSprite(atlas, ResourceLocation.withDefaultNamespace("block/oak_planks"), null);
            };
        }
    }

    private @Nullable TextureAtlas getBlockAtlas() {
        try {
            return Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
        } catch (Exception ignored) {
            return null;
        }
    }

    private TextureAtlasSprite resolvePlankSprite(ResourceLocation woodId) {
        if (woodId == null) woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        TextureAtlas atlas = getBlockAtlas();

        if (atlas != null) {
            String path = woodId.getPath();
            if (!path.startsWith("block/")) path = "block/" + path;
            TextureAtlasSprite sprite = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(woodId.getNamespace(), path));
            if (isValidSprite(sprite)) return sprite;
        }

        try {
            Block block = BuiltInRegistries.BLOCK.getOptional(woodId).orElse(null);
            if (block == null || block == Blocks.AIR) {
                Item item = BuiltInRegistries.ITEM.getOptional(woodId).orElse(null);
                if (item instanceof BlockItem bi) block = bi.getBlock();
            }
            if (block != null && block != Blocks.AIR) {
                TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getBlockModelShaper().getParticleIcon(block.defaultBlockState());
                if (isValidSprite(sprite)) return sprite;
            }
        } catch (Exception ignored) {
        }

        if (atlas != null) {
            TextureAtlasSprite oak = atlas.getSprite(ResourceLocation.withDefaultNamespace("block/oak_planks"));
            if (isValidSprite(oak)) return oak;
        }
        return Minecraft.getInstance().getModelManager().getMissingModel().getParticleIcon();
    }

    private static boolean isValidSprite(@Nullable TextureAtlasSprite sprite) {
        return sprite != null && !sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    private @Nullable TextureAtlasSprite resolveOverlaySprite(Direction dir) {
        TextureAtlas atlas = getBlockAtlas();
        if (atlas == null) return null;
        if (furnitureType == FurnitureType.CRAFTING_TABLE) {
            return switch (dir) {
                case UP -> resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_top_overlay"), ResourceLocation.withDefaultNamespace("block/crafting_table_top"));
                case NORTH, WEST -> resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_front_overlay"), ResourceLocation.withDefaultNamespace("block/crafting_table_front"));
                case SOUTH, EAST -> resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_side_overlay"), ResourceLocation.withDefaultNamespace("block/crafting_table_side"));
                case DOWN -> null;
            };
        } else if (furnitureType == FurnitureType.BOOKSHELF) {
            return switch (dir) {
                case NORTH, SOUTH, EAST, WEST -> resolveAtlasSprite(atlas, ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/bookshelf_overlay"), ResourceLocation.withDefaultNamespace("block/bookshelf"));
                case UP, DOWN -> null;
            };
        }
        return null;
    }

    private @Nullable TextureAtlasSprite resolveAtlasSprite(TextureAtlas atlas, ResourceLocation id, @Nullable ResourceLocation fallbackId) {
        TextureAtlasSprite sprite = atlas.getSprite(id);
        if (isValidSprite(sprite)) return sprite;
        if (fallbackId != null) {
            sprite = atlas.getSprite(fallbackId);
            if (isValidSprite(sprite)) return sprite;
        }
        return null;
    }

    // --- BakedModel & FabricBakedModel ---

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
        ResourceLocation woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        if (level != null && pos != null) {
            Object renderData = level.getBlockEntityRenderData(pos);
            if (renderData instanceof ResourceLocation id) {
                woodId = id;
            } else {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof DynamicWoodHolder holder) {
                    woodId = holder.getWoodType();
                }
            }
        }

        if (pos != null && (woodId == null || woodId.equals(DynamicWoodBlockEntity.DEFAULT_WOOD))) {
            Minecraft client = Minecraft.getInstance();
            if (client != null && client.level != null) {
                BlockEntity be = client.level.getBlockEntity(pos);
                if (be instanceof DynamicWoodHolder holder) {
                    woodId = holder.getWoodType();
                }
            }
        }

        Direction facing = (blockFacing != null) ? blockFacing : Direction.NORTH;
        int variant = blockVariant;
        if (furnitureType == FurnitureType.LADDER && state != null && state.hasProperty(LadderBlock.FACING)) {
            facing = state.getValue(LadderBlock.FACING);
        } else if (furnitureType == FurnitureType.BEEHIVE && state != null) {
            if (state.hasProperty(BeehiveBlock.FACING)) facing = state.getValue(BeehiveBlock.FACING);
            if (state.hasProperty(BeehiveBlock.HONEY_LEVEL)) variant = state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS ? 1 : 0;
        } else if (furnitureType == FurnitureType.BARREL && state != null) {
            if (state.hasProperty(BarrelBlock.FACING)) facing = state.getValue(BarrelBlock.FACING);
            if (state.hasProperty(BarrelBlock.OPEN)) variant = state.getValue(BarrelBlock.OPEN) ? 1 : 0;
        } else if (furnitureType == FurnitureType.COMPOSTER && state != null) {
            if (state.hasProperty(ComposterBlock.LEVEL)) variant = state.getValue(ComposterBlock.LEVEL);
        } else if (furnitureType == FurnitureType.LECTERN && state != null) {
            if (state.hasProperty(LecternBlock.FACING)) facing = state.getValue(LecternBlock.FACING);
        }

        CachedModelData data = getOrBuildModelData(new ModelCacheKey(woodId, facing, variant));
        if (data.blockMesh() != null) {
            data.blockMesh().outputTo(context.getEmitter());
        }
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
        ResourceLocation woodId = stack.get(ModDataComponents.WOOD_TYPE);
        if (woodId == null) woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;

        boolean honey = false;
        if (furnitureType == FurnitureType.BEEHIVE) {
            BlockItemStateProperties stateProps = stack.get(DataComponents.BLOCK_STATE);
            if (stateProps != null) {
                Integer honeyVal = stateProps.get(BeehiveBlock.HONEY_LEVEL);
                if (honeyVal != null && honeyVal >= BeehiveBlock.MAX_HONEY_LEVELS) {
                    honey = true;
                }
            }
        }

        Direction itemFacing = (furnitureType == FurnitureType.BARREL) ? Direction.UP : Direction.NORTH;
        CachedModelData data = getOrBuildModelData(new ModelCacheKey(woodId, itemFacing, honey ? 1 : 0));
        if (data.itemMesh() != null) {
            data.itemMesh().outputTo(context.getEmitter());
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, RandomSource random) {
        if (direction != null) return List.of();
        Direction facing = (blockFacing != null) ? blockFacing : Direction.NORTH;
        return getOrBuildModelData(new ModelCacheKey(DynamicWoodBlockEntity.DEFAULT_WOOD, facing, blockVariant)).fallbackQuads();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return furnitureType != FurnitureType.LADDER;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        Direction facing = (blockFacing != null) ? blockFacing : Direction.NORTH;
        return getOrBuildModelData(new ModelCacheKey(DynamicWoodBlockEntity.DEFAULT_WOOD, facing, blockVariant)).particleSprite();
    }

    @Override
    public ItemTransforms getTransforms() {
        if (customTransforms != null) return customTransforms;
        return furnitureType == FurnitureType.LADDER ? LADDER_TRANSFORMS : CUBE_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
