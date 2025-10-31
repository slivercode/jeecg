package org.jeecg.modules.hrm.dept.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.hrm.dept.entity.HrmDeptEmployee;
import org.jeecg.modules.hrm.dept.mapper.HrmDeptEmployeeMapper;
import org.jeecg.modules.hrm.dept.service.IHrmDeptEmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 人事部门员工表Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class HrmDeptEmployeeServiceImpl extends ServiceImpl<HrmDeptEmployeeMapper, HrmDeptEmployee>
        implements IHrmDeptEmployeeService {

    /**
     * 分配员工到部门
     */
    @Override
    public void assignEmployeeToDept(HrmDeptEmployee deptEmployee) {
        // 检查员工是否已在部门中
        int count = this.baseMapper.checkEmployeeInDept(
            deptEmployee.getDeptId(), 
            deptEmployee.getEmployeeId()
        );
        
        if (count > 0) {
            throw new JeecgBootException("该员工已在此部门中！");
        }
        
        // 保存部门员工关系
        this.save(deptEmployee);
    }

    /**
     * 从部门移除员工
     */
    @Override
    public void removeEmployeeFromDept(String id) {
        this.removeById(id);
    }

    /**
     * 获取部门下的员工列表（关联员工信息）
     */
    @Override
    public List<HrmDeptEmployee> getEmployeesByDeptId(String deptId) {
        return this.baseMapper.selectByDeptIdWithEmployeeInfo(deptId);
    }

    /**
     * 根据员工ID查询部门列表
     */
    @Override
    public List<HrmDeptEmployee> getDeptsByEmployeeId(String employeeId) {
        return this.baseMapper.selectByEmployeeId(employeeId);
    }
}

