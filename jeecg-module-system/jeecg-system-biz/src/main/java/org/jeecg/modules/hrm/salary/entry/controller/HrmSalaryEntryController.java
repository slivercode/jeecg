package org.jeecg.modules.hrm.salary.entry.controller;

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
import org.jeecg.modules.hrm.salary.entry.entity.HrmSalaryEntry;
import org.jeecg.modules.hrm.salary.entry.service.IHrmSalaryEntryService;
import org.jeecg.modules.hrm.salary.entry.vo.SalaryEntryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 工资录入管理Controller
 */
@Tag(name = "工资录入管理")
@RestController
@RequestMapping("/hrm/salary/entry")
@Slf4j
public class HrmSalaryEntryController extends JeecgController<HrmSalaryEntry, IHrmSalaryEntryService> {

    @Autowired
    private IHrmSalaryEntryService salaryEntryService;

    /**
     * 分页列表查询（按月份和员工展示）
     */
    @Operation(summary = "工资录入-分页列表查询")
    @GetMapping("/list")
    @RequiresPermissions("hrm:salary:entry:query")
    public Result<IPage<SalaryEntryVO>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @Parameter(description = "工资月份") @RequestParam(name = "salaryMonth", required = false) String salaryMonth,
            @Parameter(description = "员工姓名") @RequestParam(name = "staffName", required = false) String staffName,
            @Parameter(description = "员工工号") @RequestParam(name = "jobNo", required = false) String jobNo,
            @Parameter(description = "录入状态") @RequestParam(name = "entryStatus", required = false) String entryStatus) {
        
        // 如果没有传入月份，默认为当前月
        if (salaryMonth == null || salaryMonth.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
            salaryMonth = sdf.format(new Date());
        }
        
        Page<SalaryEntryVO> page = new Page<>(pageNo, pageSize);
        IPage<SalaryEntryVO> pageList = salaryEntryService.getEmployeeSalaryEntryPage(page, salaryMonth, staffName, jobNo, entryStatus);
        return Result.OK(pageList);
    }

    /**
     * 批量保存或更新员工工资录入
     */
    @Operation(summary = "工资录入-批量保存或更新")
    @PostMapping("/batchSave")
    @AutoLog(value = "工资录入-批量保存或更新")
    @RequiresPermissions("hrm:salary:entry:edit")
    public Result<String> batchSave(@RequestBody Map<String, Object> params) {
        try {
            String employeeId = (String) params.get("employeeId");
            String salaryMonth = (String) params.get("salaryMonth");
            String remark = (String) params.get("remark");
            @SuppressWarnings("unchecked")
            Map<String, String> salaryDetails = (Map<String, String>) params.get("salaryDetails");
            
            salaryEntryService.batchSaveOrUpdate(employeeId, salaryMonth, salaryDetails, remark);
            return Result.OK("保存成功");
        } catch (Exception e) {
            log.error("保存工资录入失败", e);
            return Result.error("保存失败：" + e.getMessage());
        }
    }

    /**
     * 完成工资录入
     */
    @Operation(summary = "工资录入-完成录入")
    @PostMapping("/complete")
    @AutoLog(value = "工资录入-完成录入")
    @RequiresPermissions("hrm:salary:entry:complete")
    public Result<String> complete(
            @RequestParam(name = "employeeId") String employeeId,
            @RequestParam(name = "salaryMonth") String salaryMonth) {
        try {
            salaryEntryService.completeEntry(employeeId, salaryMonth);
            return Result.OK("操作成功");
        } catch (Exception e) {
            log.error("完成工资录入失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 新增
     */
    @Operation(summary = "工资录入-新增")
    @PostMapping("/add")
    @AutoLog(value = "工资录入-新增")
    @RequiresPermissions("hrm:salary:entry:add")
    public Result<String> add(@RequestBody HrmSalaryEntry salaryEntry) {
        salaryEntryService.save(salaryEntry);
        return Result.OK("添加成功");
    }

    /**
     * 编辑
     */
    @Operation(summary = "工资录入-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "工资录入-编辑")
    @RequiresPermissions("hrm:salary:entry:edit")
    public Result<String> edit(@RequestBody HrmSalaryEntry salaryEntry) {
        salaryEntryService.updateById(salaryEntry);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "工资录入-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "工资录入-通过id删除")
    @RequiresPermissions("hrm:salary:entry:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        HrmSalaryEntry salaryEntry = salaryEntryService.getById(id);
        if (salaryEntry != null) {
            salaryEntry.setDelFlag(1);
            salaryEntryService.updateById(salaryEntry);
        }
        return Result.OK("删除成功");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "工资录入-通过id查询")
    @GetMapping("/queryById")
    @RequiresPermissions("hrm:salary:entry:query")
    public Result<HrmSalaryEntry> queryById(@RequestParam(name = "id") String id) {
        HrmSalaryEntry salaryEntry = salaryEntryService.getById(id);
        if (salaryEntry == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(salaryEntry);
    }

    /**
     * 获取工资录入初始值（基于工资基数）
     */
    @Operation(summary = "工资录入-获取初始值")
    @GetMapping("/getInitialData")
    @RequiresPermissions("hrm:salary:entry:query")
    public Result<Map<String, String>> getInitialData(
            @RequestParam(name = "employeeId") String employeeId,
            @RequestParam(name = "salaryMonth") String salaryMonth) {
        Map<String, String> initialData = salaryEntryService.getInitialSalaryData(employeeId, salaryMonth);
        return Result.OK(initialData);
    }

    /**
     * 导出excel
     */
    @Operation(summary = "工资录入-导出")
    @RequestMapping("/exportXls")
    @RequiresPermissions("hrm:salary:entry:export")
    public ModelAndView exportXls(HttpServletRequest request, HrmSalaryEntry salaryEntry) {
        return super.exportXls(request, salaryEntry, HrmSalaryEntry.class, "工资录入");
    }

    /**
     * 通过excel导入数据
     */
    @Operation(summary = "工资录入-通过excel导入数据")
    @RequestMapping("/importExcel")
    @RequiresPermissions("hrm:salary:entry:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, HrmSalaryEntry.class);
    }
}

