package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Registration;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface RegistrationMapper extends BaseMapper<Registration> {

    @Select("SELECT department_name as name, COUNT(*) as value " +
            "FROM registration " +
            "WHERE DATE(reg_time) = CURDATE() " +
            "GROUP BY department_name")
    List<Map<String, Object>> todayCountByDepartment();

    @Select("SELECT DATE(reg_time) as date, COUNT(*) as count " +
            "FROM registration " +
            "WHERE reg_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(reg_time) " +
            "ORDER BY date")
    List<Map<String, Object>> last7DaysCount();

    @Select("SELECT HOUR(reg_time) as hour, COUNT(*) as count " +
            "FROM registration " +
            "WHERE DATE(reg_time) = CURDATE() " +
            "GROUP BY HOUR(reg_time) " +
            "ORDER BY hour")
    List<Map<String, Object>> todayHourlyCount();
}
