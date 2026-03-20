package zovauto.auto.utils;

public enum SectionType {
    STRAIGHT, TURN, CLIMB, DESCENT;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static SectionType getRandom() {
        return EnumUtils.getRandom(SectionType.class);
    }
}