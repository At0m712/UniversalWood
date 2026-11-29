package atom.dynamicwood.block.entity;

import net.minecraft.resources.ResourceLocation;

public interface DynamicWoodHolder {
    ResourceLocation getWoodType();

    void setWoodType(ResourceLocation woodType);

    boolean isFireproof();
}
