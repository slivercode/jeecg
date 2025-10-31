package org.jeecg.modules.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.project.entity.PrjProjectMember;
import org.jeecg.modules.project.mapper.PrjProjectMemberMapper;
import org.jeecg.modules.project.service.IPrjProjectMemberService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 项目人员关系Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PrjProjectMemberServiceImpl extends ServiceImpl<PrjProjectMemberMapper, PrjProjectMember>
        implements IPrjProjectMemberService {

    /**
     * 批量添加项目成员
     */
    @Override
    public boolean batchAddMembers(List<PrjProjectMember> members) {
        if (members == null || members.isEmpty()) {
            throw new JeecgBootException("成员列表不能为空");
        }
        
        // 校验成员是否已存在
        for (PrjProjectMember member : members) {
            if (checkMemberExists(member.getProjectId(), member.getEmployeeId())) {
                throw new JeecgBootException("员工已在项目中，不能重复添加");
            }
            
            // 设置默认值
            if (member.getMemberStatus() == null) {
                member.setMemberStatus("1"); // 默认在项目中
            }
            if (member.getJoinDate() == null) {
                member.setJoinDate(new Date()); // 默认今天
            }
        }
        
        return this.saveBatch(members);
    }

    /**
     * 成员退出项目
     */
    @Override
    public boolean memberLeaveProject(String memberId) {
        PrjProjectMember member = this.getById(memberId);
        if (member == null) {
            throw new JeecgBootException("成员不存在");
        }
        
        member.setMemberStatus("0"); // 已退出
        member.setLeaveDate(new Date()); // 设置离开日期
        
        return this.updateById(member);
    }

    /**
     * 根据项目ID查询成员列表
     */
    @Override
    public List<PrjProjectMember> queryByProjectId(String projectId) {
        return this.list(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getProjectId, projectId)
                .eq(PrjProjectMember::getDelFlag, 0)
                .orderByAsc(PrjProjectMember::getJoinDate)
        );
    }

    /**
     * 检查员工是否已在项目中
     */
    @Override
    public boolean checkMemberExists(String projectId, String employeeId) {
        long count = this.count(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getProjectId, projectId)
                .eq(PrjProjectMember::getEmployeeId, employeeId)
                .eq(PrjProjectMember::getMemberStatus, "1")
                .eq(PrjProjectMember::getDelFlag, 0)
        );
        return count > 0;
    }

    /**
     * 查询员工参与的项目列表
     */
    @Override
    public List<PrjProjectMember> queryByEmployeeId(String employeeId) {
        return this.list(
            new LambdaQueryWrapper<PrjProjectMember>()
                .eq(PrjProjectMember::getEmployeeId, employeeId)
                .eq(PrjProjectMember::getDelFlag, 0)
                .orderByDesc(PrjProjectMember::getJoinDate)
        );
    }
}





