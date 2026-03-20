package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.SuspensionModel;

import java.util.concurrent.ThreadLocalRandom;

public class Suspension extends Component {
    private SuspensionModel suspensionModel;        // SOFT, MEDIUM, STIFF
    private double corneringBonus;       // Бонус к прохождению поворотов
    private double stabilityRating;       // стабильность на прямых
    private double weight;
    //    private List<String> compatibleChassis; // Совместимые шасси

    public Suspension(ComponentGrade grade, SuspensionModel model) {
        super(grade);
        this.suspensionModel = model;
        weight = 25.0;
        generateSuspensionParams();
    }

    private void generateSuspensionParams() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        switch (suspensionModel) {
            case SOFT:
                // Высокий cornering, низкая stability
                corneringBonus = random.nextDouble(75, 95) * getGradeFactor();
                stabilityRating = random.nextDouble(40, 60) * getGradeFactor();
                break;

            case MEDIUM:
                // Баланс
                corneringBonus = random.nextDouble(60, 80) * getGradeFactor();
                stabilityRating = random.nextDouble(60, 80) * getGradeFactor();
                break;

            case STIFF:
                // Низкий cornering, высокая stability
                corneringBonus = random.nextDouble(45, 65) * getGradeFactor();
                stabilityRating = random.nextDouble(80, 100) * getGradeFactor();
                break;
        }

        // Цена
        double basePrice = 60_000;
        setPrice(basePrice * getGradeFactor() * random.nextDouble(1,1.25));
    }

    @Override
    public String getType() {
        return "Suspension";
    }

    @Override
    public String toString(){
        return getSuspensionModelStr()+ " " + getGradeStr() + " " + getType() + " " + getWear() + "% " + getPrice() + "$";
    }

    public String getSuspensionModelStr(){
        return switch (suspensionModel){
            case SOFT -> "Soft";
            case MEDIUM -> "Medium";
            case STIFF -> "Stiff";
        };
    }

    public SuspensionModel getSuspensionModel() {
        return suspensionModel;
    }
    //    public boolean isCompatibleWith(Chassis chassis) {
    //        return compatibleChassis.contains(chassis.getModel());
    //    }


    public double getCorneringBonus() { return corneringBonus; }
    public double getStabilityRating(){ return stabilityRating; }
    public double getWeight()         { return weight; }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ╔═ %s %s Подвеска ═════════════════════%n", getSuspensionModelStr(), getGradeStr()));
        sb.append(String.format("  ║ Повороты:         %,.1f%n", corneringBonus));
        sb.append(String.format("  ║ Стабильность:     %,.1f%n", stabilityRating));
        sb.append(String.format("  ║ Масса:            %,.1f кг%n", weight));
        sb.append(String.format("  ║ Износ:            %d%%%n", getWear()));
        sb.append(String.format("  ║ Цена:             %,d$%n", getPrice()));
        sb.append(              "  ╚══════════════════════════════════════");
        return sb.toString();
    }
}