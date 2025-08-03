-- 1. 插入一篇普通博客文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('我的第一篇博客', '这是我的第一篇博客文章，内容非常精彩！', '["博客", "新手"]', 15, 3, 101, NOW(), NOW(), 0);

-- 2. 插入一篇技术文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('深入理解Python装饰器', '装饰器是Python中一个强大而优雅的特性...', '["Python", "编程", "装饰器"]', 42, 20, 102, NOW(), NOW(), 0);

-- 3. 插入一篇带空标签的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('无标签文章', '这篇文章没有任何标签。', '[]', 5, 1, 103, NOW(), NOW(), 0);

-- 4. 插入一篇高人气文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('2024年最佳旅游地推荐', '根据大数据分析，这些地方是今年最热门的旅游目的地。', '["旅游", "推荐", "2024"]', 500, 300, 104, NOW(), NOW(), 0);

-- 5. 插入一篇被收藏很多的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('经典电影台词TOP100', '收录了影史最经典的100句台词，值得收藏！', '["电影", "台词", "经典"]', 120, 888, 105, NOW(), NOW(), 0);

-- 6. 插入一篇由不同用户发布的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('如何制作美味咖啡', '从选豆到冲泡，手把手教你...', '["咖啡", "生活", "教程"]', 30, 15, 106, NOW(), NOW(), 0);

-- 7. 插入一篇较早创建但最近更新的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('机器学习入门指南', '初学者必读的机器学习路线图。', '["机器学习", "AI", "入门"]', 88, 65, 107, DATE_SUB(NOW(), INTERVAL 10 DAY), NOW(), 0);

-- 8. 插入一篇点赞数为0的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('新发布的文章', '这是一篇刚刚发布的文章，还没有人点赞。', '["新发布"]', 0, 0, 108, NOW(), NOW(), 0);

-- 9. 插入一篇模拟被删除的文章 (isDelete = 1)
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('已删除的文章', '这篇文章因违规已被删除。', '["删除"]', 0, 0, 109, NOW(), NOW(), 1);

-- 10. 插入一篇内容较长的文章
INSERT INTO post (title, content, tags, thumbNum, favourNum, userId, createTime, updateTime, isDelete)
VALUES ('长篇小说连载第一章', '在一个遥远的王国里，有一位年轻的王子。他英俊、勇敢，但内心却充满了孤独。这个故事将讲述他如何寻找真爱与自我救赎的传奇经历。在漫长的旅途中，他遇到了各种各样的人：有善良的村民，也有狡猾的巫师；有忠诚的朋友，也有阴险的敌人。每一次的相遇都让他更加成熟，也让他离真相更近一步。然而，命运似乎总是在和他开玩笑，就在他以为一切即将明朗的时候，一个巨大的阴谋浮出水面...', '["小说", "连载", "奇幻"]', 200, 150, 110, NOW(), NOW(), 0);