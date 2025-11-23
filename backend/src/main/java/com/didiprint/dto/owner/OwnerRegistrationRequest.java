package com.didiprint.dto.owner;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "Owner registration request payload（自由地址输入，支持送货参数）")
public class OwnerRegistrationRequest {

    @Schema(description = "店主/店铺名称", example = "小泉打印店")
    @NotBlank(message = "请填写店铺名称")
    @Size(max = 50, message = "名称长度不能超过50个字符")
    private String name;

    @Schema(description = "注册手机号", example = "13800138000")
    @NotBlank(message = "请填写手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入合法的 11 位手机号")
    private String phone;

    @Schema(description = "登录密码", example = "owner@2024")
    @NotBlank(message = "请填写密码")
    @Size(min = 6, max = 64, message = "密码长度需在 6-64 个字符之间")
    private String password;

    @Schema(description = "首选联系方式", example = "WECHAT")
    @NotBlank(message = "请选择联系方式")
    @Pattern(regexp = "QQ|WECHAT|PHONE", flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "联系方式仅支持 QQ / WECHAT / PHONE")
    private String contact;

    @Schema(description = "联系方式账号", example = "weixin-12345")
    @NotBlank(message = "请填写联系方式账号")
    @Size(max = 100, message = "联系方式账号长度不能超过100个字符")
    private String contactValue;

    @Schema(description = "店铺地址", example = "上海市闵行区乐业路88号1层")
    @NotBlank(message = "请填写地址信息")
    private String addressLine;

    @Schema(description = "配送服务半径（KM）", example = "3.5")
    @DecimalMin(value = "0.00", message = "服务范围不能为负数")
    private BigDecimal serviceRadiusKm = BigDecimal.ZERO;

    @Schema(description = "是否支持配送", example = "true")
    @NotNull(message = "请选择是否支持配送")
    private Boolean supportDelivery;

    @Schema(description = "配送费用", example = "2.50")
    @DecimalMin(value = "0.00", message = "配送费不能为负")
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Schema(description = "免配送费阈值", example = "10.00")
    @DecimalMin(value = "0.00", message = "免配送费阈值不能为负")
    private BigDecimal deliveryThreshold = BigDecimal.ZERO;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
}
