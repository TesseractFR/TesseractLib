package onl.tesseract.lib.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class InventoryUtil {
    protected  InventoryUtil() {
    }

    public static int countItems(Inventory inv, Predicate<ItemStack> predicate) {
        Stream<ItemStack> items = Arrays.stream(inv.getStorageContents());
        if (inv instanceof PlayerInventory playerInventory) {
            items = Stream.concat(items, Stream.of(playerInventory.getItemInOffHand()));
        }
        return items.filter(Objects::nonNull)
                .filter(item -> !item.isEmpty())
                .filter(predicate)
                .mapToInt(ItemStack::getAmount)
                .sum();
    }

    /**
     * Retire des items acceptés par un filtre, dans le stockage puis dans la seconde main d'un joueur.
     *
     * @param inv       inventaire à modifier
     * @param predicate filtre des items à retirer
     * @param count     nombre d'items à retirer
     * @return le nombre d'items réellement retirés
     */
    public static int removeItems(Inventory inv, Predicate<ItemStack> predicate, int count) {
        int remaining = count;
        ItemStack[] contents = inv.getStorageContents();
        for (int slot = 0; slot < contents.length; slot++) {
            int taken = amountToTake(contents[slot], predicate, remaining);
            if (taken > 0) {
                inv.setItem(slot, contents[slot].subtract(taken));
                remaining -= taken;
            }
        }
        if (inv instanceof PlayerInventory playerInventory) {
            ItemStack offHand = playerInventory.getItemInOffHand();
            int taken = amountToTake(offHand, predicate, remaining);
            if (taken > 0) {
                playerInventory.setItemInOffHand(offHand.subtract(taken));
                remaining -= taken;
            }
        }
        return count - remaining;
    }

    /**
     * Calcule combien d'items prendre dans une pile.
     *
     * @param item      pile à examiner, {@code null} pour une case vide
     * @param predicate filtre des items à retirer
     * @param remaining quantité qu'il reste à retirer
     * @return la quantité à prendre, 0 si la pile ne convient pas
     */
    private static int amountToTake(ItemStack item, Predicate<ItemStack> predicate, int remaining) {
        if (remaining <= 0 || item == null || item.isEmpty() || !predicate.test(item))
            return 0;
        return Math.min(item.getAmount(), remaining);
    }
}
