package logic;

import models.FactoryEquipment;
import java.io.*;
import java.util.*;
import java.util.stream.Stream;

public class FactoryManager implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String STATE_FILE = "factory_state.dat";

    private Map<String, List<FactoryEquipment>> workshops = new HashMap<>();
    private List<SafetyProtocol<? extends FactoryEquipment>> protocols = new ArrayList<>();

    public void addEquipment(String workshopName, FactoryEquipment equipment) {
        workshops.computeIfAbsent(workshopName, k -> new ArrayList<>()).add(equipment);
    }

    public void addProtocol(SafetyProtocol<? extends FactoryEquipment> protocol) {
        protocols.add(protocol);
    }

    public FactoryEquipment getEquipmentById(String id) {
        return workshops.values().stream()
                .flatMap(Collection::stream)
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void applyAllProtocols() {
        for (List<FactoryEquipment> equipmentList : workshops.values()) {
            for (FactoryEquipment equipment : equipmentList) {
                for (SafetyProtocol<? extends FactoryEquipment> protocol : protocols) {
                    protocol.apply(equipment);
                }
            }
        }
    }

    public Stream<FactoryEquipment> getAnalyticsStream() {
        return workshops.values().stream()
                .flatMap(Collection::stream);
    }

    public Map<String, List<FactoryEquipment>> getWorkshops() { return workshops; }

    // ===== Бонус: сериализация =====
    public void saveState() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STATE_FILE))) {
            oos.writeObject(this);
            System.out.println("✓ Состояние сохранено в " + STATE_FILE);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    public static FactoryManager loadState() {
        File file = new File(STATE_FILE);
        if (!file.exists()) {
            return new FactoryManager();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            FactoryManager loaded = (FactoryManager) ois.readObject();
            System.out.println("✓ Состояние загружено из " + STATE_FILE);
            return loaded;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки, создан пустой завод: " + e.getMessage());
            return new FactoryManager();
        }
    }
}