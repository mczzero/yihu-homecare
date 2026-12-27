package com.yihu.care.controller;

import com.yihu.care.dto.CareDtos.CaregiverCreateRequest;
import com.yihu.care.dto.CareDtos.CaregiverUpdateRequest;
import com.yihu.care.dto.CareDtos.StatusRequest;
import com.yihu.care.entity.Caregiver;
import com.yihu.care.service.CaregiverService;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/care/admin/caregivers")
public class AdminCaregiverController {
    private final CaregiverService caregiverService;

    public AdminCaregiverController(CaregiverService caregiverService) {
        this.caregiverService = caregiverService;
    }

    @GetMapping
    public R<List<Caregiver>> list(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer status) {
        return R.ok(caregiverService.adminList(keyword, status));
    }

    @PostMapping
    public R<Caregiver> create(@Valid @RequestBody CaregiverCreateRequest request) {
        return R.ok("服务人员档案已创建，初始密码为 " + (request.password() == null || request.password().isBlank() ? "123456" : "所设密码"),
                caregiverService.create(request));
    }

    @PutMapping("/{id}")
    public R<Caregiver> update(@PathVariable Long id, @Valid @RequestBody CaregiverUpdateRequest request) {
        return R.ok("服务人员资料已更新", caregiverService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public R<Caregiver> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return R.ok(request.status() == 1 ? "已恢复接单" : "已暂停接单", caregiverService.changeStatus(id, request.status()));
    }
}
