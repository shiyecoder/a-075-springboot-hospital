package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("prescription_detail")
public class PrescriptionDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long prescriptionId;
    private Long drugId;
    private String drugName;
    private String specification;
    private Integer quantity;
    private String dosage;
    private String frequency;
    private BigDecimal unitPrice;
    private BigDecimal amount;
}
