package zovauto.survival;

import zovauto.weapon.Weapon;

import java.io.Serial;
import java.io.Serializable;

public record AttackResult(
        String attackerName,
        String targetName,
        Weapon weaponUsed,
        boolean hit,
        boolean targetEliminated
) implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    @Override
    public String toString() {
        if (!hit) {
            return String.format("  %s → %s: ПРОМАХ (%s)",
                    attackerName, targetName, weaponUsed.getName());
        }
        String elim = targetEliminated ? " → ВЫБЫЛ!" : "";
        return String.format("  %s → %s: ПОПАДАНИЕ%s (%s)",
                attackerName, targetName, elim, weaponUsed.getName());
    }
}