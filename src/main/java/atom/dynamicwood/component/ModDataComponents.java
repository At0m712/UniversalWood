package atom.dynamicwood.component;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModDataComponents {
    public static final DataComponentType<ResourceLocation> WOOD_TYPE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "wood_type"),
            DataComponentType.<ResourceLocation>builder()
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC)
                    .build()
    );

    private ModDataComponents() {
    }

    public static void initialize() {
    }
}
