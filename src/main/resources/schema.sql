CREATE TABLE IF NOT EXISTS categories (
    id      BIGINT       AUTO_INCREMENT  PRIMARY KEY  COMMENT '分类ID',
    name    VARCHAR(50)  NOT NULL UNIQUE               COMMENT '分类名称'
) COMMENT '文章分类表';

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       AUTO_INCREMENT  PRIMARY KEY  COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE               COMMENT '登录用户名',
    password    VARCHAR(255) NOT NULL                      COMMENT '登录密码(BCrypt加密)',
    nickname    VARCHAR(50)  NOT NULL UNIQUE               COMMENT '显示昵称',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER'       COMMENT '角色: ADMIN管理员 / USER普通用户',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) COMMENT '用户表';

CREATE TABLE IF NOT EXISTS articles (
    id          BIGINT       AUTO_INCREMENT  PRIMARY KEY  COMMENT '文章ID',
    title       VARCHAR(200) NOT NULL                      COMMENT '文章标题',
    content     TEXT         NOT NULL                      COMMENT '文章正文',
    author_id   BIGINT       NOT NULL                      COMMENT '作者ID, 关联users表',
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING'    COMMENT '状态: PENDING待审核 / PUBLISHED已发布 / REJECTED已驳回',
    category    VARCHAR(50)  NOT NULL DEFAULT '其他'       COMMENT '文章分类, 关联categories表',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    FOREIGN KEY (author_id) REFERENCES users(id)
) COMMENT '文章表';

CREATE TABLE IF NOT EXISTS comments (
    id          BIGINT   AUTO_INCREMENT  PRIMARY KEY  COMMENT '评论ID',
    content     TEXT     NOT NULL                      COMMENT '评论内容',
    article_id  BIGINT   NOT NULL                      COMMENT '所属文章ID',
    user_id     BIGINT   NOT NULL                      COMMENT '评论者用户ID',
    parent_id   BIGINT   DEFAULT NULL                  COMMENT '父评论ID, NULL表示顶层评论, 非NULL表示回复',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)    REFERENCES users(id),
    FOREIGN KEY (parent_id)  REFERENCES comments(id) ON DELETE CASCADE
) COMMENT '评论表';

CREATE TABLE IF NOT EXISTS likes (
    id          BIGINT   AUTO_INCREMENT  PRIMARY KEY  COMMENT '点赞ID',
    article_id  BIGINT   NOT NULL                      COMMENT '文章ID',
    user_id     BIGINT   NOT NULL                      COMMENT '点赞用户ID',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_like (article_id, user_id),
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)    REFERENCES users(id)
) COMMENT '点赞表';

CREATE TABLE IF NOT EXISTS favorites (
    id          BIGINT   AUTO_INCREMENT  PRIMARY KEY  COMMENT '收藏ID',
    article_id  BIGINT   NOT NULL                      COMMENT '文章ID',
    user_id     BIGINT   NOT NULL                      COMMENT '收藏用户ID',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_favorite (article_id, user_id),
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)    REFERENCES users(id)
) COMMENT '收藏表';

CREATE TABLE IF NOT EXISTS notifications (
    id            BIGINT      AUTO_INCREMENT  PRIMARY KEY  COMMENT '通知ID',
    recipient_id  BIGINT      NOT NULL                      COMMENT '接收通知的用户ID',
    sender_id     BIGINT      NOT NULL                      COMMENT '触发通知的用户ID',
    type          VARCHAR(20) NOT NULL                      COMMENT '通知类型: LIKE点赞 / FAVORITE收藏 / COMMENT评论',
    article_id    BIGINT      DEFAULT NULL                  COMMENT '关联文章ID',
    is_read       TINYINT     NOT NULL DEFAULT 0            COMMENT '是否已读: 0未读 / 1已读',
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
    FOREIGN KEY (recipient_id) REFERENCES users(id),
    FOREIGN KEY (sender_id)    REFERENCES users(id),
    FOREIGN KEY (article_id)   REFERENCES articles(id) ON DELETE SET NULL
) COMMENT '通知表';
