package onl.tesseract.lib.event;

import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;

public class EventService {

    private final Plugin plugin;

    public EventService(Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * @return False if the event was cancelled
     */
    public boolean callEvent(Event event) {
        return event.callEvent();
    }
}
