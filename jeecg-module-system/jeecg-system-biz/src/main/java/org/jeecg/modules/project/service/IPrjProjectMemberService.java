package org.jeecg.modules.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.project.entity.PrjProjectMember;

import java.util.List;

/**
 * 项目人员关系Service
 */
public interface IPrjProjectMemberService extends IService<PrjProjectMember> {

    /**
     * 批量添加项目成员
     *
     * @param members 成员列表
     * @return 是否成功
     */
    boolean batchAddMembers(List<PrjProjectMember> members);

    /**
     * 成员退出项目
     *
     * @param memberId 成员ID
     * @return 是否成功
     */
    boolean memberLeaveProject(String memberId);

    /**
     * 根据项目ID查询成员列表
     *
     * @param projectId 项目ID
     * @return 成员列表
     */
    List<PrjProjectMember> queryByProjectId(String projectId);

    /**
     * 检查员工是否已在项目中
     *
     * @param projectId 项目ID
     * @param employeeId 员工ID
     * @return 是否已在项目中
     */
    boolean checkMemberExists(String projectId, String employeeId);

    /**
     * 查询员工参与的项目列表
     *
     * @param employeeId 员工ID
     * @return 项目成员关系列表
     */
    List<PrjProjectMember> queryByEmployeeId(String employeeId);
}





