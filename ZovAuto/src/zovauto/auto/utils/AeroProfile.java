package zovauto.auto.utils;

public enum AeroProfile {
    LOW_DRAG, BALANCED, HIGH_DOWNFORCE;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static AeroProfile getRandom() {
        return EnumUtils.getRandom(AeroProfile.class);
    }
}
