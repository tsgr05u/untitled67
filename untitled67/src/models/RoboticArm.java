package models;

public class RoboticArm extends FactoryEquipment {
    private static final long serialVersionUID = 1L;
    private double currentPayload;  // удерживаемая нагрузка в кг

    public RoboticArm(String id, String name, double temperature, double currentPayload) {
        super(id, name, temperature);
        this.currentPayload = currentPayload;
    }

    public double getCurrentPayload() { return currentPayload; }
    public void setCurrentPayload(double currentPayload) { this.currentPayload = currentPayload; }

    @Override
    public String getDetails() {
        return String.format("RoboticArm[%s, %s] payload=%.1fkg, temp=%.1f°C, status=%s",
                id, name, currentPayload, temperature, status ? "WORKING" : "STOPPED");
    }
}