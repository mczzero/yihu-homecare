package com.yihu.trade.client;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.AssignRequest;
import com.yihu.trade.dto.TradeDtos.AssignmentDetailView;
import com.yihu.trade.dto.TradeDtos.AssignmentStatusRequest;
import com.yihu.trade.dto.TradeDtos.CareAssignmentView;
import com.yihu.trade.dto.TradeDtos.CaregiverView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "hai-care", url = "${clients.care.url:http://127.0.0.1:9004}")
public interface CareClient {
    @PostMapping("/internal/care/assignments")
    R<CareAssignmentView> assign(@RequestBody AssignRequest request);

    @GetMapping("/internal/care/assignments/order/{orderId}")
    R<AssignmentDetailView> assignment(@PathVariable("orderId") Long orderId);

    @PostMapping("/internal/care/assignments/order/{orderId}/status")
    R<Void> changeAssignmentStatus(@PathVariable("orderId") Long orderId, @RequestBody AssignmentStatusRequest request);

    @GetMapping("/internal/care/caregivers")
    R<List<CaregiverView>> caregivers();
}
