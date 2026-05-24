package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.event.CommentActivityEvent;

/**
 * 评论活动发布器。
 *
 * @author Jesse Zen
 */
public interface CommentActivityPublisher {

    /**
     * 发布评论活动。
     *
     * @param commentActivityEvent 活动事件
     */
    void publish(CommentActivityEvent commentActivityEvent);
}
