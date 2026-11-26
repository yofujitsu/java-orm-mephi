package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
    java.util.Optional<Tag> findByName(String name);
}

