package com.example.ems.web;
import com.example.ems.model.Employee;
import com.example.ems.repo.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/employees") @RequiredArgsConstructor
public class EmployeeController extends CrudController<Employee> {
    private final EmployeeRepo repo;
    @Override protected JpaRepository<Employee, Long> repo() { return repo; }
}
