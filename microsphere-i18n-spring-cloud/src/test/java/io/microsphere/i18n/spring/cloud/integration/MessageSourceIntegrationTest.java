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
package io.microsphere.i18n.spring.cloud.integration;

import com.jayway.jsonpath.DocumentContext;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.i18n.spring.boot.actuate.I18nEndpoint;
import io.microsphere.i18n.spring.boot.actuate.autoconfigure.I18nEndpointAutoConfiguration;
import io.microsphere.i18n.spring.boot.autoconfigure.I18nAutoConfiguration;
import io.microsphere.i18n.spring.cloud.event.ReloadableResourceServiceMessageSourceListener;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import static com.jayway.jsonpath.Configuration.defaultConfiguration;
import static com.jayway.jsonpath.JsonPath.using;
import static com.jayway.jsonpath.matchers.JsonPathMatchers.hasJsonPath;
import static io.microsphere.collection.Sets.ofSet;
import static java.util.Locale.ENGLISH;
import static org.assertj.core.util.Maps.newHashMap;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * @author li.qi
 */
@SpringBootTest(
        classes = MessageSourceIntegrationTest.Config.class,
        properties = {
                "management.endpoint.i18n.enabled=true",
                "management.endpoints.web.exposure.include=*"
        }
)
class MessageSourceIntegrationTest {

    @Test
    void shouldGetMessageWhenChangeMessageSourceProperty(ApplicationContext applicationContext) {
        String key = "common.i18n_messages_en.properties";
        ServiceMessageSource serviceMessageSource = applicationContext.getBean("commonServiceMessageSource", ServiceMessageSource.class);

        assertThat(serviceMessageSource.getMessage("common.a", ENGLISH), equalTo("a"));
        ConfigurableEnvironment environment = (ConfigurableEnvironment) applicationContext.getEnvironment();
        environment.getPropertySources().addLast(new MapPropertySource("test", newHashMap(key, "common.a=a.2024")));

        applicationContext.publishEvent(new EnvironmentChangeEvent(ofSet(key)));

        assertThat(serviceMessageSource.getMessage("common.a", ENGLISH), equalTo("a.2024"));

        DocumentContext parse = using(defaultConfiguration()).parse(applicationContext.getBean(I18nEndpoint.class).invoke());
        assertThat(parse, hasJsonPath("$.['common.i18n_messages_en.properties'].['common.a']", equalTo("a.2024")));
    }

    @ImportAutoConfiguration(classes = {
            I18nAutoConfiguration.class,
            I18nEndpointAutoConfiguration.class,
            PropertyPlaceholderAutoConfiguration.class
    })
    @Import(value = {ReloadableResourceServiceMessageSourceListener.class})
    static class Config {
    }
}
