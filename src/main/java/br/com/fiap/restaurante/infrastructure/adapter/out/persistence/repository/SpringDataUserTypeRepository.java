package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository;

import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.UserTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserTypeRepository extends JpaRepository<UserTypeEntity, UUID> {
    Optional<UserTypeEntity> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
