package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;
import zovauto.auto.utils.TireModel;
import zovauto.auto.utils.WeatherType;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Tires extends Component {
    private TireModel compound;        // SOFT, MEDIUM, HARD
    private double grip;                 // Сцепление
    private WeatherType optimalWeather;    // DRY, WET
    private int durability;           // Долговечность
    private double weight;

    public Tires(ComponentGrade grade, TireModel compound, WeatherType weather) {
        super(grade);
        this.compound = compound;
        this.optimalWeather = weather;
        weight = 40.0;
        generateTireParams();
    }

    private void generateTireParams() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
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

        setPrice(basePrice * getGradeFactor() * weatherMultiplier * (1 + random.nextDouble() * 0.15));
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


    public double getGrip()              { return grip; }
    public int getDurability()           { return durability; }
    public WeatherType getOptimalWeather(){ return optimalWeather; }
    public TireModel getCompound()       { return compound; }
    public double getWeight()            { return weight; }


    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ╔═ %s %s %s Шины ═══════════════════%n", getTireModelStr(), getWeatherTypeStr(), getGradeStr()));
        sb.append(String.format("  ║ Сцепление:        %,.1f%n", grip));
        sb.append(String.format("  ║ Долговечность:    %d кругов%n", durability));
        sb.append(String.format("  ║ Масса:            %,.1f кг%n", weight));
        sb.append(String.format("  ║ Погода:           %s%n", getWeatherTypeStr()));
        sb.append(String.format("  ║ Износ:            %d%%%n", getWear()));
        sb.append(String.format("  ║ Цена:             %,d$%n", getPrice()));
        sb.append(              "  ╚══════════════════════════════════════");
        return sb.toString();
    }
}

