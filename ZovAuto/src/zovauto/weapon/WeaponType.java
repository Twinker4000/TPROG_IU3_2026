package zovauto.weapon;

public enum WeaponType {
    MELEE, RANGED;

    @Override
    public String toString() {
        return zovauto.auto.utils.EnumUtils.toString(this);
    }
}