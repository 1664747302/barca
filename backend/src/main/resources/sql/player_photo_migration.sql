ALTER TABLE `player`
  ADD COLUMN `photo` VARCHAR(255) DEFAULT NULL COMMENT '球员照片' AFTER `age`;

UPDATE `player` SET `photo` = '/player-images/01_Marc-Andre_ter_Stegen.jpg' WHERE `number` = 1 OR `name` = 'Marc-Andre ter Stegen';
UPDATE `player` SET `photo` = '/player-images/02_Pau_Cubarsi.jpg' WHERE `number` = 2 OR `name` = 'Pau Cubarsi';
UPDATE `player` SET `photo` = '/player-images/03_Alejandro_Balde.jpg' WHERE `number` = 3 OR `name` = 'Alejandro Balde';
UPDATE `player` SET `photo` = '/player-images/04_Ronald_Araujo.jpg' WHERE `number` = 4 OR `name` = 'Ronald Araujo';
UPDATE `player` SET `photo` = '/player-images/06_Gavi.jpg' WHERE `number` = 6 OR `name` = 'Gavi';
UPDATE `player` SET `photo` = '/player-images/07_Ferran_Torres.jpg' WHERE `number` = 7 OR `name` = 'Ferran Torres';
UPDATE `player` SET `photo` = '/player-images/08_Pedri.jpg' WHERE `number` = 8 OR `name` = 'Pedri';
UPDATE `player` SET `photo` = '/player-images/09_Robert_Lewandowski.jpg' WHERE `number` = 9 OR `name` = 'Robert Lewandowski';
UPDATE `player` SET `photo` = '/player-images/10_Lamine_Yamal.jpg' WHERE `number` = 10 OR `name` = 'Lamine Yamal';
UPDATE `player` SET `photo` = '/player-images/11_Raphinha.jpg' WHERE `number` = 11 OR `name` = 'Raphinha';
UPDATE `player` SET `photo` = '/player-images/14_Marcus_Rashford.jpg' WHERE `number` = 14 OR `name` = 'Marcus Rashford';
UPDATE `player` SET `photo` = '/player-images/15_Andreas_Christensen.jpg' WHERE `number` = 15 OR `name` = 'Andreas Christensen';
UPDATE `player` SET `photo` = '/player-images/16_Fermin_Lopez.jpg' WHERE `number` = 16 OR `name` = 'Fermin Lopez';
UPDATE `player` SET `photo` = '/player-images/19_Roony_Bardghji.jpg' WHERE `number` = 19 OR `name` = 'Roony Bardghji';
UPDATE `player` SET `photo` = '/player-images/20_Dani_Olmo.jpg' WHERE `number` = 20 OR `name` = 'Dani Olmo';
UPDATE `player` SET `photo` = '/player-images/21_Frenkie_de_Jong.jpg' WHERE `number` = 21 OR `name` = 'Frenkie de Jong';
UPDATE `player` SET `photo` = '/player-images/23_Jules_Kounde.jpg' WHERE `number` = 23 OR `name` = 'Jules Kounde';
UPDATE `player` SET `photo` = '/player-images/24_Eric_Garcia.jpg' WHERE `number` = 24 OR `name` = 'Eric Garcia';
UPDATE `player` SET `photo` = '/player-images/25_Wojciech_Szczesny.jpg' WHERE `number` = 25 OR `name` = 'Wojciech Szczesny';
