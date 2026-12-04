package onl.tesseract.lib.equipment;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.Tick;
import onl.tesseract.lib.chat.ChatFormats;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Iterator;
import java.util.Objects;

public class EquipmentEventHandler implements Listener {

    private final EquipmentService service;

    public EquipmentEventHandler(EquipmentService service) {
        this.service = service;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        // When the player dies, keep all invokable objects
        Iterator<ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack drop = iterator.next();
            if (service.isInvocable(drop)) {
                // Remove from dropped items
                iterator.remove();
                event.getItemsToKeep().add(drop);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (movedInvocableWithHotbarKey(event, player) || movedInvocableWithOffHandSwap(event, player)) {
            event.setCancelled(true);
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null) return;
        // Check that it is a invokable item
        if (!service.isInvocable(item)) return;
        event.setCancelled(true);

        ServiceContainer.get(TaskScheduler.class).runLater(new Tick(1), () -> {
            Invocable invocable = service.asInvocable(player, item);
            if (invocable == null) return;
            // If shift click, uninvoke it
            if (event.isShiftClick()) {
                service.uninvoke(player, invocable);
                player.sendMessage(ChatFormats.EQUIPMENT
                        .append(Component.text("Équipement désinvoqué. Vous pouvez ré-invoquer un équipement via "))
                        .append(Component.text("/equipement", NamedTextColor.GOLD)));
            } else if (invocable.getSlotType() == EquipmentSlot.HAND) {
                Menu subMenu = invocable.subMenu();
                if (event.getClick() == ClickType.RIGHT || subMenu == null) {
                    EquipmentMenu menu = new EquipmentMenu(player, service);
                    menu.mainHandInvocationMenu(invocable, player);
                } else {
                    subMenu.open(player);
                }
            } else {
                invocable.useInInventory(event);
            }
        });
    }

    private boolean movedInvocableWithOffHandSwap(InventoryClickEvent event, Player player) {
        return event.getClick() == ClickType.SWAP_OFFHAND
                && (service.isInvocable(event.getCursor())
                || service.isInvocable(player.getInventory().getItemInOffHand()));
    }

    private boolean movedInvocableWithHotbarKey(InventoryClickEvent event, Player player) {
        return event.getClick() == ClickType.NUMBER_KEY
                && (service.isInvocable(event.getCursor())
                || service.isInvocable(player.getInventory().getItem(event.getHotbarButton())));
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (!event.hasItem()) return;
        ItemStack item = Objects.requireNonNull(event.getItem());
        Invocable invocable = service.asInvocable(event.getPlayer(), item);
        if (invocable == null) return;
        invocable.use(event);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void hanging(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Hanging
                && service.isInvocable(event.getPlayer().getInventory().getItem(event.getHand())))
            event.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        // Check that it is a invokable item
        if (service.isInvocable(item))
            event.setCancelled(true);
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        ItemStack main = event.getMainHandItem();
        ItemStack off = event.getOffHandItem();
        if (service.isInvocable(main))
            onSwapHandler(event, main, -1);
        if (service.isInvocable(off))
            onSwapHandler(event, off, event.getPlayer().getInventory().getHeldItemSlot());
    }

    /**
     * Change the known hand slot of the invocable when swapped to/from offhand, or cancel the event if the invocable
     * excludes others
     */
    private void onSwapHandler(PlayerSwapHandItemsEvent event, ItemStack invocableItem, int destinationSlot) {
        Invocable invocable = service.asInvocable(event.getPlayer(), invocableItem);
        if (invocable != null && invocable.getExcludeOthers()) {
            event.setCancelled(true);
        } else if (invocable != null) {
            invocable.setHandSlot(destinationSlot);
        }
    }

    /**
     * Uninvoke invocables when player leaves
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Remove the invocable when the player leaves
        Equipment equipment = service.getEquipment(event.getPlayer().getUniqueId());
        PlayerInventory inventory = event.getPlayer().getInventory();
        for (Invocable invocable : equipment.getInvoked()) {
            if (invocable.getSlotType() == EquipmentSlot.HAND && invocable.getHandSlot() >= 0)
                inventory.clear(invocable.getHandSlot());
            else if (invocable.getSlotType() == EquipmentSlot.HAND && invocable.getHandSlot() == -1)
                inventory.setItem(EquipmentSlot.OFF_HAND, null);
            else
                inventory.setItem(invocable.getSlotType(), null);
            invocable.onUninvoke(event.getPlayer(), false);
        }
    }

    @EventHandler
    public void onSelectInvocable(PlayerItemHeldEvent event) {
        EquipmentService equipmentService = ServiceContainer.get(EquipmentService.class);
        ItemStack previous = event.getPlayer().getInventory().getItem(event.getPreviousSlot());
        if (previous != null) {
            Invocable invocable = equipmentService.asInvocable(event.getPlayer(), previous);
            if (invocable != null) invocable.onItemUnHeld();
        }
        ItemStack next = event.getPlayer().getInventory().getItem(event.getNewSlot());
        if (next != null) {
            Invocable invocable = equipmentService.asInvocable(event.getPlayer(), next);
            if (invocable != null) invocable.onItemHeld();
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        service.loadEquipment(event.getPlayer());
    }
}
