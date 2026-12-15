package atom.dynamicwood.recipe;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.component.ModDataComponents;
import atom.dynamicwood.config.DynamicWoodConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class DynamicWoodCraftingRecipe extends CustomRecipe {
    public static final TagKey<Item> C_WOODEN_PLANKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "wooden_planks"));
    public static final TagKey<Item> C_PLANKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "planks"));
    public static final TagKey<Item> C_BOOKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "books"));
    public static final TagKey<Item> C_STICKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "sticks"));
    public static final TagKey<Item> C_WOOD_STICKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "wood_sticks"));
    public static final TagKey<Item> C_HONEYCOMBS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "honeycombs"));
    public static final TagKey<Item> C_WOODEN_SLABS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "wooden_slabs"));
    public static final TagKey<Item> C_BOOKSHELVES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "bookshelves"));

    private final String target;
    private final ResourceLocation displayWoodId;

    public DynamicWoodCraftingRecipe(CraftingBookCategory category) {
        this(category, "", null);
    }

    public DynamicWoodCraftingRecipe(CraftingBookCategory category, String target) {
        this(category, target, null);
    }

    private DynamicWoodCraftingRecipe(CraftingBookCategory category, String target, ResourceLocation displayWoodId) {
        super(category);
        this.target = (target != null) ? target : "";
        this.displayWoodId = displayWoodId;
    }

    public String getTarget() {
        return target;
    }

    public static boolean isPlank(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ItemTags.PLANKS) || stack.is(C_WOODEN_PLANKS) || stack.is(C_PLANKS);
    }

    public static boolean isBook(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.BOOK) || stack.is(C_BOOKS);
    }

    public static boolean isStick(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.STICK) || stack.is(C_STICKS) || stack.is(C_WOOD_STICKS);
    }

    public static boolean isHoneycomb(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.HONEYCOMB) || stack.is(C_HONEYCOMBS);
    }

    public static boolean isWoodenSlab(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ItemTags.WOODEN_SLABS) || stack.is(C_WOODEN_SLABS);
    }

    private static boolean slabMatchesPlank(ResourceLocation plankId, ResourceLocation slabId) {
        if (!plankId.getNamespace().equals(slabId.getNamespace())) {
            return false;
        }
        String plankPath = plankId.getPath();
        if (plankPath.endsWith("_planks")) {
            String prefix = plankPath.substring(0, plankPath.length() - "_planks".length());
            return slabId.getPath().equals(prefix + "_slab");
        }
        return false;
    }

    public static boolean isBookshelf(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.BOOKSHELF) || stack.is(DynamicWoodMod.BOOKSHELF_ITEM.get()) || stack.is(C_BOOKSHELVES);
    }

    private static ResourceLocation slabToPlankId(ResourceLocation slabId) {
        String path = slabId.getPath();
        if (path.endsWith("_slab")) {
            String prefix = path.substring(0, path.length() - "_slab".length());
            ResourceLocation planksId = ResourceLocation.fromNamespaceAndPath(slabId.getNamespace(), prefix + "_planks");
            if (BuiltInRegistries.ITEM.containsKey(planksId)) {
                return planksId;
            }
        }
        return null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!target.isEmpty()) {
            return switch (target) {
                case "crafting_table" -> matchesCraftingTable(input);
                case "bookshelf" -> matchesBookshelf(input);
                case "ladder", "ladder_planks" -> matchesLadder(input);
                case "chest" -> matchesChest(input);
                case "beehive" -> matchesBeehive(input);
                case "barrel" -> matchesBarrel(input);
                case "composter" -> matchesComposter(input);
                case "lectern" -> matchesLectern(input);
                default -> false;
            };
        }
        return matchesCraftingTable(input)
                || matchesBookshelf(input)
                || matchesLadder(input)
                || matchesChest(input)
                || matchesBeehive(input)
                || matchesBarrel(input)
                || matchesComposter(input)
                || matchesLectern(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        if (matchesCraftingTable(input)) {
            List<ItemStack> planks = getCraftingTablePlanks(input);
            if (planks.size() == 4) {
                Item firstPlank = planks.get(0).getItem();
                boolean homogeneous = true;
                for (int i = 1; i < 4; i++) {
                    if (!planks.get(i).is(firstPlank)) {
                        homogeneous = false;
                        break;
                    }
                }

                if (homogeneous) {
                    ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                    if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("crafting_table") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                        return new ItemStack(Items.CRAFTING_TABLE);
                    }
                    ItemStack result = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM.get());
                    result.set(ModDataComponents.getWoodType(), woodId);
                    return result;
                } else {
                    return new ItemStack(Items.CRAFTING_TABLE);
                }
            }
        }

        if (matchesBookshelf(input)) {
            List<ItemStack> planks = getBookshelfPlanks(input);
            if (planks.size() == 6) {
                Item firstPlank = planks.get(0).getItem();
                boolean homogeneous = true;
                for (int i = 1; i < 6; i++) {
                    if (!planks.get(i).is(firstPlank)) {
                        homogeneous = false;
                        break;
                    }
                }

                if (homogeneous) {
                    ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                    if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("bookshelf") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                        return new ItemStack(Items.BOOKSHELF);
                    }
                    ItemStack result = new ItemStack(DynamicWoodMod.BOOKSHELF_ITEM.get());
                    result.set(ModDataComponents.getWoodType(), woodId);
                    return result;
                } else {
                    return new ItemStack(Items.BOOKSHELF);
                }
            }
        }

        if (matchesLadder(input)) {
            return assembleLadder(input);
        }

        if (matchesChest(input)) {
            return assembleChest(input);
        }

        if (matchesBeehive(input)) {
            return assembleBeehive(input);
        }

        if (matchesBarrel(input)) {
            return assembleBarrel(input);
        }

        if (matchesComposter(input)) {
            return assembleComposter(input);
        }

        if (matchesLectern(input)) {
            return assembleLectern(input);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    private boolean matchesCraftingTable(CraftingInput input) {
        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 4) return false;
        if (maxX - minX != 1 || maxY - minY != 1) return false;

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                if (!isPlank(input.getItem(x, y))) {
                    return false;
                }
            }
        }

        return true;
    }

    private List<ItemStack> getCraftingTablePlanks(CraftingInput input) {
        List<ItemStack> planks = new ArrayList<>(4);
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty() && isPlank(stack)) {
                    planks.add(stack);
                }
            }
        }
        return planks;
    }

    private boolean matchesBookshelf(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 9) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;

        for (int x = minX; x <= maxX; x++) {
            if (!isPlank(input.getItem(x, minY))) return false;
        }
        for (int x = minX; x <= maxX; x++) {
            if (!isBook(input.getItem(x, minY + 1))) return false;
        }
        for (int x = minX; x <= maxX; x++) {
            if (!isPlank(input.getItem(x, minY + 2))) return false;
        }

        return true;
    }

    private List<ItemStack> getBookshelfPlanks(CraftingInput input) {
        List<ItemStack> planks = new ArrayList<>(6);
        int minY = Integer.MAX_VALUE;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    if (y < minY) minY = y;
                }
            }
        }

        for (int x = 0; x < input.width(); x++) {
            ItemStack top = input.getItem(x, minY);
            if (!top.isEmpty() && isPlank(top)) {
                planks.add(top);
            }
        }
        for (int x = 0; x < input.width(); x++) {
            ItemStack bottom = input.getItem(x, minY + 2);
            if (!bottom.isEmpty() && isPlank(bottom)) {
                planks.add(bottom);
            }
        }

        return planks;
    }

    private boolean matchesLadder(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 7) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;

        if (!input.getItem(minX + 1, minY).isEmpty()) return false;
        if (!input.getItem(minX + 1, minY + 2).isEmpty()) return false;

        ItemStack topLeft = input.getItem(minX, minY);
        ItemStack topRight = input.getItem(minX + 2, minY);
        ItemStack midLeft = input.getItem(minX, minY + 1);
        ItemStack midCenter = input.getItem(minX + 1, minY + 1);
        ItemStack midRight = input.getItem(minX + 2, minY + 1);
        ItemStack botLeft = input.getItem(minX, minY + 2);
        ItemStack botRight = input.getItem(minX + 2, minY + 2);

        boolean allPlanks = isPlank(topLeft) && isPlank(topRight)
                && isPlank(midLeft) && isPlank(midCenter) && isPlank(midRight)
                && isPlank(botLeft) && isPlank(botRight);
        if (allPlanks) return true;

        boolean sticksWithPlank = isStick(topLeft) && isStick(topRight)
                && isStick(midLeft) && isPlank(midCenter) && isStick(midRight)
                && isStick(botLeft) && isStick(botRight);
        if (sticksWithPlank) return true;

        return isStick(topLeft) && isStick(topRight)
                && isStick(midLeft) && isStick(midCenter) && isStick(midRight)
                && isStick(botLeft) && isStick(botRight);
    }

    private ItemStack assembleLadder(CraftingInput input) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                }
            }
        }

        ItemStack topLeft = input.getItem(minX, minY);
        ItemStack topRight = input.getItem(minX + 2, minY);
        ItemStack midLeft = input.getItem(minX, minY + 1);
        ItemStack midCenter = input.getItem(minX + 1, minY + 1);
        ItemStack midRight = input.getItem(minX + 2, minY + 1);
        ItemStack botLeft = input.getItem(minX, minY + 2);
        ItemStack botRight = input.getItem(minX + 2, minY + 2);

        if (isPlank(topLeft) && isPlank(topRight)
                && isPlank(midLeft) && isPlank(midCenter) && isPlank(midRight)
                && isPlank(botLeft) && isPlank(botRight)) {

            Item firstPlank = topLeft.getItem();
            boolean homogeneous = topRight.is(firstPlank) && midLeft.is(firstPlank)
                    && midCenter.is(firstPlank) && midRight.is(firstPlank)
                    && botLeft.is(firstPlank) && botRight.is(firstPlank);

            if (homogeneous) {
                ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("ladder") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                    return new ItemStack(Items.LADDER, 8);
                }
                ItemStack result = new ItemStack(DynamicWoodMod.LADDER_ITEM.get(), 8);
                result.set(ModDataComponents.getWoodType(), woodId);
                return result;
            } else {
                return new ItemStack(Items.LADDER, 8);
            }
        }

        if (isPlank(midCenter) && isStick(topLeft) && isStick(topRight)
                && isStick(midLeft) && isStick(midRight)
                && isStick(botLeft) && isStick(botRight)) {

            ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(midCenter.getItem());
            if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("ladder") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.LADDER, 4);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.LADDER_ITEM.get(), 4);
            result.set(ModDataComponents.getWoodType(), woodId);
            return result;
        }

        return new ItemStack(Items.LADDER, 3);
    }

    private boolean matchesChest(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 8) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;
        if (!input.getItem(minX + 1, minY + 1).isEmpty()) return false;

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                if (x == minX + 1 && y == minY + 1) continue;
                if (!isPlank(input.getItem(x, y))) {
                    return false;
                }
            }
        }
        return true;
    }

    private ItemStack assembleChest(CraftingInput input) {
        List<ItemStack> planks = new ArrayList<>(8);
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty() && isPlank(stack)) {
                    planks.add(stack);
                }
            }
        }
        if (planks.size() != 8) {
            return ItemStack.EMPTY;
        }
        Item firstPlank = planks.get(0).getItem();
        boolean homogeneous = true;
        for (int i = 1; i < 8; i++) {
            if (!planks.get(i).is(firstPlank)) {
                homogeneous = false;
                break;
            }
        }
        if (homogeneous) {
            ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("chest") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.CHEST);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.CHEST_ITEM.get());
            result.set(ModDataComponents.getWoodType(), woodId);
            return result;
        }
        return new ItemStack(Items.CHEST);
    }

    private boolean matchesBeehive(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 9) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;

        for (int x = minX; x <= maxX; x++) {
            if (!isPlank(input.getItem(x, minY))) return false;
        }
        for (int x = minX; x <= maxX; x++) {
            if (!isHoneycomb(input.getItem(x, minY + 1))) return false;
        }
        for (int x = minX; x <= maxX; x++) {
            if (!isPlank(input.getItem(x, minY + 2))) return false;
        }
        return true;
    }

    private ItemStack assembleBeehive(CraftingInput input) {
        List<ItemStack> planks = getBookshelfPlanks(input);
        if (planks.size() != 6) {
            return ItemStack.EMPTY;
        }
        Item firstPlank = planks.get(0).getItem();
        boolean homogeneous = true;
        for (int i = 1; i < 6; i++) {
            if (!planks.get(i).is(firstPlank)) {
                homogeneous = false;
                break;
            }
        }
        if (homogeneous) {
            ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            if (DynamicWoodMod.isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("beehive") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.BEEHIVE);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.BEEHIVE_ITEM.get());
            result.set(ModDataComponents.getWoodType(), woodId);
            return result;
        }
        return new ItemStack(Items.BEEHIVE);
    }

    private boolean matchesBarrel(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 8) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;
        if (!input.getItem(minX + 1, minY + 1).isEmpty()) return false;

        for (int y = minY; y <= maxY; y++) {
            if (!isPlank(input.getItem(minX, y))) return false;
            if (!isPlank(input.getItem(minX + 2, y))) return false;
        }
        return isWoodenSlab(input.getItem(minX + 1, minY))
                && isWoodenSlab(input.getItem(minX + 1, minY + 2));
    }

    private ItemStack assembleBarrel(CraftingInput input) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                }
            }
        }

        Item firstPlank = input.getItem(minX, minY).getItem();
        boolean homogeneous = true;
        for (int y = minY; y <= minY + 2; y++) {
            if (!input.getItem(minX, y).is(firstPlank) || !input.getItem(minX + 2, y).is(firstPlank)) {
                homogeneous = false;
                break;
            }
        }

        ItemStack topSlab = input.getItem(minX + 1, minY);
        ItemStack bottomSlab = input.getItem(minX + 1, minY + 2);
        if (homogeneous && topSlab.is(bottomSlab.getItem())) {
            ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            ResourceLocation slabId = BuiltInRegistries.ITEM.getKey(topSlab.getItem());
            if (slabMatchesPlank(woodId, slabId)) {
                if (DynamicWoodMod.isSpruce(woodId) || !DynamicWoodConfig.isBlockEnabled("barrel") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                    return new ItemStack(Items.BARREL);
                }
                ItemStack result = new ItemStack(DynamicWoodMod.BARREL_ITEM.get());
                result.set(ModDataComponents.getWoodType(), woodId);
                return result;
            }
        }

        return new ItemStack(Items.BARREL);
    }

    private boolean matchesComposter(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 7) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;
        if (!input.getItem(minX + 1, minY).isEmpty()) return false;
        if (!input.getItem(minX + 1, minY + 1).isEmpty()) return false;

        return isWoodenSlab(input.getItem(minX, minY))
                && isWoodenSlab(input.getItem(minX + 2, minY))
                && isWoodenSlab(input.getItem(minX, minY + 1))
                && isWoodenSlab(input.getItem(minX + 2, minY + 1))
                && isWoodenSlab(input.getItem(minX, minY + 2))
                && isWoodenSlab(input.getItem(minX + 1, minY + 2))
                && isWoodenSlab(input.getItem(minX + 2, minY + 2));
    }

    private ItemStack assembleComposter(CraftingInput input) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                }
            }
        }

        Item firstSlab = input.getItem(minX, minY).getItem();
        boolean homogeneous = input.getItem(minX + 2, minY).is(firstSlab)
                && input.getItem(minX, minY + 1).is(firstSlab)
                && input.getItem(minX + 2, minY + 1).is(firstSlab)
                && input.getItem(minX, minY + 2).is(firstSlab)
                && input.getItem(minX + 1, minY + 2).is(firstSlab)
                && input.getItem(minX + 2, minY + 2).is(firstSlab);

        if (homogeneous) {
            ResourceLocation slabId = BuiltInRegistries.ITEM.getKey(firstSlab);
            ResourceLocation woodId = slabToPlankId(slabId);
            if (woodId != null && !DynamicWoodMod.isSpruce(woodId)
                    && DynamicWoodConfig.isBlockEnabled("composter")
                    && !DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                ItemStack result = new ItemStack(DynamicWoodMod.COMPOSTER_ITEM.get());
                result.set(ModDataComponents.getWoodType(), woodId);
                return result;
            }
        }

        return new ItemStack(Items.COMPOSTER);
    }

    private boolean matchesLectern(CraftingInput input) {
        if (input.width() < 3 || input.height() < 3) return false;

        int nonAirCount = 0;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (!stack.isEmpty()) {
                    nonAirCount++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (nonAirCount != 5) return false;
        if (maxX - minX != 2 || maxY - minY != 2) return false;

        return isWoodenSlab(input.getItem(minX, minY))
                && isWoodenSlab(input.getItem(minX + 1, minY))
                && isWoodenSlab(input.getItem(minX + 2, minY))
                && isBookshelf(input.getItem(minX + 1, minY + 1))
                && isWoodenSlab(input.getItem(minX + 1, minY + 2));
    }

    private ItemStack assembleLectern(CraftingInput input) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                if (!input.getItem(x, y).isEmpty()) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                }
            }
        }

        Item firstSlab = input.getItem(minX, minY).getItem();
        boolean homogeneous = input.getItem(minX + 1, minY).is(firstSlab)
                && input.getItem(minX + 2, minY).is(firstSlab)
                && input.getItem(minX + 1, minY + 2).is(firstSlab);

        if (homogeneous) {
            ResourceLocation slabId = BuiltInRegistries.ITEM.getKey(firstSlab);
            ResourceLocation woodId = slabToPlankId(slabId);
            if (woodId != null && !DynamicWoodMod.isOak(woodId)
                    && DynamicWoodConfig.isBlockEnabled("lectern")
                    && !DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                ItemStack bookshelf = input.getItem(minX + 1, minY + 1);
                boolean bookshelfCompatible = !bookshelf.is(DynamicWoodMod.BOOKSHELF_ITEM.get())
                        || woodId.equals(bookshelf.get(ModDataComponents.getWoodType()));
                if (bookshelfCompatible) {
                    ItemStack result = new ItemStack(DynamicWoodMod.LECTERN_ITEM.get());
                    result.set(ModDataComponents.getWoodType(), woodId);
                    return result;
                }
            }
        }

        return new ItemStack(Items.LECTERN);
    }

    @Override
    public boolean isSpecial() {
        return target.isEmpty();
    }

    @Override
    public boolean isIncomplete() {
        return target.isEmpty();
    }

    @Override
    public String getGroup() {
        if ("ladder_planks".equals(target)) {
            return "ladder";
        }
        return target;
    }

    @Override
    public CraftingBookCategory category() {
        return switch (target) {
            case "bookshelf" -> CraftingBookCategory.BUILDING;
            case "lectern" -> CraftingBookCategory.REDSTONE;
            default -> CraftingBookCategory.MISC;
        };
    }

    private static Item plankToSlabItem(ResourceLocation plankId) {
        String path = plankId.getPath();
        if (path.endsWith("_planks")) {
            String prefix = path.substring(0, path.length() - "_planks".length());
            ResourceLocation slabId = ResourceLocation.fromNamespaceAndPath(plankId.getNamespace(), prefix + "_slab");
            if (BuiltInRegistries.ITEM.containsKey(slabId)) {
                return BuiltInRegistries.ITEM.get(slabId);
            }
        }
        return null;
    }

    public List<DynamicWoodCraftingRecipe> expandDisplayVariants() {
        if (target.isEmpty()) {
            return List.of(this);
        }
        String configKey = "ladder_planks".equals(target) ? "ladder" : target;
        boolean spruceDefault = "barrel".equals(target) || "composter".equals(target);

        List<DynamicWoodCraftingRecipe> variants = new ArrayList<>();
        variants.add(new DynamicWoodCraftingRecipe(category(), target, null));

        if (DynamicWoodConfig.isBlockEnabled(configKey)) {
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.PLANKS)) {
                ResourceLocation woodId = BuiltInRegistries.ITEM.getKey(holder.value());
                if (woodId == null || DynamicWoodConfig.isPlankBlacklisted(woodId)) continue;
                if (spruceDefault ? DynamicWoodMod.isSpruce(woodId) : DynamicWoodMod.isOak(woodId)) continue;
                if (("composter".equals(target) || "lectern".equals(target)) && plankToSlabItem(woodId) == null) continue;
                variants.add(new DynamicWoodCraftingRecipe(category(), target, woodId));
            }
        }
        return variants;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        if (displayWoodId != null) {
            Item dynamicItem = switch (target) {
                case "crafting_table" -> DynamicWoodMod.CRAFTING_TABLE_ITEM.get();
                case "bookshelf" -> DynamicWoodMod.BOOKSHELF_ITEM.get();
                case "ladder", "ladder_planks" -> DynamicWoodMod.LADDER_ITEM.get();
                case "chest" -> DynamicWoodMod.CHEST_ITEM.get();
                case "beehive" -> DynamicWoodMod.BEEHIVE_ITEM.get();
                case "barrel" -> DynamicWoodMod.BARREL_ITEM.get();
                case "composter" -> DynamicWoodMod.COMPOSTER_ITEM.get();
                case "lectern" -> DynamicWoodMod.LECTERN_ITEM.get();
                default -> null;
            };
            if (dynamicItem != null) {
                int count = "ladder_planks".equals(target) ? 8 : ("ladder".equals(target) ? 4 : 1);
                ItemStack stack = new ItemStack(dynamicItem, count);
                stack.set(ModDataComponents.getWoodType(), displayWoodId);
                return stack;
            }
        }
        return switch (target) {
            case "crafting_table" -> new ItemStack(Items.CRAFTING_TABLE);
            case "bookshelf" -> new ItemStack(Items.BOOKSHELF);
            case "ladder" -> new ItemStack(Items.LADDER, 4);
            case "ladder_planks" -> new ItemStack(Items.LADDER, 8);
            case "chest" -> new ItemStack(Items.CHEST);
            case "beehive" -> new ItemStack(Items.BEEHIVE);
            case "barrel" -> new ItemStack(Items.BARREL);
            case "composter" -> new ItemStack(Items.COMPOSTER);
            case "lectern" -> new ItemStack(Items.LECTERN);
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        if (target.isEmpty()) {
            return NonNullList.create();
        }
        Ingredient empty = Ingredient.EMPTY;
        Ingredient plank;
        Ingredient slab;
        if (displayWoodId != null && BuiltInRegistries.ITEM.containsKey(displayWoodId)) {
            plank = Ingredient.of(BuiltInRegistries.ITEM.get(displayWoodId));
            Item slabItem = plankToSlabItem(displayWoodId);
            slab = (slabItem != null) ? Ingredient.of(slabItem) : Ingredient.of(ItemTags.WOODEN_SLABS);
        } else {
            plank = Ingredient.of(ItemTags.PLANKS);
            slab = Ingredient.of(ItemTags.WOODEN_SLABS);
        }
        Ingredient book = Ingredient.of(Items.BOOK);
        Ingredient stick = Ingredient.of(Items.STICK);
        Ingredient honeycomb = Ingredient.of(Items.HONEYCOMB);
        Ingredient bookshelf = Ingredient.of(Items.BOOKSHELF, DynamicWoodMod.BOOKSHELF_ITEM.get());

        return switch (target) {
            case "crafting_table" -> NonNullList.of(empty,
                    plank, plank, empty,
                    plank, plank, empty,
                    empty, empty, empty);
            case "bookshelf" -> NonNullList.of(empty,
                    plank, plank, plank,
                    book,  book,  book,
                    plank, plank, plank);
            case "ladder" -> NonNullList.of(empty,
                    stick, empty, stick,
                    stick, plank, stick,
                    stick, empty, stick);
            case "ladder_planks" -> NonNullList.of(empty,
                    plank, empty, plank,
                    plank, plank, plank,
                    plank, empty, plank);
            case "chest" -> NonNullList.of(empty,
                    plank, plank, plank,
                    plank, empty, plank,
                    plank, plank, plank);
            case "beehive" -> NonNullList.of(empty,
                    plank,     plank,     plank,
                    honeycomb, honeycomb, honeycomb,
                    plank,     plank,     plank);
            case "barrel" -> NonNullList.of(empty,
                    plank, slab,  plank,
                    plank, empty, plank,
                    plank, slab,  plank);
            case "composter" -> NonNullList.of(empty,
                    slab, empty, slab,
                    slab, empty, slab,
                    slab, slab,  slab);
            case "lectern" -> NonNullList.of(empty,
                    slab,  slab,      slab,
                    empty, bookshelf, empty,
                    empty, slab,      empty);
            default -> NonNullList.create();
        };
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BuiltInRegistries.RECIPE_SERIALIZER.get(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "dynamic_crafting"));
    }

    public static class Serializer implements RecipeSerializer<DynamicWoodCraftingRecipe> {
        private static final MapCodec<DynamicWoodCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(DynamicWoodCraftingRecipe::category),
                Codec.STRING.optionalFieldOf("target", "").forGetter(DynamicWoodCraftingRecipe::getTarget)
        ).apply(inst, DynamicWoodCraftingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, DynamicWoodCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
                CraftingBookCategory.STREAM_CODEC, DynamicWoodCraftingRecipe::category,
                ByteBufCodecs.STRING_UTF8, DynamicWoodCraftingRecipe::getTarget,
                DynamicWoodCraftingRecipe::new
        );

        @Override
        public MapCodec<DynamicWoodCraftingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DynamicWoodCraftingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
