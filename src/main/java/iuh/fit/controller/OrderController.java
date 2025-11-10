package iuh.fit.controller;

import iuh.fit.model.*;
import iuh.fit.repositories.UserRepository;
import iuh.fit.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserRepository userRepository;

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping
    public String listOrders(Model model, Principal principal, Authentication authentication) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        System.out.println(username);
        System.out.println(user);
        List<Order> orders = new ArrayList<>();
        boolean isAdmin = user.getRole().equals(Role.ADMIN);
        System.out.println(isAdmin);
        if (isAdmin) {
            orders = orderService.getAllOrders();
            model.addAttribute("viewRole", "ADMIN");
        } else {
            Integer customerId = user.getCustomer().getId();
            orders = orderService.findOrdersByCustomerId(customerId);
            model.addAttribute("viewRole", "CUSTOMER");
        }
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("order", new Order());
        return "order-form";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Integer id, Model model) {
        Order order = orderService.getOrderById(id);
        List<OrderLine> orderLines = orderService.getOrderDetailById(id);
        model.addAttribute("order", order);
        model.addAttribute("orderLines", orderLines);
        return "order-details";
    }

    // Chỉ Admin mới được xóa đơn hàng
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Integer id) {
        orderService.deleteOrder(id);
        return "redirect:/orders";
    }
}
