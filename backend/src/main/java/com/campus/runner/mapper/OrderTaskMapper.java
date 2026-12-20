package com.campus.runner.mapper;

import com.campus.runner.entity.OrderTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单主表 order_task 的 MyBatis Mapper。
 */
@Mapper
public interface OrderTaskMapper {

    /**
     * 新增订单，自增主键回填到实体的 id 字段。
     */
    int insert(OrderTask orderTask);

    /**
     * 按主键查询订单。
     */
    OrderTask selectById(@Param("id") Long id);

    /**
     * 按主键查询订单并加行锁（SELECT ... FOR UPDATE），用于取消、确认、配送、评价等状态变更事务。
     */
    OrderTask selectByIdForUpdate(@Param("id") Long id);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(OrderTask orderTask);

    /**
     * 分页查询订单列表，按 create_time、id 倒序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<OrderTask> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计订单总数，配合 PageResult.total 使用。
     */
    long count();

    /**
     * 查询超过截止时间仍未接单/未开始配送的订单 ID。
     *
     * <p>截止时间为 {@code now - X}，因此 {@code expect_time < deadline} 等价于
     * 当前时间已超过 {@code expect_time + X}。
     *
     * @param deadline 截止时间
     * @param limit    单次扫描数量上限
     * @return 按 expect_time、id 升序排列的订单 ID 列表
     */
    List<Long> selectTimeoutOrderIds(@Param("deadline") LocalDateTime deadline,
                                     @Param("limit") int limit);

    /**
     * 查询接单大厅：仅返回进行中订单（PENDING/ACCEPTED/DELIVERING；接单后保留任务信息，
     * 双方确认完成后 DONE 及 REVIEWED 退出大厅），排除当前用户自己发布的订单，可按任务类型筛选。
     *
     * @param taskTypeId        任务类型 ID，可为 null
     * @param excludePublisherId 需要排除的发布者 ID（当前用户）
     * @param sortBy            排序字段：reward 或 time
     * @param sortOrder         排序方向：asc 或 desc
     * @param offset            偏移量，从 0 开始
     * @param limit             每页条数
     */
    List<OrderTask> selectHall(@Param("taskTypeId") Long taskTypeId,
                               @Param("excludePublisherId") Long excludePublisherId,
                               @Param("sortBy") String sortBy,
                               @Param("sortOrder") String sortOrder,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    /**
     * 统计接单大厅符合条件的订单总数。
     */
    long countHall(@Param("taskTypeId") Long taskTypeId, @Param("excludePublisherId") Long excludePublisherId);

    /**
     * 分页查询某个发布者发布的订单，可按状态筛选，按 create_time、id 倒序。
     */
    List<OrderTask> selectByPublisher(@Param("publisherId") Long publisherId,
                                      @Param("status") String status,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    /**
     * 统计某个发布者发布的订单总数。
     */
    long countByPublisher(@Param("publisherId") Long publisherId, @Param("status") String status);

    /**
     * 分页查询某个跑腿员接单的订单，可按状态筛选，按 create_time、id 倒序。
     */
    List<OrderTask> selectByRunner(@Param("runnerId") Long runnerId,
                                   @Param("status") String status,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 统计某个跑腿员接单的订单总数。
     */
    long countByRunner(@Param("runnerId") Long runnerId, @Param("status") String status);

    /**
     * 统计用户作为发布方或接单跑腿员的进行中订单数（PENDING / ACCEPTED / DELIVERING）。
     */
    long countActiveOrdersByUser(@Param("userId") Long userId);

    /**
     * 物理删除某用户作为发布方或接单跑腿员的全部订单；
     * 对应轨迹、评价和订单联系消息由数据库外键级联删除。
     */
    int deleteByParticipant(@Param("userId") Long userId);

    /**
     * 管理员全平台订单分页查询：可按状态、创建时间范围筛选，按 create_time、id 倒序。
     */
    List<OrderTask> selectAdminOrders(@Param("status") String status,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    /**
     * 统计管理员订单列表符合条件的总数。
     */
    long countAdminOrders(@Param("status") String status,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);

    /**
     * 抢单（乐观锁更新）。
     *
     * <p>仅当订单仍为 PENDING 且版本号与传入的 version 一致时，才写入 runner_id、
     * 把状态改为 ACCEPTED 并把 version 加 1。
     *
     * @param id       订单 ID
     * @param runnerId 接单跑腿员用户 ID
     * @param version  客户端/服务端读取到的版本号
     * @return 受影响行数；返回 0 表示订单已被抢或版本已变化，业务层应返回 409
     */
    int updateForGrab(@Param("id") Long id, @Param("runnerId") Long runnerId, @Param("version") Integer version);
}
