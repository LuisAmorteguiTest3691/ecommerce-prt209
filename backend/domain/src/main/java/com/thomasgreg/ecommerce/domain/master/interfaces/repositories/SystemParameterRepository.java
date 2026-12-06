package com.thomasgreg.ecommerce.domain.master.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;

import java.util.Optional;

public interface SystemParameterRepository extends BaseRepository<SystemParameter, Integer> {

    Optional<SystemParameter> findByKey(String paramKey);
}
