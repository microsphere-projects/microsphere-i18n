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
package io.microsphere.i18n.spring.constants;

import io.microsphere.annotation.ConfigurationProperty;
import io.microsphere.i18n.ServiceMessageSource;

import java.util.Locale;

import static io.microsphere.annotation.ConfigurationProperty.APPLICATION_SOURCE;

/**
 * Internationalization property constants used for Spring configuration properties.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // In application.properties:
 *   // microsphere.i18n.enabled=true
 *   // microsphere.i18n.sources=common,myapp
 *   // microsphere.i18n.default-locale=zh_CN
 *   // microsphere.i18n.supported-locales=zh_CN,en
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public interface I18nConstants {

    String PROPERTY_NAME_PREFIX = "microsphere.i18n.";

    /**
     * Enabled configuration property name: "microsphere.i18n.enabled"
     */
    @ConfigurationProperty(
            type = boolean.class,
            defaultValue = "true",
            source = APPLICATION_SOURCE
    )
    String ENABLED_PROPERTY_NAME = PROPERTY_NAME_PREFIX + "enabled";

    /**
     * Enabled By Default
     */
    boolean DEFAULT_ENABLED = true;

    /**
     * The property name of the {@link ServiceMessageSource#getSource() sources} of {@link ServiceMessageSource}
     *
     * @see ServiceMessageSource#getSource()
     */
    @ConfigurationProperty(
            type = String[].class,
            source = APPLICATION_SOURCE
    )
    String SOURCES_PROPERTY_NAME = PROPERTY_NAME_PREFIX + "sources";

    /**
     * Default {@link Locale} property name
     */
    @ConfigurationProperty(
            type = Locale.class,
            source = APPLICATION_SOURCE
    )
    String DEFAULT_LOCALE_PROPERTY_NAME = PROPERTY_NAME_PREFIX + "default-locale";

    /**
     * Supported {@link Locale} list property names
     */
    @ConfigurationProperty(
            type = String[].class,
            source = APPLICATION_SOURCE
    )
    String SUPPORTED_LOCALES_PROPERTY_NAME = PROPERTY_NAME_PREFIX + "supported-locales";

    /**
     * The primary {@link ServiceMessageSource} Bean
     */
    String SERVICE_MESSAGE_SOURCE_BEAN_NAME = "serviceMessageSource";
}
