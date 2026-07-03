INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004001', '李凯', '13800004001', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004001&name=李凯',
       0, 0, 'active', '2026-06-20 09:00:00', '2026-06-20 09:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004001'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004002', '陈雨欣', '13800004002', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004002&name=陈雨欣',
       0, 0, 'active', '2026-06-20 09:05:00', '2026-06-20 09:05:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004002'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004003', '王志远', '13800004003', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004003&name=王志远',
       0, 0, 'active', '2026-06-20 09:10:00', '2026-06-20 09:10:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004003'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004004', '刘思涵', '13800004004', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004004&name=刘思涵',
       0, 0, 'active', '2026-06-20 09:15:00', '2026-06-20 09:15:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004004'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004005', '林老师', '13800004005', 'teacher',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004005&name=林老师',
       0, 0, 'active', '2026-06-20 09:20:00', '2026-06-20 09:20:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004005'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004006', '黄学长', '13800004006', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004006&name=黄学长',
       0, 0, 'active', '2026-06-20 09:25:00', '2026-06-20 09:25:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004006'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004007', '周可欣', '13800004007', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004007&name=周可欣',
       0, 0, 'active', '2026-06-20 09:30:00', '2026-06-20 09:30:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004007'
);

INSERT INTO user_account (
    student_id, name, phone, identity, password_hash, avatar,
    post_count, comment_count, status, create_time, update_time
)
SELECT '2026004008', '张启航', '13800004008', 'student',
       '$2a$10$aeZQBTNWFsHvGvEKDlaoR.Bdtch2LEiaWZkhriyxxDxY2GaWRvS/.',
       '/api/default-avatar?seed=2026004008&name=张启航',
       0, 0, 'active', '2026-06-20 09:35:00', '2026-06-20 09:35:00'
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE student_id = '2026004008'
);

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '2026 数模国赛备赛资料整理',
       '把我和林老师整理的历年优秀论文、Matlab 模板、选题拆解框架放在一个帖子里，后面持续更新。想冲校赛和国赛的同学可以直接在这里接龙补充资料。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       TRUE, TRUE, 'active', 0, '2026-06-28 09:30:00', '2026-06-28 09:30:00'
FROM user_account u
WHERE u.student_id = '2026004005'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '2026 数模国赛备赛资料整理');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '蓝桥杯省赛组队招募与真题复盘',
       '想找两位偏算法和 Java 的同学一起刷题，计划每周两次线下复盘，已有近三年真题标注版。感兴趣的话可以评论一下自己的方向和空余时间。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       TRUE, FALSE, 'active', 0, '2026-06-29 11:10:00', '2026-06-29 11:10:00'
FROM user_account u
WHERE u.student_id = '2026004006'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '蓝桥杯省赛组队招募与真题复盘');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '挑战杯项目路演经验分享',
       '上周院赛路演刚结束，我把答辩结构、评委高频追问、PPT 节奏点整理了一份。后面准备开个线上共享会，需要的同学可以先留言问题。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, TRUE, 'active', 0, '2026-06-30 13:20:00', '2026-06-30 13:20:00'
FROM user_account u
WHERE u.student_id = '2026004002'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '挑战杯项目路演经验分享');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '华师 ACM 每周训练签到帖',
       '本帖用于记录这周训练题完成情况，也欢迎把卡住的题面和思路贴出来。周五晚上一起复盘，顺手统计大家的参与进度。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-01 09:00:00', '2026-07-01 09:00:00'
FROM user_account u
WHERE u.student_id = '2026004008'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '华师 ACM 每周训练签到帖');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '教创赛 PPT 模板互助',
       '我们组把教育创新赛路演模板做了三个版本，想听听大家更喜欢哪种信息排布，也欢迎互换海报和摘要模板。',
       'competition', u.id, u.name, u.avatar,
       TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-01 14:30:00', '2026-07-01 14:30:00'
FROM user_account u
WHERE u.student_id = '2026004004'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '教创赛 PPT 模板互助');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '暑期科研营申请 timeline 汇总',
       '收集了几所常见高校科研营的报名节点、材料模板和老师回信节奏，后续会继续补充。也欢迎已经拿到 offer 的同学分享经验。',
       'competition', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-02 08:20:00', '2026-07-02 08:20:00'
FROM user_account u
WHERE u.student_id = '2026004001'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '暑期科研营申请 timeline 汇总');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '高等数学下册期末冲刺题单',
       '把最近三年常考的积分、级数、曲线曲面积分题型整理出来了，里面附了错题优先级。建议这周先刷 A 组，再做 B 组查漏补缺。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       TRUE, TRUE, 'active', 0, '2026-06-29 20:30:00', '2026-06-29 20:30:00'
FROM user_account u
WHERE u.student_id = '2026004005'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '高等数学下册期末冲刺题单');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '概率论条件分布这题怎么做',
       '题目里给了联合密度函数，但我在求条件分布的时候总是把归一化常数算错。有没有同学能顺手讲一下解题路径？',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-06-30 10:45:00', '2026-06-30 10:45:00'
FROM user_account u
WHERE u.student_id = '2026004007'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '概率论条件分布这题怎么做');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '线性代数特征值速记方法',
       '准备整理一个适合考前两天看的速记版，重点放在相似对角化、二次型和特征值判断题。大家有高频踩坑点也可以留言补充。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, TRUE, 'active', 0, '2026-07-01 08:50:00', '2026-07-01 08:50:00'
FROM user_account u
WHERE u.student_id = '2026004006'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '线性代数特征值速记方法');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT 'Python 数据分析作业答疑贴',
       '老师要求做描述统计和可视化，我在 pandas 分组统计和图表注释这里有点卡。大家可以把报错或截图文字贴出来，一起排雷。',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-01 16:15:00', '2026-07-01 16:15:00'
FROM user_account u
WHERE u.student_id = '2026004001'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = 'Python 数据分析作业答疑贴');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '英语演讲课程评分标准求解读',
       '老师给了 rubric，但 delivery 和 content 那两项界限我有点分不清。有没有上过这门课的同学能讲讲高分 presentation 的共同点？',
       'qa', u.id, u.name, u.avatar,
       TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-02 09:40:00', '2026-07-02 09:40:00'
FROM user_account u
WHERE u.student_id = '2026004003'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '英语演讲课程评分标准求解读');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '教育心理学案例分析求思路',
       '案例题总是写成理论堆砌，想知道老师更看重概念解释还是落地建议。有没有学长学姐分享一份高分答案框架？',
       'qa', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-02 20:10:00', '2026-07-02 20:10:00'
FROM user_account u
WHERE u.student_id = '2026004004'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '教育心理学案例分析求思路');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '周末羽毛球搭子集合',
       '周六下午想在西区体育馆凑一场双打，目前缺两个人，水平大概娱乐偏进阶。想来的同学留言时间和拍子情况就行。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-06-29 18:20:00', '2026-06-29 18:20:00'
FROM user_account u
WHERE u.student_id = '2026004002'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '周末羽毛球搭子集合');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '石牌校区自习搭子互助帖',
       '期末周想找稳定的自习搭子，目标是上午图书馆、下午教学楼，互相监督打卡。欢迎不同学院的同学一起拼桌。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       TRUE, FALSE, 'active', 0, '2026-06-30 21:05:00', '2026-06-30 21:05:00'
FROM user_account u
WHERE u.student_id = '2026004001'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '石牌校区自习搭子互助帖');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '摄影社外拍报名',
       '这周计划去大学城拍傍晚人像和建筑光影，器材不做要求，手机也欢迎。第一次来的人可以直接在评论区留下微信后四位。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-01 12:30:00', '2026-07-01 12:30:00'
FROM user_account u
WHERE u.student_id = '2026004007'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '摄影社外拍报名');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '毕业照拍摄机位推荐',
       '最近大家都在约毕业照，我先开个帖子汇总比较出片的机位、时间段和避开人流的办法。也欢迎补充适合晚霞的点位。',
       'social', u.id, u.name, u.avatar,
       FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, FALSE, 'active', 0, '2026-07-02 15:00:00', '2026-07-02 15:00:00'
FROM user_account u
WHERE u.student_id = '2026004008'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '毕业照拍摄机位推荐');

INSERT INTO post (
    title, content, category, author_id, author_name, author_avatar,
    anonymous, anonymous_name, anonymous_avatar, is_top, is_essence,
    status, comment_count, create_time, update_time
)
SELECT '交换生经验茶话会报名',
       '下周想办一个小型茶话会，邀请去过港澳台和欧洲交换的同学聊申请、课程和住宿。人数控制在 20 人以内，欢迎先占位。',
       'social', u.id, u.name, u.avatar,
       TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       FALSE, TRUE, 'active', 0, '2026-07-03 09:10:00', '2026-07-03 09:10:00'
FROM user_account u
WHERE u.student_id = '2026004004'
  AND NOT EXISTS (SELECT 1 FROM post WHERE title = '交换生经验茶话会报名');

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '谢谢老师整理，我补一个去年国赛美赛混合建模的经验帖链接，感觉很适合新手入门。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-28 10:00:00', '2026-06-28 10:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '2026 数模国赛备赛资料整理'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '谢谢老师整理，我补一个去年国赛美赛混合建模的经验帖链接，感觉很适合新手入门。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id,
       c.id,
       reply_user.id,
       reply_user.name,
       '很好，后面我再补一份选题排雷表，大家优先看建模假设和敏感性分析那部分。',
       author.id, author.name, author.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-28 10:20:00', '2026-06-28 10:20:00'
FROM post p
JOIN post_comment c ON c.post_id = p.id
JOIN user_account reply_user ON reply_user.student_id = '2026004001'
JOIN user_account author ON author.student_id = '2026004005'
WHERE p.title = '2026 数模国赛备赛资料整理'
  AND c.content = '谢谢老师整理，我补一个去年国赛美赛混合建模的经验帖链接，感觉很适合新手入门。'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '很好，后面我再补一份选题排雷表，大家优先看建模假设和敏感性分析那部分。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我这边有一个 LaTeX 论文模板，如果有人需要我可以单独发一版不带学校 logo 的通用版。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-28 11:00:00', '2026-06-28 11:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004002'
WHERE p.title = '2026 数模国赛备赛资料整理'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我这边有一个 LaTeX 论文模板，如果有人需要我可以单独发一版不带学校 logo 的通用版。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '算法方向可以，每周二和周四晚上我都能来，最近在刷省赛真题和动态规划专题。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-29 11:40:00', '2026-06-29 11:40:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004008'
WHERE p.title = '蓝桥杯省赛组队招募与真题复盘'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '算法方向可以，每周二和周四晚上我都能来，最近在刷省赛真题和动态规划专题。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id,
       c.id,
       reply_user.id,
       reply_user.name,
       '我偏 Java 和前端都能补位，如果时间合适可以一起把组队资料整理起来。',
       author.id, author.name, author.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-29 12:05:00', '2026-06-29 12:05:00'
FROM post p
JOIN post_comment c ON c.post_id = p.id
JOIN user_account reply_user ON reply_user.student_id = '2026004008'
JOIN user_account author ON author.student_id = '2026004007'
WHERE p.title = '蓝桥杯省赛组队招募与真题复盘'
  AND c.content = '算法方向可以，每周二和周四晚上我都能来，最近在刷省赛真题和动态规划专题。'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我偏 Java 和前端都能补位，如果时间合适可以一起把组队资料整理起来。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '答辩环节里评委最爱追问项目落地和可持续性，你可以重点讲一下团队如何分工和验证成效。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-30 14:10:00', '2026-06-30 14:10:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '挑战杯项目路演经验分享'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '答辩环节里评委最爱追问项目落地和可持续性，你可以重点讲一下团队如何分工和验证成效。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '今天先签到，晚上会把两道树形 DP 的思路发出来，顺便记录一下本周状态。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-01 09:20:00', '2026-07-01 09:20:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '华师 ACM 每周训练签到帖'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '今天先签到，晚上会把两道树形 DP 的思路发出来，顺便记录一下本周状态。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '匿名补充一下，教创赛答辩里案例真实度非常重要，最好每个教学环节都能落到学生反馈和量化结果。',
       u.id, u.name, u.avatar, TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-01 15:10:00', '2026-07-01 15:10:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004003'
WHERE p.title = '教创赛 PPT 模板互助'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '匿名补充一下，教创赛答辩里案例真实度非常重要，最好每个教学环节都能落到学生反馈和量化结果。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '港中文和中大暑研的时间线我可以补，去年大概是三月初开放，四月中旬开始面试。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-02 09:00:00', '2026-07-02 09:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004007'
WHERE p.title = '暑期科研营申请 timeline 汇总'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '港中文和中大暑研的时间线我可以补，去年大概是三月初开放，四月中旬开始面试。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, 'A 组里的级数和二重积分我已经刷完了，感觉你这个顺序很适合最后两周冲刺。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-29 21:00:00', '2026-06-29 21:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004002'
WHERE p.title = '高等数学下册期末冲刺题单'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = 'A 组里的级数和二重积分我已经刷完了，感觉你这个顺序很适合最后两周冲刺。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '这题我也常在积分上下限这里出错，感觉关键是先把事件范围画成图。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-30 11:00:00', '2026-06-30 11:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '概率论条件分布这题怎么做'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '这题我也常在积分上下限这里出错，感觉关键是先把事件范围画成图。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id,
       c.id,
       reply_user.id,
       reply_user.name,
       '可以先把边缘密度算出来，再写条件密度的分子分母，最后检查定义域是不是跟题目给的一致。',
       author.id, author.name, author.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-30 11:20:00', '2026-06-30 11:20:00'
FROM post p
JOIN post_comment c ON c.post_id = p.id
JOIN user_account reply_user ON reply_user.student_id = '2026004001'
JOIN user_account author ON author.student_id = '2026004005'
WHERE p.title = '概率论条件分布这题怎么做'
  AND c.content = '这题我也常在积分上下限这里出错，感觉关键是先把事件范围画成图。'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '可以先把边缘密度算出来，再写条件密度的分子分母，最后检查定义域是不是跟题目给的一致。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '特征值题最怕临场慌，我建议把“迹等于特征值和、行列式等于积”这两个入口先背熟。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-01 09:30:00', '2026-07-01 09:30:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004004'
WHERE p.title = '线性代数特征值速记方法'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '特征值题最怕临场慌，我建议把“迹等于特征值和、行列式等于积”这两个入口先背熟。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '如果是 pandas 分组统计，先看 groupby 后面是不是忘记 reset_index 了，这个坑出现频率特别高。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-01 17:00:00', '2026-07-01 17:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004002'
WHERE p.title = 'Python 数据分析作业答疑贴'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '如果是 pandas 分组统计，先看 groupby 后面是不是忘记 reset_index 了，这个坑出现频率特别高。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '拿高分的一般都是 opening 够清楚，而且 body 三段结构很稳，语速别太快比词汇炫技更重要。',
       u.id, u.name, u.avatar, TRUE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-02 10:15:00', '2026-07-02 10:15:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '英语演讲课程评分标准求解读'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '拿高分的一般都是 opening 够清楚，而且 body 三段结构很稳，语速别太快比词汇炫技更重要。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '如果老师看重案例分析，最好每一段都按“现象-理论-建议”来写，评分会更直观。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-02 20:40:00', '2026-07-02 20:40:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004005'
WHERE p.title = '教育心理学案例分析求思路'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '如果老师看重案例分析，最好每一段都按“现象-理论-建议”来写，评分会更直观。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我周六下午两点后都可以，双打没问题，如果有人缺拍子我这里还能带一支备用的。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-29 19:00:00', '2026-06-29 19:00:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004001'
WHERE p.title = '周末羽毛球搭子集合'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我周六下午两点后都可以，双打没问题，如果有人缺拍子我这里还能带一支备用的。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我一般在图书馆四楼和理科楼之间切换，想找一个能互相提醒别刷手机的搭子。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-30 21:40:00', '2026-06-30 21:40:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004006'
WHERE p.title = '石牌校区自习搭子互助帖'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我一般在图书馆四楼和理科楼之间切换，想找一个能互相提醒别刷手机的搭子。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id,
       c.id,
       reply_user.id,
       reply_user.name,
       '我也在准备期末，上午可以一起在图书馆，下午转教九的话也没问题。',
       author.id, author.name, author.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-06-30 22:10:00', '2026-06-30 22:10:00'
FROM post p
JOIN post_comment c ON c.post_id = p.id
JOIN user_account reply_user ON reply_user.student_id = '2026004006'
JOIN user_account author ON author.student_id = '2026004001'
WHERE p.title = '石牌校区自习搭子互助帖'
  AND c.content = '我一般在图书馆四楼和理科楼之间切换，想找一个能互相提醒别刷手机的搭子。'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我也在准备期末，上午可以一起在图书馆，下午转教九的话也没问题。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我第一次参加外拍，只有手机和一个补光灯，可以吗？主要想学构图和后期思路。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-01 13:05:00', '2026-07-01 13:05:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004003'
WHERE p.title = '摄影社外拍报名'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我第一次参加外拍，只有手机和一个补光灯，可以吗？主要想学构图和后期思路。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '文学院门口那条树荫路下午四点半的光很稳，拍学士服很出片，记得避开下课高峰。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-02 15:40:00', '2026-07-02 15:40:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004005'
WHERE p.title = '毕业照拍摄机位推荐'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '文学院门口那条树荫路下午四点半的光很稳，拍学士服很出片，记得避开下课高峰。'
  );

INSERT INTO post_comment (
    post_id, parent_id, reply_to_user_id, reply_to_name, content,
    author_id, author_name, author_avatar, anonymous, anonymous_name,
    anonymous_avatar, status, create_time, update_time
)
SELECT p.id, 0, NULL, NULL, '我可以分享港校交换的课程选择和住宿踩坑，尤其是预算控制这部分很多人一开始没概念。',
       u.id, u.name, u.avatar, FALSE, '匿名用户', '/api/default-avatar?seed=anonymous&name=匿',
       'active', '2026-07-03 09:50:00', '2026-07-03 09:50:00'
FROM post p
JOIN user_account u ON u.student_id = '2026004002'
WHERE p.title = '交换生经验茶话会报名'
  AND NOT EXISTS (
      SELECT 1 FROM post_comment
      WHERE post_id = p.id AND content = '我可以分享港校交换的课程选择和住宿踩坑，尤其是预算控制这部分很多人一开始没概念。'
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '陈雨欣 评论了你的帖子',
       p.id, FALSE, '2026-07-03 10:00:00', '2026-07-03 10:00:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004002'
JOIN post p ON p.title = '石牌校区自习搭子互助帖'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '陈雨欣 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'reply', '回复通知', '林老师 回复了你的评论',
       p.id, FALSE, '2026-07-03 09:40:00', '2026-07-03 09:40:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004005'
JOIN post p ON p.title = '2026 数模国赛备赛资料整理'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '回复通知'
        AND content = '林老师 回复了你的评论'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '周可欣 评论了你的帖子',
       p.id, FALSE, '2026-07-03 09:10:00', '2026-07-03 09:10:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004007'
JOIN post p ON p.title = '暑期科研营申请 timeline 汇总'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '周可欣 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'reply', '回复通知', '林老师 回复了你的评论',
       p.id, FALSE, '2026-07-03 08:50:00', '2026-07-03 08:50:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004005'
JOIN post p ON p.title = '概率论条件分布这题怎么做'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '回复通知'
        AND content = '林老师 回复了你的评论'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '黄学长 评论了你的帖子',
       p.id, TRUE, '2026-07-02 22:15:00', '2026-07-02 22:15:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004006'
JOIN post p ON p.title = '石牌校区自习搭子互助帖'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '黄学长 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '黄学长 评论了你的帖子',
       p.id, TRUE, '2026-07-02 21:20:00', '2026-07-02 21:20:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004006'
JOIN post p ON p.title = '华师 ACM 每周训练签到帖'
WHERE recipient.student_id = '2026004008'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '黄学长 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'reply', '回复通知', '周可欣 回复了你的评论',
       p.id, FALSE, '2026-07-02 20:10:00', '2026-07-02 20:10:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004007'
JOIN post p ON p.title = '蓝桥杯省赛组队招募与真题复盘'
WHERE recipient.student_id = '2026004008'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '回复通知'
        AND content = '周可欣 回复了你的评论'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '李凯 评论了你的帖子',
       p.id, FALSE, '2026-07-02 18:30:00', '2026-07-02 18:30:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004001'
JOIN post p ON p.title = '挑战杯项目路演经验分享'
WHERE recipient.student_id = '2026004002'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '李凯 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '王志远 评论了你的帖子',
       p.id, FALSE, '2026-07-02 17:10:00', '2026-07-02 17:10:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004003'
JOIN post p ON p.title = '摄影社外拍报名'
WHERE recipient.student_id = '2026004007'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '王志远 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '李凯 评论了你的帖子',
       p.id, TRUE, '2026-07-02 15:30:00', '2026-07-02 15:30:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004001'
JOIN post p ON p.title = '周末羽毛球搭子集合'
WHERE recipient.student_id = '2026004002'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '李凯 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, NULL, 'system', '系统通知', '欢迎使用华师校园交流互助平台展示环境，当前数据为演示内容。',
       NULL, FALSE, '2026-07-02 12:00:00', '2026-07-02 12:00:00'
FROM user_account recipient
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '系统通知'
        AND content = '欢迎使用华师校园交流互助平台展示环境，当前数据为演示内容。'
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, NULL, 'system', '系统通知', '老师演示建议账号：2026004001 / 123456。',
       NULL, FALSE, '2026-07-02 11:50:00', '2026-07-02 11:50:00'
FROM user_account recipient
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '系统通知'
        AND content = '老师演示建议账号：2026004001 / 123456。'
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '林老师 评论了你的帖子',
       p.id, FALSE, '2026-07-02 11:20:00', '2026-07-02 11:20:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004005'
JOIN post p ON p.title = 'Python 数据分析作业答疑贴'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '林老师 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'reply', '回复通知', '黄学长 回复了你的评论',
       p.id, FALSE, '2026-07-02 10:50:00', '2026-07-02 10:50:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004006'
JOIN post p ON p.title = '石牌校区自习搭子互助帖'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '回复通知'
        AND content = '黄学长 回复了你的评论'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, actor.id, 'comment', '评论通知', '王志远 评论了你的帖子',
       p.id, TRUE, '2026-07-02 10:10:00', '2026-07-02 10:10:00'
FROM user_account recipient
JOIN user_account actor ON actor.student_id = '2026004003'
JOIN post p ON p.title = '暑期科研营申请 timeline 汇总'
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '评论通知'
        AND content = '王志远 评论了你的帖子'
        AND post_id = p.id
  );

INSERT INTO user_notification (
    recipient_user_id, actor_user_id, type, title, content,
    post_id, is_read, create_time, update_time
)
SELECT recipient.id, NULL, 'system', '系统通知', '展示环境每天会自动保留 mock 数据，适合课堂演示。',
       NULL, FALSE, '2026-07-02 09:30:00', '2026-07-02 09:30:00'
FROM user_account recipient
WHERE recipient.student_id = '2026004001'
  AND NOT EXISTS (
      SELECT 1 FROM user_notification
      WHERE recipient_user_id = recipient.id
        AND title = '系统通知'
        AND content = '展示环境每天会自动保留 mock 数据，适合课堂演示。'
  );

UPDATE post
SET comment_count = (
    SELECT COUNT(*)
    FROM post_comment
    WHERE post_id = post.id
      AND status = 'active'
);

UPDATE user_account
SET post_count = (
        SELECT COUNT(*)
        FROM post
        WHERE author_id = user_account.id
          AND status = 'active'
    ),
    comment_count = (
        SELECT COUNT(*)
        FROM post_comment
        WHERE author_id = user_account.id
          AND status = 'active'
    ),
    update_time = CASE
        WHEN update_time < '2026-07-03 10:00:00' THEN '2026-07-03 10:00:00'
        ELSE update_time
    END
WHERE student_id IN (
    '2026004001', '2026004002', '2026004003', '2026004004',
    '2026004005', '2026004006', '2026004007', '2026004008'
);
