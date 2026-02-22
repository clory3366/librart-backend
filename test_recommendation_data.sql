USE library_system;

-- ========================================
-- 1. 插入测试用户（密码均为 123456）
-- ========================================
INSERT IGNORE INTO user (username, password, email, real_name, role, interest_tags, status, created_at)
VALUES
('testuser1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
 'test1@example.com', '测试用户1', 'USER', '["Java","算法","编程"]', 1, NOW()),
('testuser2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
 'test2@example.com', '测试用户2', 'USER', '["Python","机器学习","AI"]', 1, NOW()),
('testuser3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
 'test3@example.com', '测试用户3', 'USER', '["Web开发","前端","Vue"]', 1, NOW());

-- ========================================
-- 2. 插入测试图书（如果表中图书不足10本）
-- ========================================
INSERT IGNORE INTO book (title, author, isbn, publisher, category_id, description, total_quantity, available_quantity, borrow_count, rating_avg, rating_count, status, created_at)
VALUES
('Java编程思想', 'Bruce Eckel', '9787111213826', '机械工业出版社', 1, 'Java经典著作', 5, 5, 0, 0.0, 0, 1, NOW()),
('算法导论', 'Thomas H. Cormen', '9787111407010', '机械工业出版社', 1, '算法圣经', 3, 3, 0, 0.0, 0, 1, NOW()),
('Python编程：从入门到实践', 'Eric Matthes', '9787115428028', '人民邮电出版社', 1, 'Python入门书', 4, 4, 0, 0.0, 0, 1, NOW()),
('深度学习', 'Ian Goodfellow', '9787115461476', '人民邮电出版社', 1, '深度学习权威著作', 2, 2, 0, 0.0, 0, 1, NOW()),
('Vue.js实战', '梁灏', '9787121316074', '电子工业出版社', 1, 'Vue.js开发指南', 3, 3, 0, 0.0, 0, 1, NOW()),
('Spring Boot实战', 'Craig Walls', '9787115417305', '人民邮电出版社', 1, 'Spring Boot权威指南', 4, 4, 0, 0.0, 0, 1, NOW()),
('数据结构与算法分析', 'Mark Allen Weiss', '9787111440857', '机械工业出版社', 1, '数据结构经典教材', 3, 3, 0, 0.0, 0, 1, NOW()),
('机器学习', '周志华', '9787302423287', '清华大学出版社', 1, '西瓜书', 5, 5, 0, 0.0, 0, 1, NOW()),
('JavaScript高级程序设计', 'Nicholas C. Zakas', '9787115275790', '人民邮电出版社', 1, 'JS红宝书', 4, 4, 0, 0.0, 0, 1, NOW()),
('代码整洁之道', 'Robert C. Martin', '9787115216878', '人民邮电出版社', 1, '编写可读代码的艺术', 3, 3, 0, 0.0, 0, 1, NOW());

-- ========================================
-- 3. 为测试用户生成评分数据
-- ========================================

-- testuser1 评分（偏好Java、算法）
INSERT IGNORE INTO rating (user_id, book_id, score, created_at)
SELECT u.id, b.id,
    CASE
        WHEN b.title LIKE '%Java%' THEN 5
        WHEN b.title LIKE '%算法%' OR b.title LIKE '%数据结构%' THEN 5
        WHEN b.title LIKE '%Spring%' THEN 4
        WHEN b.title LIKE '%代码%' THEN 4
        ELSE 3
    END,
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM user u, book b
WHERE u.username = 'testuser1' AND b.id BETWEEN 1 AND 8;

-- testuser2 评分（偏好Python、AI）
INSERT IGNORE INTO rating (user_id, book_id, score, created_at)
SELECT u.id, b.id,
    CASE
        WHEN b.title LIKE '%Python%' THEN 5
        WHEN b.title LIKE '%机器学习%' OR b.title LIKE '%深度学习%' THEN 5
        WHEN b.title LIKE '%算法%' THEN 4
        ELSE 3
    END,
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM user u, book b
WHERE u.username = 'testuser2' AND b.id BETWEEN 2 AND 9;

-- testuser3 评分（偏好Web、前端）
INSERT IGNORE INTO rating (user_id, book_id, score, created_at)
SELECT u.id, b.id,
    CASE
        WHEN b.title LIKE '%Vue%' OR b.title LIKE '%JavaScript%' THEN 5
        WHEN b.title LIKE '%Spring%' THEN 4
        WHEN b.title LIKE '%代码%' THEN 4
        ELSE 3
    END,
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM user u, book b
WHERE u.username = 'testuser3' AND b.id BETWEEN 3 AND 10;

-- ========================================
-- 4. 更新图书借阅次数和评分统计
-- ========================================
UPDATE book b SET
    borrow_count = (SELECT COUNT(*) FROM borrow_record br WHERE br.book_id = b.id),
    rating_count = (SELECT COUNT(*) FROM rating r WHERE r.book_id = b.id),
    rating_avg   = (SELECT COALESCE(AVG(r.score), 0.0) FROM rating r WHERE r.book_id = b.id);

-- ========================================
-- 5. 验证数据（运行后查看结果）
-- ========================================
SELECT '=== 测试用户 ===' AS info;
SELECT id, username, real_name, interest_tags FROM user WHERE username LIKE 'testuser%';

SELECT '=== 评分统计 ===' AS info;
SELECT u.username, COUNT(r.id) AS 评分数, ROUND(AVG(r.score), 2) AS 平均分
FROM user u LEFT JOIN rating r ON u.id = r.user_id
WHERE u.username LIKE 'testuser%'
GROUP BY u.id, u.username;

SELECT '=== 图书热度排行 ===' AS info;
SELECT title, borrow_count, rating_count, ROUND(rating_avg, 2) AS rating_avg
FROM book ORDER BY rating_count DESC LIMIT 10;
