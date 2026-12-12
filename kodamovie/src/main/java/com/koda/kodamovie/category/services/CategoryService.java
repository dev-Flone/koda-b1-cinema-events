package com.koda.kodamovie.category.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.category.dtos.requests.CreateCategoryRequest;
import com.koda.kodamovie.category.dtos.requests.UpdateCategoryRequest;
import com.koda.kodamovie.category.dtos.responses.CategoryResponse;
import com.koda.kodamovie.category.models.Category;
import com.koda.kodamovie.category.repositories.CategoryRepository;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    // FIND ALL
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

    }

    // FIND BY ID
    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {

        Category category = findCategory(id);

        return toResponse(category);

    }

    // CREATE
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        System.out.println("Received name: [" + request.name() + "]");

        String name = request.name().trim();

        boolean exists = repository.existsByNameIgnoreCase(name);

        System.out.println("Category exists: " + exists);

        if (exists)
            throw new IllegalArgumentException("Category already exists: " + name);

        Category category = new Category();
        category.setName(name);

        Category created = repository.save(category);

        return toResponse(created);
    }

    // UPDATE
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        Category category = findCategory(id);
        String name = request.name();

        if (repository.existsByNameIgnoreCaseAndIdNot(name, id))
            throw new IllegalArgumentException("Category already exists: " + name);

        category.setName(name);

        Category updated = repository.save(category);

        return toResponse(updated);

    }

    // DELETE
    public void deleteCategory(Long id) {
        Category category = findCategory(id);

        if (!category.getTickets().isEmpty())
            throw new IllegalArgumentException("Cannot delete a category that is assigned to tickets");

        repository.delete(category);

    }

    // Helper Method
    private Category findCategory(Long id) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Category not found with ID: " + id);

        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(

                category.getId(),
                category.getName()

        );
    }

}
