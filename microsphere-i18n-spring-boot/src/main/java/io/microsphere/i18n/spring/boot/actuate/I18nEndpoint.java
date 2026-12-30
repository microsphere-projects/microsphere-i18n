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
package io.microsphere.i18n.spring.boot.actuate;

import io.microsphere.annotation.Nonnull;
import io.microsphere.i18n.AbstractResourceServiceMessageSource;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.i18n.spring.PropertySourcesServiceMessageSource;
import io.microsphere.logging.Logger;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

import static io.microsphere.collection.ListUtils.first;
import static io.microsphere.collection.ListUtils.newArrayList;
import static io.microsphere.collection.MapUtils.newFixedLinkedHashMap;
import static io.microsphere.collection.MapUtils.ofMap;
import static io.microsphere.constants.SeparatorConstants.LINE_SEPARATOR;
import static io.microsphere.constants.SymbolConstants.EQUAL;
import static io.microsphere.i18n.spring.PropertySourcesServiceMessageSource.findAllPropertySourcesServiceMessageSources;
import static io.microsphere.i18n.spring.util.I18nBeanUtils.getServiceMessageSource;
import static io.microsphere.i18n.util.I18nUtils.findAllServiceMessageSources;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static java.util.Collections.emptyMap;
import static java.util.Collections.singleton;

/**
 * I18n Spring Boot Actuator Endpoint providing read and write operations
 * for internationalized messages.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Access via Spring Boot Actuator:
 *   // GET /actuator/i18n              - List all messages
 *   // GET /actuator/i18n/{code}       - Get message by code
 *   // POST /actuator/i18n             - Add a new message
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
@Endpoint(id = "i18n")
public class I18nEndpoint {

    private static final Logger logger = getLogger(I18nEndpoint.class);

    public static final String PROPERTY_SOURCE_NAME = "i18nEndpointPropertySource";

    private ServiceMessageSource primaryServiceMessageSource;

    private List<AbstractResourceServiceMessageSource> resourceServiceMessageSources;

    private ConfigurableEnvironment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReadyEvent(ApplicationReadyEvent event) {
        init(event.getApplicationContext());
    }

    private void init(ConfigurableApplicationContext context) {
        this.primaryServiceMessageSource = getServiceMessageSource(context);
        this.resourceServiceMessageSources = findAllServiceMessageSources(this.primaryServiceMessageSource, AbstractResourceServiceMessageSource.class);
        this.environment = context.getEnvironment();
    }

    /**
     * List all localized resource messages:
     * <pre>{@code
     * {
     *  "test.i18n_messages_zh.properties": {
     *  },
     *  "META-INF/i18n/test/i18n_messages_zh_CN.properties": {
     *  "test.a": "测试-a",
     *  "test.hello": "您好,{}"
     *  },
     *  "META-INF/i18n/test/i18n_messages_en.properties": {
     *  "test.a": "test-a",
     *  "test.hello": "Hello,{}"
     *  },
     *  "META-INF/i18n/common/i18n_messages_zh_CN.properties": {
     *  "common.a": "a"
     *  }
     * }
     * }</pre>
     *
     * @return non-null
     */
    @Nonnull
    @ReadOperation
    public Map<String, Map<String, String>> invoke() {
        List<AbstractResourceServiceMessageSource> resourceServiceMessageSources = this.resourceServiceMessageSources;
        int size = resourceServiceMessageSources.size();
        Map<String, Map<String, String>> allLocalizedResourceMessages = newFixedLinkedHashMap(size);
        for (int i = 0; i < size; i++) {
            AbstractResourceServiceMessageSource resourceServiceMessageSource = resourceServiceMessageSources.get(i);
            Map<String, Map<String, String>> localizedResourceMessages = resourceServiceMessageSource.getLocalizedResourceMessages();
            allLocalizedResourceMessages.putAll(localizedResourceMessages);
        }
        return allLocalizedResourceMessages;
    }

    /**
     * Get the list of messages by the specified code in all supported {@link Locale locales}:
     * <pre>{@code
     * [
     * {
     * "code": "a",
     * "locale": "en",
     * "source": "common",
     * "resource": "common.i18n_messages_en.properties",
     * "message": null
     * },
     * {
     * "code": "a",
     * "locale": "zh_CN",
     * "source": "common",
     * "resource": "common.i18n_messages_zh_CN.properties",
     * "message": null
     * },
     * {
     * "code": "a",
     * "locale": "zh",
     * "source": "common",
     * "resource": "common.i18n_messages_zh.properties",
     * "message": null
     * },
     * {
     * "code": "a",
     * "locale": "en",
     * "source": "common",
     * "resource": "META-INF\/i18n\/common\/i18n_messages_en.properties",
     * "message": "a"
     * },
     * {
     * "code": "a",
     * "locale": "zh_CN",
     * "source": "common",
     * "resource": "META-INF\/i18n\/common\/i18n_messages_zh_CN.properties",
     * "message": "啊"
     * },
     * {
     * "code": "a",
     * "locale": "zh",
     * "source": "common",
     * "resource": "META-INF\/i18n\/common\/i18n_messages_zh.properties",
     * "message": null
     * }
     * ]
     * }</pre>
     *
     * @param code the message code
     * @return non-null
     */
    @Nonnull
    @ReadOperation
    public List<Map<String, String>> getMessage(@Selector String code) {
        return getMessage(code, null);
    }

    /**
     * Get the list of messages by the specified code and {@link Locale locale}.
     * For an instance of {@link Locale#SIMPLIFIED_CHINESE simplified Chinese}:
     * <pre>{@code
     * [
     * {
     * "code": "a",
     * "locale": "zh_CN",
     * "source": "common",
     * "resource": "common.i18n_messages_zh_CN.properties",
     * "message": null
     * },
     * {
     * "code": "a",
     * "locale": "zh",
     * "source": "common",
     * "resource": "common.i18n_messages_zh.properties",
     * "message": null
     * },
     * {
     * "code": "a",
     * "locale": "zh_CN",
     * "source": "common",
     * "resource": "META-INF\/i18n\/common\/i18n_messages_zh_CN.properties",
     * "message": "啊"
     * },
     * {
     * "code": "a",
     * "locale": "zh",
     * "source": "common",
     * "resource": "META-INF\/i18n\/common\/i18n_messages_zh.properties",
     * "message": null
     * }
     * ]
     * }</pre>
     *
     * @param code the message code
     * @return non-null
     */
    @ReadOperation
    public List<Map<String, String>> getMessage(@Selector String code, @Selector Locale locale) {
        Set<Locale> supportedLocales = getSupportedLocales(locale);
        int size = resourceServiceMessageSources.size();

        List<Map<String, String>> messageMaps = newArrayList(size * supportedLocales.size());

        List<AbstractResourceServiceMessageSource> resourceServiceMessageSources = this.resourceServiceMessageSources;
        for (int i = 0; i < size; i++) {
            AbstractResourceServiceMessageSource resourceServiceMessageSource = resourceServiceMessageSources.get(i);
            for (Locale supportedLocale : supportedLocales) {
                String source = resourceServiceMessageSource.getSource();
                String resource = resourceServiceMessageSource.getResource(supportedLocale);
                String message = resourceServiceMessageSource.getMessage(code, supportedLocale);

                Map<String, String> messageMap = ofMap(
                        "code", code,
                        "locale", supportedLocale.toString(),
                        "source", source,
                        "resource", resource,
                        "message", message
                );
                messageMaps.add(messageMap);
            }
        }
        return messageMaps;
    }

    /**
     * Add a new message to the specified source, {@link Locale locale}, and code.
     *
     * @param source  the {@link PropertySourcesServiceMessageSource#getSource()}
     * @param locale  {@link Locale locale}
     * @param code    the message code
     * @param message the content of message
     * @return non-null
     * @throws IOException if loading the properties fails
     */
    @Nonnull
    @WriteOperation
    public Map<String, Object> addMessage(String source, Locale locale, String code, String message) throws IOException {
        PropertySourcesServiceMessageSource serviceMessageSource = getPropertySourcesServiceMessageSource(source);
        if (serviceMessageSource == null) {
            if (logger.isTraceEnabled()) {
                logger.trace("No PropertySourcesServiceMessageSource Bean was found by the source : '{}'", source);
            }
            return emptyMap();
        }
        Properties properties = loadProperties(serviceMessageSource, locale);
        // Add a new code with message
        properties.setProperty(code, message);

        String resourceName = serviceMessageSource.getResource(locale);
        String propertiesContent = createPropertiesContent(properties);

        MapPropertySource propertySource = getPropertySource();
        Map<String, Object> newProperties = propertySource.getSource();
        newProperties.put(resourceName, propertiesContent);

        serviceMessageSource.init();
        return newProperties;
    }

    private String createPropertiesContent(Properties properties) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String propertyName : properties.stringPropertyNames()) {
            stringBuilder.append(propertyName)
                    .append(EQUAL)
                    .append(properties.getProperty(propertyName))
                    .append(LINE_SEPARATOR);
        }
        return stringBuilder.toString();
    }

    private Properties loadProperties(PropertySourcesServiceMessageSource serviceMessageSource, Locale locale) throws IOException {
        Properties properties = serviceMessageSource.loadAllProperties(locale);
        return properties == null ? new Properties() : properties;
    }

    private MapPropertySource getPropertySource() {
        MutablePropertySources propertySources = environment.getPropertySources();
        String name = PROPERTY_SOURCE_NAME;
        MapPropertySource propertySource = (MapPropertySource) propertySources.get(name);
        if (propertySource == null) {
            Map<String, Object> properties = new HashMap<>();
            propertySource = new MapPropertySource(name, properties);
            propertySources.addFirst(propertySource);
        }
        return propertySource;
    }

    private PropertySourcesServiceMessageSource getPropertySourcesServiceMessageSource(String source) {
        List<PropertySourcesServiceMessageSource> propertySourcesServiceMessageSources = findAllPropertySourcesServiceMessageSources(
                this.resourceServiceMessageSources, serviceMessageSource -> Objects.equals(source, serviceMessageSource.getSource()));
        return first(propertySourcesServiceMessageSources);
    }

    private Set<Locale> getSupportedLocales(Locale locale) {
        if (locale == null) {
            return primaryServiceMessageSource.getSupportedLocales();
        } else {
            return singleton(locale);
        }
    }
}
