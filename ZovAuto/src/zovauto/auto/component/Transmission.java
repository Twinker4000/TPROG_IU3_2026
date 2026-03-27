package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;

import java.util.concurrent.ThreadLocalRandom;

public class Transmission extends Component {
    private double coefficient;            // Коэффициент эффективности
    private double maxTorqueRating;        // максимальный крутящий момент, который выдерживает
    private int gearCount;                 // количество передач (влияет на ускорение vs максимальную скорость)

    public Transmission(ComponentGrade grade) {
        super(grade);
        generateTransmissionParams();
    }

    private void generateTransmissionParams() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        // Количество передач влияет на баланс acceleration vs coefficient
        gearCount = 5 + random.nextInt(4); // 5-8 передач
        // Trade-off: больше передач → лучше acceleration, хуже coefficient
        if (gearCount <= 6) {
            // Мало передач: высокий coefficient, низкий acceleration bonus
            coefficient = random.nextDouble(0.85, 0.95) * getGradeFactor();
            maxTorqueRating = random.nextDouble(500, 800) * getGradeFactor();
        } else {
            // Много передач: ниже coefficient, высокий acceleration bonus
            coefficient = random.nextDouble(0.75, 0.88) * getGradeFactor();
            maxTorqueRating = random.nextDouble(800, 1100) * getGradeFactor();
        }

        // Цена зависит от количества передач и рейтинга крутящего момента
        setPrice((80_000 + gearCount * 15_000 + maxTorqueRating * 100)
                * getGradeFactor()
                * random.nextDouble(1,1.2));
    }

    @Override
    public String getType() {
        return "Transmission";
    }

    @Override
    public String toString(){
        return getGradeStr() + " " +gearCount+ "-Gear " + getType() + " " + getWear() + "% " + getPriceWithWear() + "$";
    }


    public String canWorkWithEngine(Engine engine) {
        if (engine.getTorque() > maxTorqueRating) { // Допустимое превышение
            return String.format("Крутящий момент двигателя %.0f Нм превышает предел трансмиссии %.0f Нм",
                    engine.getTorque(), maxTorqueRating);
        }
        return "OK";
    }


    public double getCoefficient()  { return coefficient; }
    public int getGearCount()       { return gearCount; }

    public String toDetailedString() {
        return  String.format("  ╔═ %s Трансмиссия ═══════════════════%n", getGradeStr()) +
                String.format("  ║ Передачи:         %d%n", gearCount) +
                String.format("  ║ Эффективность:    %.2f%n", coefficient) +
                String.format("  ║ Макс. момент:     %,.0f Нм%n", maxTorqueRating) +
                String.format("  ║ Износ:            %d%%%n", getWear()) +
                String.format("  ║ Цена:             %,d$%n", getPriceWithWear()) +
                              "  ╚══════════════════════════════════════";
    }
}