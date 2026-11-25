package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("drug_outbound")
public class DrugOutbound {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String outboundNo;
    private Long drugId;
    private String drugName;
    private Integer quantity;
    private Long prescriptionId;
    private String patientName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
