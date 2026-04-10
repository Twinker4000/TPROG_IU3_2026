package zovauto.weapon;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public abstract class Weapon implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final WeaponType type;
    private final double damage;     // влияет на шанс попадания
    private final double weight;     // ограничение по массе болида
    private final double accuracy;   // базовый шанс попадания 0.0–1.0
    private final int price;

    protected Weapon(String name, WeaponType type,
                     double damage, double weight, double accuracy, int price) {
        this.id       = UUID.randomUUID().toString();
        this.name     = name;
        this.type     = type;
        this.damage   = damage;
        this.weight   = weight;
        this.accuracy = accuracy;
        this.price    = price;
    }

    public String getId()       { return id; }
    public String getName()     { return name; }
    public WeaponType getType() { return type; }
    public double getDamage()   { return damage; }
    public double getWeight()   { return weight; }
    public double getAccuracy() { return accuracy; }
    public int getPrice()       { return price; }

    @Override
    public String toString() {
        return String.format("%s [%s] | урон:%.1f | точность:%.0f%% | вес:%.1f кг | %,d$",
                name, type, damage, accuracy * 100, weight, price);
    }

    public abstract String toDetailedString();
}