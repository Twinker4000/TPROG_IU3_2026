package zovauto.auto.component;

import zovauto.auto.utils.ChassisClass;
import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.EngineModel;
import zovauto.auto.utils.SuspensionModel;

import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class Chassis extends Component {
    private ChassisClass chassisClass;      // LIGHTWEIGHT, BALANCED, HEAVY_DUTY
    private Set<EngineModel> supportedEngineTypes;
    private double maxEngineWeight;         // Максимальная масса двигателя
    private double baseHandling;            // Базовая управляемость
    private double safety;                  // Безопасность
    private double rigidity;  	            // жёсткость (влияет на совместимость с подвеской)

    @Override
    public String getType() {
        return "Chassis";
    }

    public Chassis(ComponentGrade grade, ChassisClass chassisClass) {
        super(grade);
        this.chassisClass = chassisClass;
        generateChassisParams();
    }



    private void generateChassisParams(){
        ThreadLocalRandom random = ThreadLocalRandom.current();
        // Базовые диапазоны зависят от класса шасси
        switch (chassisClass) {
            case LIGHTWEIGHT:
                // Лёгкое шасси: низкий вес двигателя, высокая управляемость, низкая безопасность
                maxEngineWeight = random.nextDouble(100, 130) * getGradeFactor();
                baseHandling = random.nextDouble(70, 90) * getGradeFactor();
                safety = random.nextDouble(40, 60) * getGradeFactor();
                rigidity = random.nextDouble(40, 65) * getGradeFactor();
                supportedEngineTypes = Set.of(EngineModel.ATMOSPHERIC);
                break;

            case BALANCED:
                // Сбалансированное: средние показатели
                maxEngineWeight = random.nextDouble(120, 150) * getGradeFactor();
                baseHandling = random.nextDouble(60, 80) * getGradeFactor();
                safety = random.nextDouble(60, 80) * getGradeFactor();
                rigidity = random.nextDouble(60, 80) * getGradeFactor();
                supportedEngineTypes = Set.of(EngineModel.ATMOSPHERIC, EngineModel.TURBOCHARGED);
                break;

            case HEAVY_DUTY:
                // Тяжёлое: высокий вес двигателя, низкая управляемость, высокая безопасность
                maxEngineWeight = random.nextDouble(140, 180) * getGradeFactor();
                baseHandling = random.nextDouble(50, 70) * getGradeFactor();
                safety = random.nextDouble(80, 100) * getGradeFactor();
                rigidity = random.nextDouble(75, 95) * getGradeFactor();
                supportedEngineTypes = Set.of(EngineModel.ATMOSPHERIC, EngineModel.TURBOCHARGED, EngineModel.HYBRID);
                break;
        }
        double basePrice = switch(chassisClass) {
            case LIGHTWEIGHT -> 100_000;
            case BALANCED -> 150_000;
            case HEAVY_DUTY -> 200_000;
        };

        setPrice(basePrice * random.nextDouble(0.8, 1.2) * getGradeFactor());

    }

    @Override
    public String toString(){
        return getChassisClassStr()+ " " + getGradeStr() + " Chassis " + getWear() + "% " + getPrice() + "$";
    }

    public String getChassisClassStr(){
        return chassisClass.toString();
    }

    public boolean canAccommodateEngine(Engine engine) {
        return (engine.getWeight() <= maxEngineWeight) && supportedEngineTypes.contains(engine.getEngineModel());
    }

    public double getRigidity() {
        return rigidity;
    }

    public double getWeight() {
        // Вес зависит от safety и rigidity
        return 50 + safety * 0.5 + rigidity * 0.3;
    }

    public String canAcceptEngine(Engine engine) {
        if (engine.getWeight() > maxEngineWeight) {
            return String.format("Двигатель %.1f кг превышает допустимую массу %.1f кг",
                    engine.getWeight(), maxEngineWeight);
        }
        if (!supportedEngineTypes.contains(engine.getEngineModel())) {
            return String.format("Каркас не поддерживает двигатели типа %s", engine.getEngineModel());
        }
        return "OK";
    }
    public String canAcceptSuspension(Suspension suspension) {
        switch (chassisClass) {
            case LIGHTWEIGHT:
                if (suspension.getSuspensionModel() == SuspensionModel.STIFF) {
                    return "Лёгкий каркас не выдержит жёсткую подвеску";
                }
                break;
            case HEAVY_DUTY:
                if (suspension.getSuspensionModel() == SuspensionModel.SOFT) {
                    return "Усиленный каркас требует средней или жёсткой подвески";
                }
                break;

            case BALANCED:
                // Любая подвеска подходит
                break;
        }

        // Проверка жёсткости
        if (suspension.getSuspensionModel() == SuspensionModel.STIFF && rigidity < 70) {
            return "Жёсткая подвеска требует каркас с жёсткостью ≥ 70";
        }

        return "OK";
    }


    public double getBaseHandling() { return baseHandling; }
    public double getSafety()       { return safety; }
    public ChassisClass getChassisClass() { return chassisClass; }


    public String toDetailedString() {
        String engineTypes = supportedEngineTypes.stream()
                .map(EngineModel::toString)
                .reduce((a, b) -> a + ", " + b)
                .orElse("—");

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ╔═ %s %s Шасси ════════════════════════%n", getChassisClassStr(), getGradeStr()));
        sb.append(String.format("  ║ Макс. масса двиг: %,.1f кг%n", maxEngineWeight));
        sb.append(String.format("  ║ Управляемость:    %,.1f%n", baseHandling));
        sb.append(String.format("  ║ Безопасность:     %,.1f%n", safety));
        sb.append(String.format("  ║ Жёсткость:        %,.1f%n", rigidity));
        sb.append(String.format("  ║ Масса:            %,.1f кг%n", getWeight()));
        sb.append(String.format("  ║ Совместимость:    %s%n", engineTypes));
        sb.append(String.format("  ║ Износ:            %d%%%n", getWear()));
        sb.append(String.format("  ║ Цена:             %,d$%n", getPrice()));
        sb.append(                "  ╚══════════════════════════════════════");
        return sb.toString();
    }
}

