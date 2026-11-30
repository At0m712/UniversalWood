package atom.dynamicwood.component;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ModDataComponents {
    public static final String WOOD_TYPE_KEY = "wood_type";

    private ModDataComponents() {
    }

    public static void initialize() {
    }

    public static @Nullable ResourceLocation getWoodType(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(WOOD_TYPE_KEY)) {
            return ResourceLocation.tryParse(tag.getString(WOOD_TYPE_KEY));
        }
        return null;
    }

    public static void setWoodType(ItemStack stack, @Nullable ResourceLocation woodId) {
        if (woodId != null) {
            stack.getOrCreateTag().putString(WOOD_TYPE_KEY, woodId.toString());
        }
    }
}
