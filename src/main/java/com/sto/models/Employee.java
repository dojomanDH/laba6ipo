package com.sto.models;

/**
 * Модель сотрудника СТО
 */
public class Employee {
    private int id;
    private String fullName;
    private String position;
    private String phone;
    private String specialization;

    public Employee() {
    }

    public Employee(int id, String fullName, String position, String phone, String specialization) {
        this.id = id;
        this.fullName = fullName;
        this.position = position;
        this.phone = phone;
        this.specialization = specialization;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}

