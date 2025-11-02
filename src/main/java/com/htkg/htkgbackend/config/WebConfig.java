package com.htkg.htkgbackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.support.WebBindingInitializer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public WebBindingInitializer webBindingInitializer() {
        return new SafeWebBindingInitializer();
    }

    // 如果SafeWebBindingInitializer是内部类或需要在此处定义
    public static class SafeWebBindingInitializer implements WebBindingInitializer {
        @Override
        public void initBinder(WebDataBinder binder) {
            // 自定义绑定初始化逻辑
            binder.setDisallowedFields("isAdmin");
        }
    }
}
