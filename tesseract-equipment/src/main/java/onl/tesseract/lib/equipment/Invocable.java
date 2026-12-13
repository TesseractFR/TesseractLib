package onl.tesseract.lib.equipment;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.persistantcontainer.NamedspacedKeyProvider;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class Invocable {

    private final UUID playerUUID;
    private boolean invoked;
    private int handSlot;
    private @Nullable ItemStack item;

    protected Invocable(@NotNull UUID playerUUID) {
        this(playerUUID, false, -1);
    }

    protected Invocable(@NotNull UUID playerUUID, boolean invoked) {
        this(playerUUID, invoked, -1);
    }

    protected Invocable(@NotNull UUID playerUUID, boolean invoked, int handSlot) {
        this.playerUUID = playerUUID;
        this.invoked = invoked;
        this.handSlot = handSlot;
    }

    public @NotNull UUID getPlayerUUID() {
        return playerUUID;
    }

    public boolean isInvoked() {
        return invoked;
    }

    public void setInvoked(boolean invoked) {
        this.invoked = invoked;
    }

    public int getHandSlot() {
        return handSlot;
    }

    public void setHandSlot(int handSlot) {
        this.handSlot = handSlot;
    }

    public abstract @NotNull EquipmentSlot getSlotType();

    public @NotNull String getUniqueName() {
        return getClass().getSimpleName();
    }

    /**
     * Does this invocable excludes other invocables when invoked
     */
    public boolean getExcludeOthers() {
        return true;
    }

    public abstract void onUninvoke(@NotNull Player player, boolean manuelRemoval);

    public abstract void onInvoke(@NotNull Player player, boolean manuelInvocation);

    /**
     * Called when the item is clicked in the inventory.
     *
     * @param event Event of the interaction
     */
    public abstract void useInInventory(@NotNull InventoryClickEvent event);

    /**
     * Called when an offHand or mainHand invocable is used.
     *
     * @param event Event of the interaction.
     */
    public abstract void use(@NotNull PlayerInteractEvent event);

    /**
     * Create the item shown in the player's inventory and invocation menu.
     *
     * @return Newly constructed item stack
     * @see Invocable#updateItem(boolean)
     * @see Invocable#getItem()
     */
    protected abstract @NotNull ItemStack createItem();

    public int getInvocationPower() {
        return 0;
    }

    public @Nullable Menu subMenu() {
        return null;
    }

    /**
     * Returns the itemStack this invocable represents. Constructs the item if no item is in cache
     *
     * @return Itemstack of this invokable
     */
    public @NotNull ItemStack getItem() {
        if (item != null) return item;
        return updateItem(false);
    }

    public void onItemHeld() {
    }

    public void onItemUnHeld() {
    }

    /**
     * Update the item in cache by calling {@link Invocable#createItem()}
     *
     * @param updateInInventory If true, the player's inventory will be searched to replace the item if invoked
     */
    protected @NotNull ItemStack updateItem(boolean updateInInventory) {
        ItemStack newItem = createItem();
        ItemMeta meta = newItem.getItemMeta();
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        NamespacedKey key = ServiceContainer.get(NamedspacedKeyProvider.class).get("invocable_name");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, getUniqueName());
        newItem.setItemMeta(meta);
        if (getInvocationPower() > 0) {
            List<Component> currentLore = meta.lore();
            List<Component> lore = new ItemLoreBuilder()
                    .appendLines(currentLore != null ? currentLore : List.of())
                    .newline(2)
                    .append("Puissance d'invocation : ", NamedTextColor.GRAY)
                    .append(String.valueOf(getInvocationPower()), NamedTextColor.YELLOW)
                    .get();
            newItem.lore(lore);
        }
        this.item = newItem;
        if (updateInInventory) updateItemInInventory();
        return newItem;
    }

    /**
     * Updates the item instance of this invocable in the inventory, to match the new item model.
     */
    public void updateItemInInventory() {
        if (!isInvoked()) return;
        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) return;
        PlayerInventory inv = player.getInventory();
        if (getSlotType() != EquipmentSlot.HAND)
            inv.setItem(getSlotType(), item);
        else if (getHandSlot() != -1)
            inv.setItem(getHandSlot(), item);
        else
            inv.setItem(EquipmentSlot.OFF_HAND, item);
    }
}
