-- ============================================
-- 删除除 admin 和 dantian 之外的所有用户
-- 注意：此操作不可逆，会同时删除这些用户的所有关联数据
-- ============================================

-- 1. 删除待删除用户相关的通知
DELETE FROM notifications
WHERE recipient_id IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'))
   OR sender_id    IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'));

-- 2. 删除待删除用户的收藏
DELETE FROM favorites
WHERE user_id IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'));

-- 3. 删除待删除用户的点赞
DELETE FROM likes
WHERE user_id IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'));

-- 4. 删除待删除用户的评论
DELETE FROM comments
WHERE user_id IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'));

-- 5. 删除待删除用户的文章
DELETE FROM articles
WHERE author_id IN (SELECT id FROM users WHERE username NOT IN ('admin', 'dantian'));

-- 6. 最后删除用户
DELETE FROM users
WHERE username NOT IN ('admin', 'dantian');
