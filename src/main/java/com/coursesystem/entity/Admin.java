package com.coursesystem.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admin")
public class Admin extends User {
    @Column(length = 50)
    private String department;
    
    @Column(length = 30)
    private String position;
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
}
