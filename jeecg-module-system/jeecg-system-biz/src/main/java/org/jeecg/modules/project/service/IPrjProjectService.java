package org.jeecg.modules.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.project.entity.PrjProject;

import java.util.Map;

/**
 * 项目基本信息Service
 */
public interface IPrjProjectService extends IService<PrjProject> {

    /**
     * 变更项目状态
     *
     * @param projectId 项目ID
     * @param newStatus 新状态
     * @return 是否成功
     */
    boolean changeProjectStatus(String projectId, String newStatus);

    /**
     * 获取项目统计信息
     *
     * @param projectId 项目ID
     * @return 统计信息
     */
    Map<String, Object> getProjectStatistics(String projectId);

    /**
     * 检查项目是否有成员
     *
     * @param projectId 项目ID
     * @return 是否有成员
     */
    boolean checkProjectMembers(String projectId);

    /**
     * 查询项目详情（含统计信息）
     *
     * @param projectId 项目ID
     * @return 项目详情
     */
    Map<String, Object> getProjectDetail(String projectId);
}





