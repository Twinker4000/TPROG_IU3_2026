package zovauto.game;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.eldritch.Psychiatrist;
import zovauto.game.service.*;
import zovauto.game.service.AssemblyService.CompatibilityCheck;
import zovauto.game.service.RaceService.PrizeRecord;
import zovauto.game.service.RepairService.RepairItem;
import zovauto.game.ui.GameUI;
import zovauto.market.ComponentMarket;
import zovauto.market.EngineerSchool;
import zovauto.market.PilotSchool;
import zovauto.person.Engineer;
import zovauto.person.Person;
import zovauto.person.Pilot;
import zovauto.race.*;
import zovauto.save.*;
import zovauto.survival.*;
import zovauto.track.TrackEditor;
import zovauto.weapon.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;

public class GameMenu {

    private final GameUI ui;
    private final Scanner scanner;

    // Основная игра
    private final Company player;
    private final List<BotCompany> bots;
    private final ComponentMarket componentMarket;
    private final PilotSchool pilotSchool;
    private final EngineerSchool engineerSchool;
    private final List<List<RaceResult>> raceHistory;
    private int racesCompleted;

    // Сервисы
    private final RaceService raceService;
    private final AssemblyService assemblyService;
    private final RepairService repairService;
    private final PsychiatristService psychiatristService;
    private final SurvivalService survivalService;

    // Сессия
    private final String playerName;
    private final Track selectedTrack;

    // Оружие и вооружённые болиды
    private final List<ArmedCar> armedCars;
    private final List<Weapon> weaponInventory;

    // Survival
    private SurvivalRace activeSurvivalRace;

    // Сохранения
    private final SaveManager saveManager;
    private final TrackEditor trackEditor;

    private boolean running;

    // ======================= КОНСТРУКТОР — НОВАЯ ИГРА =======================

    public GameMenu(GameSession session, Scanner scanner,
                    SaveManager saveManager, TrackEditor trackEditor) {
        this.scanner         = scanner;
        this.ui              = new GameUI(scanner);
        this.playerName      = session.getPlayerName();
        this.selectedTrack   = session.getSelectedTrack();
        this.armedCars       = new ArrayList<>(session.getArmedCars());
        this.weaponInventory = new ArrayList<>(session.getWeaponInventory());
        this.racesCompleted  = session.getRacesCompleted();
        this.saveManager     = saveManager;
        this.trackEditor     = trackEditor;

        this.player          = new Company(playerName + " Racing", 2_000_000);
        this.bots            = BotCompany.generateBots(4);
        this.componentMarket = new ComponentMarket();
        this.pilotSchool     = new PilotSchool();
        this.engineerSchool  = new EngineerSchool();
        this.raceHistory     = new ArrayList<>();

        this.raceService         = new RaceService();
        this.assemblyService     = new AssemblyService();
        this.repairService       = new RepairService();
        this.psychiatristService = new PsychiatristService();
        this.survivalService     = new SurvivalService();

        this.activeSurvivalRace = null;
        this.running = true;
    }

    // ======================= КОНСТРУКТОР — ИЗ СОХРАНЕНИЯ =======================

    public static GameMenu fromState(GameState state, Scanner scanner,
                                     SaveManager saveManager, TrackEditor trackEditor) {
        GameSession session = new GameSession.Builder()
                .playerName(state.getPlayerName())
                .selectedTrack(state.getSelectedTrack())
                .armedCars(state.getArmedCars())
                .weaponInventory(state.getWeaponInventory())
                .racesCompleted(state.getRacesCompleted())
                .build();

        GameMenu menu = new GameMenu(session, scanner, saveManager, trackEditor);

        restoreCompany(menu.player, state.getPlayer());
        menu.bots.clear();
        menu.bots.addAll(state.getBots());
        menu.raceHistory.addAll(state.getRaceHistory());

        if (state.getSurvivalRace() != null) {
            menu.activeSurvivalRace = state.getSurvivalRace();
        }
        return menu;
    }

    private static void restoreCompany(Company target, Company saved) {
        double diff = saved.getBudget() - target.getBudget();
        if (diff > 0) target.addBudget(diff);
        else          target.deductBudget(-diff);

        saved.getInventory().forEach(c -> {
            target.addBudget(c.getPriceWithWear());
            target.buyComponent(c);
        });
        saved.getPilots().forEach(p -> {
            target.addBudget(p.getSalary());
            target.hirePilot(p);
        });
        saved.getEngineers().forEach(e -> {
            target.addBudget(e.getSalary());
            target.hireEngineer(e);
        });
        saved.getCars().forEach(target::cheatAddCar);
    }

    // ======================= ГЛАВНЫЙ ЦИКЛ =======================

    public void start() {
        ui.printWelcome();
        ui.printSessionInfo(playerName, selectedTrack);

        if (activeSurvivalRace != null) {
            if (ui.confirm("Продолжить незавершённую игру на выживание?")) {
                handleSurvivalContinue();
            } else {
                activeSurvivalRace = null;
            }
        }

        while (running) {
            ui.printMainMenu(player.getName(), player.getBudget(),
                    player.getCars().size(), player.getPilots().size(),
                    player.getEngineers().size());
            processMainMenu(ui.readInt("Выбор: ", 0, 16));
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
            case 12 -> handleWeaponShop();
            case 13 -> handleArmCar();
            case 14 -> handleSurvivalMode();
            case 15 -> handleManualSave();
            case 16 -> running = false;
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

        if (pilot.isCursed()) {
            ui.warnAndAsk("Пилот " + pilot.getName()
                    + " ПРОКЛЯТ! На первом круге он уведёт болид к Ктулху!", "Выпустить?");
        }

        Engineer engineer = ui.selectFromList("Выберите инженера:", player.getEngineers());
        if (engineer == null) return;

        if (engineer.isCursed()) {
            ui.warnAndAsk("Инженер " + engineer.getName() + " ПРОКЛЯТ!", "Взять?");
        }

        if (!confirmWornComponents(car)) return;

        ui.printTrack(selectedTrack);
        raceService.prepareBots(bots, componentMarket, pilotSchool, engineerSchool);

        List<RaceEntry> entries = raceService.buildEntries(player, car, pilot, engineer, bots);
        ui.printRaceStart();

        List<RaceResult> results = raceService.runRace(entries, selectedTrack);
        ui.printRaceResults(results);

        List<PrizeRecord> prizes = raceService.distributePrizes(results, player, bots);
        ui.printPlayerPrizes(prizes, player.getName());

        raceHistory.add(results);
        racesCompleted++;

        raceService.postRaceRefresh(componentMarket, pilotSchool, engineerSchool);

        boolean sacrificed = raceService.applyRaceSacrifices(results, player, car, pilot);
        if (sacrificed) {
            ui.printPilotSacrificed(pilot.getName());
        } else {
            var curseReport = raceService.invokeUnfathomable(pilot, engineer);
            if (curseReport.anyNewCurse()) ui.printCurseEvent(curseReport);
        }

        ui.printDestroyedCarsWarning(raceService.getDestroyedCars(player).size());
        autoSave("after_race");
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
                assemblyService.calculateTotalCost(ch, en, tr, su, ti, ae));

        CarAssembler car = player.assembleCar(ch, en, tr, su, ti, ae);
        if (car != null) {
            ui.printAssembleSuccess(car);
            autoSave("after_assembly");
        } else {
            ui.printAssembleFailure(player.getLastAssemblyWarnings());
        }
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
            ui.printNotEnoughForRepair((int)(totalCost - player.getBudget()));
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

    // ======================= 11. ПСИХИАТР =======================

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
        ui.printTreatmentResult(
                psychiatristService.treat(person, plans[idx - 1], player));
    }

    // ======================= 12. МАГАЗИН ОРУЖИЯ =======================

    private void handleWeaponShop() {
        while (true) {
            ui.printHeader("МАГАЗИН ОРУЖИЯ");
            ui.printWeaponShopMenu(player.getBudget());
            switch (ui.readInt("Выбор: ", 0, 3)) {
                case 0 -> { return; }
                case 1 -> ui.printWeaponList(generateWeaponShopStock());
                case 2 -> handleBuyWeapon();
                case 3 -> handleSellWeapon();
            }
        }
    }

    private void handleBuyWeapon() {
        List<Weapon> stock = generateWeaponShopStock();
        ui.printWeaponList(stock);

        int idx = ui.readInt("Номер оружия (0 — отмена): ", 0, stock.size());
        if (idx == 0) return;

        Weapon weapon = stock.get(idx - 1);
        ui.printWeaponDetail(weapon);

        if (!player.canAfford(weapon.getPrice())) {
            ui.printNotEnoughMoney(weapon.getPrice());
            return;
        }
        if (ui.confirm("Купить за " + String.format("%,d", weapon.getPrice()) + "$?")) {
            player.deductBudget(weapon.getPrice());
            weaponInventory.add(weapon);
            ui.printSuccess("Оружие куплено: " + weapon.getName());
        }
    }

    private void handleSellWeapon() {
        if (weaponInventory.isEmpty()) { ui.printError("Нет оружия в инвентаре."); return; }

        ui.printWeaponList(weaponInventory);
        int idx = ui.readInt("Номер для продажи (0 — отмена): ", 0, weaponInventory.size());
        if (idx == 0) return;

        Weapon weapon = weaponInventory.get(idx - 1);
        int sellPrice = weapon.getPrice() / 2;

        if (ui.confirm("Продать " + weapon.getName()
                + " за " + String.format("%,d", sellPrice) + "$?")) {
            weaponInventory.remove(weapon);
            player.addBudget(sellPrice);
            ui.printSold(sellPrice);
        }
    }

    private List<Weapon> generateWeaponShopStock() {
        List<Weapon> stock = new ArrayList<>();
        for (int i = 0; i < 3; i++) stock.add(new MeleeWeapon());
        for (int i = 0; i < 2; i++) stock.add(new RangedWeapon());
        return stock;
    }

    // ======================= 13. ВООРУЖИТЬ БОЛИД =======================

    private void handleArmCar() {
        ui.printHeader("ВООРУЖИТЬ БОЛИД");

        if (player.getCars().isEmpty()) { ui.printError("Нет болидов."); return; }
        if (weaponInventory.isEmpty())  { ui.printError("Нет оружия в инвентаре."); return; }

        while (true) {
            ui.printArmCarMenu();
            switch (ui.readInt("Выбор: ", 0, 3)) {
                case 0 -> { return; }
                case 1 -> handleInstallWeapon();
                case 2 -> handleRemoveWeapon();
                case 3 -> handleViewArmedCars();
            }
        }
    }

    private void handleInstallWeapon() {
        CarAssembler car = ui.selectFromList("Выберите болид:", player.getCars());
        if (car == null) return;

        ArmedCar armedCar = findOrCreateArmedCar(car);

        ui.printWeaponList(weaponInventory);
        int idx = ui.readInt("Выберите оружие (0 — отмена): ", 0, weaponInventory.size());
        if (idx == 0) return;

        Weapon weapon = weaponInventory.get(idx - 1);
        ArmedCar.WeaponAddResult result = armedCar.addWeapon(weapon);

        if (result.isOk()) {
            weaponInventory.remove(weapon);
            if (!armedCars.contains(armedCar)) armedCars.add(armedCar);
            ui.printSuccess("Оружие установлено: " + weapon.getName());
        } else {
            ui.printError(result.getMessage());
        }
    }

    private void handleRemoveWeapon() {
        if (armedCars.isEmpty()) { ui.printError("Нет вооружённых болидов."); return; }

        ArmedCar armedCar = ui.selectFromList("Выберите вооружённый болид:", armedCars);
        if (armedCar == null) return;

        List<Weapon> weapons = armedCar.getAllWeapons();
        if (weapons.isEmpty()) { ui.printError("На болиде нет оружия."); return; }

        Weapon weapon = ui.selectFromList("Выберите оружие для снятия:", weapons);
        if (weapon == null) return;

        if (armedCar.removeWeapon(weapon)) {
            weaponInventory.add(weapon);
            ui.printSuccess("Оружие снято: " + weapon.getName());
        }
    }

    private void handleViewArmedCars() {
        if (armedCars.isEmpty()) { ui.printEmpty(); return; }
        ui.printArmedCars(armedCars);
    }

    private ArmedCar findOrCreateArmedCar(CarAssembler car) {
        return armedCars.stream()
                .filter(ac -> ac.getCar() == car)
                .findFirst()
                .orElse(new ArmedCar(car));
    }

    // ======================= 14. РЕЖИМ ВЫЖИВАНИЯ =======================

    private void handleSurvivalMode() {
        ui.printHeader("РЕЖИМ ВЫЖИВАНИЯ");

        if (!player.canRace()) {
            ui.printNotReadyReasons(raceService.getNotReadyReasons(player));
            return;
        }
        if (armedCars.isEmpty()) {
            ui.printError("Нет вооружённых болидов! Установите оружие на болид (пункт 13).");
            return;
        }

        ArmedCar armedCar = ui.selectFromList("Выберите вооружённый болид:", armedCars);
        if (armedCar == null) return;

        Pilot pilot = ui.selectFromList("Выберите пилота:", player.getPilots());
        if (pilot == null) return;

        Engineer engineer = ui.selectFromList("Выберите инженера:", player.getEngineers());
        if (engineer == null) return;

        List<SurvivalEntry> entries = buildSurvivalEntries(armedCar, pilot, engineer);
        ui.printSurvivalEntries(entries);

        if (!ui.confirm("Начать режим выживания?")) return;

        activeSurvivalRace = new SurvivalRace(entries, player.getName());
        runSurvivalLoop(armedCar);
    }

    private void handleSurvivalContinue() {
        ui.printHeader("ПРОДОЛЖЕНИЕ — РЕЖИМ ВЫЖИВАНИЯ");
        SurvivalEntry playerEntry = activeSurvivalRace.getPlayerEntry();
        if (playerEntry == null) { activeSurvivalRace = null; return; }
        runSurvivalLoop(playerEntry.getArmedCar());
    }

    private void runSurvivalLoop(ArmedCar armedCar) {
        while (!activeSurvivalRace.isFinished()) {
            activeSurvivalRace.incrementTurn();
            ui.printSurvivalStatus(activeSurvivalRace);

            TurnAction action = chooseSurvivalAction(armedCar);

            if (action == TurnAction.SAVE_AND_EXIT) {
                handleSurvivalSave();
                return;
            }

            if (action == TurnAction.OVERTAKE) {
                SurvivalService.OvertakeResult result =
                        survivalService.attemptOvertake(
                                activeSurvivalRace.getPlayerEntry());
                activeSurvivalRace.advanceProgress(player.getName(),
                        result.success() ? 500 : 200);
                ui.printOvertakeResult(result.success(), result.chance());
            } else {
                handleSurvivalAttacks(armedCar);
                survivalService.applyBaseProgress(activeSurvivalRace, player.getName());
            }

            List<SurvivalService.TurnEvent> botEvents =
                    survivalService.processBotTurns(activeSurvivalRace);
            ui.printBotTurnEvents(botEvents);

            if (!activeSurvivalRace.isPlayerAlive()) {
                ui.printSurvivalDefeat("Вас уничтожили!");
                activeSurvivalRace = null;
                return;
            }
        }

        if (activeSurvivalRace.playerWon()) {
            String reason = activeSurvivalRace.playerFinished()
                    ? "Вы пересекли финишную черту!"
                    : "Вы уничтожили всех соперников!";
            ui.printSurvivalVictory(reason);
        } else {
            ui.printSurvivalDefeat("Время вышло или все финишировали раньше вас.");
        }
        activeSurvivalRace = null;
    }

    private TurnAction chooseSurvivalAction(ArmedCar armedCar) {
        ui.printSurvivalActionMenu(armedCar.hasAnyWeapon());
        int max = armedCar.hasAnyWeapon() ? 3 : 2;
        return switch (ui.readInt("Действие: ", 1, max)) {
            case 1  -> TurnAction.OVERTAKE;
            case 2  -> TurnAction.ATTACK;
            default -> TurnAction.SAVE_AND_EXIT;
        };
    }

    private void handleSurvivalAttacks(ArmedCar armedCar) {
        List<Weapon> weapons = armedCar.getAllWeapons();
        for (Weapon weapon : weapons) {
            if (activeSurvivalRace.getAlive().size() <= 1) break;

            List<SurvivalEntry> targets = getValidTargets(armedCar, weapon);
            if (targets.isEmpty()) {
                ui.printError("Нет доступных целей для " + weapon.getName());
                continue;
            }

            SurvivalEntry target = ui.selectFromList(
                    "Выберите цель для " + weapon.getName() + ":", targets);
            if (target == null) continue;

            AttackResult result = survivalService.attack(
                    activeSurvivalRace.getPlayerEntry(), target,
                    weapon, activeSurvivalRace);
            ui.printAttackResult(result);
        }
    }

    private List<SurvivalEntry> getValidTargets(ArmedCar armedCar, Weapon weapon) {
        List<SurvivalEntry> standings = activeSurvivalRace.getStandings();
        int playerPos = activeSurvivalRace.getPlayerPosition() - 1;

        if (weapon instanceof MeleeWeapon) {
            List<SurvivalEntry> adjacent = new ArrayList<>();
            for (int delta : new int[]{-1, 1}) {
                int pos = playerPos + delta;
                if (pos >= 0 && pos < standings.size()) {
                    SurvivalEntry candidate = standings.get(pos);
                    if (candidate.isAlive()
                            && !candidate.getTeamName().equals(player.getName())) {
                        adjacent.add(candidate);
                    }
                }
            }
            return adjacent;
        }

        // Ranged
        return standings.stream()
                .filter(e -> e.isAlive()
                        && !e.getTeamName().equals(player.getName()))
                .toList();
    }

    private List<SurvivalEntry> buildSurvivalEntries(ArmedCar playerCar,
                                                     Pilot pilot, Engineer engineer) {
        List<SurvivalEntry> entries = new ArrayList<>();
        entries.add(new SurvivalEntry(player.getName(), playerCar, pilot, engineer));

        for (BotCompany bot : bots) {
            if (!bot.canRace()) continue;
            ArmedCar botArmed = new ArmedCar(bot.getCars().getFirst());
            if (Math.random() > 0.3) botArmed.addWeapon(new MeleeWeapon());
            if (Math.random() > 0.6) botArmed.addWeapon(new RangedWeapon());
            entries.add(new SurvivalEntry(
                    bot.getName(), botArmed,
                    bot.getPilots().getFirst(),
                    bot.getEngineers().getFirst()));
        }
        return entries;
    }

    // ======================= 15. СОХРАНЕНИЕ =======================

    private void handleManualSave() {
        ui.printHeader("СОХРАНИТЬ ИГРУ");
        String slotName = ui.readNonBlankString("Название сохранения: ");
        saveManager.saveManual(buildState(SaveType.MANUAL, slotName), slotName);
        ui.printSaveSuccess(slotName);
    }

    private void handleSurvivalSave() {
        String slotName = ui.readNonBlankString("Название сохранения (survival): ");
        saveManager.saveManual(buildState(SaveType.SURVIVAL, slotName), slotName);
        ui.printSaveSuccess(slotName);
    }

    private void autoSave(String trigger) {
        SaveType type = trigger.equals("after_race")
                ? SaveType.AUTO_RACE
                : SaveType.AUTO_ASSEMBLY;
        saveManager.saveAuto(buildState(type, "авто"), trigger);
        ui.printAutoSaveNotice(trigger);
    }

    private GameState buildState(SaveType type, String displayName) {
        return new GameState.Builder()
                .playerName(playerName)
                .saveType(type)
                .slotDisplayName(displayName)
                .player(player)
                .bots(new ArrayList<>(bots))
                .raceHistory(new ArrayList<>(raceHistory))
                .racesCompleted(racesCompleted)
                .armedCars(new ArrayList<>(armedCars))
                .weaponInventory(new ArrayList<>(weaponInventory))
                .selectedTrack(selectedTrack)
                .survivalRace(activeSurvivalRace)
                .build();
    }
}