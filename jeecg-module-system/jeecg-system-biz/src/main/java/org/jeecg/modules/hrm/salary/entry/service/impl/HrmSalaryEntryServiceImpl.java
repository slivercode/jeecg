package org.jeecg.modules.hrm.salary.entry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.hrm.salary.entry.entity.HrmSalaryEntry;
import org.jeecg.modules.hrm.salary.entry.mapper.HrmSalaryEntryMapper;
import org.jeecg.modules.hrm.salary.entry.service.IHrmSalaryEntryService;
import org.jeecg.modules.hrm.salary.base.entity.HrmSalaryBase;
import org.jeecg.modules.hrm.salary.base.service.IHrmSalaryBaseService;
import org.jeecg.modules.hrm.salary.entry.vo.SalaryEntryVO;
import org.jeecg.modules.hrm.salary.template.entity.HrmSalaryTemplate;
import org.jeecg.modules.hrm.salary.template.service.IHrmSalaryTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工资录入Service实现
 */
@Service
public class HrmSalaryEntryServiceImpl extends ServiceImpl<HrmSalaryEntryMapper, HrmSalaryEntry> implements IHrmSalaryEntryService {

    @Autowired
    private IHrmSalaryTemplateService templateService;

    @Autowired
    private HrmSalaryEntryMapper salaryEntryMapper;

    @Autowired
    private IHrmSalaryBaseService salaryBaseService;

    @Override
    public IPage<SalaryEntryVO> getEmployeeSalaryEntryPage(Page<SalaryEntryVO> page, String salaryMonth, String staffName, String jobNo, String entryStatus) {
        // 获取员工工资录入列表
        List<SalaryEntryVO> employeeList = salaryEntryMapper.getEmployeeSalaryEntryList(salaryMonth, staffName, jobNo, entryStatus);

        // 获取所有启用的模版字段
        List<HrmSalaryTemplate> templateFields = templateService.getActiveTemplateFields(null);

        // 为每个员工填充工资明细
        for (SalaryEntryVO vo : employeeList) {
            Map<String, String> salaryDetails = new HashMap<>();
            
            // 查询该员工该月份的所有工资录入
            LambdaQueryWrapper<HrmSalaryEntry> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(HrmSalaryEntry::getEmployeeId, vo.getEmployeeId());
            queryWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
            queryWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
            List<HrmSalaryEntry> salaryEntries = list(queryWrapper);
            
            Map<String, HrmSalaryEntry> entryMap = salaryEntries.stream()
                    .collect(Collectors.toMap(HrmSalaryEntry::getTemplateId, entry -> entry, (v1, v2) -> v1));
            
            // 按模版字段填充数据
            for (HrmSalaryTemplate template : templateFields) {
                HrmSalaryEntry entry = entryMap.get(template.getTemplateId());
                if (entry != null && entry.getFieldValue() != null) {
                    salaryDetails.put(template.getFieldCode(), entry.getFieldValue().toString());
                } else {
                    salaryDetails.put(template.getFieldCode(), "0.00");
                }
            }
            
            vo.setSalaryDetails(salaryDetails);
            vo.setSalaryMonth(salaryMonth);
            
            // 如果entry_status为null，设置为未录入
            if (vo.getEntryStatus() == null) {
                vo.setEntryStatus("0");
            }
        }

        // 手动分页
        int total = employeeList.size();
        int pageNo = (int) page.getCurrent();
        int pageSize = (int) page.getSize();
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<SalaryEntryVO> pageRecords = employeeList.subList(fromIndex, toIndex);

        Page<SalaryEntryVO> resultPage = new Page<>(pageNo, pageSize, total);
        resultPage.setRecords(pageRecords);

        return resultPage;
    }

    @Override
    public void batchSaveOrUpdate(String employeeId, String salaryMonth, Map<String, String> salaryDetails, String remark) {
        for (Map.Entry<String, String> entry : salaryDetails.entrySet()) {
            String templateId = entry.getKey();
            String valueStr = entry.getValue();
            
            BigDecimal value = new BigDecimal(valueStr);
            
            // 查找是否已存在
            LambdaQueryWrapper<HrmSalaryEntry> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(HrmSalaryEntry::getEmployeeId, employeeId);
            queryWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
            queryWrapper.eq(HrmSalaryEntry::getTemplateId, templateId);
            queryWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
            queryWrapper.last("LIMIT 1");
            HrmSalaryEntry existingEntry = getOne(queryWrapper);
            
            if (existingEntry != null) {
                // 更新
                existingEntry.setFieldValue(value);
                existingEntry.setRemark(remark);
                // 计算录入状态
                String status = calculateEntryStatus(employeeId, salaryMonth);
                existingEntry.setEntryStatus(status);
                updateById(existingEntry);
            } else {
                // 新增
                HrmSalaryEntry newEntry = new HrmSalaryEntry();
                newEntry.setEmployeeId(employeeId);
                newEntry.setSalaryMonth(salaryMonth);
                newEntry.setTemplateId(templateId);
                newEntry.setFieldValue(value);
                newEntry.setRemark(remark);
                newEntry.setEntryStatus("1"); // 部分录入
                newEntry.setDelFlag(0);
                save(newEntry);
            }
        }
        
        // 更新录入状态
        String finalStatus = calculateEntryStatus(employeeId, salaryMonth);
        LambdaQueryWrapper<HrmSalaryEntry> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(HrmSalaryEntry::getEmployeeId, employeeId);
        updateWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
        updateWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
        List<HrmSalaryEntry> entries = list(updateWrapper);
        for (HrmSalaryEntry e : entries) {
            e.setEntryStatus(finalStatus);
            updateById(e);
        }
    }

    @Override
    public void completeEntry(String employeeId, String salaryMonth) {
        LambdaQueryWrapper<HrmSalaryEntry> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryEntry::getEmployeeId, employeeId);
        queryWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
        queryWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
        
        List<HrmSalaryEntry> entries = list(queryWrapper);
        for (HrmSalaryEntry entry : entries) {
            entry.setEntryStatus("2"); // 已完成
            updateById(entry);
        }
    }

    @Override
    public String calculateEntryStatus(String employeeId, String salaryMonth) {
        // 获取所有必填的模版字段
        List<HrmSalaryTemplate> requiredFields = templateService.getActiveTemplateFields(null).stream()
                .filter(t -> "1".equals(t.getIsRequired()))
                .collect(Collectors.toList());
        
        if (requiredFields.isEmpty()) {
            return "2"; // 如果没有必填字段，直接标记为已完成
        }
        
        // 查询已录入的字段
        LambdaQueryWrapper<HrmSalaryEntry> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryEntry::getEmployeeId, employeeId);
        queryWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
        queryWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
        List<HrmSalaryEntry> entries = list(queryWrapper);
        
        if (entries.isEmpty()) {
            return "0"; // 未录入
        }
        
        // 检查是否所有必填字段都已录入
        Map<String, HrmSalaryEntry> entryMap = entries.stream()
                .collect(Collectors.toMap(HrmSalaryEntry::getTemplateId, e -> e, (v1, v2) -> v1));
        
        boolean allFilled = true;
        for (HrmSalaryTemplate template : requiredFields) {
            HrmSalaryEntry entry = entryMap.get(template.getTemplateId());
            if (entry == null || entry.getFieldValue() == null || entry.getFieldValue().compareTo(BigDecimal.ZERO) == 0) {
                allFilled = false;
                break;
            }
        }
        
        return allFilled ? "2" : "1"; // 2-已完成, 1-部分录入
    }

    @Override
    public Map<String, String> getInitialSalaryData(String employeeId, String salaryMonth) {
        Map<String, String> initialData = new HashMap<>();
        
        // 1. 先查询该员工该月份是否已有工资录入
        LambdaQueryWrapper<HrmSalaryEntry> entryQueryWrapper = new LambdaQueryWrapper<>();
        entryQueryWrapper.eq(HrmSalaryEntry::getEmployeeId, employeeId);
        entryQueryWrapper.eq(HrmSalaryEntry::getSalaryMonth, salaryMonth);
        entryQueryWrapper.eq(HrmSalaryEntry::getDelFlag, 0);
        List<HrmSalaryEntry> existingEntries = list(entryQueryWrapper);
        
        if (!existingEntries.isEmpty()) {
            // 如果已有录入数据，返回已录入的数据
            for (HrmSalaryEntry entry : existingEntries) {
                if (entry.getFieldValue() != null) {
                    initialData.put(entry.getTemplateId(), entry.getFieldValue().toString());
                }
            }
            return initialData;
        }
        
        // 2. 如果没有录入数据，则使用工资基数作为初始值
        LambdaQueryWrapper<HrmSalaryBase> baseQueryWrapper = new LambdaQueryWrapper<>();
        baseQueryWrapper.eq(HrmSalaryBase::getEmployeeId, employeeId);
        baseQueryWrapper.eq(HrmSalaryBase::getDelFlag, 0);
        List<HrmSalaryBase> salaryBases = salaryBaseService.list(baseQueryWrapper);
        
        for (HrmSalaryBase base : salaryBases) {
            if (base.getBaseAmount() != null) {
                initialData.put(base.getTemplateId(), base.getBaseAmount().toString());
            }
        }
        
        return initialData;
    }
}

