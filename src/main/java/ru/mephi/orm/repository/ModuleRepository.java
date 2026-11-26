package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Module;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    org.springframework.data.domain.Page<Module> findByCourseId(Long courseId, org.springframework.data.domain.Pageable pageable);
}

