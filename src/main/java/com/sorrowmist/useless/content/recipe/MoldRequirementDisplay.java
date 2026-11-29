package com.sorrowmist.useless.content.recipe;

import com.google.gson.JsonElement;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Groups identical predicates for display only, preserving the order of their first occurrence. */
public final class MoldRequirementDisplay {
    private MoldRequirementDisplay() {
    }

    public static List<Group> group(List<Ingredient> molds) {
        if (molds == null || molds.isEmpty()) return List.of();
        if (molds.size() == 1) {
            Ingredient mold = molds.get(0);
            return mold == null || mold.isEmpty() ? List.of() : List.of(new Group(mold));
        }
        Map<Object, Group> groups = new LinkedHashMap<>();
        for (Ingredient mold : molds) {
            if (mold == null || mold.isEmpty()) continue;
            Object key = displayKey(mold);
            Group group = groups.get(key);
            if (group == null) groups.put(key, new Group(mold));
            else group.count++;
        }
        return List.copyOf(groups.values());
    }

    private static Object displayKey(Ingredient mold) {
        try {
            JsonElement serialized = mold.toJson();
            if (serialized == null || serialized.isJsonNull()) return mold;
            if (mold.isVanilla()) {
                // Forge's vanilla Ingredient uses identity equality. Its item and tag alternatives
                // are an unordered union, not the current set of candidate item stacks.
                if (!serialized.isJsonArray()) return Set.of(serialized);
                Set<JsonElement> alternatives = new HashSet<>();
                for (JsonElement element : serialized.getAsJsonArray()) alternatives.add(element);
                return alternatives;
            }
            return new CustomKey(mold.getClass(), serialized);
        } catch (RuntimeException | LinkageError ignored) {
            // Some custom ingredients cannot serialize; do not infer equality from display items.
            return mold;
        }
    }

    private record CustomKey(Class<? extends Ingredient> type, JsonElement serialized) {
    }

    public static final class Group {
        private final Ingredient ingredient;
        private int count = 1;

        private Group(Ingredient ingredient) {
            this.ingredient = ingredient;
        }

        public Ingredient ingredient() {
            return ingredient;
        }

        public int count() {
            return count;
        }
    }
}
