package com.yihu.care.controller;

import com.yihu.care.entity.Caregiver;
import com.yihu.care.service.CaregiverService;
import com.yihu.common.R;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/care/caregivers")
public class PublicCaregiverController {
    private final CaregiverService caregiverService;

    public PublicCaregiverController(CaregiverService caregiverService) {
        this.caregiverService = caregiverService;
    }

    @GetMapping
    public R<List<Caregiver>> list(@RequestParam(defaultValue = "6") int limit) {
        return R.ok(caregiverService.listPublic(limit));
    }

    @GetMapping("/{id}")
    public R<Caregiver> detail(@PathVariable Long id) {
        return R.ok(caregiverService.publicDetail(id));
    }
}
