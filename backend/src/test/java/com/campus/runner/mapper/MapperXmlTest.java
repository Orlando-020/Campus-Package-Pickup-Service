package com.campus.runner.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class MapperXmlTest {

    private static final String[] MAPPER_RESOURCES = {
            "mapper/SysUserMapper.xml",
            "mapper/TaskTypeMapper.xml",
            "mapper/OrderTaskMapper.xml",
            "mapper/OrderTrackMapper.xml",
            "mapper/ReviewMapper.xml",
            "mapper/ContactMessageMapper.xml",
            "mapper/StatsMapper.xml"
    };

    private static final String[] MAPPER_NAMES = {
            "SysUserMapper",
            "TaskTypeMapper",
            "OrderTaskMapper",
            "OrderTrackMapper",
            "ReviewMapper"
    };

    @Test
    void allMapperXmlFilesShouldParseAndRegisterBaseStatements() throws Exception {
        Configuration configuration = new Configuration();
        configuration.getTypeAliasRegistry().registerAliases("com.campus.runner.entity");

        for (String resource : MAPPER_RESOURCES) {
            try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
                XMLMapperBuilder builder = new XMLMapperBuilder(
                        inputStream, configuration, resource, configuration.getSqlFragments());
                builder.parse();
            }
        }

        for (String mapperName : MAPPER_NAMES) {
            String namespace = "com.campus.runner.mapper." + mapperName;
            assertThat(configuration.hasStatement(namespace + ".insert")).isTrue();
            assertThat(configuration.hasStatement(namespace + ".selectById")).isTrue();
            assertThat(configuration.hasStatement(namespace + ".updateById")).isTrue();
            assertThat(configuration.hasStatement(namespace + ".selectList")).isTrue();
            assertThat(configuration.hasStatement(namespace + ".count")).isTrue();
        }
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.selectByUsername")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.addCreditScore")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.selectByIdForUpdate")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.selectAdminUserList")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.countAdminUserList")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.selectPendingRunners")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.SysUserMapper.deleteById")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.TaskTypeMapper.selectEnabledList")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.selectByIdForUpdate")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.selectHall")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.countHall")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.selectByPublisher")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.countByPublisher")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.selectByRunner")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.countByRunner")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.selectAdminOrders")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.countAdminOrders")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.updateForGrab")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTaskMapper.deleteByParticipant")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.OrderTrackMapper.selectByOrderId")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ReviewMapper.selectByOrderId")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ReviewMapper.selectByOrderAndReviewer")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ReviewMapper.deleteByUser")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ContactMessageMapper.selectByUser")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ContactMessageMapper.selectAdminList")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.ContactMessageMapper.reply")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.StatsMapper.selectOverview")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.StatsMapper.selectTaskTypeDist")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.StatsMapper.selectDailyOrderCounts")).isTrue();
        assertThat(configuration.hasStatement("com.campus.runner.mapper.StatsMapper.selectRunnerRank")).isTrue();
        assertThat(configuration.getMapperRegistry().hasMapper(OrderTaskMapper.class)).isTrue();
        assertThat(configuration.getMapperRegistry().hasMapper(StatsMapper.class)).isTrue();
    }
}
