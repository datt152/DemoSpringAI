package iuh.fit.services;

import iuh.fit.model.cart.Cart;
import iuh.fit.model.*;
import iuh.fit.repositories.OrderRepository;
import iuh.fit.repositories.ProductRepository;
import iuh.fit.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Calendar;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order checkout(Cart cart, String username) {
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Giỏ hàng trống.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user: " + username));

        Customer customer = user.getCustomer();
        if (customer == null) {
            throw new IllegalStateException("Tài khoản chưa gắn hồ sơ khách hàng (Customer).");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setDate(Calendar.getInstance());

        cart.getItems().values().forEach(ci -> {
            Product p = productRepository.findById(ci.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + ci.getProductId()));

            if (!p.getInStock()) {
                throw new IllegalStateException("Sản phẩm '" + p.getName() + "' đã hết hàng.");
            }

            OrderLine line = new OrderLine();
            line.setOrder(order);
            line.setProduct(p);
            line.setAmount(ci.getQuantity());
            line.setPurchasePrice(p.getPrice());

            order.getOrderLines().add(line);
        });

        return orderRepository.save(order);
    }
}