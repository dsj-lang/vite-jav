CREATE DATABASE IF NOT EXISTS reservoir
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE reservoir;

-- JPA ddl-auto=update 会自动建表，此脚本供手动初始化参考
CREATE TABLE IF NOT EXISTS sites (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  name         VARCHAR(100)  NOT NULL,
  location     VARCHAR(100)  NOT NULL,
  water_level  DOUBLE        NULL,
  status       VARCHAR(20)   NOT NULL,
  longitude    DOUBLE        NOT NULL,
  latitude     DOUBLE        NOT NULL,
  created_at   DATETIME(6)   NOT NULL,
  updated_at   DATETIME(6)   NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
