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

@Schema(description = "Owner profile update payload")
public class OwnerProfileUpdateRequest {

    @Schema(description = "Display name of the owner", example = "张小明")
    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String name;

    @Schema(description = "Contact channel", example = "WECHAT")
    @NotBlank(message = "联系方式不能为空")
    @Pattern(regexp = "QQ|WECHAT|PHONE", flags = Pattern.Flag.CASE_INSENSITIVE, message = "联系方式仅支持 QQ/WECHAT/PHONE")
    private String contact;

    @Schema(description = "Contact identifier", example = "weixin-12345")
    @NotBlank(message = "联系账号不能为空")
    @Size(max = 100, message = "联系账号长度不能超过100个字符")
    private String contactValue;

    @Schema(description = "Dormitory selection")
    @Valid
    @NotNull(message = "请选择宿舍位置")
    private DormitorySelection dormitory;

    @Schema(description = "Whether delivery is supported", example = "true")
    @NotNull(message = "请选择是否支持配送")
    private Boolean supportDelivery;

    @Schema(description = "Delivery fee amount", example = "2.50")
    @DecimalMin(value = "0.00", message = "配送费用不能为负")
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Schema(description = "Delivery threshold amount", example = "10.00")
    @DecimalMin(value = "0.00", message = "配送门槛不能为负")
    private BigDecimal deliveryThreshold = BigDecimal.ZERO;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
