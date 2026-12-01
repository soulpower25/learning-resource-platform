SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS resource_tags;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS follows;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS notices;
DROP TABLE IF EXISTS reports;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS tags;
DROP TABLE IF EXISTS resources;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- 用户：GUEST / LEARNER / ADMIN，status: ACTIVE / DISABLED
CREATE TABLE users (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  username      VARCHAR(50)  NOT NULL COMMENT '登录名',
  password_hash VARCHAR(128) NOT NULL COMMENT 'SHA-256(用户名:密码)',
  nickname      VARCHAR(50)  NOT NULL,
  email         VARCHAR(100) DEFAULT NULL,
  avatar        VARCHAR(255) DEFAULT NULL,
  role          VARCHAR(20)  NOT NULL DEFAULT 'LEARNER',
  points        INT          NOT NULL DEFAULT 0,
  status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username),
  KEY idx_users_role (role),
  KEY idx_users_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户';

-- 资源分类
CREATE TABLE categories (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  name       VARCHAR(50) NOT NULL,
  icon       VARCHAR(50) DEFAULT NULL,
  sort       INT         NOT NULL DEFAULT 0,
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categories_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '资源分类';

-- 资源：DRAFT / PENDING / APPROVED / REJECTED / OFFLINE
CREATE TABLE resources (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  title          VARCHAR(150) NOT NULL,
  description    TEXT,
  category_id    BIGINT       NOT NULL,
  type           VARCHAR(20)  NOT NULL COMMENT '代码/文档/视频/课件/素材',
  file_name      VARCHAR(255) DEFAULT NULL,
  file_url       VARCHAR(500) DEFAULT NULL,
  file_size      BIGINT       NOT NULL DEFAULT 0 COMMENT '字节',
  cover_url      VARCHAR(500) DEFAULT NULL,
  uploader_id    BIGINT       NOT NULL,
  status         VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
  reject_reason  VARCHAR(500) DEFAULT NULL,
  view_count     INT          NOT NULL DEFAULT 0,
  download_count INT          NOT NULL DEFAULT 0,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  last_saved_at  DATETIME     DEFAULT NULL COMMENT '草稿最近保存时间',
  published_at   DATETIME     DEFAULT NULL COMMENT '审核通过发布时间',
  PRIMARY KEY (id),
  KEY idx_resources_status (status),
  KEY idx_resources_category (category_id),
  KEY idx_resources_uploader (uploader_id),
  KEY idx_resources_published (published_at),
  CONSTRAINT fk_resources_category FOREIGN KEY (category_id) REFERENCES categories (id),
  CONSTRAINT fk_resources_uploader FOREIGN KEY (uploader_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学习资源';

CREATE TABLE tags (
  id   BIGINT      NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tags_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标签';

CREATE TABLE resource_tags (
  resource_id BIGINT NOT NULL,
  tag_id      BIGINT NOT NULL,
  PRIMARY KEY (resource_id, tag_id),
  KEY idx_resource_tags_tag (tag_id),
  CONSTRAINT fk_rt_resource FOREIGN KEY (resource_id) REFERENCES resources (id) ON DELETE CASCADE,
  CONSTRAINT fk_rt_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '资源-标签';

-- 评论：status VISIBLE / DELETED
CREATE TABLE comments (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  resource_id BIGINT   NOT NULL,
  user_id     BIGINT   NOT NULL,
  parent_id   BIGINT   DEFAULT NULL,
  content     VARCHAR(1000) NOT NULL,
  status      VARCHAR(20) NOT NULL DEFAULT 'VISIBLE',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_comments_resource (resource_id),
  KEY idx_comments_user (user_id),
  CONSTRAINT fk_comments_resource FOREIGN KEY (resource_id) REFERENCES resources (id) ON DELETE CASCADE,
  CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id),
  CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES comments (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '评论';

CREATE TABLE favorites (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  user_id     BIGINT   NOT NULL,
  resource_id BIGINT   NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorites (user_id, resource_id),
  KEY idx_favorites_resource (resource_id),
  CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_favorites_resource FOREIGN KEY (resource_id) REFERENCES resources (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收藏';

CREATE TABLE follows (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  follower_id BIGINT   NOT NULL,
  followee_id BIGINT   NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_follows (follower_id, followee_id),
  KEY idx_follows_followee (followee_id),
  CONSTRAINT fk_follows_follower FOREIGN KEY (follower_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_follows_followee FOREIGN KEY (followee_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '关注';

-- 审核记录：result APPROVED / REJECTED
CREATE TABLE reviews (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  resource_id BIGINT   NOT NULL,
  admin_id    BIGINT   NOT NULL,
  result      VARCHAR(20) NOT NULL,
  reason      VARCHAR(500) DEFAULT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_reviews_resource (resource_id),
  CONSTRAINT fk_reviews_resource FOREIGN KEY (resource_id) REFERENCES resources (id) ON DELETE CASCADE,
  CONSTRAINT fk_reviews_admin FOREIGN KEY (admin_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '审核记录';

-- 公告：DRAFT / PUBLISHED
CREATE TABLE announcements (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  title        VARCHAR(150) NOT NULL,
  content      TEXT,
  author_id    BIGINT       NOT NULL,
  status       VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
  views        INT          NOT NULL DEFAULT 0,
  published_at DATETIME     DEFAULT NULL,
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_announcements_status (status),
  CONSTRAINT fk_announcements_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '平台公告';

-- 站内通知
CREATE TABLE notices (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  type       VARCHAR(30)  NOT NULL COMMENT 'REVIEW/COMMENT/FOLLOW/ANNOUNCEMENT/REPORT/SYSTEM',
  title      VARCHAR(150) NOT NULL,
  content    VARCHAR(500) DEFAULT NULL,
  related_id BIGINT       DEFAULT NULL,
  is_read    TINYINT(1)   NOT NULL DEFAULT 0,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_notices_user (user_id, is_read),
  CONSTRAINT fk_notices_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站内通知';

-- 举报：targetType RESOURCE / COMMENT / USER；status PENDING / HANDLED / IGNORED
CREATE TABLE reports (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  target_type   VARCHAR(20)  NOT NULL,
  target_id     BIGINT       NOT NULL,
  reporter_id   BIGINT       NOT NULL,
  reason        VARCHAR(500) NOT NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
  handle_result VARCHAR(500) DEFAULT NULL,
  handler_id    BIGINT       DEFAULT NULL,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handled_at    DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_reports_status (status),
  KEY idx_reports_target (target_type, target_id),
  CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users (id),
  CONSTRAINT fk_reports_handler FOREIGN KEY (handler_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '举报';
