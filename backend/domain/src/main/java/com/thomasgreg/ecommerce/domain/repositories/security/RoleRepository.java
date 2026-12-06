package com.thomasgreg.ecommerce.domain.repositories.security;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.security.Role;

import java.util.Optional;

public interface RoleRepository extends BaseRepository<Role, Integer> {

    Optional<Role> findByCode(String code);
}