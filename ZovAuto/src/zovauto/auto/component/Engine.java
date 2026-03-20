package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.EngineModel;
import zovauto.auto.utils.SuspensionModel;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Engine extends Component {
    private EngineModel model;          // ATMOSPHERIC, TURBOCHARGED, HYBRID
    private double torque;              // Максимальный крутящий момент
    private double maxSpeed;             // Максимальная скорость
    private double acceleration;         // Ускорение
    private double weight;               // Масса двигателя
    private double heatOutput;

    public Engine(ComponentGrade grade, EngineModel model) {
        super(grade);
        this.model = model;
        generateEngineParams();
    }

    private void generateEngineParams() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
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
        setPrice(basePrice * getGradeFactor() * random.nextDouble(0.8,1.2));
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
        return model.toString();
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


    public double getMaxSpeed()    { return maxSpeed; }
    public double getAcceleration(){ return acceleration; }
    public double getHeatOutput()  { return heatOutput; }


    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ╔═ %s %s Двигатель ═══════════════════%n", getEngineModelStr(), getGradeStr()));
        sb.append(String.format("  ║ Крутящий момент:  %,.0f Нм%n", torque));
        sb.append(String.format("  ║ Макс. скорость:   %,.0f км/ч%n", maxSpeed));
        sb.append(String.format("  ║ Ускорение:        %,.1f%n", acceleration));
        sb.append(String.format("  ║ Масса:            %,.1f кг%n", weight));
        sb.append(String.format("  ║ Тепловыделение:   %,.1f%n", heatOutput));
        sb.append(String.format("  ║ Износ:            %d%%%n", getWear()));
        sb.append(String.format("  ║ Цена:             %,d$%n", getPrice()));
        sb.append(              "  ╚══════════════════════════════════════");
        return sb.toString();
    }
}