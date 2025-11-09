package com.didiprint.dto;

import com.didiprint.model.DormitorySelection;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "店主登录响应返回的基础信息和会话令牌")
public class OwnerLoginResponse {

    @Schema(description = "JWT 令牌，客户端需保存在 Authorization Bearer 中")
    private String token;

    @Schema(description = "店主 ID", example = "3011")
    private Long id;

    @Schema(description = "店主昵称", example = "李小泉")
    private String name;

    @Schema(description = "注册手机号", example = "13800138000")
    private String phone;

    @Schema(description = "已选择的联系方式", example = "WECHAT")
    private String contact;

    @Schema(description = "联系方式账号", example = "weixin-12345")
    private String contactValue;

    @Schema(description = "宿舍 ID", example = "12")
    private Long dormitoryId;

    @Schema(description = "宿舍房号", example = "305")
    private String dormitoryRoom;

    @Schema(description = "宿舍结构化信息")
    private DormitorySelection dormitory;

    @Schema(description = "是否支持配送")
    private Boolean supportDelivery;

    @Schema(description = "配送费，单位元", example = "2.50")
    private BigDecimal deliveryFee;

    @Schema(description = "配送起送金额，单位元", example = "10.00")
    private BigDecimal deliveryThreshold;

    @Schema(description = "账号状态：PENDING / APPROVED / REJECTED", example = "APPROVED")
    private String status;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getContactValue() {
        return contactValue;
    }

    public void setContactValue(String contactValue) {
        this.contactValue = contactValue;
    }

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public String getDormitoryRoom() {
        return dormitoryRoom;
    }

    public void setDormitoryRoom(String dormitoryRoom) {
        this.dormitoryRoom = dormitoryRoom;
    }

    public DormitorySelection getDormitory() {
        return dormitory;
    }

    public void setDormitory(DormitorySelection dormitory) {
        this.dormitory = dormitory;
    }

    public Boolean getSupportDelivery() {
        return supportDelivery;
    }

    public void setSupportDelivery(Boolean supportDelivery) {
        this.supportDelivery = supportDelivery;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getDeliveryThreshold() {
        return deliveryThreshold;
    }

    public void setDeliveryThreshold(BigDecimal deliveryThreshold) {
        this.deliveryThreshold = deliveryThreshold;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
