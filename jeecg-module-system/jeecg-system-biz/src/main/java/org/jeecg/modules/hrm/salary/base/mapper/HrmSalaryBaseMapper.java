package org.jeecg.modules.hrm.salary.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.hrm.salary.base.entity.HrmSalaryBase;
import org.jeecg.modules.hrm.salary.base.vo.SalaryBaseVO;

import java.util.List;

/**
 * 工资基数Mapper接口
 */
public interface HrmSalaryBaseMapper extends BaseMapper<HrmSalaryBase> {

    /**
     * 获取员工工资基数列表（含员工信息）
     * @param staffName 员工姓名
     * @param jobNo 员工工号
     * @param statusStaff 在职状态
     * @return 工资基数VO列表
     */
    List<SalaryBaseVO> getEmployeeSalaryBaseList(@Param("staffName") String staffName, 
                                                  @Param("jobNo") String jobNo,
                                                  @Param("statusStaff") String statusStaff);
}

