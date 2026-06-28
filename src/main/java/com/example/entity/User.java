package com.example.entity;

import java.sql.Timestamp;

public class User {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String status;
    private Timestamp  createdAt;
    private Timestamp  updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp  getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp  createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp  getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp  updatedAt) {
        this.updatedAt = updatedAt;
    }
}
