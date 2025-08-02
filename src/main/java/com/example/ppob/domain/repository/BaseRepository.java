package com.example.ppob.domain.repository;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;

public class BaseRepository<T, ID> {
    private final JpaRepository<T, ID> delegate;

    public BaseRepository(JpaRepository<T, ID> delegate) {
        this.delegate = delegate;
    }

    public T create(T entity) {
        try {
            return delegate.save(entity);
        } catch (Exception e) {
            throw new RuntimeException("Error creating entity: " + e.getMessage(), e);
        }

    }

    public T findOne(ID id) {
        try {
            return delegate.findById(id)
                    .orElseThrow(() -> new RuntimeException("Entity not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Error finding entity: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings({ "unchecked", "null" })
    public List<T> findAll(T... params) {
        try {
            return delegate.findAll(Example.of(params.length > 0 ? params[0] : null));
        } catch (Exception e) {
            throw new RuntimeException("Error finding all entities: " + e.getMessage(), e);
        }
    }

    public String delete(T entity) {
        try {
            delegate.delete(entity);
            return "Entity deleted successfully";
        } catch (Exception e) {
            throw new RuntimeException("Error deleting entity: " + e.getMessage(), e);
        }
    }

    public String deleteById(ID id) {
        try {
            delegate.deleteById(id);
            return "Entity deleted successfully";
        } catch (Exception e) {
            throw new RuntimeException("Error deleting entity by id: " + e.getMessage(), e);
        }
    }

    public long count() {
        try {
            return delegate.count();
        } catch (Exception e) {
            throw new RuntimeException("Error counting entities: " + e.getMessage(), e);
        }
    }
}
