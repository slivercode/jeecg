package org.jeecg.modules.hrm.employee.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.hrm.employed.entity.HrmEmployedInfo;
import org.jeecg.modules.hrm.employed.service.IHrmEmployedInfoService;
import org.jeecg.modules.hrm.employee.entity.HrmEmployee;
import org.jeecg.modules.hrm.employee.service.IHrmEmployeeService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 人员基本信息管理Controller
 */
@Tag(name = "人员基本信息管理")
@RestController
@RequestMapping("/hrm/employee")
@Slf4j
public class HrmEmployeeController extends JeecgController<HrmEmployee, IHrmEmployeeService> {

    @Autowired
    private IHrmEmployeeService employeeService;

    @Autowired
    private IHrmEmployedInfoService employedInfoService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "人员基本信息-分页列表查询")
    @GetMapping("/list")
    public Result<IPage<HrmEmployee>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HrmEmployee employee,
            HttpServletRequest req) {
        Page<HrmEmployee> page = new Page<>(pageNo, pageSize);
        IPage<HrmEmployee> pageList = employeeService.queryPageWithEmployedInfo(page, employee);
        return Result.OK(pageList);
    }

    /**
     * 新增
     */
    @Operation(summary = "人员基本信息-新增")
    @PostMapping("/add")
    @AutoLog(value = "人员基本信息-新增")
    @RequiresPermissions("hrm:employee:add")
    public Result<String> add(@RequestBody HrmEmployee employee) {
        employeeService.saveWithEmployedInfo(employee);
        return Result.OK("添加成功");
    }

    /**
     * 编辑
     */
    @Operation(summary = "人员基本信息-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "人员基本信息-编辑")
    @RequiresPermissions("hrm:employee:edit")
    public Result<String> edit(@RequestBody HrmEmployee employee) {
        employeeService.updateWithEmployedInfo(employee);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "人员基本信息-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "人员基本信息-通过id删除")
    @RequiresPermissions("hrm:employee:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        employeeService.deleteWithEmployedInfo(id);
        return Result.OK("删除成功");
    }

    /**
     * 批量删除
     */
    @Operation(summary = "人员基本信息-批量删除")
    @DeleteMapping("/deleteBatch")
    @AutoLog(value = "人员基本信息-批量删除")
    @RequiresPermissions("hrm:employee:delete")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        String[] idArray = ids.split(",");
        for (String id : idArray) {
            employeeService.deleteWithEmployedInfo(id);
        }
        return Result.OK("批量删除成功");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "人员基本信息-通过id查询")
    @GetMapping("/queryById")
    public Result<HrmEmployee> queryById(@RequestParam(name = "id") String id) {
        HrmEmployee employee = employeeService.getByIdWithEmployedInfo(id);
        if (employee == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(employee);
    }

    /**
     * 员工离职
     */
    @Operation(summary = "人员基本信息-员工离职")
    @PostMapping("/leave")
    @AutoLog(value = "人员基本信息-员工离职")
    @RequiresPermissions("hrm:employee:leave")
    public Result<String> leave(@RequestBody HrmEmployedInfo employedInfo) {
        if (employedInfo.getId() == null) {
            return Result.error("受雇信息ID不能为空");
        }
        
        // 更新受雇信息状态
        employedInfo.setStatusStaff("2"); // 设置为离职
        employedInfoService.updateById(employedInfo);
        
        return Result.OK("离职登记成功");
    }

    /**
     * 导出excel
     */
    @Operation(summary = "人员基本信息-导出")
    @RequestMapping("/exportXls")
    @RequiresPermissions("hrm:employee:export")
    public ModelAndView exportXls(HttpServletRequest request, HrmEmployee employee) {
        return super.exportXls(request, employee, HrmEmployee.class, "人员基本信息");
    }

    /**
     * 通过excel导入数据
     */
    @Operation(summary = "人员基本信息-通过excel导入数据")
    @RequestMapping("/importExcel")
    @RequiresPermissions("hrm:employee:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, HrmEmployee.class);
    }
}

