package com.sto.services;

import com.sto.models.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Сервис для формирования отчетов в формате Excel
 */
@Service
public class ExcelReportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Создает отчет о заказе на ремонт
     */
    public void createOrderReport(Order order, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Заказ на ремонт");

            int rowNum = 0;

            // Заголовок отчета
            Row headerRow = sheet.createRow(rowNum++);
            Cell headerCell = headerRow.createCell(0);
            headerCell.setCellValue("ОТЧЕТ О ЗАКАЗЕ НА РЕМОНТ");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 16);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));

            rowNum++; // Пропуск строки

            // Информация о заказе
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Номер заказа:", order.getOrderNumber());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Дата заказа:", 
                    order.getOrderDate().format(DATE_FORMATTER));
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Статус:", order.getStatus());
            rowNum++; // Пропуск строки

            // Информация о клиенте
            rowNum = createSectionHeader(sheet, workbook, rowNum, "ИНФОРМАЦИЯ О КЛИЕНТЕ", 5);
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "ФИО:", order.getClient().getFullName());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Телефон:", order.getClient().getPhone());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Email:", 
                    order.getClient().getEmail() != null ? order.getClient().getEmail() : "-");
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Адрес:", 
                    order.getClient().getAddress() != null ? order.getClient().getAddress() : "-");
            rowNum++; // Пропуск строки

            // Информация о транспортном средстве
            rowNum = createSectionHeader(sheet, workbook, rowNum, "ИНФОРМАЦИЯ О ТРАНСПОРТНОМ СРЕДСТВЕ", 5);
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Марка:", order.getVehicle().getBrand());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Модель:", order.getVehicle().getModel());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Гос. номер:", order.getVehicle().getLicensePlate());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Год выпуска:", 
                    String.valueOf(order.getVehicle().getYear()));
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "VIN:", 
                    order.getVehicle().getVin() != null ? order.getVehicle().getVin() : "-");
            rowNum++; // Пропуск строки

            // Информация об услуге
            rowNum = createSectionHeader(sheet, workbook, rowNum, "ИНФОРМАЦИЯ ОБ УСЛУГЕ", 5);
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Наименование:", order.getService().getName());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Описание:", 
                    order.getService().getDescription() != null ? order.getService().getDescription() : "-");
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Продолжительность:", 
                    order.getService().getDuration() + " мин.");
            
            // Стоимость
            Row priceRow = sheet.createRow(rowNum++);
            Cell priceLabel = priceRow.createCell(0);
            priceLabel.setCellValue("Стоимость:");
            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelStyle.setFont(labelFont);
            priceLabel.setCellStyle(labelStyle);
            
            Cell priceValue = priceRow.createCell(1);
            priceValue.setCellValue(order.getPrice().doubleValue());
            CellStyle priceStyle = workbook.createCellStyle();
            Font priceFont = workbook.createFont();
            priceFont.setBold(true);
            priceStyle.setFont(priceFont);
            DataFormat format = workbook.createDataFormat();
            priceStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));
            priceValue.setCellStyle(priceStyle);
            
            rowNum++; // Пропуск строки

            // Информация о сотруднике
            rowNum = createSectionHeader(sheet, workbook, rowNum, "ИНФОРМАЦИЯ О МАСТЕРЕ", 5);
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "ФИО:", order.getEmployee().getFullName());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Должность:", order.getEmployee().getPosition());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Специализация:", 
                    order.getEmployee().getSpecialization() != null ? order.getEmployee().getSpecialization() : "-");
            rowNum++; // Пропуск строки

            // Дополнительная информация
            if (order.getDescription() != null && !order.getDescription().isEmpty()) {
                rowNum = createSectionHeader(sheet, workbook, rowNum, "ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ", 5);
                Row descRow = sheet.createRow(rowNum++);
                Cell descCell = descRow.createCell(0);
                descCell.setCellValue(order.getDescription());
                CellStyle descStyle = workbook.createCellStyle();
                descStyle.setWrapText(true);
                descCell.setCellStyle(descStyle);
                sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 5));
            }

            if (order.getCompletionDate() != null) {
                rowNum = createLabelValueRow(sheet, workbook, rowNum, "Дата завершения:", 
                        order.getCompletionDate().format(DATE_FORMATTER));
            }

            // Настройка ширины столбцов
            sheet.setColumnWidth(0, 8000);
            sheet.setColumnWidth(1, 15000);

            // Применение границ
            applyBorders(sheet, workbook, 0, rowNum, 0, 1);

            // Сохранение файла
            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                workbook.write(outputStream);
            }
        }
    }

    /**
     * Создает талон на обслуживание
     */
    public void createServiceTicket(Order order, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Талон на обслуживание");

            int rowNum = 0;

            // Заголовок
            Row headerRow = sheet.createRow(rowNum++);
            Cell headerCell = headerRow.createCell(0);
            headerCell.setCellValue("ТАЛОН НА ОБСЛУЖИВАНИЕ");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 18);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            rowNum++; // Пропуск строки

            // Номер талона
            Row ticketRow = sheet.createRow(rowNum++);
            Cell ticketLabel = ticketRow.createCell(0);
            ticketLabel.setCellValue("Номер талона:");
            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelStyle.setFont(labelFont);
            ticketLabel.setCellStyle(labelStyle);
            
            Cell ticketValue = ticketRow.createCell(1);
            ticketValue.setCellValue(order.getOrderNumber());
            CellStyle ticketStyle = workbook.createCellStyle();
            Font ticketFont = workbook.createFont();
            ticketFont.setBold(true);
            ticketFont.setFontHeightInPoints((short) 14);
            ticketStyle.setFont(ticketFont);
            ticketValue.setCellStyle(ticketStyle);

            rowNum++; // Пропуск строки

            // Информация о клиенте
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Клиент:", order.getClient().getFullName());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Телефон:", order.getClient().getPhone());
            rowNum++; // Пропуск строки

            // Информация о транспортном средстве
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Транспортное средство:", 
                    order.getVehicle().getBrand() + " " + order.getVehicle().getModel());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Гос. номер:", order.getVehicle().getLicensePlate());
            rowNum++; // Пропуск строки

            // Информация об услуге
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Услуга:", order.getService().getName());
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Дата приема:", 
                    order.getOrderDate().format(DATE_FORMATTER));
            rowNum = createLabelValueRow(sheet, workbook, rowNum, "Мастер:", order.getEmployee().getFullName());
            rowNum++; // Пропуск строки

            // Стоимость
            Row priceRow = sheet.createRow(rowNum++);
            Cell priceLabel = priceRow.createCell(0);
            priceLabel.setCellValue("Стоимость:");
            CellStyle priceLabelStyle = workbook.createCellStyle();
            Font priceLabelFont = workbook.createFont();
            priceLabelFont.setBold(true);
            priceLabelFont.setFontHeightInPoints((short) 12);
            priceLabelStyle.setFont(priceLabelFont);
            priceLabel.setCellStyle(priceLabelStyle);
            
            Cell priceValue = priceRow.createCell(1);
            priceValue.setCellValue(order.getPrice().doubleValue());
            CellStyle priceValueStyle = workbook.createCellStyle();
            Font priceValueFont = workbook.createFont();
            priceValueFont.setBold(true);
            priceValueFont.setFontHeightInPoints((short) 14);
            priceValueStyle.setFont(priceValueFont);
            DataFormat format = workbook.createDataFormat();
            priceValueStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));
            priceValue.setCellStyle(priceValueStyle);

            rowNum++; // Пропуск строки

            // Статус
            Row statusRow = sheet.createRow(rowNum++);
            Cell statusLabel = statusRow.createCell(0);
            statusLabel.setCellValue("Статус:");
            statusLabel.setCellStyle(labelStyle);
            
            Cell statusValue = statusRow.createCell(1);
            statusValue.setCellValue(order.getStatus());
            CellStyle statusValueStyle = workbook.createCellStyle();
            Font statusFont = workbook.createFont();
            statusFont.setBold(true);
            if ("Выполнено".equals(order.getStatus())) {
                statusFont.setColor(IndexedColors.GREEN.getIndex());
            } else if ("В работе".equals(order.getStatus())) {
                statusFont.setColor(IndexedColors.ORANGE.getIndex());
            }
            statusValueStyle.setFont(statusFont);
            statusValue.setCellStyle(statusValueStyle);

            // Настройка ширины столбцов
            sheet.setColumnWidth(0, 6000);
            sheet.setColumnWidth(1, 12000);

            // Применение границ
            applyBorders(sheet, workbook, 0, rowNum, 0, 1);

            // Сохранение файла
            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                workbook.write(outputStream);
            }
        }
    }

    /**
     * Создает отчет со списком заказов за период
     */
    public void createOrdersListReport(List<Order> orders, java.time.LocalDateTime startDate, 
                                      java.time.LocalDateTime endDate, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Список заказов");

            int rowNum = 0;

            // Заголовок
            Row headerRow = sheet.createRow(rowNum++);
            Cell headerCell = headerRow.createCell(0);
            headerCell.setCellValue("ОТЧЕТ О ЗАКАЗАХ ЗА ПЕРИОД: " + 
                    startDate.format(DATE_ONLY_FORMATTER) + " - " + endDate.format(DATE_ONLY_FORMATTER));
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 14);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            rowNum++; // Пропуск строки

            // Заголовки таблицы
            Row tableHeaderRow = sheet.createRow(rowNum++);
            String[] headers = {"№", "Номер заказа", "Дата", "Клиент", "Транспорт", "Услуга", "Стоимость", "Статус"};
            CellStyle tableHeaderStyle = workbook.createCellStyle();
            Font tableHeaderFont = workbook.createFont();
            tableHeaderFont.setBold(true);
            tableHeaderStyle.setFont(tableHeaderFont);
            tableHeaderStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            tableHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            tableHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
            tableHeaderStyle.setBorderTop(BorderStyle.THIN);
            tableHeaderStyle.setBorderBottom(BorderStyle.THIN);
            tableHeaderStyle.setBorderLeft(BorderStyle.THIN);
            tableHeaderStyle.setBorderRight(BorderStyle.THIN);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = tableHeaderRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(tableHeaderStyle);
            }

            // Данные заказов
            int orderNumber = 1;
            BigDecimal totalSum = BigDecimal.ZERO;
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle priceDataStyle = workbook.createCellStyle();
            priceDataStyle.setBorderTop(BorderStyle.THIN);
            priceDataStyle.setBorderBottom(BorderStyle.THIN);
            priceDataStyle.setBorderLeft(BorderStyle.THIN);
            priceDataStyle.setBorderRight(BorderStyle.THIN);
            DataFormat format = workbook.createDataFormat();
            priceDataStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));

            for (Order order : orders) {
                Row dataRow = sheet.createRow(rowNum++);
                
                dataRow.createCell(0).setCellValue(orderNumber);
                dataRow.getCell(0).setCellStyle(dataStyle);
                
                dataRow.createCell(1).setCellValue(order.getOrderNumber());
                dataRow.getCell(1).setCellStyle(dataStyle);
                
                dataRow.createCell(2).setCellValue(order.getOrderDate().format(DATE_FORMATTER));
                dataRow.getCell(2).setCellStyle(dataStyle);
                
                dataRow.createCell(3).setCellValue(order.getClient().getFullName());
                dataRow.getCell(3).setCellStyle(dataStyle);
                
                dataRow.createCell(4).setCellValue(order.getVehicle().getBrand() + " " + 
                        order.getVehicle().getModel() + " (" + order.getVehicle().getLicensePlate() + ")");
                dataRow.getCell(4).setCellStyle(dataStyle);
                
                dataRow.createCell(5).setCellValue(order.getService().getName());
                dataRow.getCell(5).setCellStyle(dataStyle);
                
                Cell priceCell = dataRow.createCell(6);
                priceCell.setCellValue(order.getPrice().doubleValue());
                priceCell.setCellStyle(priceDataStyle);
                
                dataRow.createCell(7).setCellValue(order.getStatus());
                dataRow.getCell(7).setCellStyle(dataStyle);

                totalSum = totalSum.add(order.getPrice());
                orderNumber++;
            }

            // Итоговая строка
            rowNum++; // Пропуск строки
            Row totalRow1 = sheet.createRow(rowNum++);
            Cell totalLabel1 = totalRow1.createCell(5);
            totalLabel1.setCellValue("Всего заказов:");
            CellStyle totalStyle = workbook.createCellStyle();
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);
            totalLabel1.setCellStyle(totalStyle);
            
            Cell totalValue1 = totalRow1.createCell(6);
            totalValue1.setCellValue(orders.size());
            totalValue1.setCellStyle(totalStyle);

            Row totalRow2 = sheet.createRow(rowNum++);
            Cell totalLabel2 = totalRow2.createCell(5);
            totalLabel2.setCellValue("Общая сумма:");
            totalLabel2.setCellStyle(totalStyle);
            
            Cell totalValue2 = totalRow2.createCell(6);
            totalValue2.setCellValue(totalSum.doubleValue());
            CellStyle totalValueStyle = workbook.createCellStyle();
            Font totalValueFont = workbook.createFont();
            totalValueFont.setBold(true);
            totalValueFont.setFontHeightInPoints((short) 12);
            totalValueStyle.setFont(totalValueFont);
            totalValueStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));
            totalValue2.setCellStyle(totalValueStyle);

            // Настройка ширины столбцов
            sheet.setColumnWidth(0, 2000);
            sheet.setColumnWidth(1, 5000);
            sheet.setColumnWidth(2, 6000);
            sheet.setColumnWidth(3, 8000);
            sheet.setColumnWidth(4, 10000);
            sheet.setColumnWidth(5, 8000);
            sheet.setColumnWidth(6, 5000);
            sheet.setColumnWidth(7, 5000);

            // Сохранение файла
            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                workbook.write(outputStream);
            }
        }
    }

    /**
     * Создает отчет о запчастях на складе СТО
     */
    public void createPartsReport(List<Part> parts, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Запчасти на складе");

            int rowNum = 0;

            // Заголовок
            Row headerRow = sheet.createRow(rowNum++);
            Cell headerCell = headerRow.createCell(0);
            headerCell.setCellValue("ОТЧЕТ О ЗАПЧАСТЯХ НА СКЛАДЕ СТО");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 14);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            rowNum++; // Пропуск строки

            // Заголовки таблицы
            Row tableHeaderRow = sheet.createRow(rowNum++);
            String[] headers = {"№", "Название", "Артикул", "Производитель", "Цена", "Количество", "Общая стоимость"};
            CellStyle tableHeaderStyle = workbook.createCellStyle();
            Font tableHeaderFont = workbook.createFont();
            tableHeaderFont.setBold(true);
            tableHeaderStyle.setFont(tableHeaderFont);
            tableHeaderStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            tableHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            tableHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
            tableHeaderStyle.setBorderTop(BorderStyle.THIN);
            tableHeaderStyle.setBorderBottom(BorderStyle.THIN);
            tableHeaderStyle.setBorderLeft(BorderStyle.THIN);
            tableHeaderStyle.setBorderRight(BorderStyle.THIN);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = tableHeaderRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(tableHeaderStyle);
            }

            // Данные запчастей
            int partNumber = 1;
            BigDecimal totalValue = BigDecimal.ZERO;
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle priceDataStyle = workbook.createCellStyle();
            priceDataStyle.setBorderTop(BorderStyle.THIN);
            priceDataStyle.setBorderBottom(BorderStyle.THIN);
            priceDataStyle.setBorderLeft(BorderStyle.THIN);
            priceDataStyle.setBorderRight(BorderStyle.THIN);
            DataFormat format = workbook.createDataFormat();
            priceDataStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));

            CellStyle lowStockStyle = workbook.createCellStyle();
            lowStockStyle.setBorderTop(BorderStyle.THIN);
            lowStockStyle.setBorderBottom(BorderStyle.THIN);
            lowStockStyle.setBorderLeft(BorderStyle.THIN);
            lowStockStyle.setBorderRight(BorderStyle.THIN);
            lowStockStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            lowStockStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font lowStockFont = workbook.createFont();
            lowStockFont.setColor(IndexedColors.RED.getIndex());
            lowStockStyle.setFont(lowStockFont);

            for (Part part : parts) {
                Row dataRow = sheet.createRow(rowNum++);
                
                // №
                dataRow.createCell(0).setCellValue(partNumber);
                dataRow.getCell(0).setCellStyle(dataStyle);
                
                // Название
                Cell nameCell = dataRow.createCell(1);
                nameCell.setCellValue(part.getName());
                nameCell.setCellStyle(dataStyle);
                
                // Артикул
                Cell partNumCell = dataRow.createCell(2);
                partNumCell.setCellValue(part.getPartNumber() != null ? part.getPartNumber() : "-");
                partNumCell.setCellStyle(dataStyle);
                
                // Производитель
                Cell manufacturerCell = dataRow.createCell(3);
                manufacturerCell.setCellValue(part.getManufacturer() != null ? part.getManufacturer() : "-");
                manufacturerCell.setCellStyle(dataStyle);
                
                // Цена
                Cell priceCell = dataRow.createCell(4);
                priceCell.setCellValue(part.getPrice().doubleValue());
                priceCell.setCellStyle(priceDataStyle);
                
                // Количество
                Cell quantityCell = dataRow.createCell(5);
                quantityCell.setCellValue(part.getStockQuantity());
                // Выделение красным, если количество меньше 5
                if (part.getStockQuantity() < 5) {
                    quantityCell.setCellStyle(lowStockStyle);
                } else {
                    quantityCell.setCellStyle(dataStyle);
                }
                
                // Общая стоимость (цена * количество)
                BigDecimal partTotalValue = part.getPrice().multiply(BigDecimal.valueOf(part.getStockQuantity()));
                totalValue = totalValue.add(partTotalValue);
                Cell totalCell = dataRow.createCell(6);
                totalCell.setCellValue(partTotalValue.doubleValue());
                totalCell.setCellStyle(priceDataStyle);

                partNumber++;
            }

            // Итоговая строка
            rowNum++; // Пропуск строки
            Row totalRow1 = sheet.createRow(rowNum++);
            Cell totalLabel1 = totalRow1.createCell(4);
            totalLabel1.setCellValue("Всего запчастей:");
            CellStyle totalStyle = workbook.createCellStyle();
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);
            totalLabel1.setCellStyle(totalStyle);
            
            Cell totalValue1 = totalRow1.createCell(5);
            totalValue1.setCellValue(parts.size());
            totalValue1.setCellStyle(totalStyle);

            Row totalRow2 = sheet.createRow(rowNum++);
            Cell totalLabel2 = totalRow2.createCell(4);
            totalLabel2.setCellValue("Общая стоимость склада:");
            totalLabel2.setCellStyle(totalStyle);
            
            Cell totalValue2 = totalRow2.createCell(6);
            totalValue2.setCellValue(totalValue.doubleValue());
            CellStyle totalValueStyle = workbook.createCellStyle();
            Font totalValueFont = workbook.createFont();
            totalValueFont.setBold(true);
            totalValueFont.setFontHeightInPoints((short) 12);
            totalValueStyle.setFont(totalValueFont);
            totalValueStyle.setDataFormat(format.getFormat("#,##0.00 \"₽\""));
            totalValue2.setCellStyle(totalValueStyle);

            // Подсчет запчастей с низким остатком
            long lowStockCount = parts.stream()
                    .filter(p -> p.getStockQuantity() < 5)
                    .count();
            
            if (lowStockCount > 0) {
                rowNum++; // Пропуск строки
                Row warningRow = sheet.createRow(rowNum++);
                Cell warningCell = warningRow.createCell(0);
                warningCell.setCellValue("ВНИМАНИЕ: Запчастей с остатком менее 5 шт.: " + lowStockCount);
                CellStyle warningStyle = workbook.createCellStyle();
                Font warningFont = workbook.createFont();
                warningFont.setBold(true);
                warningFont.setColor(IndexedColors.RED.getIndex());
                warningStyle.setFont(warningFont);
                warningStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                warningStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                warningCell.setCellStyle(warningStyle);
                sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 6));
            }

            // Настройка ширины столбцов
            sheet.setColumnWidth(0, 2000);
            sheet.setColumnWidth(1, 25000);
            sheet.setColumnWidth(2, 12000);
            sheet.setColumnWidth(3, 15000);
            sheet.setColumnWidth(4, 12000);
            sheet.setColumnWidth(5, 12000);
            sheet.setColumnWidth(6, 15000);

            // Сохранение файла
            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                workbook.write(outputStream);
            }
        }
    }

    // Вспомогательные методы
    private int createLabelValueRow(Sheet sheet, Workbook workbook, int rowNum, String label, String value) {
        Row row = sheet.createRow(rowNum++);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        CellStyle labelStyle = workbook.createCellStyle();
        Font labelFont = workbook.createFont();
        labelFont.setBold(true);
        labelStyle.setFont(labelFont);
        labelCell.setCellStyle(labelStyle);
        
        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(value);
        return rowNum;
    }

    private int createSectionHeader(Sheet sheet, Workbook workbook, int rowNum, String title, int mergeColumns) {
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue(title);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        cell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, mergeColumns));
        return rowNum;
    }

    private void applyBorders(Sheet sheet, Workbook workbook, int startRow, int endRow, int startCol, int endCol) {
        CellStyle borderStyle = workbook.createCellStyle();
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);

        for (int row = startRow; row < endRow; row++) {
            Row currentRow = sheet.getRow(row);
            if (currentRow == null) continue;
            for (int col = startCol; col <= endCol; col++) {
                Cell cell = currentRow.getCell(col);
                if (cell != null) {
                    CellStyle existingStyle = cell.getCellStyle();
                    if (existingStyle == null) {
                        cell.setCellStyle(borderStyle);
                    } else {
                        existingStyle.setBorderTop(BorderStyle.THIN);
                        existingStyle.setBorderBottom(BorderStyle.THIN);
                        existingStyle.setBorderLeft(BorderStyle.THIN);
                        existingStyle.setBorderRight(BorderStyle.THIN);
                    }
                }
            }
        }
    }
}

