package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.config.BeanScopeDemo;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final ApplicationContext applicationContext;

    public DebugController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @GetMapping("/scopes")
    public Map<String, Object> testBeanScopes() {
        Map<String, Object> result = new HashMap<>();

        // Singleton - same instance every time
        BeanScopeDemo.SingletonBean singleton1 = applicationContext.getBean(BeanScopeDemo.SingletonBean.class);
        BeanScopeDemo.SingletonBean singleton2 = applicationContext.getBean(BeanScopeDemo.SingletonBean.class);

        result.put("singleton_first_call", singleton1.getId());
        result.put("singleton_second_call", singleton2.getId());
        result.put("singleton_same_instance", singleton1.getId().equals(singleton2.getId()));

        // Prototype - new instance every time
        BeanScopeDemo.PrototypeBean prototype1 = applicationContext.getBean(BeanScopeDemo.PrototypeBean.class);
        BeanScopeDemo.PrototypeBean prototype2 = applicationContext.getBean(BeanScopeDemo.PrototypeBean.class);

        result.put("prototype_first_call", prototype1.getId());
        result.put("prototype_second_call", prototype2.getId());
        result.put("prototype_different_instance", !prototype1.getId().equals(prototype2.getId()));

        // Request scoped - same instance per HTTP request
        BeanScopeDemo.RequestScopedBean request1 = applicationContext.getBean(BeanScopeDemo.RequestScopedBean.class);
        BeanScopeDemo.RequestScopedBean request2 = applicationContext.getBean(BeanScopeDemo.RequestScopedBean.class);

        result.put("request_scoped_first_call", request1.getId());
        result.put("request_scoped_second_call", request2.getId());
        result.put("request_scoped_same_within_request", request1.getId().equals(request2.getId()));

        return result;
    }
}
