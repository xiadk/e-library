# 电子图书馆服务

## 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/books` | 书籍列表，支持 `title` / `author` / `category` 筛选，`pageNum` / `pageSize` 分页 |
| GET | `/api/books/{id}` | 书籍详情 |
| POST | `/api/books/{id}/borrow` | 借阅，body：`{"memberId":"u001"}` |
| POST | `/api/books/{id}/return` | 归还，body 同上 |
| GET | `/api/members/{memberId}/borrows` | 该读者当前借着的书 |

## 目录结构

```
src/main/java/com/example/elibrary/
├── ELibraryApplication.java
├── common/          # 响应包装、错误码、业务异常、全局异常处理
├── controller/      # REST 接口，只做参数转发
├── domain/          # Book、BorrowRecord
├── dto/             # 请求/响应对象，和领域对象分开
├── mapper/          # MyBatis 接口，XML 在 resources/mapper/
└── service/         # 业务规则 + 事务边界
    └── impl/
src/main/resources/
├── application.yml
├── schema.sql
├── data.sql
└── mapper/*.xml
```

## 实现思路

### 领域模型

两张表，`book` 和 `borrow_record`。

书这边用 `total_copies` / `available_copies` 两个数字表示馆藏，没有给每一本建 copy 记录。需求里副本之间没有任何区别，没有条码也没有位置差异，借的时候随便拿一本就行，记个数量够了。哪天要精确到"借的是哪一本"，再拆 copy 表，到时候 `borrow_record` 得改成存 copy_id。

借阅记录单独一张表，归还时只改状态，记录留着。为什么不用 `book` 表的状态表示"某个人借没借"？因为一本书有好几份，A 借了不影响 B 借，状态放在书上是表达不了的。记录里存了 `borrow_at`、`due_at`、`return_at`。`due_at` 在借出当天算好写进去，这样以后就算改了借期规则，老记录也不会被算错。

### 借书逻辑

两层保护。

第一层，事务里先 `SELECT ... FOR UPDATE` 把 book 那行锁住。同一本书的借阅请求排队，不同书各走各的，借 A 书的人不会挡住借 B 书的。

第二层，扣库存用条件更新：`UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0`，返回 0 行就是没库存。就算锁被绕过，这一层也能保证库存不会扣成负数。

行锁的代价是同一本书的并发借阅得串行。借书本来就是低频操作，一本热门书一秒被借几十次已经算极端了，排排队没什么。真到抢购那个量级，就得换队列或者 Redis 预扣。

"同一个人不能重复借同一本"这个检查放在拿到锁之后。先锁书行，再查有没有在借记录，两个并发请求就不会同时通过检查。归还那边没加行锁，靠 `UPDATE ... WHERE id = ? AND status = 'BORROWED'` 的返回行数做幂等，重复点归还也只有一个请求能改到状态。

### 没做的部分

- 认证和读者管理。`memberId` 是直接信任的，真上线得接登录态，不然谁都能冒名借书。
- 严格幂等。现在"同一人同书不能重复借"能挡住大部分重放，但没有请求号，要做严格幂等还得加唯一请求键。
- 深分页。`LIMIT offset, size` 数据一多就要扫描再丢掉前面的行，生产上换成按 id 的游标分页。

### 规模往上走怎么改

前面这些设计都基于一个前提：单库、低频、数据量小。如果换成千万级书籍、借阅记录、峰值万级 QPS，这套单库行锁就顶不住了，同一本书的请求都会堆在行锁上排队，最后等到超时。下面写的是这种规模下的设计思路，代码里没有实现。

分层上说，网关负责路由、限流和鉴权；应用层做成无状态的，方便水平扩容；缓存用 Redis 集群；写操作走消息队列异步落库；数据层做读写分离、分库分表和冷热分离。书名作者的模糊查询交给 Elasticsearch，MySQL 只做主键点查和事务写入。

读路径分三级。请求先查应用内的 Caffeine，没有再查 Redis，最后才回源 DB。缓存空值防穿透，过期时间加个随机抖动防雪崩，热点 key 拆成几个后缀分摊到不同节点，避免单节点被打爆。书籍详情这种很少改的读多写少数据，光本地缓存就能挡掉大部分流量。

写路径把库存判断从数据库挪到 Redis。用一段 Lua 脚本把"查是否已借、扣库存、记流水"三步做成原子操作，同步路径只返回能不能借，借阅记录交给 MQ 消费者批量写库。用 Lua 是因为这三步必须一起成功或一起失败，拆成普通命令做，中间还是有竞态。代价是放弃强一致性：用户看到借阅成功的时候，数据库里可能还没这条记录。这里要补三件事，可靠消息（本地事务表加定时补偿，保证不丢消息）、幂等消费（消息带唯一 ID，重复投递不会重复插入）、定时对账（扫 Redis 和 DB 的差异自动修复）。当然如果业务不能接受这个时间差，比如要求借完立刻就能在"我的借阅"里看到，那就不能异步，得退回同步写库，优化方向改成分库分表。

Lua 脚本大概这样：

```lua
-- 判重 + 扣库存 + 记流水，三步在同一个脚本里
if redis.call('SISMEMBER', borrowedSet, memberId) then return 'ALREADY'
if redis.call('DECR', stockKey) < 0 then
    redis.call('INCR', stockKey)  -- 回滚
    return 'NO_STOCK'
end
redis.call('SADD', borrowedSet, memberId)
return 'OK'
```