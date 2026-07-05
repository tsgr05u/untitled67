package models;

import interfaces.Operatable;
import java.io.Serializable;

public abstract class FactoryEquipment implements Operatable, Serializable {
    private static final long serialVersionUID = 1L;

    protected String id;
    protected String name;
    protected boolean status;        // true = работает
    protected double temperature;    // текущая температура в °C

    public FactoryEquipment(String id, String name, double temperature) {
        this.id = id;
        this.name = name;
        this.temperature = temperature;
        this.status = false;
    }

    public abstract String getDetails();

    @Override
    public void startWork() {
        status = true;
    }

    @Override
    public void stopWork() {
        status = false;
    }

    @Override
    public boolean isWorking() {
        return status;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public boolean getStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
}