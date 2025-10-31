package org.jeecg.modules.hrm.dept.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.hrm.dept.entity.HrmDept;
import org.jeecg.modules.hrm.dept.entity.HrmDeptEmployee;
import org.jeecg.modules.hrm.dept.service.IHrmDeptEmployeeService;
import org.jeecg.modules.hrm.dept.service.IHrmDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人事部门管理Controller
 */
@Tag(name = "人事部门管理")
@RestController
@RequestMapping("/hrm/dept")
@Slf4j
public class HrmDeptController extends JeecgController<HrmDept, IHrmDeptService> {

    @Autowired
    private IHrmDeptService deptService;

    @Autowired
    private IHrmDeptEmployeeService deptEmployeeService;

    /**
     * 获取部门树
     */
    @Operation(summary = "人事部门-获取部门树")
    @GetMapping("/tree")
    @RequiresPermissions("hrm:dept:query")
    public Result<List<HrmDept>> queryDeptTree() {
        List<HrmDept> tree = deptService.queryDeptTree();
        return Result.OK(tree);
    }

    /**
     * 通过id查询部门详情
     */
    @Operation(summary = "人事部门-通过id查询")
    @GetMapping("/queryById")
    @RequiresPermissions("hrm:dept:query")
    public Result<HrmDept> queryById(@Parameter(description = "部门ID") @RequestParam(name = "id") String id) {
        HrmDept dept = deptService.getDeptById(id);
        if (dept == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(dept);
    }

    /**
     * 新增部门
     */
    @Operation(summary = "人事部门-新增")
    @PostMapping("/add")
    @AutoLog(value = "人事部门-新增")
    @RequiresPermissions("hrm:dept:add")
    public Result<String> add(@RequestBody HrmDept dept) {
        try {
            log.info("接收到添加部门请求，部门对象：{}", dept);
            deptService.saveDept(dept);
            return Result.OK("添加成功");
        } catch (Exception e) {
            log.error("添加部门失败", e);
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 编辑部门
     */
    @Operation(summary = "人事部门-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "人事部门-编辑")
    @RequiresPermissions("hrm:dept:edit")
    public Result<String> edit(@RequestBody HrmDept dept) {
        try {
            deptService.updateDept(dept);
            return Result.OK("编辑成功");
        } catch (Exception e) {
            log.error("编辑部门失败", e);
            return Result.error("编辑失败：" + e.getMessage());
        }
    }

    /**
     * 通过id删除部门
     */
    @Operation(summary = "人事部门-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "人事部门-通过id删除")
    @RequiresPermissions("hrm:dept:delete")
    public Result<String> delete(@Parameter(description = "部门ID") @RequestParam(name = "id") String id) {
        try {
            deptService.deleteDeptWithCheck(id);
            return Result.OK("删除成功");
        } catch (Exception e) {
            log.error("删除部门失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除部门
     */
    @Operation(summary = "人事部门-批量删除")
    @DeleteMapping("/deleteBatch")
    @AutoLog(value = "人事部门-批量删除")
    @RequiresPermissions("hrm:dept:delete")
    public Result<String> deleteBatch(@Parameter(description = "部门ID列表，逗号分隔") @RequestParam(name = "ids") String ids) {
        try {
            String[] idArray = ids.split(",");
            for (String id : idArray) {
                deptService.deleteDeptWithCheck(id);
            }
            return Result.OK("批量删除成功");
        } catch (Exception e) {
            log.error("批量删除部门失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取部门员工列表
     */
    @Operation(summary = "人事部门-获取部门员工列表")
    @GetMapping("/employees")
    @RequiresPermissions("hrm:dept:query")
    public Result<List<HrmDeptEmployee>> getEmployees(
            @Parameter(description = "部门ID") @RequestParam(name = "deptId") String deptId) {
        List<HrmDeptEmployee> employees = deptEmployeeService.getEmployeesByDeptId(deptId);
        return Result.OK(employees);
    }

    /**
     * 分配员工到部门
     */
    @Operation(summary = "人事部门-分配员工")
    @PostMapping("/assignEmployee")
    @AutoLog(value = "人事部门-分配员工")
    @RequiresPermissions("hrm:dept:assign")
    public Result<String> assignEmployee(@RequestBody HrmDeptEmployee deptEmployee) {
        try {
            deptEmployeeService.assignEmployeeToDept(deptEmployee);
            return Result.OK("分配成功");
        } catch (Exception e) {
            log.error("分配员工失败", e);
            return Result.error("分配失败：" + e.getMessage());
        }
    }

    /**
     * 从部门移除员工
     */
    @Operation(summary = "人事部门-移除员工")
    @DeleteMapping("/removeEmployee")
    @AutoLog(value = "人事部门-移除员工")
    @RequiresPermissions("hrm:dept:assign")
    public Result<String> removeEmployee(@Parameter(description = "记录ID") @RequestParam(name = "id") String id) {
        try {
            deptEmployeeService.removeEmployeeFromDept(id);
            return Result.OK("移除成功");
        } catch (Exception e) {
            log.error("移除员工失败", e);
            return Result.error("移除失败：" + e.getMessage());
        }
    }

    /**
     * 根据员工ID查询部门列表
     */
    @Operation(summary = "人事部门-根据员工ID查询部门")
    @GetMapping("/queryByEmployeeId")
    @RequiresPermissions("hrm:dept:query")
    public Result<List<HrmDeptEmployee>> queryByEmployeeId(
            @Parameter(description = "员工ID") @RequestParam(name = "employeeId") String employeeId) {
        List<HrmDeptEmployee> depts = deptEmployeeService.getDeptsByEmployeeId(employeeId);
        return Result.OK(depts);
    }
}

