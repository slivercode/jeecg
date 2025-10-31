package org.jeecg.modules.hrm.employee.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.employee.entity.HrmEmployee;

/**
 * 人员基本信息Service
 */
public interface IHrmEmployeeService extends IService<HrmEmployee> {

    /**
     * 分页查询（带受雇信息）
     *
     * @param page 分页对象
     * @param employee 查询条件
     * @return 分页结果
     */
    IPage<HrmEmployee> queryPageWithEmployedInfo(Page<HrmEmployee> page, HrmEmployee employee);

    /**
     * 保存员工信息（含受雇信息）
     *
     * @param employee 员工信息
     */
    void saveWithEmployedInfo(HrmEmployee employee);

    /**
     * 更新员工信息（含受雇信息）
     *
     * @param employee 员工信息
     */
    void updateWithEmployedInfo(HrmEmployee employee);

    /**
     * 查询详情（含受雇信息）
     *
     * @param employeeId 员工ID
     * @return 员工信息
     */
    HrmEmployee getByIdWithEmployedInfo(String employeeId);

    /**
     * 删除员工（含受雇信息）
     *
     * @param employeeId 员工ID
     */
    void deleteWithEmployedInfo(String employeeId);
}



