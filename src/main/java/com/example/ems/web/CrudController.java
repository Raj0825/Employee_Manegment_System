package com.example.ems.web;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

public abstract class CrudController<T> {
    protected abstract JpaRepository<T, Long> repo();

    @GetMapping public List<T> all() { return repo().findAll(); }
    @GetMapping("/{id}") public T one(@PathVariable Long id) { return repo().findById(id).orElseThrow(); }
    @PostMapping public T create(@RequestBody T t) { new BeanWrapperImpl(t).setPropertyValue("id", null); return repo().save(t); }
    @PutMapping("/{id}") public T update(@PathVariable Long id, @RequestBody T t) {
        repo().findById(id).orElseThrow();
        new BeanWrapperImpl(t).setPropertyValue("id", id);
        return repo().save(t);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repo().deleteById(id); }
}
