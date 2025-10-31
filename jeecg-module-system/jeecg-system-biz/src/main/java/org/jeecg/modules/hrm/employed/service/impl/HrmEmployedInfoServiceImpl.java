package org.jeecg.modules.hrm.employed.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.hrm.employed.entity.HrmEmployedInfo;
import org.jeecg.modules.hrm.employed.mapper.HrmEmployedInfoMapper;
import org.jeecg.modules.hrm.employed.service.IHrmEmployedInfoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 人员受雇信息Service实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class HrmEmployedInfoServiceImpl extends ServiceImpl<HrmEmployedInfoMapper, HrmEmployedInfo>
        implements IHrmEmployedInfoService {

}



