package com.sorrowmist.useless.content.recipe;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Assigns one item per mold requirement without consuming the hub's stacks. */
public final class MoldMatcher {
    private MoldMatcher() {
    }

    public static boolean matches(List<Ingredient> requirements, List<ItemStack> available) {
        return matches(requirements, sparseSlots(available));
    }

    /** Matches against a sparse, physical-slot-indexed mold map. */
    public static boolean matches(
            List<Ingredient> requirements, Map<Integer, ItemStack> available) {
        return prepare(available).matches(requirements);
    }

    /**
     * Builds a reusable matcher for one immutable mold-inventory snapshot. The prepared index is
     * useful when many patterns are checked against the same hub: concrete ingredients only visit
     * slots containing one of their possible items, and each ingredient's matching slots are
     * cached for the lifetime of this matcher.
     */
    public static PreparedMolds prepare(Map<Integer, ItemStack> available) {
        return new PreparedMolds(available);
    }

    public static final class PreparedMolds {
        private final Map<Integer, ItemStack> available;
        private final List<Integer> occupiedSlots;
        private final long totalMoldCount;
        private final Map<Item, List<Integer>> slotsByItem;
        private final Map<Ingredient, List<Integer>> matchingSlotsCache = new HashMap<>();

        private PreparedMolds(Map<Integer, ItemStack> available) {
            Map<Integer, ItemStack> normalized = new LinkedHashMap<>();
            long moldCount = 0L;
            if (available != null) {
                for (Map.Entry<Integer, ItemStack> entry : available.entrySet()) {
                    Integer slot = entry.getKey();
                    ItemStack mold = entry.getValue();
                    if (slot != null && slot >= 0 && mold != null && !mold.isEmpty()) {
                        normalized.put(slot, mold.copy());
                        moldCount += mold.getCount();
                    }
                }
            }
            this.available = Collections.unmodifiableMap(normalized);
            this.occupiedSlots = List.copyOf(normalized.keySet());
            this.totalMoldCount = moldCount;

            Map<Item, List<Integer>> indexed = new HashMap<>();
            for (Map.Entry<Integer, ItemStack> entry : normalized.entrySet()) {
                indexed.computeIfAbsent(entry.getValue().getItem(), ignored -> new ArrayList<>())
                        .add(entry.getKey());
            }
            indexed.replaceAll((ignored, slots) -> List.copyOf(slots));
            this.slotsByItem = Map.copyOf(indexed);
        }

        public boolean matches(List<Ingredient> requirements) {
            return matchesNormalized(normalizeRequirements(requirements));
        }

        private boolean matchesNormalized(List<Ingredient> requirements) {
            if (requirements.isEmpty()) return true;
            if (requirements.size() > totalMoldCount) return false;
            if (requirements.size() == 1) return !matchingSlots(requirements.get(0)).isEmpty();

            Assignment assignment = new Assignment(requirements.size());
            for (int requirement = 0; requirement < requirements.size(); requirement++) {
                if (!assignment.augment(requirements, requirement)) return false;
            }
            return true;
        }

        private final class Assignment {
            private final Int2ObjectOpenHashMap<IntArrayList> assignedBySlot = new Int2ObjectOpenHashMap<>();
            private final Int2IntOpenHashMap predecessor = new Int2IntOpenHashMap();
            private final int[] slotByRequirement;
            private final int[] positionInSlot;
            private final int[] queue;

            private Assignment(int requirementCount) {
                this.slotByRequirement = new int[requirementCount];
                this.positionInSlot = new int[requirementCount];
                this.queue = new int[requirementCount];
                predecessor.defaultReturnValue(-1);
            }

            private boolean augment(List<Ingredient> requirements, int root) {
                predecessor.clear();
                queue[0] = root;
                int tail = 1;
                for (int head = 0; head < tail; head++) {
                    int requirement = queue[head];
                    for (int slot : matchingSlots(requirements.get(requirement))) {
                        if (predecessor.putIfAbsent(slot, requirement) != -1) continue;
                        IntArrayList assigned = assignedBySlot.get(slot);
                        if (assigned == null) {
                            assigned = new IntArrayList(1);
                            assignedBySlot.put(slot, assigned);
                        }
                        if (assigned.size() < available.get(slot).getCount()) {
                            moveAlongPath(root, slot, assigned);
                            return true;
                        }
                        // A full slot is usable if any of its occupants can move to another slot.
                        // Every occupant is added at most once, since each belongs to one slot.
                        for (int index = 0; index < assigned.size(); index++) {
                            queue[tail++] = assigned.getInt(index);
                        }
                    }
                }
                return false;
            }

            private void moveAlongPath(int root, int slot, IntArrayList assigned) {
                int position = assigned.size();
                assigned.add(0); // reserve the free entry; subsequent entries can be replaced
                while (true) {
                    int requirement = predecessor.get(slot);
                    assigned.set(position, requirement);
                    int oldSlot = slotByRequirement[requirement];
                    int oldPosition = positionInSlot[requirement];
                    slotByRequirement[requirement] = slot;
                    positionInSlot[requirement] = position;
                    if (requirement == root) return;
                    slot = oldSlot;
                    position = oldPosition;
                    assigned = assignedBySlot.get(slot);
                }
            }
        }

        private List<Integer> matchingSlots(Ingredient requirement) {
            if (requirement == null || requirement.isEmpty()) return List.of();
            return matchingSlotsCache.computeIfAbsent(requirement, this::findMatchingSlots);
        }

        private List<Integer> findMatchingSlots(Ingredient requirement) {
            // Custom ingredients can accept items that are not present in getItems(), so their
            // predicate must retain the complete sparse-slot scan for correctness.
            if (!requirement.isVanilla()) return scanAll(requirement);

            ItemStack[] representatives;
            try {
                representatives = requirement.getItems();
            } catch (RuntimeException ignored) {
                return scanAll(requirement);
            }
            if (representatives == null || representatives.length == 0) {
                return scanAll(requirement);
            }

            Set<Integer> possibleSlots = new LinkedHashSet<>();
            for (ItemStack representative : representatives) {
                if (representative == null || representative.isEmpty()) continue;
                possibleSlots.addAll(slotsByItem.getOrDefault(
                        representative.getItem(), List.of()));
            }

            List<Integer> result = new ArrayList<>();
            for (int slot : possibleSlots) {
                ItemStack mold = available.get(slot);
                if (AdapterUtils.matchesMold(requirement, mold)) result.add(slot);
            }
            return List.copyOf(result);
        }

        private List<Integer> scanAll(Ingredient requirement) {
            List<Integer> result = new ArrayList<>();
            for (int slot : occupiedSlots) {
                if (AdapterUtils.matchesMold(requirement, available.get(slot))) result.add(slot);
            }
            return List.copyOf(result);
        }
    }

    /**
     * Returns true when a complete assignment exists that uses {@code availableSlot} for one of
     * the requirements. This is what makes the hub's physical slot order meaningful when several
     * recipes have identical processing inputs and outputs.
     */
    public static boolean matchesWithAnchor(
            List<Ingredient> requirements, List<ItemStack> available, int availableSlot) {
        return matchesWithAnchor(requirements, sparseSlots(available), availableSlot);
    }

    /**
     * Matches while requiring use of at least one item in the specified physical mold slot.
     */
    public static boolean matchesWithAnchor(
            List<Ingredient> requirements, Map<Integer, ItemStack> available, int availableSlot) {
        List<Ingredient> normalized = normalizeRequirements(requirements);
        if (normalized.isEmpty() || available == null || availableSlot < 0) return false;
        ItemStack anchor = available.get(availableSlot);
        if (anchor == null || anchor.isEmpty()) return false;

        PreparedMolds prepared = prepare(available);
        anchor = prepared.available.get(availableSlot);
        for (Ingredient requirement : normalized) {
            if (AdapterUtils.matchesMold(requirement, anchor)) {
                // If a complete assignment leaves the anchor unused, it has spare capacity:
                // moving this requirement to it preserves the complete assignment.
                return prepared.matchesNormalized(normalized);
            }
        }
        return false;
    }

    /** Creates an insertion-ordered map containing only non-empty physical mold slots. */
    public static Map<Integer, ItemStack> sparseSlots(List<ItemStack> available) {
        if (available == null || available.isEmpty()) return Map.of();
        Map<Integer, ItemStack> result = new LinkedHashMap<>();
        for (int slot = 0; slot < available.size(); slot++) {
            ItemStack mold = available.get(slot);
            if (mold != null && !mold.isEmpty()) result.put(slot, mold);
        }
        return Collections.unmodifiableMap(result);
    }

    public static List<Ingredient> normalizeRequirements(List<Ingredient> requirements) {
        if (requirements == null || requirements.isEmpty()) return List.of();
        List<Ingredient> normalized = new ArrayList<>(requirements.size());
        for (Ingredient requirement : requirements) {
            if (requirement != null && !requirement.isEmpty()) normalized.add(requirement);
        }
        return List.copyOf(normalized);
    }
}
