package com.didiprint.service;

import com.didiprint.entity.OrderAssignment;
import java.util.List;

public interface OrderAssignmentService {

    OrderAssignment recordAssignment(Long orderId, Long ownerId, String status, String reason);

    List<OrderAssignment> findByOrderId(Long orderId);
}
