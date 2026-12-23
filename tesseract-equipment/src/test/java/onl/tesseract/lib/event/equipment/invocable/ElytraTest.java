package onl.tesseract.lib.event.equipment.invocable;

import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.EquipmentService;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElytraTest {

    private final UUID ownerId = UUID.randomUUID();
    private final List<Consumer<BukkitTask>> timers = new ArrayList<>();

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
    void ownerSneakingStartsAcceleration() {
        elytra(5).onAccelerate(new PlayerToggleSneakEvent(glidingPlayer(ownerId), true));

        assertEquals(1, timers.size());
    }

    @Test
    void anotherPlayerSneakingDoesNotStartAcceleration() {
        elytra(5).onAccelerate(new PlayerToggleSneakEvent(glidingPlayer(UUID.randomUUID()), true));

        assertEquals(0, timers.size());
    }

    private Elytra elytra(int charges) {
        return new Elytra(ownerId, true, -1, true, 0, 0, 0, 0, charges, 0.0);
    }

    private static Player glidingPlayer(UUID uuid) {
        return stub(Player.class, Map.of("getUniqueId", uuid, "isGliding", true));
    }

    private static <T> T stub(Class<T> type, Map<String, Object> results) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            Object result = results.get(method.getName());
            if (result == null && method.getReturnType() == boolean.class) return false;
            return result;
        }));
    }
}
