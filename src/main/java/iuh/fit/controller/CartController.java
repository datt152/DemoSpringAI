package iuh.fit.controller;

import iuh.fit.model.cart.Cart;
import iuh.fit.model.Product;
import iuh.fit.repositories.ProductRepository;
import iuh.fit.services.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
@SessionAttributes("cart")
public class CartController {

    private final ProductRepository productRepository;
    private final CheckoutService checkoutService;

    @ModelAttribute("cart")
    public Cart cart() {
        return new Cart();
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @PostMapping("/add")
    public String addToCart(@RequestParam Integer productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            @ModelAttribute("cart") Cart cart,
                            RedirectAttributes ra) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + productId));
        cart.add(p.getId(), p.getName(), p.getPrice().doubleValue(), quantity == null ? 1 : quantity);
        ra.addFlashAttribute("msg", "Đã thêm '" + p.getName() + "' vào giỏ.");
        return "redirect:/products";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping
    public String viewCart(@ModelAttribute("cart") Cart cart, Model model) {
        model.addAttribute("cart", cart);
        return "cart";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Integer productId,
                                 @RequestParam Integer quantity,
                                 @ModelAttribute("cart") Cart cart) {
        cart.updateQty(productId, quantity);
        return "redirect:/cart";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @PostMapping("/remove")
    public String removeItem(@RequestParam Integer productId,
                             @ModelAttribute("cart") Cart cart) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails user,
                           @ModelAttribute("cart") Cart cart,
                           RedirectAttributes ra) {
        try {
            checkoutService.checkout(cart, user.getUsername());
            cart.clear();
            ra.addFlashAttribute("msg", "Đã lưu đơn hàng từ giỏ.");
            return "redirect:/orders";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cart";
        }
    }
}