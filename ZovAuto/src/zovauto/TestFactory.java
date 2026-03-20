package zovauto;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.*;
import zovauto.company.Company;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.Track;
import zovauto.race.TrackSection;

import java.util.ArrayList;
import java.util.List;


public class TestFactory {

    private TestFactory() {}

    // =================== КОМПОНЕНТЫ ===================

    /**
     * Тяжёлое PREMIUM шасси: поддерживает ВСЕ типы двигателей,
     * максимальная масса двигателя ≈ 210–270 кг → подойдёт любой двигатель.
     */
    public static Chassis heavyPremiumChassis() {
        return new Chassis(ComponentGrade.PREMIUM, ChassisClass.HEAVY_DUTY);
    }

    /**
     * Лёгкое BUDGET шасси: поддерживает ТОЛЬКО ATMOSPHERIC,
     * макс. масса ≈ 70–91 кг → не выдержит тяжёлые двигатели.
     */
    public static Chassis lightBudgetChassis() {
        return new Chassis(ComponentGrade.BUDGET, ChassisClass.LIGHTWEIGHT);
    }

    /**
     * Сбалансированное STANDARD шасси: поддерживает ATMOSPHERIC и TURBOCHARGED.
     */
    public static Chassis balancedStandardChassis() {
        return new Chassis(ComponentGrade.STANDARD, ChassisClass.BALANCED);
    }

    /** Лёгкий атмосферный BUDGET двигатель: масса 90–110 кг */
    public static Engine atmosphericBudgetEngine() {
        return new Engine(ComponentGrade.BUDGET, EngineModel.ATMOSPHERIC);
    }

    /** Турбо STANDARD двигатель: масса 110–135 кг */
    public static Engine turboStandardEngine() {
        return new Engine(ComponentGrade.STANDARD, EngineModel.TURBOCHARGED);
    }

    /** Гибридный PREMIUM двигатель: масса 135–160 кг, крут. момент 1200–1500 Нм */
    public static Engine hybridPremiumEngine() {
        return new Engine(ComponentGrade.PREMIUM, EngineModel.HYBRID);
    }

    /** BUDGET трансмиссия: maxTorqueRating ≈ 350–665 */
    public static Transmission budgetTransmission() {
        return new Transmission(ComponentGrade.BUDGET);
    }

    /** PREMIUM трансмиссия: maxTorqueRating ≈ 750–1425 */
    public static Transmission premiumTransmission() {
        return new Transmission(ComponentGrade.PREMIUM);
    }

    public static Suspension softSuspension() {
        return new Suspension(ComponentGrade.STANDARD, SuspensionModel.SOFT);
    }

    public static Suspension stiffSuspension() {
        return new Suspension(ComponentGrade.STANDARD, SuspensionModel.STIFF);
    }

    public static Suspension mediumSuspension() {
        return new Suspension(ComponentGrade.STANDARD, SuspensionModel.MEDIUM);
    }

    public static Tires dryTires() {
        return new Tires(ComponentGrade.STANDARD, TireModel.MEDIUM, WeatherType.DRY);
    }

    public static Tires wetTires() {
        return new Tires(ComponentGrade.STANDARD, TireModel.MEDIUM, WeatherType.WET);
    }

    public static Aerodynamics balancedAero() {
        return new Aerodynamics(ComponentGrade.STANDARD, AeroProfile.BALANCED);
    }

    public static Aerodynamics highDownforceAero() {
        return new Aerodynamics(ComponentGrade.PREMIUM, AeroProfile.HIGH_DOWNFORCE);
    }

    // =================== ПОЛНЫЙ СОВМЕСТИМЫЙ НАБОР ===================

    /**
     * Создаёт заведомо совместимый набор:
     * HEAVY_DUTY PREMIUM шасси + ATMOSPHERIC BUDGET двигатель + PREMIUM КПП
     * + MEDIUM подвеска + DRY шины + BALANCED аэро.
     * Гарантия совместимости:
     * - HEAVY_DUTY поддерживает все типы двигателей
     * - Масса ATMOSPHERIC (90-110) << max HEAVY_DUTY PREMIUM (210-270)
     * - PREMIUM КПП выдержит момент BUDGET ATMOSPHERIC
     * - MEDIUM подвеска подходит к любому шасси
     * - BALANCED аэро не требует высокой жёсткости
     */
    public static CarAssembler assembledCar() {
        Chassis ch = heavyPremiumChassis();
        Engine en = atmosphericBudgetEngine();
        Transmission tr = premiumTransmission();
        Suspension su = mediumSuspension();
        Tires ti = dryTires();
        Aerodynamics ae = balancedAero();

        CarAssembler car = new CarAssembler();
        car.setChassis(ch);
        car.setEngine(en);
        car.setTransmission(tr);
        car.setSuspension(su);
        car.setTires(ti);
        car.setComponent(ae);
        return car;
    }

    /**
     * Покупает компоненты и собирает болид через Company.
     * Если сборка не удалась (малая вероятность из-за рандома), повторяет.
     */
    public static CarAssembler assembleCarForCompany(Company company) {
        for (int attempt = 0; attempt < 10; attempt++) {
            Chassis ch = heavyPremiumChassis();
            Engine en = atmosphericBudgetEngine();
            Transmission tr = premiumTransmission();
            Suspension su = mediumSuspension();
            Tires ti = dryTires();
            Aerodynamics ae = balancedAero();

            company.buyComponent(ch);
            company.buyComponent(en);
            company.buyComponent(tr);
            company.buyComponent(su);
            company.buyComponent(ti);
            company.buyComponent(ae);

            CarAssembler car = company.assembleCar(ch, en, tr, su, ti, ae);
            if (car != null) return car;
        }
        return null;
    }

    // =================== ЛЮДИ ===================

    /** Пилот с высокой скоростью, низким корнерингом */
    public static Pilot speedPilot() {
        return new Pilot("Speed Racer", 50000,
                95, 30, 50, 40, 70, 60);
    }

    /** Пилот с высоким корнерингом, низкой скоростью */
    public static Pilot corneringPilot() {
        return new Pilot("Turn Master", 50000,
                30, 95, 50, 40, 30, 60);
    }

    /** Пилот с высоким wetSkill */
    public static Pilot wetPilot() {
        return new Pilot("Rain King", 50000,
                60, 60, 60, 95, 30, 60);
    }

    /** Пилот с низким wetSkill */
    public static Pilot dryOnlyPilot() {
        return new Pilot("Dry Only", 50000,
                60, 60, 60, 10, 30, 60);
    }

    /** Пилот с высокой агрессией */
    public static Pilot aggressivePilot() {
        return new Pilot("Aggressive", 50000,
                60, 60, 60, 50, 95, 60);
    }

    /** Средний пилот */
    public static Pilot averagePilot() {
        return new Pilot("Average Joe", 30000,
                50, 50, 50, 50, 50, 50);
    }

    /** Дешёвый пилот для тестов бюджета */
    public static Pilot cheapPilot() {
        return new Pilot("Cheap", 100,
                50, 50, 50, 50, 50, 50);
    }

    /** Инженер-механик с высоким навыком */
    public static Engineer mechanic(double skill) {
        return new Engineer("Mechanic", 10000, EngineerSpec.MECHANIC, skill);
    }

    /** Инженер-аэродинамик */
    public static Engineer aerodynamicist(double skill) {
        return new Engineer("Aero", 10000, EngineerSpec.AERODYNAMICIST, skill);
    }

    /** Инженер-электронщик */
    public static Engineer electrician(double skill) {
        return new Engineer("Elec", 10000, EngineerSpec.ELECTRICIAN, skill);
    }

    /** Дешёвый инженер для тестов бюджета */
    public static Engineer cheapEngineer() {
        return new Engineer("Cheap Eng", 100, EngineerSpec.MECHANIC, 50);
    }

    // =================== ТРАССЫ ===================

    /** Трасса из одних прямых — идеально для тестирования скорости */
    public static Track straightTrack(WeatherType weather) {
        List<TrackSection> sections = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            sections.add(new TrackSection(SectionType.STRAIGHT, 500, 3));
        }
        return new Track("Прямая трасса", sections, 3, weather);
    }

    /** Трасса из одних поворотов — идеально для тестирования управляемости */
    public static Track turnTrack(WeatherType weather) {
        List<TrackSection> sections = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            sections.add(new TrackSection(SectionType.TURN, 300, 5));
        }
        return new Track("Поворотная трасса", sections, 3, weather);
    }

    /** Трасса с подъёмами */
    public static Track climbTrack(WeatherType weather) {
        List<TrackSection> sections = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            sections.add(new TrackSection(SectionType.CLIMB, 400, 5));
        }
        return new Track("Горная трасса", sections, 2, weather);
    }

    /** Короткая трасса для быстрых тестов (1 круг, 1 секция) */
    public static Track minimalTrack(WeatherType weather) {
        List<TrackSection> sections = List.of(
                new TrackSection(SectionType.STRAIGHT, 200, 3)
        );
        return new Track("Мини-трасса", sections, 1, weather);
    }

    // =================== КОМПАНИЯ ===================

    /** Богатая компания для тестов без ограничений бюджета */
    public static Company richCompany() {
        return new Company("Rich Team", 100_000_000);
    }

    /** Бедная компания для тестов ограничений бюджета */
    public static Company poorCompany() {
        return new Company("Poor Team", 100);
    }
}