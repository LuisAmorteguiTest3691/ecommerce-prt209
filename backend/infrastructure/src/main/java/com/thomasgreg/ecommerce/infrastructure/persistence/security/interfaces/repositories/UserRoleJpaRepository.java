package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleId;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity_;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleJpaRepository extends JpaRepository<UserRoleJpaEntity, UserRoleId> {

    @EntityGraph(attributePaths = UserRoleJpaEntity_.ROLE)
    List<UserRoleJpaEntity> findByUser_Id(Integer userId);
}
