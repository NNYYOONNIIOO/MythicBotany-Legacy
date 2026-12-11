package mythicbotany.recipe;

import mythicbotany.registry.ModItems;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A one-input, one-output recipe processed by a Yggdrasil branch. */
public final class YggdrasilBranchRecipe {
    public static final int MANA_PER_TICK = 10;
    public static final int DEFAULT_MANA = 6000;
    public interface RecipeListener {
        void onRecipeAdded(YggdrasilBranchRecipe recipe);
    }

    private static final List<YggdrasilBranchRecipe> RECIPES = new ArrayList<>();
    private static final List<YggdrasilBranchRecipe> DEFAULT_RECIPES = new ArrayList<>();
    private static final List<RecipeListener> LISTENERS = new ArrayList<>();
    private static boolean defaultsRegistered;

    private final ItemStack input;
    private final ItemStack output;
    private final int mana;

    private YggdrasilBranchRecipe(ItemStack input, ItemStack output, int mana) {
        this.input = input.copy();
        this.input.setCount(1);
        this.output = output.copy();
        this.mana = Math.max(0, mana);
    }

    public static synchronized void registerDefaults() {
        if (defaultsRegistered) {
            return;
        }
        defaultsRegistered = true;
        registerDefault(new ItemStack(ModItems.gjallarHornEmpty),
                new ItemStack(ModItems.gjallarHornFull), DEFAULT_MANA);
    }

    public static synchronized void register(ItemStack input, ItemStack output, int mana) {
        registerInternal(input, output, mana, false);
    }

    private static synchronized void registerDefault(ItemStack input, ItemStack output, int mana) {
        registerInternal(input, output, mana, true);
    }

    private static void registerInternal(ItemStack input, ItemStack output, int mana,
                                         boolean defaultRecipe) {
        if (input == null || input.isEmpty() || output == null || output.isEmpty()) {
            return;
        }
        YggdrasilBranchRecipe recipe = new YggdrasilBranchRecipe(input, output, mana);
        for (int i = 0; i < RECIPES.size(); i++) {
            if (RECIPES.get(i).sameInput(recipe.input)) {
                RECIPES.set(i, recipe);
                if (defaultRecipe) {
                    DEFAULT_RECIPES.add(recipe);
                }
                notifyListeners(recipe);
                return;
            }
        }
        RECIPES.add(recipe);
        if (defaultRecipe) {
            DEFAULT_RECIPES.add(recipe);
        }
        notifyListeners(recipe);
    }

    public static synchronized void addListener(RecipeListener listener) {
        if (listener == null || LISTENERS.contains(listener)) {
            return;
        }
        LISTENERS.add(listener);
        for (YggdrasilBranchRecipe recipe : RECIPES) {
            listener.onRecipeAdded(recipe);
        }
    }

    private static void notifyListeners(YggdrasilBranchRecipe recipe) {
        for (RecipeListener listener : new ArrayList<>(LISTENERS)) {
            listener.onRecipeAdded(recipe);
        }
    }

    public static YggdrasilBranchRecipe find(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        for (int i = RECIPES.size() - 1; i >= 0; i--) {
            YggdrasilBranchRecipe recipe = RECIPES.get(i);
            if (recipe.matchesInput(stack)) {
                return recipe;
            }
        }
        return null;
    }

    private boolean sameInput(ItemStack stack) {
        return input.getItem() == stack.getItem()
                && (input.getMetadata() == 32767 || input.getMetadata() == stack.getMetadata())
                && (!input.hasTagCompound() || ItemStack.areItemStackTagsEqual(input, stack));
    }

    public boolean matchesInput(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getCount() >= input.getCount()
                && sameInput(stack);
    }

    public ItemStack getInput() {
        return input.copy();
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public int getMana() {
        return mana;
    }

    public int getTicks() {
        return Math.max(1, (mana + MANA_PER_TICK - 1) / MANA_PER_TICK);
    }

    public int getManaForProgress(int progress) {
        return Math.max(0, Math.min(MANA_PER_TICK, mana - progress * MANA_PER_TICK));
    }

    public static List<YggdrasilBranchRecipe> getRecipes() {
        return Collections.unmodifiableList(new ArrayList<>(RECIPES));
    }

    public static synchronized int removeByOutput(ItemStack output) {
        registerDefaults();
        if (output == null || output.isEmpty()) {
            return 0;
        }
        return removeMatching(recipe -> RecipeStackMatcher.matches(output, recipe.output, false));
    }

    public static synchronized int removeByInput(ItemStack input) {
        registerDefaults();
        if (input == null || input.isEmpty()) {
            return 0;
        }
        return removeMatching(recipe -> RecipeStackMatcher.matches(input, recipe.input, false));
    }

    public static synchronized int removeByInputAndOutput(ItemStack input, ItemStack output) {
        registerDefaults();
        if (input == null || input.isEmpty() || output == null || output.isEmpty()) {
            return 0;
        }
        return removeMatching(recipe -> RecipeStackMatcher.matches(input, recipe.input, false)
                && RecipeStackMatcher.matches(output, recipe.output, false));
    }

    public static synchronized int removeAllRecipes() {
        registerDefaults();
        int count = RECIPES.size();
        RECIPES.clear();
        return count;
    }

    private static int removeMatching(java.util.function.Predicate<YggdrasilBranchRecipe> predicate) {
        int removed = 0;
        for (int i = RECIPES.size() - 1; i >= 0; i--) {
            if (predicate.test(RECIPES.get(i))) {
                RECIPES.remove(i);
                removed++;
            }
        }
        return removed;
    }

    /** Recipes shipped by MythicBotany itself; CraftTweaker additions are excluded. */
    public static List<YggdrasilBranchRecipe> getDefaultRecipes() {
        return Collections.unmodifiableList(new ArrayList<>(DEFAULT_RECIPES));
    }

    public static YggdrasilBranchRecipe getRecipe(int index) {
        return index >= 0 && index < RECIPES.size() ? RECIPES.get(index) : null;
    }

    public static int indexOf(YggdrasilBranchRecipe recipe) {
        return recipe == null ? -1 : RECIPES.indexOf(recipe);
    }
}
