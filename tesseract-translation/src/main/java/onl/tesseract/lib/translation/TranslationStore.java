package onl.tesseract.lib.translation;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Lit les fichiers de traduction (via {@link LanguageLoader}) et les garde en mémoire.
 * <p>
 * Les langues sont stockées dans une map immuable remplacée d'un bloc à chaque (re)chargement :
 * une locale supprimée du disque disparaît de la mémoire, et les lectures concurrentes
 * (messages en async, tab-complete) voient toujours un état complet.
 */
public final class TranslationStore {

    private volatile Map<Locale, Map<String, String>> languages = Map.of();
    private volatile Locale defaultLocale;
    private volatile String repoBaseUrl;
    private volatile List<String> modules = List.of();

    /**
     * @param defaultLocale locale de repli quand une clé manque dans la locale demandée
     */
    public TranslationStore(@NotNull Locale defaultLocale) {
        this.defaultLocale = defaultLocale;
    }

    /**
     * Retient l'URL et les modules, puis télécharge (si besoin) et charge les traductions.
     *
     * @param repoUrl URL de base du dépôt de traductions
     * @param modules modules à charger
     */
    public synchronized void load(@NotNull String repoUrl, @NotNull List<String> modules) {
        this.repoBaseUrl = repoUrl;
        this.modules = List.copyOf(modules);
        replace(LanguageLoader.loadLanguages(repoUrl, this.modules));
    }

    /**
     * Relit les fichiers depuis le disque et remplace les traductions en mémoire.
     *
     * @throws IllegalStateException si {@link #load} n'a jamais été appelé
     */
    public synchronized void reload() {
        checkLoaded();
        replace(LanguageLoader.loadLanguages(repoBaseUrl, modules));
    }

    /**
     * Retélécharge tous les fichiers puis remplace les traductions en mémoire.
     *
     * @throws IllegalStateException si {@link #load} n'a jamais été appelé
     */
    public synchronized void redownload() {
        checkLoaded();
        replace(LanguageLoader.redownloadLanguages(repoBaseUrl, modules));
    }

    /**
     * Vérifie qu'un premier chargement a eu lieu (sinon l'URL et les modules sont inconnus).
     *
     * @throws IllegalStateException si {@link #load} n'a jamais été appelé
     */
    private void checkLoaded() {
        if (repoBaseUrl == null) {
            throw new IllegalStateException("Traductions jamais chargées : appeler load() avant reload()/redownload()");
        }
    }

    /**
     * Remplace tout le contenu en mémoire par une copie immuable (map des locales et map des textes).
     *
     * @param loaded textes par locale, sous la forme {@code "chemin.de.la.cle" -> "texte MiniMessage"}
     */
    void replace(@NotNull Map<Locale, Map<String, String>> loaded) {
        Map<Locale, Map<String, String>> copy = new HashMap<>();
        loaded.forEach((locale, texts) -> copy.put(locale, Map.copyOf(texts)));
        languages = Map.copyOf(copy);
    }

    /**
     * Texte brut de la clé. Cherche dans la locale demandée, puis dans la locale par défaut ;
     * aucune correspondance par langue seule (fr ne trouve pas fr-FR).
     *
     * @param key    clé de traduction
     * @param locale locale voulue
     * @return le texte trouvé, ou Optional.empty() si la clé n'existe nulle part
     */
    public @NotNull Optional<String> find(@NotNull String key, @NotNull Locale locale) {
        Map<Locale, Map<String, String>> snapshot = languages;
        Locale def = defaultLocale;
        return lookup(snapshot, key, locale)
                .or(() -> def.equals(locale) ? Optional.empty() : lookup(snapshot, key, def));
    }

    /**
     * Cherche la clé uniquement dans la locale exacte.
     *
     * @param snapshot traductions à utiliser
     * @param key      clé de traduction
     * @param locale   locale voulue
     * @return le texte trouvé, ou Optional.empty()
     */
    private static Optional<String> lookup(Map<Locale, Map<String, String>> snapshot, String key, Locale locale) {
        return Optional.ofNullable(snapshot.get(locale)).map(texts -> texts.get(key));
    }

    /**
     * @return les locales actuellement chargées
     */
    public @NotNull Set<Locale> getAvailableLocales() {
        return languages.keySet();
    }

    /** Snapshot immuable des langues chargées. */
    public @NotNull Map<Locale, Map<String, String>> getLanguages() {
        return languages;
    }

    /**
     * @return la locale de repli
     */
    public @NotNull Locale getDefaultLocale() {
        return defaultLocale;
    }

    /**
     * Change la locale de repli.
     *
     * @param locale nouvelle locale par défaut
     */
    public void setDefaultLocale(@NotNull Locale locale) {
        this.defaultLocale = locale;
    }
}
