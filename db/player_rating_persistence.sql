USE barca_forum;

CREATE TABLE IF NOT EXISTS `player_rating` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '评分编号',
  `match_id` INT NOT NULL COMMENT '比赛编号',
  `player_id` INT NOT NULL COMMENT '球员编号',
  `user_id` INT NOT NULL COMMENT '评分用户编号',
  `rating` INT NOT NULL COMMENT '评分，1 到 5 星',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_player_rating_user` (`match_id`, `player_id`, `user_id`),
  KEY `idx_player_rating_match_id` (`match_id`),
  KEY `idx_player_rating_player_id` (`player_id`),
  KEY `idx_player_rating_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球员比赛评分表';

SET @index_exists := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'player_rating'
    AND index_name = 'uk_player_rating_user'
);

SET @sql := IF(
  @index_exists = 0,
  'ALTER TABLE `player_rating` ADD UNIQUE KEY `uk_player_rating_user` (`match_id`, `player_id`, `user_id`)',
  'SELECT ''uk_player_rating_user already exists'''
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
