package com.project.shopapp.services;



import java.util.List;

import org.springframework.stereotype.Service;

import com.project.shopapp.dtos.CategoryDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.models.Category;
import com.project.shopapp.repositories.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService{

    private final CategoryRepository categoryRepository;
    
    @Override
    public Category createCategory(CategoryDTO categoryDTO){
        Category newCategory = Category
                .builder()
                .name(categoryDTO.getName())
                .build();
        return categoryRepository.save(newCategory); 
    }

    @Override
    public Category getCategoryById(long id){
        return categoryRepository.findById(id)
            .orElseThrow(()->new DataNotFoundException("Category not found with "+ id));
    }

    @Override
    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    @Override
    public Category updateCategory(long categoryId, CategoryDTO categoryOTD){
        Category existingCategory = getCategoryById((categoryId));
        existingCategory.setName(categoryOTD.getName());
        categoryRepository.save(existingCategory);
        return existingCategory;
    }

    @Override
    public void deleteCategory(long id){
        categoryRepository.deleteById(id);
    }
}
