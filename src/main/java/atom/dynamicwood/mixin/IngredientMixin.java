package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {

    @Shadow
    @Final
    private HolderSet<Item> values;

    @Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true)
    private void dynamicwood$testVanillaEquivalent(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && stack != null && !stack.isEmpty()) {
            Item vanilla = dynamicwood$getVanillaEquivalent(stack.getItem());
            if (vanilla != null && this.values.contains(BuiltInRegistries.ITEM.wrapAsHolder(vanilla))) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "acceptsItem(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"), cancellable = true)
    private void dynamicwood$acceptsVanillaEquivalent(Holder<Item> item, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && item != null) {
            Item vanilla = dynamicwood$getVanillaEquivalent(item.value());
            if (vanilla != null && this.values.contains(BuiltInRegistries.ITEM.wrapAsHolder(vanilla))) {
                cir.setReturnValue(true);
            }
        }
    }

    @Unique
    private static @Nullable Item dynamicwood$getVanillaEquivalent(Item item) {
        if (item == DynamicWoodMod.CHEST_ITEM) {
            return Items.CHEST;
        }
        if (item == DynamicWoodMod.CRAFTING_TABLE_ITEM) {
            return Items.CRAFTING_TABLE;
        }
        if (item == DynamicWoodMod.BOOKSHELF_ITEM) {
            return Items.BOOKSHELF;
        }
        if (item == DynamicWoodMod.LADDER_ITEM) {
            return Items.LADDER;
        }
        if (item == DynamicWoodMod.BEEHIVE_ITEM) {
            return Items.BEEHIVE;
        }
        if (item == DynamicWoodMod.BARREL_ITEM) {
            return Items.BARREL;
        }
        if (item == DynamicWoodMod.COMPOSTER_ITEM) {
            return Items.COMPOSTER;
        }
        if (item == DynamicWoodMod.LECTERN_ITEM) {
            return Items.LECTERN;
        }
        return null;
    }
}
