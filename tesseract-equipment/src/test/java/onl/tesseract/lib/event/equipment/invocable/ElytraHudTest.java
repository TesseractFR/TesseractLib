package onl.tesseract.lib.event.equipment.invocable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.EquipmentService;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElytraHudTest {

    private static final int BOOST_LEVEL_WITH_25_CHARGES = 4;

    private final UUID ownerId = UUID.randomUUID();
    private final List<Consumer<BukkitTask>> timers = new ArrayList<>();
    private final List<Component> actionBars = new ArrayList<>();
    // Location ne garde le monde que par une référence faible : ce champ évite sa suppression pendant le test.
    private final World world = stub(World.class, Map.of());

    @BeforeEach
    void setUp() {
        ServiceContainer services = ServiceContainer.getInstance();
        // Le minuteur est seulement enregistré : aucun serveur n'est lancé pendant les tests.
        services.registerService(TaskScheduler.class, new TaskScheduler(null) {
            @Override
            public BukkitTask runTimer(Long delay, Long period, Long duration, Consumer<BukkitTask> function) {
                timers.add(function);
                return stub(BukkitTask.class, Map.of());
            }
        });
        services.registerService(EquipmentService.class, new EquipmentService(null, null, null) {
            @Override
            public Equipment getEquipment(UUID playerUUID) {
                return new Equipment(playerUUID);
            }

            @Override
            public void saveEquipment(Equipment equipment) {
                // Rien à persister dans les tests
            }
        });
        services.registerService(ElytraHud.class, new ActionBarElytraHud());
    }

    @Test
    void defaultHud_showsFlightDataAndOverflowWhileGliding() {
        refreshHud(25, 0.0, true);

        assertEquals("Vitesse: 32 | Alt: 142 | Distance: 100 | Boosts : (+15) ⚡⚡⚡⚡⚡⚡⚡⚡⚡⚡", shownText());
        assertEquals("AQUA:32 GREEN:142 YELLOW:100", String.join(" ",
                "AQUA:" + textColored(0x55FFFF), "GREEN:" + textColored(0x55FF55), "YELLOW:" + textColored(0xFFFF55)));
    }

    @Test
    void defaultHud_showsOnlyBoostsAndFastRechargeOnTheGround() {
        refreshHud(3, 0.5, false);

        assertEquals("Boosts : ⚡⚡⚡⚡⚡⚡⚡⚡⚡⚡ ⏻", shownText());
        assertEquals(6, countColored(0xFF0028));
    }

    @Test
    void registeredHud_replacesTheDefaultOne() {
        List<ElytraHudState> states = new ArrayList<>();
        ServiceContainer.getInstance().registerService(ElytraHud.class, (player, state) -> states.add(state));

        refreshHud(25, 0.0, true);

        assertEquals(List.of(new ElytraHudState(true, 25, 25, 0.0, states.getFirst().fastRecharge())), states);
        assertTrue(actionBars.isEmpty());
    }

    private void refreshHud(int charges, double rechargeProgress, boolean gliding) {
        Elytra elytra = new Elytra(ownerId, true, -1, true, 0, 0, BOOST_LEVEL_WITH_25_CHARGES, 0, charges, rechargeProgress);
        elytra.onFly(new EntityToggleGlideEvent(player(gliding), true));
        timers.getFirst().accept(stub(BukkitTask.class, Map.of()));
    }

    private Player player(boolean gliding) {
        Map<String, Object> results = Map.of("getUniqueId", ownerId, "getType", EntityType.PLAYER, "isOnline", true,
                "isGliding", gliding, "getVelocity", new Vector(1.625, 0, 0),
                "getLocation", new Location(world, 0, 142, 0), "getCompassTarget", new Location(world, 100, 142, 0));
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class}, (proxy, method, args) -> {
            if (method.getName().equals("sendActionBar")) actionBars.add((Component) args[0]);
            return resultOf(results, method.getName(), method.getReturnType());
        });
    }

    private String shownText() {
        return PlainTextComponentSerializer.plainText().serialize(actionBars.getFirst());
    }

    private String textColored(int color) {
        return parts(actionBars.getFirst()).stream().filter(part -> TextColor.color(color).equals(part.color()))
                .map(TextComponent::content).findFirst().orElse("");
    }

    private long countColored(int color) {
        return parts(actionBars.getFirst()).stream().filter(part -> TextColor.color(color).equals(part.color())).count();
    }

    private static List<TextComponent> parts(Component component) {
        List<TextComponent> parts = new ArrayList<>();
        if (component instanceof TextComponent text) parts.add(text);
        component.children().forEach(child -> parts.addAll(parts(child)));
        return parts;
    }

    private static <T> T stub(Class<T> type, Map<String, Object> results) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> method.getName().equals("equals")
                        ? proxy == args[0]
                        : resultOf(results, method.getName(), method.getReturnType())));
    }

    private static Object resultOf(Map<String, Object> results, String methodName, Class<?> returnType) {
        Object result = results.get(methodName);
        return result == null && returnType == boolean.class ? false : result;
    }
}
