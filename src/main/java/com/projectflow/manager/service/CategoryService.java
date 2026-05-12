package com.projectflow.manager.service;

import com.projectflow.manager.dto.category.CategoryRequest;
import com.projectflow.manager.dto.category.CategoryResponse;
import com.projectflow.manager.dto.common.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse updateCategory(Long id, CategoryRequest request);
    void deleteCategory(Long id);
    CategoryResponse getCategoryById(Long id);
    PagedResponse<CategoryResponse> getAllCategories(Pageable pageable);
}
