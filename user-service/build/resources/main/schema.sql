DROP TABLE IF EXISTS USERS;

CREATE TABLE USERS (
                       ID          BIGINT AUTO_INCREMENT PRIMARY KEY, -- 내부 관리용 순번
                       USER_ID     VARCHAR(50) NOT NULL UNIQUE,       -- 로그인 아이디
                       PASSWORD    VARCHAR(200) NOT NULL,             -- 암호화된 비밀번호
                       NAME        VARCHAR(50) NOT NULL,              -- 사용자 이름
                       EMAIL       VARCHAR(100),                      -- 이메일
                       CREATED_AT  TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- 가입일
);