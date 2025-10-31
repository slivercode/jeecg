package org.jeecg.modules.hrm.salary.template.controller;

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
import org.jeecg.modules.hrm.salary.template.entity.HrmSalaryTemplate;
import org.jeecg.modules.hrm.salary.template.service.IHrmSalaryTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;

/**
 * 工资模版管理Controller
 */
@Tag(name = "工资模版管理")
@RestController
@RequestMapping("/hrm/salary/template")
@Slf4j
public class HrmSalaryTemplateController extends JeecgController<HrmSalaryTemplate, IHrmSalaryTemplateService> {

    @Autowired
    private IHrmSalaryTemplateService templateService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "工资模版-分页列表查询")
    @GetMapping("/list")
    @RequiresPermissions("hrm:salary:template:query")
    public Result<IPage<HrmSalaryTemplate>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HrmSalaryTemplate template,
            HttpServletRequest req) {
        QueryWrapper<HrmSalaryTemplate> queryWrapper = QueryGenerator.initQueryWrapper(template, req.getParameterMap());
        // 过滤已删除的记录
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByAsc("display_order");
        Page<HrmSalaryTemplate> page = new Page<>(pageNo, pageSize);
        IPage<HrmSalaryTemplate> pageList = templateService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 获取所有启用的模版字段
     */
    @Operation(summary = "工资模版-获取所有启用的模版字段")
    @GetMapping("/active")
    @RequiresPermissions("hrm:salary:template:query")
    public Result<List<HrmSalaryTemplate>> getActiveTemplateFields(
            @Parameter(description = "模版名称") @RequestParam(name = "templateName", required = false) String templateName) {
        List<HrmSalaryTemplate> list = templateService.getActiveTemplateFields(templateName);
        return Result.OK(list);
    }

    /**
     * 新增
     */
    @Operation(summary = "工资模版-新增")
    @PostMapping("/add")
    @AutoLog(value = "工资模版-新增")
    @RequiresPermissions("hrm:salary:template:add")
    public Result<String> add(@RequestBody HrmSalaryTemplate template) {
        templateService.save(template);
        return Result.OK("添加成功");
    }

    /**
     * 编辑
     */
    @Operation(summary = "工资模版-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "工资模版-编辑")
    @RequiresPermissions("hrm:salary:template:edit")
    public Result<String> edit(@RequestBody HrmSalaryTemplate template) {
        templateService.updateById(template);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "工资模版-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "工资模版-通过id删除")
    @RequiresPermissions("hrm:salary:template:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        HrmSalaryTemplate template = templateService.getById(id);
        if (template != null) {
            template.setDelFlag(1);
            templateService.updateById(template);
        }
        return Result.OK("删除成功");
    }

    /**
     * 批量删除
     */
    @Operation(summary = "工资模版-批量删除")
    @DeleteMapping("/deleteBatch")
    @AutoLog(value = "工资模版-批量删除")
    @RequiresPermissions("hrm:salary:template:delete")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        String[] idArray = ids.split(",");
        Arrays.stream(idArray).forEach(id -> {
            HrmSalaryTemplate template = templateService.getById(id);
            if (template != null) {
                template.setDelFlag(1);
                templateService.updateById(template);
            }
        });
        return Result.OK("批量删除成功");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "工资模版-通过id查询")
    @GetMapping("/queryById")
    @RequiresPermissions("hrm:salary:template:query")
    public Result<HrmSalaryTemplate> queryById(@RequestParam(name = "id") String id) {
        HrmSalaryTemplate template = templateService.getById(id);
        if (template == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(template);
    }

    /**
     * 更新显示顺序
     */
    @Operation(summary = "工资模版-更新显示顺序")
    @PutMapping("/updateOrder")
    @AutoLog(value = "工资模版-更新显示顺序")
    @RequiresPermissions("hrm:salary:template:sort")
    public Result<String> updateDisplayOrder(
            @RequestParam(name = "id") String id,
            @RequestParam(name = "order") Integer order) {
        templateService.updateDisplayOrder(id, order);
        return Result.OK("更新成功");
    }

    /**
     * 导出excel
     */
    @Operation(summary = "工资模版-导出")
    @RequestMapping("/exportXls")
    @RequiresPermissions("hrm:salary:template:export")
    public ModelAndView exportXls(HttpServletRequest request, HrmSalaryTemplate template) {
        return super.exportXls(request, template, HrmSalaryTemplate.class, "工资模版");
    }

    /**
     * 通过excel导入数据
     */
    @Operation(summary = "工资模版-通过excel导入数据")
    @RequestMapping("/importExcel")
    @RequiresPermissions("hrm:salary:template:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, HrmSalaryTemplate.class);
    }
}

