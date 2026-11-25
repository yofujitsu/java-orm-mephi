package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Module;

public interface ModuleRepository extends JpaRepository<Module, Long> {
}

