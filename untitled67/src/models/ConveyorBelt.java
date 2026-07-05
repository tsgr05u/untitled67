package models;

public class ConveyorBelt extends FactoryEquipment {
    private static final long serialVersionUID = 1L;
    private double speed;  // скорость в м/с

    public ConveyorBelt(String id, String name, double temperature, double speed) {
        super(id, name, temperature);
        this.speed = speed;
    }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    @Override
    public String getDetails() {
        return String.format("ConveyorBelt[%s, %s] speed=%.1fm/s, temp=%.1f°C, status=%s",
                id, name, speed, temperature, status ? "WORKING" : "STOPPED");
    }
}