INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004099', '项目展示导师', '13800004099', 'teacher',
       '$2a$10$1lLfxQx9uQCKKBwiy8VISOsuaAm5xjpF1LNIj7X5VMIr.ZCz/fRUW',
       '/api/default-avatar?seed=2026004099&name=项目展示导师',
       0, 0, 'active', '2026-07-10 09:00:00', '2026-07-10 09:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004099'
);

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '新学期选课避坑清单',
       '整理了通识课容量、作业强度和课程节奏，准备选课的同学可以补充自己踩过的坑。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, TRUE, 'active', 0, '2026-07-14 09:20:00', '2026-07-14 09:20:00'
FROM user_account u
WHERE u.student_id = '2026004005'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '新学期选课避坑清单');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '暑期志愿服务招募还有名额',
       '本周末去社区做儿童阅读陪伴，目前还缺四位同学。交通和保险已统一安排，想参加的可以在评论区留下空闲时间。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-14 15:40:00', '2026-07-14 15:40:00'
FROM user_account u
WHERE u.student_id = '2026004002'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '暑期志愿服务招募还有名额');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '校赛答辩前一分钟演练',
       '周三晚上在学院楼做一次三分钟路演模拟，主要练开场和评委追问。已经报名的项目组也欢迎旁听。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-15 10:10:00', '2026-07-15 10:10:00'
FROM user_account u
WHERE u.student_id = '2026004006'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '校赛答辩前一分钟演练');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '大学城校区晚跑搭子',
       '最近天气凉快，计划每晚八点从生活区跑到操场，配速六分左右。欢迎一起打卡，不卷速度。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-15 20:05:00', '2026-07-15 20:05:00'
FROM user_account u
WHERE u.student_id = '2026004007'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '大学城校区晚跑搭子');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT 'Java Web 项目部署踩坑记录',
       '整理了 Docker、反向代理、环境变量和上传目录最常见的几个问题，后面会把排查顺序补成 checklist。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, TRUE, 'active', 0, '2026-07-16 09:35:00', '2026-07-16 09:35:00'
FROM user_account u
WHERE u.student_id = '2026004001'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = 'Java Web 项目部署踩坑记录');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '校园歌手大赛伴奏互助',
       '下周初赛前想找会剪伴奏和和声的同学互相帮忙，我可以交换海报排版和现场录音经验。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-16 17:20:00', '2026-07-16 17:20:00'
FROM user_account u
WHERE u.student_id = '2026004004'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '校园歌手大赛伴奏互助');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '创新创业训练计划选题交流',
       '想做校园服务方向的项目，正在收集真实痛点。已经做过大创的同学可以聊聊立项时最容易忽略的部分。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-17 11:05:00', '2026-07-17 11:05:00'
FROM user_account u
WHERE u.student_id = '2026004003'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '创新创业训练计划选题交流');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '图书馆座位预约小技巧',
       '整理了预约系统放位时间和期末周常见问题，想知道大家都喜欢在哪个楼层自习。',
       'qa', u.id, u.name, u.avatar,
       TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-17 14:50:00', '2026-07-17 14:50:00'
FROM user_account u
WHERE u.student_id = '2026004008'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '图书馆座位预约小技巧');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '四六级晨读小组最后招募',
       '每天早上七点半在石牌校区图书馆门口集合，二十分钟背词加二十分钟跟读，坚持到考试前。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-18 08:10:00', '2026-07-18 08:10:00'
FROM user_account u
WHERE u.student_id = '2026004002'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '四六级晨读小组最后招募');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '开源社新生远程预热活动',
       '暑假先做两次线上分享，主题是 Git 协作和项目 README。零基础可以来听，现场会留答疑时间。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       TRUE, FALSE, 'active', 0, '2026-07-18 13:30:00', '2026-07-18 13:30:00'
FROM user_account u
WHERE u.student_id = '2026004008'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '开源社新生远程预热活动');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '通识课容量变化快，建议大家先把备选课也收藏好。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-14 10:05:00', '2026-07-14 10:05:00'
FROM post p JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '新学期选课避坑清单'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '通识课容量变化快，建议大家先把备选课也收藏好。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '可以补一份公共选修的作业量参考吗？',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-14 11:20:00', '2026-07-14 11:20:00'
FROM post p JOIN user_account u ON u.student_id = '2026004007'
WHERE p.title = '新学期选课避坑清单'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '可以补一份公共选修的作业量参考吗？');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我周六上午有空，第一次参加需要准备什么吗？',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-14 16:10:00', '2026-07-14 16:10:00'
FROM post p JOIN user_account u ON u.student_id = '2026004004'
WHERE p.title = '暑期志愿服务招募还有名额'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我周六上午有空，第一次参加需要准备什么吗？');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '报名表已经填了，期待一起去。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-14 18:35:00', '2026-07-14 18:35:00'
FROM post p JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '暑期志愿服务招募还有名额'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '报名表已经填了，期待一起去。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我们组想重点练评委追问，可以报名吗？',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-15 10:40:00', '2026-07-15 10:40:00'
FROM post p JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '校赛答辩前一分钟演练'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我们组想重点练评委追问，可以报名吗？');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '已经给项目负责人留了位置，带上你们的 PPT 就行。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-15 11:05:00', '2026-07-15 11:05:00'
FROM post p JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '校赛答辩前一分钟演练'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '已经给项目负责人留了位置，带上你们的 PPT 就行。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我也在大学城，七点五十到操场门口可以吗？',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-15 20:16:00', '2026-07-15 20:16:00'
FROM post p JOIN user_account u ON u.student_id = '2026004003'
WHERE p.title = '大学城校区晚跑搭子'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我也在大学城，七点五十到操场门口可以吗？');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '可以，我会带一个荧光臂带，方便认人。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-15 20:22:00', '2026-07-15 20:22:00'
FROM post p JOIN user_account u ON u.student_id = '2026004007'
WHERE p.title = '大学城校区晚跑搭子'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '可以，我会带一个荧光臂带，方便认人。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '上传目录和反向代理路径确实最容易漏，等 checklist。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-16 10:00:00', '2026-07-16 10:00:00'
FROM post p JOIN user_account u ON u.student_id = '2026004008'
WHERE p.title = 'Java Web 项目部署踩坑记录'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '上传目录和反向代理路径确实最容易漏，等 checklist。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我遇到过容器内时区不一致，日志排查特别难受。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-16 10:18:00', '2026-07-16 10:18:00'
FROM post p JOIN user_account u ON u.student_id = '2026004002'
WHERE p.title = 'Java Web 项目部署踩坑记录'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我遇到过容器内时区不一致，日志排查特别难受。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '会剪一点，晚上可以先看你的原始音轨。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-16 18:04:00', '2026-07-16 18:04:00'
FROM post p JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '校园歌手大赛伴奏互助'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '会剪一点，晚上可以先看你的原始音轨。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我更关心经费预算怎么写，能一起交流吗？',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-17 11:32:00', '2026-07-17 11:32:00'
FROM post p JOIN user_account u ON u.student_id = '2026004004'
WHERE p.title = '创新创业训练计划选题交流'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我更关心经费预算怎么写，能一起交流吗？');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '建议从真实用户访谈开始，立项书会更有说服力。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-17 12:06:00', '2026-07-17 12:06:00'
FROM post p JOIN user_account u ON u.student_id = '2026004005'
WHERE p.title = '创新创业训练计划选题交流'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '建议从真实用户访谈开始，立项书会更有说服力。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '四楼靠窗下午光线很好，就是需要早点约。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-17 15:10:00', '2026-07-17 15:10:00'
FROM post p JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '图书馆座位预约小技巧'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '四楼靠窗下午光线很好，就是需要早点约。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我想参加，周一到周五都能坚持。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-18 08:25:00', '2026-07-18 08:25:00'
FROM post p JOIN user_account u ON u.student_id = '2026004003'
WHERE p.title = '四六级晨读小组最后招募'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '我想参加，周一到周五都能坚持。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '报名通道在哪里？我想先听 Git 协作这一场。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-18 13:55:00', '2026-07-18 13:55:00'
FROM post p JOIN user_account u ON u.student_id = '2026004007'
WHERE p.title = '开源社新生远程预热活动'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '报名通道在哪里？我想先听 Git 协作这一场。');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name, anonymous_avatar,
    status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '稍后把会议链接放到帖子里，欢迎带问题来。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-18 14:10:00', '2026-07-18 14:10:00'
FROM post p JOIN user_account u ON u.student_id = '2026004008'
WHERE p.title = '开源社新生远程预热活动'
  AND NOT EXISTS (SELECT 1 FROM post_comment WHERE content = '稍后把会议链接放到帖子里，欢迎带问题来。');

UPDATE post p
SET comment_count = (
    SELECT COUNT(*) FROM post_comment c WHERE c.post_id = p.id AND c.status = 'active'
), update_time = GREATEST(p.update_time, '2026-07-18 14:10:00')
WHERE p.title IN (
    '新学期选课避坑清单', '暑期志愿服务招募还有名额', '校赛答辩前一分钟演练',
    '大学城校区晚跑搭子', 'Java Web 项目部署踩坑记录', '校园歌手大赛伴奏互助',
    '创新创业训练计划选题交流', '图书馆座位预约小技巧', '四六级晨读小组最后招募',
    '开源社新生远程预热活动'
);
