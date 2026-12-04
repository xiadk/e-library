package com.example.elibrary.mapper;

import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.dto.BorrowRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 借阅记录表的数据访问接口，SQL 在 resources/mapper/BorrowRecordMapper.xml。
 *
 * @author xiadk
 */
public interface BorrowRecordMapper {

    /**
     * 按主键查询借阅记录。
     *
     * @param id 借阅记录 ID
     * @return 借阅记录，不存在时返回 null
     */
    BorrowRecord selectById(@Param("id") Long id);

    /**
     * 查询某人对某本书当前在借的记录。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     * @return 在借记录，没有则返回 null
     */
    BorrowRecord selectActiveByBookAndMember(@Param("bookId") Long bookId,
                                             @Param("memberId") String memberId);

    /**
     * 查询某人对某本书最近的一条借阅记录，不限状态。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     * @return 最近一条记录，没有则返回 null
     */
    BorrowRecord selectLatestByBookAndMember(@Param("bookId") Long bookId,
                                             @Param("memberId") String memberId);

    /**
     * 查询某人的借阅记录，关联书籍信息。
     *
     * @param memberId   读者标识
     * @param onlyActive 为 true 时只返回在借记录
     * @return 按借出时间倒序的记录列表
     */
    List<BorrowRecordVO> selectByMember(@Param("memberId") String memberId,
                                       @Param("onlyActive") boolean onlyActive);

    /**
     * 插入一条借阅记录，自增主键回填到入参 record 的 id 字段。
     *
     * @param record 待写入的借阅记录
     * @return 影响行数
     */
    int insert(BorrowRecord record);

    /**
     * 把记录标记为已归还，带状态条件保证重复调用不会重复更新。
     *
     * @param id 借阅记录 ID
     * @return 影响行数，0 表示记录已归还或不存在
     */
    int markReturned(@Param("id") Long id);
}
