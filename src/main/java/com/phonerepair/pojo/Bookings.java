package com.phonerepair.pojo;

public class Bookings {
    private Integer customerId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String address;
    private String deviceModel;
    private String deviceProblem;
    private String ServiceType;
    private String ServiceUrgency;
    private String preferredTime;
    private String estimatedCost;
    private String status;
    private String confirmationNumber;
    private String createdAt;
    private String updatedAt;

    public Bookings() {
    }

    public Bookings(Integer customerId, String customerName, String customerPhone, String customerEmail, String address, String deviceModel, String deviceProblem, String serviceType, String serviceUrgency, String preferredTime, String estimatedCost, String status, String confirmationNumber, String createdAt, String updatedAt) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.address = address;
        this.deviceModel = deviceModel;
        this.deviceProblem = deviceProblem;
        ServiceType = serviceType;
        ServiceUrgency = serviceUrgency;
        this.preferredTime = preferredTime;
        this.estimatedCost = estimatedCost;
        this.status = status;
        this.confirmationNumber = confirmationNumber;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getDeviceProblem() {
        return deviceProblem;
    }

    public void setDeviceProblem(String deviceProblem) {
        this.deviceProblem = deviceProblem;
    }

    public String getServiceType() {
        return ServiceType;
    }

    public void setServiceType(String serviceType) {
        ServiceType = serviceType;
    }

    public String getServiceUrgency() {
        return ServiceUrgency;
    }

    public void setServiceUrgency(String serviceUrgency) {
        ServiceUrgency = serviceUrgency;
    }

    public String getPreferredTime() {
        return preferredTime;
    }

    public void setPreferredTime(String preferredTime) {
        this.preferredTime = preferredTime;
    }

    public String getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(String estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getConfirmationNumber() {
        return confirmationNumber;
    }

    public void setConfirmationNumber(String confirmationNumber) {
        this.confirmationNumber = confirmationNumber;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
