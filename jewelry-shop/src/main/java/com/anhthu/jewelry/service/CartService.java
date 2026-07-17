package com.anhthu.jewelry.service;

import com.anhthu.jewelry.model.CartItem;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@SessionScope
@Service
public class CartService {

    private Map<Integer, CartItem> map = new HashMap<>();

    // 1. Thêm sản phẩm vào giỏ
    public void add(CartItem item) {
        CartItem existedItem = map.get(item.getProductId());
        if (existedItem != null) {
            existedItem.setQuantity(item.getQuantity() + existedItem.getQuantity());
        } else {
            map.put(item.getProductId(), item);
        }
    }

    // 2. Xóa sản phẩm khỏi giỏ
    public void remove(Integer productId) {
        map.remove(productId);
    }

    // 3. Cập nhật số lượng (khi khách tự gõ số)
    public void update(Integer productId, int quantity) {
        CartItem item = map.get(productId);
        if (item != null) {
            // Nếu khách nhập số nhỏ hơn 1 thì mặc định cho là 1
            if (quantity < 1) {
                item.setQuantity(1);
            } else {
                item.setQuantity(quantity);
            }
        }
    }

    // 4. Xóa sạch giỏ (khi thanh toán thành công)
    public void clear() {
        map.clear();
    }

    // 5. Lấy toàn bộ món hàng ra hiển thị
    public Collection<CartItem> getItems() {
        return map.values();
    }

    // 6. Tính tổng số lượng trang sức trong giỏ
    public int getCount() {
        return map.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    // 7. Tính tổng số tiền khách phải trả
    public double getAmount() {
        return map.values().stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }
}