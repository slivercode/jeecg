package org.jeecg.modules.hrm.dept.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.hrm.dept.entity.HrmDept;

import java.util.List;

/**
 * 人事部门表Mapper
 */
@Mapper
public interface HrmDeptMapper extends BaseMapper<HrmDept> {

    /**
     * 查询部门树（根节点）
     * @return 部门列表
     */
    List<HrmDept> selectDeptTree();

    /**
     * 根据父部门ID查询子部门
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<HrmDept> selectByParentId(@Param("parentId") String parentId);

    /**
     * 检查部门下是否有子部门
     * @param deptId 部门ID
     * @return 子部门数量
     */
    int countChildrenByDeptId(@Param("deptId") String deptId);
}

