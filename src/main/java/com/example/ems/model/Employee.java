package com.example.ems.model;
import jakarta.persistence.*;
import lombok.Data;

@Entity @Data
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    @Column(unique = true, nullable = false) private String email;
    private String phone;
    private String position;
    private Double salary;
    @ManyToOne private Department department;
}
