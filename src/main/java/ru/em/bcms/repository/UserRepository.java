package ru.em.bcms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.em.bcms.model.entity.user.User;

public interface UserRepository extends JpaRepository<User,Long> {
}
