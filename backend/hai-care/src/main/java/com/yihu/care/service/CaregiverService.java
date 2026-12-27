package com.yihu.care.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yihu.care.client.AuthClient;
import com.yihu.care.dto.CareDtos.*;
import com.yihu.care.entity.Caregiver;
import com.yihu.care.mapper.CaregiverMapper;
import com.yihu.common.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.yihu.care.service.RemoteSupport.data;

@Service
public class CaregiverService {
    private static final List<String> AVATAR_COLORS = List.of("#DCEBE4", "#F5E4DA", "#E8E3D2", "#DCE6EC", "#EFE5D8", "#E4E2EE");
    private final CaregiverMapper caregiverMapper;
    private final AuthClient authClient;

    public CaregiverService(CaregiverMapper caregiverMapper, AuthClient authClient) {
        this.caregiverMapper = caregiverMapper;
        this.authClient = authClient;
    }

    public List<Caregiver> listPublic(int limit) {
        int safeLimit = Math.max(1, Math.min(limit <= 0 ? 6 : limit, 30));
        return caregiverMapper.selectList(new LambdaQueryWrapper<Caregiver>().eq(Caregiver::getStatus, 1)
                .orderByDesc(Caregiver::getRating).orderByDesc(Caregiver::getOrdersCount).last("LIMIT " + safeLimit));
    }

    public Caregiver publicDetail(Long id) {
        Caregiver caregiver = requireCaregiver(id);
        if (caregiver.getStatus() == null || caregiver.getStatus() != 1) {
            throw new BizException(404, "该服务人员暂不可预约");
        }
        return caregiver;
    }

    public List<Caregiver> adminList(String keyword, Integer status) {
        LambdaQueryWrapper<Caregiver> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Caregiver::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(Caregiver::getName, kw).or().like(Caregiver::getTitle, kw)
                    .or().like(Caregiver::getSpecialties, kw).or().like(Caregiver::getTags, kw));
        }
        wrapper.orderByDesc(Caregiver::getStatus).orderByDesc(Caregiver::getRating).orderByAsc(Caregiver::getId);
        return caregiverMapper.selectList(wrapper);
    }

    @Transactional
    public Caregiver create(CaregiverCreateRequest request) {
        Map<String, Object> account = data(authClient.createStaffAccount(new StaffAccountRequest(
                request.username().trim(), request.phone(), request.name().trim(), request.password())));
        Long userId = Long.valueOf(String.valueOf(account.get("id")));
        try {
            long count = caregiverMapper.selectCount(null);
            LocalDateTime now = LocalDateTime.now();
            Caregiver caregiver = new Caregiver();
            caregiver.setUserId(userId);
            applyFields(caregiver, request.name(), request.title(), request.specialties(), request.tags(),
                    request.certifications(), request.intro(), request.years(), request.avatarColor(), count);
            caregiver.setRating(new BigDecimal("5.0"));
            caregiver.setOrdersCount(0);
            caregiver.setStatus(1);
            caregiver.setCreatedAt(now);
            caregiver.setUpdatedAt(now);
            caregiverMapper.insert(caregiver);
            return caregiver;
        } catch (RuntimeException ex) {
            try {
                authClient.changeUserStatus(userId, new StatusRequest(0));
            } catch (Exception ignored) {
                // 保留原始异常
            }
            throw ex;
        }
    }

    @Transactional
    public Caregiver update(Long id, CaregiverUpdateRequest request) {
        Caregiver caregiver = requireCaregiver(id);
        applyFields(caregiver, request.name(), request.title(), request.specialties(), request.tags(),
                request.certifications(), request.intro(), request.years(), request.avatarColor(), id - 1);
        caregiver.setUpdatedAt(LocalDateTime.now());
        caregiverMapper.updateById(caregiver);
        return caregiver;
    }

    @Transactional
    public Caregiver changeStatus(Long id, Integer status) {
        Caregiver caregiver = requireCaregiver(id);
        data(authClient.changeUserStatus(caregiver.getUserId(), new StatusRequest(status)));
        caregiver.setStatus(status);
        caregiver.setUpdatedAt(LocalDateTime.now());
        caregiverMapper.updateById(caregiver);
        return caregiver;
    }

    public List<Caregiver> internalList() {
        return caregiverMapper.selectList(new LambdaQueryWrapper<Caregiver>().eq(Caregiver::getStatus, 1)
                .orderByDesc(Caregiver::getRating).orderByDesc(Caregiver::getOrdersCount));
    }

    public Caregiver requireCaregiver(Long id) {
        Caregiver caregiver = id == null ? null : caregiverMapper.selectById(id);
        if (caregiver == null) {
            throw new BizException(404, "康护服务人员不存在");
        }
        return caregiver;
    }

    private void applyFields(Caregiver c, String name, String title, String specialties, String tags,
                             String certifications, String intro, Integer years, String avatarColor, long colorSeed) {
        c.setName(name.trim());
        c.setTitle(title.trim());
        c.setSpecialties(specialties.trim());
        c.setTags(tags.trim());
        c.setCertifications(StringUtils.hasText(certifications) ? certifications.trim() : "已通过平台服务资质审核");
        c.setIntro(intro.trim());
        c.setYears(years);
        String color = StringUtils.hasText(avatarColor) ? avatarColor.trim() : AVATAR_COLORS.get((int) (Math.abs(colorSeed) % AVATAR_COLORS.size()));
        if (!color.matches("^#[0-9a-fA-F]{6}$")) {
            color = AVATAR_COLORS.get((int) (Math.abs(colorSeed) % AVATAR_COLORS.size()));
        }
        c.setAvatarColor(color);
    }
}
