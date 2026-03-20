package com.asiainfo.yaqxfw.config;

import cn.hutool.core.collection.CollectionUtil;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.microsoft.sqlserver.jdbc.SQLServerException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @description:
 * @author Shi
 * @date 2024/8/21 17:36
 * @version 1.0
*/
public class JDBCUtil {

    static Connection conn = null;
    private static final String url = "jdbc:sqlserver://10.201.149.27:1433;DatabaseName=CAWSAnyWhereServer";
    private static final String userName = "sa";
    private static final String password = "yaanhp***56287";//yaanhp*

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(url,userName,password);
        } catch (Exception e) {
            e.printStackTrace();
            throw new MyRuntimeException("远程连接H数据库失败",500);
        }
    }

    /**
     * 执行 SQL 语句并返回查询结果或操作结果。
     *
     * @param <T>    泛型类型
     * @param sql    SQL 语句
     * @param clazz  对应实体类的 Class 对象
     * @param params 参数列表
     * @return 查询结果或操作结果
     */
    public static <T> List<T> execute(String sql, Class<T> clazz, List<Object> params) {
        PreparedStatement pst = null;
        ResultSet rs = null;
        List<T> resultList = new ArrayList<>();

        try {
            pst = conn.prepareStatement(sql);
            for (int i = 1; i <= params.size(); i++) {
                pst.setObject(i, params.get(i - 1));
            }

            String operate = sql.trim().substring(0, 6);
            if (operate.equalsIgnoreCase("select")) {
                rs = pst.executeQuery();
                try {
                    resultList = getBeans(rs, clazz);
                    if(CollectionUtil.isEmpty(resultList)){
                        throw new MyRuntimeException("查询为空！"+pst, 500);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new MyRuntimeException("暂无景区实况数据！", 500);
                }
            } else {
                int rowsAffected = pst.executeUpdate();
                // 如果需要返回受影响的行数，可以在这里处理
                // 例如：resultList.add(Integer.valueOf(rowsAffected));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pst != null) {
                    pst.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return resultList;
    }

    /**
     * 从 ResultSet 中获取实体对象列表。
     *
     * @param <T>      泛型类型
     * @param resultSet 结果集
     * @param clazz     对应实体类的 Class 对象
     * @return 实体对象列表
     * @throws SQLException 如果处理结果集时发生错误
     */
    private static <T> List<T> getBeans(ResultSet resultSet, Class<T> clazz) throws Exception {
        List<T> list = new ArrayList<>();
        Field[] fields = clazz.getDeclaredFields();
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        // 获取公共无参构造函数
        Constructor<T> constructor = clazz.getConstructor();
        constructor.setAccessible(true); // 确保可以访问

        while (resultSet.next()) {
            T obj = constructor.newInstance(); // 使用 Constructor 创建实例
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                Object value = resultSet.getObject(columnName);
                Field field = getFieldByName(fields, columnName);
                if (field != null) {
                    field.setAccessible(true);
                    field.set(obj, value);
                }
            }
            list.add(obj);
        }

        return list;
    }

    /**
     * 根据名称获取 Field。
     *
     * @param fields 字段数组
     * @param name   字段名称
     * @return 匹配的 Field 或 null
     */
    private static Field getFieldByName(Field[] fields, String name) {
        for (Field field : fields) {
            if (field.getName().equals(name)) {
                return field;
            }
        }
        return null;
    }

}
