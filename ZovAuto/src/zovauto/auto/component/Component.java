package zovauto.auto.component;

import zovauto.auto.utils.ComponentGrade;

import java.util.UUID;

public abstract class Component {
    protected String id;             // Идентификатор детали
    protected double price;          // Цена
    protected ComponentGrade grade;    // BUDGET, STANDARD, PREMIUM
    protected int wear;                // Износ (0-100%)
    protected boolean isDestroyed;     // Статус разрушения

    public abstract String getType(); // Абстрактный метод для типа компонента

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

    public String getId() {
        return id;
    }

    public int getPrice() {
        return (int)(price * (1 - wear / 100));
    }

    public int getWear() {
        return wear;
    }

    public double getGradeFactor(){
//        return switch(grade) {
//            case BUDGET -> 0.7;
//            case STANDARD -> 1.0;
//            case PREMIUM -> 1.5;
//        };
        return grade.getFactor();
    }

    public String getGradeStr() {
//        return switch(grade) {
//            case BUDGET -> "Budget";
//            case STANDARD -> "Standard";
//            case PREMIUM -> "Premium";
//        };
        return grade.getString();
    }
}
