package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import com.google.common.base.Suppliers;
import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModelPart;
import net.fabricmc.fabric.impl.client.renderer.VanillaBlockModelPartEncoder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class DynamicWoodModel implements BlockStateModel, FabricBlockStateModel, ItemModel {
    public enum FurnitureType {
        CRAFTING_TABLE,
        BOOKSHELF,
        LADDER,
        BEEHIVE,
        BARREL,
        COMPOSTER,
        LECTERN
    }

    public record ModelCacheKey(Identifier woodId, Direction facing, int variant) {
    }

    public record CachedModelData(
            @Nullable Mesh mesh,
            List<BakedQuad> itemQuads,
            BlockStateModelPart part,
            Material.Baked particleMaterial,
            Supplier<Vector3fc[]> extents
    ) {
    }

    private static final List<DynamicWoodModel> REGISTERED_MODELS = new CopyOnWriteArrayList<>();
    private static final float EPSILON = 0.008f;

    private static final ItemTransform DEFAULT_GUI_TRANSFORM = new ItemTransform(
            new Vector3f(30, 225, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(0.625f, 0.625f, 0.625f)
    );
    private static final ItemTransform DEFAULT_GROUND_TRANSFORM = new ItemTransform(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 3f / 16f, 0),
            new Vector3f(0.25f, 0.25f, 0.25f)
    );
    private static final ItemTransform DEFAULT_FIXED_TRANSFORM = new ItemTransform(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(0.5f, 0.5f, 0.5f)
    );
    private static final ItemTransform DEFAULT_THIRD_PERSON_TRANSFORM = new ItemTransform(
            new Vector3f(75, 45, 0),
            new Vector3f(0, 2.5f / 16f, 0),
            new Vector3f(0.375f, 0.375f, 0.375f)
    );
    private static final ItemTransform DEFAULT_FIRST_PERSON_TRANSFORM = new ItemTransform(
            new Vector3f(0, 45, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(0.4f, 0.4f, 0.4f)
    );

    private static final ItemTransform DEFAULT_LADDER_GUI_TRANSFORM = new ItemTransform(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(1.0f, 1.0f, 1.0f)
    );
    private static final ItemTransform DEFAULT_LADDER_GROUND_TRANSFORM = new ItemTransform(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 2f / 16f, 0),
            new Vector3f(0.5f, 0.5f, 0.5f)
    );
    private static final ItemTransform DEFAULT_LADDER_FIXED_TRANSFORM = new ItemTransform(
            new Vector3f(0, 180, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(1.0f, 1.0f, 1.0f)
    );
    private static final ItemTransform DEFAULT_LADDER_THIRD_PERSON_TRANSFORM = new ItemTransform(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 3f / 16f, 1f / 16f),
            new Vector3f(0.55f, 0.55f, 0.55f)
    );
    private static final ItemTransform DEFAULT_LADDER_FIRST_PERSON_TRANSFORM = new ItemTransform(
            new Vector3f(0, -90, 25),
            new Vector3f(1.13f / 16f, 3.2f / 16f, 1.13f / 16f),
            new Vector3f(0.68f, 0.68f, 0.68f)
    );

    private final FurnitureType furnitureType;
    private final @Nullable Direction blockFacing;
    private final int blockVariant;
    private final ConcurrentHashMap<ModelCacheKey, CachedModelData> cache = new ConcurrentHashMap<>();
    private @Nullable ModelRenderProperties itemRenderProperties;
    private @Nullable Matrix4fc itemTransformation;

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

    public void setItemPropertiesFrom(ItemModel model) {
        if (model instanceof CuboidItemModelWrapper) {
            try {
                Field f = CuboidItemModelWrapper.class.getDeclaredField("properties");
                f.setAccessible(true);
                this.itemRenderProperties = (ModelRenderProperties) f.get(model);
            } catch (Exception e) {
                DynamicWoodMod.LOGGER.debug("[DynamicWoodFurniture] Failed to extract item properties from model", e);
            }
            try {
                Field fTransform = CuboidItemModelWrapper.class.getDeclaredField("transformation");
                fTransform.setAccessible(true);
                this.itemTransformation = (Matrix4fc) fTransform.get(model);
            } catch (Exception e) {
                DynamicWoodMod.LOGGER.debug("[DynamicWoodFurniture] Failed to extract item transformation from model", e);
            }
        }
    }

    private boolean isOak(Identifier woodId) {
        if (woodId == null) {
            return true;
        }
        if (woodId.equals(DynamicWoodBlockEntity.DEFAULT_WOOD)) {
            return true;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        return woodId.getNamespace().equals("minecraft") && path.equals("oak_planks");
    }

    public CachedModelData getOrBuildModelData(ModelCacheKey key) {
        Identifier safeWoodId = (key.woodId() != null) ? key.woodId() : DynamicWoodBlockEntity.DEFAULT_WOOD;
        Direction safeFacing = (key.facing() != null) ? key.facing() : Direction.NORTH;
        ModelCacheKey safeKey = new ModelCacheKey(safeWoodId, safeFacing, key.variant());
        return cache.computeIfAbsent(safeKey, this::buildModelData);
    }

    private CachedModelData buildModelData(ModelCacheKey key) {
        if (furnitureType == FurnitureType.LADDER) {
            return buildLadderModelData(key.woodId(), key.facing());
        } else if (furnitureType == FurnitureType.BEEHIVE) {
            return buildBeehiveModelData(key.woodId(), key.facing(), key.variant() != 0);
        } else if (furnitureType == FurnitureType.BARREL) {
            return buildBarrelModelData(key.woodId(), key.facing(), key.variant() != 0);
        } else if (furnitureType == FurnitureType.COMPOSTER) {
            return buildComposterModelData(key.woodId(), key.variant());
        } else if (furnitureType == FurnitureType.LECTERN) {
            return buildLecternModelData(key.woodId(), key.facing());
        } else {
            return buildCubeModelData(key.woodId());
        }
    }

    private CachedModelData buildComposterModelData(Identifier woodId, int level) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        Material.Baked particleMat = new Material.Baked(plankSprite, false);

        TextureAtlasSprite sideSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_side_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/composter_side"))
                : null;
        TextureAtlasSprite topSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_top_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/composter_top"))
                : null;
        TextureAtlasSprite bottomSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/composter_bottom_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/composter_bottom"))
                : null;

        if (!isValidSprite(sideSprite)) sideSprite = plankSprite;
        if (!isValidSprite(topSprite)) topSprite = plankSprite;
        if (!isValidSprite(bottomSprite)) bottomSprite = plankSprite;

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            culledQuads.put(d, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) { return v; }
            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) { return m; }
        };

        ModelState modelState = BlockModelRotation.IDENTITY;
        BakedQuad.MaterialInfo sideMat = createMaterialInfo(sideSprite, ChunkSectionLayer.SOLID, 0);
        BakedQuad.MaterialInfo topMat = createMaterialInfo(topSprite, ChunkSectionLayer.SOLID, 0);
        BakedQuad.MaterialInfo bottomMat = createMaterialInfo(bottomSprite, ChunkSectionLayer.SOLID, 0);

        // Floor (0..16 x 0..2 x 0..16)
        Vector3f fFrom = new Vector3f(0, 0, 0), fTo = new Vector3f(16, 2, 16);
        BakedQuad floorUp = FaceBakery.bakeQuad(interner, fFrom, fTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, bottomMat, Direction.UP, modelState, null);
        unculledQuads.add(floorUp); allQuads.add(floorUp);
        BakedQuad floorDown = FaceBakery.bakeQuad(interner, fFrom, fTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, bottomMat, Direction.DOWN, modelState, null);
        culledQuads.get(Direction.DOWN).add(floorDown); allQuads.add(floorDown);

        // West wall (0..2 x 0..16 x 0..16)
        Vector3f wFrom = new Vector3f(0, 0, 0), wTo = new Vector3f(2, 16, 16);
        BakedQuad wUp = FaceBakery.bakeQuad(interner, wFrom, wTo, new CuboidFace.UVs(0, 0, 2, 16), Quadrant.R0, topMat, Direction.UP, modelState, null);
        culledQuads.get(Direction.UP).add(wUp); allQuads.add(wUp);
        BakedQuad wNorth = FaceBakery.bakeQuad(interner, wFrom, wTo, new CuboidFace.UVs(14, 0, 16, 16), Quadrant.R0, sideMat, Direction.NORTH, modelState, null);
        culledQuads.get(Direction.NORTH).add(wNorth); allQuads.add(wNorth);
        BakedQuad wSouth = FaceBakery.bakeQuad(interner, wFrom, wTo, new CuboidFace.UVs(0, 0, 2, 16), Quadrant.R0, sideMat, Direction.SOUTH, modelState, null);
        culledQuads.get(Direction.SOUTH).add(wSouth); allQuads.add(wSouth);
        BakedQuad wWest = FaceBakery.bakeQuad(interner, wFrom, wTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, sideMat, Direction.WEST, modelState, null);
        culledQuads.get(Direction.WEST).add(wWest); allQuads.add(wWest);
        BakedQuad wEast = FaceBakery.bakeQuad(interner, wFrom, wTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, sideMat, Direction.EAST, modelState, null);
        unculledQuads.add(wEast); allQuads.add(wEast);

        // East wall (14..16 x 0..16 x 0..16)
        Vector3f eFrom = new Vector3f(14, 0, 0), eTo = new Vector3f(16, 16, 16);
        BakedQuad eUp = FaceBakery.bakeQuad(interner, eFrom, eTo, new CuboidFace.UVs(14, 0, 16, 16), Quadrant.R0, topMat, Direction.UP, modelState, null);
        culledQuads.get(Direction.UP).add(eUp); allQuads.add(eUp);
        BakedQuad eNorth = FaceBakery.bakeQuad(interner, eFrom, eTo, new CuboidFace.UVs(0, 0, 2, 16), Quadrant.R0, sideMat, Direction.NORTH, modelState, null);
        culledQuads.get(Direction.NORTH).add(eNorth); allQuads.add(eNorth);
        BakedQuad eSouth = FaceBakery.bakeQuad(interner, eFrom, eTo, new CuboidFace.UVs(14, 0, 16, 16), Quadrant.R0, sideMat, Direction.SOUTH, modelState, null);
        culledQuads.get(Direction.SOUTH).add(eSouth); allQuads.add(eSouth);
        BakedQuad eWest = FaceBakery.bakeQuad(interner, eFrom, eTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, sideMat, Direction.WEST, modelState, null);
        unculledQuads.add(eWest); allQuads.add(eWest);
        BakedQuad eEast = FaceBakery.bakeQuad(interner, eFrom, eTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, sideMat, Direction.EAST, modelState, null);
        culledQuads.get(Direction.EAST).add(eEast); allQuads.add(eEast);

        // North wall (2..14 x 0..16 x 0..2)
        Vector3f nFrom = new Vector3f(2, 0, 0), nTo = new Vector3f(14, 16, 2);
        BakedQuad nUp = FaceBakery.bakeQuad(interner, nFrom, nTo, new CuboidFace.UVs(2, 0, 14, 2), Quadrant.R0, topMat, Direction.UP, modelState, null);
        culledQuads.get(Direction.UP).add(nUp); allQuads.add(nUp);
        BakedQuad nNorth = FaceBakery.bakeQuad(interner, nFrom, nTo, new CuboidFace.UVs(2, 0, 14, 16), Quadrant.R0, sideMat, Direction.NORTH, modelState, null);
        culledQuads.get(Direction.NORTH).add(nNorth); allQuads.add(nNorth);
        BakedQuad nSouth = FaceBakery.bakeQuad(interner, nFrom, nTo, new CuboidFace.UVs(2, 0, 14, 16), Quadrant.R0, sideMat, Direction.SOUTH, modelState, null);
        unculledQuads.add(nSouth); allQuads.add(nSouth);

        // South wall (2..14 x 0..16 x 14..16)
        Vector3f sFrom = new Vector3f(2, 0, 14), sTo = new Vector3f(14, 16, 16);
        BakedQuad sUp = FaceBakery.bakeQuad(interner, sFrom, sTo, new CuboidFace.UVs(2, 14, 14, 16), Quadrant.R0, topMat, Direction.UP, modelState, null);
        culledQuads.get(Direction.UP).add(sUp); allQuads.add(sUp);
        BakedQuad sNorth = FaceBakery.bakeQuad(interner, sFrom, sTo, new CuboidFace.UVs(2, 0, 14, 16), Quadrant.R0, sideMat, Direction.NORTH, modelState, null);
        unculledQuads.add(sNorth); allQuads.add(sNorth);
        BakedQuad sSouth = FaceBakery.bakeQuad(interner, sFrom, sTo, new CuboidFace.UVs(2, 0, 14, 16), Quadrant.R0, sideMat, Direction.SOUTH, modelState, null);
        culledQuads.get(Direction.SOUTH).add(sSouth); allQuads.add(sSouth);

        // Compost contents layer (levels 1..8) - untinted
        if (level > 0 && atlas != null) {
            TextureAtlasSprite contentSprite = resolveAtlasSprite(atlas,
                    Identifier.fromNamespaceAndPath("minecraft", level >= ComposterBlock.READY ? "block/composter_ready" : "block/composter_compost"),
                    null);
            if (isValidSprite(contentSprite)) {
                float topY = (level >= ComposterBlock.READY) ? 15.0f : (1.0f + Math.min(level, 7) * 2.0f);
                BakedQuad.MaterialInfo contentMat = createMaterialInfo(contentSprite, ChunkSectionLayer.SOLID, -1);
                BakedQuad contentQuad = FaceBakery.bakeQuad(interner, new Vector3f(2, 0, 2), new Vector3f(14, topY, 14), new CuboidFace.UVs(2, 2, 14, 14), Quadrant.R0, contentMat, Direction.UP, modelState, null);
                unculledQuads.add(contentQuad); allQuads.add(contentQuad);
            }
        }

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(null, allQuads, part, particleMat, extents);
    }

    private CachedModelData buildLecternModelData(Identifier woodId, Direction facing) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        Material.Baked particleMat = new Material.Baked(plankSprite, false);

        TextureAtlasSprite baseSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_base_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/lectern_base"))
                : null;
        TextureAtlasSprite frontSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_front_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/lectern_front"))
                : null;
        TextureAtlasSprite sidesSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_sides_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/lectern_sides"))
                : null;
        TextureAtlasSprite topSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/lectern_top_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/lectern_top"))
                : null;

        if (!isValidSprite(baseSprite)) baseSprite = plankSprite;
        if (!isValidSprite(frontSprite)) frontSprite = plankSprite;
        if (!isValidSprite(sidesSprite)) sidesSprite = plankSprite;
        if (!isValidSprite(topSprite)) topSprite = plankSprite;

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            culledQuads.put(d, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) { return v; }
            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) { return m; }
        };

        ModelState modelState = getLadderRotation(facing);
        BakedQuad.MaterialInfo bottomMat = createMaterialInfo(plankSprite, ChunkSectionLayer.SOLID, -1);
        BakedQuad.MaterialInfo baseMat = createMaterialInfo(baseSprite, ChunkSectionLayer.SOLID, 0);
        BakedQuad.MaterialInfo frontMat = createMaterialInfo(frontSprite, ChunkSectionLayer.SOLID, 0);
        BakedQuad.MaterialInfo sidesMat = createMaterialInfo(sidesSprite, ChunkSectionLayer.SOLID, 0);
        BakedQuad.MaterialInfo topMat = createMaterialInfo(topSprite, ChunkSectionLayer.SOLID, 0);

        // 1. Base (0,0,0 -> 16,2,16)
        Vector3f bFrom = new Vector3f(0, 0, 0), bTo = new Vector3f(16, 2, 16);
        BakedQuad bNorth = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 14, 16, 16), Quadrant.R0, baseMat, Direction.NORTH, modelState, null);
        BakedQuad bEast  = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 6, 16, 8), Quadrant.R0, baseMat, Direction.EAST, modelState, null);
        BakedQuad bSouth = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 6, 16, 8), Quadrant.R0, baseMat, Direction.SOUTH, modelState, null);
        BakedQuad bWest  = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 6, 16, 8), Quadrant.R0, baseMat, Direction.WEST, modelState, null);
        BakedQuad bUp    = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R180, baseMat, Direction.UP, modelState, null);
        BakedQuad bDown  = FaceBakery.bakeQuad(interner, bFrom, bTo, new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, bottomMat, Direction.DOWN, modelState, null);
        culledQuads.get(bNorth.direction()).add(bNorth); allQuads.add(bNorth);
        culledQuads.get(bEast.direction()).add(bEast);   allQuads.add(bEast);
        culledQuads.get(bSouth.direction()).add(bSouth); allQuads.add(bSouth);
        culledQuads.get(bWest.direction()).add(bWest);   allQuads.add(bWest);
        unculledQuads.add(bUp);                          allQuads.add(bUp);
        culledQuads.get(Direction.DOWN).add(bDown);      allQuads.add(bDown);

        // 2. Center Post (4,2,4 -> 12,15,12)
        Vector3f pFrom = new Vector3f(4, 2, 4), pTo = new Vector3f(12, 15, 12);
        BakedQuad pNorth = FaceBakery.bakeQuad(interner, pFrom, pTo, new CuboidFace.UVs(0, 0, 8, 13), Quadrant.R0, frontMat, Direction.NORTH, modelState, null);
        BakedQuad pEast  = FaceBakery.bakeQuad(interner, pFrom, pTo, new CuboidFace.UVs(2, 16, 15, 8), Quadrant.R90, sidesMat, Direction.EAST, modelState, null);
        BakedQuad pSouth = FaceBakery.bakeQuad(interner, pFrom, pTo, new CuboidFace.UVs(8, 3, 16, 16), Quadrant.R0, frontMat, Direction.SOUTH, modelState, null);
        BakedQuad pWest  = FaceBakery.bakeQuad(interner, pFrom, pTo, new CuboidFace.UVs(2, 8, 15, 16), Quadrant.R90, sidesMat, Direction.WEST, modelState, null);
        unculledQuads.add(pNorth); allQuads.add(pNorth);
        unculledQuads.add(pEast);  allQuads.add(pEast);
        unculledQuads.add(pSouth); allQuads.add(pSouth);
        unculledQuads.add(pWest);  allQuads.add(pWest);

        // 3. Tilted Lectern Top (0.0125,12,3 -> 15.9875,16,16, -22.5 deg around X at (0.5,0.5,0.5))
        Vector3f tFrom = new Vector3f(0.0125f, 12, 3), tTo = new Vector3f(15.9875f, 16, 16);
        CuboidRotation topRot = new CuboidRotation(
                new Vector3f(0.5f, 0.5f, 0.5f),
                new CuboidRotation.SingleAxisRotation(Direction.Axis.X, -22.5f),
                false
        );
        BakedQuad tNorth = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 0, 16, 4), Quadrant.R0, sidesMat, Direction.NORTH, modelState, topRot);
        BakedQuad tEast  = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 4, 13, 8), Quadrant.R0, sidesMat, Direction.EAST, modelState, topRot);
        BakedQuad tSouth = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 4, 16, 8), Quadrant.R0, sidesMat, Direction.SOUTH, modelState, topRot);
        BakedQuad tWest  = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 4, 13, 8), Quadrant.R0, sidesMat, Direction.WEST, modelState, topRot);
        BakedQuad tUp    = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 1, 16, 14), Quadrant.R180, topMat, Direction.UP, modelState, topRot);
        BakedQuad tDown  = FaceBakery.bakeQuad(interner, tFrom, tTo, new CuboidFace.UVs(0, 0, 16, 13), Quadrant.R0, bottomMat, Direction.DOWN, modelState, topRot);
        unculledQuads.add(tNorth); allQuads.add(tNorth);
        unculledQuads.add(tEast);  allQuads.add(tEast);
        unculledQuads.add(tSouth); allQuads.add(tSouth);
        unculledQuads.add(tWest);  allQuads.add(tWest);
        unculledQuads.add(tUp);    allQuads.add(tUp);
        unculledQuads.add(tDown);  allQuads.add(tDown);

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(null, allQuads, part, particleMat, extents);
    }

    private CachedModelData buildBarrelModelData(Identifier woodId, Direction facing, boolean open) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        Material.Baked particleMat = new Material.Baked(plankSprite, false);

        TextureAtlasSprite sideBase = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_side_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/barrel_side"))
                : null;
        TextureAtlasSprite sideOverlay = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_side_overlay"),
                        null)
                : null;
        TextureAtlasSprite bottomBase = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/barrel_bottom_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/barrel_bottom"))
                : null;
        TextureAtlasSprite topBase = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, open ? "block/barrel_top_open_base" : "block/barrel_top_base"),
                        Identifier.fromNamespaceAndPath("minecraft", open ? "block/barrel_top_open" : "block/barrel_top"))
                : null;
        TextureAtlasSprite topOverlay = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, open ? "block/barrel_top_open_overlay" : "block/barrel_top_overlay"),
                        null)
                : null;

        if (!isValidSprite(sideBase)) sideBase = plankSprite;
        if (!isValidSprite(bottomBase)) bottomBase = plankSprite;
        if (!isValidSprite(topBase)) topBase = plankSprite;

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            culledQuads.put(d, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) {
                return v;
            }

            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) {
                return m;
            }
        };

        CuboidFace.UVs fullUvs = new CuboidFace.UVs(0, 0, 16, 16);
        ModelState modelState = BlockModelRotation.IDENTITY;
        Direction safeFacing = (facing != null) ? facing : Direction.UP;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite baseSprite;
            TextureAtlasSprite overlaySprite = null;
            Quadrant rot = Quadrant.R0;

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

            Vector3f from = new Vector3f(0, 0, 0);
            Vector3f to = new Vector3f(16, 16, 16);

            BakedQuad.MaterialInfo baseMatInfo = createMaterialInfo(baseSprite, ChunkSectionLayer.SOLID, 0);
            BakedQuad baseQuad = FaceBakery.bakeQuad(interner, from, to, fullUvs, rot, baseMatInfo, dir, modelState, null);
            culledQuads.get(dir).add(baseQuad);
            allQuads.add(baseQuad);

            if (isValidSprite(overlaySprite)) {
                BakedQuad.MaterialInfo overlayMatInfo = createMaterialInfo(overlaySprite, ChunkSectionLayer.CUTOUT, -1);
                BakedQuad overlayQuad = FaceBakery.bakeQuad(interner, from, to, fullUvs, rot, overlayMatInfo, dir, modelState, null);
                culledQuads.get(dir).add(overlayQuad);
                allQuads.add(overlayQuad);
            }
        }

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(null, allQuads, part, particleMat, extents);
    }

    private static Quadrant getBarrelSideRotation(Direction facing, Direction face) {
        return switch (facing) {
            case UP -> Quadrant.R0;
            case DOWN -> Quadrant.R180;
            case NORTH -> switch (face) {
                case EAST -> Quadrant.R270;
                case WEST -> Quadrant.R90;
                default -> Quadrant.R0;
            };
            case SOUTH -> switch (face) {
                case EAST -> Quadrant.R90;
                case WEST -> Quadrant.R270;
                default -> Quadrant.R180;
            };
            case EAST -> switch (face) {
                case NORTH -> Quadrant.R90;
                case SOUTH -> Quadrant.R270;
                case UP -> Quadrant.R90;
                case DOWN -> Quadrant.R270;
                default -> Quadrant.R0;
            };
            case WEST -> switch (face) {
                case NORTH -> Quadrant.R270;
                case SOUTH -> Quadrant.R90;
                case UP -> Quadrant.R270;
                case DOWN -> Quadrant.R90;
                default -> Quadrant.R0;
            };
        };
    }

    private CachedModelData buildBeehiveModelData(Identifier woodId, Direction facing, boolean honey) {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        Material.Baked particleMat = new Material.Baked(plankSprite, false);

        TextureAtlasSprite endSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_end_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/beehive_end"))
                : null;
        TextureAtlasSprite sideSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_side_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/beehive_side"))
                : null;
        TextureAtlasSprite frontSprite = (atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_front_base"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/beehive_front"))
                : null;
        TextureAtlasSprite honeyOverlaySprite = (honey && atlas != null)
                ? resolveAtlasSprite(atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/beehive_front_honey_overlay"),
                        null)
                : null;

        if (!isValidSprite(endSprite)) endSprite = plankSprite;
        if (!isValidSprite(sideSprite)) sideSprite = plankSprite;
        if (!isValidSprite(frontSprite)) frontSprite = plankSprite;

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            culledQuads.put(dir, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) {
                return v;
            }

            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) {
                return m;
            }
        };

        CuboidFace.UVs fullUvs = new CuboidFace.UVs(0, 0, 16, 16);
        Quadrant rot = Quadrant.R0;
        ModelState modelState = BlockModelRotation.IDENTITY;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite baseSprite;
            if (dir == Direction.UP || dir == Direction.DOWN) {
                baseSprite = endSprite;
            } else if (dir == facing) {
                baseSprite = frontSprite;
            } else {
                baseSprite = sideSprite;
            }

            boolean hasHoneyOverlay = honey && dir == facing && isValidSprite(honeyOverlaySprite);
            if (!hasHoneyOverlay) {
                Vector3f from = new Vector3f(0, 0, 0);
                Vector3f to = new Vector3f(16, 16, 16);

                BakedQuad.MaterialInfo matInfo = createMaterialInfo(baseSprite, ChunkSectionLayer.SOLID, 0);

                BakedQuad quad = FaceBakery.bakeQuad(interner, from, to, fullUvs, rot, matInfo, dir, modelState, null);
                culledQuads.get(dir).add(quad);
                allQuads.add(quad);
            } else {
                // Layer 1: Tinted beehive front base (full 0..16 cube, no EPSILON X-ray gap)
                Vector3f baseFrom = new Vector3f(0, 0, 0);
                Vector3f baseTo = new Vector3f(16, 16, 16);
                BakedQuad.MaterialInfo baseMatInfo = createMaterialInfo(baseSprite, ChunkSectionLayer.SOLID, 0);
                BakedQuad baseQuad = FaceBakery.bakeQuad(interner, baseFrom, baseTo, fullUvs, rot, baseMatInfo, dir, modelState, null);
                culledQuads.get(dir).add(baseQuad);
                allQuads.add(baseQuad);

                // Layer 2: Untinted golden honey overlay
                Vector3f overlayFrom = new Vector3f(0, 0, 0);
                Vector3f overlayTo = new Vector3f(16, 16, 16);
                BakedQuad.MaterialInfo overlayMatInfo = createMaterialInfo(honeyOverlaySprite, ChunkSectionLayer.CUTOUT, -1);
                BakedQuad overlayQuad = FaceBakery.bakeQuad(interner, overlayFrom, overlayTo, fullUvs, rot, overlayMatInfo, dir, modelState, null);
                culledQuads.get(dir).add(overlayQuad);
                allQuads.add(overlayQuad);
            }
        }

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);

        int tintArgb = WoodColorResolver.getTintArgb(woodId);
        Mesh mesh = null;
        try {
            Renderer renderer = Renderer.get();
            if (renderer != null) {
                MutableMesh mutableMesh = renderer.mutableMesh();
                QuadEmitter emitter = mutableMesh.emitter();
                for (BakedQuad q : allQuads) {
                    emitter.fromBakedQuad(q);
                    emitter.cullFace(q.direction());
                    if (q.materialInfo().tintIndex() == 0) {
                        emitter.color(tintArgb, tintArgb, tintArgb, tintArgb);
                        emitter.tintIndex(-1);
                    }
                    emitter.emit();
                }
                mesh = mutableMesh.immutableCopy();
            }
        } catch (Exception ignored) {
        }

        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(mesh, allQuads, part, particleMat, extents);
    }

    private ModelState getLadderRotation(Direction facing) {
        if (facing == null) {
            return BlockModelRotation.IDENTITY;
        }
        return switch (facing) {
            case EAST -> BlockModelRotation.get(OctahedralGroup.BLOCK_ROT_Y_90);
            case SOUTH -> BlockModelRotation.get(OctahedralGroup.BLOCK_ROT_Y_180);
            case WEST -> BlockModelRotation.get(OctahedralGroup.BLOCK_ROT_Y_270);
            default -> BlockModelRotation.IDENTITY;
        };
    }

    private static BakedQuad.MaterialInfo createMaterialInfo(TextureAtlasSprite sprite, ChunkSectionLayer layer) {
        return createMaterialInfo(sprite, layer, -1);
    }

    private static BakedQuad.MaterialInfo createMaterialInfo(TextureAtlasSprite sprite, ChunkSectionLayer layer, int tintIndex) {
        return new BakedQuad.MaterialInfo(
                sprite,
                layer,
                Sheets.cutoutBlockItemSheet(),
                Sheets.cutoutBlockItemGlintSheet(),
                Sheets.cutoutBlockItemGlintSpecialSheet(),
                tintIndex,
                null,
                0
        );
    }

    private static final Identifier VANILLA_LADDER_SPRITE = Identifier.fromNamespaceAndPath("minecraft", "block/ladder");
    private static final Identifier VANILLA_OAK_PLANKS_SPRITE = Identifier.fromNamespaceAndPath("minecraft", "block/oak_planks");

    private CachedModelData buildLadderModelData(Identifier woodId, Direction facing) {
        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) {
                return v;
            }

            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) {
                return m;
            }
        };

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            culledQuads.put(dir, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        boolean oak = isOak(woodId);
        TextureAtlasSprite plankSprite = oak ? null : resolvePlankSprite(woodId);

        List<BlockStateModelPart> vanillaParts = collectVanillaLadderParts(facing);
        int vanillaQuadCount = 0;
        for (BlockStateModelPart vp : vanillaParts) {
            vanillaQuadCount += vp.getQuads(null).size();
            for (Direction dir : Direction.values()) {
                vanillaQuadCount += vp.getQuads(dir).size();
            }
        }
        // Only adapt non-oak ladders when a resource pack provides 3D geometry (> 2 quads);
        // vanilla's 2-quad flat plane relies on alpha cutouts, so non-oak falls back to our rail+rung model.
        if (vanillaQuadCount > 0 && (oak || vanillaQuadCount > 2)) {
            Material.Baked particleMat = oak
                    ? Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                            .get(Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing)).particleMaterial()
                    : new Material.Baked(plankSprite, false);

            for (BlockStateModelPart vp : vanillaParts) {
                for (Direction dir : Direction.values()) {
                    for (BakedQuad q : vp.getQuads(dir)) {
                        BakedQuad out = oak ? q : remapLadderQuad(q, plankSprite);
                        culledQuads.get(dir).add(out);
                        allQuads.add(out);
                    }
                }
                for (BakedQuad q : vp.getQuads(null)) {
                    BakedQuad out = oak ? q : remapLadderQuad(q, plankSprite);
                    unculledQuads.add(out);
                    allQuads.add(out);
                }
            }

            if (!allQuads.isEmpty()) {
                List<BakedQuad> itemQuads = buildAdaptedLadderItemQuads(facing, allQuads, oak, plankSprite, interner);
                BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
                Mesh mesh = buildMesh(allQuads);
                Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(itemQuads));
                return new CachedModelData(mesh, itemQuads, part, particleMat, extents);
            }
        }

        // Fallback if ModelManager has not baked vanilla ladder yet
        ModelState modelState = getLadderRotation(facing);
        if (oak) {
            TextureAtlas atlas = getBlockAtlas();
            TextureAtlasSprite ladderSprite = (atlas != null)
                    ? atlas.getSprite(VANILLA_LADDER_SPRITE)
                    : null;
            if (!isValidSprite(ladderSprite)) {
                ladderSprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);
            }
            Material.Baked particleMat = new Material.Baked(ladderSprite, false);
            BakedQuad.MaterialInfo matInfo = createMaterialInfo(ladderSprite, ChunkSectionLayer.CUTOUT);

            Vector3f from = new Vector3f(0, 0, 15.2f);
            Vector3f to = new Vector3f(16, 16, 15.2f);
            CuboidFace.UVs northUvs = new CuboidFace.UVs(0, 0, 16, 16);
            CuboidFace.UVs southUvs = new CuboidFace.UVs(16, 0, 0, 16);

            BakedQuad northQuad = FaceBakery.bakeQuad(interner, from, to, northUvs, Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
            BakedQuad southQuad = FaceBakery.bakeQuad(interner, from, to, southUvs, Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);

            unculledQuads.add(northQuad);
            unculledQuads.add(southQuad);
            allQuads.add(northQuad);
            allQuads.add(southQuad);

            List<BakedQuad> itemQuads = buildLadder3DItemQuads(interner, matInfo);
            BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
            Mesh mesh = buildMesh(allQuads);
            Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(itemQuads));
            return new CachedModelData(mesh, itemQuads, part, particleMat, extents);
        }

        Material.Baked particleMat = new Material.Baked(plankSprite, false);
        BakedQuad.MaterialInfo matInfo = createMaterialInfo(plankSprite, ChunkSectionLayer.CUTOUT);

        // 1. Left Vertical Rail (x in [2, 4], y in [0, 16])
        Vector3f railLeftFrom = new Vector3f(2, 0, 15.2f);
        Vector3f railLeftTo = new Vector3f(4, 16, 15.2f);
        CuboidFace.UVs railLeftNorth = new CuboidFace.UVs(2, 0, 4, 16);
        CuboidFace.UVs railLeftSouth = new CuboidFace.UVs(14, 0, 12, 16);
        BakedQuad rln = FaceBakery.bakeQuad(interner, railLeftFrom, railLeftTo, railLeftNorth, Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
        BakedQuad rls = FaceBakery.bakeQuad(interner, railLeftFrom, railLeftTo, railLeftSouth, Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);
        unculledQuads.add(rln);
        unculledQuads.add(rls);
        allQuads.add(rln);
        allQuads.add(rls);

        // 2. Right Vertical Rail (x in [12, 14], y in [0, 16])
        Vector3f railRightFrom = new Vector3f(12, 0, 15.2f);
        Vector3f railRightTo = new Vector3f(14, 16, 15.2f);
        CuboidFace.UVs railRightNorth = new CuboidFace.UVs(12, 0, 14, 16);
        CuboidFace.UVs railRightSouth = new CuboidFace.UVs(4, 0, 2, 16);
        BakedQuad rrn = FaceBakery.bakeQuad(interner, railRightFrom, railRightTo, railRightNorth, Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
        BakedQuad rrs = FaceBakery.bakeQuad(interner, railRightFrom, railRightTo, railRightSouth, Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);
        unculledQuads.add(rrn);
        unculledQuads.add(rrs);
        allQuads.add(rrn);
        allQuads.add(rrs);

        // 3. Four Horizontal Rungs: perfectly partitioned to avoid polygon overlaps & z-fighting
        int[][] rungs = {
                {13, 15, 1, 3},   // Rung 0: y in [13, 15], v in [1, 3]
                {9, 11, 5, 7},    // Rung 1: y in [9, 11], v in [5, 7]
                {5, 7, 9, 11},    // Rung 2: y in [5, 7], v in [9, 11]
                {1, 3, 13, 15}    // Rung 3: y in [1, 3], v in [13, 15]
        };

        for (int[] r : rungs) {
            float y0 = r[0];
            float y1 = r[1];
            float v0 = r[2];
            float v1 = r[3];

            // 3a. Left outer tab (x in [1, 2])
            Vector3f tabLFrom = new Vector3f(1, y0, 15.2f);
            Vector3f tabLTo = new Vector3f(2, y1, 15.2f);
            BakedQuad tln = FaceBakery.bakeQuad(interner, tabLFrom, tabLTo, new CuboidFace.UVs(1, v0, 2, v1), Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
            BakedQuad tls = FaceBakery.bakeQuad(interner, tabLFrom, tabLTo, new CuboidFace.UVs(15, v0, 14, v1), Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);
            unculledQuads.add(tln);
            unculledQuads.add(tls);
            allQuads.add(tln);
            allQuads.add(tls);

            // 3b. Center rung bar (x in [4, 12])
            Vector3f barFrom = new Vector3f(4, y0, 15.2f);
            Vector3f barTo = new Vector3f(12, y1, 15.2f);
            BakedQuad bn = FaceBakery.bakeQuad(interner, barFrom, barTo, new CuboidFace.UVs(4, v0, 12, v1), Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
            BakedQuad bs = FaceBakery.bakeQuad(interner, barFrom, barTo, new CuboidFace.UVs(12, v0, 4, v1), Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);
            unculledQuads.add(bn);
            unculledQuads.add(bs);
            allQuads.add(bn);
            allQuads.add(bs);

            // 3c. Right outer tab (x in [14, 15])
            Vector3f tabRFrom = new Vector3f(14, y0, 15.2f);
            Vector3f tabRTo = new Vector3f(15, y1, 15.2f);
            BakedQuad trn = FaceBakery.bakeQuad(interner, tabRFrom, tabRTo, new CuboidFace.UVs(14, v0, 15, v1), Quadrant.R0, matInfo, Direction.NORTH, modelState, null);
            BakedQuad trs = FaceBakery.bakeQuad(interner, tabRFrom, tabRTo, new CuboidFace.UVs(2, v0, 1, v1), Quadrant.R0, matInfo, Direction.SOUTH, modelState, null);
            unculledQuads.add(trn);
            unculledQuads.add(trs);
            allQuads.add(trn);
            allQuads.add(trs);
        }

        List<BakedQuad> itemQuads = buildLadder3DItemQuads(interner, matInfo);
        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);
        Mesh mesh = buildMesh(allQuads);
        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(itemQuads));
        return new CachedModelData(mesh, itemQuads, part, particleMat, extents);
    }

    private List<BlockStateModelPart> collectVanillaLadderParts(Direction facing) {
        try {
            BlockStateModel vanillaModel = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                    .get(Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
            if (vanillaModel != null && !(vanillaModel instanceof DynamicWoodModel)) {
                List<BlockStateModelPart> parts = new ArrayList<>();
                vanillaModel.collectParts(RandomSource.create(42L), parts);
                return parts;
            }
        } catch (Exception ignored) {
        }
        return List.of();
    }

    private List<BakedQuad> buildAdaptedLadderItemQuads(
            Direction currentFacing,
            List<BakedQuad> currentAllQuads,
            boolean oak,
            @Nullable TextureAtlasSprite plankSprite,
            ModelBaker.Interner interner
    ) {
        List<BakedQuad> northQuads = currentAllQuads;
        if (currentFacing != Direction.NORTH) {
            List<BlockStateModelPart> northParts = collectVanillaLadderParts(Direction.NORTH);
            if (!northParts.isEmpty()) {
                northQuads = new ArrayList<>();
                for (BlockStateModelPart vp : northParts) {
                    for (Direction dir : Direction.values()) {
                        for (BakedQuad q : vp.getQuads(dir)) {
                            northQuads.add(oak ? q : remapLadderQuad(q, plankSprite));
                        }
                    }
                    for (BakedQuad q : vp.getQuads(null)) {
                        northQuads.add(oak ? q : remapLadderQuad(q, plankSprite));
                    }
                }
            }
        }

        // If the resource pack provides a 3D ladder model (> 2 quads), center it at Z = 0.5 for item rendering
        if (northQuads.size() > 2) {
            float minZ = Float.POSITIVE_INFINITY;
            float maxZ = Float.NEGATIVE_INFINITY;
            for (BakedQuad q : northQuads) {
                for (int i = 0; i < 4; i++) {
                    float z = q.position(i).z();
                    if (z < minZ) minZ = z;
                    if (z > maxZ) maxZ = z;
                }
            }
            float zShift = 0.5f - (minZ + maxZ) * 0.5f;
            List<BakedQuad> centered = new ArrayList<>(northQuads.size());
            for (BakedQuad q : northQuads) {
                centered.add(new BakedQuad(
                        new Vector3f(q.position0().x(), q.position0().y(), q.position0().z() + zShift),
                        new Vector3f(q.position1().x(), q.position1().y(), q.position1().z() + zShift),
                        new Vector3f(q.position2().x(), q.position2().y(), q.position2().z() + zShift),
                        new Vector3f(q.position3().x(), q.position3().y(), q.position3().z() + zShift),
                        q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(),
                        q.direction(), q.materialInfo()
                ));
            }
            return centered;
        }

        TextureAtlasSprite sprite = plankSprite;
        if (sprite == null) {
            TextureAtlas atlas = getBlockAtlas();
            sprite = (atlas != null) ? atlas.getSprite(VANILLA_LADDER_SPRITE) : null;
            if (!isValidSprite(sprite)) sprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);
        }
        return buildLadder3DItemQuads(interner, createMaterialInfo(sprite, ChunkSectionLayer.CUTOUT));
    }

    private BakedQuad remapLadderQuad(BakedQuad q, TextureAtlasSprite plankSprite) {
        TextureAtlasSprite oldSprite = q.materialInfo().sprite();
        Identifier oldName = oldSprite.contents().name();
        boolean isLadderWood = oldName.equals(VANILLA_LADDER_SPRITE)
                || oldName.equals(VANILLA_OAK_PLANKS_SPRITE)
                || oldName.getPath().contains("ladder");
        if (!isLadderWood) {
            return q;
        }

        long uv0 = remapPackedUV(q.packedUV0(), oldSprite, plankSprite);
        long uv1 = remapPackedUV(q.packedUV1(), oldSprite, plankSprite);
        long uv2 = remapPackedUV(q.packedUV2(), oldSprite, plankSprite);
        long uv3 = remapPackedUV(q.packedUV3(), oldSprite, plankSprite);

        BakedQuad.MaterialInfo oldMat = q.materialInfo();
        BakedQuad.MaterialInfo newMat = new BakedQuad.MaterialInfo(
                plankSprite,
                oldMat.layer(),
                oldMat.itemRenderType(),
                oldMat.itemGlintRenderType(),
                oldMat.itemGlintSpecialRenderType(),
                -1,
                oldMat.shadeDirectionOverride(),
                oldMat.lightEmission()
        );
        return new BakedQuad(
                q.position0(), q.position1(), q.position2(), q.position3(),
                uv0, uv1, uv2, uv3,
                q.direction(), newMat
        );
    }

    private static long remapPackedUV(long packed, TextureAtlasSprite oldSprite, TextureAtlasSprite newSprite) {
        float u0 = oldSprite.getU0();
        float uSpan = oldSprite.getU1() - u0;
        float v0 = oldSprite.getV0();
        float vSpan = oldSprite.getV1() - v0;
        float relU = (uSpan != 0f) ? Math.clamp((UVPair.unpackU(packed) - u0) / uSpan, 0f, 1f) : 0f;
        float relV = (vSpan != 0f) ? Math.clamp((UVPair.unpackV(packed) - v0) / vSpan, 0f, 1f) : 0f;
        float nu = newSprite.getU0() + relU * (newSprite.getU1() - newSprite.getU0());
        float nv = newSprite.getV0() + relV * (newSprite.getV1() - newSprite.getV0());
        return UVPair.pack(nu, nv);
    }

    private List<BakedQuad> buildLadder3DItemQuads(ModelBaker.Interner interner, BakedQuad.MaterialInfo matInfo) {
        List<BakedQuad> itemQuads = new ArrayList<>();
        float z0 = 7.5f;
        float z1 = 8.5f;
        ModelState itemRot = BlockModelRotation.IDENTITY;

        // 1. Left Rail (x: 2..4, y: 0..16)
        Vector3f lrFrom = new Vector3f(2, 0, z0);
        Vector3f lrTo = new Vector3f(4, 16, z1);
        itemQuads.add(FaceBakery.bakeQuad(interner, lrFrom, lrTo, new CuboidFace.UVs(2, 0, 4, 16), Quadrant.R0, matInfo, Direction.SOUTH, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, lrFrom, lrTo, new CuboidFace.UVs(14, 0, 12, 16), Quadrant.R0, matInfo, Direction.NORTH, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, lrFrom, lrTo, new CuboidFace.UVs(2, 0, 4, 1), Quadrant.R0, matInfo, Direction.UP, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, lrFrom, lrTo, new CuboidFace.UVs(2, 15, 4, 16), Quadrant.R0, matInfo, Direction.DOWN, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, lrFrom, lrTo, new CuboidFace.UVs(2, 0, 3, 16), Quadrant.R0, matInfo, Direction.WEST, itemRot, null));

        // Inner East edges of Left Rail between rungs
        float[][] lrGaps = {
                {0, 1, 15, 16},
                {3, 5, 11, 13},
                {7, 9, 7, 9},
                {11, 13, 3, 5},
                {15, 16, 0, 1}
        };
        for (float[] g : lrGaps) {
            Vector3f gFrom = new Vector3f(2, g[0], z0);
            Vector3f gTo = new Vector3f(4, g[1], z1);
            itemQuads.add(FaceBakery.bakeQuad(interner, gFrom, gTo, new CuboidFace.UVs(3, g[2], 4, g[3]), Quadrant.R0, matInfo, Direction.EAST, itemRot, null));
        }

        // 2. Right Rail (x: 12..14, y: 0..16)
        Vector3f rrFrom = new Vector3f(12, 0, z0);
        Vector3f rrTo = new Vector3f(14, 16, z1);
        itemQuads.add(FaceBakery.bakeQuad(interner, rrFrom, rrTo, new CuboidFace.UVs(12, 0, 14, 16), Quadrant.R0, matInfo, Direction.SOUTH, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, rrFrom, rrTo, new CuboidFace.UVs(4, 0, 2, 16), Quadrant.R0, matInfo, Direction.NORTH, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, rrFrom, rrTo, new CuboidFace.UVs(12, 0, 14, 1), Quadrant.R0, matInfo, Direction.UP, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, rrFrom, rrTo, new CuboidFace.UVs(12, 15, 14, 16), Quadrant.R0, matInfo, Direction.DOWN, itemRot, null));
        itemQuads.add(FaceBakery.bakeQuad(interner, rrFrom, rrTo, new CuboidFace.UVs(13, 0, 14, 16), Quadrant.R0, matInfo, Direction.EAST, itemRot, null));

        // Inner West edges of Right Rail between rungs
        for (float[] g : lrGaps) {
            Vector3f gFrom = new Vector3f(12, g[0], z0);
            Vector3f gTo = new Vector3f(14, g[1], z1);
            itemQuads.add(FaceBakery.bakeQuad(interner, gFrom, gTo, new CuboidFace.UVs(12, g[2], 13, g[3]), Quadrant.R0, matInfo, Direction.WEST, itemRot, null));
        }

        // 3. Four Rungs (y: [13, 15], [9, 11], [5, 7], [1, 3])
        int[][] rungs = {
                {13, 15, 1, 3},
                {9, 11, 5, 7},
                {5, 7, 9, 11},
                {1, 3, 13, 15}
        };

        for (int[] r : rungs) {
            float y0 = r[0];
            float y1 = r[1];
            float v0 = r[2];
            float v1 = r[3];

            // 3a. Left outer tab (x: 1..2)
            Vector3f tLFrom = new Vector3f(1, y0, z0);
            Vector3f tLTo = new Vector3f(2, y1, z1);
            itemQuads.add(FaceBakery.bakeQuad(interner, tLFrom, tLTo, new CuboidFace.UVs(1, v0, 2, v1), Quadrant.R0, matInfo, Direction.SOUTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tLFrom, tLTo, new CuboidFace.UVs(15, v0, 14, v1), Quadrant.R0, matInfo, Direction.NORTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tLFrom, tLTo, new CuboidFace.UVs(1, v0, 2, v0 + 1), Quadrant.R0, matInfo, Direction.UP, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tLFrom, tLTo, new CuboidFace.UVs(1, v1 - 1, 2, v1), Quadrant.R0, matInfo, Direction.DOWN, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tLFrom, tLTo, new CuboidFace.UVs(1, v0, 2, v1), Quadrant.R0, matInfo, Direction.WEST, itemRot, null));

            // 3b. Center bar (x: 4..12)
            Vector3f cFrom = new Vector3f(4, y0, z0);
            Vector3f cTo = new Vector3f(12, y1, z1);
            itemQuads.add(FaceBakery.bakeQuad(interner, cFrom, cTo, new CuboidFace.UVs(4, v0, 12, v1), Quadrant.R0, matInfo, Direction.SOUTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, cFrom, cTo, new CuboidFace.UVs(12, v0, 4, v1), Quadrant.R0, matInfo, Direction.NORTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, cFrom, cTo, new CuboidFace.UVs(4, v0, 12, v0 + 1), Quadrant.R0, matInfo, Direction.UP, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, cFrom, cTo, new CuboidFace.UVs(4, v1 - 1, 12, v1), Quadrant.R0, matInfo, Direction.DOWN, itemRot, null));

            // 3c. Right outer tab (x: 14..15)
            Vector3f tRFrom = new Vector3f(14, y0, z0);
            Vector3f tRTo = new Vector3f(15, y1, z1);
            itemQuads.add(FaceBakery.bakeQuad(interner, tRFrom, tRTo, new CuboidFace.UVs(14, v0, 15, v1), Quadrant.R0, matInfo, Direction.SOUTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tRFrom, tRTo, new CuboidFace.UVs(2, v0, 1, v1), Quadrant.R0, matInfo, Direction.NORTH, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tRFrom, tRTo, new CuboidFace.UVs(14, v0, 15, v0 + 1), Quadrant.R0, matInfo, Direction.UP, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tRFrom, tRTo, new CuboidFace.UVs(14, v1 - 1, 15, v1), Quadrant.R0, matInfo, Direction.DOWN, itemRot, null));
            itemQuads.add(FaceBakery.bakeQuad(interner, tRFrom, tRTo, new CuboidFace.UVs(14, v0, 15, v1), Quadrant.R0, matInfo, Direction.EAST, itemRot, null));
        }

        return itemQuads;
    }

    private @Nullable Mesh buildMesh(List<BakedQuad> quads) {
        try {
            Renderer renderer = Renderer.get();
            if (renderer != null) {
                MutableMesh mutableMesh = renderer.mutableMesh();
                QuadEmitter emitter = mutableMesh.emitter();
                for (BakedQuad q : quads) {
                    emitter.fromBakedQuad(q);
                    emitter.cullFace(null);
                    emitter.emit();
                }
                return mutableMesh.immutableCopy();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private CachedModelData buildCubeModelData(Identifier woodId) {
        if (isOak(woodId)) {
            return buildOakModelData();
        }

        TextureAtlasSprite plankSprite = resolvePlankSprite(woodId);
        Material.Baked particleMat = new Material.Baked(plankSprite, false);

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            culledQuads.put(dir, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) {
                return v;
            }

            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) {
                return m;
            }
        };

        CuboidFace.UVs fullUvs = new CuboidFace.UVs(0, 0, 16, 16);
        Quadrant rot = Quadrant.R0;
        ModelState modelState = BlockModelRotation.IDENTITY;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite overlaySprite = resolveOverlaySprite(dir);

            if (overlaySprite == null) {
                Vector3f from = new Vector3f(0, 0, 0);
                Vector3f to = new Vector3f(16, 16, 16);

                BakedQuad.MaterialInfo matInfo = createMaterialInfo(plankSprite, ChunkSectionLayer.SOLID);

                BakedQuad quad = FaceBakery.bakeQuad(
                        interner,
                        from,
                        to,
                        fullUvs,
                        rot,
                        matInfo,
                        dir,
                        modelState,
                        null
                );

                culledQuads.get(dir).add(quad);
                allQuads.add(quad);
            } else {
                // Layer 1: Background Wood Plank (Solid) - exact 0..16 cube so edges never have X-ray gaps;
                // Layer 2 (Cutout) shares identical vertices and renders cleanly over Solid with GL_LEQUAL.
                Vector3f baseFrom = new Vector3f(0, 0, 0);
                Vector3f baseTo = new Vector3f(16, 16, 16);

                BakedQuad.MaterialInfo baseMatInfo = createMaterialInfo(plankSprite, ChunkSectionLayer.SOLID);

                BakedQuad baseQuad = FaceBakery.bakeQuad(
                        interner,
                        baseFrom,
                        baseTo,
                        fullUvs,
                        rot,
                        baseMatInfo,
                        dir,
                        modelState,
                        null
                );

                culledQuads.get(dir).add(baseQuad);
                allQuads.add(baseQuad);

                // Layer 2: Overlay (Cutout)
                Vector3f overlayFrom = new Vector3f(0, 0, 0);
                Vector3f overlayTo = new Vector3f(16, 16, 16);

                BakedQuad.MaterialInfo overlayMatInfo = createMaterialInfo(overlaySprite, ChunkSectionLayer.CUTOUT);

                BakedQuad overlayQuad = FaceBakery.bakeQuad(
                        interner,
                        overlayFrom,
                        overlayTo,
                        fullUvs,
                        rot,
                        overlayMatInfo,
                        dir,
                        modelState,
                        null
                );

                culledQuads.get(dir).add(overlayQuad);
                allQuads.add(overlayQuad);
            }
        }

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);

        Mesh mesh = null;
        try {
            Renderer renderer = Renderer.get();
            if (renderer != null) {
                MutableMesh mutableMesh = renderer.mutableMesh();
                QuadEmitter emitter = mutableMesh.emitter();
                for (BakedQuad q : allQuads) {
                    emitter.fromBakedQuad(q);
                    emitter.cullFace(q.direction());
                    emitter.emit();
                }
                mesh = mutableMesh.immutableCopy();
            }
        } catch (Exception ignored) {
        }

        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(mesh, allQuads, part, particleMat, extents);
    }

    private CachedModelData buildOakModelData() {
        TextureAtlas atlas = getBlockAtlas();
        TextureAtlasSprite particleSprite = (furnitureType == FurnitureType.CRAFTING_TABLE)
                ? (atlas != null ? atlas.getSprite(Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_front")) : null)
                : (atlas != null ? atlas.getSprite(Identifier.fromNamespaceAndPath("minecraft", "block/bookshelf")) : null);

        if (!isValidSprite(particleSprite)) {
            particleSprite = resolvePlankSprite(DynamicWoodBlockEntity.DEFAULT_WOOD);
        }
        Material.Baked particleMat = new Material.Baked(particleSprite, false);

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            culledQuads.put(dir, new ArrayList<>());
        }
        List<BakedQuad> unculledQuads = new ArrayList<>();
        List<BakedQuad> allQuads = new ArrayList<>();

        ModelBaker.Interner interner = new ModelBaker.Interner() {
            @Override
            public Vector3fc vector(Vector3fc v) {
                return v;
            }

            @Override
            public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo m) {
                return m;
            }
        };

        CuboidFace.UVs fullUvs = new CuboidFace.UVs(0, 0, 16, 16);
        Quadrant rot = Quadrant.R0;
        ModelState modelState = BlockModelRotation.IDENTITY;

        for (Direction dir : Direction.values()) {
            TextureAtlasSprite faceSprite = resolveOakFaceSprite(dir);
            if (!isValidSprite(faceSprite)) {
                faceSprite = particleSprite;
            }

            Vector3f from = new Vector3f(0, 0, 0);
            Vector3f to = new Vector3f(16, 16, 16);

            BakedQuad.MaterialInfo matInfo = createMaterialInfo(faceSprite, ChunkSectionLayer.SOLID);

            BakedQuad quad = FaceBakery.bakeQuad(
                    interner,
                    from,
                    to,
                    fullUvs,
                    rot,
                    matInfo,
                    dir,
                    modelState,
                    null
            );

            culledQuads.get(dir).add(quad);
            allQuads.add(quad);
        }

        BlockStateModelPart part = new DynamicBlockStateModelPart(culledQuads, unculledQuads, particleMat);

        Mesh mesh = null;
        try {
            Renderer renderer = Renderer.get();
            if (renderer != null) {
                MutableMesh mutableMesh = renderer.mutableMesh();
                QuadEmitter emitter = mutableMesh.emitter();
                for (BakedQuad q : allQuads) {
                    emitter.fromBakedQuad(q);
                    emitter.cullFace(q.direction());
                    emitter.emit();
                }
                mesh = mutableMesh.immutableCopy();
            }
        } catch (Exception ignored) {
        }

        Supplier<Vector3fc[]> extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(allQuads));
        return new CachedModelData(mesh, allQuads, part, particleMat, extents);
    }

    private @Nullable TextureAtlasSprite resolveOakFaceSprite(Direction dir) {
        TextureAtlas atlas = getBlockAtlas();
        if (atlas == null) return null;
        if (furnitureType == FurnitureType.CRAFTING_TABLE) {
            return switch (dir) {
                case UP -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_top"), null);
                case NORTH, WEST -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_front"), null);
                case SOUTH, EAST -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_side"), null);
                case DOWN -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/oak_planks"), null);
            };
        } else {
            return switch (dir) {
                case NORTH, SOUTH, EAST, WEST -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/bookshelf"), null);
                case UP, DOWN -> resolveAtlasSprite(atlas, Identifier.fromNamespaceAndPath("minecraft", "block/oak_planks"), null);
            };
        }
    }

    private @Nullable TextureAtlas getBlockAtlas() {
        TextureAtlas atlas = null;
        try {
            atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        } catch (Exception ignored) {
        }

        if (atlas == null) {
            try {
                AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
                if (tex instanceof TextureAtlas ta) {
                    atlas = ta;
                }
            } catch (Exception ignored) {
            }
        }
        return atlas;
    }

    private TextureAtlasSprite resolvePlankSprite(Identifier woodId) {
        if (woodId == null) {
            woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        }

        TextureAtlas atlas = getBlockAtlas();

        // 1. Direct path lookup in the block atlas: e.g. "minecraft:block/birch_planks"
        if (atlas != null) {
            String path = woodId.getPath();
            if (!path.startsWith("block/")) {
                path = "block/" + path;
            }
            Identifier spriteId = Identifier.fromNamespaceAndPath(woodId.getNamespace(), path);
            TextureAtlasSprite sprite = atlas.getSprite(spriteId);
            if (isValidSprite(sprite)) {
                return sprite;
            }
        }

        // 2. Lookup via BlockStateModelSet particle material
        try {
            Block block = BuiltInRegistries.BLOCK.getOptional(woodId).orElse(null);
            if (block == null || block == Blocks.AIR) {
                Item item = BuiltInRegistries.ITEM.getOptional(woodId).orElse(null);
                if (item instanceof BlockItem bi) {
                    block = bi.getBlock();
                }
            }
            if (block != null && block != Blocks.AIR) {
                ModelManager mm = Minecraft.getInstance().getModelManager();
                if (mm != null && mm.getBlockStateModelSet() != null) {
                    Material.Baked mat = mm.getBlockStateModelSet().getParticleMaterial(block.defaultBlockState());
                    if (mat != null && isValidSprite(mat.sprite())) {
                        return mat.sprite();
                    }
                }
            }
        } catch (Exception ignored) {
        }

        // 3. Fallback to oak planks in atlas
        if (atlas != null) {
            TextureAtlasSprite oakSprite = atlas.getSprite(Identifier.fromNamespaceAndPath("minecraft", "block/oak_planks"));
            if (isValidSprite(oakSprite)) {
                return oakSprite;
            }
        }

        // 4. Missing model particle as final safeguard
        try {
            return Minecraft.getInstance().getModelManager().getBlockStateModelSet().missingModel().particleMaterial().sprite();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean isValidSprite(@Nullable TextureAtlasSprite sprite) {
        return sprite != null && !sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    private @Nullable TextureAtlasSprite resolveOverlaySprite(Direction dir) {
        TextureAtlas atlas = getBlockAtlas();
        if (atlas == null) return null;

        if (furnitureType == FurnitureType.CRAFTING_TABLE) {
            return switch (dir) {
                case UP -> resolveAtlasSprite(
                        atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_top_overlay"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_top")
                );
                case NORTH, WEST -> resolveAtlasSprite(
                        atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_front_overlay"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_front")
                );
                case SOUTH, EAST -> resolveAtlasSprite(
                        atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/crafting_table_side_overlay"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/crafting_table_side")
                );
                case DOWN -> null;
            };
        } else if (furnitureType == FurnitureType.BOOKSHELF) {
            return switch (dir) {
                case NORTH, SOUTH, EAST, WEST -> resolveAtlasSprite(
                        atlas,
                        Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "block/bookshelf_overlay"),
                        Identifier.fromNamespaceAndPath("minecraft", "block/bookshelf")
                );
                case UP, DOWN -> null;
            };
        }
        return null;
    }

    private @Nullable TextureAtlasSprite resolveAtlasSprite(TextureAtlas atlas, Identifier id, Identifier fallbackId) {
        TextureAtlasSprite sprite = atlas.getSprite(id);
        if (isValidSprite(sprite)) {
            return sprite;
        }
        if (fallbackId != null) {
            sprite = atlas.getSprite(fallbackId);
            if (isValidSprite(sprite)) {
                return sprite;
            }
        }
        return null;
    }

    // --- BlockStateModel Implementation ---

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> outParts) {
        Direction facing = (blockFacing != null) ? blockFacing : Direction.NORTH;
        outParts.add(getOrBuildModelData(new ModelCacheKey(DynamicWoodBlockEntity.DEFAULT_WOOD, facing, blockVariant)).part());
    }

    @Override
    public Material.Baked particleMaterial() {
        Direction facing = (blockFacing != null) ? blockFacing : Direction.NORTH;
        return getOrBuildModelData(new ModelCacheKey(DynamicWoodBlockEntity.DEFAULT_WOOD, facing, blockVariant)).particleMaterial();
    }

    @Override
    public int materialFlags() {
        return 0;
    }

    // --- FabricBlockStateModel Implementation ---

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
        Identifier woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        if (level != null && pos != null) {
            Object renderData = level.getBlockEntityRenderData(pos);
            if (renderData instanceof Identifier id) {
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
            if (state.hasProperty(BeehiveBlock.FACING)) {
                facing = state.getValue(BeehiveBlock.FACING);
            }
            if (state.hasProperty(BeehiveBlock.HONEY_LEVEL)) {
                variant = state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS ? 1 : 0;
            }
        } else if (furnitureType == FurnitureType.BARREL && state != null) {
            if (state.hasProperty(BarrelBlock.FACING)) {
                facing = state.getValue(BarrelBlock.FACING);
            }
            if (state.hasProperty(BarrelBlock.OPEN)) {
                variant = state.getValue(BarrelBlock.OPEN) ? 1 : 0;
            }
        } else if (furnitureType == FurnitureType.COMPOSTER && state != null) {
            if (state.hasProperty(ComposterBlock.LEVEL)) {
                variant = state.getValue(ComposterBlock.LEVEL);
            }
        } else if (furnitureType == FurnitureType.LECTERN && state != null) {
            if (state.hasProperty(LecternBlock.FACING)) {
                facing = state.getValue(LecternBlock.FACING);
            }
        }

        CachedModelData data = getOrBuildModelData(new ModelCacheKey(woodId, facing, variant));
        if (furnitureType == FurnitureType.BEEHIVE || furnitureType == FurnitureType.BARREL
                || furnitureType == FurnitureType.COMPOSTER || furnitureType == FurnitureType.LECTERN) {
            int tintArgb = WoodColorResolver.getTintArgb(woodId);
            emitTintedPartQuads(data.part(), emitter, cullTest, tintArgb);
        } else {
            VanillaBlockModelPartEncoder.emitQuads(data.part(), emitter, cullTest);
        }
    }

    private static void emitTintedPartQuads(BlockStateModelPart part, QuadEmitter emitter, Predicate<@Nullable Direction> cullTest, int tintArgb) {
        for (Direction dir : Direction.values()) {
            if (!cullTest.test(dir)) {
                for (BakedQuad q : part.getQuads(dir)) {
                    emitter.fromBakedQuad(q);
                    emitter.cullFace(dir);
                    if (q.materialInfo().tintIndex() == 0) {
                        emitter.color(tintArgb, tintArgb, tintArgb, tintArgb);
                        emitter.tintIndex(-1);
                    }
                    emitter.emit();
                }
            }
        }
        for (BakedQuad q : part.getQuads(null)) {
            emitter.fromBakedQuad(q);
            if (q.materialInfo().tintIndex() == 0) {
                emitter.color(tintArgb, tintArgb, tintArgb, tintArgb);
                emitter.tintIndex(-1);
            }
            emitter.emit();
        }
    }

    // --- ItemModel Implementation ---

    @Override
    public void update(ItemStackRenderState renderState, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext displayContext, ClientLevel level, ItemOwner owner, int seed) {
        Identifier woodId = stack.get(ModDataComponents.WOOD_TYPE);
        if (woodId == null) {
            woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        }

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

        renderState.appendModelIdentityElement(this);
        renderState.appendModelIdentityElement(woodId);
        if (honey) {
            renderState.appendModelIdentityElement(Boolean.TRUE);
        }

        Direction itemFacing = (furnitureType == FurnitureType.BARREL) ? Direction.UP : Direction.NORTH;
        CachedModelData data = getOrBuildModelData(new ModelCacheKey(woodId, itemFacing, honey ? 1 : 0));

        ItemStackRenderState.LayerRenderState layer = renderState.newLayer();

        if (furnitureType == FurnitureType.BEEHIVE || furnitureType == FurnitureType.BARREL
                || furnitureType == FurnitureType.COMPOSTER || furnitureType == FurnitureType.LECTERN) {
            layer.tintLayers().add(WoodColorResolver.getTintArgb(woodId));
        }

        if (stack.hasFoil()) {
            ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.STANDARD;
            layer.setFoilType(foilType);
            renderState.setAnimated();
            renderState.appendModelIdentityElement(foilType);
        }

        layer.setExtents(data.extents());
        layer.setLocalTransform(this.itemTransformation != null ? this.itemTransformation : new Matrix4f());

        if (itemRenderProperties != null) {
            itemRenderProperties.applyToLayer(layer, displayContext);
        } else {
            layer.setUsesBlockLight(true);
            ItemTransform transform;
            if (furnitureType == FurnitureType.LADDER) {
                transform = switch (displayContext) {
                    case GUI -> DEFAULT_LADDER_GUI_TRANSFORM;
                    case GROUND -> DEFAULT_LADDER_GROUND_TRANSFORM;
                    case FIXED -> DEFAULT_LADDER_FIXED_TRANSFORM;
                    case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> DEFAULT_LADDER_THIRD_PERSON_TRANSFORM;
                    case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> DEFAULT_LADDER_FIRST_PERSON_TRANSFORM;
                    default -> ItemTransform.NO_TRANSFORM;
                };
            } else {
                transform = switch (displayContext) {
                    case GUI -> DEFAULT_GUI_TRANSFORM;
                    case GROUND -> DEFAULT_GROUND_TRANSFORM;
                    case FIXED -> DEFAULT_FIXED_TRANSFORM;
                    case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> DEFAULT_THIRD_PERSON_TRANSFORM;
                    case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> DEFAULT_FIRST_PERSON_TRANSFORM;
                    default -> ItemTransform.NO_TRANSFORM;
                };
            }
            layer.setItemTransform(transform);
        }

        layer.setParticleMaterial(data.particleMaterial());

        layer.setQuads(ItemQuads.split(data.itemQuads()));
    }

    // --- Inner BlockStateModelPart ---

    public static class DynamicBlockStateModelPart implements BlockStateModelPart, FabricBlockStateModelPart {
        private final Map<Direction, List<BakedQuad>> culledQuads;
        private final List<BakedQuad> unculledQuads;
        private final Material.Baked particleMaterial;

        public DynamicBlockStateModelPart(Map<Direction, List<BakedQuad>> culledQuads, List<BakedQuad> unculledQuads, Material.Baked particleMaterial) {
            this.culledQuads = culledQuads;
            this.unculledQuads = unculledQuads;
            this.particleMaterial = particleMaterial;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            if (direction == null) {
                return unculledQuads;
            }
            return culledQuads.getOrDefault(direction, List.of());
        }

        @Override
        public boolean useAmbientOcclusion() {
            return true;
        }

        @Override
        public Material.Baked particleMaterial() {
            return particleMaterial;
        }

        @Override
        public int materialFlags() {
            return 0;
        }

        @Override
        public void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest) {
            for (Direction dir : Direction.values()) {
                if (!cullTest.test(dir)) {
                    List<BakedQuad> quads = culledQuads.get(dir);
                    if (quads != null) {
                        for (BakedQuad q : quads) {
                            emitter.fromBakedQuad(q);
                            emitter.cullFace(dir);
                            emitter.emit();
                        }
                    }
                }
            }
            for (BakedQuad q : unculledQuads) {
                emitter.fromBakedQuad(q);
                emitter.emit();
            }
        }
    }
}
