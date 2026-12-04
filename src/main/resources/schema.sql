-- ============================================================
-- 电子图书馆 - 表结构
-- @author xiadk
-- ============================================================

-- 先删借阅记录表（外键依赖书籍表），再删书籍表
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;

-- 书籍表：馆藏用副本计数表达，不逐本建副本记录
CREATE TABLE book (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,  -- 书籍主键 ID
    isbn             VARCHAR(32)  NOT NULL UNIQUE,       -- 国际标准书号，全表唯一
    title            VARCHAR(200) NOT NULL,              -- 书名
    author           VARCHAR(100) NOT NULL,              -- 作者
    publisher        VARCHAR(100),                       -- 出版社
    publish_year     INT,                                -- 出版年份
    category         VARCHAR(50),                        -- 图书分类
    description      VARCHAR(1000),                      -- 内容简介
    total_copies     INT NOT NULL,                       -- 馆藏总副本数
    available_copies INT NOT NULL,                       -- 当前可借副本数
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- 记录创建时间
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP   -- 记录最后更新时间
);

-- 借阅记录表：归还时只改状态，历史记录保留
CREATE TABLE borrow_record (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,  -- 借阅记录主键 ID
    book_id    BIGINT NOT NULL,                    -- 所借书籍 ID，关联 book.id
    member_id  VARCHAR(64) NOT NULL,               -- 读者ID，由接口调用方传入
    borrow_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- 借出时间
    due_at     TIMESTAMP NOT NULL,                 -- 应还时间，借出时按借期算好写死
    return_at  TIMESTAMP,                          -- 实际归还时间，未还时为 NULL
    status     VARCHAR(16) NOT NULL,               -- 借阅状态：BORROWED 在借 / RETURNED 已还
    -- 书籍外键，书下有借阅记录时不允许直接删书
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book(id)
);

-- 按读者和状态查借阅记录的索引（查看在借列表走这个）
CREATE INDEX idx_borrow_member ON borrow_record(member_id, status);
-- 按书籍和状态查借阅记录的索引（借阅时查重走这个）
CREATE INDEX idx_borrow_book ON borrow_record(book_id, status);
-- 按书籍和读者取最新记录的索引（归还校验走这个，避免 ORDER BY 额外排序）
CREATE INDEX idx_borrow_book_member_time ON borrow_record(book_id, member_id, borrow_at);
