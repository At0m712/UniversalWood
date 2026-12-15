package atom.dynamicwood.mixin;

import atom.dynamicwood.recipe.DynamicWoodCraftingRecipe;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ClientRecipeBook.class)
public class ClientRecipeBookMixin {

    @ModifyVariable(method = "setupCollections", at = @At("HEAD"), argsOnly = true)
    private Iterable<Recipe<?>> dynamicwood$expandDynamicWoodRecipes(Iterable<Recipe<?>> recipes) {
        List<Recipe<?>> expanded = new ArrayList<>();
        for (Recipe<?> recipe : recipes) {
            if (recipe instanceof DynamicWoodCraftingRecipe dw && !dw.getTarget().isEmpty()) {
                expanded.addAll(dw.expandDisplayVariants());
            } else {
                expanded.add(recipe);
            }
        }
        return expanded;
    }
}
