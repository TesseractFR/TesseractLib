package onl.tesseract.lib.itembuilder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Builder de lore d'item basé sur Kyori Adventure, avec retour à la ligne automatique.
 * <p>
 * L'API ne manipule que des {@link Component} : la mise en forme est entièrement portée par Adventure
 * ({@link net.kyori.adventure.text.format.Style}, couleurs, décorations, événements). Le texte est coupé sur
 * les espaces pour ne pas dépasser la largeur configurée, sans perdre le style hérité des composants parents.
 * Chaque ligne produite est non italique par défaut.
 * <p>
 * Les sauts de ligne s'expriment par {@link Component#newline()} (ou {@code '\n'} dans un texte) ou par
 * {@link #newline()}.
 * <pre>{@code
 * new ItemLoreBuilder()
 *         .append(Component.text("Rareté : ", NamedTextColor.GRAY))
 *         .append(Component.text("Légendaire", NamedTextColor.GOLD, TextDecoration.BOLD))
 *         .get();
 * }</pre>
 *
 * @param <T> type concret du builder, pour le chaînage
 * @see org.bukkit.inventory.meta.ItemMeta#lore(List)
 */
public abstract class AItemLoreBuilder<T extends AItemLoreBuilder<T>> {

    /**
     * Largeur de ligne par défaut, en caractères.
     */
    public static final int DEFAULT_LINE_WIDTH = 35;

    /**
     * Préfixe des lignes à puce.
     */
    private static final Component BULLET = Component.text("• ");

    /**
     * Préfixe des lignes d'action.
     */
    private static final Component ACTION = Component.text("» ");

    /**
     * Moteur de retour à la ligne qui accumule le lore.
     */
    private final LoreWrapper wrapper;

    /**
     * Crée un builder avec une largeur de ligne personnalisée.
     *
     * @param width largeur maximale d'une ligne, en caractères
     */
    protected AItemLoreBuilder(int width) {
        this.wrapper = new LoreWrapper(width);
    }

    /**
     * Crée un builder avec la largeur par défaut ({@value DEFAULT_LINE_WIDTH} caractères).
     */
    protected AItemLoreBuilder() {
        this(DEFAULT_LINE_WIDTH);
    }

    /**
     * Renvoie l'instance concrète, pour le chaînage typé.
     *
     * @return this
     */
    protected abstract T self();

    /**
     * Ajoute un composant et ses enfants. Le texte est découpé si nécessaire ; les composants non textuels
     * (traductions, keybinds…) sont conservés comme blocs insécables.
     *
     * @param component composant à ajouter
     * @return this
     */
    public T append(@NotNull Component component) {
        wrapper.append(component);
        return self();
    }

    /**
     * Ajoute chaque élément sur sa propre ligne (chaque élément pouvant lui-même être découpé).
     * Si la ligne courante n'est pas vide, le premier élément commence sur une nouvelle ligne.
     * Aucun saut de ligne n'est ajouté après le dernier élément.
     *
     * @param lines éléments à ajouter, par exemple le lore existant d'un item
     * @return this
     */
    public T appendLines(@NotNull Iterable<? extends Component> lines) {
        boolean first = true;
        for (Component line : lines) {
            if (!first || !wrapper.isCurrentLineEmpty())
                newline();
            append(line);
            first = false;
        }
        return self();
    }

    /**
     * Termine la ligne courante. Appelé sur une ligne vide, insère une ligne vide.
     *
     * @return this
     */
    public T newline() {
        wrapper.lineBreak();
        return self();
    }

    /**
     * Appelle {@link #newline()} {@code count} fois.
     *
     * @param count nombre de sauts de ligne
     * @return this
     */
    public T newline(int count) {
        for (int i = 0; i < count; i++)
            newline();
        return self();
    }

    /**
     * Ajoute un trait horizontal (espaces barrés), insécable.
     *
     * @param width largeur du trait, en caractères
     * @param color couleur du trait
     * @return this
     */
    public T horizontalLine(int width, @NotNull TextColor color) {
        Component line = Component.text(" ".repeat(width), color, TextDecoration.STRIKETHROUGH);
        wrapper.appendUnbreakable(line);
        return self();
    }

    /**
     * Ajoute un champ « nom : valeur » suivi d'un saut de ligne.
     * Le nom et le séparateur sont en gris, sauf si le nom porte déjà sa propre couleur.
     *
     * @param name  libellé du champ
     * @param value valeur, avec sa propre mise en forme
     * @return this
     */
    public T addField(@NotNull Component name, @NotNull Component value) {
        Component label = Component.text()
                .color(NamedTextColor.GRAY)
                .append(name)
                .append(Component.text(" : "))
                .build();
        return append(label).append(value).newline();
    }

    /**
     * Ajoute le préfixe d'une ligne à puce (« • ») en gris, sans saut de ligne.
     * <p>
     * Le contenu de la ligne suit via {@link #append(Component)} ; le saut de ligne est à la charge de l'appelant.
     * <pre>{@code
     * builder.bullet().append(Component.text("Prix : 5")).newline();
     * }</pre>
     *
     * @return this
     */
    public T bullet() {
        return append(BULLET.color(NamedTextColor.GRAY));
    }

    /**
     * Ajoute le préfixe d'une ligne d'action (« » ») en jaune, sans saut de ligne.
     * <p>
     * Le contenu de la ligne suit via {@link #append(Component)} ; le saut de ligne est à la charge de l'appelant.
     * <pre>{@code
     * builder.action().append(Component.text("Cliquez pour acheter", NamedTextColor.YELLOW)).newline();
     * }</pre>
     *
     * @return this
     */
    public T action() {
        return append(ACTION.color(NamedTextColor.YELLOW));
    }

    @Deprecated
    public T append(String text) {
        return append(Component.text(text));
    }
    @Deprecated
    public T append(String text, TextColor color) {
        return append(Component.text(text, color));
    }

    @Deprecated
    public T append(String text, TextColor color, TextDecoration textDecoration) {
        return append(Component.text(text, color, textDecoration));
    }

    /**
     * Renvoie le lore construit. Peut être appelé plusieurs fois sans dupliquer de ligne ; un saut de ligne final
     * sans contenu après lui ne produit pas de ligne vide.
     *
     * @return liste non modifiable des lignes du lore
     */
    public List<Component> get() {
        return wrapper.lines();
    }

    /**
     * Construit le lore. Équivalent de {@link #get()}.
     *
     * @return liste non modifiable des lignes du lore
     */
    public List<Component> build() {
        return get();
    }
    
}
