package org.jeecg.modules.hrm.salary.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.hrm.salary.base.entity.HrmSalaryBase;
import org.jeecg.modules.hrm.salary.base.mapper.HrmSalaryBaseMapper;
import org.jeecg.modules.hrm.salary.base.service.IHrmSalaryBaseService;
import org.jeecg.modules.hrm.salary.base.vo.SalaryBaseVO;
import org.jeecg.modules.hrm.salary.template.entity.HrmSalaryTemplate;
import org.jeecg.modules.hrm.salary.template.service.IHrmSalaryTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工资基数Service实现
 */
@Slf4j
@Service
public class HrmSalaryBaseServiceImpl extends ServiceImpl<HrmSalaryBaseMapper, HrmSalaryBase> implements IHrmSalaryBaseService {

    @Autowired
    private HrmSalaryBaseMapper salaryBaseMapper;

    @Autowired
    private IHrmSalaryTemplateService salaryTemplateService;

    @Override
    public IPage<SalaryBaseVO> getEmployeeSalaryBasePage(Page<SalaryBaseVO> page, String staffName, String jobNo, String statusStaff) {
        // 1. 查询员工列表（去重）
        List<SalaryBaseVO> list = salaryBaseMapper.getEmployeeSalaryBaseList(staffName, jobNo, statusStaff);
        
        // 2. 为每个员工填充工资基数明细（按字段编码组织）
        for (SalaryBaseVO vo : list) {
            Map<String, String> salaryBaseDetails = new HashMap<>();
            
            // 查询该员工的所有工资基数记录
            LambdaQueryWrapper<HrmSalaryBase> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(HrmSalaryBase::getEmployeeId, vo.getEmployeeId());
            queryWrapper.eq(HrmSalaryBase::getDelFlag, 0);
            List<HrmSalaryBase> salaryBases = list(queryWrapper);
            
            // 将工资基数按字段编码组织成Map
            // Key是fieldCode（如base_salary），Value是金额
            for (HrmSalaryBase base : salaryBases) {
                // 根据templateId查询工资模板，获取fieldCode
                HrmSalaryTemplate template = salaryTemplateService.getById(base.getTemplateId());
                if (template != null && base.getBaseAmount() != null) {
                    salaryBaseDetails.put(template.getFieldCode(), base.getBaseAmount().toString());
                }
            }
            
            vo.setSalaryBaseDetails(salaryBaseDetails);
        }
        
        // 3. 手动分页
        int total = list.size();
        int pageNo = (int) page.getCurrent();
        int pageSize = (int) page.getSize();
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        
        List<SalaryBaseVO> pageList = fromIndex < total ? list.subList(fromIndex, toIndex) : list.subList(0, 0);
        
        page.setRecords(pageList);
        page.setTotal(total);
        
        return page;
    }

    @Override
    public HrmSalaryBase getByEmployeeAndTemplate(String employeeId, String templateId) {
        LambdaQueryWrapper<HrmSalaryBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryBase::getEmployeeId, employeeId);
        queryWrapper.eq(HrmSalaryBase::getTemplateId, templateId);
        queryWrapper.eq(HrmSalaryBase::getDelFlag, 0);
        queryWrapper.orderByDesc(HrmSalaryBase::getCreateTime);
        queryWrapper.last("LIMIT 1");
        
        return getOne(queryWrapper);
    }

    @Override
    public void batchSaveOrUpdate(String employeeId, Map<String, String> salaryBaseMap) {
        // salaryBaseMap的key是templateId，value是金额
        for (Map.Entry<String, String> entry : salaryBaseMap.entrySet()) {
            String templateId = entry.getKey();
            String amountStr = entry.getValue();
            
            // 查询是否已存在该员工的该模板字段基数
            HrmSalaryBase existingBase = getByEmployeeAndTemplate(employeeId, templateId);
            
            BigDecimal amount = null;
            try {
                if (amountStr != null && !amountStr.trim().isEmpty()) {
                    amount = new BigDecimal(amountStr);
                }
            } catch (NumberFormatException e) {
                log.warn("无效的金额格式: {}", amountStr);
                continue;
            }
            
            if (existingBase != null) {
                // 更新已有基数
                if (amount != null) {
                    existingBase.setBaseAmount(amount);
                    existingBase.setEffectiveDate(new Date());
                    updateById(existingBase);
                }
            } else {
                // 新增基数
                if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                    HrmSalaryBase newBase = new HrmSalaryBase();
                    newBase.setEmployeeId(employeeId);
                    newBase.setTemplateId(templateId);
                    newBase.setBaseAmount(amount);
                    newBase.setEffectiveDate(new Date());
                    newBase.setDelFlag(0);
                    save(newBase);
                }
            }
        }
    }

    @Override
    public void deleteByEmployeeId(String employeeId) {
        LambdaQueryWrapper<HrmSalaryBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryBase::getEmployeeId, employeeId);
        queryWrapper.eq(HrmSalaryBase::getDelFlag, 0);
        
        List<HrmSalaryBase> salaryBases = list(queryWrapper);
        for (HrmSalaryBase base : salaryBases) {
            base.setDelFlag(1);
            updateById(base);
        }
    }
}
