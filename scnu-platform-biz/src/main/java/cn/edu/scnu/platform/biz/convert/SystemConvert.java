package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.biz.model.dataobject.SystemInfoDO;
import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;
import org.springframework.stereotype.Component;

/**
 * 系统模型转换器。
 *
 * @author Jesse Zen
 */
@Component
public class SystemConvert {

    public HealthStatusVO toHealthStatusVO(SystemInfoDO systemInfoDO) {
        HealthStatusVO healthStatusVO = new HealthStatusVO();
        healthStatusVO.setStatus(systemInfoDO.getStatus());
        healthStatusVO.setMessage(systemInfoDO.getMessage());
        return healthStatusVO;
    }
}
