package com.example.ems.repo;
import com.example.ems.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepo extends JpaRepository<Department, Long> {}
