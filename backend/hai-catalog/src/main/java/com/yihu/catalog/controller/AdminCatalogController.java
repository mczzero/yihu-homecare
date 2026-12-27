package com.yihu.catalog.controller;

import com.yihu.catalog.dto.CatalogDtos.*;
import com.yihu.catalog.entity.Product;
import com.yihu.catalog.entity.ServiceItem;
import com.yihu.catalog.service.CatalogService;
import com.yihu.common.PageResult;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog/admin")
public class AdminCatalogController {
    private final CatalogService catalogService;

    public AdminCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/services")
    public R<PageResult<ServiceItem>> services(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        return R.ok(catalogService.adminServices(keyword, categoryId, status, page, size));
    }

    @PostMapping("/services")
    public R<ServiceItem> createService(@Valid @RequestBody ServiceRequest request) {
        return R.ok("服务已创建", catalogService.createService(request));
    }

    @PutMapping("/services/{id}")
    public R<ServiceItem> updateService(@PathVariable Long id, @Valid @RequestBody ServiceRequest request) {
        return R.ok("服务已更新", catalogService.updateService(id, request));
    }

    @PatchMapping("/services/{id}/status")
    public R<ServiceItem> changeServiceStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return R.ok(request.status() == 1 ? "服务已上架" : "服务已下架", catalogService.changeServiceStatus(id, request.status()));
    }

    @GetMapping("/products")
    public R<PageResult<Product>> products(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size) {
        return R.ok(catalogService.adminProducts(keyword, categoryId, status, page, size));
    }

    @PostMapping("/products")
    public R<Product> createProduct(@Valid @RequestBody ProductRequest request) {
        return R.ok("商品已创建", catalogService.createProduct(request));
    }

    @PutMapping("/products/{id}")
    public R<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return R.ok("商品已更新", catalogService.updateProduct(id, request));
    }

    @PatchMapping("/products/{id}/status")
    public R<Product> changeProductStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return R.ok(request.status() == 1 ? "商品已上架" : "商品已下架", catalogService.changeProductStatus(id, request.status()));
    }

    @PatchMapping("/products/{id}/stock")
    public R<Product> changeProductStock(@PathVariable Long id, @Valid @RequestBody StockRequest request) {
        return R.ok("库存已调整", catalogService.changeProductStock(id, request.stock()));
    }
}
