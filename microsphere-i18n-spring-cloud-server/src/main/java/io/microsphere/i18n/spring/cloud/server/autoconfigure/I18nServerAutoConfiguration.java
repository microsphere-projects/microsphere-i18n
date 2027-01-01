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
package io.microsphere.i18n.spring.cloud.server.autoconfigure;

import io.microsphere.i18n.CompositeServiceMessageSource;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.i18n.spring.PropertySourcesServiceMessageSource;
import io.microsphere.i18n.spring.boot.actuate.I18nEndpoint;
import io.microsphere.i18n.spring.boot.actuate.autoconfigure.I18nEndpointAutoConfiguration;
import io.microsphere.i18n.spring.boot.autoconfigure.I18nAutoConfiguration;
import io.microsphere.i18n.spring.boot.condition.ConditionalOnI18nAvailable;
import io.microsphere.i18n.spring.cloud.autoconfigure.I18nCloudAutoConfiguration;
import io.microsphere.i18n.spring.cloud.server.annotation.EnableI18nServer.Marker;
import io.microsphere.i18n.spring.cloud.server.controller.I18nServerController;
import io.microsphere.spring.boot.actuate.condition.ConditionalOnActuatorEndpointPresent;
import io.microsphere.spring.cloud.client.discovery.condition.ConditionalOnBlockingDiscoveryAvailable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.List;

import static io.microsphere.collection.Lists.ofList;
import static io.microsphere.spring.cloud.client.discovery.constants.DiscoveryClientConstants.COMMONS_CLIENT_AUTO_CONFIGURATION_CLASS_NAME;
import static java.util.Locale.ENGLISH;
import static java.util.Locale.getDefault;
import static java.util.stream.Collectors.toList;

/**
 * The Auto-Configuration Class for I18n Server that discovers services via {@link DiscoveryClient}
 * and builds {@link PropertySourcesServiceMessageSource} instances for each service.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Automatically imported via @EnableI18nServer
 *   // Creates a CompositeServiceMessageSource containing one
 *   // PropertySourcesServiceMessageSource per discovered service
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see PropertySourcesServiceMessageSource
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnI18nAvailable
@ConditionalOnBlockingDiscoveryAvailable
@ConditionalOnActuatorEndpointPresent
@ConditionalOnWebApplication
@ConditionalOnAvailableEndpoint(endpoint = I18nEndpoint.class)
@ConditionalOnBean(Marker.class)
@Import(I18nServerController.class)
@AutoConfigureAfter(name = {
        COMMONS_CLIENT_AUTO_CONFIGURATION_CLASS_NAME
}, value = {
        I18nAutoConfiguration.class,
        I18nEndpointAutoConfiguration.class,
        I18nCloudAutoConfiguration.class
})
public class I18nServerAutoConfiguration {

    /**
     * The bean name of {@link #lazyCompositeServiceMessageSource()}
     */
    public static final String LAZY_COMPOSITE_SERVICEMESSAGE_SOURCE_BEAN_NAME = "lazyCompositeServiceMessageSource";

    @Autowired
    private ConfigurableEnvironment environment;

    @Autowired
    private DiscoveryClient discoveryClient;

    /**
     * Creates a lazy {@link CompositeServiceMessageSource} bean populated on application start.
     *
     * @return an empty {@link CompositeServiceMessageSource}
     */
    @Lazy
    @Bean(name = LAZY_COMPOSITE_SERVICEMESSAGE_SOURCE_BEAN_NAME)
    public CompositeServiceMessageSource lazyCompositeServiceMessageSource() {
        return new CompositeServiceMessageSource();
    }

    @EventListener(ApplicationStartedEvent.class)
    public void onApplicationStartedEvent(ApplicationStartedEvent event) {
        ConfigurableApplicationContext context = event.getApplicationContext();
        CompositeServiceMessageSource lazyCompositeServiceMessageSource =
                context.getBean(LAZY_COMPOSITE_SERVICEMESSAGE_SOURCE_BEAN_NAME, CompositeServiceMessageSource.class);
        List<String> services = discoveryClient.getServices();
        List<ServiceMessageSource> serviceMessageSources = services.stream()
                .map(this::buildServiceMessageSource)
                .collect(toList());
        lazyCompositeServiceMessageSource.setServiceMessageSources(serviceMessageSources);
    }

    private ServiceMessageSource buildServiceMessageSource(String service) {
        PropertySourcesServiceMessageSource serviceMessageSource = new PropertySourcesServiceMessageSource(service);
        serviceMessageSource.setEnvironment(environment);
        // Use the JVM default locale as the default locale and support English additionally
        serviceMessageSource.setDefaultLocale(getDefault());
        serviceMessageSource.setSupportedLocales(ofList(getDefault(), ENGLISH));
        serviceMessageSource.init();
        return serviceMessageSource;
    }
}
