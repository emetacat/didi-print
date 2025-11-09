package com.didiprint.dto;

import com.didiprint.model.DormitorySelection;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "机主注册请求体")
public class OwnerRegistrationRequest {

    @Schema(description = "机主展示名称", example = "张小泉")
    @NotBlank(message = "请填写机主昵称")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String name;

    @Schema(description = "注册手机号", example = "13800138000")
    @NotBlank(message = "请填写手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "登录密码", example = "owner@2024")
    @NotBlank(message = "请填写登录密码")
    @Size(min = 6, max = 64, message = "密码长度需在6到64个字符之间")
    private String password;

    @Schema(description = "联系渠道", example = "WECHAT")
    @NotBlank(message = "请选择联系渠道")
    @Pattern(regexp = "QQ|WECHAT|PHONE", flags = Pattern.Flag.CASE_INSENSITIVE, message = "联系渠道仅支持 QQ / WECHAT / PHONE")
    private String contact;

    @Schema(description = "联系账号", example = "weixin-12345")
    @NotBlank(message = "请填写联系账号")
    @Size(max = 100, message = "联系账号长度不能超过100个字符")
    private String contactValue;

    @Schema(description = "宿舍定位信息（校区/片区/楼栋/宿舍号）")
    @Valid
    @NotNull(message = "请选择宿舍位置")
    private DormitorySelection dormitory;

    @Schema(description = "是否支持配送", example = "true")
    @NotNull(message = "请选择是否支持配送")
    private Boolean supportDelivery;

    @Schema(description = "配送费用（元）", example = "2.50")
    @DecimalMin(value = "0.00", message = "配送费用不能为负")
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Schema(description = "配送起送金额（元）", example = "10.00")
    @DecimalMin(value = "0.00", message = "配送门槛金额不能为负")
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
}
