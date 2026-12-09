package vn.iotstar.Controller.api;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

import java.util.Optional;
import java.util.UUID;

@Validated
@RestController
@RequestMapping(path = "/api/category")
public class CategoryAPIController {
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public ResponseEntity<Response> getAllCategory() {
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    @PostMapping("/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        return category.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Không tìm thấy Category", null)));
    }

    @PostMapping(value = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
    		@RequestParam(value = "icon", required = false) MultipartFile icon)	{
        if (!StringUtils.hasText(categoryName)) {
            return badRequest("Tên Category không được để trống");
        }
        if (categoryService.findByCategoryName(categoryName.trim()).isPresent()) {
            return badRequest("Category đã tồn tại trong hệ thống");
        }

        Category category = new Category();
        category.setCategoryName(categoryName.trim());
        if (icon != null && !icon.isEmpty()) {
            String storedName = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
        }
        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Thêm Thành công", saved));
    }

    @PutMapping(value = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam("icon") MultipartFile icon) {
        Optional<Category> found = categoryService.findById(categoryId);
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category", null));
        }

        Category category = found.get();
        if (StringUtils.hasText(categoryName)) {
            Optional<Category> duplicate = categoryService.findByCategoryName(categoryName.trim());
            if (duplicate.isPresent() && !duplicate.get().getCategoryId().equals(categoryId)) {
                return badRequest("Category đã tồn tại trong hệ thống");
            }
            category.setCategoryName(categoryName.trim());
        }
        if (icon != null && !icon.isEmpty()) {
            String previousIcon = category.getIcon();
            String storedName = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
            if (StringUtils.hasText(previousIcon)) {
                storageService.delete(previousIcon);
            }
        }

        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Cập nhật Thành công", saved));
    }

    @DeleteMapping("/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> found = categoryService.findById(categoryId);
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category", null));
        }
        Category category = found.get();
        categoryService.delete(category);
        if (StringUtils.hasText(category.getIcon())) {
            storageService.delete(category.getIcon());
        }
        return ResponseEntity.ok(new Response(true, "Xóa Thành công", category));
    }

    @GetMapping("/icons/{filename:.+}")
    public ResponseEntity<Resource> getIcon(@PathVariable String filename) {
        Resource resource = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    private ResponseEntity<Response> badRequest(String message) {
        return ResponseEntity.badRequest().body(new Response(false, message, null));
    }
}
