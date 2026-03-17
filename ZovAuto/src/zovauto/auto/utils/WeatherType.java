package zovauto.auto.utils;

public enum WeatherType {
    DRY, WET;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static WeatherType getRandom() {
        return EnumUtils.getRandom(WeatherType.class);
    }
}
