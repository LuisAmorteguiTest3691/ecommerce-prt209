package com.thomasgreg.ecommerce.domain.repositories.master;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.master.SystemParameter;

import java.util.Optional;

public interface SystemParameterRepository extends BaseRepository<SystemParameter, Integer> {

    Optional<SystemParameter> findByKey(String paramKey);
}