package com.sto.controller;

import com.sto.dto.OrderFormDTO;
import com.sto.dto.PartFormDTO;
import com.sto.models.*;
import com.sto.services.ExcelReportService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ReportController {

    private final ExcelReportService reportService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public ReportController(ExcelReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    // Форма для создания отчета о заказе
    @GetMapping("/reports/order-form")
    public String showOrderForm(Model model) {
        model.addAttribute("orderForm", new OrderFormDTO());
        return "order-form";
    }

    @PostMapping("/reports/order")
    public ResponseEntity<Resource> generateOrderReport(@ModelAttribute OrderFormDTO orderForm) {
        try {
            Order order = convertToOrder(orderForm);
            
            String fileName = "OrderReport_" + order.getOrderNumber() + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
            
            reportService.createOrderReport(order, filePath);
            
            File file = new File(filePath);
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Форма для создания талона
    @GetMapping("/reports/ticket-form")
    public String showTicketForm(Model model) {
        model.addAttribute("orderForm", new OrderFormDTO());
        return "ticket-form";
    }

    @PostMapping("/reports/ticket")
    public ResponseEntity<Resource> generateTicket(@ModelAttribute OrderFormDTO orderForm) {
        try {
            Order order = convertToOrder(orderForm);
            
            String fileName = "ServiceTicket_" + order.getOrderNumber() + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
            
            reportService.createServiceTicket(order, filePath);
            
            File file = new File(filePath);
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Форма для добавления запчастей
    @GetMapping("/reports/parts-form")
    public String showPartsForm(Model model) {
        model.addAttribute("partForm", new PartFormDTO());
        return "parts-form";
    }

    @PostMapping("/reports/parts")
    public ResponseEntity<Resource> generatePartsReport(@RequestParam(required = false) List<String> partNames,
                                                        @RequestParam(required = false) List<String> partDescriptions,
                                                        @RequestParam(required = false) List<String> partNumbers,
                                                        @RequestParam(required = false) List<BigDecimal> partPrices,
                                                        @RequestParam(required = false) List<Integer> stockQuantities,
                                                        @RequestParam(required = false) List<String> manufacturers) {
        try {
            List<Part> parts = new ArrayList<>();
            
            if (partNames != null && !partNames.isEmpty()) {
                for (int i = 0; i < partNames.size(); i++) {
                    if (partNames.get(i) != null && !partNames.get(i).trim().isEmpty()) {
                        Part part = new Part();
                        part.setId((long) (i + 1));
                        part.setName(partNames.get(i));
                        part.setDescription(i < partDescriptions.size() ? partDescriptions.get(i) : null);
                        part.setPartNumber(i < partNumbers.size() ? partNumbers.get(i) : null);
                        part.setPrice(i < partPrices.size() ? partPrices.get(i) : BigDecimal.ZERO);
                        part.setStockQuantity(i < stockQuantities.size() ? stockQuantities.get(i) : 0);
                        part.setManufacturer(i < manufacturers.size() ? manufacturers.get(i) : null);
                        parts.add(part);
                    }
                }
            }
            
            // Если нет данных, используем тестовые
            if (parts.isEmpty()) {
                parts = createTestParts();
            }
            
            String fileName = "PartsReport_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
            
            reportService.createPartsReport(parts, filePath);
            
            File file = new File(filePath);
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/reports/orders-list")
    public ResponseEntity<Resource> generateOrdersListReport() {
        try {
            List<Order> orders = createTestOrders();
            LocalDateTime startDate = LocalDateTime.now().minusDays(30);
            LocalDateTime endDate = LocalDateTime.now();
            
            String fileName = "OrdersList_" + startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + 
                    "_" + endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
            
            reportService.createOrdersListReport(orders, startDate, endDate, filePath);
            
            File file = new File(filePath);
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Вспомогательные методы
    private Order convertToOrder(OrderFormDTO dto) {
        Client client = new Client(1, 
                dto.getClientFullName() != null ? dto.getClientFullName() : "Не указано",
                dto.getClientPhone() != null ? dto.getClientPhone() : "",
                dto.getClientEmail() != null ? dto.getClientEmail() : "",
                dto.getClientAddress() != null ? dto.getClientAddress() : "");
        
        Vehicle vehicle = new Vehicle(1,
                dto.getVehicleBrand() != null ? dto.getVehicleBrand() : "Не указано",
                dto.getVehicleModel() != null ? dto.getVehicleModel() : "",
                dto.getVehicleLicensePlate() != null ? dto.getVehicleLicensePlate() : "",
                dto.getVehicleYear() != null ? dto.getVehicleYear() : 2020,
                dto.getVehicleVin() != null ? dto.getVehicleVin() : "");
        
        Service service = new Service(1,
                dto.getServiceName() != null ? dto.getServiceName() : "Не указано",
                dto.getServiceDescription() != null ? dto.getServiceDescription() : "",
                dto.getServicePrice() != null ? dto.getServicePrice() : BigDecimal.ZERO,
                dto.getServiceDuration() != null ? dto.getServiceDuration() : 0);
        
        Employee employee = new Employee(1,
                dto.getEmployeeFullName() != null ? dto.getEmployeeFullName() : "Не указано",
                dto.getEmployeePosition() != null ? dto.getEmployeePosition() : "",
                dto.getEmployeePhone() != null ? dto.getEmployeePhone() : "",
                dto.getEmployeeSpecialization() != null ? dto.getEmployeeSpecialization() : "");
        
        LocalDateTime orderDate = LocalDateTime.now();
        if (dto.getOrderDate() != null && !dto.getOrderDate().isEmpty()) {
            try {
                orderDate = LocalDateTime.parse(dto.getOrderDate(), DATE_FORMATTER);
            } catch (Exception e) {
                // Используем текущую дату
            }
        }
        
        LocalDateTime completionDate = null;
        if (dto.getCompletionDate() != null && !dto.getCompletionDate().isEmpty()) {
            try {
                completionDate = LocalDateTime.parse(dto.getCompletionDate(), DATE_FORMATTER);
            } catch (Exception e) {
                // Оставляем null
            }
        }
        
        return new Order(1,
                dto.getOrderNumber() != null ? dto.getOrderNumber() : "ORD-" + System.currentTimeMillis(),
                orderDate,
                client,
                vehicle,
                service,
                employee,
                dto.getOrderPrice() != null ? dto.getOrderPrice() : service.getPrice(),
                dto.getStatus() != null ? dto.getStatus() : "Принят",
                dto.getDescription() != null ? dto.getDescription() : "",
                completionDate);
    }

    private List<Order> createTestOrders() {
        List<Order> orders = new ArrayList<>();
        OrderFormDTO dto = new OrderFormDTO();
        dto.setOrderNumber("ORD-2024-001");
        orders.add(convertToOrder(dto));
        return orders;
    }

    private List<Part> createTestParts() {
        List<Part> parts = new ArrayList<>();
        parts.add(new Part(1L, "Масляный фильтр", "Фильтр для моторного масла", "MF-001", 
                new BigDecimal("850.00"), 15, "MANN"));
        parts.add(new Part(2L, "Воздушный фильтр", "Фильтр очистки воздуха", "AF-002", 
                new BigDecimal("1200.00"), 8, "Bosch"));
        return parts;
    }
}
