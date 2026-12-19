package com.sorrowmist.useless.compat.jei;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.integration.modules.jei.transfer.EncodePatternTransferHandler;
import appeng.integration.modules.jeirei.EncodingHelper;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.moakiee.ae2lt.integration.useless.UselessModClientTransfer;
import com.moakiee.ae2lt.menu.TianshuPatternEncodingTermMenu;
import com.moakiee.ae2lt.menu.TianshuWirelessPatternEncodingTermMenu;
import com.sorrowmist.useless.compat.forge1201.network.PacketDistributor;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeFingerprint;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.LongSizedFluidIngredient;
import com.sorrowmist.useless.network.SelectOmniversalPatternRecipePacket;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Transfers an alloy furnace recipe from JEI into AE2's pattern encoding terminal.
 *
 * <p>Registering this for {@link AdvancedAlloyFurnaceRecipeCategory#TYPE} takes precedence over
 * ae2jeiintegration's universal encode handler, which JEI only consults when no category-specific
 * handler matches the open menu. That is what makes the omniversal pattern exclusive to this
 * category: every other JEI page still goes through the universal handler and yields a plain
 * processing pattern.
 *
 * <p>The transfer itself is the same as AE2's — fill the terminal's fake slots and let the player
 * press encode — except that the picked recipe's identity is sent to the server first. Only that
 * identity carries the mold, which no combination of terminal slots can express, and several
 * recipes may share their inputs and outputs while differing only by mold. Recording the click
 * instead of guessing from the slots is what lets the player name the exact recipe they want.
 *
 * <p>JEI looks handlers up by the menu's exact class, so subclassed terminals (ae2wtlib's wireless
 * one) need their own instance; hence the menu class and type are constructor arguments rather than
 * constants, matching how ae2jeiintegration registers its encode handler twice.
 */
public final class OmniversalPatternJeiTransferHandler<T extends PatternEncodingTermMenu>
        implements IRecipeTransferHandler<T, AlloyFurnaceRecipeCatalog.Entry> {
    private final Class<T> menuClass;
    private final MenuType<T> menuType;
    private final IRecipeTransferHandlerHelper helper;

    public OmniversalPatternJeiTransferHandler(
            Class<T> menuClass, MenuType<T> menuType, IRecipeTransferHandlerHelper helper) {
        this.menuClass = menuClass;
        this.menuType = menuType;
        this.helper = helper;
    }

    @Override
    public Class<? extends T> getContainerClass() {
        return menuClass;
    }

    @Override
    public Optional<MenuType<T>> getMenuType() {
        return Optional.of(menuType);
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<AlloyFurnaceRecipeCatalog.Entry> getRecipeType() {
        return AdvancedAlloyFurnaceRecipeCategory.TYPE;
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(
            T menu,
            AlloyFurnaceRecipeCatalog.Entry entry,
            IRecipeSlotsView recipeSlots,
            Player player,
            boolean maxTransfer,
            boolean doTransfer) {
        return transferOmniversalRecipe(menu, entry, recipeSlots, player, maxTransfer, doTransfer, this.helper);
    }

    /**
     * Transfers a selected alloy-furnace recipe through any AE2 pattern-encoding menu, including optional terminals
     * that subclass the base menu and register their own exact JEI container type.
     *
     * @param menu active AE2-compatible pattern encoding menu
     * @param recipe exact JEI recipe selection whose identity includes the mold
     * @param recipeSlots displayed JEI slots for the selected recipe
     * @param player player requesting the transfer
     * @param maxTransfer whether JEI requested a maximum transfer
     * @param doTransfer whether JEI is performing rather than simulating the transfer
     * @param helper JEI error factory for the active registration
     * @return a user-facing transfer error, or {@code null} when the transfer succeeds
     */
    public static @Nullable IRecipeTransferError transferOmniversalRecipe(
            PatternEncodingTermMenu menu,
            AlloyFurnaceRecipeCatalog.Entry entry,
            IRecipeSlotsView recipeSlots,
            Player player,
            boolean maxTransfer,
            boolean doTransfer,
            IRecipeTransferHandlerHelper helper) {
        AlloyFurnaceRecipeCatalog.Entry selected = HostileNetworksJeiRecipes.selected(entry, recipeSlots);
        if (selected == null) {
            return helper.createUserErrorWithTooltip(Component.translatable("jei.useless_mod.hnn.invalid_selection"));
        }
        var mods = ModList.get();
        if (mods != null && mods.isLoaded("ae2lt") && Tianshu.matches(menu)) {
            return Tianshu.transfer(menu, selected, recipeSlots, player, maxTransfer, doTransfer, helper);
        }
        AdvancedAlloyFurnaceRecipe recipe = selected.recipe();
        List<List<GenericStack>> inputs = inputOptions(recipe);
        List<GenericStack> outputs = outputs(recipe);
        if (inputs == null || outputs == null || inputs.isEmpty() || outputs.isEmpty()) {
            return helper.createInternalError();
        }
        // AE2 merges repeated inputs before filling the slots, so this can reject a recipe that would
        // just barely have fit. Refusing up front beats transferring a truncated recipe, which the
        // server would reject anyway and leave as a plain pattern with no explanation.
        if (inputs.size() > menu.getProcessingInputSlots().length
                || outputs.size() > menu.getProcessingOutputSlots().length) {
            return helper.createUserErrorWithTooltip(
                    Component.translatable("gui.useless_mod.omniversal_pattern.too_many_slots"));
        }
        if (!doTransfer) {
            return null;
        }

        // Sent before the slot contents so the pick is on record by the time the server sees the
        // encoded pattern, including when a helper mod encodes it automatically on the same tick.
        selectRecipe(menu, selected, player.level());
        com.sorrowmist.useless.compat.eaep.ExtendedAEPlusJeiCompat.presetAlloyFurnaceSearchKey();
        EncodingHelper.encodeProcessingRecipe(menu, inputs, outputs);
        return null;
    }

    static final class Tianshu {
        static void register(IRecipeTransferRegistration registration) {
            var helper = registration.getTransferHelper();
            registration.addRecipeTransferHandler(
                    new OmniversalPatternJeiTransferHandler<>(
                            TianshuPatternEncodingTermMenu.class, TianshuPatternEncodingTermMenu.TYPE, helper
                    ),
                    AdvancedAlloyFurnaceRecipeCategory.TYPE
            );
            if (ModList.get().isLoaded("ae2wtlib")) {
                registration.addRecipeTransferHandler(
                        new OmniversalPatternJeiTransferHandler<>(
                                TianshuWirelessPatternEncodingTermMenu.class,
                                TianshuWirelessPatternEncodingTermMenu.TYPE,
                                helper
                        ),
                        AdvancedAlloyFurnaceRecipeCategory.TYPE
                );
            }
        }

        static boolean matches(PatternEncodingTermMenu menu) {
            return menu instanceof TianshuPatternEncodingTermMenu;
        }

        static @Nullable IRecipeTransferError transfer(
                PatternEncodingTermMenu menu,
                AlloyFurnaceRecipeCatalog.Entry entry,
                IRecipeSlotsView slots,
                Player player,
                boolean maxTransfer,
                boolean doTransfer,
                IRecipeTransferHandlerHelper helper
        ) {
            var terminal = (TianshuPatternEncodingTermMenu) menu;
            var pattern = UselessModClientTransfer.prepare(terminal, entry);
            if (pattern.isEmpty()) {
                return helper.createUserErrorWithTooltip(Component.translatable("ae2lt.tianshu.omniversal.invalid"));
            }
            if (!doTransfer) {
                var handler = new EncodePatternTransferHandler<>(
                        TianshuPatternEncodingTermMenu.TYPE, TianshuPatternEncodingTermMenu.class, helper
                );
                return handler.transferRecipe(terminal, entry, slots, player, maxTransfer, false);
            }

            terminal.selectOmniversalPattern(pattern);
            if (Screen.hasAltDown()) {
                terminal.encodeAndUploadDirectly();
            }
            return null;
        }
    }

    /** Records an explicit recipe-viewer selection before AE2 fills the terminal slots. */
    public static void selectRecipe(
            PatternEncodingTermMenu menu, AlloyFurnaceRecipeCatalog.Entry entry,
            net.minecraft.world.level.Level level) {
        PacketDistributor.sendToServer(new SelectOmniversalPatternRecipePacket(
                menu.containerId, entry.recipe().id(),
                AlloyFurnaceRecipeFingerprint.create(entry.recipe(), level.registryAccess()),
                entry.sourceId()));
    }

    /**
     * One entry per input, each listing the interchangeable stacks that satisfy it so AE2 can encode
     * whichever the player's network actually stocks. Ordered like
     * {@link com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternEncoding#createProcessingPattern}
     * so the encoded slots line up with the recipe the server validates them against.
     */
    @Nullable
    public static List<List<GenericStack>> inputOptions(AdvancedAlloyFurnaceRecipe recipe) {
        if (recipe == null) return null;
        List<List<GenericStack>> inputs = new ArrayList<>();
        for (CountedIngredient input : recipe.inputs()) {
            if (input == null || input.count() <= 0 || input.ingredient() == null) return null;
            List<GenericStack> options = new ArrayList<>();
            for (ItemStack option : input.ingredient().getItems()) {
                if (option == null || option.isEmpty()) continue;
                AEItemKey key = AEItemKey.of(option);
                if (key != null) options.add(new GenericStack(key, input.count()));
            }
            if (options.isEmpty()) {
                ItemStack representative = AdapterUtils.itemRepresentative(input.ingredient());
                AEItemKey key = representative == null ? null : AEItemKey.of(representative);
                if (key != null) options.add(new GenericStack(key, input.count()));
            }
            if (options.isEmpty()) return null;
            inputs.add(List.copyOf(options));
        }
        for (LongSizedFluidIngredient input : recipe.inputFluids()) {
            if (input == null || input.ingredient() == null || input.ingredient().isEmpty()
                    || input.amount() <= 0) return null;
            List<GenericStack> options = new ArrayList<>();
            for (FluidStack option : input.getRepresentatives()) {
                if (option == null || option.isEmpty()) continue;
                AEFluidKey key = AEFluidKey.of(option);
                if (key != null) options.add(new GenericStack(key, input.amount()));
            }
            if (options.isEmpty()) {
                FluidStack representative = AdapterUtils.fluidRepresentative(
                        input.ingredient(), 1);
                AEFluidKey key = representative == null ? null : AEFluidKey.of(representative);
                if (key != null) options.add(new GenericStack(key, input.amount()));
            }
            if (options.isEmpty()) return null;
            inputs.add(List.copyOf(options));
        }
        for (GenericStack stack : recipe.keyInputs()) {
            if (stack == null || stack.what() == null || stack.amount() <= 0L) return null;
            inputs.add(List.of(stack));
        }
        return inputs;
    }

    /** Canonical item, fluid and AE-key outputs, also used by the native EMI encoder. */
    @Nullable
    public static List<GenericStack> outputs(AdvancedAlloyFurnaceRecipe recipe) {
        if (recipe == null) return null;
        List<GenericStack> outputs = new ArrayList<>();
        for (ItemStack stack : recipe.outputs()) {
            if (stack == null || stack.isEmpty() || stack.getCount() <= 0) return null;
            GenericStack output = GenericStack.fromItemStack(stack);
            if (output == null || output.what() == null || output.amount() <= 0L) return null;
            outputs.add(output);
        }
        for (FluidStack stack : recipe.outputFluids()) {
            if (stack == null || stack.isEmpty() || stack.getAmount() <= 0) return null;
            GenericStack output = GenericStack.fromFluidStack(stack);
            if (output == null || output.what() == null || output.amount() <= 0L) return null;
            outputs.add(output);
        }
        for (GenericStack stack : recipe.keyOutputs()) {
            if (stack == null || stack.what() == null || stack.amount() <= 0L) return null;
            outputs.add(stack);
        }
        return outputs;
    }
}
