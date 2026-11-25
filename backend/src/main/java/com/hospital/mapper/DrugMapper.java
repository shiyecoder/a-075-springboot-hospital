package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Drug;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface DrugMapper extends BaseMapper<Drug> {

    @Select("SELECT name, stock, warning_stock as warningStock FROM drug " +
            "WHERE stock <= warning_stock AND status = 1 " +
            "ORDER BY stock ASC LIMIT 10")
    List<Map<String, Object>> selectWarningStock();
}
