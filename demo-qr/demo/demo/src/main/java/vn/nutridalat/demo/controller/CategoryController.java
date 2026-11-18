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
import vn.nutridalat.demo.model.Category;
import vn.nutridalat.demo.repository.CategoryRepository;
import vn.nutridalat.demo.repository.ProductRepository;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final AdminAuth auth;

    public CategoryController(CategoryRepository categories, ProductRepository products, AdminAuth auth) {
        this.categories = categories;
        this.products = products;
        this.auth = auth;
    }

    public record CategoryReq(String name) {}

    private String cleanName(CategoryReq r) {
        String n = r == null || r.name() == null ? "" : r.name().trim();
        if (n.isEmpty() || n.length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên danh mục phải từ 1 đến 100 ký tự");
        return n;
    }

    @GetMapping
    public List<Category> list() {
        return categories.findAll().stream()
                .sorted((a, b) -> a.name.compareToIgnoreCase(b.name)).toList();
    }

    @PostMapping
    public Category create(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                           @RequestBody CategoryReq req) {
        auth.require(key);
        String name = cleanName(req);
        if (categories.findByNameIgnoreCase(name).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Danh mục đã tồn tại");
        Category c = new Category();
        c.name = name;
        return categories.save(c);
    }

    /** Đổi tên danh mục: các sản phẩm thuộc danh mục cũng được đổi theo. */
    @PutMapping("/{id}")
    @Transactional
    public Category rename(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                           @PathVariable Long id, @RequestBody CategoryReq req) {
        auth.require(key);
        String name = cleanName(req);
        Category c = categories.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục"));
        categories.findByNameIgnoreCase(name).ifPresent(o -> {
            if (!o.id.equals(id))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Đã có danh mục trùng tên");
        });
        String old = c.name;
        c.name = name;
        categories.save(c);
        products.renameCategory(old, name);
        return c;
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                       @PathVariable Long id) {
        auth.require(key);
        Category c = categories.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục"));
        long n = products.countByCategory(c.name);
        if (n > 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Còn " + n + " sản phẩm thuộc danh mục này. Hãy chuyển hoặc xóa chúng trước.");
        categories.deleteById(id);
    }
}
