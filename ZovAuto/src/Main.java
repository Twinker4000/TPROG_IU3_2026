//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import zovauto.auto.aerodynamics.Aerodynamics;
import zovauto.auto.carassembler.CarAssembler;
import zovauto.auto.engine.Engine;
import zovauto.auto.suspension.Suspension;
import zovauto.auto.tires.Tires;
import zovauto.auto.transmission.Transmission;
import zovauto.auto.utils.*;
import zovauto.auto.chassis.Chassis;

void main() {
    Random random = new Random();


    Engine engine = new Engine(ComponentGrade.randomGrade(random),EngineModel.ATMOSPHERIC, random);
    System.out.println(engine);

    Chassis chassis = new Chassis(ComponentGrade.randomGrade(random), ChassisClass.BALANCED, random);
    System.out.println(chassis);

    Transmission transmission = new Transmission(ComponentGrade.randomGrade(random), random);
    System.out.println(transmission);

    Suspension suspension = new Suspension(ComponentGrade.randomGrade(random), SuspensionModel.MEDIUM, random);
    System.out.println(suspension);

    Tires tires = new Tires(ComponentGrade.randomGrade(random), TireModel.MEDIUM, WeatherType.WET, random);
    System.out.println(tires);

    Aerodynamics aerodynamics = new Aerodynamics(ComponentGrade.randomGrade(random), AeroProfile.BALANCED, random);
    System.out.println(aerodynamics);

    CarAssembler car = new CarAssembler();
    car.setChassis(chassis);
    car.setEngine(engine);
    car.setTransmission(transmission);
    car.setSuspension(suspension);
    car.setTires(tires);
    car.setAerodynamics(aerodynamics);

    System.out.println(car.checkAssembler());
    if (!car.checkAssembler()){
        for (String warning : car.getWarnings()){
            System.out.println(warning);
        }
    }

}
