package com.didiprint.dto;

import com.didiprint.model.DormitorySelection;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

@Schema(description = "Payload used when submitting a new print order")
public class OrderCreateRequest {

    @Schema(description = "Target printer identifier", example = "2001")
    @NotNull
    private Long printerId;

    @Schema(description = "Owner responsible for the printer", example = "3001")
    @NotNull
    private Long ownerId;

    @Schema(description = "Paper size or type", example = "A4")
    private String paperType;

    @Schema(description = "Color preference", example = "color")
    private String color;

    @Schema(description = "Whether duplex printing is needed", example = "false")
    private Boolean duplex;

    @Schema(description = "Number of copies requested", example = "2")
    @Min(1)
    private Integer copies;

    @Schema(description = "Total number of pages counted for the order", example = "12")
    @Min(1)
    private Integer subtotalPages;

    @Schema(description = "Calculated subtotal price", example = "9.60")
    private BigDecimal subtotalPrice;

    @Schema(description = "Delivery method", example = "self_pickup")
    private String delivery;

    @Schema(description = "Delivery fee to charge", example = "1.00")
    private BigDecimal deliveryFee;

    @Schema(description = "Total price including delivery", example = "10.60")
    private BigDecimal totalPrice;

    @Schema(description = "Additional note provided by the user", example = "Staple in the top-left corner")
    private String note;

    @Schema(description = "Contact person name", example = "李同学")
    @NotBlank(message = "请填写联系人姓名")
    private String contactName;

    @Schema(description = "Contact mobile number", example = "13800138000")
    @NotBlank(message = "请填写联系电话")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;

    @Schema(description = "Dormitory information for the receiving user")
    @Valid
    @NotNull(message = "请选择宿舍信息")
    private DormitorySelection dormitory;

    public Long getPrinterId() {
        return printerId;
    }

    public void setPrinterId(Long printerId) {
        this.printerId = printerId;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getPaperType() {
        return paperType;
    }

    public void setPaperType(String paperType) {
        this.paperType = paperType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Boolean getDuplex() {
        return duplex;
    }

    public void setDuplex(Boolean duplex) {
        this.duplex = duplex;
    }

    public Integer getCopies() {
        return copies;
    }

    public void setCopies(Integer copies) {
        this.copies = copies;
    }

    public Integer getSubtotalPages() {
        return subtotalPages;
    }

    public void setSubtotalPages(Integer subtotalPages) {
        this.subtotalPages = subtotalPages;
    }

    public BigDecimal getSubtotalPrice() {
        return subtotalPrice;
    }

    public void setSubtotalPrice(BigDecimal subtotalPrice) {
        this.subtotalPrice = subtotalPrice;
    }

    public String getDelivery() {
        return delivery;
    }

    public void setDelivery(String delivery) {
        this.delivery = delivery;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public DormitorySelection getDormitory() {
        return dormitory;
    }

    public void setDormitory(DormitorySelection dormitory) {
        this.dormitory = dormitory;
    }
}
