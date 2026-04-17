package zovauto.game.ui;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.game.service.AssemblyService.CompatibilityCheck;
import zovauto.game.service.RaceService.PrizeRecord;
import zovauto.game.service.RepairService.RepairItem;
import zovauto.race.RaceResult;
import zovauto.race.Track;
import zovauto.save.SaveSlot;
import zovauto.survival.ArmedCar;
import zovauto.survival.AttackResult;
import zovauto.survival.SurvivalEntry;
import zovauto.survival.SurvivalRace;
import zovauto.survival.SurvivalService;
import zovauto.eldritch.TheUnfathomable;
import zovauto.eldritch.Psychiatrist;
import zovauto.person.Engineer;
import zovauto.person.Person;
import zovauto.person.Pilot;
import zovauto.weapon.Weapon;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class GameUI {

    private final Scanner scanner;

    private static final Map<String, String> TYPE_LABELS = Map.of(
            "Chassis",      "ШАССИ",
            "Engine",       "ДВИГАТЕЛИ",
            "Transmission", "ТРАНСМИССИИ",
            "Suspension",   "ПОДВЕСКИ",
            "Tires",        "ШИНЫ",
            "Aerodynamics", "АЭРОДИНАМИКА"
    );

    public GameUI(Scanner scanner) {
        this.scanner = scanner;
    }

    // ======================= ВВОД =======================

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.printf("  Введите число от %d до %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  Некорректный ввод.");
            }
        }
    }

    public boolean confirm(String prompt) {
        return readInt(prompt + " (1 — да / 0 — нет): ", 0, 1) == 1;
    }

    public boolean warnAndAsk(String warning, String question) {
        System.out.println("\n  ⚠ Предупреждение: " + warning);
        return confirm("  " + question);
    }

    public <T> T selectFromList(String prompt, List<T> items) {
        if (items.isEmpty()) {
            printEmpty();
            return null;
        }
        System.out.println("\n  " + prompt);
        printNumbered(items);
        int idx = readInt("  Номер (0 — отмена): ", 0, items.size());
        return idx == 0 ? null : items.get(idx - 1);
    }

    public String readPlayerName() {
        System.out.println("\n  Введите ваше имя (для привязки сохранений):");
        while (true) {
            System.out.print("  Имя: ");
            String name = scanner.nextLine().trim();
            if (!name.isBlank()) return name;
            System.out.println("  Имя не может быть пустым.");
        }
    }

    public String readNonBlankString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isBlank()) return value;
            System.out.println("  Значение не может быть пустым.");
        }
    }

    public String readOptionalString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ======================= БАЗОВЫЙ ВЫВОД =======================

    public <T> void printNumbered(List<T> items) {
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("    %d) %s%n", i + 1, items.get(i));
        }
    }

    public void printEmpty() {
        System.out.println("  Список пуст.");
    }

    public void printSeparator() {
        System.out.println("  ──────────────────────────────────────────");
    }

    public void printHeader(String title) {
        System.out.println("\n─── " + title + " ───");
    }

    public void println(String text) {
        System.out.println(text);
    }

    public void printCancelled(String action) {
        System.out.printf("  %s отменён(а).%n", action);
    }

    public void printSuccess(String message) {
        System.out.println("  ✓ " + message);
    }

    public void printError(String message) {
        System.out.println("  ✗ " + message);
    }

    // ======================= ПРИВЕТСТВИЕ =======================

    public void printWelcome() {
        System.out.println("""
                
                ╔════════════════════════════════════════════╗
                ║           Z O V A U T O  R A C I N G       ║
                ║         Кубок Аркхема ждёт вас...          ║
                ╚════════════════════════════════════════════╝
                """);
    }

    public void printGoodbye() {
        System.out.println("До встречи на трассе!");
    }

    public void printSessionInfo(String playerName) {
        System.out.printf("%n  Игрок: %s%n", playerName);
    }

    // ======================= ГЛАВНОЕ МЕНЮ =======================

    public void printMainMenu(String teamName, double budget,
                              int cars, int pilots, int engineers) {
        System.out.println("\n══════════════════════════════════════════");
        System.out.printf(" %s | Бюджет: %,.0f$%n", teamName, budget);
        System.out.printf(" Болиды: %d | Пилоты: %d | Инженеры: %d%n",
                cars, pilots, engineers);
        System.out.println("══════════════════════════════════════════");
        System.out.println("  1) Начать гонку");
        System.out.println("  2) Рынок комплектующих");
        System.out.println("  3) Собрать болид");
        System.out.println("  4) Разобрать болид");
        System.out.println("  5) Школа пилотов");
        System.out.println("  6) Школа инженеров");
        System.out.println("  7) Ремонт болида");
        System.out.println("  8) Моя команда");
        System.out.println("  9) Другие команды");
        System.out.println(" 10) Статистика гонок");
        System.out.println(" 11) Психиатрическая клиника");
        System.out.println(" 12) Магазин оружия");
        System.out.println(" 13) Вооружить болид");
        System.out.println(" 14) Режим выживания");
        System.out.println(" 15) Сохранить игру");
        System.out.println(" 16) Выход");
        System.out.println("══════════════════════════════════════════");
    }

    // ======================= СОХРАНЕНИЯ =======================

    public void printSaveSlots(List<SaveSlot> slots) {
        System.out.println("\n  ╔══════════════ СОХРАНЕНИЯ ══════════════════╗");
        for (int i = 0; i < slots.size(); i++) {
            System.out.printf("  ║  %2d) %s%n", i + 1, slots.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printSaveSuccess(String slotName) {
        System.out.printf("  ✓ Игра сохранена: %s%n", slotName);
    }

    public void printAutoSaveNotice(String trigger) {
        String label = switch (trigger) {
            case "after_race"     -> "после гонки";
            case "after_assembly" -> "после сборки болида";
            default               -> trigger;
        };
        System.out.printf("  [Автосохранение %s]%n", label);
    }

    // ======================= РЕДАКТОР ТРЕКОВ =======================

    public void printTrackEditorMenu(int trackCount, int minTracks) {
        System.out.printf("  Треков в списке: %d (минимум %d)%n", trackCount, minTracks);
        System.out.println("  1) Создать трек вручную");
        System.out.println("  2) Сгенерировать случайный трек");
        System.out.println("  3) Редактировать трек");
        System.out.println("  4) Удалить трек");
        System.out.println("  5) Просмотреть трек");
        System.out.println("  0) Назад");
    }

    public void printTrackCreated(Track track) {
        System.out.println("  ✓ Трек создан:");
        System.out.println(track.toDetailedString());
    }

    public void printTrackUpdated(Track track) {
        System.out.println("  ✓ Трек обновлён:");
        System.out.println(track.toDetailedString());
    }

    public void printSectionProgress(int count) {
        System.out.printf("%n  Секций добавлено: %d (макс 20)%n", count);
    }

    // ======================= РЫНОК =======================

    public void printMarketMenu(double budget) {
        System.out.println("  1) Посмотреть товары");
        System.out.println("  2) Купить компонент");
        System.out.println("  3) Продать компонент");
        System.out.println("  0) Назад");
        System.out.printf("  Бюджет: %,.0f$%n", budget);
    }

    public void printMarket(Map<String, List<Component>> grouped, double budget) {
        System.out.printf("%n  Ваш бюджет: %,.0f$%n", budget);
        if (grouped.isEmpty()) {
            printError("Рынок пуст!");
            return;
        }
        System.out.println("\n  ╔══════════════════ РЫНОК ══════════════════╗");
        int globalIdx = 1;
        for (Map.Entry<String, List<Component>> entry : grouped.entrySet()) {
            String label = TYPE_LABELS.getOrDefault(entry.getKey(), entry.getKey());
            List<Component> list = entry.getValue();
            System.out.printf("  ║ ═ %s (%d шт.)%n", label, list.size());
            System.out.println("  ╟──────────────────────────────────────────");
            for (Component c : list) {
                System.out.printf("  ║  %2d) %s%n", globalIdx++, c);
            }
            System.out.println("  ║");
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printComponentDetail(Component component, double playerBudget) {
        System.out.println("\n  Подробная информация:");
        System.out.println(component.toDetailedString());
        System.out.printf("  Цена: %,d$ | Ваш бюджет: %,.0f$%n",
                component.getPriceWithWear(), playerBudget);
    }

    public void printComponentDetail(Component component) {
        System.out.println(component.toDetailedString());
    }

    public boolean confirmPurchase(Component component, double playerBudget) {
        if (!checkAfford(component.getPriceWithWear(), playerBudget)) return false;
        System.out.printf("\n  Купить за %,d$? Остаток: %,.0f$%n",
                component.getPriceWithWear(),
                playerBudget - component.getPriceWithWear());
        return confirm("");
    }

    public boolean confirmSale(Component component) {
        int sellPrice = (int) (component.getPriceWithWear() * 0.7);
        System.out.printf("\n  Продажная цена: %,d$ (70%% от %,d$)%n",
                sellPrice, component.getPriceWithWear());
        return confirm("  Подтвердить продажу?");
    }

    public void printBought(Component component) {
        System.out.printf("  Куплено: %s%n", component);
    }

    public void printSold(int price) {
        System.out.printf("  Продано за %,d$%n", price);
    }

    public void printInventory(List<Component> inventory) {
        if (inventory.isEmpty()) { printEmpty(); return; }
        System.out.println("\n  ═══ Свободные компоненты ═══");
        printNumbered(inventory);
    }

    // ======================= ШКОЛЫ =======================

    public void printPilotSchoolMenu(double budget) {
        System.out.println("  1) Показать доступных пилотов");
        System.out.println("  2) Нанять пилота");
        System.out.println("  3) Уволить пилота");
        System.out.println("  0) Назад");
        System.out.printf("  Бюджет: %,.0f$%n", budget);
    }

    public void printEngineerSchoolMenu(double budget) {
        System.out.println("  1) Показать доступных инженеров");
        System.out.println("  2) Нанять инженера");
        System.out.println("  3) Уволить инженера");
        System.out.println("  0) Назад");
        System.out.printf("  Бюджет: %,.0f$%n", budget);
    }

    public void printPilots(List<Pilot> pilots) {
        if (pilots.isEmpty()) {
            printError("Нет доступных пилотов. Ожидайте обновления после гонки.");
            return;
        }
        System.out.println("\n  ╔══════════════════ ПИЛОТЫ ═════════════════╗");
        for (int i = 0; i < pilots.size(); i++) {
            System.out.printf("  ║  %2d) %s%n", i + 1, pilots.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printEngineers(List<Engineer> engineers) {
        if (engineers.isEmpty()) {
            printError("Нет доступных инженеров. Ожидайте обновления после гонки.");
            return;
        }
        System.out.println("\n  ╔═════════════════ ИНЖЕНЕРЫ ════════════════╗");
        for (int i = 0; i < engineers.size(); i++) {
            System.out.printf("  ║  %2d) %s%n", i + 1, engineers.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printHired(String name) {
        System.out.printf("  Нанят: %s%n", name);
    }

    public void printFired(String name) {
        System.out.printf("  Уволен: %s%n", name);
    }

    public void printNotEnoughMoney(int needed) {
        System.out.printf("  Недостаточно средств! Нужно: %,d$%n", needed);
    }

    // ======================= ГОНКА =======================

    public void printNotReadyReasons(List<String> reasons) {
        printError("Вы не готовы к гонке!");
        reasons.forEach(r -> System.out.println("    * " + r));
    }

    public void printWornWarnings(List<Component> worn) {
        System.out.println("\n  !! ВНИМАНИЕ — изношенные компоненты:");
        worn.forEach(c -> System.out.printf("    * %s: износ %d%% — риск инцидента!%n",
                c.getType(), c.getWear()));
    }

    public void printTrack(Track track) {
        System.out.println("\n" + track.toDetailedString());
    }

    public void printRaceStart() {
        System.out.println("\n════════════════ ГОНКА НАЧАЛАСЬ ════════════════");
    }

    public void printRaceResults(List<RaceResult> results) {
        System.out.println("\n═══════════════ РЕЗУЛЬТАТЫ ═══════════════");
        System.out.printf(" %-4s %-22s %-18s %s%n", "Поз", "Команда", "Пилот", "Время");
        printSeparator();
        results.forEach(r -> System.out.println(" " + r));
        System.out.println("══════════════════════════════════════════");
    }

    public void printPlayerPrizes(List<PrizeRecord> prizes, String playerName) {
        prizes.stream()
                .filter(p -> p.teamName().equals(playerName))
                .forEach(p -> {
                    String medal = switch (p.position()) {
                        case 1 -> "🥇"; case 2 -> "🥈"; case 3 -> "🥉"; default -> "  ";
                    };
                    System.out.printf(" %s P%d — Вы получаете %,d$!%n",
                            medal, p.position(), p.amount());
                });
    }

    public void printDestroyedCarsWarning(int count) {
        if (count == 0) return;
        System.out.println("\n  !! Ваш болид получил критические повреждения!");
        System.out.println("     Разберите его и замените разрушенные компоненты.");
    }

    // ======================= НЕПОСТИЖИМОЕ =======================

    public void printCurseEvent(TheUnfathomable.CurseReport report) {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║   Н Е П О С Т И Ж И М О Е  П Р И Ш Л О  ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        if (report.pilotNewlyCursed()) {
            System.out.printf("  !! Пилот %s был проклят!%n", report.pilotName());
            System.out.println("     В НАЧАЛЕ следующей гонки он уведёт болид к Ктулху!");
        }
        if (report.engineerNewlyCursed()) {
            System.out.printf("  !! Инженер %s был проклят!%n", report.engineerName());
            System.out.println("     Теперь он будет вредить вместо помощи!");
        }
        if (!report.anyNewCurse()) {
            System.out.println("  Непостижимое прошло мимо... на этот раз.");
        }
    }

    public void printPilotSacrificed(String pilotName) {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║       КТУЛХУ ПРИНЯЛ ЖЕРТВУ               ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.printf("  Пилот %s и болид унесены в бездну!%n", pilotName);
    }

    // ======================= ПСИХИАТР =======================

    public void printPsychiatristMenu() {
        System.out.println("  1) Лечить пилота");
        System.out.println("  2) Лечить инженера");
        System.out.println("  0) Назад");
    }

    public void printCursedList(List<? extends Person> cursed) {
        if (cursed.isEmpty()) {
            System.out.println("  Нет проклятых в этой категории.");
            return;
        }
        System.out.println("\n  ╔══════════════ ПРОКЛЯТЫЕ ══════════════════╗");
        for (int i = 0; i < cursed.size(); i++) {
            System.out.printf("  ║  %2d) %s%n", i + 1, cursed.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printTreatmentPlans(Psychiatrist.TreatmentPlan[] plans) {
        System.out.println("\n  Выберите метод лечения:");
        for (int i = 0; i < plans.length; i++) {
            System.out.printf("    %d) %s%n", i + 1, plans[i]);
        }
        System.out.println("    0) Отмена");
    }

    public void printTreatmentResult(Psychiatrist.TreatmentResult result) {
        System.out.println();
        if (!result.paid()) {
            printError(result.message());
            return;
        }
        System.out.printf("  Оплачено: %,d$%n", result.costPaid());
        if (result.success()) System.out.println("  ✓ " + result.message());
        else                  System.out.println("  ✗ " + result.message());
    }

    public void printNoCursed() {
        System.out.println("  В вашей команде нет проклятых.");
    }

    // ======================= СБОРКА =======================

    public void printInventoryCheck(Map<String, Integer> counts) {
        counts.forEach((label, count) -> {
            if (count == 0) printError("Нет " + label + " в инвентаре!");
            else            System.out.printf("  ✓ %s: %d шт.%n", label, count);
        });
    }

    public void printMissingComponentsHint() {
        System.out.println("\n  Купите недостающие компоненты на рынке.");
    }

    public void printCompatibilityChecks(List<CompatibilityCheck> checks) {
        System.out.println("\n  ─── Проверка совместимости ───");
        checks.forEach(c -> {
            if (c.isOk()) System.out.printf("    ✓ %s: совместимы%n", c.pair());
            else           System.out.printf("    ✗ %s: %s%n", c.pair(), c.result());
        });
    }

    public void printAssemblySummary(double weight, int cost) {
        System.out.printf("%n  Расчётный вес:       %,.1f кг%n", weight);
        System.out.printf("  Суммарная стоимость: %,d$%n", cost);
    }

    public void printAssembleSuccess(CarAssembler car) {
        System.out.println("\n  Болид успешно собран!");
        System.out.println(car.toDetailedString());
    }

    public void printAssembleFailure(List<String> warnings) {
        System.out.println("\n  Не удалось собрать болид:");
        warnings.forEach(w -> System.out.println("    ⚠ " + w));
    }

    public void printDisassembleSuccess() {
        System.out.println("  Болид разобран. Неповреждённые компоненты возвращены в инвентарь.");
    }

    public void printCarDetail(CarAssembler car) {
        System.out.println(car.toDetailedString());
    }

    public void printCars(List<CarAssembler> cars) {
        for (int i = 0; i < cars.size(); i++) {
            System.out.printf("\n  ═══ Болид #%d ═══%n", i + 1);
            System.out.println(cars.get(i).toDetailedString());
        }
    }

    // ======================= РЕМОНТ =======================

    public void printRepairPlan(List<RepairItem> plan, String mechanicName,
                                double mechanicSkill, int totalCost, double budget) {
        System.out.printf("%n  Механик: %s (навык: %.0f)%n", mechanicName, mechanicSkill);
        System.out.println("\n  ─── Оценка ремонта ───");
        plan.forEach(item -> {
            String name = item.component().getType();
            switch (item.status()) {
                case DESTROYED  -> System.out.printf(
                        "    ✗ %-14s РАЗРУШЕН — замена невозможна%n", name);
                case PERFECT    -> System.out.printf(
                        "    ✓ %-14s идеальное состояние%n", name);
                case FREE       -> System.out.printf(
                        "    — %-14s износ %d%% → улучшение минимально, бесплатно%n",
                        name, item.wearBefore());
                case REPAIRABLE -> System.out.printf(
                        "    ⚙ %-14s износ %d%% → %d%%  |  стоимость: %,d$%n",
                        name, item.wearBefore(), item.wearAfter(), item.cost());
            }
        });
        printSeparator();
        System.out.printf("  Итого: %,d$ | Бюджет: %,.0f$%n", totalCost, budget);
    }

    public void printNotEnoughForRepair(int shortage) {
        System.out.printf("  Не хватает: %,d$%n", shortage);
    }

    public void printRepairAffordable(double budgetAfter) {
        System.out.printf("  Остаток после ремонта: %,.0f$%n", budgetAfter);
    }

    public void printRepairResults(List<RepairItem> done, double budgetLeft) {
        System.out.println("\n  Результаты ремонта:");
        int totalPaid = done.stream().mapToInt(RepairItem::cost).sum();
        done.forEach(item -> System.out.printf(
                "    ✓ %-14s %d%% → %d%%  |  оплачено: %,d$%n",
                item.component().getType(),
                item.wearBefore(), item.wearAfter(), item.cost()));
        System.out.printf("%n  Всего оплачено: %,d$%n", totalPaid);
        System.out.printf("  Остаток бюджета: %,.0f$%n", budgetLeft);
    }

    public void printNothingRepaired() {
        System.out.println("    Ничего не удалось починить.");
    }

    public void printNoMechanic() {
        System.out.println("  Нет инженера-механика! Наймите в школе инженеров.");
        System.out.println("  (нужна специализация: Mechanic)");
    }

    public void printAllComponentsOk() {
        System.out.println("  Все компоненты в порядке или не подлежат ремонту.");
    }

    // ======================= КОМАНДА =======================

    public void printTeam(Company player) {
        System.out.println(player.toDetailedString());
    }

    public void printBots(List<BotCompany> bots) {
        if (bots.isEmpty()) { printEmpty(); return; }
        bots.forEach(b -> System.out.println("  " + b));
    }

    // ======================= СТАТИСТИКА =======================

    public void printRaceHistory(List<List<RaceResult>> history) {
        if (history.isEmpty()) {
            System.out.println("  Пока не проведено ни одной гонки.");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            System.out.printf("%n  --- Гонка #%d ---%n", i + 1);
            history.get(i).forEach(r -> System.out.println("    " + r));
        }
    }

    // ======================= ОРУЖИЕ =======================

    public void printWeaponShopMenu(double budget) {
        System.out.printf("  Бюджет: %,.0f$%n", budget);
        System.out.println("  1) Посмотреть оружие");
        System.out.println("  2) Купить оружие");
        System.out.println("  3) Продать оружие");
        System.out.println("  0) Назад");
    }

    public void printWeaponList(List<? extends Weapon> weapons) {
        if (weapons.isEmpty()) { printEmpty(); return; }
        System.out.println("\n  ╔══════════════════ ОРУЖИЕ ══════════════════╗");
        for (int i = 0; i < weapons.size(); i++) {
            System.out.printf("  ║  %2d) %s%n", i + 1, weapons.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printWeaponDetail(Weapon weapon) {
        System.out.println(weapon.toDetailedString());
    }

    public void printArmCarMenu() {
        System.out.println("  1) Установить оружие на болид");
        System.out.println("  2) Снять оружие с болида");
        System.out.println("  3) Посмотреть вооружённые болиды");
        System.out.println("  0) Назад");
    }

    public void printArmedCars(List<ArmedCar> cars) {
        System.out.println("\n  ╔════════════ ВООРУЖЁННЫЕ БОЛИДЫ ════════════╗");
        for (int i = 0; i < cars.size(); i++) {
            System.out.printf("  ║  %d) %s%n", i + 1, cars.get(i));
            cars.get(i).getAllWeapons()
                    .forEach(w -> System.out.printf("  ║     • %s%n", w));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    // ======================= РЕЖИМ ВЫЖИВАНИЯ =======================

    public void printSurvivalEntries(List<SurvivalEntry> entries) {
        System.out.println("\n  ╔════════════ УЧАСТНИКИ ══════════════════════╗");
        for (int i = 0; i < entries.size(); i++) {
            System.out.printf("  ║  %d) %s%n", i + 1, entries.get(i));
        }
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printSurvivalStatus(SurvivalRace race) {
        System.out.printf("%n  ══ ХОД %d/%d ══════════════════════════════%n",
                race.getTurnNumber(), race.getMaxTurns());
        List<SurvivalEntry> standings = race.getStandings();
        for (int i = 0; i < standings.size(); i++) {
            SurvivalEntry e = standings.get(i);
            int progress = race.getProgress(e.getTeamName());
            System.out.printf("  P%d %-20s %5d / %d м%n",
                    i + 1, e.getTeamName(), progress, race.getTrackLength());
        }
    }

    public void printSurvivalActionMenu(boolean hasWeapon) {
        System.out.println("\n  Ваше действие:");
        System.out.println("  1) Попытаться обогнать");
        if (hasWeapon) System.out.println("  2) Атаковать");
        System.out.println("  3) Сохранить и выйти");
    }

    public void printOvertakeResult(boolean success, double chance) {
        if (success)
            System.out.printf("  ✓ Обгон удался! (шанс был %.0f%%)%n", chance * 100);
        else
            System.out.printf("  ✗ Обгон не удался. (шанс был %.0f%%)%n", chance * 100);
    }

    public void printAttackResult(AttackResult result) {
        System.out.println(result);
    }

    public void printBotTurnEvents(List<SurvivalService.TurnEvent> events) {
        if (events.isEmpty()) return;
        System.out.println("\n  — Ходы соперников —");
        for (SurvivalService.TurnEvent e : events) {
            if (e.isOvertake()) {
                System.out.printf("  %s: %s%n", e.teamName(), e.overtakeDescription());
            } else if (e.attacks() != null) {
                e.attacks().forEach(a -> System.out.println("  " + a));
            }
        }
    }

    public void printSurvivalVictory(String reason) {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║              П О Б Е Д А !              ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println("  " + reason);
    }

    public void printSurvivalDefeat(String reason) {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║           П О Р А Ж Е Н И Е             ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println("  " + reason);
    }

    // ======================= УТИЛИТЫ =======================

    private boolean checkAfford(int price, double budget) {
        if (budget >= price) return true;
        System.out.printf("  Недостаточно средств! Нужно: %,d$, есть: %,.0f$%n",
                price, budget);
        return false;
    }
}