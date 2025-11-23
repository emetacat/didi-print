package com.didiprint.service;

import com.didiprint.dto.order.OrderCreateRequest;
import com.didiprint.entity.Order;
import org.springframework.web.multipart.MultipartFile;

public interface OrderService {

    Order submitOrder(OrderCreateRequest request, MultipartFile file, Long userId);

    Order acceptOrder(Long orderId, Long operatorId, boolean isAdmin, String note);

    Order findById(Long id);
}
