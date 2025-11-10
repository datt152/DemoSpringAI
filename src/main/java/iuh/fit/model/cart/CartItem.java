package iuh.fit.model.cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Integer productId;
    private String name;
    private Double unitPrice;
    private int quantity;
    public Double getSubtotal() { return unitPrice * quantity; }
}