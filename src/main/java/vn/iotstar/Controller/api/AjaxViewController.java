package vn.iotstar.Controller.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AjaxViewController {

    @GetMapping("/categories-ajax")
    public String categoryAjax() {
        return "admin/category-ajax";
    }

    @GetMapping("/products-ajax")
    public String productAjax() {
        return "admin/product-ajax";
    }
}