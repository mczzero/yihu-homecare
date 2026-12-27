package com.yihu.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yihu.common.BizException;
import com.yihu.common.R;
import com.yihu.trade.client.CatalogClient;
import com.yihu.trade.dto.TradeDtos.*;
import com.yihu.trade.entity.CartItem;
import com.yihu.trade.mapper.CartItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.yihu.trade.service.RemoteSupport.data;

@Service
public class CartService {
    private static final Set<String> TYPES = Set.of("SERVICE", "PRODUCT", "PACKAGE");
    private final CartItemMapper cartItemMapper;
    private final CatalogClient catalogClient;

    public CartService(CartItemMapper cartItemMapper, CatalogClient catalogClient) {
        this.cartItemMapper = cartItemMapper;
        this.catalogClient = catalogClient;
    }

    public CartView getCart(Long userId) {
        List<CartItem> rows = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).orderByDesc(CartItem::getUpdatedAt).orderByDesc(CartItem::getId));
        List<CartLineView> lines = new ArrayList<>();
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem row : rows) {
            R<CatalogItemView> response = catalogClient.resolve(new ResolveRequest(row.getItemType(), row.getItemId()));
            if (response == null || response.getCode() != 200 || response.getData() == null) {
                continue;
            }
            CatalogItemView info = response.getData();
            int quantity = row.getQuantity() == null ? 0 : row.getQuantity();
            boolean valid = info.status() != null && info.status() == 1
                    && (!"PRODUCT".equals(row.getItemType()) || (info.stock() != null && info.stock() >= quantity));
            BigDecimal subtotal = info.price().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
            lines.add(new CartLineView(row.getId(), row.getItemType(), row.getItemId(), info.name(), info.subtitle(),
                    info.unit(), info.coverKey(), info.price(), quantity, info.stock(), valid, subtotal));
            if (valid) {
                totalQuantity += quantity;
                totalAmount = totalAmount.add(subtotal);
            }
        }
        return new CartView(lines, totalQuantity, totalAmount.setScale(2, RoundingMode.HALF_UP));
    }

    @Transactional
    public CartView add(Long userId, CartAddRequest request) {
        String type = normalizeType(request.itemType());
        int quantity = request.quantity() == null ? 1 : request.quantity();
        if (quantity < 1 || quantity > 99) {
            throw new BizException(400, "数量需在 1-99 之间");
        }
        CatalogItemView info = data(catalogClient.resolve(new ResolveRequest(type, request.itemId())));
        if (info.status() == null || info.status() != 1) {
            throw new BizException(409, "该项目已下架，看看其他服务吧");
        }
        CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getItemType, type).eq(CartItem::getItemId, request.itemId()).last("LIMIT 1"));
        int newQuantity = quantity + (existing == null ? 0 : existing.getQuantity());
        if (newQuantity > 99) {
            throw new BizException(400, "单次最多预约 99 件，请分开下单");
        }
        if ("PRODUCT".equals(type) && (info.stock() == null || info.stock() < newQuantity)) {
            throw new BizException(409, "库存不足，当前仅剩 " + (info.stock() == null ? 0 : info.stock()) + " 件");
        }
        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setItemType(type);
            item.setItemId(request.itemId());
            item.setQuantity(quantity);
            item.setCreatedAt(now);
            item.setUpdatedAt(now);
            cartItemMapper.insert(item);
        } else {
            existing.setQuantity(newQuantity);
            existing.setUpdatedAt(now);
            cartItemMapper.updateById(existing);
        }
        return getCart(userId);
    }

    @Transactional
    public CartView updateQuantity(Long userId, Long id, Integer quantity) {
        CartItem item = requireOwn(userId, id);
        if (quantity == null) {
            throw new BizException(400, "请填写数量");
        }
        if (quantity == 0) {
            cartItemMapper.deleteById(id);
            return getCart(userId);
        }
        if (quantity < 0 || quantity > 99) {
            throw new BizException(400, "数量需在 1-99 之间");
        }
        CatalogItemView info = data(catalogClient.resolve(new ResolveRequest(item.getItemType(), item.getItemId())));
        if (info.status() == null || info.status() != 1) {
            throw new BizException(409, "该项目已下架，请移除后再结算");
        }
        if ("PRODUCT".equals(item.getItemType()) && (info.stock() == null || info.stock() < quantity)) {
            throw new BizException(409, "库存不足，当前仅剩 " + (info.stock() == null ? 0 : info.stock()) + " 件");
        }
        item.setQuantity(quantity);
        item.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.updateById(item);
        return getCart(userId);
    }

    @Transactional
    public CartView remove(Long userId, Long id) {
        requireOwn(userId, id);
        cartItemMapper.deleteById(id);
        return getCart(userId);
    }

    @Transactional
    public void clear(Long userId) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }

    private CartItem requireOwn(Long userId, Long id) {
        CartItem item = id == null ? null : cartItemMapper.selectById(id);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(404, "购物车项目不存在");
        }
        return item;
    }

    private String normalizeType(String type) {
        String normalized = type == null ? "" : type.trim().toUpperCase();
        if (!TYPES.contains(normalized)) {
            throw new BizException(400, "不支持的项目类型");
        }
        return normalized;
    }
}
