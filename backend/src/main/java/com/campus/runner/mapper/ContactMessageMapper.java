package com.campus.runner.mapper;

import com.campus.runner.entity.ContactMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 联系管理员消息表 contact_message 的 MyBatis Mapper。
 */
@Mapper
public interface ContactMessageMapper {

    int insert(ContactMessage message);

    ContactMessage selectById(@Param("id") Long id);

    /**
     * 查询当前用户自己的留言，可按关联订单筛选，按留言时间倒序。
     */
    List<ContactMessage> selectByUser(@Param("userId") Long userId,
                                      @Param("orderId") Long orderId);

    /**
     * 管理员分页查询联系消息，可按处理状态筛选；待回复消息优先展示。
     */
    List<ContactMessage> selectAdminList(@Param("status") String status,
                                         @Param("offset") int offset,
                                         @Param("limit") int limit);

    long countAdminList(@Param("status") String status);

    /**
     * 管理员回复留言并置为 REPLIED。
     */
    int reply(@Param("id") Long id,
              @Param("reply") String reply,
              @Param("adminId") Long adminId);

    /**
     * 注销账户时删除该用户发出的全部联系消息。
     */
    int deleteByUser(@Param("userId") Long userId);
}
