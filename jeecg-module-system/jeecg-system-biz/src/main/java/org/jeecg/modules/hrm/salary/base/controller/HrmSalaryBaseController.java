package org.jeecg.modules.hrm.salary.base.controller;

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
import org.jeecg.modules.hrm.salary.base.entity.HrmSalaryBase;
import org.jeecg.modules.hrm.salary.base.service.IHrmSalaryBaseService;
import org.jeecg.modules.hrm.salary.base.vo.SalaryBaseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

/**
 * 工资基数管理Controller
 */
@Tag(name = "工资基数管理")
@RestController
@RequestMapping("/hrm/salary/base")
@Slf4j
public class HrmSalaryBaseController extends JeecgController<HrmSalaryBase, IHrmSalaryBaseService> {

    @Autowired
    private IHrmSalaryBaseService salaryBaseService;

    /**
     * 分页列表查询（按员工展示）
     */
    @Operation(summary = "工资基数-分页列表查询")
    @GetMapping("/list")
    @RequiresPermissions("hrm:salary:base:query")
    public Result<IPage<SalaryBaseVO>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @Parameter(description = "员工姓名") @RequestParam(name = "staffName", required = false) String staffName,
            @Parameter(description = "员工工号") @RequestParam(name = "jobNo", required = false) String jobNo,
            @Parameter(description = "在职状态") @RequestParam(name = "statusStaff", required = false) String statusStaff) {
        Page<SalaryBaseVO> page = new Page<>(pageNo, pageSize);
        IPage<SalaryBaseVO> pageList = salaryBaseService.getEmployeeSalaryBasePage(page, staffName, jobNo, statusStaff);
        return Result.OK(pageList);
    }

    /**
     * 批量保存或更新员工工资基数
     */
    @Operation(summary = "工资基数-批量保存或更新")
    @PostMapping("/batchSave")
    @AutoLog(value = "工资基数-批量保存或更新")
    @RequiresPermissions("hrm:salary:base:edit")
    public Result<String> batchSave(@RequestBody Map<String, Object> params) {
        try {
            String employeeId = (String) params.get("employeeId");
            @SuppressWarnings("unchecked")
            Map<String, String> salaryBaseMap = (Map<String, String>) params.get("salaryBaseDetails");
            
            salaryBaseService.batchSaveOrUpdate(employeeId, salaryBaseMap);
            return Result.OK("保存成功");
        } catch (Exception e) {
            log.error("保存工资基数失败", e);
            return Result.error("保存失败：" + e.getMessage());
        }
    }

    /**
     * 新增
     */
    @Operation(summary = "工资基数-新增")
    @PostMapping("/add")
    @AutoLog(value = "工资基数-新增")
    @RequiresPermissions("hrm:salary:base:add")
    public Result<String> add(@RequestBody HrmSalaryBase salaryBase) {
        salaryBaseService.save(salaryBase);
        return Result.OK("添加成功");
    }

    /**
     * 编辑
     */
    @Operation(summary = "工资基数-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "工资基数-编辑")
    @RequiresPermissions("hrm:salary:base:edit")
    public Result<String> edit(@RequestBody HrmSalaryBase salaryBase) {
        salaryBaseService.updateById(salaryBase);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "工资基数-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "工资基数-通过id删除")
    @RequiresPermissions("hrm:salary:base:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        HrmSalaryBase salaryBase = salaryBaseService.getById(id);
        if (salaryBase != null) {
            salaryBase.setDelFlag(1);
            salaryBaseService.updateById(salaryBase);
        }
        return Result.OK("删除成功");
    }

    /**
     * 删除员工的所有工资基数
     */
    @Operation(summary = "工资基数-删除员工工资基数")
    @DeleteMapping("/deleteByEmployee")
    @AutoLog(value = "工资基数-删除员工工资基数")
    @RequiresPermissions("hrm:salary:base:delete")
    public Result<String> deleteByEmployee(@RequestParam(name = "employeeId") String employeeId) {
        try {
            salaryBaseService.deleteByEmployeeId(employeeId);
            return Result.OK("删除成功");
        } catch (Exception e) {
            log.error("删除员工工资基数失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "工资基数-通过id查询")
    @GetMapping("/queryById")
    @RequiresPermissions("hrm:salary:base:query")
    public Result<HrmSalaryBase> queryById(@RequestParam(name = "id") String id) {
        HrmSalaryBase salaryBase = salaryBaseService.getById(id);
        if (salaryBase == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(salaryBase);
    }

    /**
     * 导出excel
     */
    @Operation(summary = "工资基数-导出")
    @RequestMapping("/exportXls")
    @RequiresPermissions("hrm:salary:base:export")
    public ModelAndView exportXls(HttpServletRequest request, HrmSalaryBase salaryBase) {
        return super.exportXls(request, salaryBase, HrmSalaryBase.class, "工资基数");
    }

    /**
     * 通过excel导入数据
     */
    @Operation(summary = "工资基数-通过excel导入数据")
    @RequestMapping("/importExcel")
    @RequiresPermissions("hrm:salary:base:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, HrmSalaryBase.class);
    }
}
