package onl.tesseract.lib.translation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.TagPattern;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Génère un {@link Component} à partir d'une clé de traduction écrite en MiniMessage.
 * <p>
 * Les paramètres s'écrivent {@code <nom>} ou {@code %nom%} (ancienne syntaxe) dans le YAML.
 * Leurs valeurs passent par des {@link TagResolver}, jamais par le texte : une String n'est donc
 * jamais interprétée comme du MiniMessage (pas d'injection de balises).
 * <ul>
 *     <li>{@link Component} : inséré tel quel ;</li>
 *     <li>{@link Enum} : traduit via la clé {@code <nomdelenum>.<VALEUR>} (MiniMessage autorisé) ;</li>
 *     <li>{@link TagResolver} : utilisé tel quel (clé ignorée), pour des balises sur mesure ;</li>
 *     <li>autre : {@code toString()} inséré en texte brut.</li>
 * </ul>
 */
public final class ComponentRenderer {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final TranslationStore store;

    /**
     * @param store stockage où chercher les textes MiniMessage
     */
    public ComponentRenderer(@NotNull TranslationStore store) {
        this.store = store;
    }

    /**
     * Component de la clé ; la clé elle-même en texte si elle n'existe dans aucune langue.
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer (peut être null)
     * @param locale locale voulue
     * @return le Component généré
     */
    public @NotNull Component render(@NotNull String key, @Nullable Map<String, ?> params, @NotNull Locale locale) {
        return store.find(key, locale)
                .map(template -> deserialize(template, params, locale))
                .orElseGet(() -> Component.text(key));
    }

    /**
     * Désérialise le texte MiniMessage en insérant les paramètres via des TagResolver.
     *
     * @param template texte MiniMessage de la traduction
     * @param params   paramètres à insérer (peut être null)
     * @param locale   locale, pour traduire les enums
     * @return le Component généré
     */
    private Component deserialize(String template, @Nullable Map<String, ?> params, Locale locale) {
        if (params == null || params.isEmpty()) {
            return MINI_MESSAGE.deserialize(template);
        }
        List<TagResolver> resolvers = new ArrayList<>(params.size());
        for (Map.Entry<String, ?> entry : params.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof TagResolver resolver) {
                resolvers.add(resolver);
                continue;
            }
            String tagName = toTagName(entry.getKey());
            // %clé% -> <clé> : seul le nom de la balise entre dans le texte, jamais la valeur.
            template = template.replace("%" + entry.getKey() + "%", "<" + tagName + ">");
            resolvers.add(toResolver(tagName, value, locale));
        }
        return MINI_MESSAGE.deserialize(template, TagResolver.resolver(resolvers));
    }

    /**
     * Transforme une valeur de paramètre en TagResolver selon son type (Component, enum traduit, ou texte brut).
     *
     * @param tagName nom de la balise MiniMessage
     * @param value   valeur du paramètre
     * @param locale  locale, pour traduire les enums
     * @return le resolver de la balise
     */
    private TagResolver toResolver(@TagPattern String tagName, @Nullable Object value, Locale locale) {
        if (value instanceof Component component) {
            return Placeholder.component(tagName, component);
        }
        if (value instanceof Enum<?> enumVal) {
            String category = enumVal.getDeclaringClass().getSimpleName().toLowerCase(Locale.ROOT);
            return store.find(category + "." + enumVal.name(), locale)
                    .<TagResolver>map(t -> Placeholder.component(tagName, MINI_MESSAGE.deserialize(t)))
                    .orElseGet(() -> Placeholder.unparsed(tagName, enumVal.name()));
        }
        return Placeholder.unparsed(tagName, String.valueOf(value));
    }

    /** Nom de balise MiniMessage valide : minuscules, chiffres, '_' et '-'. */
    private static @TagPattern String toTagName(String key) {
        return key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
    }
}
