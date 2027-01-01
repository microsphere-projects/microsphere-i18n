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
package io.microsphere.i18n.spring.cloud.autoconfigure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.actuator.FeaturesEndpoint;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * {@link I18nCloudAutoConfiguration} Integration Test
 *
 * @author li.qi
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see I18nCloudAutoConfiguration
 * @since 1.0.0
 */
@SpringBootTest(
        classes = {
                I18nCloudAutoConfigurationIntegrationTest.class
        },
        properties = {
                "spring.cloud.service-registry.auto-registration.enabled=false",
                "management.endpoints.web.exposure.include=features",
                "management.endpoint.features.enabled=true"
        }
)
@EnableAutoConfiguration
class I18nCloudAutoConfigurationIntegrationTest {

    @Autowired
    private FeaturesEndpoint featuresEndpoint;

    @Test
    void testHasFeatures() {
        Object features = featuresEndpoint.features();
        assertNotNull(features);
    }
}
