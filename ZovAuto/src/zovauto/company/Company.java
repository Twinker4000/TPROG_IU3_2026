package zovauto.company;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.RaceEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Company {
    private String name;
    private double budget;
    private double reputation;
    private List<Component> inventory;
    private List<CarAssembler> cars;
    private List<Pilot> pilots;
    private List<Engineer> engineers;

    public Company(String name, double budget) {
        this.name = name;
        this.budget = budget;
        this.reputation = 50;
        this.inventory = new ArrayList<>();
        this.cars = new ArrayList<>();
        this.pilots = new ArrayList<>();
        this.engineers = new ArrayList<>();
    }

    // ======================= БЮДЖЕТ =======================

    public boolean canAfford(double price) {
        return budget >= price;
    }

    public void addBudget(double amount) {
        budget += amount;
    }

    // ======================= КОМПОНЕНТЫ =======================

    public boolean buyComponent(Component component) {
        if (component == null) return false;
        int price = component.getPrice();
        if (!canAfford(price)) return false;
        budget -= price;
        inventory.add(component);
        return true;
    }

    public boolean sellComponent(Component component) {
        if (component == null || !inventory.contains(component)) return false;
        budget += component.getPrice();
        inventory.remove(component);
        return true;
    }

    /**
     * Получить компоненты определённого типа из инвентаря.
     */
    public List<Component> getComponentsByType(String type) {
        return inventory.stream()
                .filter(c -> c.getType().equals(type))
                .toList();
    }

    // ======================= СБОРКА БОЛИДА =======================

    public CarAssembler assembleCar(Chassis chassis, Engine engine, Transmission transmission,
                                    Suspension suspension, Tires tires, Aerodynamics aerodynamics) {
        // Проверяем, что всё в инвентаре
        List<Component> needed = List.of(chassis, engine, transmission, suspension, tires, aerodynamics);
        for (Component c : needed) {
            if (!inventory.contains(c)) {
                System.out.println("Компонент " + c.getType() + " не найден в инвентаре!");
                return null;
            }
        }

        CarAssembler car = new CarAssembler();
        car.setChassis(chassis);
        car.setEngine(engine);
        car.setTransmission(transmission);
        car.setSuspension(suspension);
        car.setTires(tires);
        car.setComponent(aerodynamics);

        if (!car.checkAssembler()) {
            System.out.println("Компоненты несовместимы:");
            car.getWarnings().forEach(w -> System.out.println("  ⚠ " + w));
            return null;
        }

        // Забираем из инвентаря
        needed.forEach(inventory::remove);
        cars.add(car);
        return car;
    }

    public boolean disassembleCar(CarAssembler car) {
        if (!cars.contains(car)) return false;

        returnComponentToInventory(car.getEngine());
        returnComponentToInventory(car.getChassis());
        returnComponentToInventory(car.getTransmission());
        returnComponentToInventory(car.getSuspension());
        returnComponentToInventory(car.getTires());
        returnComponentToInventory(car.getAerodynamics());

        cars.remove(car);
        return true;
    }

    private void returnComponentToInventory(Component c) {
        if (c != null && !c.isDestroyed()) {
            inventory.add(c);
        }
    }

    // ======================= ПИЛОТЫ =======================

    public boolean hirePilot(Pilot pilot) {
        if (pilot == null) return false;
        if (!canAfford(pilot.getSalary())) return false;
        budget -= pilot.getSalary();
        pilots.add(pilot);
        return true;
    }

    public boolean firePilot(Pilot pilot) {
        return pilots.remove(pilot);
    }

    // ======================= ИНЖЕНЕРЫ =======================

    public boolean hireEngineer(Engineer engineer) {
        if (engineer == null) return false;
        if (!canAfford(engineer.getSalary())) return false;
        budget -= engineer.getSalary();
        engineers.add(engineer);
        return true;
    }

    public boolean fireEngineer(Engineer engineer) {
        return engineers.remove(engineer);
    }

    // ======================= ГОНКА =======================

    /**
     * Проверка готовности к гонке: есть болид, пилот, инженер.
     */
    public boolean canRace() {
        return !cars.isEmpty() && !pilots.isEmpty() && !engineers.isEmpty();
    }

    /**
     * Создать заявку на гонку.
     */
    public RaceEntry createRaceEntry(CarAssembler car, Pilot pilot) {
        if (!cars.contains(car) || !pilots.contains(pilot)) return null;
        return new RaceEntry(name, car, pilot, new ArrayList<>(engineers));
    }

    // ======================= ГЕТТЕРЫ =======================

    public String getName()                       { return name; }
    public double getBudget()                     { return budget; }
    public double getReputation()                 { return reputation; }
    public void setReputation(double reputation)  { this.reputation = reputation; }

    public List<Component> getInventory()         { return Collections.unmodifiableList(inventory); }
    public List<CarAssembler> getCars()           { return Collections.unmodifiableList(cars); }
    public List<Pilot> getPilots()                { return Collections.unmodifiableList(pilots); }
    public List<Engineer> getEngineers()          { return Collections.unmodifiableList(engineers); }

    // ======================= ОТОБРАЖЕНИЕ =======================

    @Override
    public String toString() {
        return String.format("🏎 %s | Бюджет: %.0f$ | Болиды: %d | Пилоты: %d | Инженеры: %d | Репутация: %.0f",
                name, budget, cars.size(), pilots.size(), engineers.size(), reputation);
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder(toString()).append("\n");

        if (!pilots.isEmpty()) {
            sb.append("\n  Пилоты:\n");
            pilots.forEach(p -> sb.append("    • ").append(p).append("\n"));
        }
        if (!engineers.isEmpty()) {
            sb.append("\n  Инженеры:\n");
            engineers.forEach(e -> sb.append("    • ").append(e).append("\n"));
        }
        if (!cars.isEmpty()) {
            sb.append("\n  Болиды: ").append(cars.size()).append("\n");
        }
        if (!inventory.isEmpty()) {
            sb.append("\n  Склад: ").append(inventory.size()).append(" компонентов\n");
        }
        return sb.toString();
    }
}