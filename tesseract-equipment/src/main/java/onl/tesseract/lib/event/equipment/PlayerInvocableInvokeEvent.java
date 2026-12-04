package onl.tesseract.lib.event.equipment;

import onl.tesseract.lib.equipment.Invocable;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class PlayerInvocableInvokeEvent extends Event implements Cancellable {

    private static final HandlerList handlerList = new HandlerList();

    private final Player player;
    private final Invocable invocable;
    private final boolean manualInvocation;
    private boolean cancelled = false;

    public PlayerInvocableInvokeEvent(Player player, Invocable invocable, boolean manualInvocation) {
        this.player = player;
        this.invocable = invocable;
        this.manualInvocation = manualInvocation;
    }

    public Player getPlayer() {
        return player;
    }

    public Invocable getInvocable() {
        return invocable;
    }

    public boolean isManualInvocation() {
        return manualInvocation;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
