package zovauto.auto.utils;

public enum ChassisClass {
    LIGHTWEIGHT, BALANCED, HEAVY_DUTY;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static ChassisClass getRandom() {
        return EnumUtils.getRandom(ChassisClass.class);
    }
}
