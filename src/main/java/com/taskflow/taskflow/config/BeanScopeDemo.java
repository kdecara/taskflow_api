package com.taskflow.taskflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

@Configuration
public class BeanScopeDemo {

    @Bean
    @Scope("singleton") // Default scope
    public SingletonBean singletonBean() {
        return new SingletonBean();
    }

    @Bean
    @Scope("prototype")
    public PrototypeBean prototypeBean() {
        return new PrototypeBean();
    }

    @Bean
    @Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = org.springframework.context.annotation.ScopedProxyMode.TARGET_CLASS)
    public RequestScopedBean requestScopedBean() {
        return new RequestScopedBean();
    }

    public static class SingletonBean {
        private final String id = UUID.randomUUID().toString();

        public String getId() {
            return id;
        }
    }

    public static class PrototypeBean {
        private final String id = UUID.randomUUID().toString();

        public String getId() {
            return id;
        }
    }

    public static class RequestScopedBean {
        private final String id = UUID.randomUUID().toString();

        public String getId() {
            return id;
        }
    }
}
