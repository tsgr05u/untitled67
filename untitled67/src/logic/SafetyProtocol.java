package logic;

import models.FactoryEquipment;
import java.io.Serializable;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class SafetyProtocol<T extends FactoryEquipment> implements Serializable {
    private static final long serialVersionUID = 1L;

    private String protocolName;
    private Predicate<T> condition;
    private Consumer<T> action;
    private Class<T> equipmentClass;

    public SafetyProtocol(String protocolName, Predicate<T> condition, Consumer<T> action, Class<T> equipmentClass) {
        this.protocolName = protocolName;
        this.condition = condition;
        this.action = action;
        this.equipmentClass = equipmentClass;
    }

    public void apply(FactoryEquipment equipment) {
        if (equipmentClass.isInstance(equipment)) {
            T typedEquipment = equipmentClass.cast(equipment);
            if (condition.test(typedEquipment)) {
                action.accept(typedEquipment);
            }
        }
    }

    public String getProtocolName() { return protocolName; }
}