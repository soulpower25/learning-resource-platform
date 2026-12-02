-- ============================================================
-- 追加更多平台公告（已发布）
-- 使用方式：SQLPub Web SQL 一次只能执行「一条」SQL。
--   第 1 步：只选中下面第 1 条 INSERT 语句（到分号为止）执行即可，公告就会补齐。
--   第 2 步（可选）：再单独选中第 2 条 INSERT 语句执行，给用户补公告类消息。
-- 注意：不要把两条语句一起执行，否则会报 "now only support one sql"。
-- ============================================================

-- ========== 第 1 条语句：新增 8 条公告（单独执行） ==========
INSERT INTO announcements (title, content, author_id, status, views, published_at, created_at, updated_at) VALUES
('期末考试资料专项整理活动',
    '临近期末，平台发起「复习资料共建」活动：上传整理好的课程笔记、真题解析或复习提纲，即可获得额外积分奖励。活动时间：12 月 1 日至 12 月 31 日，优质资源将被推荐到首页。',
    1, 'PUBLISHED', 642, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),

('资源上传规范（2026 年 12 月修订）',
    '为方便同学检索，请在上传资源时：1）标题清晰包含课程名称与资料类型；2）描述中说明资料内容与适用范围；3）选择正确的分类与类型；4）切勿上传含个人信息、商业广告或未经授权的付费资料。',
    1, 'PUBLISHED', 518, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY),

('新增「前端开发」「数据库」两个资源分类',
    '应同学们的建议，平台新增「前端开发」与「数据库」两个分类。已有相关资源已自动归入对应分类，欢迎继续补充。分类建议可通过个人中心反馈给管理员。',
    1, 'PUBLISHED', 407, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY),

('关于打击广告与违规内容的通报',
    '近期平台处理了多起资源内夹带广告、引流二维码的举报，相关资源已下架并对上传者进行了提醒。请同学们共同维护学习环境，发现违规内容可在详情页举报。',
    1, 'PUBLISHED', 733, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY),

('平台积分规则说明',
    '上传资源通过审核可获得 20 积分；优质资源被推荐可额外获得积分；积分可用于兑换学习周边与公开课名额。积分规则将根据运营情况调整，调整前会提前公告。',
    1, 'PUBLISHED', 961, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY),

('课程笔记模板下载与使用指南',
    '平台整理了一套通用课程笔记模板，包含知识点框架、例题记录与复习清单三个模块。可在「文档」分类下搜索「笔记模板」下载使用，欢迎在此基础上二次整理。',
    1, 'PUBLISHED', 586, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY),

('系统维护通知（12 月中旬）',
    '平台计划于 12 月中旬凌晨进行数据库例行维护，维护期间可能出现短暂无法访问，预计每次不超过 30 分钟。具体时间将提前 2 天在公告中更新。',
    1, 'PUBLISHED', 294, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 18 DAY),

('优秀资源创作者表彰（11 月）',
    '11 月共评选出 5 位优秀资源创作者，他们在课程笔记与项目源码分享方面贡献突出。平台已发放积分奖励，感谢大家的分享与共建。',
    1, 'PUBLISHED', 412, NOW() - INTERVAL 21 DAY, NOW() - INTERVAL 21 DAY, NOW() - INTERVAL 21 DAY);

-- ========== 第 2 条语句：给用户推送公告类消息（可选，单独执行） ==========
INSERT INTO notices (user_id, type, title, content, related_id, is_read, created_at) VALUES
(2, 'ANNOUNCEMENT', '平台公告：期末考试资料专项整理活动', '上传复习资料即可获得积分奖励，活动截止 12 月 31 日。', (SELECT id FROM announcements WHERE title = '期末考试资料专项整理活动' LIMIT 1), 1, NOW() - INTERVAL 3 DAY),
(2, 'ANNOUNCEMENT', '平台公告：资源上传规范（2026 年 12 月修订）', '请按标题、描述、分类与类型规范上传资源，避免广告与侵权内容。', (SELECT id FROM announcements WHERE title = '资源上传规范（2026 年 12 月修订）' LIMIT 1), 1, NOW() - INTERVAL 5 DAY),
(2, 'ANNOUNCEMENT', '平台公告：新增「前端开发」「数据库」分类', '新增两个资源分类，已有资源已自动归类。', (SELECT id FROM announcements WHERE title = '新增「前端开发」「数据库」两个资源分类' LIMIT 1), 1, NOW() - INTERVAL 7 DAY),
(2, 'ANNOUNCEMENT', '平台公告：关于打击广告与违规内容的通报', '请共同维护学习环境，发现违规内容可举报。', (SELECT id FROM announcements WHERE title = '关于打击广告与违规内容的通报' LIMIT 1), 1, NOW() - INTERVAL 9 DAY),
(2, 'ANNOUNCEMENT', '平台公告：平台积分规则说明', '上传通过审核得 20 积分，优质资源可额外获得奖励。', (SELECT id FROM announcements WHERE title = '平台积分规则说明' LIMIT 1), 1, NOW() - INTERVAL 12 DAY);

