package vn.nutridalat.demo.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import vn.nutridalat.demo.model.Category;
import vn.nutridalat.demo.model.Product;
import vn.nutridalat.demo.repository.CategoryRepository;
import vn.nutridalat.demo.repository.ProductRepository;

/** Lần đầu chạy: tạo sẵn danh mục từ các giá trị category đang có trong bảng products. */
@Component
public class CategorySeeder implements ApplicationRunner {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategorySeeder(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Override
    public void run(ApplicationArguments args) {
        Set<String> have = new HashSet<>();
        categories.findAll().forEach(c -> have.add(c.name.toLowerCase()));
        for (Product p : products.findAll()) {
            String c = p.getCategory();
            if (c != null && !c.isBlank() && have.add(c.trim().toLowerCase())) {
                Category n = new Category();
                n.name = c.trim();
                categories.save(n);
            }
        }
    }
}
