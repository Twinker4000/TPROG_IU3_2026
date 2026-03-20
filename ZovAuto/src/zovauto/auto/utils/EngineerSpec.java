package zovauto.auto.utils;

public enum EngineerSpec {
    MECHANIC, AERODYNAMICIST, ELECTRICIAN;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static EngineerSpec getRandom() {
        return EnumUtils.getRandom(EngineerSpec.class);
    }
}