package zovauto.person;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.auto.utils.AeroProfile;
import zovauto.auto.utils.EngineModel;
import zovauto.auto.utils.EngineerSpec;

public class Engineer extends Person {
    private EngineerSpec specialization;
    private double skillLevel; // 0-100

    public Engineer(String name, int salary, EngineerSpec specialization, double skillLevel) {
        super(name, salary);
        this.specialization = specialization;
        this.skillLevel = skillLevel;
    }

    @Override
    public String getRole() {
        return "Инженер";
    }

    public EngineerSpec getSpecialization() {
        return specialization;
    }

    public double getSkillLevel() {
        return skillLevel;
    }

    // ======================= РЕМОНТ (только MECHANIC) =======================

    /**
     * Ремонтирует один компонент.
     * Только MECHANIC умеет чинить.
     * Восстанавливает: skillLevel * 0.5 единиц износа (до 50%).
     *
     * @return количество восстановленного износа, 0 если ремонт невозможен
     */
    public int repairComponent(Component component) {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        if (component == null || component.isDestroyed()) return 0;
        if (component.getWear() == 0) return 0;

        int repairAmount = (int) (skillLevel * 0.5); // макс 50 единиц при skill=100
        int before = component.getWear();
        int newWear = Math.max(0, before - repairAmount);

        component.setWear(newWear);

        return before - newWear;
    }

    /**
     * Полный ремонт болида.
     * @return суммарно восстановленный износ по всем компонентам
     */
    public int repairCar(CarAssembler car) {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        if (car == null || car.isIncomplete()) return 0;

        int total = 0;
        Component[] comps = {
                car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()
        };
        for (Component c : comps) {
            total += repairComponent(c);
        }
        return total;
    }

    // ======================= СНИЖЕНИЕ ШАНСА ИНЦИДЕНТА (MECHANIC) =======================

    /**
     * Механик снижает шанс инцидента во время гонки.
     * Используется в RaceSimulator при проверке отказа компонента.
     * При skill=100 снижает шанс инцидента на 40%.
     *
     * @return коэффициент снижения риска: 0.0 (нет эффекта) — 0.4 (максимум)
     */
    public double getIncidentReductionFactor() {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        return skillLevel / 100.0 * 0.4;
    }

    // ======================= БОНУС К СКОРОСТИ В ПОВОРОТАХ (AERODYNAMICIST) =======================

    /**
     * Аэродинамик настраивает крылья и диффузоры болида.
     * Даёт бонус к скорости на TURN и DESCENT секциях.
     * Дополнительный бонус если профиль HIGH_DOWNFORCE.
     *
     * @param car болид, которому даётся бонус
     * @return бонус к скорости (м/с)
     */
    public double getAeroBonus(CarAssembler car) {
        if (specialization != EngineerSpec.AERODYNAMICIST) return 0;
        if (car == null || car.isIncomplete()) return 0;

        double baseBonus = skillLevel / 100.0 * 3.0; // до 3 м/с

        // Дополнительный бонус если профиль аэро совместим с мастерством
        AeroProfile profile = car.getAerodynamics().getAeroProfile();
        double profileMultiplier = switch (profile) {
            case HIGH_DOWNFORCE -> 1.4; // аэродинамик раскрывает потенциал
            case BALANCED       -> 1.1;
            case LOW_DRAG       -> 0.8; // на низком сопротивлении меньше настраивать
        };

        return baseBonus * profileMultiplier;
    }

    // ======================= БОНУС К МАКСИМАЛЬНОЙ СКОРОСТИ (ELECTRICIAN) =======================

    /**
     * Электронщик настраивает системы управления двигателем,
     * торможение и энергосистему гибрида.
     * Даёт бонус к скорости на STRAIGHT секциях.
     * Дополнительный бонус для гибридных двигателей.
     *
     * @param car болид, которому даётся бонус
     * @return бонус к скорости (м/с)
     */
    public double getElectricBonus(CarAssembler car) {
        if (specialization != EngineerSpec.ELECTRICIAN) return 0;
        if (car == null || car.isIncomplete()) return 0;

        double baseBonus = skillLevel / 100.0 * 3.0; // до 3 м/с

        // Гибридный двигатель выигрывает больше от электронщика
        EngineModel model = car.getEngine().getEngineModel();
        double engineMultiplier = switch (model) {
            case HYBRID      -> 1.5; // электронщик раскрывает потенциал гибрида
            case TURBOCHARGED -> 1.1;
            case ATMOSPHERIC  -> 0.7; // меньше электроники — меньше эффект
        };

        return baseBonus * engineMultiplier;
    }

    // ======================= ОБЩИЙ БОНУС К ГОНКЕ =======================

    /**
     * Универсальный метод, который возвращает суммарный бонус инженера
     * для данной секции трассы и болида.
     * Используется в RaceSimulator.
     */
    public double getRaceBonusForSection(
            CarAssembler car,
            zovauto.auto.utils.SectionType sectionType,
            zovauto.auto.utils.WeatherType weather) {

        return switch (specialization) {
            case MECHANIC -> getMechanicRaceBonus(weather);
            case AERODYNAMICIST -> getAerodynamicistSectionBonus(car, sectionType);
            case ELECTRICIAN -> getElectricianSectionBonus(car, sectionType);
        };
    }

    /**
     * Механик в гонке: бонус за надёжность болида (уменьшение потерь из-за износа).
     * В плохую погоду роль механика растёт.
     */
    private double getMechanicRaceBonus(zovauto.auto.utils.WeatherType weather) {
        double base = skillLevel / 100.0 * 1.5; // до 1.5 м/с
        if (weather == zovauto.auto.utils.WeatherType.WET) {
            base *= 1.3; // в дождь надёжность важнее
        }
        return base;
    }

    /**
     * Аэродинамик в гонке: максимален в поворотах и на спусках.
     * На прямых его эффект минимален.
     */
    private double getAerodynamicistSectionBonus(CarAssembler car, zovauto.auto.utils.SectionType type) {
        double aeroBonus = getAeroBonus(car);
        return switch (type) {
            case TURN    -> aeroBonus * 1.0;  // главная секция аэро
            case DESCENT -> aeroBonus * 0.7;  // тоже важна прижимная сила
            case CLIMB   -> aeroBonus * 0.3;  // небольшой эффект
            case STRAIGHT -> aeroBonus * 0.1; // почти не помогает на прямых
        };
    }

    /**
     * Электронщик в гонке: максимален на прямых.
     * На поворотах его эффект минимален.
     */
    private double getElectricianSectionBonus(CarAssembler car, zovauto.auto.utils.SectionType type) {
        double elecBonus = getElectricBonus(car);
        return switch (type) {
            case STRAIGHT -> elecBonus * 1.0;  // главная секция электронщика
            case CLIMB    -> elecBonus * 0.7;  // тяга на подъёме
            case DESCENT  -> elecBonus * 0.3;  // торможение двигателем
            case TURN     -> elecBonus * 0.1;  // почти не помогает в поворотах
        };
    }

    @Override
    public String toString() {
        return String.format("Инженер %s [%s] | навык: %.0f | %d$",
                getName(), specialization, skillLevel, getSalary());
    }
}