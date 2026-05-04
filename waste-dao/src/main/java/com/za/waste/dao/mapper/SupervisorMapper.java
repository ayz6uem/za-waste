package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.Supervisor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface SupervisorMapper extends BaseMapper<Supervisor> {
    
    @Select("SELECT * FROM supervisor WHERE phone = #{phone} AND deleted = 0")
    Optional<Supervisor> findByPhone(@Param("phone") String phone);
    
    @Select("SELECT * FROM supervisor WHERE employee_id = #{employeeId} AND deleted = 0")
    Optional<Supervisor> findByEmployeeId(@Param("employeeId") String employeeId);
}
