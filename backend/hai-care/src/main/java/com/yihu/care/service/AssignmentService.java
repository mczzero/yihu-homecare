package com.yihu.care.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yihu.care.client.TradeClient;
import com.yihu.care.dto.CareDtos.*;
import com.yihu.care.entity.Assignment;
import com.yihu.care.entity.Caregiver;
import com.yihu.care.entity.ServiceRecord;
import com.yihu.care.mapper.AssignmentMapper;
import com.yihu.care.mapper.CaregiverMapper;
import com.yihu.care.mapper.ServiceRecordMapper;
import com.yihu.common.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.yihu.care.service.RemoteSupport.data;

@Service
public class AssignmentService {
    private final AssignmentMapper assignmentMapper;
    private final ServiceRecordMapper recordMapper;
    private final CaregiverMapper caregiverMapper;
    private final CaregiverService caregiverService;
    private final TradeClient tradeClient;

    public AssignmentService(AssignmentMapper assignmentMapper, ServiceRecordMapper recordMapper,
                             CaregiverMapper caregiverMapper, CaregiverService caregiverService, TradeClient tradeClient) {
        this.assignmentMapper = assignmentMapper;
        this.recordMapper = recordMapper;
        this.caregiverMapper = caregiverMapper;
        this.caregiverService = caregiverService;
        this.tradeClient = tradeClient;
    }

    // ------------------------- 服务者工作台 -------------------------

    public Map<String, Object> staffOverview(Long userId) {
        Caregiver caregiver = requireByUser(userId);
        List<Assignment> assignments = assignmentMapper.selectList(new LambdaQueryWrapper<Assignment>()
                .eq(Assignment::getCaregiverId, caregiver.getId())
                .orderByDesc(Assignment::getAppointmentDate).orderByDesc(Assignment::getId));
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("pendingAccept", countStatus(assignments, "ASSIGNED"));
        stats.put("accepted", countStatus(assignments, "ACCEPTED"));
        stats.put("inService", countStatus(assignments, "STARTED"));
        stats.put("completed", countStatus(assignments, "COMPLETED"));
        stats.put("today", assignments.stream().filter(a -> LocalDate.now().equals(a.getAppointmentDate())
                && !Set.of("CANCELLED", "COMPLETED").contains(a.getStatus())).count());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("caregiver", caregiver);
        result.put("assignments", assignments);
        result.put("stats", stats);
        return result;
    }

    public Map<String, Object> staffDetail(Long userId, Long assignmentId) {
        Caregiver caregiver = requireByUser(userId);
        Assignment assignment = requireOwn(caregiver, assignmentId);
        return detailMap(assignment, findRecord(assignment));
    }

    @Transactional
    public Assignment accept(Long userId, Long assignmentId) {
        Caregiver caregiver = requireByUser(userId);
        Assignment assignment = requireOwn(caregiver, assignmentId);
        if (!"ASSIGNED".equals(assignment.getStatus())) {
            throw new BizException(409, "该派单当前状态无法接单，请刷新后重试");
        }
        assignment.setStatus("ACCEPTED");
        assignment.setAcceptedAt(LocalDateTime.now());
        assignmentMapper.updateById(assignment);
        return assignment;
    }

    @Transactional
    public Assignment start(Long userId, Long assignmentId) {
        Caregiver caregiver = requireByUser(userId);
        Assignment assignment = requireOwn(caregiver, assignmentId);
        if (!"ACCEPTED".equals(assignment.getStatus())) {
            throw new BizException(409, "请先确认接单，再开始服务");
        }
        data(tradeClient.changeOrderStatus(assignment.getOrderId(), new ChangeStatusRequest("IN_SERVICE",
                caregiver.getName(), caregiver.getName() + "已到达服务地址并开始本次服务")));
        assignment.setStatus("STARTED");
        assignment.setStartedAt(LocalDateTime.now());
        assignmentMapper.updateById(assignment);
        return assignment;
    }

    @Transactional
    public Map<String, Object> complete(Long userId, Long assignmentId, CompleteRequest request) {
        Caregiver caregiver = requireByUser(userId);
        Assignment assignment = requireOwn(caregiver, assignmentId);
        if (!"STARTED".equals(assignment.getStatus())) {
            throw new BizException(409, "请先开始服务，再提交完成记录");
        }
        LocalDateTime now = LocalDateTime.now();
        ServiceRecord record = new ServiceRecord();
        record.setOrderId(assignment.getOrderId());
        record.setAssignmentId(assignment.getId());
        record.setCaregiverId(caregiver.getId());
        record.setSummary(request.summary().trim());
        record.setVitalSigns(optional(request.vitalSigns()));
        record.setHealthObservation(optional(request.healthObservation()));
        record.setAdvice(optional(request.advice()));
        record.setActualDuration(request.actualDuration());
        record.setServedAt(now);
        recordMapper.insert(record);
        data(tradeClient.changeOrderStatus(assignment.getOrderId(), new ChangeStatusRequest("COMPLETED",
                caregiver.getName(), "本次服务已完成：" + request.summary().trim())));
        assignment.setStatus("COMPLETED");
        assignment.setCompletedAt(now);
        assignmentMapper.updateById(assignment);
        caregiver.setOrdersCount((caregiver.getOrdersCount() == null ? 0 : caregiver.getOrdersCount()) + 1);
        caregiver.setUpdatedAt(now);
        caregiverMapper.updateById(caregiver);
        return detailMap(assignment, record);
    }

    // ------------------------- 内部接口：派单与履约同步 -------------------------

    @Transactional
    public Assignment internalAssign(AssignRequest request) {
        if (request.orderId() == null || request.caregiverId() == null) {
            throw new BizException(400, "派单信息不完整");
        }
        Caregiver caregiver = caregiverService.requireCaregiver(request.caregiverId());
        if (caregiver.getStatus() == null || caregiver.getStatus() != 1) {
            throw new BizException(409, "该服务人员当前暂停接单，请选择其他人员");
        }
        Assignment existing = assignmentMapper.selectOne(new LambdaQueryWrapper<Assignment>()
                .eq(Assignment::getOrderId, request.orderId()).last("LIMIT 1"));
        if (existing != null) {
            if (Set.of("STARTED", "COMPLETED").contains(existing.getStatus())) {
                throw new BizException(409, "服务已开始或已完成，不能改派");
            }
            assignmentMapper.deleteById(existing.getId());
        }
        Assignment assignment = new Assignment();
        assignment.setOrderId(request.orderId());
        assignment.setOrderNo(request.orderNo());
        assignment.setUserId(request.userId());
        assignment.setUserName(request.userName());
        assignment.setCaregiverId(caregiver.getId());
        assignment.setCaregiverName(caregiver.getName());
        assignment.setAddressText(request.addressText());
        assignment.setContactName(request.contactName());
        assignment.setContactPhone(request.contactPhone());
        assignment.setPatientName(request.patientName());
        assignment.setHealthSnapshot(request.healthSnapshot());
        assignment.setServiceNote(request.serviceNote());
        assignment.setItemSummary(request.itemSummary());
        assignment.setAppointmentDate(request.appointmentDate());
        assignment.setAppointmentTime(request.appointmentTime());
        assignment.setStatus("ASSIGNED");
        assignment.setAssignedAt(LocalDateTime.now());
        assignmentMapper.insert(assignment);
        return assignment;
    }

    public Map<String, Object> internalDetail(Long orderId) {
        Assignment assignment = assignmentMapper.selectOne(new LambdaQueryWrapper<Assignment>()
                .eq(Assignment::getOrderId, orderId).last("LIMIT 1"));
        if (assignment == null) {
            throw new BizException(404, "该订单尚未派单");
        }
        return detailMap(assignment, findRecord(assignment));
    }

    @Transactional
    public void internalChangeAssignmentStatus(Long orderId, String status) {
        Assignment assignment = assignmentMapper.selectOne(new LambdaQueryWrapper<Assignment>()
                .eq(Assignment::getOrderId, orderId).last("LIMIT 1"));
        if (assignment == null) {
            return;
        }
        String target = status == null ? "" : status.trim().toUpperCase();
        if ("CANCELLED".equals(target)) {
            if (!"COMPLETED".equals(assignment.getStatus())) {
                assignment.setStatus("CANCELLED");
                assignmentMapper.updateById(assignment);
            }
        } else if ("COMPLETED".equals(target)) {
            assignment.setStatus("COMPLETED");
            if (assignment.getCompletedAt() == null) {
                assignment.setCompletedAt(LocalDateTime.now());
            }
            assignmentMapper.updateById(assignment);
        }
    }

    public Caregiver requireByUser(Long userId) {
        Caregiver caregiver = caregiverMapper.selectOne(new LambdaQueryWrapper<Caregiver>().eq(Caregiver::getUserId, userId).last("LIMIT 1"));
        if (caregiver == null) {
            throw new BizException(403, "当前账号尚未关联康护服务人员档案");
        }
        if (caregiver.getStatus() == null || caregiver.getStatus() != 1) {
            throw new BizException(403, "账号已停用，请联系平台管理员");
        }
        return caregiver;
    }

    private Assignment requireOwn(Caregiver caregiver, Long assignmentId) {
        Assignment assignment = assignmentId == null ? null : assignmentMapper.selectById(assignmentId);
        if (assignment == null) {
            throw new BizException(404, "派单不存在");
        }
        if (!caregiver.getId().equals(assignment.getCaregiverId())) {
            throw new BizException(403, "无权操作该派单");
        }
        return assignment;
    }

    private ServiceRecord findRecord(Assignment assignment) {
        return recordMapper.selectOne(new LambdaQueryWrapper<ServiceRecord>()
                .eq(ServiceRecord::getAssignmentId, assignment.getId()).last("LIMIT 1"));
    }

    private Map<String, Object> detailMap(Assignment assignment, ServiceRecord record) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assignment", assignment);
        result.put("record", record);
        return result;
    }

    private long countStatus(List<Assignment> assignments, String status) {
        return assignments.stream().filter(a -> status.equals(a.getStatus())).count();
    }

    private String optional(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
