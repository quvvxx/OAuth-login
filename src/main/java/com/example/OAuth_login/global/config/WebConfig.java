package com.example.OAuth_login.global.config;

import com.example.OAuth_login.domain.user.enums.Provider;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, Provider.class,
                source -> Provider.valueOf(source.trim().toUpperCase(Locale.ROOT)));
    }
}
