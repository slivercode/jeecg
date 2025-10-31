package org.jeecg.modules.hrm.dept.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.dept.entity.HrmDept;

import java.util.List;

/**
 * 人事部门表Service
 */
public interface IHrmDeptService extends IService<HrmDept> {

    /**
     * 查询部门树
     * @return 部门树列表
     */
    List<HrmDept> queryDeptTree();

    /**
     * 保存部门
     * @param dept 部门信息
     */
    void saveDept(HrmDept dept);

    /**
     * 更新部门
     * @param dept 部门信息
     */
    void updateDept(HrmDept dept);

    /**
     * 删除部门（检查是否有子部门）
     * @param deptId 部门ID
     */
    void deleteDeptWithCheck(String deptId);

    /**
     * 根据ID查询部门详情
     * @param deptId 部门ID
     * @return 部门信息
     */
    HrmDept getDeptById(String deptId);

    /**
     * 构建部门树结构
     * @param deptList 部门列表
     * @param parentId 父部门ID
     * @return 树形结构列表
     */
    List<HrmDept> buildTree(List<HrmDept> deptList, String parentId);
}

