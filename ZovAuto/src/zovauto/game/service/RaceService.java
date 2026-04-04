package zovauto.game.service;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.eldritch.TheUnfathomable;
import zovauto.eldritch.TheUnfathomable.CurseReport;
import zovauto.market.ComponentMarket;
import zovauto.market.EngineerSchool;
import zovauto.market.PilotSchool;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RaceService {

    private static final int[] PRIZE_MONEY = {500_000, 300_000, 150_000, 50_000, 25_000};

    // ======================= ПРОВЕРКИ =======================

    public List<String> getNotReadyReasons(Company company) {
        List<String> reasons = new ArrayList<>();
        if (company.getCars().isEmpty()) {
            reasons.add("Нет болида");
        } else if (company.getCars().stream().allMatch(CarAssembler::hasDestroyedComponents)) {
            reasons.add("Нет исправных болидов");
        }
        if (company.getPilots().isEmpty())    reasons.add("Нет пилота");
        if (company.getEngineers().isEmpty()) reasons.add("Нет инженера");
        return reasons;
    }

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

    public void prepareBots(List<BotCompany> bots, ComponentMarket market,
                            PilotSchool pilotSchool, EngineerSchool engineerSchool) {
        Collections.shuffle(bots);
        for (BotCompany bot : bots) {
            bot.prepareForRace(market, pilotSchool, engineerSchool);
        }
    }

    // ======================= ФОРМИРОВАНИЕ ЗАЯВОК =======================

    public List<RaceEntry> buildEntries(Company player, CarAssembler playerCar,
                                        Pilot playerPilot, Engineer playerEngineer,
                                        List<BotCompany> bots) {

        List<RaceEntry> entries = new ArrayList<>();
        entries.add(new RaceEntry(player.getName(), playerCar, playerPilot, playerEngineer));

        for (BotCompany bot : bots) {
            if (bot.canRace()) {
                entries.add(bot.createRaceEntry(
                        bot.getCars().getFirst(),
                        bot.getPilots().getFirst(),
                        bot.getEngineers().getFirst()
                ));
            }
        }
        return entries;
    }

    // ======================= СИМУЛЯЦИЯ =======================

    public List<RaceResult> runRace(List<RaceEntry> entries, Track track) {
        return RaceSimulator.simulateFullRace(entries, track);
    }

    // ======================= НЕПОСТИЖИМОЕ =======================

    /**
     * Вызывает Непостижимое после гонки.
     * Проклинает пилота и/или инженера игрока с шансом 25%.
     */
    public CurseReport invokeUnfathomable(Pilot pilot, Engineer engineer) {
        return TheUnfathomable.visit(pilot, engineer);
    }

    /**
     * Проверяет результаты гонки — если пилот был принесён в жертву,
     * уничтожает болид и удаляет пилота из команды.
     * Возвращает true если жертва состоялась.
     */
    public boolean applyRaceSacrifices(List<RaceResult> results,
                                       Company player,
                                       CarAssembler car,
                                       Pilot pilot) {
        boolean sacrificed = results.stream()
                .anyMatch(r -> r.isSacrificed()
                        && r.getTeamName().equals(player.getName()));

        if (!sacrificed) return false;

        // Болид уходит к Ктулху — разбираем и уничтожаем инвентарь
        player.disassembleCar(car);
        new ArrayList<>(player.getInventory())
                .forEach(player::removeFromInventory);

        // Пилот исчезает
        player.firePilot(pilot);

        return true;
    }

    /**
     * Уничтожает все компоненты в инвентаре (жертва Ктулху).
     */
    private void destroyAllInventory(Company player) {
        // Копия чтобы не было ConcurrentModificationException
        new ArrayList<>(player.getInventory())
                .forEach(c -> player.removeFromInventory(c));
    }

    // ======================= ПРИЗЫ =======================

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

    public List<CarAssembler> getDestroyedCars(Company player) {
        return player.getCars().stream()
                .filter(CarAssembler::hasDestroyedComponents)
                .toList();
    }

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

    // ======================= ЗАПИСИ =======================

    public record PrizeRecord(String teamName, int position, int amount) {}
}