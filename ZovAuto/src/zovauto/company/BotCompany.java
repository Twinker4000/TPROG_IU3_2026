package zovauto.company;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.EngineerSpec;
import zovauto.market.EngineerSchool;
import zovauto.market.Market;
import zovauto.market.PilotSchool;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BotCompany extends Company {

    private static final String[] BOT_NAMES = {
            "Мискатоник Моторспорт", "Иннсмаут Рейсинг", "Данвич Динамикс",
            "Ктулху Кар Груп", "Юггот Инжиниринг", "Кадат Хайтс Рейсинг",
            "Ультар Спринт Тим", "Шогготс Серкит", "Дагон Моторс"
    };
    private static int nameIndex = 0;

    public BotCompany(double budget) {
        super(nextName(), budget);
    }

    private static String nextName() {
        String name = BOT_NAMES[nameIndex % BOT_NAMES.length];
        nameIndex++;
        return name;
    }

    // ======================= ПОДГОТОВКА К ГОНКЕ =======================

    public void prepareForRace(Market market, PilotSchool pilotSchool, EngineerSchool engineerSchool) {
        ensurePilot(pilotSchool);
        ensureEngineer(engineerSchool);
        cleanupBrokenCars();
        ensureCar(market);
        autoRepair();
    }

    // ======================= НАЙМ =======================

    private void ensurePilot(PilotSchool school) {
        if (!getPilots().isEmpty()) return;
        school.getAvailable().stream()
                .filter(p -> canAfford(p.getSalary()))
                .min(Comparator.comparingInt(Pilot::getSalary))
                .ifPresent(p -> school.hire(this, p));
    }

    private void ensureEngineer(EngineerSchool school) {
        if (!getEngineers().isEmpty()) return;
        school.getAvailable().stream()
                .filter(e -> canAfford(e.getSalary()))
                .min(Comparator.comparingInt(Engineer::getSalary))
                .ifPresent(e -> school.hire(this, e));
    }

    // ======================= УПРАВЛЕНИЕ БОЛИДАМИ =======================

    private void cleanupBrokenCars() {
        List<CarAssembler> broken = getCars().stream()
                .filter(CarAssembler::hasDestroyedComponents)
                .toList();
        for (CarAssembler car : broken) {
            disassembleCar(car);
        }
    }

    private void ensureCar(Market market) {
        // Уже есть рабочий болид
        if (getCars().stream().anyMatch(c -> !c.hasDestroyedComponents())) return;

        // Попробовать собрать из инвентаря
        if (tryAssembleFromInventory()) return;

        // Продать лишние компоненты обратно на рынок
        sellAllInventory(market);

        // Купить совместимый набор
        buyCompatibleSetAndAssemble(market);
    }

    // ======================= СБОРКА ИЗ ИНВЕНТАРЯ =======================

    private boolean tryAssembleFromInventory() {
        List<Chassis> chassisList = getTypedComponents(Chassis.class);
        List<Engine> engineList = getTypedComponents(Engine.class);
        List<Transmission> transList = getTypedComponents(Transmission.class);
        List<Suspension> suspList = getTypedComponents(Suspension.class);
        List<Tires> tiresList = getTypedComponents(Tires.class);
        List<Aerodynamics> aeroList = getTypedComponents(Aerodynamics.class);

        if (chassisList.isEmpty() || engineList.isEmpty() || transList.isEmpty()
                || suspList.isEmpty() || tiresList.isEmpty() || aeroList.isEmpty()) {
            return false;
        }

        for (Chassis ch : chassisList) {
            for (Engine en : engineList) {
                if (!"OK".equals(ch.canAcceptEngine(en))) continue;
                for (Transmission tr : transList) {
                    if (!"OK".equals(tr.canWorkWithEngine(en))) continue;
                    for (Suspension su : suspList) {
                        if (!"OK".equals(ch.canAcceptSuspension(su))) continue;
                        for (Aerodynamics ae : aeroList) {
                            if (!"OK".equals(ae.checkCompatibilityWithChassis(ch))) continue;
                            CarAssembler car = assembleCar(ch, en, tr, su, tiresList.getFirst(), ae);
                            if (car != null) return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // ======================= ПОКУПКА С РЫНКА =======================

    private void sellAllInventory(Market market) {
        for (Component c : new ArrayList<>(getInventory())) {
            market.sell(this, c);
        }
    }

    private boolean buyCompatibleSetAndAssemble(Market market) {
        List<Chassis> marketChassis = new ArrayList<>(market.getTyped(Chassis.class));
        List<Engine> marketEngines = new ArrayList<>(market.getTyped(Engine.class));
        List<Transmission> marketTrans = new ArrayList<>(market.getTyped(Transmission.class));
        List<Suspension> marketSusp = new ArrayList<>(market.getTyped(Suspension.class));
        List<Tires> marketTires = new ArrayList<>(market.getTyped(Tires.class));
        List<Aerodynamics> marketAero = new ArrayList<>(market.getTyped(Aerodynamics.class));

        // Сортируем по цене (дешёвые сначала)
        marketChassis.sort(Comparator.comparingInt(Component::getPrice));
        marketEngines.sort(Comparator.comparingInt(Component::getPrice));
        marketTrans.sort(Comparator.comparingInt(Component::getPrice));

        for (Chassis ch : marketChassis) {
            for (Engine en : marketEngines) {
                if (!"OK".equals(ch.canAcceptEngine(en))) continue;

                for (Transmission tr : marketTrans) {
                    if (!"OK".equals(tr.canWorkWithEngine(en))) continue;

                    Suspension su = findCompatible(marketSusp, s ->
                            "OK".equals(ch.canAcceptSuspension(s)));
                    if (su == null) continue;

                    Aerodynamics ae = findCompatible(marketAero, a ->
                            "OK".equals(a.checkCompatibilityWithChassis(ch)));
                    if (ae == null) ae = marketAero.isEmpty() ? null : marketAero.getFirst();
                    if (ae == null) continue;

                    Tires ti = marketTires.isEmpty() ? null : marketTires.getFirst();
                    if (ti == null) continue;

                    int total = ch.getPrice() + en.getPrice() + tr.getPrice()
                            + su.getPrice() + ti.getPrice() + ae.getPrice();
                    if (!canAfford(total)) continue;

                    // Покупаем всё
                    market.buy(this, ch);
                    market.buy(this, en);
                    market.buy(this, tr);
                    market.buy(this, su);
                    market.buy(this, ti);
                    market.buy(this, ae);

                    CarAssembler car = assembleCar(ch, en, tr, su, ti, ae);
                    if (car != null) return true;

                    // Если сборка провалилась — компоненты в инвентаре, попробуем позже
                    return false;
                }
            }
        }
        return false;
    }

    private <T> T findCompatible(List<T> list, java.util.function.Predicate<T> predicate) {
        return list.stream().filter(predicate).findFirst().orElse(null);
    }

    // ======================= РЕМОНТ =======================

    private void autoRepair() {
        Engineer mechanic = getBestMechanic();
        if (mechanic == null) return;

        for (CarAssembler car : getCars()) {
            if (car.isIncomplete() || car.hasDestroyedComponents()) continue;
            Component[] comps = {car.getEngine(), car.getChassis(), car.getTransmission(),
                    car.getSuspension(), car.getTires(), car.getAerodynamics()};
            for (Component c : comps) {
                if (c.getWear() > 30 && !c.isDestroyed()) {
                    mechanic.repairComponent(c);
                }
            }
        }
    }

    // ======================= ФАБРИКА БОТОВ =======================

    public static List<BotCompany> generateBots(int count) {
        List<BotCompany> bots = new ArrayList<>();
        java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double budget = r.nextDouble(800_000, 2_500_000);
            bots.add(new BotCompany(budget));
        }
        return bots;
    }
}