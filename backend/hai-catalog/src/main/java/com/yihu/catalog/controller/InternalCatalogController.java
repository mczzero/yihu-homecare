package com.yihu.catalog.controller;

import com.yihu.catalog.dto.CatalogDtos.*;
import com.yihu.catalog.entity.Product;
import com.yihu.catalog.service.CatalogService;
import com.yihu.common.BizException;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/catalog")
public class InternalCatalogController {
    private final CatalogService catalogService;
    private final String internalKey;

    public InternalCatalogController(CatalogService catalogService, @Value("${app.internal-key}") String internalKey) {
        this.catalogService = catalogService;
        this.internalKey = internalKey;
    }

    @PostMapping("/resolve")
    public R<CatalogItemView> resolve(@RequestBody ResolveRequest request,
                                      @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(catalogService.resolve(request.type(), request.id()));
    }

    @PostMapping("/reserve")
    public R<Void> reserve(@Valid @RequestBody List<ReserveLine> lines,
                           @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        catalogService.reserve(lines);
        return R.ok();
    }

    @PostMapping("/release")
    public R<Void> release(@Valid @RequestBody List<ReserveLine> lines,
                           @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        catalogService.release(lines);
        return R.ok();
    }

    @GetMapping("/low-stock")
    public R<List<Product>> lowStock(@RequestParam(defaultValue = "10") int threshold,
                                     @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(catalogService.lowStock(threshold));
    }

    @GetMapping("/overview")
    public R<Map<String, Object>> overview(@RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(catalogService.overview());
    }

    private void checkKey(String key) {
        if (!internalKey.equals(key)) {
            throw new BizException(403, "内部接口凭证无效");
        }
    }
}
