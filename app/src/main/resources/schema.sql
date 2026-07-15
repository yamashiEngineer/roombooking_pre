-- 1. 外部キーチェックを無効にする
SET FOREIGN_KEY_CHECKS = 0;

-- 起動のたびに古いテーブルを削除して作り直す場合
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS reservations;

-- 3. 外部キーチェックを有効に戻す
SET FOREIGN_KEY_CHECKS = 1;

-- 1. users テーブルの作成
CREATE TABLE users (
                       id         BIGINT        NOT NULL AUTO_INCREMENT,
                       email      VARCHAR(255)  NOT NULL UNIQUE,
                       password   VARCHAR(255)  NOT NULL,
                       name       VARCHAR(100)  NOT NULL,
                       role       VARCHAR(20)   NOT NULL DEFAULT 'USER',
                       created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       PRIMARY KEY (id)
);

-- 2. rooms テーブルの作成
CREATE TABLE rooms (
                       id          BIGINT        NOT NULL AUTO_INCREMENT,
                       name        VARCHAR(100)  NOT NULL,
                       capacity    INT           NOT NULL,
                       description VARCHAR(255),
                       created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       PRIMARY KEY (id)
);

-- 3. reservations テーブルの作成
CREATE TABLE reservations (
                              id         BIGINT        NOT NULL AUTO_INCREMENT,
                              user_id    BIGINT        NOT NULL,
                              room_id    BIGINT        NOT NULL,
                              start_time DATETIME      NOT NULL,
                              end_time   DATETIME      NOT NULL,
                              memo       VARCHAR(255),
                              created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              PRIMARY KEY (id),
                              CONSTRAINT fk_reservations_user FOREIGN KEY (user_id) REFERENCES users (id),
                              CONSTRAINT fk_reservations_room FOREIGN KEY (room_id) REFERENCES rooms (id)
);