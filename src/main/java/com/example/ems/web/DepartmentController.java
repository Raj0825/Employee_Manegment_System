package com.example.ems.web;
import com.example.ems.model.Department;
import com.example.ems.repo.DepartmentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/departments") @RequiredArgsConstructor
public class DepartmentController extends CrudController<Department> {
    private final DepartmentRepo repo;
    @Override protected JpaRepository<Department, Long> repo() { return repo; }
}
