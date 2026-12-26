package onl.tesseract.lib.util;

import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class UtilInventoryTest {

    private static final int OFF_HAND_SLOT = 40;
    private static final int INVENTORY_SIZE = 41;

    /** Comme un filtre qui lit les métadonnées, il ne supporte pas l'item vide d'une case vide. */
    private static final Predicate<ItemStack> IS_SEARCHED_ITEM = item -> {
        assertFalse(item.isEmpty(), "Le filtre a reçu un item vide");
        return true;
    };

    private final ItemStack[] contents = new ItemStack[INVENTORY_SIZE];
    private final PlayerInventory inventory = createInventory(contents);

    @Test
    void countItems_ignoresAnEmptyOffHand() {
        // given
        contents[0] = new FakeItemStack(25);

        // when
        int count = Util.countItems(inventory, IS_SEARCHED_ITEM);

        // then
        assertEquals(25, count);
    }

    @Test
    void countItems_countsTheOffHandOnce() {
        // given
        contents[0] = new FakeItemStack(5);
        contents[OFF_HAND_SLOT] = new FakeItemStack(16);

        // when
        int count = Util.countItems(inventory, IS_SEARCHED_ITEM);

        // then
        assertEquals(21, count);
    }

    @Test
    void removeItems_ignoresAnEmptyOffHandWhenItemsAreMissing() {
        // given
        contents[0] = new FakeItemStack(5);

        // when
        int removed = Util.removeItems(inventory, IS_SEARCHED_ITEM, 8);

        // then
        assertEquals(5, removed);
        assertNull(contents[0]);
    }

    @Test
    void removeItems_removesFromTheOffHand() {
        // given
        contents[0] = new FakeItemStack(5);
        contents[OFF_HAND_SLOT] = new FakeItemStack(16);

        // when
        int removed = Util.removeItems(inventory, IS_SEARCHED_ITEM, 8);

        // then
        assertEquals(8, removed);
        assertNull(contents[0]);
        assertEquals(13, contents[OFF_HAND_SLOT].getAmount());
    }

    /**
     * Inventaire de joueur comme sur un serveur : le contenu inclut la seconde main, une case vide y vaut
     * {@code null}, mais la seconde main lue seule donne un item vide.
     */
    private static PlayerInventory createInventory(ItemStack[] contents) {
        return (PlayerInventory) Proxy.newProxyInstance(PlayerInventory.class.getClassLoader(), new Class<?>[]{PlayerInventory.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getContents" -> contents.clone();
                    case "getItemInOffHand" -> getOffHand(contents);
                    case "getItem" -> arguments[0] == EquipmentSlot.OFF_HAND ? getOffHand(contents) : contents[(int) arguments[0]];
                    case "setItem" -> {
                        contents[arguments[0] == EquipmentSlot.OFF_HAND ? OFF_HAND_SLOT : (int) arguments[0]] = (ItemStack) arguments[1];
                        yield null;
                    }
                    case "clear" -> {
                        contents[(int) arguments[0]] = null;
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private static ItemStack getOffHand(ItemStack[] contents) {
        return contents[OFF_HAND_SLOT] == null ? new FakeItemStack(0) : contents[OFF_HAND_SLOT];
    }

    /** Un vrai {@link ItemStack} a besoin d'un serveur lancé. */
    private static final class FakeItemStack extends ItemStack {
        private int amount;

        private FakeItemStack(int amount) {
            this.amount = amount;
        }

        @Override
        public int getAmount() {
            return amount;
        }

        @Override
        public void setAmount(int amount) {
            this.amount = amount;
        }

        @Override
        public boolean isEmpty() {
            return amount == 0;
        }
    }
}
