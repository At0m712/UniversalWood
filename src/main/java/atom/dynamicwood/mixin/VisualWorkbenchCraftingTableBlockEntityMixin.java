package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.client.DynamicWoodModel;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fuzs.visualworkbench.world.level.block.entity.CraftingTableBlockEntity")
public abstract class VisualWorkbenchCraftingTableBlockEntityMixin extends BlockEntity implements DynamicWoodHolder {
    @Unique
    private ResourceLocation dynamicwood$woodType = DynamicWoodBlockEntity.DEFAULT_WOOD;

    protected VisualWorkbenchCraftingTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ResourceLocation getWoodType() {
        return dynamicwood$woodType != null ? dynamicwood$woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
    }

    @Override
    public void setWoodType(ResourceLocation woodType) {
        this.dynamicwood$woodType = (woodType != null) ? woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
        setChanged();
        if (level != null) {
            if (!level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            } else {
                requestModelDataUpdate();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public boolean isFireproof() {
        return DynamicWoodMod.isFireproofWood(getWoodType());
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"), require = 0)
    private void dynamicwood$saveWoodType(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        tag.putString("wood_type", getWoodType().toString());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"), require = 0)
    private void dynamicwood$loadWoodType(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        ResourceLocation parsed = tag.contains("wood_type") ? ResourceLocation.tryParse(tag.getString("wood_type")) : null;
        this.dynamicwood$woodType = (parsed != null) ? parsed : DynamicWoodBlockEntity.DEFAULT_WOOD;
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        ResourceLocation wood = components.get(ModDataComponents.getWoodType());
        if (wood != null) {
            this.dynamicwood$woodType = wood;
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(ModDataComponents.getWoodType(), getWoodType());
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("wood_type");
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(DynamicWoodModel.WOOD_PROPERTY, getWoodType())
                .build();
    }
}
