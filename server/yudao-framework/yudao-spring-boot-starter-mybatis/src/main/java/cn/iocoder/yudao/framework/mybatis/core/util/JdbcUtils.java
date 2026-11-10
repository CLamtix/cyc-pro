package cn.iocoder.yudao.framework.mybatis.core.util;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.mybatis.core.enums.DbTypeEnum;
import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.ds.ItemDataSource;
import com.baomidou.mybatisplus.annotation.DbType;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JDBC 工具类
 *
 * @author 芋道源码
 */
public class JdbcUtils {

    /**
     * 数据源对应的数据库类型缓存。
     * 类型在运行期不变，命中后不再向连接池申请连接。
     */
    private static final Map<DataSource, DbType> DB_TYPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 判断连接是否正确
     *
     * @param url      数据源连接
     * @param username 账号
     * @param password 密码
     * @return 是否正确
     */
    public static boolean isConnectionOK(String url, String username, String password) {
        try (Connection ignored = DriverManager.getConnection(url, username, password)) {
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * 获得 URL 对应的 DB 类型
     *
     * @param url URL
     * @return DB 类型
     */
    public static DbType getDbType(String url) {
        return com.baomidou.mybatisplus.extension.toolkit.JdbcUtils.getDbType(url);
    }

    /**
     * 获得当前数据源对应的 DB 类型。
     * 优先读缓存；未命中时用数据源上已配置的 JDBC URL 解析，连接池耗尽时也不再申请连接。
     *
     * @return DB 类型
     */
    public static DbType getDbType() {
        DataSource dataSource = obtainDataSource();
        DbType dbType = DB_TYPE_CACHE.get(dataSource);
        if (dbType != null) {
            return dbType;
        }
        dbType = resolveDbType(dataSource);
        if (dbType != null) {
            DB_TYPE_CACHE.put(dataSource, dbType);
        }
        return dbType;
    }

    /**
     * 取得当前要使用的数据源。存在动态数据源时按当前上下文选择，否则使用容器中的数据源。
     */
    private static DataSource obtainDataSource() {
        try {
            DynamicRoutingDataSource dynamicRoutingDataSource = SpringUtils.getBean(DynamicRoutingDataSource.class);
            return dynamicRoutingDataSource.determineDataSource();
        } catch (NoSuchBeanDefinitionException ex) {
            return SpringUtils.getBean(DataSource.class);
        }
    }

    /**
     * 解析数据库类型。优先使用数据源配置中的 JDBC URL，不占用连接；
     * URL 无法识别时，再通过连接元数据解析。
     */
    private static DbType resolveDbType(DataSource dataSource) {
        String jdbcUrl = resolveJdbcUrl(dataSource);
        if (StringUtils.hasText(jdbcUrl)) {
            DbType dbType = normalizeDbType(getDbType(jdbcUrl));
            if (dbType != null && dbType != DbType.OTHER) {
                return dbType;
            }
        }
        return resolveDbTypeByConnection(dataSource);
    }

    /**
     * 华为 openGauss 的产品名与 PostgreSQL 相同，方言按 PostgreSQL 处理。
     */
    private static DbType normalizeDbType(DbType dbType) {
        if (dbType == DbType.OPENGAUSS) {
            return DbType.POSTGRE_SQL;
        }
        return dbType;
    }

    /**
     * 从数据源配置读取 JDBC URL，不向连接池借连接。
     */
    private static String resolveJdbcUrl(DataSource dataSource) {
        DataSource target = dataSource;
        if (dataSource instanceof ItemDataSource itemDataSource && itemDataSource.getRealDataSource() != null) {
            target = itemDataSource.getRealDataSource();
        }
        if (target instanceof DruidDataSource druidDataSource) {
            return druidDataSource.getUrl();
        }
        return null;
    }

    /**
     * 通过连接元数据解析数据库类型。仅在 JDBC URL 无法识别时使用。
     */
    private static DbType resolveDbTypeByConnection(DataSource dataSource) {
        try (Connection conn = dataSource.getConnection()) {
            return DbTypeEnum.find(conn.getMetaData().getDatabaseProductName());
        } catch (SQLException ex) {
            throw new IllegalArgumentException(ex.getMessage());
        }
    }

    /**
     * 判断 JDBC 连接是否为 SQLServer 数据库
     *
     * @param url JDBC 连接
     * @return 是否为 SQLServer 数据库
     */
    public static boolean isSQLServer(String url) {
        DbType dbType = getDbType(url);
        return isSQLServer(dbType);
    }

    /**
     * 判断 JDBC 连接是否为 SQLServer 数据库
     *
     * @param dbType DB 类型
     * @return 是否为 SQLServer 数据库
     */
    public static boolean isSQLServer(DbType dbType) {
        return ObjectUtils.equalsAny(dbType, DbType.SQL_SERVER, DbType.SQL_SERVER2005);
    }

}
