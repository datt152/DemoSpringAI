package iuh.fit.model.cart;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;
public class Cart {
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    public Map<Integer, CartItem> getItems() { return items; }

    public void add(Integer productId, String name, Double unitPrice, int qty) {
        qty = Math.max(qty, 1);
        CartItem item = items.get(productId);
        if (item == null) {
            item = new CartItem(productId, name, unitPrice, 0);
            items.put(productId, item);
        }
        item.setQuantity(item.getQuantity() + qty);
    }

    public void updateQty(Integer productId, int qty) {
        if (!items.containsKey(productId)) return;
        if (qty <= 0) items.remove(productId);
        else items.get(productId).setQuantity(qty);
    }

    public void remove(Integer productId) { items.remove(productId); }

    public double getTotal() {
        return items.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public void clear() { items.clear(); }
}