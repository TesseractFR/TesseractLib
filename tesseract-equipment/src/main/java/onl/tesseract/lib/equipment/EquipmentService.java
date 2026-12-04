package onl.tesseract.lib.equipment;

import onl.tesseract.lib.event.EventService;
import onl.tesseract.lib.event.equipment.PlayerInvocableInvokeEvent;
import onl.tesseract.lib.persistantcontainer.NamedspacedKeyProvider;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

public class EquipmentService {

    private final EquipmentRepository repository;
    private final NamedspacedKeyProvider namespacedKeyProvider;
    private final EventService eventService;

    public EquipmentService(EquipmentRepository repository,
                            NamedspacedKeyProvider namespacedKeyProvider,
                            EventService eventService) {
        this.repository = repository;
        this.namespacedKeyProvider = namespacedKeyProvider;
        this.eventService = eventService;
    }

    public Equipment getEquipment(UUID playerUUID) {
        Equipment equipment = repository.getById(playerUUID);
        return equipment != null ? equipment : new Equipment(playerUUID);
    }

    public void saveEquipment(Equipment equipment) {
        repository.save(equipment);
    }

    public <T> T editEquipment(UUID playerUUID, Function<Equipment, T> editFunction) {
        Equipment equipment = getEquipment(playerUUID);
        T result = editFunction.apply(equipment);
        saveEquipment(equipment);
        return result;
    }

    public void uninvokeAll(Player player) {
        editEquipment(player.getUniqueId(), equipment -> {
            equipment.getInvoked().forEach(invocable -> doUninvoke(player, invocable));
            return null;
        });
    }

    private void doUninvoke(Player player, Invocable invocable) {
        PlayerInventory inv = player.getInventory();

        // Off hand
        if (invocable.getSlotType() == EquipmentSlot.HAND && invocable.getHandSlot() == -1)
            inv.setItem(EquipmentSlot.OFF_HAND, null);
        else if (isInvocable(inv.getItem(invocable.getSlotType())))
            inv.setItem(invocable.getSlotType(), null);

        // Remove in any content slot
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (invocable.getUniqueName().equals(getInvocableName(contents[i])))
                inv.setItem(i, null);
        }

        invocable.setInvoked(false);
        invocable.setHandSlot(-1);

        invocable.onUninvoke(player, true);
    }

    public void uninvoke(Player player, Invocable invocable) {
        editEquipment(player.getUniqueId(), equipment -> {
            doUninvoke(player, invocable);
            return null;
        });
    }

    public void uninvoke(Player player, EquipmentSlot slot) {
        editEquipment(player.getUniqueId(), equipment -> {
            Invocable invocable = equipment.get(slot);
            if (invocable != null) doUninvoke(player, invocable);
            return null;
        });
    }

    public <T extends Invocable> boolean invoke(Player player, Class<T> type) {
        return invoke(player, type, null, false);
    }

    public <T extends Invocable> boolean invoke(Player player, Class<T> type, @Nullable Integer index) {
        return invoke(player, type, index, false);
    }

    public <T extends Invocable> boolean invoke(Player player, Class<T> type, @Nullable Integer index,
                                                boolean manualInvocation) {
        return editEquipment(player.getUniqueId(), equipment -> {
            T invocable = equipment.get(type);
            if (invocable == null) return false;
            return index != null
                    ? doInvoke(player, invocable, index, manualInvocation)
                    : doInvoke(player, invocable, manualInvocation);
        });
    }

    /**
     * Invoke the mainHand invocable at the given index
     *
     * @param index index of the slot in the action bar. [[0,8]]
     */
    private boolean doInvoke(Player player, Invocable invocable, int index, boolean manualInvocation) {
        if (index < 0 || index > 8) throw new IllegalArgumentException("Index must be between 0 and 8");
        if (invocable.getSlotType() != EquipmentSlot.HAND)
            throw new IllegalArgumentException("Slot must be of type HAND");

        if (!eventService.callEvent(new PlayerInvocableInvokeEvent(player, invocable, manualInvocation)))
            return false;

        PlayerInventory inv = player.getInventory();
        if (invocable.isInvoked())
            this.doUninvoke(player, invocable);
        // Remove any present invokable
        if (invocable.getExcludeOthers())
            this.uninvoke(player, invocable.getSlotType());

        ItemStack existingItem = inv.getItem(index);
        if (existingItem != null) {
            // If the present item is an invocable, uninvoke it
            Invocable existingInvocable = asInvocable(player, existingItem);
            if (existingInvocable != null) doUninvoke(player, existingInvocable);

            // If there is no slot to move existing item, cancel
            if (inv.firstEmpty() == -1) return false;

            // Move the item, and put the invokable
            inv.setItem(index, invocable.getItem());
            inv.addItem(existingItem);
        } else {
            inv.setItem(index, invocable.getItem());
        }

        invocable.setInvoked(true);
        invocable.setHandSlot(index);
        invocable.onInvoke(player, manualInvocation);
        return true;
    }

    private boolean doInvoke(Player player, Invocable invocable, boolean manualInvocation) {
        if (invocable.getSlotType() == EquipmentSlot.HAND)
            return doInvoke(player, invocable, player.getInventory().getHeldItemSlot(), manualInvocation);
        if (!eventService.callEvent(new PlayerInvocableInvokeEvent(player, invocable, manualInvocation)))
            return false;
        PlayerInventory inv = player.getInventory();

        // Remove any present invokable
        uninvoke(player, invocable.getSlotType());

        // If there is already an item at that spot
        ItemStack other = inv.getItem(invocable.getSlotType());
        if (!other.isEmpty()) {
            // If there is no slot to move invocable item, cancel
            if (inv.firstEmpty() == -1) return false;
            // Move the item, and put the invokable
            inv.setItem(invocable.getSlotType(), invocable.getItem());
            inv.addItem(other);
        } else {
            inv.setItem(invocable.getSlotType(), invocable.getItem());
        }
        invocable.setInvoked(true);
        invocable.onInvoke(player, manualInvocation);
        return true;
    }

    public void remove(UUID playerUUID, Class<? extends Invocable> type) {
        editEquipment(playerUUID, equipment -> {
            Invocable invocable = equipment.get(type);
            if (invocable == null) return null;
            Player player = Bukkit.getPlayer(playerUUID);
            if (player != null) doUninvoke(player, invocable);
            equipment.getInvocables().remove(invocable);
            return null;
        });
    }

    public void add(UUID playerUUID, Invocable invocable) {
        editEquipment(playerUUID, equipment -> equipment.getInvocables().add(invocable));
    }

    public boolean isInvocable(@Nullable ItemStack item) {
        return getInvocableName(item) != null;
    }

    public @Nullable String getInvocableName(@Nullable ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return namespacedKeyProvider.getString(item.getItemMeta(), "invocable_name");
    }

    public @Nullable Invocable asInvocable(Player player, ItemStack item) {
        String name = getInvocableName(item);
        if (name == null) return null;
        return getEquipment(player.getUniqueId()).getInvocables().stream()
                .filter(it -> it.getUniqueName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public void loadEquipment(Player player) {
        TaskScheduler scheduler = ServiceContainer.get(TaskScheduler.class);
        for (Invocable invocable : getEquipment(player.getUniqueId()).getInvoked()) {
            scheduler.runLater(() -> {
                if (invocable.getSlotType() == EquipmentSlot.HAND) {
                    if (invocable.getHandSlot() > -1)
                        player.getInventory().setItem(invocable.getHandSlot(), invocable.getItem());
                    else if (invocable.getHandSlot() == -1)
                        player.getInventory().setItem(EquipmentSlot.OFF_HAND, invocable.getItem());
                } else {
                    player.getInventory().setItem(invocable.getSlotType(), invocable.getItem());
                }
                invocable.onInvoke(player, false);
            });
        }
    }

    /**
     * Method to call at server start to register internal event handlers
     */
    public void registerEventHandler(Plugin plugin) {
        EquipmentEventHandler eventHandler = new EquipmentEventHandler(this);
        plugin.getServer().getPluginManager().registerEvents(eventHandler, plugin);
    }
}
