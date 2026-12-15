package atom.dynamicwood.recipe;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.component.ModDataComponents;
import atom.dynamicwood.config.DynamicWoodConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DynamicWoodCraftingRecipe extends CustomRecipe {
    public static final TagKey<Item> C_WOODEN_PLANKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "wooden_planks"));
    public static final TagKey<Item> C_PLANKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "planks"));
    public static final TagKey<Item> C_BOOKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "books"));
    public static final TagKey<Item> C_STICKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "sticks"));
    public static final TagKey<Item> C_WOOD_STICKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "wood_sticks"));
    public static final TagKey<Item> C_HONEYCOMBS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "honeycombs"));
    public static final TagKey<Item> C_WOODEN_SLABS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "wooden_slabs"));
    public static final TagKey<Item> C_BOOKSHELVES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "bookshelves"));

    public static final MapCodec<DynamicWoodCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.optionalFieldOf("target", "").forGetter(DynamicWoodCraftingRecipe::getTarget)
    ).apply(inst, DynamicWoodCraftingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DynamicWoodCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DynamicWoodCraftingRecipe::getTarget,
            DynamicWoodCraftingRecipe::new
    );

    public static final RecipeSerializer<DynamicWoodCraftingRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final String target;

    public DynamicWoodCraftingRecipe() {
        this("");
    }

    public DynamicWoodCraftingRecipe(String target) {
        super();
        this.target = (target != null) ? target : "";
    }

    public String getTarget() {
        return target;
    }

    private static boolean isOak(@Nullable Identifier woodId) {
        if (woodId == null) {
            return true;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        return woodId.getNamespace().equals("minecraft") && path.equals("oak_planks");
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

    private static boolean slabMatchesPlank(Identifier plankId, Identifier slabId) {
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
        return stack.is(Items.BOOKSHELF) || stack.is(DynamicWoodMod.BOOKSHELF_ITEM) || stack.is(C_BOOKSHELVES);
    }

    private static @Nullable Identifier slabToPlankId(Identifier slabId) {
        String path = slabId.getPath();
        if (path.endsWith("_slab")) {
            String prefix = path.substring(0, path.length() - "_slab".length());
            Identifier planksId = Identifier.fromNamespaceAndPath(slabId.getNamespace(), prefix + "_planks");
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
    public ItemStack assemble(CraftingInput input) {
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
                    Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                    if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("crafting_table") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                        return new ItemStack(Items.CRAFTING_TABLE);
                    }
                    ItemStack result = new ItemStack(DynamicWoodMod.CRAFTING_TABLE_ITEM);
                    result.set(ModDataComponents.WOOD_TYPE, woodId);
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
                    Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                    if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("bookshelf") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                        return new ItemStack(Items.BOOKSHELF);
                    }
                    ItemStack result = new ItemStack(DynamicWoodMod.BOOKSHELF_ITEM);
                    result.set(ModDataComponents.WOOD_TYPE, woodId);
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

        boolean allSticks = isStick(topLeft) && isStick(topRight)
                && isStick(midLeft) && isStick(midCenter) && isStick(midRight)
                && isStick(botLeft) && isStick(botRight);
        return allSticks;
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

        // Pattern 1: All 7 are planks
        if (isPlank(topLeft) && isPlank(topRight)
                && isPlank(midLeft) && isPlank(midCenter) && isPlank(midRight)
                && isPlank(botLeft) && isPlank(botRight)) {

            Item firstPlank = topLeft.getItem();
            boolean homogeneous = topRight.is(firstPlank) && midLeft.is(firstPlank)
                    && midCenter.is(firstPlank) && midRight.is(firstPlank)
                    && botLeft.is(firstPlank) && botRight.is(firstPlank);

            if (homogeneous) {
                Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
                if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("ladder") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                    return new ItemStack(Items.LADDER, 8);
                }
                ItemStack result = new ItemStack(DynamicWoodMod.LADDER_ITEM, 8);
                result.set(ModDataComponents.WOOD_TYPE, woodId);
                return result;
            } else {
                return new ItemStack(Items.LADDER, 8);
            }
        }

        // Pattern 2: 6 sticks + 1 plank in center
        if (isPlank(midCenter) && isStick(topLeft) && isStick(topRight)
                && isStick(midLeft) && isStick(midRight)
                && isStick(botLeft) && isStick(botRight)) {

            Identifier woodId = BuiltInRegistries.ITEM.getKey(midCenter.getItem());
            if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("ladder") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.LADDER, 4);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.LADDER_ITEM, 4);
            result.set(ModDataComponents.WOOD_TYPE, woodId);
            return result;
        }

        // Pattern 3: All 7 are sticks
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
            Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("chest") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.CHEST);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.CHEST_ITEM);
            result.set(ModDataComponents.WOOD_TYPE, woodId);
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
            Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            if (isOak(woodId) || !DynamicWoodConfig.isBlockEnabled("beehive") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                return new ItemStack(Items.BEEHIVE);
            }
            ItemStack result = new ItemStack(DynamicWoodMod.BEEHIVE_ITEM);
            result.set(ModDataComponents.WOOD_TYPE, woodId);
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
            Identifier woodId = BuiltInRegistries.ITEM.getKey(firstPlank);
            Identifier slabId = BuiltInRegistries.ITEM.getKey(topSlab.getItem());
            if (slabMatchesPlank(woodId, slabId)) {
                if (DynamicWoodMod.isSpruce(woodId) || !DynamicWoodConfig.isBlockEnabled("barrel") || DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                    return new ItemStack(Items.BARREL);
                }
                ItemStack result = new ItemStack(DynamicWoodMod.BARREL_ITEM);
                result.set(ModDataComponents.WOOD_TYPE, woodId);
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
            Identifier slabId = BuiltInRegistries.ITEM.getKey(firstSlab);
            Identifier woodId = slabToPlankId(slabId);
            if (woodId != null && !DynamicWoodMod.isSpruce(woodId)
                    && DynamicWoodConfig.isBlockEnabled("composter")
                    && !DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                ItemStack result = new ItemStack(DynamicWoodMod.COMPOSTER_ITEM);
                result.set(ModDataComponents.WOOD_TYPE, woodId);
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
            Identifier slabId = BuiltInRegistries.ITEM.getKey(firstSlab);
            Identifier woodId = slabToPlankId(slabId);
            if (woodId != null && !isOak(woodId)
                    && DynamicWoodConfig.isBlockEnabled("lectern")
                    && !DynamicWoodConfig.isPlankBlacklisted(woodId)) {
                ItemStack bookshelf = input.getItem(minX + 1, minY + 1);
                boolean bookshelfCompatible = !bookshelf.is(DynamicWoodMod.BOOKSHELF_ITEM)
                        || woodId.equals(bookshelf.get(ModDataComponents.WOOD_TYPE));
                if (bookshelfCompatible) {
                    ItemStack result = new ItemStack(DynamicWoodMod.LECTERN_ITEM);
                    result.set(ModDataComponents.WOOD_TYPE, woodId);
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
    public String group() {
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

    private static Ingredient tagIngredient(TagKey<Item> tag, Item fallback) {
        Optional<HolderSet.Named<Item>> set = BuiltInRegistries.ITEM.get(tag);
        if (set.isPresent() && set.get().size() > 0) {
            return Ingredient.of(set.get());
        }
        return Ingredient.of(fallback);
    }

    private static SlotDisplay tagSlotDisplay(TagKey<Item> tag, Item fallback) {
        Optional<HolderSet.Named<Item>> set = BuiltInRegistries.ITEM.get(tag);
        if (set.isPresent() && set.get().size() > 0) {
            return new SlotDisplay.TagSlotDisplay(set.get());
        }
        return new SlotDisplay.ItemSlotDisplay(fallback);
    }

    @Override
    public PlacementInfo placementInfo() {
        if (target.isEmpty()) {
            return PlacementInfo.NOT_PLACEABLE;
        }
        Optional<Ingredient> empty = Optional.empty();
        Optional<Ingredient> plank = Optional.of(tagIngredient(ItemTags.PLANKS, Items.OAK_PLANKS));
        Optional<Ingredient> slab = Optional.of(tagIngredient(ItemTags.WOODEN_SLABS, Items.OAK_SLAB));
        Optional<Ingredient> book = Optional.of(Ingredient.of(Items.BOOK));
        Optional<Ingredient> stick = Optional.of(Ingredient.of(Items.STICK));
        Optional<Ingredient> honeycomb = Optional.of(Ingredient.of(Items.HONEYCOMB));
        Optional<Ingredient> bookshelf = Optional.of(Ingredient.of(Items.BOOKSHELF, DynamicWoodMod.BOOKSHELF_ITEM));

        return switch (target) {
            case "crafting_table" -> PlacementInfo.createFromOptionals(List.of(
                    plank, plank,
                    plank, plank
            ));
            case "bookshelf" -> PlacementInfo.createFromOptionals(List.of(
                    plank, plank, plank,
                    book,  book,  book,
                    plank, plank, plank
            ));
            case "ladder" -> PlacementInfo.createFromOptionals(List.of(
                    stick, empty, stick,
                    stick, plank, stick,
                    stick, empty, stick
            ));
            case "ladder_planks" -> PlacementInfo.createFromOptionals(List.of(
                    plank, empty, plank,
                    plank, plank, plank,
                    plank, empty, plank
            ));
            case "chest" -> PlacementInfo.createFromOptionals(List.of(
                    plank, plank, plank,
                    plank, empty, plank,
                    plank, plank, plank
            ));
            case "beehive" -> PlacementInfo.createFromOptionals(List.of(
                    plank,     plank,     plank,
                    honeycomb, honeycomb, honeycomb,
                    plank,     plank,     plank
            ));
            case "barrel" -> PlacementInfo.createFromOptionals(List.of(
                    plank, slab,  plank,
                    plank, empty, plank,
                    plank, slab,  plank
            ));
            case "composter" -> PlacementInfo.createFromOptionals(List.of(
                    slab, empty, slab,
                    slab, empty, slab,
                    slab, slab,  slab
            ));
            case "lectern" -> PlacementInfo.createFromOptionals(List.of(
                    slab,  slab,      slab,
                    empty, bookshelf, empty,
                    empty, slab,      empty
            ));
            default -> PlacementInfo.NOT_PLACEABLE;
        };
    }

    private static @Nullable Item plankToSlabItem(Identifier plankId) {
        String path = plankId.getPath();
        if (path.endsWith("_planks")) {
            String prefix = path.substring(0, path.length() - "_planks".length());
            Identifier slabId = Identifier.fromNamespaceAndPath(plankId.getNamespace(), prefix + "_slab");
            if (BuiltInRegistries.ITEM.containsKey(slabId)) {
                return BuiltInRegistries.ITEM.getValue(slabId);
            }
        }
        return null;
    }

    private ShapedCraftingRecipeDisplay buildDisplayForVariant(
            SlotDisplay plank,
            SlotDisplay slab,
            SlotDisplay result,
            SlotDisplay station
    ) {
        SlotDisplay empty = SlotDisplay.Empty.INSTANCE;
        SlotDisplay book = new SlotDisplay.ItemSlotDisplay(Items.BOOK);
        SlotDisplay stick = new SlotDisplay.ItemSlotDisplay(Items.STICK);
        SlotDisplay honeycomb = new SlotDisplay.ItemSlotDisplay(Items.HONEYCOMB);
        SlotDisplay bookshelf = new SlotDisplay.Composite(List.of(
                new SlotDisplay.ItemSlotDisplay(Items.BOOKSHELF),
                new SlotDisplay.ItemSlotDisplay(DynamicWoodMod.BOOKSHELF_ITEM)
        ));

        int width = 3;
        int height = 3;
        List<SlotDisplay> grid = switch (target) {
            case "crafting_table" -> {
                width = 2; height = 2;
                yield List.of(
                        plank, plank,
                        plank, plank
                );
            }
            case "bookshelf" -> List.of(
                    plank, plank, plank,
                    book,  book,  book,
                    plank, plank, plank
            );
            case "ladder" -> List.of(
                    stick, empty, stick,
                    stick, plank, stick,
                    stick, empty, stick
            );
            case "ladder_planks" -> List.of(
                    plank, empty, plank,
                    plank, plank, plank,
                    plank, empty, plank
            );
            case "chest" -> List.of(
                    plank, plank, plank,
                    plank, empty, plank,
                    plank, plank, plank
            );
            case "beehive" -> List.of(
                    plank,     plank,     plank,
                    honeycomb, honeycomb, honeycomb,
                    plank,     plank,     plank
            );
            case "barrel" -> List.of(
                    plank, slab,  plank,
                    plank, empty, plank,
                    plank, slab,  plank
            );
            case "composter" -> List.of(
                    slab, empty, slab,
                    slab, empty, slab,
                    slab, slab,  slab
            );
            case "lectern" -> List.of(
                    slab,  slab,      slab,
                    empty, bookshelf, empty,
                    empty, slab,      empty
            );
            default -> List.of();
        };
        return new ShapedCraftingRecipeDisplay(width, height, grid, result, station);
    }

    @Override
    public List<RecipeDisplay> display() {
        if (target.isEmpty()) {
            return List.of();
        }
        Item vanillaItem;
        Item dynamicItem;
        String configKey = target;
        int count = 1;
        boolean spruceDefault = false;
        switch (target) {
            case "crafting_table" -> { vanillaItem = Items.CRAFTING_TABLE; dynamicItem = DynamicWoodMod.CRAFTING_TABLE_ITEM; }
            case "bookshelf"      -> { vanillaItem = Items.BOOKSHELF;      dynamicItem = DynamicWoodMod.BOOKSHELF_ITEM; }
            case "ladder"         -> { vanillaItem = Items.LADDER;         dynamicItem = DynamicWoodMod.LADDER_ITEM; count = 4; }
            case "ladder_planks"  -> { vanillaItem = Items.LADDER;         dynamicItem = DynamicWoodMod.LADDER_ITEM; count = 8; configKey = "ladder"; }
            case "chest"          -> { vanillaItem = Items.CHEST;          dynamicItem = DynamicWoodMod.CHEST_ITEM; }
            case "beehive"        -> { vanillaItem = Items.BEEHIVE;        dynamicItem = DynamicWoodMod.BEEHIVE_ITEM; }
            case "barrel"         -> { vanillaItem = Items.BARREL;         dynamicItem = DynamicWoodMod.BARREL_ITEM; spruceDefault = true; }
            case "composter"      -> { vanillaItem = Items.COMPOSTER;      dynamicItem = DynamicWoodMod.COMPOSTER_ITEM; spruceDefault = true; }
            case "lectern"        -> { vanillaItem = Items.LECTERN;        dynamicItem = DynamicWoodMod.LECTERN_ITEM; }
            default -> { return List.of(); }
        }

        SlotDisplay station = new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE);
        SlotDisplay anyPlank = tagSlotDisplay(ItemTags.PLANKS, Items.OAK_PLANKS);
        SlotDisplay anySlab = tagSlotDisplay(ItemTags.WOODEN_SLABS, Items.OAK_SLAB);

        List<RecipeDisplay> displays = new ArrayList<>();
        SlotDisplay defaultPlank = new SlotDisplay.ItemSlotDisplay(spruceDefault ? Items.SPRUCE_PLANKS : Items.OAK_PLANKS);
        SlotDisplay defaultSlab = new SlotDisplay.ItemSlotDisplay(spruceDefault ? Items.SPRUCE_SLAB : Items.OAK_SLAB);
        displays.add(buildDisplayForVariant(
                defaultPlank,
                defaultSlab,
                new SlotDisplay.ItemStackSlotDisplay(new ItemStackTemplate(vanillaItem, count)),
                station
        ));

        if (DynamicWoodConfig.isBlockEnabled(configKey)) {
            Optional<HolderSet.Named<Item>> planks = BuiltInRegistries.ITEM.get(ItemTags.PLANKS);
            if (planks.isPresent()) {
                for (Holder<Item> holder : planks.get()) {
                    Item plankItem = holder.value();
                    Identifier woodId = BuiltInRegistries.ITEM.getKey(plankItem);
                    if (woodId == null || DynamicWoodConfig.isPlankBlacklisted(woodId)) continue;
                    if (spruceDefault ? DynamicWoodMod.isSpruce(woodId) : isOak(woodId)) continue;
                    Item slabItem = plankToSlabItem(woodId);
                    if ((target.equals("composter") || target.equals("lectern")) && slabItem == null) continue;

                    ItemStack stack = new ItemStack(dynamicItem, count);
                    stack.set(ModDataComponents.WOOD_TYPE, woodId);
                    SlotDisplay plankDisp = new SlotDisplay.ItemSlotDisplay(plankItem);
                    SlotDisplay slabDisp = (slabItem != null) ? new SlotDisplay.ItemSlotDisplay(slabItem) : anySlab;
                    displays.add(buildDisplayForVariant(
                            plankDisp,
                            slabDisp,
                            new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(stack)),
                            station
                    ));
                }
            }
        }

        if (displays.isEmpty()) {
            displays.add(buildDisplayForVariant(
                    anyPlank,
                    anySlab,
                    new SlotDisplay.ItemStackSlotDisplay(new ItemStackTemplate(vanillaItem, count)),
                    station
            ));
        }
        return displays;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}
