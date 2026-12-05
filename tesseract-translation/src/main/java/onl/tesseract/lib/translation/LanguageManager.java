package onl.tesseract.lib.translation;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Façade static partagée par tous les plugins. Le travail est fait par :
 * <ul>
 *     <li>{@link TranslationStore} : lecture des fichiers et stockage ;</li>
 *     <li>{@link PlayerLocaleService} : locale des joueurs via le provider ;</li>
 *     <li>{@link ComponentRenderer} : génération des Components MiniMessage.</li>
 * </ul>
 */
public final class LanguageManager {

    private static final TranslationStore STORE = new TranslationStore(Locale.FRANCE);
    private static final PlayerLocaleService PLAYERS = new PlayerLocaleService(STORE);
    private static final ComponentRenderer RENDERER = new ComponentRenderer(STORE);

    /**
     * Façade static : pas d'instance.
     */
    private LanguageManager() {
    }

    // --- Initialisation et chargement ---

    /**
     * Initialise les traductions : locale par défaut, provider des locales joueurs, puis
     * téléchargement (si besoin) et chargement des fichiers.
     *
     * @param defaultLocale locale utilisée quand une clé manque dans la locale du joueur
     * @param repoUrl       URL de base du dépôt de traductions
     * @param modules       modules à charger (un fichier {@code <module>.yml} par locale)
     * @param provider      stockage des locales joueurs
     */
    public static void init(@NotNull Locale defaultLocale, @NotNull String repoUrl, @NotNull List<String> modules,
                            @NotNull PlayerLocaleRepository provider) {
        STORE.setDefaultLocale(defaultLocale);
        PLAYERS.setRepository(provider);
        STORE.load(repoUrl, modules);
    }

    /**
     * Relit les traductions depuis le disque et remplace celles en mémoire.
     */
    public static void reloadLanguages() {
        STORE.reload();
    }

    /**
     * Retélécharge toutes les traductions puis remplace celles en mémoire.
     */
    public static void redownloadLanguages() {
        STORE.redownload();
    }

    /**
     * Remplace directement les traductions en mémoire (utilisé par les tests).
     *
     * @param loaded nouveaux textes par locale ({@code "chemin.de.la.cle" -> "texte MiniMessage"})
     */
    static void replaceLanguages(@NotNull Map<Locale, Map<String, String>> loaded) {
        STORE.replace(loaded);
    }

    // --- Components ---

    /**
     * Génère le Component de la clé dans une locale donnée.
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer (voir {@link ComponentRenderer})
     * @param locale locale voulue
     * @return le Component, ou la clé en texte si elle n'existe nulle part
     */
    public static @NotNull Component get(@NotNull String key, @Nullable Map<String, ?> params, @NotNull Locale locale) {
        return RENDERER.render(key, params, locale);
    }

    /**
     * Génère le Component de la clé dans la locale du joueur.
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer
     * @param player joueur dont on prend la locale
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key, @Nullable Map<String, ?> params, @NotNull Player player) {
        return get(key, params, PLAYERS.getLocale(player));
    }

    /**
     * Génère le Component de la clé dans la locale du joueur identifié par son UUID.
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer
     * @param uuid   UUID du joueur
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key, @Nullable Map<String, ?> params, @NotNull UUID uuid) {
        return get(key, params, PLAYERS.getLocale(uuid));
    }

    /**
     * Génère le Component de la clé, sans paramètre, dans la locale du joueur.
     *
     * @param key    clé de traduction
     * @param player joueur dont on prend la locale
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key, @NotNull Player player) {
        return get(key, Collections.emptyMap(), player);
    }

    /**
     * Génère le Component de la clé, sans paramètre, dans la locale du joueur identifié par son UUID.
     *
     * @param key  clé de traduction
     * @param uuid UUID du joueur
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key, @NotNull UUID uuid) {
        return get(key, Collections.emptyMap(), uuid);
    }

    /**
     * Génère le Component de la clé, sans paramètre, dans une locale donnée.
     *
     * @param key    clé de traduction
     * @param locale locale voulue
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key, @NotNull Locale locale) {
        return get(key, Collections.emptyMap(), locale);
    }

    /**
     * Génère le Component de la clé, sans paramètre, dans la locale par défaut.
     *
     * @param key clé de traduction
     * @return le Component traduit
     */
    public static @NotNull Component get(@NotNull String key) {
        return get(key, Collections.emptyMap(), STORE.getDefaultLocale());
    }

    /** Texte MiniMessage brut de la clé, sans paramètres ni parsing ; la clé si elle n'existe pas. */
    public static @NotNull String getRaw(@NotNull String key, @NotNull Locale locale) {
        return STORE.find(key, locale).orElse(key);
    }

    // --- Locales des joueurs ---

    /**
     * @param player joueur
     * @return la locale du joueur, ou la locale par défaut s'il n'en a pas
     */
    public static Locale getPlayerLocale(@NotNull Player player) {
        return PLAYERS.getLocale(player);
    }

    /**
     * @param uuid UUID du joueur
     * @return la locale du joueur, ou la locale par défaut s'il n'en a pas
     */
    public static Locale getPlayerLocale(@NotNull UUID uuid) {
        return PLAYERS.getLocale(uuid);
    }

    /**
     * Enregistre la locale choisie par le joueur via le provider.
     *
     * @param locale nouvelle locale
     * @param player joueur concerné
     */
    public static void setLocale(@NotNull Locale locale, @NotNull Player player) {
        PLAYERS.setLocale(player, locale);
    }

    /**
     * Enregistre la locale choisie par le joueur via le provider.
     *
     * @param locale nouvelle locale
     * @param uuid   UUID du joueur concerné
     */
    public static void setLocale(@NotNull Locale locale, @NotNull UUID uuid) {
        PLAYERS.setLocale(uuid, locale);
    }

    // --- Langues disponibles ---

    /**
     * @return les locales chargées en mémoire
     */
    public static Set<Locale> getAvailableLocales() {
        return STORE.getAvailableLocales();
    }

    /** Snapshot immuable des langues chargées. */
    public static Map<Locale, Map<String, String>> getLanguages() {
        return STORE.getLanguages();
    }

    /**
     * @return la locale par défaut
     */
    public static Locale getDefaultLocale() {
        return STORE.getDefaultLocale();
    }

    /**
     * Change la locale par défaut.
     *
     * @param locale nouvelle locale par défaut
     */
    public static void setDefaultLocale(@NotNull Locale locale) {
        STORE.setDefaultLocale(locale);
    }

    // --- Accès aux composants (tests, usages avancés) ---

    /**
     * @return le stockage des traductions partagé
     */
    public static TranslationStore store() {
        return STORE;
    }

    /**
     * @return le service des locales joueurs partagé
     */
    public static PlayerLocaleService players() {
        return PLAYERS;
    }

    /**
     * @return le générateur de Components partagé
     */
    public static ComponentRenderer renderer() {
        return RENDERER;
    }
}
