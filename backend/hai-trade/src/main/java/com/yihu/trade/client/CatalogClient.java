package com.yihu.trade.client;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.CatalogItemView;
import com.yihu.trade.dto.TradeDtos.ProductSnapshot;
import com.yihu.trade.dto.TradeDtos.ReserveLine;
import com.yihu.trade.dto.TradeDtos.ResolveRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "hai-catalog", url = "${clients.catalog.url:http://127.0.0.1:9002}")
public interface CatalogClient {
    @PostMapping("/internal/catalog/resolve")
    R<CatalogItemView> resolve(@RequestBody ResolveRequest request);

    @PostMapping("/internal/catalog/reserve")
    R<Void> reserve(@RequestBody List<ReserveLine> lines);

    @PostMapping("/internal/catalog/release")
    R<Void> release(@RequestBody List<ReserveLine> lines);

    @GetMapping("/internal/catalog/low-stock")
    R<List<ProductSnapshot>> lowStock(@RequestParam("threshold") int threshold);

    @GetMapping("/internal/catalog/overview")
    R<Map<String, Object>> overview();
}
