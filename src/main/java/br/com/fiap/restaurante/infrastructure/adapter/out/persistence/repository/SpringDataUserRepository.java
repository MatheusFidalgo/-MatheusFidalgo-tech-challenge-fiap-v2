package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository;

import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    Optional<UserEntity> findByLogin(String login);

    List<UserEntity> findByNameContainingIgnoreCase(String name);

    boolean existsByEmailIgnoreCase(String email);
}
