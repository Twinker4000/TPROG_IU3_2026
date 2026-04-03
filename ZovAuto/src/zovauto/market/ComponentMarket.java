package zovauto.market;

import zovauto.auto.component.*;
import zovauto.auto.utils.RandomComponent;
import zovauto.company.Company;

import java.util.*;
import java.util.stream.Collectors;

public class ComponentMarket extends AbstractListing<Component> {

    private static final int INITIAL_PER_TYPE = 4;
    private static final int REFRESH_COUNT    = 12;
    private static final int MAX_PER_TYPE     = 6;
    private static final double SELL_FACTOR   = 0.7;

    public static final String[] TYPES =
            {"Chassis", "Engine", "Transmission", "Suspension", "Tires", "Aerodynamics"};

    public ComponentMarket() {
        super();
    }

    // ======================= ГЕНЕРАЦИЯ =======================

    @Override
    protected List<Component> generateItems(int count) {
        List<Component> generated = new ArrayList<>();
        if (items.isEmpty()) {
            for (int i = 0; i < INITIAL_PER_TYPE; i++) {
                generated.add(RandomComponent.getChassis());
                generated.add(RandomComponent.getEngine());
                generated.add(RandomComponent.getTransmission());
                generated.add(RandomComponent.getSuspension());
                generated.add(RandomComponent.getTires());
                generated.add(RandomComponent.getAerodynamics());
            }
        } else {
            for (int i = 0; i < count; i++) {
                generated.add(RandomComponent.getComponent());
            }
        }
        return generated;
    }

    @Override protected int getRefreshCount() { return REFRESH_COUNT; }
    @Override protected int getMaxSize()      { return MAX_PER_TYPE * TYPES.length; }

    // ======================= ОБНОВЛЕНИЕ =======================

    @Override
    public void refresh() {
        items.addAll(generateItems(getRefreshCount()));
        trimByType();
    }

    private void trimByType() {
        Map<String, List<Component>> byType = items.stream()
                .collect(Collectors.groupingBy(Component::getType));
        items.clear();
        for (List<Component> list : byType.values()) {
            items.addAll(list.size() > MAX_PER_TYPE
                    ? list.subList(0, MAX_PER_TYPE)
                    : list);
        }
    }

    // ======================= ПОКУПКА И ПРОДАЖА =======================

    public boolean buy(Company buyer, Component component) {
        if (!items.contains(component)) return false;
        if (buyer.buyComponent(component)) {
            removeItem(component);
            return true;
        }
        return false;
    }

    public int sell(Company seller, Component component) {
        if (component == null || !seller.removeFromInventory(component)) return 0;
        int sellPrice = (int) (component.getPrice() * SELL_FACTOR);
        seller.addBudget(sellPrice);
        items.add(component);
        return sellPrice;
    }

    // ======================= ДАННЫЕ =======================

    /**
     * Возвращает компоненты заданного типа, отсортированные по цене.
     */
    public List<Component> getByType(String type) {
        return items.stream()
                .filter(c -> c.getType().equals(type))
                .sorted(Comparator.comparingInt(Component::getPriceWithWear))
                .toList();
    }

    /**
     * Возвращает все компоненты сгруппированные по типу.
     * Порядок групп соответствует TYPES, внутри — по цене.
     */
    public LinkedHashMap<String, List<Component>> getGrouped() {
        LinkedHashMap<String, List<Component>> grouped = new LinkedHashMap<>();
        for (String type : TYPES) {
            List<Component> ofType = getByType(type);
            if (!ofType.isEmpty()) {
                grouped.put(type, ofType);
            }
        }
        return grouped;
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> List<T> getTyped(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (Component c : items) {
            if (clazz.isInstance(c)) result.add((T) c);
        }
        return result;
    }

    /**
     * Возвращает компонент по глобальному индексу
     * (нумерация совпадает с порядком в getGrouped()).
     */
    public Component getByDisplayIndex(int displayIndex) {
        int idx = 1;
        for (String type : TYPES) {
            for (Component c : getByType(type)) {
                if (idx == displayIndex) return c;
                idx++;
            }
        }
        return null;
    }

    public int getDisplaySize() {
        return items.size();
    }
}