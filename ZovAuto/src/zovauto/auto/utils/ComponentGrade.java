package zovauto.auto.utils;

import java.util.Random;

public enum ComponentGrade {
    BUDGET, STANDARD, PREMIUM;

    public static ComponentGrade randomGrade(Random random){
        return switch (random.nextInt(3)){
            case 1 -> ComponentGrade.STANDARD;
            case 2 -> ComponentGrade.PREMIUM;
            default -> ComponentGrade.BUDGET;
        };
    }

    public double getFactor(){
        return switch(this) {
            case BUDGET -> 0.7;
            case STANDARD -> 1.0;
            case PREMIUM -> 1.5;
        };
    }

    public String getString() {
        return switch(this) {
            case BUDGET -> "Budget";
            case STANDARD -> "Standard";
            case PREMIUM -> "Premium";
        };
    }
}
