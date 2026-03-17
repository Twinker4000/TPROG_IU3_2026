package zovauto.auto.utils;

public enum TireModel {
    SOFT, MEDIUM, HARD;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static TireModel getRandom() {
        return EnumUtils.getRandom(TireModel.class);
    }
}
