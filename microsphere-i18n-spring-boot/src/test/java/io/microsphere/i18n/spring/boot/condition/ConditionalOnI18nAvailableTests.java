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
package io.microsphere.i18n.spring.boot.condition;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

/**
 * {@link ConditionalOnI18nAvailable} Test
 *
 * @author li.qi
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see ConditionalOnI18nAvailable
 * @since 1.0.0
 */
class ConditionalOnI18nAvailableTests {

    ApplicationContextRunner applicationContextRunner;

    @BeforeEach
    void setup() {
        applicationContextRunner = new ApplicationContextRunner();
    }

    @Test
    void shouldEnableI18nByDefault() {
        applicationContextRunner.withUserConfiguration(Config.class)
                .run(context -> assertThat(context).hasBean("a"));
    }

    @Test
    void shouldEnableI18nWhenPropertyIsTrue() {
        applicationContextRunner.withUserConfiguration(Config.class)
                .withPropertyValues("microsphere.i18n.enabled=true")
                .run(context -> assertThat(context).hasBean("a"));
    }

    @Test
    void shouldDisableI18nWhenPropertyIsFalse() {
        applicationContextRunner.withUserConfiguration(Config.class)
                .withPropertyValues("microsphere.i18n.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean("a"));
    }

    @Test
    void shouldDisableI18nWhenMissingClass() {
        applicationContextRunner.withUserConfiguration(Config.class)
                .withPropertyValues("microsphere.i18n.enabled=true")
                .withClassLoader(new FilteredClassLoader(
                        "io.microsphere.i18n.ServiceMessageSource",
                        "io.microsphere.i18n.spring.annotation.EnableI18n"))
                .run(context -> assertThat(context).doesNotHaveBean("a"));
    }

    @Configuration
    static class Config {

        @Bean
        @ConditionalOnI18nAvailable
        public String a() {
            return "a";
        }
    }
}
