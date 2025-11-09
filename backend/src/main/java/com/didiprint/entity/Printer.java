package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("printers")
public class Printer {
    // DB: printers.id 打印机ID
    @TableId(type = IdType.AUTO)
    private Long id;

    // DB: printers.owner_id 机主ID
    @TableField("owner_id")
    private Long ownerId; // owner_id

    // DB: printers.brand 打印机品牌
    private String brand;

    // DB: printers.model 打印机型号
    private String model;

    // DB: printers.color_support 是否支持彩印
    @TableField("color_support")
    private String colorSupport;

    // DB: printers.duplex_support 是否支持双面打印
    @TableField("duplex_support")
    private Boolean duplexSupport;

    // DB: printers.paper_support 支持的纸张规格
    @TableField("paper_support")
    private String paperSupport;

    // DB: printers.type打印机类型
    private String type;

    // DB: printers.photo_print 是否支持照片打印
    @TableField("photo_print")
    private Boolean photoPrint;

    // DB: printers.bulk_print 是否支持大量打印
    @TableField("bulk_print")
    private Boolean bulkPrint;

    // DB: printers.black_price 黑白单价(元/页)
    @TableField("black_price")
    private BigDecimal blackPrice;

    // DB: printers.color_price 彩印单价(元/页)
    @TableField("color_price")
    private BigDecimal colorPrice;

    // DB: printers.printer_photo 打印机照片路径
    @TableField("printer_photo")
    private String printerPhoto;

    // DB: printers.created_at 登记时间
    @TableField("created_at")
    private LocalDateTime createdAt;

    // DB: printers.updated_at 更新时间
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
