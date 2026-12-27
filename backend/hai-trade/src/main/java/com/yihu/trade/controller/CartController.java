package com.yihu.trade.controller;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.CartAddRequest;
import com.yihu.trade.dto.TradeDtos.CartUpdateRequest;
import com.yihu.trade.dto.TradeDtos.CartView;
import com.yihu.trade.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trade/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public R<CartView> getCart(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(cartService.getCart(userId));
    }

    @PostMapping
    public R<CartView> add(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody CartAddRequest request) {
        return R.ok("已加入预约清单", cartService.add(userId, request));
    }

    @PutMapping("/{id}")
    public R<CartView> update(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                              @Valid @RequestBody CartUpdateRequest request) {
        return R.ok(cartService.updateQuantity(userId, id, request.quantity()));
    }

    @DeleteMapping("/{id}")
    public R<CartView> remove(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok("已移出预约清单", cartService.remove(userId, id));
    }

    @DeleteMapping
    public R<Void> clear(@RequestHeader("X-User-Id") Long userId) {
        cartService.clear(userId);
        return R.ok("预约清单已清空", null);
    }
}
