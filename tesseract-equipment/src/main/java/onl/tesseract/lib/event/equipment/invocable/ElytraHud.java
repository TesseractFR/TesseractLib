package onl.tesseract.lib.event.equipment.invocable;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Affichage de l'état des {@link Elytra} invoquées.
 * <p>
 * L'implémentation par défaut est {@link ActionBarElytraHud}. Un plugin la remplace en enregistrant la sienne
 * sous {@code ElytraHud.class} dans le {@link onl.tesseract.lib.service.ServiceContainer}, après l'activation de la lib.
 */
@FunctionalInterface
public interface ElytraHud {

    /**
     * Appelée à chaque rafraîchissement tant que l'élytra est invoquée, en vol comme au sol.
     * Une implémentation qui n'a rien à montrer peut ne rien envoyer au joueur.
     */
    void display(@NotNull Player player, @NotNull ElytraHudState state);
}
