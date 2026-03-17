package zovauto.auto.utils;

public enum EngineModel {
    ATMOSPHERIC, TURBOCHARGED, HYBRID;

    @Override
    public String toString() {
        return EnumUtils.toString(this);
    }

    public static EngineModel getRandom() {
        return EnumUtils.getRandom(EngineModel.class);
    }
}


