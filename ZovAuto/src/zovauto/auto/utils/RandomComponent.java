package zovauto.auto.utils;

import zovauto.auto.component.*;

import java.util.concurrent.ThreadLocalRandom;

public class RandomComponent {
    public static Engine getEngine(){
        return new Engine(ComponentGrade.getRandom(),EngineModel.getRandom());
    }

    public static Chassis getChassis() {
        return new Chassis(ComponentGrade.getRandom(), ChassisClass.getRandom());
    }

    public static Transmission getTransmission(){
        return new Transmission(ComponentGrade.getRandom());
    }

    public static Suspension getSuspension() {
        return new Suspension(ComponentGrade.getRandom(), SuspensionModel.getRandom());
    }

    public static Tires getTires() {
        return new Tires(ComponentGrade.getRandom(), TireModel.getRandom(), WeatherType.getRandom());
    }

    public static Aerodynamics getAerodynamics() {
        return new Aerodynamics(ComponentGrade.getRandom(), AeroProfile.getRandom());
    }

    public static Component getComponent(){
        return switch (ThreadLocalRandom.current().nextInt(6)){
            case 0 -> getEngine();
            case 1 -> getChassis();
            case 2 -> getTransmission();
            case 3 -> getSuspension();
            case 4 -> getTires();
            default -> getAerodynamics();
        };
    }
}
