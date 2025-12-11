package com.example.shop.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.shop.dto.CartItem;
import com.example.shop.entity.Order;
import com.example.shop.entity.Product;
import com.example.shop.service.OrderService;
import com.example.shop.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;

    public CartController(ProductService productService,
                        OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    // Lấy cart từ session (Map<productId, CartItem>)
    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Object cartObj = session.getAttribute("cart");
        if (cartObj == null) {
            Map<Long, CartItem> cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
            return cart;
        }
        return (Map<Long, CartItem>) cartObj;
    }

    private BigDecimal getCartTotal(Map<Long, CartItem> cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart.values()) {
            total = total.add(ci.getTotalPrice());
        }
        return total;
    }

    // Hiển thị giỏ hàng
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("total", getCartTotal(cart));
        return "cart";
    }

    // Thêm vào giỏ
    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam("quantity") int quantity,
                            HttpSession session) {
        if (quantity <= 0) quantity = 1;

        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);

        if (item == null) {
            Product p = productService.getProductById(productId);
            item = new CartItem();
            item.setProduct(p);
            item.setQuantity(quantity);
            cart.put(productId, item);
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }

        session.setAttribute("cart", cart);
        // Sau khi thêm xong quay lại trang giỏ hoặc chi tiết sản phẩm
        return "redirect:/cart";
    }

    // Cập nhật số lượng
    @PostMapping("/update")
    public String updateCart(@RequestParam("productId") Long productId,
                            @RequestParam("quantity") int quantity,
                            HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);
        if (item != null) {
            if (quantity <= 0) {
                cart.remove(productId);
            } else {
                item.setQuantity(quantity);
            }
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // Xóa 1 sản phẩm khỏi giỏ
    @GetMapping("/remove")
    public String removeItem(@RequestParam("productId") Long productId,
                            HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // Hiển thị form checkout
    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("total", getCartTotal(cart));
        return "checkout";
    }

    // Xử lý đặt hàng
    @PostMapping("/checkout")
    public String processCheckout(@RequestParam String customerName,
                                @RequestParam String phone,
                                @RequestParam String address,
                                HttpSession session,
                                Model model) {
        Map<Long, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        List<CartItem> cartItems = new ArrayList<>(cart.values());
        Order order = orderService.createOrder(cartItems, customerName, phone, address);

        // Xóa giỏ hàng
        session.removeAttribute("cart");

        // Chuyển sang trang success
        return "redirect:/cart/order-success/" + order.getId();
    }

    // Trang báo đặt hàng thành công
    @GetMapping("/order-success/{orderId}")
    public String orderSuccess(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        model.addAttribute("order", order);
        return "order-success";
    }
}
