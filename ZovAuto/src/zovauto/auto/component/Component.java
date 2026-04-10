package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public abstract class Component implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;             // Идентификатор детали
    private double price;          // Цена
    private ComponentGrade grade;    // BUDGET, STANDARD, PREMIUM
    private int wear;                // Износ (0-100%)
    private boolean isDestroyed;     // Статус разрушения

    public abstract String getType(); // Абстрактный метод для типа компонента

    public abstract String toDetailedString();

    public Component(ComponentGrade grade){
        this.id = UUID.randomUUID().toString();
        this.grade = grade;
        repair();
    }

    public void increaseWear(int amount) {
        wear = Math.min(100, wear + Math.abs(amount));
    }

    public boolean needsMaintenance() {
        return wear > 50;
    }

    public void repair(){
        wear = 0;
    }

    public void setWear(int wear) {
        this.wear = Math.clamp(wear, 0, 100);
    }

    public void destroy() {
        this.wear = 100;
        this.isDestroyed = true;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public String getId() {
        return id;
    }

    public int getPrice(){
        return (int)price;
    }
    public int getPriceWithWear() {
        return (int)(price * (1.0 - wear / 100.0));
    }
    public int getPriceAtWear(int wearLevel) {
        return (int) (price * (1.0 - wearLevel / 100.0));
    }

    protected void setPrice(double price){
        this.price = price;
    }

    public int getWear() {
        return wear;
    }

    public double getGradeFactor(){
        return grade.getFactor();
    }

    public String getGradeStr() {
        return grade.toString();
    }
}
