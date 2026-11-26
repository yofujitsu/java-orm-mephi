package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    java.util.Optional<Profile> findByUserId(Long userId);
}

