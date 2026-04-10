package zovauto.weapon;

import java.io.Serial;
import java.util.concurrent.ThreadLocalRandom;

public class RangedWeapon extends Weapon {
    @Serial private static final long serialVersionUID = 1L;

    private final double falloff; // штраф точности за каждую позицию расстояния

    private static final String[] NAMES = {
            "Ракетница Р'льеха", "Пушка Мискатоника", "Торпеда Иннсмаута",
            "Лазер Юггота", "Миномёт Данвича", "Плазмомёт Кадата"
    };

    public RangedWeapon() {
        super(
                randomName(),
                WeaponType.RANGED,
                ThreadLocalRandom.current().nextDouble(50, 100),
                ThreadLocalRandom.current().nextDouble(40, 90),
                ThreadLocalRandom.current().nextDouble(0.3, 0.65),
                ThreadLocalRandom.current().nextInt(80_000, 250_000)
        );
        this.falloff = ThreadLocalRandom.current().nextDouble(0.05, 0.15);
    }

    private static String randomName() {
        return NAMES[ThreadLocalRandom.current().nextInt(NAMES.length)];
    }

    public double getFalloff() { return falloff; }

    /**
     * Реальный шанс попадания с учётом расстояния до цели.
     * distance = разница позиций в standings.
     */
    public double getHitChance(int distance) {
        return Math.max(0.05, getAccuracy() - falloff * (distance - 1));
    }

    @Override
    public String toDetailedString() {
        return String.format("""
                  ╔═ %s [ДАЛЬНИЙ БОЙ] ══════════════════
                  ║ Урон:       %.1f
                  ║ Точность:   %.0f%% (базовая)
                  ║ Спад/клетку:%.0f%%
                  ║ Дальность:  любая цель
                  ║ Масса:      %.1f кг
                  ║ Цена:       %,d$
                  ╚══════════════════════════════════════""",
                getName(), getDamage(), getAccuracy() * 100,
                falloff * 100, getWeight(), getPrice());
    }
}