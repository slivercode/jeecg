package org.jeecg.modules.project.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.jeecg.modules.project.entity.PrjProjectMember;
import org.jeecg.modules.project.entity.VProjectMemberInfo;
import org.jeecg.modules.project.service.IPrjProjectMemberService;
import org.jeecg.modules.project.service.IVProjectMemberInfoService;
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
 * 项目人员管理Controller
 */
@Tag(name = "项目人员管理")
@RestController
@RequestMapping("/project/prjProjectMember")
@Slf4j
public class PrjProjectMemberController extends JeecgController<PrjProjectMember, IPrjProjectMemberService> {

    @Autowired
    private IPrjProjectMemberService projectMemberService;

    @Autowired
    private IVProjectMemberInfoService projectMemberInfoService;

    /**
     * 分页列表查询（使用视图）
     */
    @Operation(summary = "项目人员管理-分页列表查询")
    @GetMapping("/list")
    public Result<IPage<VProjectMemberInfo>> queryPageList(
            @Parameter(description = "页码") @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页条数") @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @Parameter(description = "项目ID") @RequestParam(name = "projectId", required = false) String projectId,
            @Parameter(description = "员工姓名") @RequestParam(name = "staffName", required = false) String staffName,
            @Parameter(description = "部门名称") @RequestParam(name = "deptName", required = false) String deptName,
            @Parameter(description = "成员状态") @RequestParam(name = "memberStatus", required = false) String memberStatus,
            HttpServletRequest req) {
        
        Page<VProjectMemberInfo> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<VProjectMemberInfo> queryWrapper = new LambdaQueryWrapper<>();
        
        // 项目ID
        if (projectId != null && !projectId.isEmpty()) {
            queryWrapper.eq(VProjectMemberInfo::getProjectId, projectId);
        }
        
        // 员工姓名模糊查询
        if (staffName != null && !staffName.isEmpty()) {
            queryWrapper.like(VProjectMemberInfo::getStaffName, staffName);
        }
        
        // 部门名称模糊查询
        if (deptName != null && !deptName.isEmpty()) {
            queryWrapper.like(VProjectMemberInfo::getDeptName, deptName);
        }
        
        // 成员状态
        if (memberStatus != null && !memberStatus.isEmpty()) {
            queryWrapper.eq(VProjectMemberInfo::getMemberStatus, memberStatus);
        }
        
        // 按加入日期倒序
        queryWrapper.orderByDesc(VProjectMemberInfo::getJoinDate);
        
        IPage<VProjectMemberInfo> pageList = projectMemberInfoService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 新增
     */
    @Operation(summary = "项目人员管理-新增")
    @PostMapping("/add")
    @AutoLog(value = "项目人员管理-新增")
    @RequiresPermissions("project:member:add")
    public Result<String> add(@RequestBody PrjProjectMember member) {
        // 检查成员是否已存在
        if (projectMemberService.checkMemberExists(member.getProjectId(), member.getEmployeeId())) {
            return Result.error("该员工已在项目中，不能重复添加");
        }
        
        projectMemberService.save(member);
        return Result.OK("添加成功");
    }

    /**
     * 批量新增
     */
    @Operation(summary = "项目人员管理-批量新增")
    @PostMapping("/batchAdd")
    @AutoLog(value = "项目人员管理-批量新增")
    @RequiresPermissions("project:member:batchAdd")
    public Result<String> batchAdd(@RequestBody List<PrjProjectMember> members) {
        try {
            projectMemberService.batchAddMembers(members);
            return Result.OK("批量添加成功");
        } catch (Exception e) {
            log.error("批量添加项目成员失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 编辑
     */
    @Operation(summary = "项目人员管理-编辑")
    @PutMapping("/edit")
    @AutoLog(value = "项目人员管理-编辑")
    @RequiresPermissions("project:member:edit")
    public Result<String> edit(@RequestBody PrjProjectMember member) {
        projectMemberService.updateById(member);
        return Result.OK("编辑成功");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "项目人员管理-通过id删除")
    @DeleteMapping("/delete")
    @AutoLog(value = "项目人员管理-通过id删除")
    @RequiresPermissions("project:member:delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        PrjProjectMember member = projectMemberService.getById(id);
        if (member != null) {
            member.setDelFlag(1);
            projectMemberService.updateById(member);
        }
        return Result.OK("删除成功");
    }

    /**
     * 批量删除
     */
    @Operation(summary = "项目人员管理-批量删除")
    @DeleteMapping("/deleteBatch")
    @AutoLog(value = "项目人员管理-批量删除")
    @RequiresPermissions("project:member:delete")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        String[] idArray = ids.split(",");
        for (String id : idArray) {
            PrjProjectMember member = projectMemberService.getById(id);
            if (member != null) {
                member.setDelFlag(1);
                projectMemberService.updateById(member);
            }
        }
        return Result.OK("批量删除成功");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "项目人员管理-通过id查询")
    @GetMapping("/queryById")
    public Result<PrjProjectMember> queryById(@RequestParam(name = "id") String id) {
        PrjProjectMember member = projectMemberService.getById(id);
        if (member == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(member);
    }

    /**
     * 成员退出项目
     */
    @Operation(summary = "项目人员管理-成员退出项目")
    @PostMapping("/leave")
    @AutoLog(value = "项目人员管理-成员退出项目")
    @RequiresPermissions("project:member:leave")
    public Result<String> leave(@RequestParam(name = "id") String id) {
        try {
            projectMemberService.memberLeaveProject(id);
            return Result.OK("成员退出成功");
        } catch (Exception e) {
            log.error("成员退出项目失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据项目ID查询成员列表
     */
    @Operation(summary = "项目人员管理-根据项目ID查询成员列表")
    @GetMapping("/queryByProject")
    public Result<List<PrjProjectMember>> queryByProject(@RequestParam(name = "projectId") String projectId) {
        List<PrjProjectMember> list = projectMemberService.queryByProjectId(projectId);
        return Result.OK(list);
    }

    /**
     * 根据员工ID查询参与的项目列表
     */
    @Operation(summary = "项目人员管理-根据员工ID查询参与的项目列表")
    @GetMapping("/queryByEmployee")
    public Result<List<PrjProjectMember>> queryByEmployee(@RequestParam(name = "employeeId") String employeeId) {
        List<PrjProjectMember> list = projectMemberService.queryByEmployeeId(employeeId);
        return Result.OK(list);
    }

    /**
     * 导出excel
     */
    @Operation(summary = "项目人员管理-导出")
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("project:member:export")
    public ModelAndView exportXls(HttpServletRequest request, VProjectMemberInfo memberInfo) {
        // 构建查询条件
        LambdaQueryWrapper<VProjectMemberInfo> queryWrapper = new LambdaQueryWrapper<>();
        
        // 项目ID
        String projectId = request.getParameter("projectId");
        if (projectId != null && !projectId.isEmpty()) {
            queryWrapper.eq(VProjectMemberInfo::getProjectId, projectId);
        }
        
        // 员工姓名模糊查询
        String staffName = request.getParameter("staffName");
        if (staffName != null && !staffName.isEmpty()) {
            queryWrapper.like(VProjectMemberInfo::getStaffName, staffName);
        }
        
        // 部门名称模糊查询
        String deptName = request.getParameter("deptName");
        if (deptName != null && !deptName.isEmpty()) {
            queryWrapper.like(VProjectMemberInfo::getDeptName, deptName);
        }
        
        // 成员状态
        String memberStatus = request.getParameter("memberStatus");
        if (memberStatus != null && !memberStatus.isEmpty()) {
            queryWrapper.eq(VProjectMemberInfo::getMemberStatus, memberStatus);
        }
        
        // 查询数据
        List<VProjectMemberInfo> list = projectMemberInfoService.list(queryWrapper);
        
        // 导出
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "项目人员信息");
        mv.addObject(NormalExcelConstants.CLASS, VProjectMemberInfo.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("项目人员信息", "导出数据"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * 通过excel导入数据
     */
    @Operation(summary = "项目人员管理-导入")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("project:member:import")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            
            try {
                List<PrjProjectMember> list = ExcelImportUtil.importExcel(
                    file.getInputStream(),
                    PrjProjectMember.class,
                    params
                );
                
                // 批量保存
                for (PrjProjectMember member : list) {
                    if (!projectMemberService.checkMemberExists(member.getProjectId(), member.getEmployeeId())) {
                        projectMemberService.save(member);
                    }
                }
                
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("文件导入失败:" + e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("上传文件为空");
    }

    /**
     * 下载导入模板
     */
    @Operation(summary = "项目人员管理-下载导入模板")
    @RequestMapping(value = "/exportTemplateXls")
    public ModelAndView exportTemplateXls(HttpServletRequest request, HttpServletResponse response) {
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "项目人员导入模板");
        mv.addObject(NormalExcelConstants.CLASS, PrjProjectMember.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("项目人员导入模板", "模板信息"));
        mv.addObject(NormalExcelConstants.DATA_LIST, Arrays.asList());
        return mv;
    }
}


