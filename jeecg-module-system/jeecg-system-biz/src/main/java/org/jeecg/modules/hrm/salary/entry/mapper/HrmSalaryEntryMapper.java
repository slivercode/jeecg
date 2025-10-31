package org.jeecg.modules.hrm.salary.entry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.hrm.salary.entry.entity.HrmSalaryEntry;
import org.jeecg.modules.hrm.salary.entry.vo.SalaryEntryVO;

import java.util.List;

/**
 * 工资录入Mapper接口
 */
public interface HrmSalaryEntryMapper extends BaseMapper<HrmSalaryEntry> {

    /**
     * 获取指定月份的员工工资录入列表
     * @param salaryMonth 工资月份
     * @param staffName 员工姓名
     * @param jobNo 员工工号
     * @param entryStatus 录入状态
     * @return 工资录入VO列表
     */
    List<SalaryEntryVO> getEmployeeSalaryEntryList(@Param("salaryMonth") String salaryMonth,
                                                     @Param("staffName") String staffName,
                                                     @Param("jobNo") String jobNo,
                                                     @Param("entryStatus") String entryStatus);
}

