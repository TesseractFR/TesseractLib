package onl.tesseract.lib.itembuilder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Accumulateur d'un fragment de lore (une ligne, un mot en attente ou des espaces en attente).
 * <p>
 * Les textes consécutifs de même {@link Style} sont fusionnés en un seul {@link Component} pour garder un
 * arbre de composants compact. La largeur est mesurée en caractères visibles.
 */
final class LoreLine {

    /** Style racine de chaque ligne de lore : annule l'italique imposé par défaut par le client. */
    private static final Style LINE_ROOT_STYLE = Style.style().decoration(TextDecoration.ITALIC, false).build();

    /** Composants déjà figés de ce fragment. */
    private final List<Component> parts = new ArrayList<>();

    /** Texte en cours de fusion, qui partage le style {@link #pendingStyle}. */
    private final StringBuilder pendingText = new StringBuilder();

    /** Style du texte en cours de fusion, {@code null} tant qu'aucun texte n'est en attente. */
    private Style pendingStyle;

    /** Largeur visible cumulée du fragment, en caractères. */
    private int width;

    /**
     * Ajoute du texte stylé à la fin du fragment, en le fusionnant avec le texte précédent si le style est identique.
     *
     * @param text  texte à ajouter, sans retour à la ligne
     * @param style style déjà résolu (héritage des parents appliqué)
     */
    void appendText(String text, Style style)
    {
        if (text.isEmpty())
            return;
        if (pendingStyle != null && !pendingStyle.equals(style))
            flushPendingText();
        pendingStyle = style;
        pendingText.append(text);
        width += text.codePointCount(0, text.length());
    }

    /**
     * Ajoute un composant insécable (traduction, keybind, séparateur…) dont la largeur est fournie par l'appelant.
     *
     * @param component composant à ajouter tel quel
     * @param atomWidth largeur visible estimée du composant
     */
    void appendAtom(Component component, int atomWidth)
    {
        flushPendingText();
        parts.add(component);
        width += atomWidth;
    }

    /**
     * Recopie à la fin de ce fragment tout le contenu d'un autre fragment.
     *
     * @param other fragment à recopier, qui n'est pas modifié
     */
    void appendAll(LoreLine other)
    {
        for (Component part : other.parts)
            appendAtom(part, 0);
        if (other.pendingStyle != null)
            appendText(other.pendingText.toString(), other.pendingStyle);
        width += other.width - other.pendingWidth();
    }

    /**
     * Indique la largeur visible du fragment.
     *
     * @return largeur en caractères
     */
    int width()
    {
        return width;
    }

    /**
     * Indique si le fragment ne contient rien.
     *
     * @return {@code true} si aucun texte ni composant n'a été ajouté
     */
    boolean isEmpty()
    {
        return parts.isEmpty() && pendingStyle == null;
    }

    /**
     * Construit la ligne de lore finale, avec un style racine non italique.
     *
     * @return le composant représentant la ligne
     */
    Component toComponent()
    {
        List<Component> children = new ArrayList<>(parts);
        if (pendingStyle != null)
            children.add(Component.text(pendingText.toString(), pendingStyle));
        return Component.text().style(LINE_ROOT_STYLE).append(children).build();
    }

    /**
     * Fige le texte en cours de fusion en un {@link Component} et vide le tampon.
     */
    private void flushPendingText()
    {
        if (pendingStyle == null)
            return;
        parts.add(Component.text(pendingText.toString(), pendingStyle));
        pendingText.setLength(0);
        pendingStyle = null;
    }

    /**
     * Calcule la largeur du seul texte en cours de fusion.
     *
     * @return largeur en caractères du tampon de texte
     */
    private int pendingWidth()
    {
        return pendingText.codePointCount(0, pendingText.length());
    }
}
