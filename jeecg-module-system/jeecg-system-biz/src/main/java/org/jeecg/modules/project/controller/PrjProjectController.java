package org.jeecg.modules.project.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.jeecg.modules.project.entity.PrjProject;
import org.jeecg.modules.project.service.IPrjProjectService;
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
 * 项目基本信息管理Controller
 */
@Tag(name = "项目基本信息管理")
@RestController
@RequestMapping("/project/prjProject")
@Slf4j
public class PrjProjectController extends JeecgController<PrjProject, IPrjProjectService> {

    @Autowired
    private IPrjProjectService projectService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "项目基本信息-分页列表查询")
    @GetMapping("/list")
    public Result<IPage<PrjProject>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            PrjProject project,
            HttpServletRequest req) {
        QueryWrapper<PrjProject> queryWrapper = QueryGenerator.initQueryWrapper(project, req.getParameterMap());
        Page<PrjProject> page = new Page<>(pageNo, pageSize);
        IPage<PrjProject> pageList = projectService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 新增
     */
    @Operation(summary = "项目基本信息-新增")
    @PostMapping("/add")
    @AutoLog(value = "项目基本信息-新增")
    @RequiresPermissions("project:add")
    public Result<String> add(@RequestBody PrjProject project) {
        // 设置默认状态为进行中
        if (project.getProjectStatus() == null) {
            project.setProjectStatus("20");
        }
        projectService.save(project);
        return Result.OK("添加成功");
    }

    /**
     * 编辑
     */
    @Operation(summary = "项目基本信息-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "项目基本信息-编辑")
    @RequiresPermissions("project:edit")
    public Result<String> edit(@RequestBody PrjProject project) {
        projectService.updateById(project);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "项目基本信息-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "项目基本信息-通过id删除")
    @RequiresPermissions("project:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        // 检查项目是否有成员
        if (projectService.checkProjectMembers(id)) {
            return Result.error("项目存在成员，不能删除");
        }
        
        // 逻辑删除
        PrjProject project = projectService.getById(id);
        if (project != null) {
            project.setDelFlag(1);
            projectService.updateById(project);
        }
        return Result.OK("删除成功");
    }

    /**
     * 批量删除
     */
    @Operation(summary = "项目基本信息-批量删除")
    @DeleteMapping("/deleteBatch")
    @AutoLog(value = "项目基本信息-批量删除")
    @RequiresPermissions("project:delete")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        String[] idArray = ids.split(",");
        for (String id : idArray) {
            // 检查项目是否有成员
            if (projectService.checkProjectMembers(id)) {
                return Result.error("项目[" + id + "]存在成员，不能删除");
            }
            
            PrjProject project = projectService.getById(id);
            if (project != null) {
                project.setDelFlag(1);
                projectService.updateById(project);
            }
        }
        return Result.OK("批量删除成功");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "项目基本信息-通过id查询")
    @GetMapping("/queryById")
    public Result<PrjProject> queryById(@RequestParam(name = "id") String id) {
        PrjProject project = projectService.getById(id);
        if (project == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(project);
    }

    /**
     * 获取项目详情（含成员和统计信息）
     */
    @Operation(summary = "项目基本信息-获取项目详情")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable("id") String id) {
        Map<String, Object> detail = projectService.getProjectDetail(id);
        return Result.OK(detail);
    }

    /**
     * 变更项目状态
     */
    @Operation(summary = "项目基本信息-变更项目状态")
    @PostMapping("/changeStatus")
    @AutoLog(value = "项目基本信息-变更项目状态")
    @RequiresPermissions("project:changeStatus")
    public Result<String> changeStatus(@RequestBody Map<String, String> params) {
        String projectId = params.get("projectId");
        String newStatus = params.get("newStatus");
        
        if (projectId == null || newStatus == null) {
            return Result.error("参数不完整");
        }
        
        try {
            projectService.changeProjectStatus(projectId, newStatus);
            return Result.OK("状态变更成功");
        } catch (Exception e) {
            log.error("变更项目状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取项目统计信息
     */
    @Operation(summary = "项目基本信息-获取项目统计信息")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(@RequestParam(name = "projectId") String projectId) {
        Map<String, Object> statistics = projectService.getProjectStatistics(projectId);
        return Result.OK(statistics);
    }

    /**
     * 导出Excel
     */
    @Operation(summary = "项目基本信息-导出")
    @GetMapping("/exportXls")
    @RequiresPermissions("project:export")
    public ModelAndView exportXls(HttpServletRequest request, PrjProject project) {
        return super.exportXls(request, project, PrjProject.class, "项目基本信息");
    }

    /**
     * 通过Excel导入数据
     */
    @Operation(summary = "项目基本信息-通过Excel导入")
    @PostMapping("/importExcel")
    @RequiresPermissions("project:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, PrjProject.class);
    }
}


