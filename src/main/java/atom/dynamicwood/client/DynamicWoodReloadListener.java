package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public class DynamicWoodReloadListener implements SimpleSynchronousResourceReloadListener {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "model_cache_reloader");

    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        DynamicWoodMod.LOGGER.info("[DynamicWoodFurniture] Resource reload detected. Invalidation of dynamic wood model cache...");
        DynamicWoodModel.clearAllCaches();
        WoodColorResolver.clearCache();
        DynamicChestRenderer.clearItemModelCache();
    }
}
