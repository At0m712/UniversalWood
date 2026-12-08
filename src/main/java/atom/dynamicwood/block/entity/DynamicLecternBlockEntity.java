package atom.dynamicwood.block.entity;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.properties.DynamicWoodProperties;
import atom.dynamicwood.client.DynamicWoodModel;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class DynamicLecternBlockEntity extends LecternBlockEntity implements DynamicWoodHolder {
    private ResourceLocation woodType = DynamicWoodBlockEntity.DEFAULT_WOOD;

    public DynamicLecternBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return DynamicWoodMod.LECTERN_BLOCK_ENTITY_TYPE.get();
    }

    @Override
    public boolean isValidBlockState(BlockState state) {
        return DynamicWoodMod.LECTERN_BLOCK_ENTITY_TYPE.get().isValid(state);
    }

    @Override
    public ResourceLocation getWoodType() {
        return woodType != null ? woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
    }

    @Override
    public boolean isFireproof() {
        return DynamicWoodMod.isFireproofWood(getWoodType());
    }

    @Override
    public void setWoodType(ResourceLocation woodType) {
        this.woodType = (woodType != null) ? woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
        setChanged();
        if (level != null) {
            BlockState currentState = getBlockState();
            if (currentState.hasProperty(DynamicWoodProperties.FIREPROOF)) {
                boolean fireproof = isFireproof();
                if (currentState.getValue(DynamicWoodProperties.FIREPROOF) != fireproof) {
                    level.setBlock(worldPosition, currentState.setValue(DynamicWoodProperties.FIREPROOF, fireproof), Block.UPDATE_ALL);
                }
            }
            if (!level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            } else {
                requestModelDataUpdate();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("wood_type", getWoodType().toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation parsed = tag.contains("wood_type") ? ResourceLocation.tryParse(tag.getString("wood_type")) : null;
        this.woodType = (parsed != null) ? parsed : DynamicWoodBlockEntity.DEFAULT_WOOD;
        if (level != null && !level.isClientSide) {
            BlockState currentState = getBlockState();
            if (currentState.hasProperty(DynamicWoodProperties.FIREPROOF)) {
                boolean fireproof = isFireproof();
                if (currentState.getValue(DynamicWoodProperties.FIREPROOF) != fireproof) {
                    level.setBlock(worldPosition, currentState.setValue(DynamicWoodProperties.FIREPROOF, fireproof), Block.UPDATE_ALL);
                }
            }
        }
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        ResourceLocation wood = components.get(ModDataComponents.getWoodType());
        if (wood != null) {
            this.woodType = wood;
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
        return ModelData.builder().with(DynamicWoodModel.WOOD_PROPERTY, getWoodType()).build();
    }
}
