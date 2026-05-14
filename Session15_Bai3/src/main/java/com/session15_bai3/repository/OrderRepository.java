package com.session15_bai3.repository;

import com.session15_bai3.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Tìm kiếm đơn hàng theo userId và status với phân trang
    Page<Order> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
    
    // Tìm kiếm tất cả đơn hàng của user với phân trang (khi status là "ALL")
    Page<Order> findByUserId(Long userId, Pageable pageable);
}
