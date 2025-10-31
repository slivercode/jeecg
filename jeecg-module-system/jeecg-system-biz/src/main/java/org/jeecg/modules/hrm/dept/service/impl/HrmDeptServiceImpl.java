package org.jeecg.modules.hrm.dept.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.hrm.dept.entity.HrmDept;
import org.jeecg.modules.hrm.dept.mapper.HrmDeptMapper;
import org.jeecg.modules.hrm.dept.service.IHrmDeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 人事部门表Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class HrmDeptServiceImpl extends ServiceImpl<HrmDeptMapper, HrmDept>
        implements IHrmDeptService {

    /**
     * 查询部门树
     */
    @Override
    public List<HrmDept> queryDeptTree() {
        // 查询所有未删除的部门
        List<HrmDept> allDepts = this.baseMapper.selectDeptTree();
        
        // 构建树形结构
        return buildTree(allDepts, null);
    }

    /**
     * 保存部门
     */
    @Override
    public void saveDept(HrmDept dept) {
        // 设置默认值
        if (dept.getDelFlag() == null) {
            dept.setDelFlag(0);
        }
        if (StringUtils.isBlank(dept.getEnabled())) {
            dept.setEnabled("1");
        }
        
        // 保存部门
        this.save(dept);
    }

    /**
     * 更新部门
     */
    @Override
    public void updateDept(HrmDept dept) {
        // 更新部门
        this.updateById(dept);
    }

    /**
     * 删除部门（检查是否有子部门）
     */
    @Override
    public void deleteDeptWithCheck(String deptId) {
        // 检查是否有子部门
        int childrenCount = this.baseMapper.countChildrenByDeptId(deptId);
        if (childrenCount > 0) {
            throw new JeecgBootException("该部门下有子部门，不能删除！");
        }
        
        // 逻辑删除
        HrmDept dept = this.getById(deptId);
        if (dept != null) {
            dept.setDelFlag(1);
            this.updateById(dept);
        }
    }

    /**
     * 根据ID查询部门详情
     */
    @Override
    public HrmDept getDeptById(String deptId) {
        return this.getOne(
            new LambdaQueryWrapper<HrmDept>()
                .eq(HrmDept::getDeptId, deptId)
                .eq(HrmDept::getDelFlag, 0)
        );
    }

    /**
     * 构建部门树结构
     */
    @Override
    public List<HrmDept> buildTree(List<HrmDept> deptList, String parentId) {
        List<HrmDept> treeList = new ArrayList<>();
        
        if (deptList == null || deptList.isEmpty()) {
            return treeList;
        }
        
        // 过滤出当前层级的节点
        List<HrmDept> currentLevelNodes = deptList.stream()
            .filter(dept -> {
                if (parentId == null || "".equals(parentId)) {
                    return StringUtils.isBlank(dept.getParentId());
                } else {
                    return parentId.equals(dept.getParentId());
                }
            })
            .collect(Collectors.toList());
        
        // 递归构建子树
        for (HrmDept dept : currentLevelNodes) {
            List<HrmDept> children = buildTree(deptList, dept.getDeptId());
            if (!children.isEmpty()) {
                dept.setChildren(children);
                dept.setHasChildren(true);
            } else {
                dept.setHasChildren(false);
            }
            treeList.add(dept);
        }
        
        return treeList;
    }
}

