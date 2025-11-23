package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("owners")
@Schema(description = "Printer owner profile")
public class Owner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    @JsonIgnore
    private String password;

    private String contact;

    @TableField("contact_value")
    private String contactValue;

    @TableField("address_line")
    private String addressLine;

    @TableField("service_radius_km")
    private BigDecimal serviceRadiusKm;

    @TableField("support_delivery")
    private Boolean supportDelivery;

    @TableField("delivery_fee")
    private BigDecimal deliveryFee;

    @TableField("delivery_threshold")
    private BigDecimal deliveryThreshold;

    @TableField("rating")
    private BigDecimal rating;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("status")
    private String status;

}
