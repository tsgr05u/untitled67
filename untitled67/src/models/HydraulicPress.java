package models;

public class HydraulicPress extends FactoryEquipment {
    private static final long serialVersionUID = 1L;
    private double pressure;  // давление в МПа

    public HydraulicPress(String id, String name, double temperature, double pressure) {
        super(id, name, temperature);
        this.pressure = pressure;
    }

    public double getPressure() { return pressure; }
    public void setPressure(double pressure) { this.pressure = pressure; }

    @Override
    public String getDetails() {
        return String.format("HydraulicPress[%s, %s] pressure=%.1fMPa, temp=%.1f°C, status=%s",
                id, name, pressure, temperature, status ? "WORKING" : "STOPPED");
    }
}