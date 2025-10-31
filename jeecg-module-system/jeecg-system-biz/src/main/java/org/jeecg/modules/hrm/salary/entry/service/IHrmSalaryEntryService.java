package org.jeecg.modules.hrm.salary.entry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.salary.entry.entity.HrmSalaryEntry;
import org.jeecg.modules.hrm.salary.entry.vo.SalaryEntryVO;

import java.util.Map;

/**
 * 工资录入Service接口
 */
public interface IHrmSalaryEntryService extends IService<HrmSalaryEntry> {

    /**
     * 获取指定月份的员工工资录入分页列表
     * @param page 分页对象
     * @param salaryMonth 工资月份
     * @param staffName 员工姓名
     * @param jobNo 员工工号
     * @param entryStatus 录入状态
     * @return 工资录入VO分页列表
     */
    IPage<SalaryEntryVO> getEmployeeSalaryEntryPage(Page<SalaryEntryVO> page, String salaryMonth, String staffName, String jobNo, String entryStatus);

    /**
     * 批量保存或更新员工工资录入
     * @param employeeId 员工ID
     * @param salaryMonth 工资月份
     * @param salaryDetails 工资明细
     * @param remark 备注
     */
    void batchSaveOrUpdate(String employeeId, String salaryMonth, Map<String, String> salaryDetails, String remark);

    /**
     * 完成工资录入
     * @param employeeId 员工ID
     * @param salaryMonth 工资月份
     */
    void completeEntry(String employeeId, String salaryMonth);

    /**
     * 计算录入状态
     * @param employeeId 员工ID
     * @param salaryMonth 工资月份
     * @return 录入状态(0-未录入,1-部分录入,2-已完成)
     */
    String calculateEntryStatus(String employeeId, String salaryMonth);

    /**
     * 获取员工工资录入初始值（基于工资基数）
     * @param employeeId 员工ID
     * @param salaryMonth 工资月份
     * @return 工资明细Map（key为templateId，value为金额）
     */
    Map<String, String> getInitialSalaryData(String employeeId, String salaryMonth);
}

