package zovauto.auto.tires;

import zovauto.auto.chassis.Chassis;
import zovauto.auto.component.Component;
import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.TireModel;
import zovauto.auto.utils.WeatherType;

import java.util.Random;

public class Tires extends Component {
    private TireModel compound;        // SOFT, MEDIUM, HARD
    private double grip;                 // Сцепление
    private WeatherType optimalWeather;    // DRY, WET
    private int durability;           // Долговечность
    private double weight;

    public Tires(ComponentGrade grade, TireModel compound, WeatherType weather, Random random) {
        super(grade);
        this.compound = compound;
        this.optimalWeather = weather;
        weight = 40.0;
        generateTireParams(random);
    }

    private void generateTireParams(Random random) {
        // Базовые характеристики по типу компаунда
        switch (compound) {
            case SOFT:
                grip = random.nextDouble(85, 100) * getGradeFactor(); // +20% бонус включён
                durability = (int) (random.nextDouble(12, 18) * getGradeFactor()); // ~15 кругов
                break;

            case MEDIUM:
                grip = random.nextDouble(70, 85) * getGradeFactor(); // нейтральный
                durability = (int) (random.nextDouble(25, 35) * getGradeFactor()); // ~30 кругов
                break;

            case HARD:
                grip = random.nextDouble(55, 70) * getGradeFactor(); // -15% штраф включён
                durability = (int) (random.nextDouble(45, 55) * getGradeFactor()); // ~50 кругов
                break;
        }

        // Погода влияет на цену
        double weatherMultiplier = (optimalWeather == WeatherType.WET) ? 1.3 : 1.0;

        // Цена за комплект
        double basePrice = (compound == TireModel.SOFT) ? 15_000 :
                ((compound == TireModel.MEDIUM) ? 12_000 : 10_000);
        price = basePrice * getGradeFactor() * weatherMultiplier * (1 + random.nextDouble() * 0.15);
    }

    @Override
    public String getType() {
        return "Tires";
    }

    @Override
    public String toString(){
        return getTireModelStr()+ " " + getWeatherTypeStr() + " " + getGradeStr() + " " + getType() + " " + getWear() + "% " + getPrice() + "$";
    }

    public String getTireModelStr(){
        return switch (compound){
            case SOFT -> "Soft";
            case MEDIUM -> "Medium";
            case HARD -> "Hard";
        };
    }

    public String getWeatherTypeStr(){
        return switch (optimalWeather){
            case WET -> "Wet";
            case DRY -> "Dry";
        };
    }

    public void degrade(int laps) {
        // Деградация зависит от типа резины
        int degradationRate = switch(compound) {
            case SOFT -> 5;
            case MEDIUM -> 3;
            case HARD -> 2;
        };
        increaseWear(degradationRate * laps);
    }

}

