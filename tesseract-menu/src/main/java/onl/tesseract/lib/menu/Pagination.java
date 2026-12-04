package onl.tesseract.lib.menu;

import onl.tesseract.lib.itembuilder.ItemBuilder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

public class Pagination<T> {

    private final Menu menu;
    private final Area area;
    private final List<T> elements;
    private final Function<T, AButton> buttonSupplier;
    private final int previousIndex;
    private final int nextIndex;
    private int page = 0;

    public Pagination(Menu menu, Area area, List<T> elements, Function<T, AButton> buttonSupplier,
                      int previousIndex, int nextIndex) {
        this.menu = menu;
        this.area = area;
        this.elements = elements;
        this.buttonSupplier = buttonSupplier;
        this.previousIndex = previousIndex;
        this.nextIndex = nextIndex;
    }

    public record Area(int start, int width, int height) {

        /** @deprecated use {@link #start()} */
        @Deprecated
        public int getStart() {
            return start;
        }

        /** @deprecated use {@link #width()} */
        @Deprecated
        public int getWidth() {
            return width;
        }

        /** @deprecated use {@link #height()} */
        @Deprecated
        public int getHeight() {
            return height;
        }
    }

    public void displayPage(int page) {
        this.page = page;
        menu.clear();

        int maxPage = elements.size() / getCountPerPage();
        int start = getCountPerPage() * page;
        int end = getCountPerPage() * (page + 1) - 1;
        Iterator<Integer> indexIterator = getAreaIndices().iterator();
        for (int i = start; i <= end; i++) {
            if (i < elements.size())
                menu.addButton(indexIterator.next(), buttonSupplier.apply(elements.get(i)));
            else
                menu.addButton(indexIterator.next(), MenuItems.Barrier.get());
        }

        menu.addButton(
                previousIndex,
                new ItemBuilder(Menu.getBackButton()).name("Précedent").build(),
                event -> displayPage(Math.max(page - 1, 0)));
        menu.addButton(
                nextIndex,
                new ItemBuilder(Menu.getBackButton()).name("Suivant").build(),
                event -> displayPage(Math.min(page + 1, maxPage - 1)));
    }

    private List<Integer> getAreaIndices() {
        int startCol = area.start() % 9;
        int startRow = area.start() / 9;
        List<Integer> indices = new ArrayList<>();
        for (int i = startRow; i <= startRow + area.height(); i++) {
            for (int j = startCol; j <= startCol + area.width(); j++) {
                indices.add(i * 9 + j);
            }
        }
        return indices;
    }

    private int getCountPerPage() {
        return area.width() * area.height();
    }

    public Menu getMenu() {
        return menu;
    }

    public Area getArea() {
        return area;
    }

    public List<T> getElements() {
        return elements;
    }

    public Function<T, AButton> getButtonSupplier() {
        return buttonSupplier;
    }

    public int getPreviousIndex() {
        return previousIndex;
    }

    public int getNextIndex() {
        return nextIndex;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }
}
