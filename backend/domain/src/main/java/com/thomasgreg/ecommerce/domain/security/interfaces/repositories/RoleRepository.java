package com.thomasgreg.ecommerce.domain.security.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.security.entities.Role;

import java.util.Optional;

public interface RoleRepository extends BaseRepository<Role, Integer> {

    Optional<Role> findByCode(String code);
}
