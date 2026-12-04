package onl.tesseract.lib.menu.event;

import onl.tesseract.lib.menu.Menu;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class PlayerMenuOpenEvent extends Event implements Cancellable {

    public static final HandlerList handlerList = new HandlerList();

    private final Menu menu;
    private final Player viewer;
    private boolean cancelled = false;

    public PlayerMenuOpenEvent(Menu menu, Player viewer) {
        this.menu = menu;
        this.viewer = viewer;
    }

    public Menu getMenu() {
        return menu;
    }

    public Player getViewer() {
        return viewer;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
    }
}
