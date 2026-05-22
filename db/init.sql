DROP DATABASE IF EXISTS barca_forum;
CREATE DATABASE barca_forum DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE barca_forum;

CREATE TABLE `user` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '用户编号，主键，自增',
  `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT '登录密码',
  `nickname` VARCHAR(50) NOT NULL COMMENT '用户昵称',
  `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '用户角色，user 或 admin',
  `status` INT NOT NULL DEFAULT 1 COMMENT '账号状态，1正常，0禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `category` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '分类编号，主键，自增',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

CREATE TABLE `post` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '帖子编号，主键，自增',
  `user_id` INT NOT NULL COMMENT '发帖用户编号',
  `category_id` INT NOT NULL COMMENT '帖子分类编号',
  `title` VARCHAR(100) NOT NULL COMMENT '帖子标题',
  `content` TEXT NOT NULL COMMENT '帖子正文内容',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `status` INT NOT NULL DEFAULT 1 COMMENT '帖子状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_user_id` (`user_id`),
  KEY `idx_post_category_id` (`category_id`),
  KEY `idx_post_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

CREATE TABLE `comment` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '评论编号，主键，自增',
  `post_id` INT NOT NULL COMMENT '所属帖子编号',
  `user_id` INT NOT NULL COMMENT '评论用户编号',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `status` INT NOT NULL DEFAULT 1 COMMENT '评论状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_comment_post_id` (`post_id`),
  KEY `idx_comment_user_id` (`user_id`),
  KEY `idx_comment_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE `post_like` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '点赞编号',
  `post_id` INT NOT NULL COMMENT '帖子编号',
  `user_id` INT NOT NULL COMMENT '用户编号',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_like_user` (`post_id`, `user_id`),
  KEY `idx_post_like_post_id` (`post_id`),
  KEY `idx_post_like_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

CREATE TABLE `notice` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '公告编号，主键，自增',
  `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `status` INT NOT NULL DEFAULT 1 COMMENT '公告状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_notice_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

INSERT INTO `category` (`name`) VALUES
  ('比赛讨论'),
  ('球员交流'),
  ('新闻分享'),
  ('球迷闲聊');

INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
  ('admin', '123456', '管理员', 'admin', 1);

INSERT INTO `notice` (`title`, `content`, `status`) VALUES
  ('欢迎来到巴塞罗那球迷论坛', '欢迎大家在论坛中交流比赛、球员和球队新闻。', 1);

INSERT INTO `post` (`user_id`, `category_id`, `title`, `content`, `view_count`, `status`) VALUES
  (1, 1, '新赛季比赛讨论集中帖', '这里可以讨论巴萨近期比赛表现、首发阵容和战术变化。', 12, 1),
  (1, 2, '你最期待哪位球员的发挥？', '欢迎分享你喜欢的球员，以及你对他本赛季表现的期待。', 8, 1),
  (1, 3, '球队新闻与转会动态分享', '看到可靠新闻时可以在这里补充来源和观点。', 6, 1);

INSERT INTO `comment` (`post_id`, `user_id`, `content`, `status`) VALUES
  (1, 1, '欢迎大家理性讨论比赛内容。', 1);
CREATE TABLE `player` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '球员编号',
  `name` VARCHAR(50) NOT NULL COMMENT '球员姓名',
  `number` INT DEFAULT NULL COMMENT '球衣号码',
  `age` INT DEFAULT NULL COMMENT '年龄',
  `photo` VARCHAR(255) DEFAULT NULL COMMENT '球员照片',
  `position` VARCHAR(50) DEFAULT NULL COMMENT '位置',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_player_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球员表';

CREATE TABLE `match_record` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '比赛编号',
  `opponent` VARCHAR(100) NOT NULL COMMENT '对手球队',
  `match_time` DATETIME DEFAULT NULL COMMENT '比赛时间',
  `competition` VARCHAR(100) DEFAULT NULL COMMENT '赛事名称',
  `barca_score` INT DEFAULT NULL COMMENT '巴萨进球数',
  `opponent_score` INT DEFAULT NULL COMMENT '对手进球数',
  `description` TEXT COMMENT '比赛简介',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_match_record_status` (`status`),
  KEY `idx_match_record_time` (`match_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛记录表';

CREATE TABLE `match_player` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `match_id` INT NOT NULL COMMENT '比赛编号',
  `player_id` INT NOT NULL COMMENT '球员编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_match_player` (`match_id`, `player_id`),
  KEY `idx_match_player_match_id` (`match_id`),
  KEY `idx_match_player_player_id` (`player_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛登场球员关联表';

CREATE TABLE `match_comment` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '评论编号',
  `match_id` INT NOT NULL COMMENT '比赛编号',
  `user_id` INT NOT NULL COMMENT '评论用户编号',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态，1正常，0删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_match_comment_match_id` (`match_id`),
  KEY `idx_match_comment_user_id` (`user_id`),
  KEY `idx_match_comment_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛评论表';

CREATE TABLE `player_rating` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '评分编号',
  `match_id` INT NOT NULL COMMENT '比赛编号',
  `player_id` INT NOT NULL COMMENT '球员编号',
  `user_id` INT NOT NULL COMMENT '评分用户编号',
  `rating` INT NOT NULL COMMENT '评分，1到5',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_player_rating_user` (`match_id`, `player_id`, `user_id`),
  KEY `idx_player_rating_match_id` (`match_id`),
  KEY `idx_player_rating_player_id` (`player_id`),
  KEY `idx_player_rating_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球员比赛评分表';
