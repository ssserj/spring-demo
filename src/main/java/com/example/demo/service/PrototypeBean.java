/*
 * Copyright 2014-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.demo.service;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

/**
 * Date: 15.11.2025 20:36
 *
 * @author Sergey S. Sergeev
 */
@Service
@Scope("prototype")
@Slf4j
public class PrototypeBean implements BeanFactoryAware {
    @Getter
    private final String name;
    protected SingletonBean singletonBean;
    protected BeanFactory beanFactory;

    public PrototypeBean(String name) {
        this.name = name;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) {
        log.info("PrototypeBean is called with name " + name);
        this.beanFactory = beanFactory;
    }

    @Autowired
    public void setSingletonBean(SingletonBean singletonBean) {
        this.singletonBean = singletonBean;
    }

    public void process() {
        System.out.println("PrototypeBean is called with name " + name);
        System.out.println("PrototypeBean is called by beanFactory at " + this.beanFactory.getBean(SingletonBean.class).getTime());
        System.out.println("PrototypeBean is called by singletonBean at " + singletonBean.getTime());
    }
}
