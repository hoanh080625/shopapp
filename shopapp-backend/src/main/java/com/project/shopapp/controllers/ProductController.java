package com.project.shopapp.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.github.javafaker.Faker;
import com.project.shopapp.dtos.ProductDTO;
import com.project.shopapp.dtos.ProductImageDTO;
import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import com.project.shopapp.response.ProductListResponse;
import com.project.shopapp.response.ProductResponse;
import com.project.shopapp.services.IProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/product")
public class ProductController {

    private final IProductService productService;

   @PostMapping("")
    public ResponseEntity<?> createProduct( @Valid  @RequestBody ProductDTO productDTO){

        Product newProduct = productService.createProduct(productDTO);
        return ResponseEntity.ok("Product created successfully:"+ newProduct);
    }

    @PostMapping(value = "uploads/{id}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(
                            @PathVariable("id") Long productId,
                            // @ModelAttribute("files") List<MultipartFile> files
                             @RequestParam("files") List<MultipartFile> files
                        ){
        
        Product existingProduct = productService.getProductById(productId);

        files = files == null ? new ArrayList<MultipartFile>() : files;
        List<ProductImage> productImages = new ArrayList<>();

        for (MultipartFile file : files) {
            if(file.getSize() == 0) {
                continue;
            }
            // Kiểm tra kích thước file và định dạng
            if(file.getSize() > 10 * 1024 * 1024) { // Kích thước > 10MB
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                        .body("File is too large! Maximum size is 10MB");
            }
            String contentType = file.getContentType();
            if(contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                        .body("File must be an image");
            }
            // Lưu file và cập nhật thumbnail trong DTO
            String filename = storeFile(file); // Thay thế hàm này với code của bạn để lưu file
            //lưu vào đối tượng product trong DB
            ProductImage productImage = productService.createProductImage(
                    existingProduct.getId(),
                    ProductImageDTO.builder()
                            .imageUrl(filename)
                            .build()
                );
            productImages.add(productImage);
        }
            return ResponseEntity.ok().body(productImages);

    }

    private String storeFile(MultipartFile file) {
        try {

            String filename = StringUtils.cleanPath(file.getOriginalFilename());
            // Thêm UUID vào trước tên file để đảm bảo tên file là duy nhất
            String uniqueFilename = UUID.randomUUID().toString() + "_" + filename;
            // Đường dẫn đến thư mục mà bạn muốn lưu file
            java.nio.file.Path uploadDir = Paths.get("uploads");
            // Kiểm tra và tạo thư mục nếu nó không tồn tại
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            // Đường dẫn đầy đủ đến file
            java.nio.file.Path destination = Paths.get(uploadDir.toString(), uniqueFilename);
            // Sao chép file vào thư mục đích
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return uniqueFilename;

        } catch (IOException e) {
             throw new RuntimeException("Could not store file: " + e.getMessage());
        }
    }
    
    @GetMapping("")
    public ResponseEntity<ProductListResponse> getAllProduct(
            @RequestParam("page") int page,
            @RequestParam("limit") int limit) {

            PageRequest pageRequest = PageRequest.of(page,limit,Sort.by("createdAt").descending());
            Page<ProductResponse> productPage = productService.getAllProduct(pageRequest);
            int totalPages = productPage.getTotalPages();
            List<ProductResponse> products = productPage.getContent();

            return ResponseEntity.ok(ProductListResponse
                            .builder()
                            .products(products)
                            .totalPages(totalPages)
                            .build()
            );
    }

    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllProduct() {
        return ResponseEntity.ok(productService.getAllProduct());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductId(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(ProductResponse.fromProduct(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("delete successfully with id="+ id);
    }
    

    @PostMapping("/generateFakeProducts")
    public ResponseEntity<String> generateFakeProducts(){
        Faker faker = new Faker();
        for(int i=0;i<100;i++){
            String productName = faker.commerce().productName();
            if(productService.existsByName(productName)){
                continue;
            }
            ProductDTO productDTO = ProductDTO.builder()
                            .name(productName)
                            .price((float)faker.number().numberBetween(10, 90_000_000))
                            .description(faker.lorem().sentence())
                            .thumbnail("")
                            .categoryId((long)faker.number().numberBetween(7, 10))
                            .build();
            productService.createProduct(productDTO);
        }
        return ResponseEntity.ok("Generate fake product succeccfully");
    }
}
