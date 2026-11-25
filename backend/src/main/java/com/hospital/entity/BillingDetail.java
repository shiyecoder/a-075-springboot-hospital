package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("billing_detail")
public class BillingDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long billingId;
    private String itemName;
    private String itemType;
    private Integer quantity;
    private BigDecimal unitPrice;
    @TableField(exist = false)
    private BigDecimal price;
    private BigDecimal amount;
}
