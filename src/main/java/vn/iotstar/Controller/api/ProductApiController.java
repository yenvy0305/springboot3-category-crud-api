package vn.iotstar.Controller.api;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

@Validated
@RestController
@RequestMapping(path = "/api/product")
public class ProductApiController {
    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public ProductApiController(IProductService productService,
                                ICategoryService categoryService,
                                IStorageService storageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public ResponseEntity<Response> getAllProduct() {
        return ResponseEntity.ok(new Response(true, "Thành công", productService.findAll()));
    }

    @PostMapping("/getProduct")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        Optional<Product> product = productService.findById(id);
        return product.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Không tìm thấy Product", null)));
    }

    @PostMapping(value = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam("discount") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam("status") Short status) {

        if (!StringUtils.hasText(productName)) {
            return badRequest("Tên sản phẩm không được để trống");
        }
        if (productService.findByProductName(productName.trim()).isPresent()) {
            return badRequest("Sản phẩm đã tồn tại trong hệ thống");
        }
        Optional<Category> optCate = categoryService.findById(categoryId);
        if (optCate.isEmpty()) {
            return badRequest("Category không tồn tại");
        }

        Product product = new Product();
        product.setProductName(productName.trim());
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));
        product.setCategory(optCate.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedName = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Thêm thành công", saved));
    }

    @PutMapping(value = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateProduct(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam("discount") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam("status") Short status) {

        Optional<Product> found = productService.findById(productId);
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product", null));
        }
        Optional<Category> optCate = categoryService.findById(categoryId);
        if (optCate.isEmpty()) {
            return badRequest("Category không tồn tại");
        }

        Product product = found.get();
        if (StringUtils.hasText(productName)) {
            Optional<Product> duplicate = productService.findByProductName(productName.trim());
            if (duplicate.isPresent() && !duplicate.get().getProductId().equals(productId)) {
                return badRequest("Sản phẩm đã tồn tại trong hệ thống");
            }
            product.setProductName(productName.trim());
        }
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(optCate.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String previousImage = product.getImages();
            String storedName = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
            if (StringUtils.hasText(previousImage)) {
                storageService.delete(previousImage);
            }
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Cập nhật thành công", saved));
    }

    @DeleteMapping("/deleteProduct")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        Optional<Product> found = productService.findById(productId);
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product", null));
        }
        Product product = found.get();
        productService.delete(product);
        if (StringUtils.hasText(product.getImages())) {
            storageService.delete(product.getImages());
        }
        return ResponseEntity.ok(new Response(true, "Xóa thành công", product));
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        Resource resource = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    private ResponseEntity<Response> badRequest(String message) {
        return ResponseEntity.badRequest().body(new Response(false, message, null));
    }
}