package onl.tesseract.lib.translation;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Lit et écrit la locale des joueurs via le {@link PlayerLocaleRepository} fourni par le plugin.
 * Sans repository (ou s'il ne connaît pas le joueur), la locale par défaut du {@link TranslationStore} est utilisée.
 */
public final class PlayerLocaleService {

    private final TranslationStore store;
    private volatile PlayerLocaleRepository repository;

    /**
     * @param store stockage des traductions, pour connaître la locale par défaut
     */
    public PlayerLocaleService(@NotNull TranslationStore store) {
        this.store = store;
    }

    /**
     * Définit le stockage des locales joueurs fourni par le plugin.
     *
     * @param repository stockage à utiliser
     */
    public void setRepository(@NotNull PlayerLocaleRepository repository) {
        this.repository = repository;
    }

    /**
     * Locale enregistrée pour le joueur, vide s'il n'en a pas ou sans repository.
     *
     * @param player UUID du joueur
     * @return sa locale enregistrée, ou Optional.empty()
     */
    public @NotNull Optional<Locale> findLocale(@NotNull UUID player) {
        return Optional.ofNullable(repository).map(r -> r.getLocale(player));
    }

    /**
     * @param player UUID du joueur
     * @return sa locale, ou la locale par défaut s'il n'en a pas ou qu'aucun repository n'est défini
     */
    public @NotNull Locale getLocale(@NotNull UUID player) {
        return findLocale(player).orElseGet(store::getDefaultLocale);
    }

    /**
     * @param player joueur
     * @return sa locale, ou la locale par défaut
     */
    public @NotNull Locale getLocale(@NotNull Player player) {
        return getLocale(player.getUniqueId());
    }

    /**
     * Enregistre la locale du joueur via le repository.
     *
     * @param player UUID du joueur
     * @param locale nouvelle locale
     * @throws IllegalStateException si aucun repository n'est défini
     */
    public void setLocale(@NotNull UUID player, @NotNull Locale locale) {
        PlayerLocaleRepository repo = repository;
        if (repo == null) {
            throw new IllegalStateException("Aucun PlayerLocaleRepository : appeler LanguageManager.init()");
        }
        repo.setLocale(player, locale);
    }

    /**
     * Enregistre la locale du joueur via le repository.
     *
     * @param player joueur
     * @param locale nouvelle locale
     * @throws IllegalStateException si aucun repository n'est défini
     */
    public void setLocale(@NotNull Player player, @NotNull Locale locale) {
        setLocale(player.getUniqueId(), locale);
    }
}
