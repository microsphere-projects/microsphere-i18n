/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.microsphere.i18n.spring;

import io.microsphere.i18n.AbstractServiceMessageSource;
import io.microsphere.i18n.CompositeServiceMessageSource;
import io.microsphere.i18n.ReloadableResourceServiceMessageSource;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.logging.Logger;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

import java.util.ArrayList;
import java.util.List;

import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.spring.beans.BeanUtils.getSortedBeans;

/**
 * The delegating {@link ServiceMessageSource} class composited by Spring {@link ServiceMessageSource} beans.
 * Registered as the primary {@link ServiceMessageSource} bean and auto-discovers all other
 * {@link ServiceMessageSource} beans in the {@link BeanFactory}.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Automatically configured via @EnableI18n
 *   @EnableI18n(sources = {"common", "test"})
 *   public class AppConfig { }
 *   // The DelegatingServiceMessageSource is registered as "serviceMessageSource" bean
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see AbstractServiceMessageSource
 * @see ServiceMessageSource
 * @since 1.0.0
 */
public class DelegatingServiceMessageSource extends CompositeServiceMessageSource
        implements ReloadableResourceServiceMessageSource, InitializingBean, DisposableBean, BeanFactoryAware {

    private static final Logger logger = getLogger(DelegatingServiceMessageSource.class);

    private BeanFactory beanFactory;

    @Override
    public void afterPropertiesSet() {
        super.init();
        this.setServiceMessageSources(findServiceMessageSourceBeans());
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    @Override
    public void destroy() {
        super.destroy();
    }

    private List<ServiceMessageSource> findServiceMessageSourceBeans() {
        List<ServiceMessageSource> serviceMessageSources = new ArrayList<>(getSortedBeans(this.beanFactory, ServiceMessageSource.class));
        serviceMessageSources.remove(this);
        if (logger.isTraceEnabled()) {
            logger.trace("Initializes the ServiceMessageSource Bean list: {}", serviceMessageSources);
        }
        return serviceMessageSources;
    }

}
