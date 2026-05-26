package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.biz.model.dataobject.UserNotificationDO;
import cn.edu.scnu.platform.biz.model.vo.NotificationVO;
import cn.edu.scnu.platform.common.constant.NotificationConstants;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * 通知模型转换器。
 *
 * @author Jesse Zen
 */
@Component
public class NotificationConvert {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(NotificationConstants.DATETIME_PATTERN);

    public NotificationVO toNotificationVO(UserNotificationDO userNotificationDO) {
        if (userNotificationDO == null) {
            return null;
        }
        NotificationVO notificationVO = new NotificationVO();
        notificationVO.setId(userNotificationDO.getId() == null ? null : String.valueOf(userNotificationDO.getId()));
        notificationVO.setType(userNotificationDO.getType());
        notificationVO.setTitle(userNotificationDO.getTitle());
        notificationVO.setContent(userNotificationDO.getContent());
        notificationVO.setPostId(userNotificationDO.getPostId() == null
                ? null
                : String.valueOf(userNotificationDO.getPostId()));
        notificationVO.setIsRead(userNotificationDO.getRead());
        notificationVO.setCreateTime(userNotificationDO.getCreateTime() == null
                ? null
                : userNotificationDO.getCreateTime().format(DATE_TIME_FORMATTER));
        return notificationVO;
    }
}
