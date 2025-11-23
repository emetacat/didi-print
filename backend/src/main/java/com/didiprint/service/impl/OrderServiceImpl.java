package com.didiprint.service.impl;

import com.didiprint.dto.order.OrderCreateRequest;
import com.didiprint.entity.Order;
import com.didiprint.entity.Owner;
import com.didiprint.mapper.OrderMapper;
import com.didiprint.service.OrderService;
import com.didiprint.service.OrderAssignmentService;
import com.didiprint.service.OwnerService;
import com.didiprint.service.PaymentRecordService;
import com.didiprint.service.UserService;
import com.didiprint.service.storage.OrderFileStorageService;
import com.didiprint.service.storage.StoredFile;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderFileStorageService orderFileStorageService;

    @Autowired
    private OrderAssignmentService orderAssignmentService;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @Override
    public Order submitOrder(OrderCreateRequest request, MultipartFile file, Long userId) {
        StoredFile storedFile = orderFileStorageService.store(file);

        Owner owner = ownerService.findById(request.getOwnerId());
        if (owner == null) {
            throw new IllegalArgumentException("δ�ҵ�ָ���ĵ�������ˢ�º�����");
        }

        Long effectiveUserId = resolveUserId(userId);

        userService.updateContactAndAddress(
                effectiveUserId,
                request.getContactName(),
                request.getContactPhone(),
                request.getContactAddress());

        Order order = new Order();
        order.setUserId(effectiveUserId);
        order.setPrinterId(request.getPrinterId());
        order.setOwnerId(request.getOwnerId());
        order.setPaperType(request.getPaperType());
        order.setColor(request.getColor());
        order.setDuplex(request.getDuplex());
        order.setCopies(request.getCopies());
        order.setSubtotalPages(request.getSubtotalPages());
        order.setSubtotalPrice(request.getSubtotalPrice());
        order.setDelivery(request.getDelivery());
        order.setDeliveryFee(request.getDeliveryFee());
        order.setTotalPrice(request.getTotalPrice());
        order.setNote(request.getNote());
        order.setContactName(request.getContactName());
        order.setContactPhone(request.getContactPhone());
        order.setContactAddress(request.getContactAddress());
        order.setFileOriginalName(storedFile.originalFilename());
        order.setFileStoredName(storedFile.storedFilename());
        order.setFileContentType(storedFile.contentType());
        order.setFileSize(storedFile.size());
        order.setFilePath(storedFile.absolutePath().toString());
        order.setAssignmentStatus("ASSIGNED");
        order.setPaymentStatus("UNPAID");
        order.setStatus("AWAITING_PAYMENT");
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderMapper.insert(order);
        orderAssignmentService.recordAssignment(order.getId(), owner.getId(), "ASSIGNED", "系统自动匹配");
        if (request.getTotalPrice() != null) {
            paymentRecordService.createRecord(
                    order.getId(),
                    "MANUAL",
                    request.getTotalPrice(),
                    null);
        }
        return order;
    }

    @Override
    public Order acceptOrder(Long orderId, Long operatorId, boolean isAdmin, String note) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("δ�ҵ�����");
        }
        if (order.getOwnerId() == null) {
            throw new IllegalStateException("����ȱ�ٵ�����Ϣ���޷�����");
        }
        if (!isAdmin && (operatorId == null || !order.getOwnerId().equals(operatorId))) {
            throw new IllegalArgumentException("��Ȩ�����ö���");
        }
        String currentStatus = order.getStatus();
        if (currentStatus != null && !"AWAITING_PAYMENT".equalsIgnoreCase(currentStatus)
                && !"PENDING".equalsIgnoreCase(currentStatus)) {
            throw new IllegalStateException("��ǰ״̬��֧���ٴ�����");
        }
        order.setStatus("ACCEPTED");
        order.setAcceptedAt(LocalDateTime.now());
        order.setAcceptedBy(operatorId);
        order.setAcceptNote(note);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        orderAssignmentService.recordAssignment(order.getId(), order.getOwnerId(), "ASSIGNED", Objects.toString(note, "店主接单"));
        return order;
    }

    @Override
    public Order findById(Long id) {
        return orderMapper.selectById(id);
    }

    private Long resolveUserId(Long currentUserId) {
        if (currentUserId != null) {
            return currentUserId;
        }
        throw new IllegalArgumentException("���ȵ�¼�����ύ����");
    }
}
