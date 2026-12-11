package mythicbotany.recipe;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

/** Shared, non-mutating selectors for CraftTweaker recipe removal. */
public final class RecipeStackMatcher {
    private RecipeStackMatcher() {
    }

    public static boolean matches(ItemStack selector, ItemStack candidate, boolean compareCount) {
        if (selector == null || selector.isEmpty() || candidate == null || candidate.isEmpty()
                || selector.getItem() != candidate.getItem()) {
            return false;
        }
        if (selector.getMetadata() != OreDictionary.WILDCARD_VALUE
                && selector.getMetadata() != candidate.getMetadata()) {
            return false;
        }
        if (selector.hasTagCompound()
                && !ItemStack.areItemStackTagsEqual(selector, candidate)) {
            return false;
        }
        return !compareCount || selector.getCount() == candidate.getCount();
    }

    public static boolean sameStackMultiset(List<ItemStack> selectors, List<ItemStack> candidates,
                                            boolean compareCount) {
        return sameMultiset(selectors, candidates,
                (selector, candidate) -> matches(selector, candidate, compareCount));
    }

    public static <T> boolean sameMultiset(List<T> selectors, List<T> candidates,
                                           java.util.function.BiPredicate<T, T> matcher) {
        if (selectors == null || candidates == null || matcher == null
                || selectors.size() != candidates.size()) {
            return false;
        }
        int[] candidateMatches = new int[candidates.size()];
        java.util.Arrays.fill(candidateMatches, -1);
        for (int i = 0; i < selectors.size(); i++) {
            if (!assign(i, selectors, candidates, matcher, candidateMatches,
                    new boolean[candidates.size()])) {
                return false;
            }
        }
        return true;
    }

    private static <T> boolean assign(int selectorIndex, List<T> selectors, List<T> candidates,
                                     java.util.function.BiPredicate<T, T> matcher,
                                     int[] candidateMatches, boolean[] visited) {
        for (int i = 0; i < candidates.size(); i++) {
            if (visited[i] || !matcher.test(selectors.get(selectorIndex), candidates.get(i))) {
                continue;
            }
            visited[i] = true;
            if (candidateMatches[i] < 0 || assign(candidateMatches[i], selectors, candidates,
                    matcher, candidateMatches, visited)) {
                candidateMatches[i] = selectorIndex;
                return true;
            }
        }
        return false;
    }
}
