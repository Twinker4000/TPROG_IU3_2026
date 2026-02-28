package zovauto.auto.engine;

import zovauto.auto.component.Component;
import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.EngineModel;

import java.util.Random;

public class Engine extends Component {
    private EngineModel model;          // ATMOSPHERIC, TURBOCHARGED, HYBRID
    private double torque;              // Максимальный крутящий момент
    private double maxSpeed;             // Максимальная скорость
    private double acceleration;         // Ускорение
    private double weight;               // Масса двигателя
    private double heatOutput;

    public Engine(ComponentGrade grade, EngineModel model, Random random) {
        super(grade);
        this.model = model;
        generateEngineParams(random);
    }

    private void generateEngineParams(Random random) {
        switch (model) {
            case ATMOSPHERIC:
                // Легче, меньше мощность
                weight = random.nextDouble(90, 110);
                torque = random.nextDouble(400, 550) * getGradeFactor();
                maxSpeed = random.nextDouble(300, 340) * getGradeFactor();
                acceleration = random.nextDouble(60, 75) * getGradeFactor();
                heatOutput = random.nextDouble(40,60);
                break;

            case TURBOCHARGED:
                // Средний вес, высокая мощность
                weight = random.nextDouble(110, 135);
                torque = random.nextDouble(600, 800) * getGradeFactor();
                maxSpeed = random.nextDouble(340, 380) * getGradeFactor();
                acceleration = random.nextDouble(75, 90) * getGradeFactor();
                heatOutput = random.nextDouble(70,90);
                break;

            case HYBRID:
                // Самый тяжёлый, максимальная мощность, среднее тепло
                weight = random.nextDouble(135, 160);
                torque = random.nextDouble(800, 1000) * getGradeFactor();
                maxSpeed = random.nextDouble(370, 420) * getGradeFactor();
                acceleration = random.nextDouble(85, 100) * getGradeFactor();
                heatOutput = random.nextDouble(60,75);
                break;
        }

        // Цена зависит от типа и мощности
        double basePrice = switch(model) {
            case ATMOSPHERIC -> 200_000;
            case TURBOCHARGED -> 350_000;
            case HYBRID -> 500_000;
        };
        price = basePrice * getGradeFactor() * random.nextDouble(0.8,1.2);
    }

    @Override
    public String getType() {
        return "Engine";
    }

    @Override
    public String toString(){
        return getEngineModelStr()+ " " + getGradeStr() + " " + getType() + " " + getWear() + "% " + getPrice() + "$";
    }

    public String getEngineModelStr(){
        return switch(model) {
            case ATMOSPHERIC -> "Atmospheric";
            case TURBOCHARGED -> "TurboCharged";
            case HYBRID -> "Hybrid";
        };
    }

    public EngineModel getEngineModel(){
        return model;
    }

    public double getWeight() {
        return weight;
    }

    public double getTorque() {
        return torque;
    }
}