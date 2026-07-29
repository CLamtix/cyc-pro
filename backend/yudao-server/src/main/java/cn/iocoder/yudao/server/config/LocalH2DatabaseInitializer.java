package cn.iocoder.yudao.server.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * local 环境：文件型 H2 首次空库时执行建表 + 基础数据脚本，之后重启跳过。
 * <p>
 * 重置本地库：删除项目下的 {@code ./data/} 目录后重启即可。
 */
@Slf4j
@Component
@Profile("local")
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class LocalH2DatabaseInitializer implements InitializingBean {

    private static final String SCRIPT_PATH = "sql/h2/schema-and-data.sql";
    private static final String DETECT_TABLE = "system_users";

    private final DataSource dataSource;
    private final Environment environment;

    @Override
    public void afterPropertiesSet() {
        String url = environment.getProperty("spring.datasource.dynamic.datasource.master.url");
        if (!StringUtils.hasText(url) || !url.startsWith("jdbc:h2:")) {
            log.info("[LocalH2DatabaseInitializer] master 非 H2，跳过初始化");
            return;
        }
        try (Connection connection = dataSource.getConnection()) {
            if (tableExists(connection, DETECT_TABLE)) {
                log.info("[LocalH2DatabaseInitializer] 已检测到表 {}，跳过 H2 初始化", DETECT_TABLE);
                return;
            }
            log.info("[LocalH2DatabaseInitializer] 空库，开始执行 {}", SCRIPT_PATH);
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource(SCRIPT_PATH));
            populator.setContinueOnError(false);
            populator.setSeparator(";");
            populator.populate(connection);
            log.info("[LocalH2DatabaseInitializer] H2 初始化完成");
        } catch (Exception ex) {
            throw new IllegalStateException("local 环境 H2 初始化失败，请检查 " + SCRIPT_PATH
                    + "；也可删除 ./data/ 后重试", ex);
        }
    }

    private static boolean tableExists(Connection connection, String tableName) throws Exception {
        // DATABASE_TO_UPPER=false 时表名保持小写；同时兼容默认大写
        try (ResultSet rs = connection.getMetaData().getTables(null, null, tableName, new String[]{"TABLE"})) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = connection.getMetaData().getTables(null, null, tableName.toUpperCase(), new String[]{"TABLE"})) {
            if (rs.next()) {
                return true;
            }
        }
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE LOWER(TABLE_NAME) = LOWER('"
                             + tableName + "')")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

}
