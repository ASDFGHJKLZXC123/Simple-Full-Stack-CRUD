package com.fullstackcrud.tasktracker.service;

import com.fullstackcrud.tasktracker.dto.CategoryDto;
import com.fullstackcrud.tasktracker.dto.CategoryUpsertRequest;
import java.util.List;

public interface CategoryService {

    List<CategoryDto> getAllCategories();

    CategoryDto getCategoryById(Long id);

    CategoryDto createCategory(CategoryUpsertRequest request);

    CategoryDto updateCategory(Long id, CategoryUpsertRequest request);

    void deleteCategory(Long id);
}
