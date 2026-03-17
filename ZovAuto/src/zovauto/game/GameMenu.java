package zovauto.game;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.EngineerSpec;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.market.EngineerSchool;
import zovauto.market.Market;
import zovauto.market.PilotSchool;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.*;

import java.util.*;

public class GameMenu {
    private final Scanner scanner;
    private final Company player;
    private final List<BotCompany> bots;
    private final Market market;
    private final PilotSchool pilotSchool;
    private final EngineerSchool engineerSchool;
    private final List<List<RaceResult>> raceHistory;
    private boolean running;

    private static final int[] PRIZE_MONEY = {500_000, 300_000, 150_000, 50_000, 25_000};

    public GameMenu() {
        scanner = new Scanner(System.in);
        player = new Company("ZovAuto Racing", 2_000_000);
        bots = BotCompany.generateBots(4);
        market = new Market();
        pilotSchool = new PilotSchool();
        engineerSchool = new EngineerSchool();
        raceHistory = new ArrayList<>();
        running = true;
    }

    // ======================= ГЛАВНЫЙ ЦИКЛ =======================

    public void start() {
        printWelcome();
        while (running) {
            printMainMenu();
            int choice = readInt("Выбор: ", 0, 11);
            processMainMenu(choice);
        }
        System.out.println("До встречи на трассе!");
    }

    private void printWelcome() {
        System.out.println("""
                
                ╔════════════════════════════════════════════╗
                ║           Z O V A U T O  R A C I N G       ║
                ║         Кубок Аркхема ждёт вас...          ║
                ╚════════════════════════════════════════════╝
                """);
    }

    private void printMainMenu() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.printf(" %s | Бюджет: %,.0f$%n", player.getName(), player.getBudget());
        System.out.printf(" Болиды: %d | Пилоты: %d | Инженеры: %d%n",
                player.getCars().size(), player.getPilots().size(), player.getEngineers().size());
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
        System.out.println(" 11) Выход");
        System.out.println("══════════════════════════════════════════");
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
            case 11 -> running = false;
        }
    }

    // ======================= 1. ГОНКА =======================

    private void handleStartRace() {
        System.out.println("\n─── НАЧАТЬ ГОНКУ ───");

        if (!player.canRace()) {
            System.out.println("Вы не готовы к гонке!");
            if (player.getCars().isEmpty()) System.out.println("  * Нет болида");
            if (player.getPilots().isEmpty()) System.out.println("  * Нет пилота");
            if (player.getEngineers().isEmpty()) System.out.println("  * Нет инженера");
            return;
        }

        // Выбор болида
        CarAssembler car = selectFromList("Выберите болид:", player.getCars());
        if (car == null) return;

        if (car.hasDestroyedComponents()) {
            System.out.println("Этот болид имеет разрушенные компоненты! Разберите его.");
            return;
        }

        // Предупреждение об износе
        warnWear(car);

        // Выбор пилота
        Pilot pilot = selectFromList("Выберите пилота:", player.getPilots());
        if (pilot == null) return;

        // Выбор трассы
        List<Track> tracks = RandomTrack.generatePool(3);
        System.out.println("\nДоступные трассы:");
        Track track = selectFromList("Выберите трассу:", tracks);
        if (track == null) return;

        System.out.println("\n" + track.toDetailedString());

        // Боты готовятся
        Collections.shuffle(bots);
        for (BotCompany bot : bots) {
            bot.prepareForRace(market, pilotSchool, engineerSchool);
        }

        // Формируем заявки
        List<RaceEntry> entries = new ArrayList<>();
        entries.add(player.createRaceEntry(car, pilot));
        for (BotCompany bot : bots) {
            if (bot.canRace()) {
                entries.add(bot.createRaceEntry(
                        bot.getCars().getFirst(), bot.getPilots().getFirst()));
            }
        }

        // Симуляция
        System.out.println("\n════════════════ ГОНКА НАЧАЛАСЬ ════════════════");
        List<RaceResult> results = RaceSimulator.simulateFullRace(entries, track);

        // Результаты
        printRaceResults(results);
        awardPrizes(results);
        raceHistory.add(results);

        // Обновление рынка
        market.refresh();
        pilotSchool.refresh();
        engineerSchool.refresh();

        // Проверка повреждений
        checkPostRaceDamage();
    }

    private void warnWear(CarAssembler car) {
        Component[] comps = {car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()};
        boolean hasWorn = false;
        for (Component c : comps) {
            if (c.getWear() > 50) {
                if (!hasWorn) {
                    System.out.println("\n!! ВНИМАНИЕ — изношенные компоненты:");
                    hasWorn = true;
                }
                System.out.printf("  * %s: износ %d%% — риск инцидента!%n", c.getType(), c.getWear());
            }
        }
    }

    private void printRaceResults(List<RaceResult> results) {
        System.out.println("\n═══════════════ РЕЗУЛЬТАТЫ ═══════════════");
        System.out.printf(" %-4s %-22s %-18s %s%n", "Поз", "Команда", "Пилот", "Время");
        System.out.println("──────────────────────────────────────────────────────────────");
        for (RaceResult r : results) {
            System.out.println(" " + r);
        }
        System.out.println("══════════════════════════════════════════════════════════════");
    }

    private void awardPrizes(List<RaceResult> results) {
        System.out.println();
        for (RaceResult r : results) {
            int pos = r.getPosition();
            if (pos > PRIZE_MONEY.length || !r.isFinished()) continue;
            int prize = PRIZE_MONEY[pos - 1];

            // Найти компанию по имени
            Company recipient = findCompanyByName(r.getTeamName());
            if (recipient != null) {
                recipient.addBudget(prize);
                if (recipient == player) {
                    String medal = switch (pos) {
                        case 1 -> "🥇";  case 2 -> "🥈";  case 3 -> "🥉";
                        default -> "  ";
                    };
                    System.out.printf(" %s P%d — Вы получаете %,d$!%n", medal, pos, prize);
                }
            }
        }
    }

    private Company findCompanyByName(String name) {
        if (player.getName().equals(name)) return player;
        return bots.stream().filter(b -> b.getName().equals(name)).findFirst().orElse(null);
    }

    private void checkPostRaceDamage() {
        for (CarAssembler car : player.getCars()) {
            if (car.hasDestroyedComponents()) {
                System.out.println("\n!! Ваш болид получил критические повреждения!");
                System.out.println("   Разберите его и замените разрушенные компоненты.");
            }
        }
    }

    // ======================= 2. РЫНОК =======================

    private void handleMarket() {
        while (true) {
            System.out.println("\n─── РЫНОК КОМПЛЕКТУЮЩИХ ───");
            System.out.printf(" Ваш бюджет: %,.0f$%n", player.getBudget());
            System.out.println("  1) Посмотреть товары");
            System.out.println("  2) Купить компонент");
            System.out.println("  3) Продать компонент");
            System.out.println("  0) Назад");

            int choice = readInt("Выбор: ", 0, 3);
            switch (choice) {
                case 0 -> { return; }
                case 1 -> System.out.println(market.display());
                case 2 -> handleBuyComponent();
                case 3 -> handleSellComponent();
            }
        }
    }

    private void handleBuyComponent() {
        if (market.isEmpty()) {
            System.out.println("Рынок пуст!");
            return;
        }
        System.out.println(market.display());
        System.out.printf("Ваш бюджет: %,.0f$%n", player.getBudget());

        int idx = readInt("Номер товара (0 — отмена): ", 0, market.getDisplaySize());
        if (idx == 0) return;

        Component c = market.getByDisplayIndex(idx);
        if (c == null) {
            System.out.println("Неверный номер.");
            return;
        }

        if (market.buy(player, c)) {
            System.out.printf("Куплено: %s за %d$%n", c, c.getPrice());
        } else {
            System.out.printf("Недостаточно средств! Нужно: %d$, есть: %,.0f$%n",
                    c.getPrice(), player.getBudget());
        }
    }

    private void handleSellComponent() {
        List<Component> inv = player.getInventory();
        if (inv.isEmpty()) {
            System.out.println("Инвентарь пуст! Компоненты в составе болидов не продаются.");
            return;
        }

        System.out.println("\n  Ваш инвентарь (свободные компоненты):");
        displayNumbered(inv);

        int idx = readInt("Номер для продажи (0 — отмена): ", 0, inv.size());
        if (idx == 0) return;

        Component c = inv.get(idx - 1);
        int sellPrice = (int) (c.getPrice() * 0.7);
        System.out.printf("Продать %s за %d$ (%d%% от стоимости)? (1-да / 0-нет): ", c.getType(), sellPrice, (int)Market.getSellFactor()*100);
        if (readInt("", 0, 1) == 1) {
            int actual = market.sell(player, c);
            System.out.printf("Продано за %d$%n", actual);
        }
    }

    // ======================= 3. СБОРКА =======================

    private void handleAssembleCar() {
        System.out.println("\n─── СБОРКА БОЛИДА ───");

        if (player.getEngineers().isEmpty()) {
            System.out.println("Нужен хотя бы 1 инженер для сборки!");
            return;
        }

        Chassis ch = selectComponentFromInventory("Выберите шасси:", Chassis.class);
        if (ch == null) return;

        Engine en = selectComponentFromInventory("Выберите двигатель:", Engine.class);
        if (en == null) return;

        Transmission tr = selectComponentFromInventory("Выберите трансмиссию:", Transmission.class);
        if (tr == null) return;

        Suspension su = selectComponentFromInventory("Выберите подвеску:", Suspension.class);
        if (su == null) return;

        Tires ti = selectComponentFromInventory("Выберите шины:", Tires.class);
        if (ti == null) return;

        Aerodynamics ae = selectComponentFromInventory("Выберите аэродинамику:", Aerodynamics.class);
        if (ae == null) return;

        CarAssembler car = player.assembleCar(ch, en, tr, su, ti, ae);
        if (car != null) {
            System.out.println("\n  Болид успешно собран!");
            System.out.println(car.toDetailedString());
        } else {
            System.out.println("\n  Не удалось собрать болид:");
            player.getLastAssemblyWarnings().forEach(w -> System.out.println("    * " + w));
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends Component> T selectComponentFromInventory(String prompt, Class<T> clazz) {
        List<T> list = player.getTypedComponents(clazz);
        if (list.isEmpty()) {
            System.out.println("  Нет компонентов типа " + clazz.getSimpleName() + " в инвентаре!");
            return null;
        }
        System.out.println("\n  " + prompt);
        displayNumbered(list);
        int idx = readInt("  Номер (0 — отмена): ", 0, list.size());
        return idx == 0 ? null : list.get(idx - 1);
    }

    // ======================= 4. РАЗБОРКА =======================

    private void handleDisassembleCar() {
        System.out.println("\n─── РАЗБОРКА БОЛИДА ───");
        if (player.getCars().isEmpty()) {
            System.out.println("У вас нет болидов.");
            return;
        }

        CarAssembler car = selectFromList("Выберите болид для разборки:", player.getCars());
        if (car == null) return;

        System.out.println("Разобрать этот болид? (1-да / 0-нет)");
        System.out.println(car.toDetailedString());
        if (readInt(": ", 0, 1) == 1) {
            player.disassembleCar(car);
            System.out.println("Болид разобран. Неповреждённые компоненты возвращены в инвентарь.");
        }
    }

    // ======================= 5. ШКОЛА ПИЛОТОВ =======================

    private void handlePilotSchool() {
        while (true) {
            System.out.println("\n─── ШКОЛА ПИЛОТОВ ───");
            System.out.printf(" Бюджет: %,.0f$%n", player.getBudget());
            System.out.println("  1) Показать доступных пилотов");
            System.out.println("  2) Нанять пилота");
            System.out.println("  3) Уволить пилота");
            System.out.println("  0) Назад");

            int choice = readInt("Выбор: ", 0, 3);
            switch (choice) {
                case 0 -> { return; }
                case 1 -> System.out.println(pilotSchool.display());
                case 2 -> handleHirePilot();
                case 3 -> handleFirePilot();
            }
        }
    }

    private void handleHirePilot() {
        List<Pilot> available = pilotSchool.getAvailable();
        if (available.isEmpty()) {
            System.out.println("Нет доступных пилотов. Подождите обновления после гонки.");
            return;
        }
        System.out.println(pilotSchool.display());
        int idx = readInt("Номер пилота (0 — отмена): ", 0, available.size());
        if (idx == 0) return;

        Pilot p = available.get(idx - 1);
        if (pilotSchool.hire(player, p)) {
            System.out.printf("Нанят: %s%n", p.getName());
        } else {
            System.out.printf("Недостаточно средств! Нужно: %d$%n", p.getSalary());
        }
    }

    private void handleFirePilot() {
        if (player.getPilots().isEmpty()) {
            System.out.println("Нет пилотов для увольнения.");
            return;
        }
        Pilot p = selectFromList("Уволить пилота:", player.getPilots());
        if (p == null) return;
        player.firePilot(p);
        System.out.printf("Пилот %s уволен.%n", p.getName());
    }

    // ======================= 6. ШКОЛА ИНЖЕНЕРОВ =======================

    private void handleEngineerSchool() {
        while (true) {
            System.out.println("\n─── ШКОЛА ИНЖЕНЕРОВ ───");
            System.out.printf(" Бюджет: %,.0f$%n", player.getBudget());
            System.out.println("  1) Показать доступных инженеров");
            System.out.println("  2) Нанять инженера");
            System.out.println("  3) Уволить инженера");
            System.out.println("  0) Назад");

            int choice = readInt("Выбор: ", 0, 3);
            switch (choice) {
                case 0 -> { return; }
                case 1 -> System.out.println(engineerSchool.display());
                case 2 -> handleHireEngineer();
                case 3 -> handleFireEngineer();
            }
        }
    }

    private void handleHireEngineer() {
        List<Engineer> available = engineerSchool.getAvailable();
        if (available.isEmpty()) {
            System.out.println("Нет доступных инженеров.");
            return;
        }
        System.out.println(engineerSchool.display());
        int idx = readInt("Номер инженера (0 — отмена): ", 0, available.size());
        if (idx == 0) return;

        Engineer e = available.get(idx - 1);
        if (engineerSchool.hire(player, e)) {
            System.out.printf("Нанят: %s%n", e.getName());
        } else {
            System.out.printf("Недостаточно средств! Нужно: %d$%n", e.getSalary());
        }
    }

    private void handleFireEngineer() {
        if (player.getEngineers().isEmpty()) {
            System.out.println("Нет инженеров для увольнения.");
            return;
        }
        Engineer e = selectFromList("Уволить инженера:", player.getEngineers());
        if (e == null) return;
        player.fireEngineer(e);
        System.out.printf("Инженер %s уволен.%n", e.getName());
    }

    // ======================= 7. РЕМОНТ =======================

    private void handleRepair() {
        System.out.println("\n─── РЕМОНТ БОЛИДА ───");

        if (player.getCars().isEmpty()) {
            System.out.println("Нет болидов.");
            return;
        }

        Engineer mechanic = player.getBestMechanic();
        if (mechanic == null) {
            System.out.println("Нет инженера-механика! Наймите в школе инженеров.");
            return;
        }

        CarAssembler car = selectFromList("Выберите болид:", player.getCars());
        if (car == null) return;

        System.out.println("\nСостояние до ремонта:");
        System.out.println(car.toDetailedString());

        Component[] comps = {car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()};
        boolean repaired = false;
        for (Component c : comps) {
            if (c.isDestroyed()) {
                System.out.printf("  X %s — РАЗРУШЕН, ремонт невозможен%n", c.getType());
            } else if (c.getWear() > 0) {
                int before = c.getWear();
                mechanic.repairComponent(c);
                int after = c.getWear();
                if (before != after) {
                    System.out.printf("  > %s: %d%% -> %d%% (-%d%%)%n", c.getType(), before, after, before - after);
                    repaired = true;
                }
            }
        }
        if (!repaired) System.out.println("  Все компоненты в порядке или не подлежат ремонту.");
    }

    // ======================= 8. МОЯ КОМАНДА =======================

    private void handleViewTeam() {
        System.out.println("\n─── МОЯ КОМАНДА ───");
        System.out.println(player.toDetailedString());

        if (!player.getCars().isEmpty()) {
            for (int i = 0; i < player.getCars().size(); i++) {
                System.out.printf("\n  Болид #%d:%n", i + 1);
                System.out.println(player.getCars().get(i).toDetailedString());
            }
        }

        if (!player.getInventory().isEmpty()) {
            System.out.println("\n  Свободные компоненты:");
            displayNumbered(player.getInventory());
        }
    }

    // ======================= 9. ДРУГИЕ КОМАНДЫ =======================

    private void handleViewBots() {
        System.out.println("\n─── ДРУГИЕ КОМАНДЫ ───");
        if (bots.isEmpty()) {
            System.out.println("  Нет соперников.");
            return;
        }
        for (BotCompany bot : bots) {
            System.out.println("  " + bot);
        }
    }

    // ======================= 10. СТАТИСТИКА =======================

    private void handleRaceHistory() {
        System.out.println("\n─── СТАТИСТИКА ГОНОК ───");
        if (raceHistory.isEmpty()) {
            System.out.println("  Пока не проведено ни одной гонки.");
            return;
        }
        for (int i = 0; i < raceHistory.size(); i++) {
            System.out.printf("\n  --- Гонка #%d ---%n", i + 1);
            for (RaceResult r : raceHistory.get(i)) {
                System.out.println("    " + r);
            }
        }
    }

    // ======================= УТИЛИТЫ =======================

    private int readInt(String prompt, int min, int max) {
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

    private <T> void displayNumbered(List<T> items) {
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("    %d) %s%n", i + 1, items.get(i));
        }
    }

    private <T> T selectFromList(String prompt, List<T> items) {
        if (items.isEmpty()) {
            System.out.println("  Список пуст.");
            return null;
        }
        System.out.println("\n  " + prompt);
        displayNumbered(items);
        int idx = readInt("  Номер (0 — отмена): ", 0, items.size());
        return idx == 0 ? null : items.get(idx - 1);
    }
}