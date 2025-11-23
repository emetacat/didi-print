package com.didiprint.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

@Schema(description = "用户提交打印订单时使用的请求载荷")
public class OrderCreateRequest {

    @Schema(description = "目标打印机 ID", example = "2001")
    @NotNull
    private Long printerId;

    @Schema(description = "负责该打印机的店主 ID", example = "3001")
    @NotNull
    private Long ownerId;

    @Schema(description = "纸张规格", example = "A4")
    private String paperType;

    @Schema(description = "颜色模式", example = "color")
    private String color;

    @Schema(description = "是否需要双面打印", example = "false")
    private Boolean duplex;

    @Schema(description = "打印份数", example = "2")
    @Min(1)
    private Integer copies;

    @Schema(description = "本次订单的总页数", example = "12")
    @Min(1)
    private Integer subtotalPages;

    @Schema(description = "小计价格", example = "9.60")
    private BigDecimal subtotalPrice;

    @Schema(description = "取货/配送方式", example = "self_pickup")
    private String delivery;

    @Schema(description = "配送费用", example = "1.00")
    private BigDecimal deliveryFee;

    @Schema(description = "含配送费的总金额", example = "10.60")
    private BigDecimal totalPrice;

    @Schema(description = "用户备注", example = "请装订左上角")
    private String note;

    @Schema(description = "联系人姓名", example = "李同学")
    @NotBlank(message = "请填写联系人姓名")
    private String contactName;

    @Schema(description = "联系人手机号", example = "13800138000")
    @NotBlank(message = "请填写联系电话")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入 11 位中国大陆手机号")
    private String contactPhone;

    @Schema(description = "完整的联系/收货地址", example = "上海市闵行区东川路800号5号楼502室")
    @NotBlank(message = "请填写详细地址")
    private String contactAddress;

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

    public String getContactAddress() {
        return contactAddress;
    }

    public void setContactAddress(String contactAddress) {
        this.contactAddress = contactAddress;
    }
}
