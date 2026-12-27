package com.yihu.care.controller;

import com.yihu.care.dto.CareDtos.CompleteRequest;
import com.yihu.care.entity.Assignment;
import com.yihu.care.service.AssignmentService;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/care/staff")
public class StaffController {
    private final AssignmentService assignmentService;

    public StaffController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/overview")
    public R<Map<String, Object>> overview(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(assignmentService.staffOverview(userId));
    }

    @GetMapping("/assignments/{id}")
    public R<Map<String, Object>> detail(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok(assignmentService.staffDetail(userId, id));
    }

    @PostMapping("/assignments/{id}/accept")
    public R<Assignment> accept(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok("接单成功，请按约定时间上门服务", assignmentService.accept(userId, id));
    }

    @PostMapping("/assignments/{id}/start")
    public R<Assignment> start(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok("服务已开始，请认真完成本次照护", assignmentService.start(userId, id));
    }

    @PostMapping("/assignments/{id}/complete")
    public R<Map<String, Object>> complete(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                                           @Valid @RequestBody CompleteRequest request) {
        return R.ok("服务已完成，感谢您的认真付出", assignmentService.complete(userId, id, request));
    }
}
