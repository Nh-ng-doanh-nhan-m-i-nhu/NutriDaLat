package vn.nutridalat.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import vn.nutridalat.demo.config.AdminAuth;
import vn.nutridalat.demo.model.Product;
import vn.nutridalat.demo.repository.CategoryRepository;
import vn.nutridalat.demo.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final AdminAuth auth;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository,
                             AdminAuth auth) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.auth = auth;
    }

    private void validate(Product p) {
        if (p.getName() == null || p.getName().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên sản phẩm không được để trống");
        if (p.getPrice() == null || p.getPrice() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá không hợp lệ");
        String c = p.getCategory();
        if (c == null || c.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng chọn danh mục");
        // Giữ đúng chính tả của danh mục trong bảng categories
        p.setCategory(categoryRepository.findByNameIgnoreCase(c.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Danh mục \"" + c + "\" chưa tồn tại. Hãy tạo ở mục Quản lý danh mục."))
                .name);
    }

    // Công khai: trang bán hàng dùng
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Admin: kiểm tra mật khẩu khi đăng nhập
    @GetMapping("/auth")
    public void checkAuth(@RequestHeader(value = "X-Admin-Key", required = false) String key) {
        auth.require(key);
    }

    @PostMapping
    @Transactional
    public Product create(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                          @RequestBody Product p) {
        auth.require(key);
        validate(p);
        p.setId(productRepository.findMaxId() + 1); // id không tự tăng nên tự tính
        return productRepository.save(p);
    }

    @PutMapping("/{id}")
    @Transactional
    public Product update(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                          @PathVariable Long id, @RequestBody Product p) {
        auth.require(key);
        validate(p);
        Product old = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        old.setName(p.getName());
        old.setCategory(p.getCategory());
        old.setGroupName(p.getGroupName());
        old.setPrice(p.getPrice());
        old.setDescription(p.getDescription());
        return productRepository.save(old);
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                       @PathVariable Long id) {
        auth.require(key);
        if (!productRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        productRepository.deleteById(id);
    }
}
