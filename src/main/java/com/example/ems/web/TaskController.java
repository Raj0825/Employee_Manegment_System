package com.example.ems.web;
import com.example.ems.model.Task;
import com.example.ems.repo.TaskRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/tasks") @RequiredArgsConstructor
public class TaskController extends CrudController<Task> {
    private final TaskRepo repo;
    @Override protected JpaRepository<Task, Long> repo() { return repo; }
}
