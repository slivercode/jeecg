package org.jeecg.modules.hrm.salary.base.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.salary.base.entity.HrmSalaryBase;
import org.jeecg.modules.hrm.salary.base.vo.SalaryBaseVO;

import java.util.Map;

/**
 * 工资基数Service接口
 */
public interface IHrmSalaryBaseService extends IService<HrmSalaryBase> {

    /**
     * 获取员工工资基数分页列表
     * @param page 分页对象
     * @param staffName 员工姓名
     * @param jobNo 员工工号
     * @param statusStaff 在职状态
     * @return 工资基数VO分页列表
     */
    IPage<SalaryBaseVO> getEmployeeSalaryBasePage(Page<SalaryBaseVO> page, String staffName, String jobNo, String statusStaff);

    /**
     * 根据员工ID和模版ID获取工资基数
     * @param employeeId 员工ID
     * @param templateId 模版ID
     * @return 工资基数
     */
    HrmSalaryBase getByEmployeeAndTemplate(String employeeId, String templateId);

    /**
     * 批量保存或更新员工工资基数
     * @param employeeId 员工ID
     * @param salaryBaseMap 工资基数Map（key为templateId，value为金额）
     */
    void batchSaveOrUpdate(String employeeId, Map<String, String> salaryBaseMap);

    /**
     * 删除员工的所有工资基数
     * @param employeeId 员工ID
     */
    void deleteByEmployeeId(String employeeId);
}
