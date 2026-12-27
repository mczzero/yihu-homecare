package com.yihu.care.controller;

import com.yihu.care.dto.CareDtos.AssignRequest;
import com.yihu.care.dto.CareDtos.AssignmentStatusRequest;
import com.yihu.care.entity.Assignment;
import com.yihu.care.entity.Caregiver;
import com.yihu.care.service.AssignmentService;
import com.yihu.care.service.CaregiverService;
import com.yihu.common.BizException;
import com.yihu.common.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/care")
public class InternalCareController {
    private final AssignmentService assignmentService;
    private final CaregiverService caregiverService;
    private final String internalKey;

    public InternalCareController(AssignmentService assignmentService, CaregiverService caregiverService,
                                  @Value("${app.internal-key}") String internalKey) {
        this.assignmentService = assignmentService;
        this.caregiverService = caregiverService;
        this.internalKey = internalKey;
    }

    @PostMapping("/assignments")
    public R<Assignment> assign(@RequestBody AssignRequest request,
                                @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(assignmentService.internalAssign(request));
    }

    @GetMapping("/assignments/order/{orderId}")
    public R<Map<String, Object>> assignment(@PathVariable Long orderId,
                                             @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(assignmentService.internalDetail(orderId));
    }

    @PostMapping("/assignments/order/{orderId}/status")
    public R<Void> changeStatus(@PathVariable Long orderId, @RequestBody AssignmentStatusRequest request,
                                @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        assignmentService.internalChangeAssignmentStatus(orderId, request.status());
        return R.ok();
    }

    @GetMapping("/caregivers")
    public R<List<Caregiver>> caregivers(@RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(caregiverService.internalList());
    }

    private void checkKey(String key) {
        if (!internalKey.equals(key)) {
            throw new BizException(403, "内部接口凭证无效");
        }
    }
}
