package zovauto.auto;

import zovauto.auto.component.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class CarAssembler implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String message;
    private Object[] args; // для форматирования
    private List<String> warnings = new ArrayList<>();

    private Chassis chassis;
    private Engine engine;
    private Transmission transmission;
    private Suspension suspension;
    private Tires tires;
    private Aerodynamics aerodynamics;


    public CarAssembler() {
        setChassis(null);
        setEngine(null);
        setTransmission(null);
        setSuspension(null);
        setTires(null);
        setAerodynamics(null);
    }

    public void setChassis(Chassis chassis) {
        if (chassis != null && Objects.equals(chassis.getType(), "Chassis"))
            this.chassis = chassis;
        else
            this.chassis = null;
    }

    public void setEngine(Engine engine) {
        if (engine!=null && Objects.equals(engine.getType(), "Engine"))
            this.engine = engine;
        else
            this.engine = null;
    }

    public void setTransmission(Transmission transmission) {
        if (transmission!=null && Objects.equals(transmission.getType(), "Transmission"))
            this.transmission = transmission;
        else
            this.transmission = null;
    }

    public void setSuspension(Suspension suspension) {
        if (suspension!=null && Objects.equals(suspension.getType(), "Suspension"))
            this.suspension = suspension;
        else
            this.suspension = null;
    }

    public void setTires(Tires tires) {
        if (tires!=null && Objects.equals(tires.getType(), "Tires"))
            this.tires = tires;
        else
            this.tires = null;
    }

    public void setAerodynamics(Aerodynamics aerodynamics) {
        if (aerodynamics!=null && Objects.equals(aerodynamics.getType(), "Aerodynamics"))
            this.aerodynamics = aerodynamics;
        else
            this.aerodynamics = null;
    }
    public boolean setComponent(Component component){
        if (component==null)return false;
        switch (component.getType()) {
            case "Chassis" -> this.chassis = (Chassis) component;
            case "Engine" -> this.engine = (Engine) component;
            case "Transmission" -> this.transmission = (Transmission) component;
            case "Suspension" -> this.suspension = (Suspension) component;
            case "Tires" -> this.tires = (Tires) component;
            case "Aerodynamics" -> this.aerodynamics = (Aerodynamics) component;
            default -> {
                return false;
            }
        }
        return true;
    }

    public boolean deleteComponentByID(String checkID) {
        Component chackComponent = hasComponentWithId(checkID);
        if (chackComponent == null) return false;
        switch (chackComponent.getType()) {
            case "Chassis" -> this.chassis = null;
            case "Engine" -> this.engine = null;
            case "Transmission" -> this.transmission = null;
            case "Suspension" -> this.suspension = null;
            case "Tires" -> this.tires = null;
            case "Aerodynamics" -> this.aerodynamics = null;
            default -> {
                return false;
            }
        }
        return true;
    }

    public Component hasComponentWithId(String checkId) {
        if (checkId == null || checkId.isBlank()) {
            return null;
        }

        if (chassis != null && checkId.equals(chassis.getId())) {
            return chassis;
        }
        if (engine != null && checkId.equals(engine.getId())) {
            return engine;
        }
        if (transmission != null && checkId.equals(transmission.getId())) {
            return transmission;
        }
        if (suspension != null && checkId.equals(suspension.getId())) {
            return suspension;
        }
        if (tires != null && checkId.equals(tires.getId())) {
            return tires;
        }
        if (aerodynamics != null && checkId.equals(aerodynamics.getId())) {
            return aerodynamics;
        }

        return null;
    }


    public boolean checkAssembler(){
        warnings.clear();
        if (checkComponents()){
            warnings.add("Не хватает деталей!");
            return false;
        }

        // Chassis - Engine
        addIfNotOk(chassis.canAcceptEngine(engine));

        // Engine - Transmission
        addIfNotOk(transmission.canWorkWithEngine(engine));

        // Chassis - Suspension
        addIfNotOk(chassis.canAcceptSuspension(suspension));

        // Aerodynamics - Chassis
        addIfNotOk(aerodynamics.checkCompatibilityWithChassis(chassis));

        // Проверка состояния компонентов
        if (!checkComponentsWear()) {
            warnings.add("Есть компоненты с износом 100%!");
        }

        return warnings.isEmpty();
    }

    private void addIfNotOk(String result) {
        if (!"OK".equals(result)) warnings.add(result);
    }

    public boolean checkComponentsWear(){
        return chassis.getWear() != 100 && engine.getWear() != 100 && transmission.getWear() != 100 &&
                suspension.getWear() != 100 && tires.getWear() != 100 && aerodynamics.getWear() != 100;

    }

    public boolean checkComponents(){
        return engine == null || chassis == null || transmission == null ||
                suspension == null || tires == null || aerodynamics == null;
    }

    public List<String> getWarnings() {
        return warnings;
    }


    public Engine getEngine()             { return engine; }
    public Chassis getChassis()           { return chassis; }
    public Transmission getTransmission() { return transmission; }
    public Suspension getSuspension()     { return suspension; }
    public Tires getTires()               { return tires; }
    public Aerodynamics getAerodynamics() { return aerodynamics; }

    public boolean isIncomplete() {
        return engine == null || chassis == null || transmission == null ||
                suspension == null || tires == null || aerodynamics == null;
    }

    public double getTotalWeight() {
        if (isIncomplete()) return 0;
        return engine.getWeight() + chassis.getWeight() + suspension.getWeight()
                + tires.getWeight() + aerodynamics.getWeight() + 40; // +40 ≈ трансмиссия
    }



    public boolean hasDestroyedComponents() {
        if (isIncomplete()) return true;
        return engine.isDestroyed() || chassis.isDestroyed() || transmission.isDestroyed()
                || suspension.isDestroyed() || tires.isDestroyed() || aerodynamics.isDestroyed();
    }

    @Override
    public String toString() {
        if (isIncomplete()) return "Болид [неполная сборка]";
        return String.format("Болид | %s | %s | %s | Износ шин: %d%%",
                chassis.getChassisClassStr(), engine.getEngineModelStr(),
                aerodynamics.getAeroProfileStr(), tires.getWear());
    }

    public String toDetailedString() {
        if (isIncomplete()) return "  Болид [неполная сборка]";
        StringBuilder sb = new StringBuilder();
        sb.append("  ┌────────────── БОЛИД ──────────────────┐\n");
        sb.append(String.format("  │ Шасси:    %s %s%n", chassis.getChassisClassStr(), chassis.getGradeStr()));
        sb.append(String.format("  │ Двигатель:%s %s%n", engine.getEngineModelStr(), engine.getGradeStr()));
        sb.append(String.format("  │ КПП:      %s (%d передач)%n", transmission.getGradeStr(), transmission.getGearCount()));
        sb.append(String.format("  │ Подвеска: %s %s%n", suspension.getSuspensionModelStr(), suspension.getGradeStr()));
        sb.append(String.format("  │ Шины:     %s %s %s%n", tires.getTireModelStr(), tires.getWeatherTypeStr(), tires.getGradeStr()));
        sb.append(String.format("  │ Аэро:     %s %s%n", aerodynamics.getAeroProfileStr(), aerodynamics.getGradeStr()));
        sb.append("  ├─────────────────────────────────────────\n");
        sb.append(String.format("  │ Общий вес:     %,.1f кг%n", getTotalWeight()));
        sb.append(String.format("  │ Макс. скорость: %,.0f км/ч%n", engine.getMaxSpeed()));
        sb.append(String.format("  │ Крут. момент:  %,.0f Нм%n", engine.getTorque()));
        sb.append(String.format("  │ Управляемость: %,.1f%n", chassis.getBaseHandling()));
        sb.append(String.format("  │ Сцепление:     %,.1f%n", tires.getGrip()));
        sb.append(String.format("  │ Прижим. сила:  %,.1f кг%n", aerodynamics.getDownforce()));
        sb.append("  ├─── Износ ───────────────────────────────\n");
        sb.append(String.format("  │ Шасси:     %s%n", wearBar(chassis.getWear())));
        sb.append(String.format("  │ Двигатель: %s%n", wearBar(engine.getWear())));
        sb.append(String.format("  │ КПП:       %s%n", wearBar(transmission.getWear())));
        sb.append(String.format("  │ Подвеска:  %s%n", wearBar(suspension.getWear())));
        sb.append(String.format("  │ Шины:      %s%n", wearBar(tires.getWear())));
        sb.append(String.format("  │ Аэро:      %s%n", wearBar(aerodynamics.getWear())));
        sb.append("  └─────────────────────────────────────────");
        return sb.toString();
    }

    private String wearBar(int wear) {
        int filled = wear / 5;
        int empty = 20 - filled;
        String bar = "█".repeat(filled) + "░".repeat(empty);

        String status;
        if (wear >= 100)    status = " РАЗРУШЕН!";
        else if (wear > 80) status = " КРИТИЧНО";
        else if (wear > 50) status = " ВНИМАНИЕ";
        else                status = "";

        return String.format("[%s] %3d%%%s", bar, wear, status);
    }
}
