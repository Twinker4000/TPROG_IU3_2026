package zovauto.survival;

import zovauto.auto.CarAssembler;
import zovauto.weapon.MeleeWeapon;
import zovauto.weapon.RangedWeapon;
import zovauto.weapon.Weapon;
import zovauto.weapon.WeaponType;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArmedCar implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private static final int MAX_MELEE  = 2;
    private static final int MAX_RANGED = 1;

    // Максимальный суммарный вес болида с оружием
    private static final double MAX_TOTAL_WEIGHT = 800.0;

    private final CarAssembler car;
    private final List<MeleeWeapon>  meleeWeapons  = new ArrayList<>();
    private RangedWeapon             rangedWeapon  = null;

    public ArmedCar(CarAssembler car) {
        if (car == null || car.isIncomplete()) {
            throw new IllegalArgumentException("Болид неполный или null");
        }
        this.car = car;
    }

    // ======================= ДОБАВЛЕНИЕ ОРУЖИЯ =======================

    public WeaponAddResult addWeapon(Weapon weapon) {
        if (weapon == null) return WeaponAddResult.NULL_WEAPON;

        if (!checkWeightLimit(weapon)) return WeaponAddResult.TOO_HEAVY;

        if (weapon.getType() == WeaponType.MELEE) {
            if (meleeWeapons.size() >= MAX_MELEE) return WeaponAddResult.SLOT_FULL;
            meleeWeapons.add((MeleeWeapon) weapon);
            return WeaponAddResult.OK;
        }

        if (weapon.getType() == WeaponType.RANGED) {
            if (rangedWeapon != null) return WeaponAddResult.SLOT_FULL;
            rangedWeapon = (RangedWeapon) weapon;
            return WeaponAddResult.OK;
        }

        return WeaponAddResult.UNKNOWN_TYPE;
    }

    public boolean removeWeapon(Weapon weapon) {
        if (weapon == null) return false;
        if (weapon.getType() == WeaponType.MELEE) {
            return meleeWeapons.removeIf(w -> w.getId().equals(weapon.getId()));
        }
        if (rangedWeapon != null && rangedWeapon.getId().equals(weapon.getId())) {
            rangedWeapon = null;
            return true;
        }
        return false;
    }

    // ======================= ПРОВЕРКИ =======================

    private boolean checkWeightLimit(Weapon weapon) {
        return getTotalWeight() + weapon.getWeight() <= MAX_TOTAL_WEIGHT;
    }

    public double getTotalWeight() {
        double weaponWeight = meleeWeapons.stream()
                .mapToDouble(Weapon::getWeight).sum();
        if (rangedWeapon != null) weaponWeight += rangedWeapon.getWeight();
        return car.getTotalWeight() + weaponWeight;
    }

    public boolean hasAnyWeapon() {
        return !meleeWeapons.isEmpty() || rangedWeapon != null;
    }

    public int getAttackCount() {
        return meleeWeapons.size() + (rangedWeapon != null ? 1 : 0);
    }

    // ======================= ГЕТТЕРЫ =======================

    public CarAssembler getCar()                    { return car; }
    public List<MeleeWeapon> getMeleeWeapons()      { return Collections.unmodifiableList(meleeWeapons); }
    public RangedWeapon getRangedWeapon()            { return rangedWeapon; }

    public List<Weapon> getAllWeapons() {
        List<Weapon> all = new ArrayList<>(meleeWeapons);
        if (rangedWeapon != null) all.add(rangedWeapon);
        return Collections.unmodifiableList(all);
    }

    public int getMeleeSlotsFree()  { return MAX_MELEE  - meleeWeapons.size(); }
    public boolean hasRangedSlot()  { return rangedWeapon == null; }

    @Override
    public String toString() {
        return String.format("%s | Оружие: %d шт. | Вес: %.1f кг",
                car, getAttackCount(), getTotalWeight());
    }

    // ======================= РЕЗУЛЬТАТ ДОБАВЛЕНИЯ =======================

    public enum WeaponAddResult {
        OK, TOO_HEAVY, SLOT_FULL, NULL_WEAPON, UNKNOWN_TYPE;

        public boolean isOk() { return this == OK; }

        public String getMessage() {
            return switch (this) {
                case OK           -> "Оружие установлено";
                case TOO_HEAVY    -> "Превышен допустимый вес болида";
                case SLOT_FULL    -> "Слот занят (макс 2 ближних / 1 дальнее)";
                case NULL_WEAPON  -> "Оружие не выбрано";
                case UNKNOWN_TYPE -> "Неизвестный тип оружия";
            };
        }
    }
}