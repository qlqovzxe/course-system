package com.coursesystem.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "student")
public class Student extends User {
    @Column(unique = true, length = 30)
    private String studentNo;
    
    @Column(length = 10)
    private String gender;
    
    private LocalDate birthDate;
    
    @Column(length = 20)
    private String idCard;
    
    @Column(length = 50)
    private String className;
    
    @Column(length = 50)
    private String major;
    
    @Column(length = 30)
    private String department;
    
    @Column(length = 20)
    private String enrollmentYear;
    
    private String address;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 50)
    private String email;
    
    @Column(length = 20)
    private String education;

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getEnrollmentYear() { return enrollmentYear; }
    public void setEnrollmentYear(String enrollmentYear) { this.enrollmentYear = enrollmentYear; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
}
