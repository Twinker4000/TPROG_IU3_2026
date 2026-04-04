package zovauto.game;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.eldritch.Psychiatrist;
import zovauto.eldritch.TheUnfathomable;
import zovauto.game.service.AssemblyService;
import zovauto.game.service.AssemblyService.CompatibilityCheck;
import zovauto.game.service.PsychiatristService;
import zovauto.game.service.RaceService;
import zovauto.game.service.RaceService.PrizeRecord;
import zovauto.game.service.RepairService;
import zovauto.game.service.RepairService.RepairItem;
import zovauto.game.ui.GameUI;
import zovauto.market.ComponentMarket;
import zovauto.market.EngineerSchool;
import zovauto.market.PilotSchool;
import zovauto.person.Engineer;
import zovauto.person.Person;
import zovauto.person.Pilot;
import zovauto.race.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;

public class GameMenu {

    private final GameUI ui;
    private final Company player;
    private final List<BotCompany> bots;
    private final ComponentMarket componentMarket;
    private final PilotSchool pilotSchool;
    private final EngineerSchool engineerSchool;
    private final RaceService raceService;
    private final AssemblyService assemblyService;
    private final RepairService repairService;
    private final List<List<RaceResult>> raceHistory;
    private final PsychiatristService psychiatristService;
    private boolean running;

    public GameMenu() {
        Scanner scanner = new Scanner(System.in);
        this.ui              = new GameUI(scanner);
        this.player          = new Company("ZovAuto Racing", 2_000_000);
        this.bots            = BotCompany.generateBots(4);
        this.componentMarket = new ComponentMarket();
        this.pilotSchool     = new PilotSchool();
        this.engineerSchool  = new EngineerSchool();
        this.raceService     = new RaceService();
        this.assemblyService = new AssemblyService();
        this.repairService   = new RepairService();
        this.raceHistory     = new java.util.ArrayList<>();
        this.psychiatristService = new PsychiatristService();
        this.running         = true;

        player.cheatAddCar();
    }

    // ======================= ГЛАВНЫЙ ЦИКЛ =======================

    public void start() {
        ui.printWelcome();
        while (running) {
            ui.printMainMenu(player.getName(), player.getBudget(),
                    player.getCars().size(), player.getPilots().size(), player.getEngineers().size());
            processMainMenu(ui.readInt("Выбор: ", 0, 12));
        }
        ui.printGoodbye();
    }

    private void processMainMenu(int choice) {
        switch (choice) {
            case 1  -> handleStartRace();
            case 2  -> handleMarket();
            case 3  -> handleAssembleCar();
            case 4  -> handleDisassembleCar();
            case 5  -> handlePilotSchool();
            case 6  -> handleEngineerSchool();
            case 7  -> handleRepair();
            case 8  -> handleViewTeam();
            case 9  -> handleViewBots();
            case 10 -> handleRaceHistory();
            case 11 -> handlePsychiatrist();
            case 12 -> running = false;
        }
    }

    // ======================= 1. ГОНКА =======================

    private void handleStartRace() {
        ui.printHeader("НАЧАТЬ ГОНКУ");

        List<String> reasons = raceService.getNotReadyReasons(player);
        if (!reasons.isEmpty()) { ui.printNotReadyReasons(reasons); return; }

        CarAssembler car = selectReadyCar();
        if (car == null) return;

        Pilot pilot = ui.selectFromList("Выберите пилота:", player.getPilots());
        if (pilot == null) return;

        // Предупреждаем — но не блокируем, жертва случится на первом круге
        if (pilot.isCursed()) {
            ui.warnAndAsk(
                    "Пилот " + pilot.getName()
                            + " ПРОКЛЯТ! На первом круге он уведёт болид к Ктулху!",
                    "Всё равно выпустить в гонку?");
        }

        Engineer engineer = ui.selectFromList("Выберите инженера:", player.getEngineers());
        if (engineer == null) return;

        if (engineer.isCursed()) {
            ui.warnAndAsk(
                    "Инженер " + engineer.getName() + " ПРОКЛЯТ! Он будет вредить!",
                    "Всё равно взять в гонку?");
        }

        if (!confirmWornComponents(car)) return;

        Track track = ui.selectFromList("Выберите трассу:", RandomTrack.generatePool(3));
        if (track == null) return;

        ui.printTrack(track);
        raceService.prepareBots(bots, componentMarket, pilotSchool, engineerSchool);

        List<RaceEntry> entries = raceService.buildEntries(player, car, pilot, engineer, bots);
        ui.printRaceStart();

        // Гонка — проклятый пилот жертвуется внутри симулятора на круге 1
        List<RaceResult> results = raceService.runRace(entries, track);
        ui.printRaceResults(results);

        List<PrizeRecord> prizes = raceService.distributePrizes(results, player, bots);
        ui.printPlayerPrizes(prizes, player.getName());

        raceHistory.add(results);
        raceService.postRaceRefresh(componentMarket, pilotSchool, engineerSchool);

        // Применяем последствия жертвы после гонки
        boolean sacrificed = raceService.applyRaceSacrifices(results, player, car, pilot);
        if (sacrificed) {
            ui.printPilotSacrificed(pilot.getName());
        }

        // Непостижимое — только если пилот не был принесён в жертву
        if (!sacrificed) {
            TheUnfathomable.CurseReport curseReport = raceService.invokeUnfathomable(pilot, engineer);
            if (curseReport.anyNewCurse()) {
                ui.printCurseEvent(curseReport);
            }
        }

        ui.printDestroyedCarsWarning(raceService.getDestroyedCars(player).size());
    }

    private CarAssembler selectReadyCar() {
        List<CarAssembler> ready = player.getCars().stream()
                .filter(c -> !c.hasDestroyedComponents())
                .toList();
        return ui.selectFromList("Выберите болид:", ready);
    }

    private boolean confirmWornComponents(CarAssembler car) {
        List<Component> worn = raceService.getWornComponents(car, 50);
        if (worn.isEmpty()) return true;
        ui.printWornWarnings(worn);
        return ui.confirm("  Всё равно участвовать?");
    }

    // ======================= 2. РЫНОК =======================

    private void handleMarket() {
        while (true) {
            ui.printHeader("РЫНОК КОМПЛЕКТУЮЩИХ");
            ui.printMarketMenu(player.getBudget());
            switch (ui.readInt("Выбор: ", 0, 3)) {
                case 0 -> { return; }
                case 1 -> ui.printMarket(componentMarket.getGrouped(), player.getBudget());
                case 2 -> handleBuyComponent();
                case 3 -> handleSellComponent();
            }
        }
    }

    private void handleBuyComponent() {
        if (componentMarket.isEmpty()) { ui.printEmpty(); return; }

        ui.printMarket(componentMarket.getGrouped(), player.getBudget());

        int idx = ui.readInt("Номер товара (0 — отмена): ", 0, componentMarket.getDisplaySize());
        if (idx == 0) return;

        Component c = componentMarket.getByDisplayIndex(idx);
        if (c == null) { ui.printError("Неверный номер."); return; }

        ui.printComponentDetail(c, player.getBudget());

        if (ui.confirmPurchase(c, player.getBudget())) {
            if (componentMarket.buy(player, c)) ui.printBought(c);
        } else {
            ui.printCancelled("Покупка");
        }
    }

    private void handleSellComponent() {
        List<Component> inv = player.getInventory();
        if (inv.isEmpty()) { ui.printError("Инвентарь пуст!"); return; }

        ui.printInventory(inv);
        int idx = ui.readInt("  Номер для продажи (0 — отмена): ", 0, inv.size());
        if (idx == 0) return;

        Component c = inv.get(idx - 1);
        ui.printComponentDetail(c);

        if (ui.confirmSale(c)) {
            ui.printSold(componentMarket.sell(player, c));
        } else {
            ui.printCancelled("Продажа");
        }
    }

    // ======================= 3. СБОРКА =======================

    private void handleAssembleCar() {
        ui.printHeader("СБОРКА БОЛИДА");

        if (player.getEngineers().isEmpty()) {
            ui.printError("Нужен хотя бы 1 инженер для сборки!");
            return;
        }
        if (!checkInventoryForAssembly()) return;

        Chassis ch = selectComponent("Выберите шасси:", Chassis.class);
        if (ch == null) return;

        Engine en = selectComponent("Выберите двигатель:", Engine.class);
        if (en == null) return;

        if (!confirmIfIncompatible(assemblyService.checkChassisEngine(ch, en))) return;

        Transmission tr = selectComponent("Выберите трансмиссию:", Transmission.class);
        if (tr == null) return;

        if (!confirmIfIncompatible(assemblyService.checkTransmissionEngine(tr, en))) return;

        Suspension su = selectComponent("Выберите подвеску:", Suspension.class);
        if (su == null) return;

        if (!confirmIfIncompatible(assemblyService.checkChassisSuspension(ch, su))) return;

        Tires ti = selectComponent("Выберите шины:", Tires.class);
        if (ti == null) return;

        Aerodynamics ae = selectComponent("Выберите аэродинамику:", Aerodynamics.class);
        if (ae == null) return;

        if (!confirmIfIncompatible(assemblyService.checkAeroChassis(ae, ch))) return;

        ui.printCompatibilityChecks(assemblyService.checkAll(ch, en, tr, su, ae));
        ui.printAssemblySummary(
                assemblyService.calculateTotalWeight(ch, en, su, ti, ae),
                assemblyService.calculateTotalCost(ch, en, tr, su, ti, ae)
        );

        CarAssembler car = player.assembleCar(ch, en, tr, su, ti, ae);
        if (car != null) ui.printAssembleSuccess(car);
        else             ui.printAssembleFailure(player.getLastAssemblyWarnings());
    }

    private boolean checkInventoryForAssembly() {
        String[] types  = {"Chassis","Engine","Transmission","Suspension","Tires","Aerodynamics"};
        String[] labels = {"шасси","двигателей","трансмиссий","подвесок","шин","аэродинамики"};

        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        boolean ready = true;
        for (int i = 0; i < types.length; i++) {
            int count = player.getComponentsByType(types[i]).size();
            counts.put(labels[i], count);
            if (count == 0) ready = false;
        }

        ui.printInventoryCheck(counts);
        if (!ready) ui.printMissingComponentsHint();
        return ready;
    }

    private boolean confirmIfIncompatible(CompatibilityCheck check) {
        if (check.isOk()) return true;
        return ui.warnAndAsk(check.result(), "Продолжить выбор?");
    }

    private <T extends Component> T selectComponent(String prompt, Class<T> clazz) {
        List<T> list = player.getTypedComponents(clazz);
        if (list.isEmpty()) {
            ui.printError("Нет компонентов типа " + clazz.getSimpleName());
            return null;
        }
        T selected = ui.selectFromList(prompt, list);
        if (selected == null) return null;

        ui.printComponentDetail(selected);
        if (!ui.confirm("  Использовать этот компонент?")) {
            return selectComponent(prompt, clazz);
        }
        return selected;
    }

    // ======================= 4. РАЗБОРКА =======================

    private void handleDisassembleCar() {
        ui.printHeader("РАЗБОРКА БОЛИДА");
        if (player.getCars().isEmpty()) { ui.printEmpty(); return; }

        CarAssembler car = ui.selectFromList("Выберите болид для разборки:", player.getCars());
        if (car == null) return;

        ui.printCarDetail(car);
        if (ui.confirm("Разобрать этот болид?")) {
            player.disassembleCar(car);
            ui.printDisassembleSuccess();
        } else {
            ui.printCancelled("Разборка");
        }
    }

    // ======================= 5. ШКОЛА ПИЛОТОВ =======================

    private void handlePilotSchool() {
        while (true) {
            ui.printHeader("ШКОЛА ПИЛОТОВ");
            ui.printPilotSchoolMenu(player.getBudget());
            switch (ui.readInt("Выбор: ", 0, 3)) {
                case 0 -> { return; }
                case 1 -> ui.printPilots(pilotSchool.getSorted());
                case 2 -> handleHirePilot();
                case 3 -> handleFirePilot();
            }
        }
    }

    private void handleHirePilot() {
        List<Pilot> available = pilotSchool.getSorted();
        ui.printPilots(available);
        if (available.isEmpty()) return;

        int idx = ui.readInt("Номер пилота (0 — отмена): ", 0, available.size());
        if (idx == 0) return;

        Pilot p = available.get(idx - 1);
        if (pilotSchool.hire(player, p)) ui.printHired(p.getName());
        else                              ui.printNotEnoughMoney(p.getSalary());
    }

    private void handleFirePilot() {
        if (player.getPilots().isEmpty()) { ui.printEmpty(); return; }
        Pilot p = ui.selectFromList("Уволить пилота:", player.getPilots());
        if (p == null) return;
        player.firePilot(p);
        ui.printFired(p.getName());
    }

    // ======================= 6. ШКОЛА ИНЖЕНЕРОВ =======================

    private void handleEngineerSchool() {
        while (true) {
            ui.printHeader("ШКОЛА ИНЖЕНЕРОВ");
            ui.printEngineerSchoolMenu(player.getBudget());
            switch (ui.readInt("Выбор: ", 0, 3)) {
                case 0 -> { return; }
                case 1 -> ui.printEngineers(engineerSchool.getSorted());
                case 2 -> handleHireEngineer();
                case 3 -> handleFireEngineer();
            }
        }
    }

    private void handleHireEngineer() {
        List<Engineer> available = engineerSchool.getSorted();
        ui.printEngineers(available);
        if (available.isEmpty()) return;

        int idx = ui.readInt("Номер инженера (0 — отмена): ", 0, available.size());
        if (idx == 0) return;

        Engineer e = available.get(idx - 1);
        if (engineerSchool.hire(player, e)) ui.printHired(e.getName());
        else                                 ui.printNotEnoughMoney(e.getSalary());
    }

    private void handleFireEngineer() {
        if (player.getEngineers().isEmpty()) { ui.printEmpty(); return; }
        Engineer e = ui.selectFromList("Уволить инженера:", player.getEngineers());
        if (e == null) return;
        player.fireEngineer(e);
        ui.printFired(e.getName());
    }

    // ======================= 7. РЕМОНТ =======================

    private void handleRepair() {
        ui.printHeader("РЕМОНТ БОЛИДА");
        if (player.getCars().isEmpty()) { ui.printEmpty(); return; }

        Engineer mechanic = player.getBestMechanic();
        if (mechanic == null) { ui.printNoMechanic(); return; }

        CarAssembler car = ui.selectFromList("Выберите болид для ремонта:", player.getCars());
        if (car == null) return;

        ui.printCarDetail(car);

        List<RepairItem> plan = repairService.buildRepairPlan(car, mechanic);
        int totalCost = repairService.calculateTotalCost(plan);

        ui.printRepairPlan(plan, mechanic.getName(), mechanic.getSkillLevel(),
                totalCost, player.getBudget());

        if (!repairService.hasRepairableItems(plan)) {
            ui.printAllComponentsOk();
            return;
        }

        List<RepairItem> done = selectAndExecuteRepair(plan, mechanic, totalCost);
        if (done == null) return;

        if (done.isEmpty()) { ui.printNothingRepaired(); return; }

        ui.printRepairResults(done, player.getBudget());
        ui.printCarDetail(car);
    }

    private List<RepairItem> selectAndExecuteRepair(List<RepairItem> plan,
                                                    Engineer mechanic, int totalCost) {
        if (!player.canAfford(totalCost)) {
            ui.printNotEnoughForRepair((int) (totalCost - player.getBudget()));
            if (!ui.confirm("  Починить только то, на что хватает?")) return null;
            return repairService.executePartialRepair(plan, mechanic, player);
        }
        ui.printRepairAffordable(player.getBudget() - totalCost);
        if (!ui.confirm("  Подтвердить ремонт?")) {
            ui.printCancelled("Ремонт");
            return null;
        }
        return repairService.executeFullRepair(plan, mechanic, player);
    }

    // ======================= 8. МОЯ КОМАНДА =======================

    private void handleViewTeam() {
        ui.printHeader("МОЯ КОМАНДА");
        ui.printTeam(player);
        ui.printCars(player.getCars());

        List<Component> inv = player.getInventory();
        if (!inv.isEmpty()) {
            ui.printInventory(inv);
            int idx = ui.readInt("\n  Показать подробности? Номер (0 — нет): ", 0, inv.size());
            if (idx > 0) ui.printComponentDetail(inv.get(idx - 1));
        }
    }

    // ======================= 9. ДРУГИЕ КОМАНДЫ =======================

    private void handleViewBots() {
        ui.printHeader("ДРУГИЕ КОМАНДЫ");
        ui.printBots(bots);
    }

    // ======================= 10. СТАТИСТИКА =======================

    private void handleRaceHistory() {
        ui.printHeader("СТАТИСТИКА ГОНОК");
        ui.printRaceHistory(raceHistory);
    }

    // ======================== 11. ПСИХИАТР =========================

    private void handlePsychiatrist() {
        ui.printHeader("ПСИХИАТРИЧЕСКАЯ КЛИНИКА");

        if (!psychiatristService.hasCursed(player)) {
            ui.printNoCursed();
            return;
        }

        while (true) {
            ui.printPsychiatristMenu();
            switch (ui.readInt("Выбор: ", 0, 2)) {
                case 0 -> { return; }
                case 1 -> handleTreatPilot();
                case 2 -> handleTreatEngineer();
            }
        }
    }

    private void handleTreatPilot() {
        List<Pilot> cursed = psychiatristService.getCursedPilots(player);
        ui.printCursedList(cursed);
        if (cursed.isEmpty()) return;

        Pilot pilot = ui.selectFromList("Выберите пилота для лечения:", cursed);
        if (pilot == null) return;

        handleTreatPerson(pilot);
    }

    private void handleTreatEngineer() {
        List<Engineer> cursed = psychiatristService.getCursedEngineers(player);
        ui.printCursedList(cursed);
        if (cursed.isEmpty()) return;

        Engineer engineer = ui.selectFromList("Выберите инженера для лечения:", cursed);
        if (engineer == null) return;

        handleTreatPerson(engineer);
    }

    private void handleTreatPerson(Person person) {
        Psychiatrist.TreatmentPlan[] plans = psychiatristService.getPlans();
        ui.printTreatmentPlans(plans);

        int idx = ui.readInt("Выбор метода (0 — отмена): ", 0, plans.length);
        if (idx == 0) return;

        Psychiatrist.TreatmentResult result = psychiatristService.treat(person, plans[idx - 1], player);
        ui.printTreatmentResult(result);
    }
}