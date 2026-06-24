package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.util.Locale;

@Configuration
public class BaseConfig implements WebMvcConfigurer {

    @Bean
    public ModelMapper modelMapper(){
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setAmbiguityIgnored(true);

        modelMapper.createTypeMap(Order.class, OrderDTO.class).addMappings(mapper -> {
            mapper.map(src -> src.getClient().getEmail(), OrderDTO::setClientEmail);
            mapper.map(src -> src.getEmployee().getEmail(), OrderDTO::setEmployeeEmail);
        });

        modelMapper.emptyTypeMap(OrderDTO.class, Order.class).addMappings(mapper -> {
            mapper.skip(Order::setClient);
            mapper.skip(Order::setEmployee);
            mapper.skip(Order::setBookItems);
        }).implicitMappings();

        modelMapper.createTypeMap(BookItem.class, BookItemDTO.class).addMappings(mapper ->
                mapper.map(src -> src.getBook().getName(), BookItemDTO::setBookName));

        modelMapper.emptyTypeMap(BookItemDTO.class, BookItem.class).addMappings(mapper -> {
            mapper.skip(BookItem::setBook);
            mapper.skip(BookItem::setOrder);
        }).implicitMappings();

        return modelMapper;
    }

    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver localeResolver = new SessionLocaleResolver();
        localeResolver.setDefaultLocale(Locale.ENGLISH);
        return localeResolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor localeChangeInterceptor = new LocaleChangeInterceptor();
        localeChangeInterceptor.setParamName("lang");
        return localeChangeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/favicon.ico")
                .addResourceLocations("classpath:/static/");
    }
}
