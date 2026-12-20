package com.campus.runner.mapper;

import com.campus.runner.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户表 sys_user 的 MyBatis Mapper。
 */
@Mapper
public interface SysUserMapper {

    /**
     * 新增用户，自增主键回填到实体的 id 字段。
     */
    int insert(SysUser user);

    /**
     * 按主键查询用户。
     */
    SysUser selectById(@Param("id") Long id);

    /**
     * 按主键查询用户并加行锁（SELECT ... FOR UPDATE），用于管理员调整状态、角色和审核认证。
     */
    SysUser selectByIdForUpdate(@Param("id") Long id);

    /**
     * 按登录账号查询用户，用于登录和注册时的用户名唯一性校验。
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(SysUser user);

    /**
     * 原子增减用户信誉分，结果限制在 0～100；delta 为 score - 3。
     */
    int addCreditScore(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 注销账户：保留用户行及其历史数据引用，清除联系方式、头像、昵称和原用户名，
     * 写入随机密码摘要，并把账号标记为禁用和已注销。
     *
     * @return 受影响行数；0 表示账号已注销或不存在
     */
    int softDeleteAccount(@Param("id") Long id,
                          @Param("anonymousUsername") String anonymousUsername,
                          @Param("encodedPassword") String encodedPassword);

    /**
     * 管理员用户分页查询：可按角色精确筛选、按用户名关键字模糊筛选，按 id 倒序。
     */
    List<SysUser> selectAdminUserList(@Param("role") String role,
                                      @Param("username") String username,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    /**
     * 统计管理员用户列表符合条件的总数。
     */
    long countAdminUserList(@Param("role") String role, @Param("username") String username);

    /**
     * 查询待审核跑腿员（cert_status=1），按更新时间、id 升序。
     */
    List<SysUser> selectPendingRunners();

    /**
     * 分页查询用户列表，按 id 倒序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<SysUser> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计用户总数，配合 PageResult.total 使用。
     */
    long count();
}
