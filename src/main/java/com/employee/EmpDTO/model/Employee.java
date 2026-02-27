package com.employee.EmpDTO.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String role;
    private String email;
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    @Column(name = "resume_path")
    private String resumePath;
}