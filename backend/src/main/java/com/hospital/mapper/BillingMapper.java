package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Billing;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface BillingMapper extends BaseMapper<Billing> {

    @Select("SELECT DATE(create_time) as date, SUM(paid_amount) as amount " +
            "FROM billing WHERE status = 1 " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> last7DaysIncome();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, SUM(paid_amount) as amount " +
            "FROM billing WHERE status = 1 " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> last6MonthsIncome();

    @Select("SELECT CASE pay_type " +
            "WHEN 0 THEN '现金' WHEN 1 THEN '医保' WHEN 2 THEN '银行卡' " +
            "WHEN 3 THEN '微信' WHEN 4 THEN '支付宝' ELSE '其他' END as name, " +
            "COUNT(*) as value FROM billing WHERE status = 1 " +
            "GROUP BY pay_type")
    List<Map<String, Object>> countByPayType();

    @Select("SELECT IFNULL(SUM(paid_amount), 0) FROM billing WHERE status = 1 AND DATE(create_time) = CURDATE()")
    Double todayIncome();
}
