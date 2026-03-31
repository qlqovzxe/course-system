package com.coursesystem.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "teacher")
public class Teacher extends User {
    @Column(unique = true, length = 30)
    private String teacherNo;
    
    @Column(length = 10)
    private String gender;
    
    private LocalDate birthDate;
    
    @Column(length = 20)
    private String idCard;
    
    @Column(length = 50)
    private String department;
    
    @Column(length = 30)
    private String title;
    
    @Column(length = 100)
    private String education;
    
    private String introduction;
    
    @Column(length = 100)
    private String research;
    
    @Column(length = 50)
    private String office;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 50)
    private String email;

    public String getTeacherNo() { return teacherNo; }
    public void setTeacherNo(String teacherNo) { this.teacherNo = teacherNo; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }

    public String getResearch() { return research; }
    public void setResearch(String research) { this.research = research; }

    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
