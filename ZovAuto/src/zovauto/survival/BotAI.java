package zovauto.survival;

import zovauto.weapon.MeleeWeapon;
import zovauto.weapon.RangedWeapon;
import zovauto.weapon.Weapon;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BotAI {

    private BotAI() {}

    /**
     * Выбирает действие бота.
     * Приоритет: атака игрока > атака соседа > обгон.
     */
    public static TurnAction chooseAction(SurvivalEntry bot,
                                          SurvivalRace race) {
        if (!bot.getArmedCar().hasAnyWeapon()) return TurnAction.OVERTAKE;

        List<SurvivalEntry> standings = race.getStandings();
        int botPos = standings.indexOf(bot);
        String playerName = race.getPlayerTeamName();

        // Есть ли игрок в зоне досягаемости ближнего оружия
        boolean playerAdjacent = standings.stream()
                .filter(e -> e.getTeamName().equals(playerName))
                .anyMatch(e -> Math.abs(standings.indexOf(e) - botPos) == 1);

        boolean hasRanged = bot.getArmedCar().getRangedWeapon() != null;
        boolean hasMelee  = !bot.getArmedCar().getMeleeWeapons().isEmpty();

        // Атаковать игрока если в досягаемости
        if (hasMelee && playerAdjacent) return TurnAction.ATTACK;
        if (hasRanged)                  return TurnAction.ATTACK;

        return TurnAction.OVERTAKE;
    }

    /**
     * Выбирает цель для атаки бота.
     * Приоритет: игрок, потом ближайший сосед впереди.
     */
    public static SurvivalEntry chooseTarget(SurvivalEntry bot,
                                             Weapon weapon,
                                             SurvivalRace race) {
        List<SurvivalEntry> standings = race.getStandings();
        int botPos = standings.indexOf(bot);
        String playerName = race.getPlayerTeamName();

        if (weapon instanceof MeleeWeapon) {
            // Только соседи
            for (int delta : new int[]{-1, 1}) {
                int targetPos = botPos + delta;
                if (targetPos < 0 || targetPos >= standings.size()) continue;
                SurvivalEntry candidate = standings.get(targetPos);
                if (candidate.isAlive()) return candidate;
            }
        }

        if (weapon instanceof RangedWeapon) {
            // Сначала игрок, потом любой живой
            return standings.stream()
                    .filter(e -> e.isAlive() && !e.getTeamName().equals(bot.getTeamName()))
                    .min((a, b) -> {
                        // Игрок — приоритетная цель
                        if (a.getTeamName().equals(playerName)) return -1;
                        if (b.getTeamName().equals(playerName)) return 1;
                        return 0;
                    })
                    .orElse(null);
        }

        return null;
    }
}