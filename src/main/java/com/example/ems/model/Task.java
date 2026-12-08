package com.example.ems.model;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity @Data
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String title;
    private String description;
    private String status = "TODO"; // TODO, IN_PROGRESS, DONE
    private LocalDate dueDate;
    @ManyToOne private Employee assignee;
}
