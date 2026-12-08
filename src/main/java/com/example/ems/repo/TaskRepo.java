package com.example.ems.repo;
import com.example.ems.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TaskRepo extends JpaRepository<Task, Long> {}
