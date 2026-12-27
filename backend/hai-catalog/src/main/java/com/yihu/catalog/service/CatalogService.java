package com.yihu.catalog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yihu.catalog.dto.CatalogDtos.*;
import com.yihu.catalog.entity.*;
import com.yihu.catalog.mapper.*;
import com.yihu.common.BizException;
import com.yihu.common.PageResult;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    private final ServiceCategoryMapper serviceCategoryMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ServiceItemMapper serviceMapper;
    private final ProductMapper productMapper;
    private final CarePackageMapper packageMapper;
    private final PackageItemMapper packageItemMapper;

    public CatalogService(ServiceCategoryMapper serviceCategoryMapper, ProductCategoryMapper productCategoryMapper,
                          ServiceItemMapper serviceMapper, ProductMapper productMapper,
                          CarePackageMapper packageMapper, PackageItemMapper packageItemMapper) {
        this.serviceCategoryMapper = serviceCategoryMapper;
        this.productCategoryMapper = productCategoryMapper;
        this.serviceMapper = serviceMapper;
        this.productMapper = productMapper;
        this.packageMapper = packageMapper;
        this.packageItemMapper = packageItemMapper;
    }

    // ------------------------- 首页与公开查询 -------------------------

    @Cacheable(cacheNames = "catalogHome", key = "'home'")
    public Map<String, Object> home() {
        Map<String, Object> result = new LinkedHashMap<>();
        List<ServiceCategory> categories = serviceCategories();
        List<ServiceItem> featuredServices = fillServiceCategories(serviceMapper.selectList(
                new LambdaQueryWrapper<ServiceItem>().eq(ServiceItem::getStatus, 1).eq(ServiceItem::getIsFeatured, 1)
                        .orderByDesc(ServiceItem::getSales).last("LIMIT 6")));
        List<Product> featuredProducts = fillProductCategories(productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1).eq(Product::getIsFeatured, 1)
                        .orderByDesc(Product::getSales).last("LIMIT 4")));
        result.put("categories", categories);
        result.put("featuredServices", featuredServices);
        result.put("featuredProducts", featuredProducts);
        result.put("packages", packages());
        result.put("stats", overview());
        return result;
    }

    @Cacheable(cacheNames = "catalogCategories", key = "'service'")
    public List<ServiceCategory> serviceCategories() {
        return serviceCategoryMapper.selectList(new LambdaQueryWrapper<ServiceCategory>()
                .eq(ServiceCategory::getStatus, 1).orderByAsc(ServiceCategory::getSortOrder));
    }

    @Cacheable(cacheNames = "catalogCategories", key = "'product'")
    public List<ProductCategory> productCategories() {
        return productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getStatus, 1).orderByAsc(ProductCategory::getSortOrder));
    }

    @Cacheable(cacheNames = "catalogServices", keyGenerator = "catalogKeyGenerator")
    public PageResult<ServiceItem> services(Long categoryId, String keyword, String sort, long page, long size) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(ServiceItem::getCategoryId, categoryId);
        }
        applyServiceFilters(wrapper, keyword);
        applyServiceSort(wrapper, sort);
        Page<ServiceItem> result = serviceMapper.selectPage(new Page<>(page, clampSize(size)), wrapper);
        fillServiceCategories(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Cacheable(cacheNames = "catalogServices", key = "#id")
    public ServiceItem service(Long id) {
        ServiceItem item = requireService(id);
        if (item.getStatus() == null || item.getStatus() != 1) {
            throw new BizException(404, "该服务已下架，看看其他服务吧");
        }
        item.setCategoryName(categoryName(item.getCategoryId()));
        return item;
    }

    @Cacheable(cacheNames = "catalogProducts", keyGenerator = "catalogKeyGenerator")
    public PageResult<Product> products(Long categoryId, String keyword, String sort, long page, long size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        applyProductFilters(wrapper, keyword);
        applyProductSort(wrapper, sort);
        Page<Product> result = productMapper.selectPage(new Page<>(page, clampSize(size)), wrapper);
        fillProductCategories(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Cacheable(cacheNames = "catalogProducts", key = "#id")
    public Product product(Long id) {
        Product item = requireProduct(id);
        if (item.getStatus() == null || item.getStatus() != 1) {
            throw new BizException(404, "该商品已下架，看看其他好物吧");
        }
        item.setCategoryName(productCategoryName(item.getCategoryId()));
        return item;
    }

    @Cacheable(cacheNames = "catalogPackages", key = "'all'")
    public List<CarePackage> packages() {
        return packageMapper.selectList(new LambdaQueryWrapper<CarePackage>().eq(CarePackage::getStatus, 1)
                .orderByDesc(CarePackage::getIsFeatured).orderByDesc(CarePackage::getSales));
    }

    @Cacheable(cacheNames = "catalogPackages", key = "#id")
    public PackageDetail packageDetail(Long id) {
        CarePackage info = requirePackage(id);
        if (info.getStatus() == null || info.getStatus() != 1) {
            throw new BizException(404, "该康护套餐已下架");
        }
        List<PackageItem> items = packageItemMapper.selectList(new LambdaQueryWrapper<PackageItem>()
                .eq(PackageItem::getPackageId, id).orderByAsc(PackageItem::getId));
        List<PackageLineView> lines = items.stream()
                .map(it -> new PackageLineView(it.getItemType(), it.getItemId(), it.getQuantity(), resolve(it.getItemType(), it.getItemId())))
                .collect(Collectors.toList());
        return new PackageDetail(info, lines);
    }

    // ------------------------- 后台管理 -------------------------

    public PageResult<ServiceItem> adminServices(String keyword, Long categoryId, Integer status, long page, long size) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(ServiceItem::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(ServiceItem::getStatus, status);
        }
        applyServiceFilters(wrapper, keyword);
        wrapper.orderByDesc(ServiceItem::getUpdatedAt);
        Page<ServiceItem> result = serviceMapper.selectPage(new Page<>(page, clampSize(size)), wrapper);
        fillServiceCategories(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogServices", "catalogHome", "catalogPackages"}, allEntries = true)
    public ServiceItem createService(ServiceRequest request) {
        requireServiceCategory(request.categoryId());
        LocalDateTime now = LocalDateTime.now();
        ServiceItem item = new ServiceItem();
        item.setCategoryId(request.categoryId());
        item.setName(request.name().trim());
        item.setSubtitle(defaultText(request.subtitle(), "专业康护人员上门服务"));
        item.setDescription(request.description().trim());
        item.setPrice(money(request.price()));
        item.setOriginalPrice(request.originalPrice() == null ? money(request.price()) : money(request.originalPrice()));
        item.setUnit(request.unit().trim());
        item.setDuration(request.duration() == null ? 60 : request.duration());
        item.setSuitableFor(defaultText(request.suitableFor(), "有居家康护需求的人群"));
        item.setServiceScope(defaultText(request.serviceScope(), "服务前评估|专业上门服务|健康与护理指导"));
        item.setSteps(defaultText(request.steps(), "在线预约|服务前沟通|专业上门|服务后回访"));
        item.setCoverKey(defaultText(request.coverKey(), "care"));
        item.setTags(defaultText(request.tags(), "专业上门,全程可追溯"));
        item.setRating(request.rating() == null ? new BigDecimal("5.0") : request.rating());
        item.setSales(0);
        item.setStatus(request.status() == null ? 1 : request.status());
        item.setIsFeatured(request.isFeatured() == null ? 0 : request.isFeatured());
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        serviceMapper.insert(item);
        item.setCategoryName(categoryName(item.getCategoryId()));
        return item;
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogServices", "catalogHome", "catalogPackages"}, allEntries = true)
    public ServiceItem updateService(Long id, ServiceRequest request) {
        requireServiceCategory(request.categoryId());
        ServiceItem item = requireService(id);
        item.setCategoryId(request.categoryId());
        item.setName(request.name().trim());
        item.setSubtitle(defaultText(request.subtitle(), "专业康护人员上门服务"));
        item.setDescription(request.description().trim());
        item.setPrice(money(request.price()));
        item.setOriginalPrice(request.originalPrice() == null ? money(request.price()) : money(request.originalPrice()));
        item.setUnit(request.unit().trim());
        item.setDuration(request.duration() == null ? 60 : request.duration());
        item.setSuitableFor(defaultText(request.suitableFor(), "有居家康护需求的人群"));
        item.setServiceScope(defaultText(request.serviceScope(), "服务前评估|专业上门服务|健康与护理指导"));
        item.setSteps(defaultText(request.steps(), "在线预约|服务前沟通|专业上门|服务后回访"));
        item.setCoverKey(defaultText(request.coverKey(), "care"));
        item.setTags(defaultText(request.tags(), "专业上门,全程可追溯"));
        if (request.rating() != null) {
            item.setRating(request.rating());
        }
        if (request.status() != null) {
            item.setStatus(request.status());
        }
        if (request.isFeatured() != null) {
            item.setIsFeatured(request.isFeatured());
        }
        item.setUpdatedAt(LocalDateTime.now());
        serviceMapper.updateById(item);
        item.setCategoryName(categoryName(item.getCategoryId()));
        return item;
    }

    @CacheEvict(cacheNames = {"catalogServices", "catalogHome", "catalogPackages"}, allEntries = true)
    public ServiceItem changeServiceStatus(Long id, Integer status) {
        ServiceItem item = requireService(id);
        item.setStatus(status);
        item.setUpdatedAt(LocalDateTime.now());
        serviceMapper.updateById(item);
        return item;
    }

    public PageResult<Product> adminProducts(String keyword, Long categoryId, Integer status, long page, long size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        applyProductFilters(wrapper, keyword);
        wrapper.orderByDesc(Product::getUpdatedAt);
        Page<Product> result = productMapper.selectPage(new Page<>(page, clampSize(size)), wrapper);
        fillProductCategories(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogProducts", "catalogHome", "catalogPackages"}, allEntries = true)
    public Product createProduct(ProductRequest request) {
        requireProductCategory(request.categoryId());
        LocalDateTime now = LocalDateTime.now();
        Product item = new Product();
        item.setCategoryId(request.categoryId());
        item.setName(request.name().trim());
        item.setSubtitle(defaultText(request.subtitle(), "严选居家康护好物"));
        item.setDescription(request.description().trim());
        item.setPrice(money(request.price()));
        item.setOriginalPrice(request.originalPrice() == null ? money(request.price()) : money(request.originalPrice()));
        item.setStock(request.stock());
        item.setUnit(request.unit().trim());
        item.setCoverKey(defaultText(request.coverKey(), "supplies"));
        item.setTags(defaultText(request.tags(), "品质严选,居家常备"));
        item.setSales(0);
        item.setStatus(request.status() == null ? 1 : request.status());
        item.setIsFeatured(request.isFeatured() == null ? 0 : request.isFeatured());
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        productMapper.insert(item);
        item.setCategoryName(productCategoryName(item.getCategoryId()));
        return item;
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogProducts", "catalogHome", "catalogPackages"}, allEntries = true)
    public Product updateProduct(Long id, ProductRequest request) {
        requireProductCategory(request.categoryId());
        Product item = requireProduct(id);
        item.setCategoryId(request.categoryId());
        item.setName(request.name().trim());
        item.setSubtitle(defaultText(request.subtitle(), "严选居家康护好物"));
        item.setDescription(request.description().trim());
        item.setPrice(money(request.price()));
        item.setOriginalPrice(request.originalPrice() == null ? money(request.price()) : money(request.originalPrice()));
        item.setStock(request.stock());
        item.setUnit(request.unit().trim());
        item.setCoverKey(defaultText(request.coverKey(), "supplies"));
        item.setTags(defaultText(request.tags(), "品质严选,居家常备"));
        if (request.status() != null) {
            item.setStatus(request.status());
        }
        if (request.isFeatured() != null) {
            item.setIsFeatured(request.isFeatured());
        }
        item.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(item);
        item.setCategoryName(productCategoryName(item.getCategoryId()));
        return item;
    }

    @CacheEvict(cacheNames = {"catalogProducts", "catalogHome", "catalogPackages"}, allEntries = true)
    public Product changeProductStatus(Long id, Integer status) {
        Product item = requireProduct(id);
        item.setStatus(status);
        item.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(item);
        return item;
    }

    @CacheEvict(cacheNames = {"catalogProducts", "catalogHome", "catalogPackages"}, allEntries = true)
    public Product changeProductStock(Long id, Integer stock) {
        Product item = requireProduct(id);
        item.setStock(stock);
        item.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(item);
        return item;
    }

    // ------------------------- 内部接口：解析、预占与释放 -------------------------

    public CatalogItemView resolve(String type, Long id) {
        String normalized = type == null ? "" : type.trim().toUpperCase();
        return switch (normalized) {
            case "SERVICE" -> {
                ServiceItem item = serviceMapper.selectById(id);
                if (item == null) {
                    throw new BizException(404, "所选服务不存在");
                }
                yield new CatalogItemView(item.getId(), "SERVICE", item.getName(), item.getSubtitle(), item.getDescription(),
                        item.getPrice(), item.getOriginalPrice(), item.getUnit(), item.getCoverKey(), item.getStatus(), null,
                        item.getDuration(), item.getCategoryId(), categoryName(item.getCategoryId()));
            }
            case "PRODUCT" -> {
                Product item = productMapper.selectById(id);
                if (item == null) {
                    throw new BizException(404, "所选商品不存在");
                }
                yield new CatalogItemView(item.getId(), "PRODUCT", item.getName(), item.getSubtitle(), item.getDescription(),
                        item.getPrice(), item.getOriginalPrice(), item.getUnit(), item.getCoverKey(), item.getStatus(),
                        item.getStock(), null, item.getCategoryId(), productCategoryName(item.getCategoryId()));
            }
            case "PACKAGE" -> {
                CarePackage item = packageMapper.selectById(id);
                if (item == null) {
                    throw new BizException(404, "所选康护套餐不存在");
                }
                yield new CatalogItemView(item.getId(), "PACKAGE", item.getName(), item.getSubtitle(), item.getDescription(),
                        item.getPrice(), item.getOriginalPrice(), item.getUnit(), item.getCoverKey(), item.getStatus(), null,
                        null, null, "康护套餐");
            }
            default -> throw new BizException(400, "不支持的项目类型：" + type);
        };
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogHome", "catalogServices", "catalogProducts", "catalogPackages"}, allEntries = true)
    public void reserve(List<ReserveLine> lines) {
        for (Map.Entry<String, Integer> entry : mergeLines(lines).entrySet()) {
            String[] key = entry.getKey().split(":");
            String type = key[0];
            Long id = Long.valueOf(key[1]);
            int quantity = entry.getValue();
            CatalogItemView item = resolve(type, id);
            if (item.status() == null || item.status() != 1) {
                throw new BizException(409, "「" + item.name() + "」已下架，请移除后重试");
            }
            if ("PRODUCT".equals(type)) {
                if (productMapper.reserveStock(id, quantity) == 0) {
                    throw new BizException(409, "「" + item.name() + "」库存不足，当前仅剩 " + (item.stock() == null ? 0 : item.stock()) + " 件");
                }
            } else if ("SERVICE".equals(type)) {
                if (serviceMapper.increaseSales(id, quantity) == 0) {
                    throw new BizException(409, "「" + item.name() + "」已下架，请移除后重试");
                }
            } else if ("PACKAGE".equals(type)) {
                if (packageMapper.increaseSales(id, quantity) == 0) {
                    throw new BizException(409, "「" + item.name() + "」已下架，请移除后重试");
                }
            }
        }
    }

    @Transactional
    @CacheEvict(cacheNames = {"catalogHome", "catalogServices", "catalogProducts", "catalogPackages"}, allEntries = true)
    public void release(List<ReserveLine> lines) {
        for (Map.Entry<String, Integer> entry : mergeLines(lines).entrySet()) {
            String[] key = entry.getKey().split(":");
            String type = key[0];
            Long id = Long.valueOf(key[1]);
            int quantity = entry.getValue();
            switch (type) {
                case "PRODUCT" -> productMapper.releaseStock(id, quantity);
                case "SERVICE" -> serviceMapper.decreaseSales(id, quantity);
                case "PACKAGE" -> packageMapper.decreaseSales(id, quantity);
                default -> throw new BizException(400, "不支持的项目类型：" + type);
            }
        }
    }

    public List<Product> lowStock(int threshold) {
        List<Product> list = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1).le(Product::getStock, threshold).orderByAsc(Product::getStock).last("LIMIT 8"));
        fillProductCategories(list);
        return list;
    }

    public Map<String, Object> overview() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("serviceCount", serviceMapper.selectCount(new LambdaQueryWrapper<ServiceItem>().eq(ServiceItem::getStatus, 1)));
        stats.put("productCount", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        stats.put("packageCount", packageMapper.selectCount(new LambdaQueryWrapper<CarePackage>().eq(CarePackage::getStatus, 1)));
        stats.put("lowStockCount", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1).le(Product::getStock, 10)));
        return stats;
    }

    private Map<String, Integer> mergeLines(List<ReserveLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BizException(400, "订单中没有可结算的项目");
        }
        Map<String, Integer> merged = new LinkedHashMap<>();
        for (ReserveLine line : lines) {
            if (line.itemId() == null || line.quantity() == null || line.quantity() < 1 || line.quantity() > 99) {
                throw new BizException(400, "项目数量不正确");
            }
            String type = line.itemType() == null ? "" : line.itemType().trim().toUpperCase();
            if (!Set.of("SERVICE", "PRODUCT", "PACKAGE").contains(type)) {
                throw new BizException(400, "不支持的项目类型");
            }
            merged.merge(type + ":" + line.itemId(), line.quantity(), Integer::sum);
        }
        return merged;
    }

    // ------------------------- 私有辅助 -------------------------

    private void applyServiceFilters(LambdaQueryWrapper<ServiceItem> wrapper, String keyword) {
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(ServiceItem::getName, kw).or().like(ServiceItem::getSubtitle, kw).or().like(ServiceItem::getTags, kw));
        }
    }

    private void applyProductFilters(LambdaQueryWrapper<Product> wrapper, String keyword) {
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(Product::getName, kw).or().like(Product::getSubtitle, kw).or().like(Product::getTags, kw));
        }
    }

    private void applyServiceSort(LambdaQueryWrapper<ServiceItem> wrapper, String sort) {
        switch (sort == null ? "popular" : sort) {
            case "priceAsc" -> wrapper.orderByAsc(ServiceItem::getPrice);
            case "priceDesc" -> wrapper.orderByDesc(ServiceItem::getPrice);
            case "rating" -> wrapper.orderByDesc(ServiceItem::getRating).orderByDesc(ServiceItem::getSales);
            default -> wrapper.orderByDesc(ServiceItem::getSales).orderByDesc(ServiceItem::getRating);
        }
    }

    private void applyProductSort(LambdaQueryWrapper<Product> wrapper, String sort) {
        switch (sort == null ? "popular" : sort) {
            case "priceAsc" -> wrapper.orderByAsc(Product::getPrice);
            case "priceDesc" -> wrapper.orderByDesc(Product::getPrice);
            default -> wrapper.orderByDesc(Product::getSales).orderByDesc(Product::getIsFeatured);
        }
    }

    private List<ServiceItem> fillServiceCategories(List<ServiceItem> items) {
        Map<Long, String> names = serviceCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(ServiceCategory::getId, ServiceCategory::getName));
        items.forEach(i -> i.setCategoryName(names.getOrDefault(i.getCategoryId(), "医护服务")));
        return items;
    }

    private List<Product> fillProductCategories(List<Product> items) {
        Map<Long, String> names = productCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName));
        items.forEach(i -> i.setCategoryName(names.getOrDefault(i.getCategoryId(), "健康好物")));
        return items;
    }

    private String categoryName(Long id) {
        ServiceCategory category = id == null ? null : serviceCategoryMapper.selectById(id);
        return category == null ? "医护服务" : category.getName();
    }

    private String productCategoryName(Long id) {
        ProductCategory category = id == null ? null : productCategoryMapper.selectById(id);
        return category == null ? "健康好物" : category.getName();
    }

    private ServiceItem requireService(Long id) {
        ServiceItem item = id == null ? null : serviceMapper.selectById(id);
        if (item == null) {
            throw new BizException(404, "服务项目不存在");
        }
        return item;
    }

    private Product requireProduct(Long id) {
        Product item = id == null ? null : productMapper.selectById(id);
        if (item == null) {
            throw new BizException(404, "商品不存在");
        }
        return item;
    }

    private CarePackage requirePackage(Long id) {
        CarePackage item = id == null ? null : packageMapper.selectById(id);
        if (item == null) {
            throw new BizException(404, "康护套餐不存在");
        }
        return item;
    }

    private void requireServiceCategory(Long id) {
        if (id == null || serviceCategoryMapper.selectById(id) == null) {
            throw new BizException(400, "服务分类不存在");
        }
    }

    private void requireProductCategory(Long id) {
        if (id == null || productCategoryMapper.selectById(id) == null) {
            throw new BizException(400, "商品分类不存在");
        }
    }

    private long clampSize(long size) {
        return Math.max(1, Math.min(size, 100));
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }
}
