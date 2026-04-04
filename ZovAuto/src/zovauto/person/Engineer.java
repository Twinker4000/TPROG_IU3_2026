package zovauto.person;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.auto.utils.AeroProfile;
import zovauto.auto.utils.EngineModel;
import zovauto.auto.utils.EngineerSpec;
import zovauto.company.Company;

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

    //  РЕМОНТ (только MECHANIC) 
    //  Восстанавливает: skillLevel * 0.5 единиц износа (до 50%).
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

    // Полный ремонт болида.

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

    //  СНИЖЕНИЕ ШАНСА ИНЦИДЕНТА (MECHANIC) 
    //  При skill=100 снижает шанс инцидента на 40%.

    public double getIncidentReductionFactor() {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        return skillLevel / 100.0 * 0.4 * (isCursed() ? -1 : 1);
    }

    //  БОНУС К СКОРОСТИ В ПОВОРОТАХ (AERODYNAMICIST) 
    //  Даёт бонус к скорости на TURN и DESCENT секциях.
    //  Дополнительный бонус если профиль HIGH_DOWNFORCE.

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

        return baseBonus * profileMultiplier * (isCursed() ? -1 : 1) ;
    }

    //  БОНУС К МАКСИМАЛЬНОЙ СКОРОСТИ (ELECTRICIAN) 
    //  Даёт бонус к скорости на STRAIGHT секциях.
    //  Дополнительный бонус для гибридных двигателей.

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

        return baseBonus * engineMultiplier * (isCursed() ? -1 : 1);
    }

    //  ОБЩИЙ БОНУС К ГОНКЕ 

    public double getRaceBonusForSection(
            CarAssembler car,
            zovauto.auto.utils.SectionType sectionType,
            zovauto.auto.utils.WeatherType weather) {

        return switch (specialization) {
            case MECHANIC -> getMechanicRaceBonus(weather);
            case AERODYNAMICIST -> getAerodynamicistSectionBonus(car, sectionType);
            case ELECTRICIAN -> getElectricianSectionBonus(car, sectionType);
        } * (isCursed() ? -1 : 1);
    }

    // Бонус Механика в гонке:
    // бонус за надёжность болида и погоду.

    private double getMechanicRaceBonus(zovauto.auto.utils.WeatherType weather) {
        double base = skillLevel / 100.0 * 1.5; // до 1.5 м/с
        if (weather == zovauto.auto.utils.WeatherType.WET) {
            base *= 1.3; // в дождь надёжность важнее
        }
        return isCursed() ? -base : base;
    }

    // Бонус Аэродинамика в гонке

    private double getAerodynamicistSectionBonus(CarAssembler car, zovauto.auto.utils.SectionType type) {
        double aeroBonus = getAeroBonus(car);
        double bonus =  switch (type) {
            case TURN    -> aeroBonus;        // главная секция
            case DESCENT -> aeroBonus * 0.7;  // тоже важна прижимная сила
            case CLIMB   -> aeroBonus * 0.3;  // небольшой эффект
            case STRAIGHT -> aeroBonus * 0.1; // почти не помогает на прямых
        };
        return isCursed() ? -bonus : bonus;
    }

    // Бонус Электронщика в гонке:

    private double getElectricianSectionBonus(CarAssembler car, zovauto.auto.utils.SectionType type) {
        double elecBonus = getElectricBonus(car);
        double bonus = switch (type) {
            case STRAIGHT -> elecBonus;        // главная секция электронщика
            case CLIMB    -> elecBonus * 0.7;  // тяга на подъёме
            case DESCENT  -> elecBonus * 0.3;  // торможение двигателем
            case TURN     -> elecBonus * 0.1;  // почти не помогает в поворотах
        };
        return isCursed() ? -bonus : bonus;
    }

    @Override
    public String toString() {
        String curse = isCursed() ? " [ПРОКЛЯТ]" : "";
        return String.format("%s %s %s| навык: %.0f | %d$", specialization,
                getName(), curse, skillLevel, getSalary());
    }

    

    // ======================= РАСЧЁТ СТОИМОСТИ РЕМОНТА =======================


    // Рассчитывает стоимость ремонта одного компонента БЕЗ его выполнения.
    // Стоимость = (цена_после − цена_до) / 2.
    public int calculateRepairCost(Component component) {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        if (component == null || component.isDestroyed()) return 0;
        if (component.getWear() == 0) return 0;

        int repairAmount = (int) (skillLevel * 0.5);
        int currentWear = component.getWear();
        int newWear = Math.max(0, currentWear - repairAmount);

        // Если износ не изменится — ремонт бесплатен (и бесполезен)
        if (newWear == currentWear) return 0;

        int priceBefore = component.getPriceAtWear(currentWear);
        int priceAfter = component.getPriceAtWear(newWear);
        int restoredValue = priceAfter - priceBefore;

        return Math.max(0, restoredValue / 2);
    }

    // Рассчитывает суммарную стоимость ремонта всех компонентов болида.

    public int calculateCarRepairCost(CarAssembler car) {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        if (car == null || car.isIncomplete()) return 0;

        int total = 0;
        Component[] comps = {
                car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()
        };
        for (Component c : comps) {
            total += calculateRepairCost(c);
        }
        return total;
    }

    // Выполняет ремонт компонента. Возвращает стоимость ремонта.
    // Ремонт не выполняется, если передана компания с недостаточным бюджетом.

    public int repairComponentPaid(Component component, Company company) {
        int cost = calculateRepairCost(component);

        // Если есть компания и не хватает денег — отказ
        if (company != null && cost > 0 && !company.canAfford(cost)) {
            return -1; // сигнал: недостаточно средств
        }

        // Выполняем ремонт
        int repaired = repairComponent(component);
        if (repaired == 0) return 0;

        // Списываем деньги
        if (company != null && cost > 0) {
            company.deductBudget(cost);
        }

        return cost;
    }
}