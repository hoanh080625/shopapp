package com.project.shopapp.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.project.shopapp.dtos.ProductDTO;
import com.project.shopapp.dtos.ProductImageDTO;
import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import com.project.shopapp.response.ProductResponse;

public interface IProductService {

    Product createProduct(ProductDTO productDTO);

    Product getProductById(long id);

    List<Product> getAllProduct();
    
    Page<ProductResponse> getAllProduct(PageRequest pageRequest);

    Product updateProduct(long id,ProductDTO productDTO) ;

    void deleteProduct(long id);

    boolean existsByName(String name);

    ProductImage createProductImage(Long productId,ProductImageDTO productImageDTO);
    
}