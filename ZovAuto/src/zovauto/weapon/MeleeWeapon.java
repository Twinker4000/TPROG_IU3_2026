package zovauto.weapon;

import java.io.Serial;
import java.util.concurrent.ThreadLocalRandom;

public class MeleeWeapon extends Weapon {
    @Serial private static final long serialVersionUID = 1L;

    private final double range; // дальность (всегда 1 — только сосед)

    private static final String[] NAMES = {
            "Таранный бампер", "Боковые шипы", "Электроразрядник",
            "Крюк-захват", "Пила Дагона", "Щупальце Ктулху"
    };

    public MeleeWeapon() {
        super(
                randomName(),
                WeaponType.MELEE,
                ThreadLocalRandom.current().nextDouble(40, 80),
                ThreadLocalRandom.current().nextDouble(20, 60),
                ThreadLocalRandom.current().nextDouble(0.5, 0.85),
                ThreadLocalRandom.current().nextInt(30_000, 120_000)
        );
        this.range = 1;
    }

    private static String randomName() {
        return NAMES[ThreadLocalRandom.current().nextInt(NAMES.length)];
    }

    public double getRange() { return range; }

    @Override
    public String toDetailedString() {
        return String.format("""
                  ╔═ %s [БЛИЖНИЙ БОЙ] ══════════════════
                  ║ Урон:       %.1f
                  ║ Точность:   %.0f%%
                  ║ Дальность:  сосед (±1)
                  ║ Масса:      %.1f кг
                  ║ Цена:       %,d$
                  ╚══════════════════════════════════════""",
                getName(), getDamage(), getAccuracy() * 100,
                getWeight(), getPrice());
    }
}