package com.yihu.trade.dto;

import com.yihu.trade.entity.CareOrder;
import com.yihu.trade.entity.OrderItem;
import com.yihu.trade.entity.OrderLog;
import com.yihu.trade.entity.Review;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class TradeDtos {
    private TradeDtos() {
    }

    public record CartAddRequest(@NotBlank(message = "缺少项目类型") String itemType,
                                 @NotNull(message = "缺少项目编号") Long itemId,
                                 @NotNull(message = "缺少数量") @Min(value = 1, message = "数量至少为 1") @Max(value = 99, message = "单次最多购买 99 件") Integer quantity) {
    }

    public record CartUpdateRequest(@NotNull(message = "缺少数量") @Min(value = 0, message = "数量不能为负数") @Max(value = 99, message = "单次最多购买 99 件") Integer quantity) {
    }

    public record CartLineView(Long id, String itemType, Long itemId, String name, String subtitle, String unit,
                               String coverKey, BigDecimal price, Integer quantity, Integer stock, boolean valid, BigDecimal subtotal) {
    }

    public record CartView(List<CartLineView> items, int totalQuantity, BigDecimal totalAmount) {
    }

    public record DirectItem(String itemType, Long itemId, Integer quantity) {
    }

    public record CreateOrderRequest(List<Long> cartItemIds, DirectItem directItem,
                                     @NotNull(message = "请选择服务地址") Long addressId,
                                     LocalDate appointmentDate, String appointmentTime,
                                     Long familyMemberId,
                                     @Size(max = 300, message = "服务备注不能超过 300 个字") String serviceNote) {
    }

    public record PayRequest(@NotBlank(message = "请选择支付方式") String method) {
    }

    public record CancelRequest(@Size(max = 300, message = "取消原因不能超过 300 个字") String reason) {
    }

    public record RefundRequest(@NotBlank(message = "请填写退款原因") @Size(max = 300, message = "退款原因不能超过 300 个字") String reason) {
    }

    public record ReviewRequest(@NotNull(message = "请选择评分") @Min(value = 1, message = "评分范围为 1-5 星") @Max(value = 5, message = "评分范围为 1-5 星") Integer rating,
                                @NotBlank(message = "请填写评价内容") @Size(min = 5, max = 500, message = "评价内容为 5-500 个字") String content,
                                @Size(max = 120, message = "评价标签过长") String tags) {
    }

    public record ReplyRequest(@NotBlank(message = "请填写回复内容") @Size(max = 500, message = "回复不能超过 500 个字") String reply) {
    }

    public record StatusRequest(@NotNull(message = "缺少状态") @Min(value = 0, message = "状态不正确") @Max(value = 1, message = "状态不正确") Integer status) {
    }

    public record DispatchRequest(@NotNull(message = "请选择服务人员") Long caregiverId) {
    }

    public record RefundDecisionRequest(@Size(max = 300, message = "处理说明不能超过 300 个字") String remark) {
    }

    public record ChangeStatusRequest(@NotBlank(message = "缺少目标状态") String status, String operator, String detail) {
    }

    public record AddressSnapshot(Long id, Long userId, String contactName, String contactPhone, String region, String detail, String tag) {
    }

    public record FamilySnapshot(Long id, Long userId, String name, String relation, String gender, Integer age,
                                 String phone, String allergies, String medicalHistory, String mobility, String careNotes) {
    }

    public record CatalogItemView(Long id, String itemType, String name, String subtitle, String description,
                                  BigDecimal price, BigDecimal originalPrice, String unit, String coverKey,
                                  Integer status, Integer stock, Integer duration, Long categoryId, String categoryName) {
    }

    public record ResolveRequest(String type, Long id) {
    }

    public record ReserveLine(String itemType, Long itemId, Integer quantity) {
    }

    public record ProductSnapshot(Long id, Long categoryId, String categoryName, String name, String subtitle,
                                  BigDecimal price, BigDecimal originalPrice, Integer stock, String unit,
                                  String coverKey, Integer status, Integer sales) {
    }

    public record CaregiverView(Long id, Long userId, String name, String title, String specialties, String tags,
                                String certifications, String intro, Integer years, BigDecimal rating, Integer ordersCount,
                                String avatarColor, Integer status) {
    }

    public record CareAssignmentView(Long id, Long orderId, String orderNo, Long userId, String userName,
                                     Long caregiverId, String caregiverName, String addressText, String contactName,
                                     String contactPhone, String patientName, String healthSnapshot, String serviceNote,
                                     String itemSummary, LocalDate appointmentDate, String appointmentTime,
                                     String status, LocalDateTime assignedAt, LocalDateTime acceptedAt,
                                     LocalDateTime startedAt, LocalDateTime completedAt) {
    }

    public record ServiceRecordView(Long id, Long orderId, Long assignmentId, Long caregiverId, String summary,
                                    String vitalSigns, String healthObservation, String advice, Integer actualDuration,
                                    LocalDateTime servedAt) {
    }

    public record AssignmentDetailView(CareAssignmentView assignment, ServiceRecordView record) {
    }

    public record AssignRequest(Long orderId, Long caregiverId, String orderNo, Long userId, String userName,
                                String addressText, String contactName, String contactPhone, String patientName,
                                String healthSnapshot, String serviceNote, String itemSummary,
                                LocalDate appointmentDate, String appointmentTime) {
    }

    public record AssignmentStatusRequest(String status) {
    }

    public record OrderView(CareOrder order, List<OrderItem> items, List<OrderLog> logs,
                            AssignmentDetailView assignment) {
    }

    public record ReviewPageView(double average, long count, List<Review> records) {
    }

    public record TrendPoint(String date, BigDecimal revenue, long orders) {
    }

    public record CategoryPoint(String name, BigDecimal amount, long orders) {
    }

    public record StaffPoint(Long id, String name, String title, String avatarColor, long completedOrders,
                             BigDecimal revenue, BigDecimal rating, Integer status) {
    }

    public record StatusPoint(String status, long count) {
    }

    public record DashboardSummary(long totalOrders, long todayOrders, BigDecimal totalRevenue, BigDecimal todayRevenue,
                                   long customerCount, long newCustomersThisMonth, long pendingDispatch, long pendingRefund,
                                   long inService, long todayAppointments, long lowStockCount, long completedOrders,
                                   double completionRate) {
    }

    public record DashboardView(DashboardSummary summary, List<TrendPoint> trend, List<CategoryPoint> categories,
                                List<StaffPoint> staff, List<StatusPoint> statuses, List<ProductSnapshot> lowStock,
                                List<OrderView> recentOrders) {
    }
}
