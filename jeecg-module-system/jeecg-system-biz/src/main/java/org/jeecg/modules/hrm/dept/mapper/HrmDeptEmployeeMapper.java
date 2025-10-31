package org.jeecg.modules.hrm.dept.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.hrm.dept.entity.HrmDeptEmployee;

import java.util.List;

/**
 * 人事部门员工表Mapper
 */
@Mapper
public interface HrmDeptEmployeeMapper extends BaseMapper<HrmDeptEmployee> {

    /**
     * 根据部门ID查询员工列表（关联员工信息）
     * @param deptId 部门ID
     * @return 部门员工列表
     */
    List<HrmDeptEmployee> selectByDeptIdWithEmployeeInfo(@Param("deptId") String deptId);

    /**
     * 根据员工ID查询部门列表
     * @param employeeId 员工ID
     * @return 部门员工列表
     */
    List<HrmDeptEmployee> selectByEmployeeId(@Param("employeeId") String employeeId);

    /**
     * 检查员工是否已在部门中
     * @param deptId 部门ID
     * @param employeeId 员工ID
     * @return 记录数
     */
    int checkEmployeeInDept(@Param("deptId") String deptId, @Param("employeeId") String employeeId);
}

