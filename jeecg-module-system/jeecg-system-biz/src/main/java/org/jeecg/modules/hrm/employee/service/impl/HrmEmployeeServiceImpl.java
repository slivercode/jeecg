package org.jeecg.modules.hrm.employee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.hrm.employed.entity.HrmEmployedInfo;
import org.jeecg.modules.hrm.employed.service.IHrmEmployedInfoService;
import org.jeecg.modules.hrm.employee.entity.HrmEmployee;
import org.jeecg.modules.hrm.employee.mapper.HrmEmployeeMapper;
import org.jeecg.modules.hrm.employee.service.IHrmEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 人员基本信息Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class HrmEmployeeServiceImpl extends ServiceImpl<HrmEmployeeMapper, HrmEmployee>
        implements IHrmEmployeeService {

    @Autowired
    private IHrmEmployedInfoService employedInfoService;

    /**
     * 分页查询（带受雇信息）
     */
    @Override
    public IPage<HrmEmployee> queryPageWithEmployedInfo(Page<HrmEmployee> page, HrmEmployee employee) {
        // 构建查询条件
        LambdaQueryWrapper<HrmEmployee> queryWrapper = buildQueryWrapper(employee);
        
        // 查询员工列表
        IPage<HrmEmployee> pageList = this.page(page, queryWrapper);
        
        // 填充受雇信息
        if (pageList.getRecords() != null && !pageList.getRecords().isEmpty()) {
            pageList.getRecords().forEach(emp -> {
                HrmEmployedInfo info = employedInfoService.getOne(
                    new LambdaQueryWrapper<HrmEmployedInfo>()
                        .eq(HrmEmployedInfo::getEmployeeId, emp.getEmployeeId())
                        .eq(HrmEmployedInfo::getDelFlag, 0)
                );
                emp.setEmployedInfo(info);
            });
        }
        
        return pageList;
    }

    /**
     * 保存员工信息（含受雇信息）
     */
    @Override
    public void saveWithEmployedInfo(HrmEmployee employee) {
        // 保存员工基本信息
        this.save(employee);
        
        // 保存受雇信息
        if (employee.getEmployedInfo() != null) {
            HrmEmployedInfo info = employee.getEmployedInfo();
            info.setEmployeeId(employee.getEmployeeId());
            if (StringUtils.isBlank(info.getStatusStaff())) {
                info.setStatusStaff("1"); // 默认在职
            }
            employedInfoService.save(info);
        }
    }

    /**
     * 更新员工信息（含受雇信息）
     */
    @Override
    public void updateWithEmployedInfo(HrmEmployee employee) {
        // 更新员工基本信息
        this.updateById(employee);
        
        // 更新受雇信息
        if (employee.getEmployedInfo() != null) {
            HrmEmployedInfo info = employee.getEmployedInfo();
            info.setEmployeeId(employee.getEmployeeId());
            
            // 判断是否存在受雇信息
            HrmEmployedInfo existInfo = employedInfoService.getOne(
                new LambdaQueryWrapper<HrmEmployedInfo>()
                    .eq(HrmEmployedInfo::getEmployeeId, employee.getEmployeeId())
            );
            
            if (existInfo != null) {
                info.setId(existInfo.getId());
                employedInfoService.updateById(info);
            } else {
                employedInfoService.save(info);
            }
        }
    }

    /**
     * 查询详情（含受雇信息）
     */
    @Override
    public HrmEmployee getByIdWithEmployedInfo(String employeeId) {
        HrmEmployee employee = this.getById(employeeId);
        if (employee != null) {
            HrmEmployedInfo info = employedInfoService.getOne(
                new LambdaQueryWrapper<HrmEmployedInfo>()
                    .eq(HrmEmployedInfo::getEmployeeId, employeeId)
                    .eq(HrmEmployedInfo::getDelFlag, 0)
            );
            employee.setEmployedInfo(info);
        }
        return employee;
    }

    /**
     * 删除员工（含受雇信息）
     */
    @Override
    public void deleteWithEmployedInfo(String employeeId) {
        // 逻辑删除员工信息
        HrmEmployee employee = this.getById(employeeId);
        if (employee != null) {
            employee.setDelFlag(1);
            this.updateById(employee);
        }
        
        // 逻辑删除受雇信息
        HrmEmployedInfo info = employedInfoService.getOne(
            new LambdaQueryWrapper<HrmEmployedInfo>()
                .eq(HrmEmployedInfo::getEmployeeId, employeeId)
        );
        if (info != null) {
            info.setDelFlag(1);
            employedInfoService.updateById(info);
        }
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<HrmEmployee> buildQueryWrapper(HrmEmployee employee) {
        LambdaQueryWrapper<HrmEmployee> queryWrapper = new LambdaQueryWrapper<>();
        
        // 删除标志
        queryWrapper.eq(HrmEmployee::getDelFlag, 0);
        
        // 姓名模糊查询
        if (StringUtils.isNotBlank(employee.getStaffName())) {
            queryWrapper.like(HrmEmployee::getStaffName, employee.getStaffName());
        }
        
        // 手机号模糊查询
        if (StringUtils.isNotBlank(employee.getMobile())) {
            queryWrapper.like(HrmEmployee::getMobile, employee.getMobile());
        }
        
        // 性别精确查询
        if (StringUtils.isNotBlank(employee.getSex())) {
            queryWrapper.eq(HrmEmployee::getSex, employee.getSex());
        }
        
        // 企业ID
        if (StringUtils.isNotBlank(employee.getCompId())) {
            queryWrapper.eq(HrmEmployee::getCompId, employee.getCompId());
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(HrmEmployee::getCreateTime);
        
        return queryWrapper;
    }
}



