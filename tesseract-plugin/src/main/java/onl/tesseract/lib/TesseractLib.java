package onl.tesseract.lib;

import onl.tesseract.lib.chat.ChatEntryService;
import onl.tesseract.lib.chat.tag.TagEventHandler;
import onl.tesseract.lib.command.EquipmentCommand;
import onl.tesseract.lib.command.InventoryCommand;
import onl.tesseract.lib.command.LogLevelCommand;
import onl.tesseract.lib.command.TranslationCommand;
import onl.tesseract.lib.equipment.EquipmentService;
import onl.tesseract.lib.event.EventService;
import onl.tesseract.lib.event.equipment.invocable.ActionBarElytraHud;
import onl.tesseract.lib.event.equipment.invocable.ElytraHud;
import onl.tesseract.lib.inventory.InventoryInstanceEventHandler;
import onl.tesseract.lib.inventory.InventoryInstanceManager;
import onl.tesseract.lib.menu.MenuService;
import onl.tesseract.lib.persistantcontainer.NamedspacedKeyProvider;
import onl.tesseract.lib.persistence.yaml.equipment.EquipmentYamlRepository;
import onl.tesseract.lib.profile.PlayerProfileService;
import onl.tesseract.lib.service.PluginService;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

public final class TesseractLib {

    /**
     * Kept for source compatibility with callers written against the former Kotlin {@code object}
     * ({@code TesseractLib.INSTANCE.registerOnEnable(plugin)}). Prefer the static methods.
     *
     * @deprecated call the static methods directly
     */
    @Deprecated
    public static final TesseractLib INSTANCE = new TesseractLib();

    private TesseractLib() {
    }

    public static void loadInventoryConfigurations() {
        try {
            InventoryInstanceManager.loadConfigurations();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void registerOnEnable(JavaPlugin plugin) {
        registerDefaultServices(plugin);
        registerEventHandlers(plugin);
        registerCommands(plugin);
    }

    public static void registerCommands(JavaPlugin plugin) {
        command(plugin, "equipment").setExecutor(new EquipmentCommand());
        PluginCommand inventory = command(plugin, "inventory");
        inventory.setExecutor(new InventoryCommand());
        inventory.setTabCompleter(new InventoryCommand());
        command(plugin, "translation").setExecutor(new TranslationCommand());
        new LogLevelCommand().register(plugin, "log");
    }

    public static void registerEventHandlers(JavaPlugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(new TagEventHandler(), plugin);
        plugin.getServer().getPluginManager().registerEvents(new InventoryInstanceEventHandler(), plugin);
    }

    public static void registerDefaultServices(Plugin plugin) {
        ServiceContainer container = ServiceContainer.getInstance();
        PluginService pluginService = container.registerService(PluginService.class, new PluginService(plugin));
        TaskScheduler taskScheduler = container.registerService(TaskScheduler.class, new TaskScheduler(plugin));
        NamedspacedKeyProvider namedspacedKeyProvider =
                container.registerService(NamedspacedKeyProvider.class, new NamedspacedKeyProvider(plugin));
        EventService eventService = container.registerService(EventService.class, new EventService(plugin));
        EquipmentService equipmentService = container.registerService(
                EquipmentService.class,
                new EquipmentService(EquipmentYamlRepository.INSTANCE, namedspacedKeyProvider, eventService));
        container.registerService(ElytraHud.class, new ActionBarElytraHud());
        container.registerService(MenuService.class, new MenuService(eventService));
        equipmentService.registerEventHandler(plugin);
        container.registerService(PlayerProfileService.class, new PlayerProfileService());
        ChatEntryService chatEntryService =
                container.registerService(ChatEntryService.class, new ChatEntryService(taskScheduler));
        pluginService.registerEventListener(chatEntryService);

        pluginService.registerEventListener(new TagEventHandler());
    }

    private static PluginCommand command(JavaPlugin plugin, String name) {
        return Objects.requireNonNull(plugin.getCommand(name), () -> "Command not declared in plugin.yml: " + name);
    }
}
