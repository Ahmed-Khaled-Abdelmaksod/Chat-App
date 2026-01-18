package gov.iti.jets.provider;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DataSourceProvider {

    private static final MysqlDataSource mysqlDataSource;

    static {
        Properties info = new Properties();
        try (InputStream in =
                 DataSourceProvider.class.getResourceAsStream("/info.properties")) {
            info.load(in);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        String url = info.getProperty("url");
        String user = info.getProperty("user");
        String password = info.getProperty("password");

        mysqlDataSource = new MysqlDataSource();
        mysqlDataSource.setUrl(url);
        mysqlDataSource.setUser(user);
        mysqlDataSource.setPassword(password);
    }

    public static DataSource getMysqlDataSource() {
        return mysqlDataSource;
    }
}
