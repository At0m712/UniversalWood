package atom.dynamicwood.component;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DynamicWoodMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> WOOD_TYPE_HOLDER =
            DATA_COMPONENTS.registerComponentType(
                    "wood_type",
                    builder -> builder
                            .persistent(ResourceLocation.CODEC)
                            .networkSynchronized(ResourceLocation.STREAM_CODEC)
            );

    public static final DataComponentType<ResourceLocation> WOOD_TYPE = null; // Replaced by WOOD_TYPE_HOLDER.get()

    private ModDataComponents() {
    }

    public static DataComponentType<ResourceLocation> getWoodType() {
        return WOOD_TYPE_HOLDER.get();
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
