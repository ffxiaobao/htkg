package com.htkg.htkgbackend.config;

import com.htkg.htkgbackend.util.MyEncryptUtil;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.datasource.druid")
public class DataSourceProperties {
    private static String url;
    private static String username;
    private static String password;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        DataSourceProperties.url = url;
    }

    public static String getStaticUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        DataSourceProperties.username = username;
    }

    public static String getStaticUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        DataSourceProperties.password = MyEncryptUtil.decrypt(password);
    }

    public static String getStaticPassword() {
        return password;
    }
}
