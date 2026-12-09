package com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional(readOnly = true)
public abstract class BaseRepositoryImpl<D extends EntityBase<ID>, E, ID> implements BaseRepository<D, ID> {

    protected final JpaRepository<E, ID> jpaRepository;
    protected final EntityMapper<D, E> mapper;
    protected final JPAQueryFactory queryFactory;

    protected BaseRepositoryImpl(JpaRepository<E, ID> jpaRepository, EntityMapper<D, E> mapper,
                                 JPAQueryFactory queryFactory) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.queryFactory = queryFactory;
    }

    @Override
    public Optional<D> getById(ID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<D> getAll() {
        return toDomainList(jpaRepository.findAll());
    }

    @Override
    @Transactional
    public D add(D entity) {
        E saved = jpaRepository.save(mapper.toEntity(entity));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void addRange(List<D> entities) {
        jpaRepository.saveAll(entities.stream().map(mapper::toEntity).toList());
    }

    @Override
    @Transactional
    public void update(D entity) {
        mapper.updateEntity(entity, findExisting(entity.getId()));
    }

    @Override
    @Transactional
    public void updateRange(List<D> entities) {
        entities.forEach(this::update);
    }

    @Override
    @Transactional
    public void delete(D entity) {
        jpaRepository.delete(findExisting(entity.getId()));
    }

    protected E findExisting(ID id) {
        return jpaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el registro con id " + id));
    }

    protected List<D> toDomainList(List<E> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }

    protected Optional<D> toDomainOptional(E entity) {
        return Optional.ofNullable(entity).map(mapper::toDomain);
    }

    protected PagedResult<D> toPagedResult(List<E> rows, Long total, int page, int size) {
        return new PagedResult<>(toDomainList(rows), page, size, total == null ? 0 : total);
    }

    protected static long offset(int page, int size) {
        return (long) page * size;
    }
}
