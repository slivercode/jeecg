package org.jeecg.modules.project.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.project.entity.VProjectMemberInfo;
import org.jeecg.modules.project.mapper.VProjectMemberInfoMapper;
import org.jeecg.modules.project.service.IVProjectMemberInfoService;
import org.springframework.stereotype.Service;

/**
 * 项目人员信息视图Service实现
 * 视图只提供查询功能
 */
@Service
public class VProjectMemberInfoServiceImpl extends ServiceImpl<VProjectMemberInfoMapper, VProjectMemberInfo>
        implements IVProjectMemberInfoService {

}





