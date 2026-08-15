package com.arche.repository;

import com.arche.entity.Command;
import com.arche.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommandRepository extends JpaRepository<Command, UUID> {
    List<Command> findByUser(User user);
}
