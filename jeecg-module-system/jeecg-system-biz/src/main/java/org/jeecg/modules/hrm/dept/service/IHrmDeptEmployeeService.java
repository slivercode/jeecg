package org.jeecg.modules.hrm.dept.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.dept.entity.HrmDeptEmployee;

import java.util.List;

/**
 * 人事部门员工表Service
 */
public interface IHrmDeptEmployeeService extends IService<HrmDeptEmployee> {

    /**
     * 分配员工到部门
     * @param deptEmployee 部门员工信息
     */
    void assignEmployeeToDept(HrmDeptEmployee deptEmployee);

    /**
     * 从部门移除员工
     * @param id 记录ID
     */
    void removeEmployeeFromDept(String id);

    /**
     * 获取部门下的员工列表（关联员工信息）
     * @param deptId 部门ID
     * @return 员工列表
     */
    List<HrmDeptEmployee> getEmployeesByDeptId(String deptId);

    /**
     * 根据员工ID查询部门列表
     * @param employeeId 员工ID
     * @return 部门列表
     */
    List<HrmDeptEmployee> getDeptsByEmployeeId(String employeeId);
}

