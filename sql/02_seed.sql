SET NAMES utf8mb4;

-- ========== 用户（密码规则：SHA-256(用户名:明文密码)）==========
-- admin    / admin123
-- 其他账号 / 12345678
INSERT INTO users (id, username, password_hash, nickname, email, avatar, role, points, status, created_at) VALUES
(1, 'admin',    SHA2('admin:admin123', 256),    '平台管理员', 'admin@edushare.cn',    NULL, 'ADMIN',   999, 'ACTIVE',   NOW() - INTERVAL 120 DAY),
(2, 'linshen',  SHA2('linshen:12345678', 256),  '林深见鹿',   'linshen@stu.edu.cn',   NULL, 'LEARNER', 320, 'ACTIVE',   NOW() - INTERVAL 90 DAY),
(3, 'nova',     SHA2('nova:12345678', 256),     'Nova',       'nova@stu.edu.cn',      NULL, 'LEARNER', 180, 'ACTIVE',   NOW() - INTERVAL 80 DAY),
(4, 'alan',     SHA2('alan:12345678', 256),     '阿岚',       'alan@stu.edu.cn',      NULL, 'LEARNER', 120, 'ACTIVE',   NOW() - INTERVAL 70 DAY),
(5, 'xiaoman',  SHA2('xiaoman:12345678', 256),  '小满',       'xiaoman@stu.edu.cn',   NULL, 'LEARNER', 260, 'ACTIVE',   NOW() - INTERVAL 60 DAY),
(6, 'kite',     SHA2('kite:12345678', 256),     'Kite',       'kite@stu.edu.cn',      NULL, 'LEARNER', 410, 'ACTIVE',   NOW() - INTERVAL 55 DAY),
(7, 'zero',     SHA2('zero:12345678', 256),     'zero',       'zero@stu.edu.cn',      NULL, 'LEARNER', 150, 'ACTIVE',   NOW() - INTERVAL 50 DAY),
(8, 'laozhou',  SHA2('laozhou:12345678', 256),  '老周',       'laozhou@stu.edu.cn',   NULL, 'LEARNER', 95,  'ACTIVE',   NOW() - INTERVAL 45 DAY),
(9, 'miya',     SHA2('miya:12345678', 256),     'Miya',       'miya@stu.edu.cn',      NULL, 'LEARNER', 210, 'ACTIVE',   NOW() - INTERVAL 40 DAY),
(10, 'jucat',   SHA2('jucat:12345678', 256),    '橘猫',       'jucat@stu.edu.cn',     NULL, 'LEARNER', 66,  'ACTIVE',   NOW() - INTERVAL 30 DAY),
(11, 'spam_bot',SHA2('spam_bot:12345678', 256), 'spam_bot',   'unknown@mail.com',     NULL, 'LEARNER', 0,   'DISABLED', NOW() - INTERVAL 20 DAY);

-- ========== 分类 ==========
INSERT INTO categories (id, name, icon, sort, created_at) VALUES
(1, '前端开发', 'code',     1, NOW() - INTERVAL 120 DAY),
(2, '后端架构', 'server',   2, NOW() - INTERVAL 120 DAY),
(3, '数据库',   'database', 3, NOW() - INTERVAL 120 DAY),
(4, '人工智能', 'ai',       4, NOW() - INTERVAL 120 DAY),
(5, '考研资料', 'book',     5, NOW() - INTERVAL 120 DAY),
(6, '算法竞赛', 'trophy',   6, NOW() - INTERVAL 120 DAY),
(7, '设计素材', 'palette',  7, NOW() - INTERVAL 120 DAY),
(8, '公开课',   'video',    8, NOW() - INTERVAL 120 DAY);

-- ========== 标签 ==========
INSERT INTO tags (id, name) VALUES
(1, 'Vue3'), (2, 'TypeScript'), (3, '工程化'), (4, '前端'), (5, '计算机网络'),
(6, 'MySQL'), (7, '索引优化'), (8, '深度学习'), (9, 'Transformer'), (10, 'SpringBoot'),
(11, '微服务'), (12, '算法模板'), (13, 'UI设计'), (14, '操作系统');

-- ========== 资源 ==========
INSERT INTO resources (id, title, description, category_id, type, file_name, file_url, file_size, cover_url, uploader_id, status, reject_reason, view_count, download_count, created_at, updated_at, last_saved_at, published_at) VALUES
(1, 'Vue3 + TypeScript 企业级项目实战笔记',
    '从 Composition API 到工程化落地，含 12 个完整案例与可运行源码，适合有一定 Vue 基础的同学。',
    1, '代码', 'vue3-ts-notes-v2.4.zip', '/uploads/demo/vue3-ts-notes.zip', 90596966, NULL, 2, 'APPROVED', NULL, 12680, 2841,
    NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR, NULL, NOW() - INTERVAL 2 HOUR),
(2, '计算机网络（第 8 版）配套习题与图解',
    '按章节整理的重点题型解析，适合期末复习与考研基础巩固。',
    5, '文档', 'network-exercises-v8.pdf', '/uploads/demo/network.pdf', 26004684, NULL, 3, 'APPROVED', NULL, 8420, 1963,
    NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 5 HOUR, NULL, NOW() - INTERVAL 5 HOUR),
(3, 'MySQL 索引优化与执行计划分析',
    '结合真实慢查询案例，讲透 B+ 树、回表与覆盖索引。',
    3, '视频', 'mysql-index-optimization.mp4', '/uploads/demo/mysql-index.mp4', 1288490188, NULL, 4, 'APPROVED', NULL, 6731, 1204,
    NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NOW() - INTERVAL 1 DAY),
(4, '深度学习入门：从感知机到 Transformer',
    '配套课件与可运行 Notebook，零基础也能跟上节奏。',
    4, '课件', 'dl-intro-transformers.pptx', '/uploads/demo/dl-intro.pptx', 327155712, NULL, 6, 'APPROVED', NULL, 18902, 3420,
    NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NOW() - INTERVAL 1 DAY),
(5, '算法竞赛常用模板库（C++ 17）',
    '图论、字符串、数据结构等 60+ 模板，注释详尽可直接使用。',
    6, '代码', 'acm-templates-cpp17.zip', '/uploads/demo/acm-templates.zip', 4823449, NULL, 7, 'APPROVED', NULL, 9154, 2210,
    NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL, NOW() - INTERVAL 2 DAY),
(6, 'Spring Boot 3 微服务架构设计手册',
    '服务拆分、网关、链路追踪与容器化部署全流程拆解。',
    2, '文档', 'springboot3-microservices.pdf', '/uploads/demo/springboot3.pdf', 43190763, NULL, 8, 'APPROVED', NULL, 7203, 1580,
    NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NULL, NOW() - INTERVAL 3 DAY),
(7, 'UI 设计基础：配色与栅格系统',
    '一套可直接复用的配色卡与 8pt 栅格规范示例。',
    7, '素材', 'ui-color-grid.fig', '/uploads/demo/ui-color-grid.fig', 165675008, NULL, 9, 'APPROVED', NULL, 5120, 986,
    NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NULL, NOW() - INTERVAL 3 DAY),
(8, '操作系统期末冲刺公开课录像',
    '进程调度、内存管理与文件系统三大模块串讲。',
    8, '视频', 'os-final-review.mp4', '/uploads/demo/os-review.mp4', 1027604480, NULL, 5, 'APPROVED', NULL, 3980, 742,
    NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NULL, NOW() - INTERVAL 4 DAY),
(9, 'React 19 Server Components 实践记录',
    '记录 RSC 在真实业务中的落地方式、数据流设计与踩坑记录。',
    1, '文档', 'react19-rsc-notes.pdf', '/uploads/demo/react19-rsc.pdf', 31981568, NULL, 2, 'PENDING', NULL, 0, 0,
    NOW() - INTERVAL 8 HOUR, NOW() - INTERVAL 8 HOUR, NULL, NULL),
(10, 'Docker + K8s 部署踩坑合集（草稿）',
    '整理容器化部署过程中遇到的镜像、网络与存储问题。',
    2, '文档', 'docker-k8s-notes.docx', '/uploads/demo/docker-k8s.docx', 8388608, NULL, 6, 'DRAFT', NULL, 0, 0,
    NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL),
(11, '线性代数速通讲义（手写版）',
    '矩阵、特征值与二次型的速通笔记，适合考前冲刺。',
    5, '文档', 'linear-algebra-handwritten.zip', '/uploads/demo/linear-algebra.zip', 12582912, NULL, 5, 'REJECTED',
    '文件无法正常解压，请重新上传完整压缩包。', 0, 0,
    NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL, NULL),
(12, '某培训机构收费课程合集',
    '包含多门收费课程录屏与资料，欢迎下载学习。',
    8, '文档', 'paid-courses-collection.zip', '/uploads/demo/paid-courses.zip', 7130316, NULL, 5, 'APPROVED', NULL, 640, 155,
    NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NULL, NOW() - INTERVAL 5 DAY),
(13, '破解版专业软件安装包',
    '内置激活工具的软件安装包，解压即用。',
    7, '文档', 'software-crack.zip', '/uploads/demo/software-crack.zip', 251658240, NULL, 7, 'APPROVED', NULL, 980, 322,
    NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NULL, NOW() - INTERVAL 4 DAY),
(14, '期末原题（内部版）',
    '内部渠道整理的期末原题，考前必看。',
    5, '文档', 'final-exam-original.pdf', '/uploads/demo/final-exam.pdf', 3355443, NULL, 5, 'APPROVED', NULL, 1520, 480,
    NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, NULL, NOW() - INTERVAL 10 DAY);

INSERT INTO resource_tags (resource_id, tag_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4),
(2, 5), (3, 6), (3, 7), (4, 8), (4, 9), (5, 12), (6, 10), (6, 11),
(7, 13), (8, 14), (9, 1), (9, 4), (10, 11), (11, 5),
(12, 4), (13, 13), (14, 5);

-- ========== 评论（资源 1）==========
INSERT INTO comments (id, resource_id, user_id, parent_id, content, status, created_at) VALUES
(1, 1, 5, NULL, '笔记整理得很清楚，Composition API 那部分帮我解决了大问题，感谢分享！', 'VISIBLE', NOW() - INTERVAL 2 HOUR),
(2, 1, 9, NULL, '案例源码可以直接跑通，建议再补充一下 pinia 持久化的部分～', 'VISIBLE', NOW() - INTERVAL 5 HOUR),
(3, 1, 3, 1, '同感，第 4 章的示例能再多一点就更好了。', 'VISIBLE', NOW() - INTERVAL 1 HOUR),
(4, 1, 10, NULL, '已收藏，期末复习就靠它了。', 'VISIBLE', NOW() - INTERVAL 6 HOUR);

-- ========== 收藏 / 关注 ==========
INSERT INTO favorites (user_id, resource_id, created_at) VALUES
(2, 3, NOW() - INTERVAL 1 DAY),
(3, 1, NOW() - INTERVAL 2 HOUR),
(4, 4, NOW() - INTERVAL 1 DAY),
(5, 6, NOW() - INTERVAL 2 DAY),
(6, 1, NOW() - INTERVAL 1 HOUR);

INSERT INTO follows (follower_id, followee_id, created_at) VALUES
(3, 2, NOW() - INTERVAL 20 DAY),
(4, 2, NOW() - INTERVAL 18 DAY),
(5, 2, NOW() - INTERVAL 16 DAY),
(10, 2, NOW() - INTERVAL 9 DAY),
(2, 3, NOW() - INTERVAL 15 DAY);

-- ========== 审核记录 ==========
INSERT INTO reviews (resource_id, admin_id, result, reason, created_at) VALUES
(1, 1, 'APPROVED', '内容原创，质量较高，予以推荐。', NOW() - INTERVAL 2 HOUR),
(2, 1, 'APPROVED', '资料完整，通过审核。', NOW() - INTERVAL 5 HOUR),
(4, 1, 'APPROVED', '课件结构清晰，通过审核。', NOW() - INTERVAL 1 DAY),
(8, 1, 'APPROVED', '公开课录像，通过审核。', NOW() - INTERVAL 4 DAY),
(11, 1, 'REJECTED', '文件无法正常解压，请重新上传完整压缩包。', NOW() - INTERVAL 1 DAY);

-- ========== 公告 ==========
INSERT INTO announcements (id, title, content, author_id, status, views, published_at, created_at, updated_at) VALUES
(1, '关于平台资源审核规则更新的公告',
    '为提升资源质量，自 2026 年 11 月 20 日起，所有新上传资源均需经过管理员审核后方可发布。请上传者确保资源完整、可正常打开，并如实填写资源描述。',
    1, 'PUBLISHED', 1284, '2026-11-20 09:00:00', '2026-11-19 18:00:00', '2026-11-20 09:00:00'),
(2, '春季学习资源共建活动正式启动',
    '上传原创学习资源即可获得平台积分，积分可兑换学习周边与公开课名额。活动截止 12 月 31 日，欢迎大家踊跃参与。',
    1, 'PUBLISHED', 936, '2026-11-15 10:00:00', '2026-11-14 16:30:00', '2026-11-15 10:00:00'),
(3, '系统维护通知（11 月 28 日 02:00-04:00）',
    '平台将于 11 月 28 日 02:00-04:00 进行数据库维护，期间可能无法访问，请提前安排好学习计划。',
    1, 'DRAFT', 0, NULL, '2026-11-12 14:00:00', '2026-11-12 14:00:00');

-- ========== 通知（林深见鹿）==========
INSERT INTO notices (user_id, type, title, content, related_id, is_read, created_at) VALUES
(2, 'REVIEW', '你的资源《Vue3 实战笔记》已通过审核', '资源已发布到「前端开发」分类，快去看看吧。', 1, 0, NOW() - INTERVAL 10 MINUTE),
(2, 'COMMENT', 'Nova 评论了你的资源', '“案例源码可以直接跑通，建议再补充一下 pinia 持久化的部分～”', 1, 0, NOW() - INTERVAL 1 HOUR),
(2, 'SYSTEM', '你的资源获得 20 个赞', '《Vue3 实战笔记》本周热度上升 18%。', 1, 0, NOW() - INTERVAL 3 HOUR),
(2, 'ANNOUNCEMENT', '平台公告：春季学习资源共建活动', '上传原创资源可参与积分兑换，活动截止 12 月 31 日。', 2, 1, NOW() - INTERVAL 1 DAY);

-- ========== 举报 ==========
INSERT INTO reports (id, target_type, target_id, reporter_id, reason, status, handle_result, handler_id, created_at, handled_at) VALUES
(1, 'RESOURCE', 12, 10, '涉嫌广告引流：文中多处出现个人微信号、付费群二维码，并引导用户站外交易。', 'PENDING', NULL, NULL, NOW() - INTERVAL 3 HOUR, NULL),
(2, 'RESOURCE', 13, 7, '侵犯版权：文件为商业软件的破解安装包，内含绕过授权的补丁与激活工具。', 'PENDING', NULL, NULL, NOW() - INTERVAL 1 DAY, NULL),
(3, 'RESOURCE', 14, 5, '内容不实：标题宣称「内部原题」，实际为往年模拟题拼凑。', 'HANDLED', '已下架资源并通知上传者整改。', 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY);
