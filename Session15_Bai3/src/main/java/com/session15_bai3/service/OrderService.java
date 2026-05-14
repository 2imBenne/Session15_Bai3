package com.session15_bai3.service;

import com.session15_bai3.model.Order;
import com.session15_bai3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    private static final List<String> VALID_SORT_FIELDS = Arrays.asList("orderDate", "totalAmount", "orderNumber", "id");

    public Page<Order> getOrderHistory(Long userId, String status, int page, int size, String sortBy, String direction) {
        // Bẫy 2: Lỗi tham số sắp xếp
        // Kiểm tra xem trường sortBy có tồn tại trong Database không
        if (!VALID_SORT_FIELDS.contains(sortBy)) {
            sortBy = "orderDate"; // Mặc định sắp xếp theo ngày tạo
        }

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        // Bẫy 1: Tràn viền phân trang (Phần 1 - số âm)
        if (page < 0) {
            page = 0; // Tự động gán về trang đầu tiên
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Order> orderPage;

        if (status == null || status.equalsIgnoreCase("ALL") || status.isEmpty()) {
            orderPage = orderRepository.findByUserId(userId, pageable);
        } else {
            orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }

        // Bẫy 1: Tràn viền phân trang (Phần 2 - số lớn hơn tổng trang)
        if (page >= orderPage.getTotalPages() && orderPage.getTotalPages() > 0) {
            // Nếu người dùng gõ trang quá lớn, truy vấn lại trang cuối cùng
            pageable = PageRequest.of(orderPage.getTotalPages() - 1, size, sort);
            if (status == null || status.equalsIgnoreCase("ALL") || status.isEmpty()) {
                orderPage = orderRepository.findByUserId(userId, pageable);
            } else {
                orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
            }
        }

        return orderPage;
    }
}
