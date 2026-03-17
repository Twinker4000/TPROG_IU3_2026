//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
/*
import zovauto.auto.component.*;
import zovauto.auto.CarAssembler;
import zovauto.auto.utils.*;

void main() {

    Engine engine = RandomComponent.getEngine();
    System.out.println(engine);

    Chassis chassis = RandomComponent.getChassis();
    System.out.println(chassis);

    Transmission transmission = RandomComponent.getTransmission();
    System.out.println(transmission);

    Suspension suspension = RandomComponent.getSuspension();
    System.out.println(suspension);

    Tires tires = RandomComponent.getTires();
    System.out.println(tires);

    Aerodynamics aerodynamics = RandomComponent.getAerodynamics();
    System.out.println(aerodynamics);

    CarAssembler car = new CarAssembler();
    car.setChassis(chassis);
    car.setEngine(engine);
    car.setTransmission(transmission);
    car.setSuspension(suspension);
    car.setTires(tires);
    car.setComponent(aerodynamics);

    System.out.println(car.checkAssembler());
    if (!car.checkAssembler()){
        for (String warning : car.getWarnings()){
            System.out.println(warning);
        }
    }

//    EngineModel a = EngineModel.ATMOSPHERIC;
//    System.out.println(a);
//    System.out.println(a.toString());
    
}



 */


/*
import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.*;
import zovauto.company.Company;
import zovauto.person.*;
import zovauto.race.*;

import java.util.ArrayList;
import java.util.List;

void main() {
    // =================== СОЗДАНИЕ КОМПАНИИ ИГРОКА ===================
    Company player = new Company("ZovAuto Racing", 2_000_000);
    System.out.println(player);

    // =================== ПОКУПКА КОМПОНЕНТОВ ===================
    Chassis chassis         = RandomComponent.getChassis();
    Engine engine           = RandomComponent.getEngine();
    Transmission trans      = RandomComponent.getTransmission();
    Suspension suspension   = RandomComponent.getSuspension();
    Tires tires             = RandomComponent.getTires();
    Aerodynamics aero       = RandomComponent.getAerodynamics();

    player.buyComponent(chassis);
    player.buyComponent(engine);
    player.buyComponent(trans);
    player.buyComponent(suspension);
    player.buyComponent(tires);
    player.buyComponent(aero);

    System.out.println("\nПосле покупок: бюджет = " + (int) player.getBudget() + "$");

    // =================== НАЙМ ПИЛОТА И ИНЖЕНЕРА ===================
    Pilot pilot = RandomPerson.generatePilot();
    Engineer engineer = RandomPerson.generateEngineer();

    player.hirePilot(pilot);
    player.hireEngineer(engineer);

    System.out.println("\n" + player.toDetailedString());

    // =================== СБОРКА БОЛИДА ===================
    CarAssembler car = player.assembleCar(chassis, engine, trans, suspension, tires, aero);
    if (car != null) {
        System.out.println("✅ Болид собран!");
    } else {
        System.out.println("❌ Не удалось собрать болид. Покупаем совместимые компоненты...");
        // В реальной игре тут будет выбор других компонентов
        return;
    }

    // =================== СОЗДАНИЕ БОТОВ ===================
    List<RaceEntry> entries = new ArrayList<>();
    entries.add(player.createRaceEntry(car, pilot));

    for (int i = 0; i < 4; i++) {
        Company bot = createBotCompany("Бот-" + (i + 1));
        if (bot.canRace()) {
            entries.add(bot.createRaceEntry(bot.getCars().getFirst(), bot.getPilots().getFirst()));
        }
    }

    // =================== ВЫБОР ТРАССЫ ===================
    Track track = RandomTrack.generate();
    System.out.println("\n🏁 Трасса: " + track.toDetailedString());

    // =================== ГОНКА ===================
    System.out.println("═══════════════════ ГОНКА ═══════════════════");
    List<RaceResult> results = RaceSimulator.simulateFullRace(entries, track);

    System.out.println("\n📊 РЕЗУЛЬТАТЫ:");
    System.out.println("─".repeat(80));
    for (RaceResult r : results) {
        System.out.println(r);
    }
    System.out.println("─".repeat(80));

    // Призовые
    if (!results.isEmpty() && results.getFirst().getTeamName().equals(player.getName())) {
        int prize = switch (results.getFirst().getPosition()) {
            case 1 -> 500_000;
            case 2 -> 300_000;
            case 3 -> 150_000;
            default -> 0;
        };
        if (prize > 0) {
            player.addBudget(prize);
            System.out.println("\n🏆 Вы заняли " + results.getFirst().getPosition()
                    + " место! Приз: " + prize + "$");
        }
    }

    System.out.println("\n" + player);
}

// Вспомогательный метод: создание бот-компании с полной настройкой
static Company createBotCompany(String name) {
    Company bot = new Company(name, 1_500_000);

    // Покупаем компоненты
    bot.buyComponent(RandomComponent.getChassis());
    bot.buyComponent(RandomComponent.getEngine());
    bot.buyComponent(RandomComponent.getTransmission());
    bot.buyComponent(RandomComponent.getSuspension());
    bot.buyComponent(RandomComponent.getTires());
    bot.buyComponent(RandomComponent.getAerodynamics());

    // Нанимаем
    bot.hirePilot(RandomPerson.generatePilot());
    bot.hireEngineer(RandomPerson.generateEngineer());

    // Пробуем собрать — может не собраться из-за несовместимости
    List<Component> inv = bot.getInventory();
    if (inv.size() >= 6) {
        Chassis ch = (Chassis) bot.getComponentsByType("Chassis").stream().findFirst().orElse(null);
        Engine en = (Engine) bot.getComponentsByType("Engine").stream().findFirst().orElse(null);
        Transmission tr = (Transmission) bot.getComponentsByType("Transmission").stream().findFirst().orElse(null);
        Suspension su = (Suspension) bot.getComponentsByType("Suspension").stream().findFirst().orElse(null);
        Tires ti = (Tires) bot.getComponentsByType("Tires").stream().findFirst().orElse(null);
        Aerodynamics ae = (Aerodynamics) bot.getComponentsByType("Aerodynamics").stream().findFirst().orElse(null);

        if (ch != null && en != null && tr != null && su != null && ti != null && ae != null) {
            bot.assembleCar(ch, en, tr, su, ti, ae);
        }
    }
    return bot;
}

*/



import zovauto.game.GameMenu;

void main() {
    GameMenu game = new GameMenu();
    game.start();
}