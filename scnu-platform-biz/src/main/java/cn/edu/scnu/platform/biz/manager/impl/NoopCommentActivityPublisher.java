package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.manager.CommentActivityPublisher;
import cn.edu.scnu.platform.biz.model.event.CommentActivityEvent;
import org.springframework.stereotype.Component;

/**
 * 空实现评论活动发布器。
 *
 * @author Jesse Zen
 */
@Component
public class NoopCommentActivityPublisher implements CommentActivityPublisher {

    @Override
    public void publish(CommentActivityEvent commentActivityEvent) {
        // Phase D-1 仅保留通知扩展点。
    }
}
