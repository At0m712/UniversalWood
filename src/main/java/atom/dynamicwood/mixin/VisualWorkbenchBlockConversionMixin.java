package atom.dynamicwood.mixin;

import atom.dynamicwood.block.entity.DynamicWoodHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@Pseudo
@Mixin(targets = "fuzs.visualworkbench.handler.BlockConversionHandler")
public class VisualWorkbenchBlockConversionMixin {
    @Unique
    private static final ThreadLocal<ResourceLocation> dynamicwood$convertingWood = new ThreadLocal<>();

    @Inject(method = "lambda$onUseBlock$0", at = @At("HEAD"), require = 0)
    private static void dynamicwood$captureWoodBeforeConvert(
            BooleanSupplier allowConversion,
            TagKey<Block> unalteredTag,
            SoundEvent soundEvent,
            Player player,
            Level level,
            InteractionHand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<?> cir
    ) {
        if (level != null && hitResult != null && !level.isClientSide) {
            BlockPos pos = hitResult.getBlockPos();
            if (level.getBlockEntity(pos) instanceof DynamicWoodHolder holder) {
                dynamicwood$convertingWood.set(holder.getWoodType());
            } else {
                dynamicwood$convertingWood.remove();
            }
        }
    }

    @Inject(method = "lambda$onUseBlock$0", at = @At("RETURN"), require = 0)
    private static void dynamicwood$restoreWoodAfterConvert(
            BooleanSupplier allowConversion,
            TagKey<Block> unalteredTag,
            SoundEvent soundEvent,
            Player player,
            Level level,
            InteractionHand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<?> cir
    ) {
        ResourceLocation savedWood = dynamicwood$convertingWood.get();
        dynamicwood$convertingWood.remove();
        if (savedWood != null && level != null && hitResult != null && !level.isClientSide) {
            BlockPos pos = hitResult.getBlockPos();
            if (level.getBlockEntity(pos) instanceof DynamicWoodHolder newHolder) {
                newHolder.setWoodType(savedWood);
            }
        }
    }
}
