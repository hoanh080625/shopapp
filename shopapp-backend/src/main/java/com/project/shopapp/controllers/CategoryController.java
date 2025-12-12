package com.project.shopapp.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.shopapp.dtos.CategoryDTO;
import com.project.shopapp.models.Category;
import com.project.shopapp.services.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.prefix}/categories")
// @Validated // bật tính năng kiểm tra dữ liệu đầu vào
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    
    // Neu tham so truyen vao la 1 object thi sao? ==> Data transfer object = request object
    // @PostMapping("")
    // public ResponseEntity<?> createCategory( @Valid @RequestBody CategoryDTO categoryDto,BindingResult result){
    //     if(result.hasFieldErrors()){
    //         List<String> errorMessages = result.getFieldErrors()
    //         .stream()
    //         // .map(FieldError->FieldError.getDefaultMessage())
    //          .map(FieldError::getDefaultMessage)
    //         .toList();
    //         return ResponseEntity.badRequest().body(errorMessages);
    //     }
    //     categoryService.createCategory(categoryDto); 
    //     return ResponseEntity.ok("method post: " + categoryDto);
    // }
    
    @PostMapping("")
    public ResponseEntity<?> createCategory( @Valid @RequestBody CategoryDTO categoryDto){

        categoryService.createCategory(categoryDto); 
        return ResponseEntity.ok("create category successfully " + categoryDto);
    }

    @GetMapping("")
    public ResponseEntity <List<Category>> getAllCategories(
            @RequestParam("page") int page,
            @RequestParam("limit") int limit) {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Category categoryById = categoryService.getCategoryById(id);
        return ResponseEntity.ok(categoryById);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id,@Valid @RequestBody CategoryDTO categoryDTO ) {

        categoryService.updateCategory(id, categoryDTO);
        return ResponseEntity.ok("Update category successfully "+ id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Delete category successfully "+ id);
    }

}
