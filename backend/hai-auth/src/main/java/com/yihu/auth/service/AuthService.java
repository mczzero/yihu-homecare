package com.yihu.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yihu.auth.dto.AuthDtos.*;
import com.yihu.auth.entity.Address;
import com.yihu.auth.entity.AppUser;
import com.yihu.auth.entity.FamilyMember;
import com.yihu.auth.entity.Favorite;
import com.yihu.auth.mapper.AddressMapper;
import com.yihu.auth.mapper.AppUserMapper;
import com.yihu.auth.mapper.FamilyMemberMapper;
import com.yihu.auth.mapper.FavoriteMapper;
import com.yihu.common.BizException;
import com.yihu.common.JwtPayload;
import com.yihu.common.JwtUtils;
import com.yihu.common.PageResult;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AuthService {
    private static final Set<String> FAVORITE_TYPES = Set.of("SERVICE", "PRODUCT", "PACKAGE");
    private final AppUserMapper userMapper;
    private final AddressMapper addressMapper;
    private final FamilyMemberMapper familyMapper;
    private final FavoriteMapper favoriteMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisSecurityService redisSecurityService;

    public AuthService(AppUserMapper userMapper, AddressMapper addressMapper, FamilyMemberMapper familyMapper,
                       FavoriteMapper favoriteMapper, PasswordEncoder passwordEncoder, JwtUtils jwtUtils,
                       RedisSecurityService redisSecurityService) {
        this.userMapper = userMapper;
        this.addressMapper = addressMapper;
        this.familyMapper = familyMapper;
        this.favoriteMapper = favoriteMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.redisSecurityService = redisSecurityService;
    }

    public LoginResponse login(LoginRequest request) {
        String account = request.account().trim();
        String accountKey = account.toLowerCase(Locale.ROOT);
        if (redisSecurityService.isLoginLocked(accountKey)) {
            throw loginLockedException();
        }
        AppUser user = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .and(q -> q.eq(AppUser::getUsername, account).or().eq(AppUser::getPhone, account))
                .last("LIMIT 1"));
        if (user == null || !matches(request.password(), user.getPassword())) {
            int failures = redisSecurityService.recordLoginFailure(accountKey);
            if (failures >= redisSecurityService.getMaxLoginFailures()) {
                throw loginLockedException();
            }
            throw new BizException(400, "账号或密码不正确");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已停用，请联系平台客服");
        }
        redisSecurityService.clearLoginFailures(accountKey);
        if (user.getPassword().startsWith("{noop}")) {
            user.setPassword(passwordEncoder.encode(request.password()));
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
        String token = jwtUtils.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toView(user));
    }

    public Map<String, Object> logout(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            throw new BizException(401, "登录状态已失效，请重新登录");
        }
        try {
            JwtPayload payload = jwtUtils.parse(authorization.substring(7).trim());
            long remainingSeconds = Math.max(1L, Duration.between(Instant.now(), payload.expiresAt()).getSeconds() + 1L);
            boolean revoked = redisSecurityService.revokeToken(payload.jti(), remainingSeconds);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("revoked", revoked);
            result.put("redisEnabled", redisSecurityService.isRedisEnabled());
            return result;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BizException(401, "登录状态已失效，请重新登录");
        }
    }

    private BizException loginLockedException() {
        int minutes = Math.max(1, (redisSecurityService.getLoginLockSeconds() + 59) / 60);
        return new BizException(429, "登录失败次数过多，请 " + minutes + " 分钟后再试");
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getUsername, request.username().trim())) > 0) {
            throw new BizException(409, "该用户名已被使用，请换一个试试");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getPhone, request.phone())) > 0) {
            throw new BizException(409, "该手机号已注册，可直接登录");
        }
        LocalDateTime now = LocalDateTime.now();
        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname().trim());
        user.setPhone(request.phone());
        user.setRole("CUSTOMER");
        user.setStatus(1);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
        String token = jwtUtils.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toView(user));
    }

    public UserView me(Long userId) {
        return toView(requireUser(userId));
    }

    public UserView updateProfile(Long userId, ProfileRequest request) {
        AppUser user = requireUser(userId);
        AppUser phoneOwner = userMapper.selectOne(new LambdaQueryWrapper<AppUser>().eq(AppUser::getPhone, request.phone()).last("LIMIT 1"));
        if (phoneOwner != null && !phoneOwner.getId().equals(userId)) {
            throw new BizException(409, "该手机号已被其他账号使用");
        }
        user.setNickname(request.nickname().trim());
        user.setPhone(request.phone());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return toView(user);
    }

    public void changePassword(Long userId, ChangePasswordRequest request) {
        AppUser user = requireUser(userId);
        if (!matches(request.oldPassword(), user.getPassword())) {
            throw new BizException(400, "原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public PageResult<UserView> adminList(String keyword, String role, Integer status, long page, long size) {
        LambdaQueryWrapper<AppUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(AppUser::getUsername, keyword.trim()).or()
                    .like(AppUser::getNickname, keyword.trim()).or().like(AppUser::getPhone, keyword.trim()));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(AppUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(AppUser::getStatus, status);
        }
        wrapper.orderByDesc(AppUser::getCreatedAt);
        Page<AppUser> result = userMapper.selectPage(new Page<>(page, Math.min(size, 100)), wrapper);
        List<UserView> records = result.getRecords().stream().map(this::toView).toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void adminChangeStatus(Long operatorId, Long targetId, Integer status) {
        AppUser target = requireUser(targetId);
        if (targetId.equals(operatorId)) {
            throw new BizException(400, "不能停用当前登录账号");
        }
        if (!"CUSTOMER".equals(target.getRole())) {
            throw new BizException(400, "管理员或服务者账号请到对应管理入口启停");
        }
        target.setStatus(status);
        target.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(target);
        if (status == 0) {
            redisSecurityService.revokeAllUserTokens(targetId);
        }
    }

    // ------------------------- 地址簿 -------------------------

    public List<Address> addresses(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault).orderByDesc(Address::getUpdatedAt));
    }

    @Transactional
    public Address addAddress(Long userId, AddressRequest request) {
        LocalDateTime now = LocalDateTime.now();
        long count = addressMapper.selectCount(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
        boolean makeDefault = Boolean.TRUE.equals(request.isDefault()) || count == 0;
        if (makeDefault) {
            clearDefaultAddress(userId);
        }
        Address address = new Address();
        address.setUserId(userId);
        copyAddress(request, address);
        address.setIsDefault(makeDefault ? 1 : 0);
        address.setCreatedAt(now);
        address.setUpdatedAt(now);
        addressMapper.insert(address);
        return address;
    }

    @Transactional
    public Address updateAddress(Long userId, Long id, AddressRequest request) {
        Address address = requireAddress(id, userId);
        if (Boolean.TRUE.equals(request.isDefault())) {
            clearDefaultAddress(userId);
            address.setIsDefault(1);
        }
        copyAddress(request, address);
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
        return address;
    }

    @Transactional
    public void deleteAddress(Long userId, Long id) {
        Address address = requireAddress(id, userId);
        addressMapper.deleteById(id);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            Address next = addressMapper.selectOne(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)
                    .orderByDesc(Address::getUpdatedAt).last("LIMIT 1"));
            if (next != null) {
                next.setIsDefault(1);
                next.setUpdatedAt(LocalDateTime.now());
                addressMapper.updateById(next);
            }
        }
    }

    public Address requireAddress(Long id, Long userId) {
        Address address = id == null ? null : addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BizException(404, "地址不存在或无权使用");
        }
        return address;
    }

    private void copyAddress(AddressRequest request, Address address) {
        address.setContactName(request.contactName().trim());
        address.setContactPhone(request.contactPhone());
        address.setRegion(request.region().trim());
        address.setDetail(request.detail().trim());
        address.setTag(StringUtils.hasText(request.tag()) ? request.tag().trim() : "家");
    }

    private void clearDefaultAddress(Long userId) {
        addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                .eq(Address::getUserId, userId).set(Address::getIsDefault, 0));
    }

    // ------------------------- 家庭健康档案 -------------------------

    public List<FamilyMember> family(Long userId) {
        return familyMapper.selectList(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId)
                .orderByAsc(FamilyMember::getId));
    }

    public FamilyMember addFamily(Long userId, FamilyRequest request) {
        FamilyMember member = new FamilyMember();
        member.setUserId(userId);
        copyFamily(request, member);
        LocalDateTime now = LocalDateTime.now();
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        familyMapper.insert(member);
        return member;
    }

    public FamilyMember updateFamily(Long userId, Long id, FamilyRequest request) {
        FamilyMember member = requireFamily(id, userId);
        copyFamily(request, member);
        member.setUpdatedAt(LocalDateTime.now());
        familyMapper.updateById(member);
        return member;
    }

    public void deleteFamily(Long userId, Long id) {
        requireFamily(id, userId);
        familyMapper.deleteById(id);
    }

    public FamilyMember requireFamily(Long id, Long userId) {
        FamilyMember member = id == null ? null : familyMapper.selectById(id);
        if (member == null || !member.getUserId().equals(userId)) {
            throw new BizException(404, "家庭成员健康档案不存在或无权使用");
        }
        return member;
    }

    private void copyFamily(FamilyRequest request, FamilyMember member) {
        member.setName(request.name().trim());
        member.setRelation(request.relation().trim());
        member.setGender(request.gender());
        member.setAge(request.age());
        member.setPhone(request.phone());
        member.setAllergies(defaultText(request.allergies(), "无已知过敏史"));
        member.setMedicalHistory(defaultText(request.medicalHistory(), "暂无"));
        member.setMobility(StringUtils.hasText(request.mobility()) ? request.mobility().trim() : "行动自如");
        member.setCareNotes(defaultText(request.careNotes(), "暂无特殊照护备注"));
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    // ------------------------- 收藏 -------------------------

    public List<Favorite> favorites(Long userId) {
        return favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt));
    }

    @Transactional
    public FavoriteResult toggleFavorite(Long userId, FavoriteRequest request) {
        String type = request.targetType().trim().toUpperCase();
        if (!FAVORITE_TYPES.contains(type)) {
            throw new BizException(400, "不支持的收藏类型");
        }
        Favorite existing = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getTargetType, type).eq(Favorite::getTargetId, request.targetId())
                .last("LIMIT 1"));
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
            return new FavoriteResult(false);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(request.targetId());
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);
        return new FavoriteResult(true);
    }

    // ------------------------- 内部接口 -------------------------

    public StaffAccountResult createStaffAccount(StaffAccountRequest request) {
        String username = request.username().trim();
        if (userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getUsername, username)) > 0) {
            throw new BizException(409, "登录账号已存在，请更换");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getPhone, request.phone())) > 0) {
            throw new BizException(409, "手机号已被其他账号使用");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(StringUtils.hasText(request.password()) ? request.password() : "123456"));
        user.setNickname(request.nickname().trim());
        user.setPhone(request.phone());
        user.setRole("STAFF");
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return new StaffAccountResult(user.getId(), user.getUsername(), user.getNickname(), user.getPhone());
    }

    public void internalChangeUserStatus(Long userId, Integer status) {
        AppUser user = requireUser(userId);
        user.setStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        if (status == 0) {
            redisSecurityService.revokeAllUserTokens(userId);
        }
    }

    public Map<String, Object> stats() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("customerCount", userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getRole, "CUSTOMER")));
        result.put("newCustomersThisMonth", userMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getRole, "CUSTOMER").ge(AppUser::getCreatedAt, monthStart)));
        result.put("staffCount", userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getRole, "STAFF")));
        return result;
    }

    private AppUser requireUser(Long userId) {
        AppUser user = userId == null ? null : userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return user;
    }

    private boolean matches(String raw, String stored) {
        if (stored == null) {
            return false;
        }
        if (stored.startsWith("{noop}")) {
            return stored.substring(6).equals(raw);
        }
        return passwordEncoder.matches(raw, stored);
    }

    private UserView toView(AppUser user) {
        return new UserView(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(), user.getRole(), user.getStatus(), user.getCreatedAt());
    }
}
