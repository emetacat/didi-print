package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.didiprint.entity.OrderAssignment;
import com.didiprint.mapper.OrderAssignmentMapper;
import com.didiprint.service.OrderAssignmentService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderAssignmentServiceImpl implements OrderAssignmentService {

    @Autowired
    private OrderAssignmentMapper orderAssignmentMapper;

    @Override
    public OrderAssignment recordAssignment(Long orderId, Long ownerId, String status, String reason) {
        OrderAssignment assignment = new OrderAssignment();
        assignment.setOrderId(orderId);
        assignment.setOwnerId(ownerId);
        assignment.setStatus(status);
        assignment.setReason(reason);
        assignment.setCreatedAt(LocalDateTime.now());
        orderAssignmentMapper.insert(assignment);
        return assignment;
    }

    @Override
    public List<OrderAssignment> findByOrderId(Long orderId) {
        QueryWrapper<OrderAssignment> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId).orderByDesc("created_at");
        return orderAssignmentMapper.selectList(wrapper);
    }
}
