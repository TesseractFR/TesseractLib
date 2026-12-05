package onl.tesseract.lib.translation;

import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.UUID;

public interface PlayerLocaleRepository {
    /**
     * @param player UUID du joueur
     * @return la locale enregistrée, ou null si le joueur n'en a pas
     */
    Locale getLocale(UUID player);

    /**
     * @param player joueur
     * @return la locale enregistrée, ou null
     */
    default Locale getLocale(Player player) {
        return getLocale(player.getUniqueId());
    }

    /**
     * Enregistre la locale du joueur.
     *
     * @param player UUID du joueur
     * @param locale nouvelle locale
     */
    void setLocale(UUID player, Locale locale);

    /**
     * Enregistre la locale du joueur.
     *
     * @param player joueur
     * @param locale nouvelle locale
     */
    default void setLocale(Player player, Locale locale) {
        setLocale(player.getUniqueId(), locale);
    }
}
