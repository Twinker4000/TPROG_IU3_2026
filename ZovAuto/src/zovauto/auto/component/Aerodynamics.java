package zovauto.auto.component;

import zovauto.auto.utils.AeroProfile;
import zovauto.auto.utils.ComponentGrade;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Aerodynamics extends Component {
    private double downforce;            // Прижимная сила
    private double dragCoefficient;      // Коэффициент сопротивления
    private AeroProfile aeroProfile;    // LOW_DRAG, BALANCED, HIGH_DOWNFORCE


    public Aerodynamics(ComponentGrade grade, AeroProfile profile) {
        super(grade);
        this.aeroProfile = profile;
        generateAeroParams();
    }

    private void generateAeroParams() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        switch (aeroProfile) {
            case LOW_DRAG:
                // Низкая прижимная сила, низкое сопротивление → скоростные трассы
                downforce = random.nextDouble(30, 50) * getGradeFactor();
                dragCoefficient = random.nextDouble(0.23, 0.28) / getGradeFactor(); // лучше = ниже
                break;

            case BALANCED:
                // Баланс
                downforce = random.nextDouble(60, 80) * getGradeFactor();
                dragCoefficient = random.nextDouble(0.32, 0.38) / getGradeFactor();
                break;

            case HIGH_DOWNFORCE:
                // Высокая прижимная сила, высокое сопротивление → технические трассы
                downforce = random.nextDouble(90, 120) * getGradeFactor();
                dragCoefficient = random.nextDouble(0.45, 0.55) / getGradeFactor();
                break;
        }

        // Цена зависит от сложности профиля
        double basePrice = aeroProfile == AeroProfile.LOW_DRAG ? 70_000 :
                (aeroProfile == AeroProfile.BALANCED ? 90_000 : 120_000);

        setPrice(basePrice * getGradeFactor() * random.nextDouble(1,1.2));
    }

    public double getWeight() {
        // Вес зависит от downforce
        return 15 + downforce * 0.1;
    }

    @Override
    public String getType() {
        return "Aerodynamics";
    }

    @Override
    public String toString(){
        return getAeroProfileStr()+ " " + getGradeStr() + " " + getType() + " " + getWear() + "% " + getPrice() + "$";
    }

    public String getAeroProfileStr(){
        return switch (aeroProfile){
            case LOW_DRAG -> "Low-drag";
            case BALANCED -> "Balanced";
            case HIGH_DOWNFORCE -> "High-downforce";
        };
    }

    public String checkCompatibilityWithChassis(Chassis chassis) {
        // Высокая прижимная сила требует жёсткий каркас
        if (downforce > 90 && chassis.getRigidity() < 70) {
            return String.format("Высокая прижимная сила %.0f кг на слабом каркасе жёсткость %.0f",
                    downforce, chassis.getRigidity());
        }
        return "OK";
    }

    public double getDownforce()       { return downforce; }
    public double getDragCoefficient() { return dragCoefficient; }
    public AeroProfile getAeroProfile(){ return aeroProfile; }


    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ╔═ %s %s Аэродинамика ═════════════%n", getAeroProfileStr(), getGradeStr()));
        sb.append(String.format("  ║ Прижимная сила:   %,.1f кг%n", downforce));
        sb.append(String.format("  ║ Сопротивление:    %.3f%n", dragCoefficient));
        sb.append(String.format("  ║ Масса:            %,.1f кг%n", getWeight()));
        sb.append(String.format("  ║ Износ:            %d%%%n", getWear()));
        sb.append(String.format("  ║ Цена:             %,d$%n", getPrice()));
        sb.append(              "  ╚══════════════════════════════════════");
        return sb.toString();
    }
}