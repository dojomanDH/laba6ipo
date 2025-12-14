package com.sto;

import com.sto.models.*;
import com.sto.services.ExcelReportService;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args) {
        System.out.println("=== Система формирования отчетов для СТО ===\n");

        // Создание тестовых данных
        List<Order> testData = createTestData();
        ExcelReportService reportService = new ExcelReportService();

        // Создание директории для отчетов
        String reportsDirectory = System.getProperty("user.dir") + File.separator + "Reports";
        File reportsDir = new File(reportsDirectory);
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        try {
            // 1. Создание отчета о заказе на ремонт
            System.out.println("1. Создание отчета о заказе на ремонт...");
            String orderReportPath = reportsDirectory + File.separator + 
                    "OrderReport_" + testData.get(0).getOrderNumber() + ".xlsx";
            reportService.createOrderReport(testData.get(0), orderReportPath);
            System.out.println("   Отчет сохранен: " + orderReportPath + "\n");

            // 2. Создание талона на обслуживание
            System.out.println("2. Создание талона на обслуживание...");
            String ticketPath = reportsDirectory + File.separator + 
                    "ServiceTicket_" + testData.get(0).getOrderNumber() + ".xlsx";
            reportService.createServiceTicket(testData.get(0), ticketPath);
            System.out.println("   Талон сохранен: " + ticketPath + "\n");

            // 3. Создание отчета со списком заказов
            System.out.println("3. Создание отчета со списком заказов...");
            LocalDateTime startDate = LocalDateTime.now().minusDays(30);
            LocalDateTime endDate = LocalDateTime.now();
            String ordersListPath = reportsDirectory + File.separator + 
                    "OrdersList_" + startDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + 
                    "_" + endDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            reportService.createOrdersListReport(testData, startDate, endDate, ordersListPath);
            System.out.println("   Отчет сохранен: " + ordersListPath + "\n");

            // 4. Создание отчета о запчастях на складе
            System.out.println("4. Создание отчета о запчастях на складе...");
            List<Part> parts = createTestParts();
            String partsReportPath = reportsDirectory + File.separator + 
                    "PartsReport_" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            reportService.createPartsReport(parts, partsReportPath);
            System.out.println("   Отчет сохранен: " + partsReportPath + "\n");

            System.out.println("Все отчеты успешно созданы!");
            System.out.println("Отчеты находятся в папке: " + reportsDirectory);
        } catch (Exception ex) {
            System.err.println("Ошибка при создании отчетов: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Создание тестовых данных для демонстрации
     */
    private static List<Order> createTestData() {
        List<Client> clients = new ArrayList<>();
        clients.add(new Client(1, "Иванов Иван Иванович", "+7 (999) 123-45-67", 
                "ivanov@mail.ru", "г. Москва, ул. Ленина, д. 10"));
        clients.add(new Client(2, "Петров Петр Петрович", "+7 (999) 234-56-78", 
                "petrov@mail.ru", "г. Москва, ул. Пушкина, д. 20"));
        clients.add(new Client(3, "Сидоров Сидор Сидорович", "+7 (999) 345-67-89", 
                "sidorov@mail.ru", "г. Москва, ул. Гагарина, д. 30"));

        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new Vehicle(1, "Toyota", "Camry", "А123БВ777", 2020, "JT2BF28K0X0123456"));
        vehicles.add(new Vehicle(2, "BMW", "X5", "В456ГД777", 2019, "WBAFR9C50DD123456"));
        vehicles.add(new Vehicle(3, "Mercedes-Benz", "C-Class", "С789ЕЖ777", 2021, "WDD2050011A123456"));

        List<Service> services = new ArrayList<>();
        services.add(new Service(1, "Замена масла", "Замена моторного масла и масляного фильтра", 
                new BigDecimal("2500.00"), 30));
        services.add(new Service(2, "Диагностика двигателя", "Полная компьютерная диагностика двигателя", 
                new BigDecimal("3500.00"), 60));
        services.add(new Service(3, "Замена тормозных колодок", "Замена передних и задних тормозных колодок", 
                new BigDecimal("4500.00"), 90));

        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee(1, "Смирнов Алексей Викторович", "Мастер-диагност", 
                "+7 (999) 111-22-33", "Диагностика и ремонт двигателей"));
        employees.add(new Employee(2, "Кузнецов Дмитрий Сергеевич", "Мастер", 
                "+7 (999) 222-33-44", "ТО и замена расходных материалов"));
        employees.add(new Employee(3, "Попов Андрей Николаевич", "Мастер", 
                "+7 (999) 333-44-55", "Ремонт тормозной системы"));

        List<Order> orders = new ArrayList<>();
        orders.add(new Order(1, "ORD-2024-001", LocalDateTime.now().minusDays(5), 
                clients.get(0), vehicles.get(0), services.get(0), employees.get(1), 
                new BigDecimal("2500.00"), "Выполнено", 
                "Клиент доволен качеством обслуживания", LocalDateTime.now().minusDays(4)));
        
        orders.add(new Order(2, "ORD-2024-002", LocalDateTime.now().minusDays(3), 
                clients.get(1), vehicles.get(1), services.get(1), employees.get(0), 
                new BigDecimal("3500.00"), "В работе", 
                "Обнаружены незначительные проблемы с системой зажигания", null));
        
        orders.add(new Order(3, "ORD-2024-003", LocalDateTime.now().minusDays(1), 
                clients.get(2), vehicles.get(2), services.get(2), employees.get(2), 
                new BigDecimal("4500.00"), "Принят", 
                "Заказ принят, ожидается начало работ", null));

        return orders;
    }

    /**
     * Создание тестовых данных о запчастях для демонстрации
     */
    private static List<Part> createTestParts() {
        List<Part> parts = new ArrayList<>();
        
        parts.add(new Part(1L, "Масляный фильтр", "Фильтр для моторного масла", "MF-001", 
                new BigDecimal("850.00"), 15, "MANN"));
        parts.add(new Part(2L, "Воздушный фильтр", "Фильтр очистки воздуха", "AF-002", 
                new BigDecimal("1200.00"), 8, "Bosch"));
        parts.add(new Part(3L, "Тормозные колодки передние", "Колодки для передних тормозов", "BK-101", 
                new BigDecimal("3500.00"), 3, "Brembo"));
        parts.add(new Part(4L, "Тормозные колодки задние", "Колодки для задних тормозов", "BK-102", 
                new BigDecimal("2800.00"), 5, "Brembo"));
        parts.add(new Part(5L, "Свечи зажигания", "Комплект свечей зажигания (4 шт.)", "SP-201", 
                new BigDecimal("2500.00"), 12, "NGK"));
        parts.add(new Part(6L, "Ремень ГРМ", "Ремень газораспределительного механизма", "TB-301", 
                new BigDecimal("4500.00"), 6, "Gates"));
        parts.add(new Part(7L, "Аккумулятор", "Аккумуляторная батарея 12V 60Ah", "BAT-401", 
                new BigDecimal("8500.00"), 4, "Varta"));
        parts.add(new Part(8L, "Амортизатор передний", "Амортизатор передней подвески", "SH-501", 
                new BigDecimal("12000.00"), 2, "Monroe"));
        parts.add(new Part(9L, "Шина летняя 205/55 R16", "Летняя шина", "TY-601", 
                new BigDecimal("4500.00"), 20, "Michelin"));
        parts.add(new Part(10L, "Щетки стеклоочистителя", "Комплект щеток стеклоочистителя", "WB-701", 
                new BigDecimal("1200.00"), 10, "Bosch"));
        parts.add(new Part(11L, "Лампа ближнего света H7", "Галогенная лампа H7", "BL-801", 
                new BigDecimal("800.00"), 25, "Osram"));
        parts.add(new Part(12L, "Тормозная жидкость DOT-4", "Тормозная жидкость 1 литр", "BF-901", 
                new BigDecimal("650.00"), 18, "Castrol"));
        parts.add(new Part(13L, "Антифриз G12", "Охлаждающая жидкость 5 литров", "AF-1001", 
                new BigDecimal("1800.00"), 7, "Mobil"));
        parts.add(new Part(14L, "Стартер", "Электростартер", "ST-1101", 
                new BigDecimal("15000.00"), 1, "Bosch"));
        parts.add(new Part(15L, "Генератор", "Автомобильный генератор", "GN-1201", 
                new BigDecimal("18000.00"), 2, "Valeo"));

        return parts;
    }
}

