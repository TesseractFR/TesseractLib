package onl.tesseract.lib.event.equipment.invocable;

import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.EquipmentService;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElytraBoostChargesTest {

    private final UUID ownerId = UUID.randomUUID();
    private final List<Consumer<BukkitTask>> timers = new ArrayList<>();
    // Location ne garde le monde que par une référence faible : ce champ évite sa suppression pendant le test.
    private final World world = stub(World.class, Map.of("getName", "world"));

    @BeforeEach
    void setUp() {
        // Le minuteur est seulement enregistré : aucun serveur n'est lancé pendant les tests.
        ServiceContainer.getInstance().registerService(TaskScheduler.class, new TaskScheduler(null) {
            @Override
            public BukkitTask runTimer(Long delay, Long period, Long duration, Consumer<BukkitTask> function) {
                timers.add(function);
                return stub(BukkitTask.class, Map.of());
            }
        });
        ServiceContainer.getInstance().registerService(EquipmentService.class, new EquipmentService(null, null, null) {
            @Override
            public Equipment getEquipment(UUID playerUUID) {
                return new Equipment(playerUUID);
            }

            @Override
            public void saveEquipment(Equipment equipment) {
                // Rien à persister dans les tests
            }
        });
    }

    @Test
    void accelerationStopsWithoutGoingBelowZeroWhenNoChargeIsLeft() {
        Elytra elytra = elytra(1);
        elytra.onAccelerate(new PlayerToggleSneakEvent(glidingPlayer(ownerId), true));
        elytra.setCurrentCharges(0);
        AtomicInteger cancellations = new AtomicInteger();

        timers.getFirst().accept(countingTask(cancellations));

        assertEquals(0, elytra.getCurrentCharges());
        assertEquals(1, cancellations.get());
    }

    private Elytra elytra(int charges) {
        return new Elytra(ownerId, true, -1, true, 0, 0, 0, 0, charges, 0.0);
    }

    private Player glidingPlayer(UUID uuid) {
        Location location = new Location(world, 0, 100, 0);
        return stub(Player.class, Map.of("getUniqueId", uuid, "isGliding", true, "isOnline", true, "isSneaking", true,
                "getLocation", location, "getVelocity", new Vector()));
    }

    private static BukkitTask countingTask(AtomicInteger cancellations) {
        return (BukkitTask) Proxy.newProxyInstance(BukkitTask.class.getClassLoader(), new Class<?>[]{BukkitTask.class}, (proxy, method, args) -> {
            if (method.getName().equals("cancel")) cancellations.incrementAndGet();
            return null;
        });
    }

    private static <T> T stub(Class<T> type, Map<String, Object> results) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            Object result = results.get(method.getName());
            if (result == null && method.getReturnType() == boolean.class) return false;
            return result;
        }));
    }
}
