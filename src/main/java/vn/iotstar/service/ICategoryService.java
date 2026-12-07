package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Category;

import java.util.List;
import java.util.Optional;

public interface ICategoryService {
    Category save(Category entity);

    void delete(Category entity);

    void deleteById(Long id);

    long count();

    Optional<Category> findById(Long id);

    List<Category> findAll();

    Page<Category> findAll(Pageable pageable);

    List<Category> findByCategoryNameContaining(String name);

    Page<Category> findByCategoryNameContaining(String name, Pageable pageable);

    Optional<Category> findByCategoryName(String name);
}
