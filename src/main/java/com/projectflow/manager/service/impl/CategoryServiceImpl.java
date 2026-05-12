package com.projectflow.manager.service.impl;

import com.projectflow.manager.dto.category.CategoryRequest;
import com.projectflow.manager.dto.category.CategoryResponse;
import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.entity.Category;
import com.projectflow.manager.exception.ConflictException;
import com.projectflow.manager.exception.ResourceNotFoundException;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.CategoryRepository;
import com.projectflow.manager.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new ConflictException("Category name already exists");
        }

        Category category = Category.builder()
                .name(request.getName())
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Category created with id: {}", saved.getId());
        return EntityMapper.toCategoryResponse(saved);
    }

    @Override
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category existing = getCategoryOrThrow(id);

        if (!existing.getName().equalsIgnoreCase(request.getName()) && categoryRepository.existsByName(request.getName())) {
            throw new ConflictException("Category name already exists");
        }

        existing.setName(request.getName());
        Category updated = categoryRepository.save(existing);
        log.info("Category updated with id: {}", updated.getId());
        return EntityMapper.toCategoryResponse(updated);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = getCategoryOrThrow(id);
        categoryRepository.delete(category);
        log.info("Category deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        return EntityMapper.toCategoryResponse(getCategoryOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CategoryResponse> getAllCategories(Pageable pageable) {
        Page<CategoryResponse> page = categoryRepository.findAll(pageable).map(EntityMapper::toCategoryResponse);
        return PagedResponse.fromPage(page);
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}
