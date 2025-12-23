package io.paymeter.assessment.infrastructure.repository.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class JpaAdapterOperations<
        E, D, I, R extends JpaRepository<D, I> & QueryByExampleExecutor<D>> {

    protected final R repository;
    private final ObjectMapper mapper;
    private final Class<D> dataClass;
    private final Function<D, E> toEntityFn;

    @SuppressWarnings("unchecked")
    protected JpaAdapterOperations(
            R repository,
            ObjectMapper mapper,
            Function<D, E> toEntityFn
    ) {
        this.repository = repository;
        this.toEntityFn = toEntityFn;
        this.mapper = (ObjectMapper) mapper;

        ParameterizedType genericSuperclass =
                (ParameterizedType) this.getClass().getGenericSuperclass();

        this.dataClass = (Class<D>) genericSuperclass.getActualTypeArguments()[1];
    }

    protected D toData(E entity) {
        return mapper.convertValue(entity, dataClass);
    }

    protected E toEntity(D data) {
        return data != null ? toEntityFn.apply(data) : null;
    }

    // -------- CRUD ---------

    public E save(E entity) {
        D saved = repository.save(toData(entity));
        return toEntity(saved);
    }

    public List<E> saveAll(List<E> entities) {
        List<D> saved = repository.saveAll(
                entities.stream().map(this::toData).collect(Collectors.toList())
        );
        return saved.stream().map(this::toEntity).collect(Collectors.toList());
    }

    public E findById(I id) {
        return repository.findById(id)
                .map(this::toEntity)
                .orElse(null);
    }

    public List<E> findByExample(E entity) {
        D probe = toData(entity);
        return repository.findAll(Example.of(probe))
                .stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    public List<E> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
