package onl.tesseract.lib.equipment;

import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class Equipment {

    private final UUID playerUUID;
    private final Collection<Invocable> invocables;

    public Equipment(UUID playerUUID) {
        this(playerUUID, new ArrayList<>());
    }

    public Equipment(UUID playerUUID, Collection<Invocable> invocables) {
        this.playerUUID = playerUUID;
        this.invocables = invocables;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public Collection<Invocable> getInvocables() {
        return invocables;
    }

    public Collection<Invocable> getInvoked() {
        return invocables.stream().filter(Invocable::isInvoked).toList();
    }

    public @Nullable Invocable get(EquipmentSlot slot) {
        return invocables.stream()
                .filter(it -> it.getSlotType() == slot && it.getExcludeOthers())
                .findFirst()
                .orElse(null);
    }

    public List<Invocable> getAll(EquipmentSlot slot) {
        return invocables.stream().filter(it -> it.getSlotType() == slot).toList();
    }

    public <T extends Invocable> @Nullable T get(Class<T> type) {
        return invocables.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
    }

    public @Nullable Invocable get(String uniqueName) {
        return invocables.stream()
                .filter(it -> it.getUniqueName().equals(uniqueName))
                .findFirst()
                .orElse(null);
    }

    public <T extends Invocable> boolean has(Class<T> type) {
        return invocables.stream().anyMatch(type::isInstance);
    }
}
