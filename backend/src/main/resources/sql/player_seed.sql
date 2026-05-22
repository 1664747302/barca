ALTER TABLE `player`
  ADD COLUMN `photo` VARCHAR(255) DEFAULT NULL COMMENT '球员照片' AFTER `age`;

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Marc-Andre ter Stegen', 1, 33, '/player-images/01_Marc-Andre_ter_Stegen.jpg', 'Goalkeeper', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Marc-Andre ter Stegen');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Pau Cubarsi', 2, 18, '/player-images/02_Pau_Cubarsi.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Pau Cubarsi');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Alejandro Balde', 3, 22, '/player-images/03_Alejandro_Balde.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Alejandro Balde');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Ronald Araujo', 4, 27, '/player-images/04_Ronald_Araujo.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Ronald Araujo');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Gavi', 6, 21, '/player-images/06_Gavi.jpg', 'Midfielder', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Gavi');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Ferran Torres', 7, 26, '/player-images/07_Ferran_Torres.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Ferran Torres');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Pedri', 8, 23, '/player-images/08_Pedri.jpg', 'Midfielder', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Pedri');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Robert Lewandowski', 9, 37, '/player-images/09_Robert_Lewandowski.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Robert Lewandowski');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Lamine Yamal', 10, 18, '/player-images/10_Lamine_Yamal.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Lamine Yamal');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Raphinha', 11, 29, '/player-images/11_Raphinha.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Raphinha');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Marcus Rashford', 14, 28, '/player-images/14_Marcus_Rashford.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Marcus Rashford');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Andreas Christensen', 15, 30, '/player-images/15_Andreas_Christensen.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Andreas Christensen');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Fermin Lopez', 16, 23, '/player-images/16_Fermin_Lopez.jpg', 'Midfielder', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Fermin Lopez');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Roony Bardghji', 19, 20, '/player-images/19_Roony_Bardghji.jpg', 'Forward', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Roony Bardghji');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Dani Olmo', 20, 28, '/player-images/20_Dani_Olmo.jpg', 'Midfielder', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Dani Olmo');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Frenkie de Jong', 21, 29, '/player-images/21_Frenkie_de_Jong.jpg', 'Midfielder', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Frenkie de Jong');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Jules Kounde', 23, 27, '/player-images/23_Jules_Kounde.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Jules Kounde');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Eric Garcia', 24, 25, '/player-images/24_Eric_Garcia.jpg', 'Defender', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Eric Garcia');

INSERT INTO `player` (`name`, `number`, `age`, `photo`, `position`, `status`)
SELECT 'Wojciech Szczesny', 25, 36, '/player-images/25_Wojciech_Szczesny.jpg', 'Goalkeeper', 1
WHERE NOT EXISTS (SELECT 1 FROM `player` WHERE `name` = 'Wojciech Szczesny');
