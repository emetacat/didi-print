package com.didiprint.service.impl;

import com.didiprint.dto.OrderCreateRequest;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.Order;
import com.didiprint.entity.Owner;
import com.didiprint.mapper.OrderMapper;
import com.didiprint.model.DormitorySelection;
import com.didiprint.service.DormitoryService;
import com.didiprint.service.OrderService;
import com.didiprint.service.OwnerService;
import com.didiprint.service.UserService;
import com.didiprint.service.storage.OrderFileStorageService;
import com.didiprint.service.storage.StoredFile;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OrderServiceImpl implements OrderService {

    private enum Gender {
        MALE, FEMALE, UNKNOWN
    }

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private UserService userService;

    @Autowired
    private DormitoryService dormitoryService;

    @Autowired
    private OrderFileStorageService orderFileStorageService;

    @Override
    public Order submitOrder(OrderCreateRequest request, MultipartFile file, Long userId) {
        StoredFile storedFile = orderFileStorageService.store(file);

        Owner owner = ownerService.findById(request.getOwnerId());
        if (owner == null) {
            throw new IllegalArgumentException("未找到指定的店主，请刷新后重试");
        }

        DormitorySelection userSelection = request.getDormitory() != null ? request.getDormitory().normalized() : null;
        if (userSelection == null) {
            throw new IllegalArgumentException("缺少宿舍信息，请重新选择宿舍位置");
        }

        Dormitory userDormitory = dormitoryService.findOrCreate(
                userSelection.getArea(),
                userSelection.getSection(),
                userSelection.getBuilding(),
                userSelection.getRoomNumber());

        Long effectiveUserId = resolveUserId(userId);

        userService.updateContactAndDormitory(
                effectiveUserId,
                request.getContactName(),
                request.getContactPhone(),
                userDormitory);

        DormitorySelection ownerSelection = owner.getDormitorySelection();
        Gender ownerGender = determineGender(ownerSelection);
        Gender userGender = determineGender(userSelection);
        boolean crossGender = ownerGender != Gender.UNKNOWN
                && userGender != Gender.UNKNOWN
                && ownerGender != userGender;

        String remark = buildRemark(request, userSelection, ownerSelection, crossGender);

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
        order.setNote(remark);
        order.setFileOriginalName(storedFile.originalFilename());
        order.setFileStoredName(storedFile.storedFilename());
        order.setFileContentType(storedFile.contentType());
        order.setFileSize(storedFile.size());
        order.setFilePath(storedFile.absolutePath().toString());
        order.setStatus("pending");
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);
        return order;
    }

    @Override
    public Order acceptOrder(Long orderId, Long operatorId, boolean isAdmin, String note) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("未找到订单");
        }
        if (order.getOwnerId() == null) {
            throw new IllegalStateException("订单缺少店主信息，无法受理");
        }
        if (!isAdmin && (operatorId == null || !order.getOwnerId().equals(operatorId))) {
            throw new IllegalArgumentException("没有权限受理该订单");
        }
        if (order.getStatus() != null && !"pending".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalStateException("当前状态不支持再次受理");
        }
        order.setStatus("accepted");
        order.setAcceptedAt(LocalDateTime.now());
        order.setAcceptedBy(operatorId);
        order.setAcceptNote(note);
        orderMapper.updateById(order);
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
        throw new IllegalArgumentException("请先登录后再提交订单");
    }

    private Gender determineGender(DormitorySelection selection) {
        if (selection == null || selection.getSection() == null) {
            return Gender.UNKNOWN;
        }
        String section = selection.getSection();
        if (section.contains("男")) {
            return Gender.MALE;
        }
        if (section.contains("女")) {
            return Gender.FEMALE;
        }
        return Gender.UNKNOWN;
    }

    private String buildRemark(OrderCreateRequest request,
                               DormitorySelection userSelection,
                               DormitorySelection ownerSelection,
                               boolean crossGender) {
        List<String> segments = new ArrayList<>();

        segments.add("联系人：" + safeTrim(request.getContactName()));
        segments.add("电话：" + safeTrim(request.getContactPhone()));
        segments.add("宿舍：" + formatDormitory(userSelection));

        if (crossGender) {
            String delivery = request.getDelivery() != null ? request.getDelivery().toLowerCase() : "";
            if ("delivery".equals(delivery)) {
                segments.add("注意：跨性别配送仅送达宿舍大门口，不支持送至寝室");
            } else if ("self_pickup".equals(delivery)) {
                String ownerDorm = formatDormitory(ownerSelection);
                segments.add("注意：跨性别自提仅支持机主于其公寓大门口预约时间放置取件（" + ownerDorm + "），逾期损坏或丢失机主概不负责；预约时间内若出现损坏由机主全额退款并免费补印");
            }
        }

        if (request.getNote() != null && !request.getNote().isBlank()) {
            segments.add(request.getNote().trim());
        }

        return String.join(" | ", segments);
    }

    private String formatDormitory(DormitorySelection selection) {
        if (selection == null) {
            return "未填写";
        }
        List<String> parts = new ArrayList<>();
        if (selection.getArea() != null && !selection.getArea().isBlank()) {
            parts.add(selection.getArea().trim());
        }
        if (selection.getSection() != null && !selection.getSection().isBlank()) {
            parts.add(selection.getSection().trim());
        }
        if (selection.getBuilding() != null && !selection.getBuilding().isBlank()) {
            parts.add(selection.getBuilding().trim());
        }
        if (selection.getRoomNumber() != null && !selection.getRoomNumber().isBlank()) {
            parts.add(selection.getRoomNumber().trim());
        }
        return String.join("-", parts);
    }

    private String safeTrim(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
