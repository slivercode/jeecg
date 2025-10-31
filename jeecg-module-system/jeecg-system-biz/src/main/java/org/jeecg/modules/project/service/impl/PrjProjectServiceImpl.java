package org.jeecg.modules.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.project.entity.PrjProject;
import org.jeecg.modules.project.entity.PrjProjectMember;
import org.jeecg.modules.project.mapper.PrjProjectMapper;
import org.jeecg.modules.project.service.IPrjProjectMemberService;
import org.jeecg.modules.project.service.IPrjProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 项目基本信息Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PrjProjectServiceImpl extends ServiceImpl<PrjProjectMapper, PrjProject>
        implements IPrjProjectService {

    @Autowired
    private IPrjProjectMemberService projectMemberService;

    /**
     * 变更项目状态
     */
    @Override
    public boolean changeProjectStatus(String projectId, String newStatus) {
        PrjProject project = this.getById(projectId);
        if (project == null) {
            throw new JeecgBootException("项目不存在");
        }
        
        // 状态变更业务规则验证
        String currentStatus = project.getProjectStatus();
        if (!validateStatusChange(currentStatus, newStatus)) {
            throw new JeecgBootException("不允许的状态变更");
        }
        
        project.setProjectStatus(newStatus);
        return this.updateById(project);
    }

    /**
     * 获取项目统计信息
     */
    @Override
    public Map<String, Object> getProjectStatistics(String projectId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 统计项目成员数量
        long memberCount = projectMemberService.count(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getProjectId, projectId)
                .eq(PrjProjectMember::getMemberStatus, "1")
                .eq(PrjProjectMember::getDelFlag, 0)
        );
        statistics.put("memberCount", memberCount);
        
        // 统计不同角色的成员数
        List<PrjProjectMember> members = projectMemberService.list(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getProjectId, projectId)
                .eq(PrjProjectMember::getMemberStatus, "1")
                .eq(PrjProjectMember::getDelFlag, 0)
        );
        
        long pmCount = members.stream().filter(m -> "PM".equals(m.getRoleType())).count();
        long devCount = members.stream().filter(m -> "DEV".equals(m.getRoleType())).count();
        long testCount = members.stream().filter(m -> "TEST".equals(m.getRoleType())).count();
        
        statistics.put("pmCount", pmCount);
        statistics.put("devCount", devCount);
        statistics.put("testCount", testCount);
        
        return statistics;
    }

    /**
     * 检查项目是否有成员
     */
    @Override
    public boolean checkProjectMembers(String projectId) {
        long count = projectMemberService.count(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getProjectId, projectId)
                .eq(PrjProjectMember::getMemberStatus, "1")
                .eq(PrjProjectMember::getDelFlag, 0)
        );
        return count > 0;
    }

    /**
     * 查询项目详情（含统计信息）
     */
    @Override
    public Map<String, Object> getProjectDetail(String projectId) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询项目基本信息
        PrjProject project = this.getById(projectId);
        if (project == null) {
            throw new JeecgBootException("项目不存在");
        }
        result.put("project", project);
        
        // 查询项目成员列表
        List<PrjProjectMember> members = projectMemberService.queryByProjectId(projectId);
        result.put("members", members);
        
        // 查询统计信息
        Map<String, Object> statistics = this.getProjectStatistics(projectId);
        result.put("statistics", statistics);
        
        return result;
    }

    /**
     * 验证状态变更是否合法
     */
    private boolean validateStatusChange(String currentStatus, String newStatus) {
        // 待立项(10) -> 进行中(20)、已取消(50)
        if ("10".equals(currentStatus)) {
            return "20".equals(newStatus) || "50".equals(newStatus);
        }
        // 进行中(20) -> 已暂停(30)、已结项(40)、已取消(50)
        if ("20".equals(currentStatus)) {
            return "30".equals(newStatus) || "40".equals(newStatus) || "50".equals(newStatus);
        }
        // 已暂停(30) -> 进行中(20)、已结项(40)、已取消(50)
        if ("30".equals(currentStatus)) {
            return "20".equals(newStatus) || "40".equals(newStatus) || "50".equals(newStatus);
        }
        // 已结项(40)、已取消(50) 不能再变更
        return false;
    }
}





