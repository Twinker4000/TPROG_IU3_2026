package zovauto.auto.utils;

public enum ComponentGrade {
    BUDGET, STANDARD, PREMIUM;

    public double getFactor(){
        return switch(this) {
            case BUDGET -> 0.7;
            case STANDARD -> 1.0;
            case PREMIUM -> 1.5;
        };
    }

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static ComponentGrade getRandom() {
        return EnumUtils.getRandom(ComponentGrade.class);
    }
}
