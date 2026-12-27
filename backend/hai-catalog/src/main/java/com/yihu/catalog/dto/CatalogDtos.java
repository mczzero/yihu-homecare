package com.yihu.catalog.dto;

import com.yihu.catalog.entity.CarePackage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public final class CatalogDtos {
    private CatalogDtos() {
    }

    public record ResolveRequest(@NotBlank(message = "缺少项目类型") String type, @NotNull(message = "缺少项目编号") Long id) {
    }

    public record ReserveLine(@NotBlank(message = "缺少项目类型") String itemType,
                              @NotNull(message = "缺少项目编号") Long itemId,
                              @NotNull(message = "缺少数量") @Min(value = 1, message = "数量至少为 1") Integer quantity) {
    }

    public record ServiceRequest(
            @NotNull(message = "请选择服务分类") Long categoryId,
            @NotBlank(message = "请填写服务名称") @Size(max = 80, message = "服务名称不能超过 80 个字") String name,
            @Size(max = 150, message = "副标题不能超过 150 个字") String subtitle,
            @NotBlank(message = "请填写服务说明") String description,
            @NotNull(message = "请填写价格") @DecimalMin(value = "0.01", message = "价格必须大于 0") BigDecimal price,
            BigDecimal originalPrice,
            @NotBlank(message = "请填写计价单位") String unit,
            @Min(value = 1, message = "服务时长至少 1 分钟") Integer duration,
            String suitableFor,
            String serviceScope,
            String steps,
            @NotBlank(message = "请选择封面主题") String coverKey,
            String tags,
            BigDecimal rating,
            Integer status,
            Integer isFeatured) {
    }

    public record ProductRequest(
            @NotNull(message = "请选择商品分类") Long categoryId,
            @NotBlank(message = "请填写商品名称") @Size(max = 80, message = "商品名称不能超过 80 个字") String name,
            @Size(max = 150, message = "副标题不能超过 150 个字") String subtitle,
            @NotBlank(message = "请填写商品说明") String description,
            @NotNull(message = "请填写价格") @DecimalMin(value = "0.01", message = "价格必须大于 0") BigDecimal price,
            BigDecimal originalPrice,
            @NotNull(message = "请填写库存") @Min(value = 0, message = "库存不能为负数") Integer stock,
            @NotBlank(message = "请填写计价单位") String unit,
            @NotBlank(message = "请选择封面主题") String coverKey,
            String tags,
            Integer status,
            Integer isFeatured) {
    }

    public record StockRequest(@NotNull(message = "请填写库存") @Min(value = 0, message = "库存不能为负数") Integer stock) {
    }

    public record StatusRequest(@NotNull(message = "缺少状态") @Min(value = 0, message = "状态不正确") @Max(value = 1, message = "状态不正确") Integer status) {
    }

    public record CatalogItemView(Long id, String itemType, String name, String subtitle, String description,
                                  BigDecimal price, BigDecimal originalPrice, String unit, String coverKey,
                                  Integer status, Integer stock, Integer duration, Long categoryId, String categoryName) implements Serializable {
    }

    public record PackageLineView(String itemType, Long itemId, Integer quantity, CatalogItemView detail) implements Serializable {
    }

    public record PackageDetail(CarePackage packageInfo, List<PackageLineView> items) implements Serializable {
    }
}
