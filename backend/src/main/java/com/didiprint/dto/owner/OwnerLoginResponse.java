package com.didiprint.dto.owner;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "店主登录/注册响应")
public class OwnerLoginResponse {

    @Schema(description = "JWT Token", example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "店主 ID", example = "3001")
    private Long id;

    @Schema(description = "店主名称", example = "Print Hub")
    private String name;

    @Schema(description = "登录手机号", example = "13800138000")
    private String phone;

    @Schema(description = "联系方式类型", example = "WECHAT")
    private String contact;

    @Schema(description = "联系方式账号", example = "print_hub")
    private String contactValue;

    @Schema(description = "店铺地址", example = "上海闵行区乐业路88号1层")
    private String addressLine;

    @Schema(description = "配送服务范围（KM）", example = "3.00")
    private BigDecimal serviceRadiusKm;

    @Schema(description = "是否支持配送")
    private Boolean supportDelivery;

    @Schema(description = "配送费用")
    private BigDecimal deliveryFee;

    @Schema(description = "免配送费阈值")
    private BigDecimal deliveryThreshold;

    @Schema(description = "评分", example = "4.8")
    private BigDecimal rating;

    @Schema(description = "状态 PENDING / APPROVED / REJECTED", example = "APPROVED")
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

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }

    public BigDecimal getServiceRadiusKm() {
        return serviceRadiusKm;
    }

    public void setServiceRadiusKm(BigDecimal serviceRadiusKm) {
        this.serviceRadiusKm = serviceRadiusKm;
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

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
