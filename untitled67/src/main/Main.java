package main;

import logic.SafetyProtocol;
import logic.FactoryManager;
import models.*;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FactoryManager manager = FactoryManager.loadState();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========== УМНЫЙ ЗАВОД ==========");
            System.out.println("1. Добавить оборудование в цех");
            System.out.println("2. Запустить/остановить оборудование");
            System.out.println("3. Добавить базовый протокол «Сброс фантомного нагрева»");
            System.out.println("4. Добавить протокол контроля (Вариант 1)");
            System.out.println("5. Запустить проверку всех протоколов");
            System.out.println("6. Аналитика (есть ли оборудование с temp > 150°C)");
            System.out.println("7. Сохранить состояние");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> addEquipmentFlow(manager, scanner);
                case "2" -> toggleEquipmentFlow(manager, scanner);
                case "3" -> addPhantomHeatingProtocol(manager);
                case "4" -> addVariant1Protocol(manager);
                case "5" -> {
                    manager.applyAllProtocols();
                    System.out.println("✓ Все протоколы выполнены.");
                }
                case "6" -> runAnalytics(manager);
                case "7" -> manager.saveState();
                case "0" -> {
                    manager.saveState();
                    running = false;
                    System.out.println("До свидания!");
                }
                default -> System.out.println("Неверный пункт.");
            }
        }
    }

    private static void addEquipmentFlow(FactoryManager manager, Scanner sc) {
        System.out.print("Тип оборудования (1-роборука, 2-конвейер, 3-пресс): ");
        String type = sc.nextLine();
        System.out.print("ID: ");
        String id = sc.nextLine();
        System.out.print("Имя: ");
        String name = sc.nextLine();
        System.out.print("Цех: ");
        String workshop = sc.nextLine();
        System.out.print("Начальная температура (°C): ");
        double temp = Double.parseDouble(sc.nextLine());

        FactoryEquipment equipment;
        switch (type) {
            case "1" -> {
                System.out.print("Текущая нагрузка (кг): ");
                double payload = Double.parseDouble(sc.nextLine());
                equipment = new RoboticArm(id, name, temp, payload);
            }
            case "2" -> {
                System.out.print("Скорость (м/с): ");
                double speed = Double.parseDouble(sc.nextLine());
                equipment = new ConveyorBelt(id, name, temp, speed);
            }
            case "3" -> {
                System.out.print("Давление (МПа): ");
                double pressure = Double.parseDouble(sc.nextLine());
                equipment = new HydraulicPress(id, name, temp, pressure);
            }
            default -> { System.out.println("Неверный тип."); return; }
        }
        manager.addEquipment(workshop, equipment);
        System.out.println("✓ Оборудование добавлено в цех «" + workshop + "».");
    }

    private static void toggleEquipmentFlow(FactoryManager manager, Scanner sc) {
        System.out.print("ID оборудования: ");
        String id = sc.nextLine();
        FactoryEquipment e = manager.getEquipmentById(id);
        if (e == null) { System.out.println("Оборудование не найдено."); return; }
        if (e.isWorking()) e.stopWork(); else e.startWork();
        System.out.println("✓ " + e.getName() + " → " + (e.isWorking() ? "РАБОТАЕТ" : "ОСТАНОВЛЕНО"));
    }

    private static void addPhantomHeatingProtocol(FactoryManager manager) {
        SafetyProtocol<FactoryEquipment> phantom = new SafetyProtocol<>(
                "Сброс фантомного нагрева",
                e -> !e.isWorking() && e.getTemperature() > 20.0,
                e -> e.setTemperature(20.0),
                FactoryEquipment.class
        );
        manager.addProtocol(phantom);
        System.out.println("✓ Протокол «Сброс фантомного нагрева» добавлен.");
    }

    // ===== Пункт 4: индивидуальный протокол (Вариант 1) =====
    // «Перегрев робота»: если RoboticArm работает и temperature > 85.0 → остановить
    private static void addVariant1Protocol(FactoryManager manager) {
        SafetyProtocol<RoboticArm> overheating = new SafetyProtocol<>(
                "Перегрев робота",
                arm -> arm.isWorking() && arm.getTemperature() > 85.0,
                arm -> {
                    arm.stopWork();
                    System.out.println("  ⚠ Робо-рука «" + arm.getName() + "» остановлена (перегрев).");
                },
                RoboticArm.class
        );
        manager.addProtocol(overheating);
        System.out.println("✓ Протокол «Перегрев робота» добавлен.");
    }
    
    private static void runAnalytics(FactoryManager manager) {
        boolean hasOverheat = manager.getAnalyticsStream()
                .anyMatch(e -> e.getTemperature() > 150.0);

        System.out.println("\n--- Аналитика: перегрев оборудования ---");
        if (hasOverheat) {
            System.out.println("ВНИМАНИЕ: На заводе есть оборудование с температурой свыше 150°C!");
        } else {
            System.out.println("Все агрегаты в безопасном температурном режиме.");
        }
    }
}