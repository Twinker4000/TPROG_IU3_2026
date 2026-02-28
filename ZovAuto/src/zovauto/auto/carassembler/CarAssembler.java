package zovauto.auto.carassembler;

import zovauto.auto.aerodynamics.Aerodynamics;
import zovauto.auto.chassis.Chassis;
import zovauto.auto.engine.Engine;
import zovauto.auto.suspension.Suspension;
import zovauto.auto.tires.Tires;
import zovauto.auto.transmission.Transmission;

import java.util.*;


public class CarAssembler {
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
            this.chassis = null;
    }

    public void setTransmission(Transmission transmission) {
        if (transmission!=null && Objects.equals(transmission.getType(), "Transmission"))
            this.transmission = transmission;
        else
            this.chassis = null;
    }

    public void setSuspension(Suspension suspension) {
        if (suspension!=null && Objects.equals(suspension.getType(), "Suspension"))
            this.suspension = suspension;
        else
            this.chassis = null;
    }

    public void setTires(Tires tires) {
        if (tires!=null && Objects.equals(tires.getType(), "Tires"))
            this.tires = tires;
        else
            this.chassis = null;
    }

    public void setAerodynamics(Aerodynamics aerodynamics) {
        if (aerodynamics!=null && Objects.equals(aerodynamics.getType(), "Aerodynamics"))
            this.aerodynamics = aerodynamics;
        else
            this.chassis = null;
    }

    public boolean checkAssembler(){
        warnings.clear();
        if (checkComponents()){
            warnings.add("Не хватает деталей!");
        }

        // Chassis - Engine
        String chassisEngineCheck = chassis.canAcceptEngine(engine);
        if (!Objects.equals(chassisEngineCheck,"OK")) {
            warnings.add(chassisEngineCheck);
        }

        // Engine - Transmission
        String engineTransmissionCheck = transmission.canWorkWithEngine(engine);
        if (!Objects.equals(engineTransmissionCheck,"OK")) {
            warnings.add(engineTransmissionCheck);
        }

        // Chassis - Suspension
        String chassisSuspensionCheck = chassis.canAcceptSuspension(suspension);
        if (!Objects.equals(chassisSuspensionCheck, "OK")) {
            warnings.add(chassisSuspensionCheck);
        }

        // Aerodynamics - Chassis
        String aeroCheck = aerodynamics.checkCompatibilityWithChassis(chassis);
        if (!Objects.equals(aeroCheck, "OK")) {
            warnings.add(aeroCheck);
        }

        // Проверка состояния компонентов
        if (!checkComponentsWear()) {
            warnings.add("Все компоненты должны быть в рабочем состоянии!");
        }

        return warnings.isEmpty();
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
}
