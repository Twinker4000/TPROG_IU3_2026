package zovauto.company;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.EngineerSpec;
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
    private List<String> lastAssemblyWarnings;

    public Company(String name, double budget) {
        this.name = name;
        this.budget = budget;
        this.reputation = 50;
        this.inventory = new ArrayList<>();
        this.cars = new ArrayList<>();
        this.pilots = new ArrayList<>();
        this.engineers = new ArrayList<>();
        this.lastAssemblyWarnings = new ArrayList<>();
    }

    // ======================= БЮДЖЕТ =======================

    public boolean canAfford(double price) {
        return budget >= price;
    }

    public void addBudget(double amount) {
        budget += amount;
    }

    public void deductBudget(double amount) {
        budget -= amount;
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

    public boolean removeFromInventory(Component component) {
        return inventory.remove(component);
    }

    public List<Component> getComponentsByType(String type) {
        return inventory.stream()
                .filter(c -> c.getType().equals(type))
                .toList();
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> List<T> getTypedComponents(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (Component c : inventory) {
            if (clazz.isInstance(c)) {
                result.add((T) c);
            }
        }
        return result;
    }

    // ======================= СБОРКА БОЛИДА =======================

    public CarAssembler assembleCar(Chassis chassis, Engine engine, Transmission transmission,
                                    Suspension suspension, Tires tires, Aerodynamics aerodynamics) {
        lastAssemblyWarnings.clear();

        List<Component> needed = List.of(chassis, engine, transmission, suspension, tires, aerodynamics);
        for (Component c : needed) {
            if (!inventory.contains(c)) {
                lastAssemblyWarnings.add("Компонент " + c.getType() + " не найден в инвентаре!");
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
            lastAssemblyWarnings.addAll(car.getWarnings());
            return null;
        }

        needed.forEach(inventory::remove);
        cars.add(car);
        return car;
    }

    public boolean disassembleCar(CarAssembler car) {
        if (!cars.contains(car)) return false;
        returnIfNotDestroyed(car.getEngine());
        returnIfNotDestroyed(car.getChassis());
        returnIfNotDestroyed(car.getTransmission());
        returnIfNotDestroyed(car.getSuspension());
        returnIfNotDestroyed(car.getTires());
        returnIfNotDestroyed(car.getAerodynamics());
        cars.remove(car);
        return true;
    }

    private void returnIfNotDestroyed(Component c) {
        if (c != null && !c.isDestroyed()) {
            inventory.add(c);
        }
    }

    // ======================= ПИЛОТЫ =======================

    public boolean hirePilot(Pilot pilot) {
        if (pilot == null || !canAfford(pilot.getSalary())) return false;
        budget -= pilot.getSalary();
        pilots.add(pilot);
        return true;
    }

    public boolean firePilot(Pilot pilot) {
        return pilots.remove(pilot);
    }

    // ======================= ИНЖЕНЕРЫ =======================

    public boolean hireEngineer(Engineer engineer) {
        if (engineer == null || !canAfford(engineer.getSalary())) return false;
        budget -= engineer.getSalary();
        engineers.add(engineer);
        return true;
    }

    public boolean fireEngineer(Engineer engineer) {
        return engineers.remove(engineer);
    }

    // ======================= ГОНКА =======================

    public boolean canRace() {
        if (cars.isEmpty() || pilots.isEmpty() || engineers.isEmpty()) return false;
        return cars.stream().anyMatch(c -> !c.hasDestroyedComponents());
    }

    public RaceEntry createRaceEntry(CarAssembler car, Pilot pilot) {
        if (!cars.contains(car) || !pilots.contains(pilot)) return null;
        return new RaceEntry(name, car, pilot, new ArrayList<>(engineers));
    }

    // ======================= РЕМОНТ =======================

    public Engineer getBestMechanic() {
        return engineers.stream()
                .filter(e -> e.getSpecialization() == EngineerSpec.MECHANIC)
                .max((a, b) -> Double.compare(a.getSkillLevel(), b.getSkillLevel()))
                .orElse(null);
    }

    // ======================= ГЕТТЕРЫ =======================

    public String getName()                          { return name; }
    public double getBudget()                        { return budget; }
    public double getReputation()                    { return reputation; }
    public void setReputation(double r)              { this.reputation = r; }
    public List<String> getLastAssemblyWarnings()    { return lastAssemblyWarnings; }
    public List<Component> getInventory()            { return Collections.unmodifiableList(inventory); }
    public List<CarAssembler> getCars()              { return Collections.unmodifiableList(cars); }
    public List<Pilot> getPilots()                   { return Collections.unmodifiableList(pilots); }
    public List<Engineer> getEngineers()             { return Collections.unmodifiableList(engineers); }

    @Override
    public String toString() {
        return String.format("%s | Бюджет: %,.0f$ | Болиды: %d | Пилоты: %d | Инженеры: %d",
                name, budget, cars.size(), pilots.size(), engineers.size());
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder(toString()).append("\n");
        if (!pilots.isEmpty()) {
            sb.append("\n  Пилоты:\n");
            pilots.forEach(p -> sb.append("    ").append(p).append("\n"));
        }
        if (!engineers.isEmpty()) {
            sb.append("  Инженеры:\n");
            engineers.forEach(e -> sb.append("    ").append(e).append("\n"));
        }
        if (!cars.isEmpty()) {
            sb.append("  Болиды:\n");
            for (int i = 0; i < cars.size(); i++) {
                sb.append("    #").append(i + 1).append(" ").append(cars.get(i)).append("\n");
            }
        }
        if (!inventory.isEmpty()) {
            sb.append("  Склад: ").append(inventory.size()).append(" компонентов\n");
        }
        return sb.toString();
    }
}