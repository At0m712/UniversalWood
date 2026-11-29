package atom.dynamicwood.mixin;

import atom.dynamicwood.block.entity.DynamicBeehiveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Bee.class)
public abstract class BeeMixin extends Animal {
    @Shadow
    @Nullable
    BlockPos hivePos;

    protected BeeMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    abstract boolean isTooFarAway(BlockPos pos);

    @Inject(method = "isHiveValid", at = @At("RETURN"), cancellable = true)
    private void dynamicwood$supportDynamicBeehive(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && this.hivePos != null && !this.isTooFarAway(this.hivePos)) {
            if (this.level().getBlockEntity(this.hivePos) instanceof DynamicBeehiveBlockEntity) {
                cir.setReturnValue(true);
            }
        }
    }
}
