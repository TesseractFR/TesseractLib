package onl.tesseract.lib.itembuilder;

/**
 * Builder de lore autonome, dont le résultat s'obtient avec {@link #get()}.
 *
 * @see AItemLoreBuilder
 */
public class ItemLoreBuilder extends AItemLoreBuilder<ItemLoreBuilder> {

    /**
     * Crée un builder avec la largeur par défaut.
     */
    public ItemLoreBuilder()
    {
    }

    /**
     * Crée un builder avec une largeur de ligne personnalisée.
     *
     * @param width largeur maximale d'une ligne, en caractères
     */
    public ItemLoreBuilder(int width)
    {
        super(width);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected ItemLoreBuilder self()
    {
        return this;
    }
}
