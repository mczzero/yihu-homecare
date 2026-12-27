package com.yihu.catalog.controller;

import com.yihu.catalog.dto.CatalogDtos.PackageDetail;
import com.yihu.catalog.entity.CarePackage;
import com.yihu.catalog.entity.Product;
import com.yihu.catalog.entity.ProductCategory;
import com.yihu.catalog.entity.ServiceCategory;
import com.yihu.catalog.entity.ServiceItem;
import com.yihu.catalog.service.CatalogService;
import com.yihu.common.PageResult;
import com.yihu.common.R;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class PublicCatalogController {
    private final CatalogService catalogService;

    public PublicCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/home")
    public R<Map<String, Object>> home() {
        return R.ok(catalogService.home());
    }

    @GetMapping("/categories")
    public R<List<?>> categories(@RequestParam(defaultValue = "service") String type) {
        if ("product".equalsIgnoreCase(type)) {
            List<ProductCategory> list = catalogService.productCategories();
            return R.ok(list);
        }
        List<ServiceCategory> list = catalogService.serviceCategories();
        return R.ok(list);
    }

    @GetMapping("/services")
    public R<PageResult<ServiceItem>> services(@RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(defaultValue = "popular") String sort,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "12") long size) {
        return R.ok(catalogService.services(categoryId, keyword, sort, page, size));
    }

    @GetMapping("/services/{id}")
    public R<ServiceItem> service(@PathVariable Long id) {
        return R.ok(catalogService.service(id));
    }

    @GetMapping("/products")
    public R<PageResult<Product>> products(@RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "popular") String sort,
                                           @RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "12") long size) {
        return R.ok(catalogService.products(categoryId, keyword, sort, page, size));
    }

    @GetMapping("/products/{id}")
    public R<Product> product(@PathVariable Long id) {
        return R.ok(catalogService.product(id));
    }

    @GetMapping("/packages")
    public R<List<CarePackage>> packages() {
        return R.ok(catalogService.packages());
    }

    @GetMapping("/packages/{id}")
    public R<PackageDetail> packageDetail(@PathVariable Long id) {
        return R.ok(catalogService.packageDetail(id));
    }
}
