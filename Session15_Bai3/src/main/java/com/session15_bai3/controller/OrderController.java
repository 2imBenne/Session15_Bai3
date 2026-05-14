package com.session15_bai3.controller;

import com.session15_bai3.model.Order;
import com.session15_bai3.repository.OrderRepository;
import com.session15_bai3.service.OrderService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    // Giả lập userId đang đăng nhập
    private static final Long LOGGED_IN_USER_ID = 1L;

    @PostConstruct
    public void initData() {
        if (orderRepository.count() == 0) {
            List<Order> dummyOrders = new ArrayList<>();
            String[] statuses = {"DELIVERED", "CANCELLED", "SHIPPING", "PENDING"};
            Random random = new Random();
            for (int i = 1; i <= 50; i++) {
                dummyOrders.add(new Order(
                    null,
                    "ORD-" + (1000 + i),
                    LocalDateTime.now().minusDays(random.nextInt(30)),
                    100.0 + random.nextDouble() * 900.0,
                    statuses[random.nextInt(statuses.length)],
                    LOGGED_IN_USER_ID
                ));
            }
            orderRepository.saveAll(dummyOrders);
        }
    }

    @GetMapping("/orders")
    public String listOrders(
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Model model) {

        Page<Order> orderPage = orderService.getOrderHistory(LOGGED_IN_USER_ID, status, page, size, sortBy, direction);

        model.addAttribute("orderPage", orderPage);
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentDirection", direction);
        model.addAttribute("currentPage", orderPage.getNumber());

        return "orders";
    }
}
