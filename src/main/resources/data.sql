SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM verification_tokens;
DELETE FROM reservations;
DELETE FROM reviews;
DELETE FROM favorites;
DELETE FROM user_roles;
DELETE FROM users;
DELETE FROM roles;
DELETE FROM houses;

ALTER TABLE houses AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE roles AUTO_INCREMENT = 1;
ALTER TABLE categories AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;


-- ロールを登録（このままでOK）
INSERT INTO roles (id, name) VALUES
(1, 'ROLE_FREE'),
(2, 'ROLE_PREMIUM'),
(3, 'ROLE_ADMIN');

-- ユーザーを登録（role_id は指定せずに登録）
INSERT INTO users (id, name, email, password, postal_code, address, phone_number, enabled) VALUES
(1, '山田 太郎', 'taro@example.com', '$2a$10$ri2ixHPauNWlAx1Fm.v/gO.3iqA5WJFc8.F7OnRUlOkh5V9UqM.fq', '460-0000', '名古屋市中区', '090-xxxx-xxxx', TRUE),
(2, '佐藤 花子', 'hanako@example.com', '$2a$10$vlS9DdCQ4.u4GcUztI.ZJ.QzvVYmNLEi1FMG5d0OFEQrBx6jyA0hq', '460-0001', '名古屋市東区', '080-xxxx-xxxx', TRUE),
(3, '鈴木 一郎', 'ichiro@example.com', '$2a$10$8LijJXZzXap3ihNyJ/4IU.nBlvT6qohMBOqCDqP4Kg3yRm76/l5UO', '460-0002', '名古屋市西区', '070-xxxx-xxxx', TRUE);

-- usersテーブルのrole_idを直接更新
UPDATE users SET role_id = 1 WHERE email = 'taro@example.com';   -- 山田 太郎 → ROLE_FREE
UPDATE users SET role_id = 3 WHERE email = 'hanako@example.com'; -- 佐藤 花子 → ROLE_ADMIN
UPDATE users SET role_id = 2 WHERE email = 'ichiro@example.com'; -- 鈴木 一郎 → ROLE_PREMIUM


-- カテゴリ
INSERT INTO categories (name) VALUES 
('ラーメン'),
('味噌カツ'),
('ひつまぶし'),
('手羽先'),
('喫茶店');

-- 店舗 (houses)
INSERT INTO houses (category_id, name, image_name, description, business_hours, price, postal_code, address, phone_number, regular_holiday)
VALUES 
(1, 'ラーメン一番星', 'ramen.jpg', 'こだわりの台湾ラーメン', '11:00-22:00', 900, '460-0001', '名古屋市中区1-1-1', '052-000-0001', '水曜'),
(2, 'みそカツ亭', 'misokatsu.jpg', '秘伝の味噌だれ使用', '10:00-20:00', 1200, '460-0002', '名古屋市中区2-2-2', '052-000-0002', '木曜');


-- メール認証トークン（taro）
INSERT INTO verification_tokens (user_id, token, expiry_date)
VALUES 
(1, 'abc123token', '2099-12-31 23:59:59');

-- レビュー
INSERT INTO reviews (house_id, user_id, content, rating)
VALUES 
(1, 1, 'スープがとても濃厚で美味しい！', 5),
(2, 2, 'ボリューム満点で満足！', 4);

-- 予約
INSERT INTO reservations (house_id, user_id, reserved_at, number_of_people)
VALUES 
(1, 1, '2025-08-10 18:00:00', 2),
(2, 2, '2025-08-12 19:30:00', 3);

-- お気に入り（有料会員のみ）
INSERT INTO favorites (user_id, house_id)
VALUES 
(2, 1),  -- hanako → ラーメン一番星
(3, 2);  -- ichiro → みそカツ亭
-- taro（無料会員）の登録は削除済み（アプリ側で制御推奨）
