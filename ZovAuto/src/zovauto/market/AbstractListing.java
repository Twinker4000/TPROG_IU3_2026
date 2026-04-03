package zovauto.market;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AbstractListing<T> {

    protected List<T> items;

    protected AbstractListing() {
        this.items = new ArrayList<>();
        generateInitial();
    }

    // ======================= АБСТРАКТНЫЕ МЕТОДЫ =======================

    protected abstract List<T> generateItems(int count);

    // ======================= НАСТРАИВАЕМЫЕ ПАРАМЕТРЫ =======================

    protected int getInitialCount() { return 5; }
    protected int getRefreshCount() { return 3; }
    protected int getMaxSize()      { return 8; }

    // ======================= ОБЩАЯ ЛОГИКА =======================

    private void generateInitial() {
        items.addAll(generateItems(getInitialCount()));
    }

    public void refresh() {
        items.addAll(generateItems(getRefreshCount()));
        trimToMaxSize();
    }

    private void trimToMaxSize() {
        while (items.size() > getMaxSize()) {
            items.removeFirst();
        }
    }

    // ======================= ДОСТУП К ДАННЫМ =======================

    public List<T> getAvailable() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public T getByIndex(int index) {
        if (index < 1 || index > items.size()) return null;
        return items.get(index - 1);
    }

    protected boolean removeItem(T item) {
        return items.remove(item);
    }

    public boolean contains(T item) {
        return items.contains(item);
    }
}