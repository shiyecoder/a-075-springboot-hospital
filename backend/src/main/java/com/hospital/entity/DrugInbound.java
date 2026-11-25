package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("drug_inbound")
public class DrugInbound {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String inboundNo;
    private Long drugId;
    private String drugName;
    private Integer quantity;
    private BigDecimal unitPrice;
    @TableField(exist = false)
    private BigDecimal purchasePrice;
    private BigDecimal totalAmount;
    private String supplier;
    private String batchNo;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;
    private Long operatorId;
    private String operatorName;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
