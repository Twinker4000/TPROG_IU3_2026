package zovauto.game.service;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.market.ComponentMarket;
import zovauto.market.EngineerSchool;
import zovauto.market.PilotSchool;
import zovauto.person.Pilot;
import zovauto.race.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RaceService {

    private static final int[] PRIZE_MONEY = {500_000, 300_000, 150_000, 50_000, 25_000};

    // ======================= ПРОВЕРКИ =======================

    /**
     * Проверяет, готова ли компания к гонке.
     * Возвращает список причин, по которым нельзя участвовать.
     * Пустой список = можно гнать.
     */
    public List<String> getNotReadyReasons(Company company) {
        List<String> reasons = new ArrayList<>();
        if (company.getCars().isEmpty()) {
            reasons.add("Нет болида");
        } else if (company.getCars().stream().allMatch(CarAssembler::hasDestroyedComponents)) {
            reasons.add("Нет исправных болидов");
        }
        if (company.getPilots().isEmpty())   reasons.add("Нет пилота");
        if (company.getEngineers().isEmpty()) reasons.add("Нет инженера");
        return reasons;
    }

    /**
     * Возвращает компоненты болида с износом выше порога.
     */
    public List<Component> getWornComponents(CarAssembler car, int wearThreshold) {
        List<Component> worn = new ArrayList<>();
        Component[] comps = {
                car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()
        };
        for (Component c : comps) {
            if (c.getWear() > wearThreshold) worn.add(c);
        }
        return worn;
    }

    // ======================= ПОДГОТОВКА БОТОВ =======================

    /**
     * Перемешивает ботов и готовит каждого к гонке.
     */
    public void prepareBots(List<BotCompany> bots, ComponentMarket market,
                            PilotSchool pilotSchool, EngineerSchool engineerSchool) {
        Collections.shuffle(bots);
        for (BotCompany bot : bots) {
            bot.prepareForRace(market, pilotSchool, engineerSchool);
        }
    }

    // ======================= ФОРМИРОВАНИЕ ЗАЯВОК =======================

    /**
     * Собирает список заявок: игрок + боты, которые готовы к гонке.
     */
    public List<RaceEntry> buildEntries(Company player, CarAssembler playerCar,
                                        Pilot playerPilot, List<BotCompany> bots) {
        List<RaceEntry> entries = new ArrayList<>();
        entries.add(player.createRaceEntry(playerCar, playerPilot));
        for (BotCompany bot : bots) {
            if (bot.canRace()) {
                entries.add(bot.createRaceEntry(
                        bot.getCars().getFirst(),
                        bot.getPilots().getFirst()
                ));
            }
        }
        return entries;
    }

    // ======================= СИМУЛЯЦИЯ =======================

    /**
     * Запускает симуляцию гонки и возвращает результаты.
     */
    public List<RaceResult> runRace(List<RaceEntry> entries, Track track) {
        return RaceSimulator.simulateFullRace(entries, track);
    }

    // ======================= ПРИЗЫ =======================

    /**
     * Начисляет призовые деньги компаниям по результатам гонки.
     * Возвращает список строк: команда → сумма (только для тех, кто получил приз).
     */
    public List<PrizeRecord> distributePrizes(List<RaceResult> results,
                                              Company player, List<BotCompany> bots) {
        List<PrizeRecord> awarded = new ArrayList<>();
        for (RaceResult r : results) {
            int pos = r.getPosition();
            if (pos < 1 || pos > PRIZE_MONEY.length || !r.isFinished()) continue;
            int prize = PRIZE_MONEY[pos - 1];
            Company recipient = findCompanyByName(r.getTeamName(), player, bots);
            if (recipient != null) {
                recipient.addBudget(prize);
                awarded.add(new PrizeRecord(r.getTeamName(), pos, prize));
            }
        }
        return awarded;
    }

    // ======================= ПОСТ-ГОНКА =======================

    /**
     * Возвращает болиды игрока с разрушенными компонентами.
     */
    public List<CarAssembler> getDestroyedCars(Company player) {
        return player.getCars().stream()
                .filter(CarAssembler::hasDestroyedComponents)
                .toList();
    }

    /**
     * Обновляет рынок, школы после гонки.
     */
    public void postRaceRefresh(ComponentMarket market,
                                PilotSchool pilotSchool,
                                EngineerSchool engineerSchool) {
        market.refresh();
        pilotSchool.refresh();
        engineerSchool.refresh();
    }

    // ======================= УТИЛИТЫ =======================

    private Company findCompanyByName(String name, Company player, List<BotCompany> bots) {
        if (player.getName().equals(name)) return player;
        return bots.stream()
                .filter(b -> b.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    // ======================= ВЛОЖЕННЫЕ ТИПЫ =======================

    /**
     * Запись о выплате приза.
     */
    public record PrizeRecord(String teamName, int position, int amount) {}
}