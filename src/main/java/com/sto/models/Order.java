package com.sto.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Модель заказа на ремонт/обслуживание
 */
public class Order {
    private int id;
    private String orderNumber;
    private LocalDateTime orderDate;
    private Client client;
    private Vehicle vehicle;
    private Service service;
    private Employee employee;
    private BigDecimal price;
    private String status;
    private String description;
    private LocalDateTime completionDate;

    public Order() {
    }

    public Order(int id, String orderNumber, LocalDateTime orderDate, Client client, 
                 Vehicle vehicle, Service service, Employee employee, BigDecimal price, 
                 String status, String description, LocalDateTime completionDate) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.client = client;
        this.vehicle = vehicle;
        this.service = service;
        this.employee = employee;
        this.price = price;
        this.status = status;
        this.description = description;
        this.completionDate = completionDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
    }
}

