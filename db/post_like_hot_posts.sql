USE barca_forum;

CREATE TABLE IF NOT EXISTS `post_like` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '点赞编号',
  `post_id` INT NOT NULL COMMENT '帖子编号',
  `user_id` INT NOT NULL COMMENT '用户编号',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_like_user` (`post_id`, `user_id`),
  KEY `idx_post_like_post_id` (`post_id`),
  KEY `idx_post_like_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';
