package onl.tesseract.lib.itembuilder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Moteur de retour à la ligne automatique du lore.
 * <p>
 * Ne reçoit que des {@link Component} et les répartit en lignes d'au plus {@code maxWidth} caractères, en coupant
 * uniquement sur les espaces. L'arbre de chaque composant est parcouru en propageant le style des parents
 * (couleur, décorations, police, événements…), si bien que le découpage ne perd aucune mise en forme.
 * Les {@link TextComponent} sont découpables ; les autres types (traductions, keybinds, scores, sélecteurs…) sont
 * conservés comme blocs insécables.
 * <p>
 * Un mot peut s'étendre sur plusieurs composants successifs (ex. {@code "+"} puis {@code "15%"}) : il ne sera
 * jamais coupé en deux. Un mot plus long que la largeur maximale occupe sa propre ligne sans être tronqué.
 */
final class LoreWrapper {

    /** Largeur maximale d'une ligne, en caractères. */
    private final int maxWidth;

    /** Lignes terminées. */
    private final List<Component> lines = new ArrayList<>();

    /** Ligne en cours de remplissage. */
    private LoreLine current = new LoreLine();

    /** Mot en cours de lecture, pas encore placé sur une ligne. */
    private LoreLine pendingWord = new LoreLine();

    /** Espaces lus avant {@link #pendingWord}, abandonnés si le mot provoque un retour à la ligne. */
    private LoreLine pendingSpaces = new LoreLine();

    /**
     * Crée un moteur de retour à la ligne.
     *
     * @param maxWidth largeur maximale d'une ligne, en caractères (au moins 1)
     */
    LoreWrapper(int maxWidth)
    {
        if (maxWidth < 1)
            throw new IllegalArgumentException("La largeur de ligne doit être positive : " + maxWidth);
        this.maxWidth = maxWidth;
    }

    /**
     * Ajoute un composant et ses enfants, découpés sur les espaces. Les {@code '\n'} et
     * {@link Component#newline()} provoquent un saut de ligne.
     *
     * @param component composant à ajouter
     */
    void append(Component component)
    {
        append(component, Style.empty());
    }

    /**
     * Ajoute un composant insécable, collé au mot en cours. Ses enfants sont conservés et rien n'est découpé.
     *
     * @param component composant à placer tel quel
     */
    void appendUnbreakable(Component component)
    {
        pendingWord.appendAtom(component, visibleWidth(component));
    }

    /**
     * Termine la ligne courante, même vide. Les espaces en fin de ligne sont abandonnés.
     */
    void lineBreak()
    {
        //On alimente la ligne courante
        placePendingWord();
        pendingSpaces = new LoreLine();
        //On ajoute la ligne courante à la liste des lignes
        lines.add(current.toComponent());
        //On réinitialise la ligne courante
        current = new LoreLine();
    }

    /**
     * Indique si la ligne courante (mot en attente compris) est vide.
     *
     * @return {@code true} si rien n'a été écrit depuis le dernier saut de ligne
     */
    boolean isCurrentLineEmpty()
    {
        return current.isEmpty() && pendingWord.isEmpty() && pendingSpaces.isEmpty();
    }

    /**
     * Renvoie les lignes produites jusqu'ici, ligne courante incluse si elle n'est pas vide.
     * Le mot en attente est placé : un appel ultérieur ne pourra plus le prolonger.
     *
     * @return liste non modifiable des lignes
     */
    List<Component> lines()
    {
        placePendingWord();
        List<Component> result = new ArrayList<>(lines);
        if (!current.isEmpty())
            result.add(current.toComponent());
        return Collections.unmodifiableList(result);
    }

    /**
     * Parcours récursif en profondeur, en propageant le style hérité.
     *
     * @param component composant courant
     * @param inherited style résolu du parent
     */
    private void append(Component component, Style inherited)
    {
        Style resolved = component.style().merge(inherited, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
        if (component instanceof TextComponent text)
            splitText(text.content(), resolved);
        else
            appendUnbreakable(component.children(List.of()).style(resolved));
        for (Component child : component.children())
            append(child, resolved);
    }

    /**
     * Découpe le contenu d'un {@link TextComponent} en mots et en espaces, et traite les sauts de ligne.
     *
     * @param text  contenu brut du composant
     * @param style style résolu à appliquer à tout le texte
     */
    private void splitText(String text, Style style)
    {
        StringBuilder chunk = new StringBuilder();
        boolean chunkIsSpace = false;
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            //Prise en compte du caractère de saut de ligne
            if (c == '\n')
            {
                pushChunk(chunk, chunkIsSpace, style);
                lineBreak();
                continue;
            }
            boolean isSpace = c == ' ';
            if (isSpace != chunkIsSpace)
                pushChunk(chunk, chunkIsSpace, style);
            chunkIsSpace = isSpace;
            chunk.append(c);
        }
        pushChunk(chunk, chunkIsSpace, style);
    }

    /**
     * Range un morceau homogène (que des espaces ou aucun espace) dans le tampon adapté, puis vide le morceau.
     *
     * @param chunk   caractères accumulés
     * @param isSpace {@code true} si le morceau n'est composé que d'espaces
     * @param style   style du morceau
     */
    private void pushChunk(StringBuilder chunk, boolean isSpace, Style style)
    {
        if (chunk.isEmpty())
            return;
        if (isSpace)
        {
            placePendingWord();
            pendingSpaces.appendText(chunk.toString(), style);
        }
        else
            pendingWord.appendText(chunk.toString(), style);
        chunk.setLength(0);
    }

    /**
     * Place le mot en attente sur la ligne courante, ou sur une nouvelle ligne s'il ne tient pas.
     * Les espaces qui le précèdent sont conservés en début de ligne explicite (indentation) mais abandonnés lors
     * d'un retour à la ligne automatique.
     */
    private void placePendingWord()
    {
        if (pendingWord.isEmpty())
            return;
        boolean overflows = current.width() + pendingSpaces.width() + pendingWord.width() > maxWidth;
        if (!current.isEmpty() && overflows)
        {
            lines.add(current.toComponent());
            current = new LoreLine();
        }
        else
            current.appendAll(pendingSpaces);
        current.appendAll(pendingWord);
        pendingSpaces = new LoreLine();
        pendingWord = new LoreLine();
    }

    /**
     * Estime la largeur visible d'un composant à partir de son rendu brut.
     * Pour une traduction, c'est la clé (ou le texte de repli) qui est mesurée : l'estimation reste approximative.
     *
     * @param component composant à mesurer
     * @return nombre de caractères du rendu brut
     */
    private static int visibleWidth(Component component)
    {
        String plain = PlainTextComponentSerializer.plainText().serialize(component);
        return plain.codePointCount(0, plain.length());
    }
}
