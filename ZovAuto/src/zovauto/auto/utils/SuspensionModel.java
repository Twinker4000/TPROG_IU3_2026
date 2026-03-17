package zovauto.auto.utils;

public enum SuspensionModel {
    SOFT, MEDIUM, STIFF;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static SuspensionModel getRandom() {
        return EnumUtils.getRandom(SuspensionModel.class);
    }
}
