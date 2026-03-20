package zovauto.market;

import zovauto.auto.component.*;
import zovauto.auto.utils.RandomComponent;
import zovauto.company.Company;

import java.util.*;
import java.util.stream.Collectors;

public class Market {
    private List<Component> components;
    private static final int INITIAL_PER_TYPE = 4;
    private static final int REFRESH_COUNT = 12;
    private static final int MAX_PER_TYPE = 6;
    private static final double SELL_FACTOR = 0.7;

    public Market() {
        components = new ArrayList<>();
        generateInitial();
    }

    private void generateInitial() {
        for (int i = 0; i < INITIAL_PER_TYPE; i++) {
            components.add(RandomComponent.getChassis());
            components.add(RandomComponent.getEngine());
            components.add(RandomComponent.getTransmission());
            components.add(RandomComponent.getSuspension());
            components.add(RandomComponent.getTires());
            components.add(RandomComponent.getAerodynamics());
        }
    }

    public void refresh() {
        for (int i = 0; i < REFRESH_COUNT; i++) {
            components.add(RandomComponent.getComponent());
        }
        trimExcess();
    }

    private void trimExcess() {
        Map<String, List<Component>> byType = components.stream()
                .collect(Collectors.groupingBy(Component::getType));
        components.clear();
        for (List<Component> list : byType.values()) {
            components.addAll(list.size() > MAX_PER_TYPE ? list.subList(0, MAX_PER_TYPE) : list);
        }
    }

    // ======================= ПОКУПКА/ПРОДАЖА =======================

    public boolean buy(Company buyer, Component component) {
        if (!components.contains(component)) return false;
        if (buyer.buyComponent(component)) {
            components.remove(component);
            return true;
        }
        return false;
    }

    public int sell(Company seller, Component component) {
        if (component == null || !seller.removeFromInventory(component)) return 0;
        int sellPrice = (int) (component.getPrice() * SELL_FACTOR);
        seller.addBudget(sellPrice);
        components.add(component);
        return sellPrice;
    }

    // ======================= ДОСТУП =======================

    public List<Component> getAll() {
        return Collections.unmodifiableList(components);
    }

    public List<Component> getByType(String type) {
        return components.stream().filter(c -> c.getType().equals(type)).toList();
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> List<T> getTyped(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (Component c : components) {
            if (clazz.isInstance(c)) result.add((T) c);
        }
        return result;
    }

    public boolean isEmpty() {
        return components.isEmpty();
    }

    // ======================= ОТОБРАЖЕНИЕ =======================

    public String display() {
        String[] types = {"Chassis", "Engine", "Transmission", "Suspension", "Tires", "Aerodynamics"};
        String[] labels = {"═ ШАССИ", "═ ДВИГАТЕЛИ", "═ ТРАНСМИССИИ", "═ ПОДВЕСКИ", "═ ШИНЫ", "═ АЭРОДИНАМИКА"};

        StringBuilder sb = new StringBuilder();
        sb.append("\n  ╔══════════════════ РЫНОК ══════════════════╗\n");
        int globalIdx = 1;

        for (int t = 0; t < types.length; t++) {
            List<Component> ofType = getByType(types[t]);
            if (ofType.isEmpty()) continue;
            sb.append(String.format("  ║ %s (%d шт.)%n", labels[t], ofType.size()));
            sb.append("  ╟──────────────────────────────────────────\n");
            for (Component c : ofType) {
                sb.append(String.format("  ║  %2d) %s%n", globalIdx++, c));
            }
            sb.append("  ║\n");
        }
        sb.append("  ╚══════════════════════════════════════════╝");
        return sb.toString();
    }

    /**
     * Возвращает компонент по глобальному индексу (как в display).
     */
    public Component getByDisplayIndex(int displayIndex) {
        String[] types = {"Chassis", "Engine", "Transmission", "Suspension", "Tires", "Aerodynamics"};
        int idx = 1;
        for (String type : types) {
            for (Component c : getByType(type)) {
                if (idx == displayIndex) return c;
                idx++;
            }
        }
        return null;
    }

    public int getDisplaySize() {
        return components.size();
    }

    public static double getSellFactor() {
        return SELL_FACTOR;
    }
}