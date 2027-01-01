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
package io.microsphere.i18n.util;

import io.microsphere.i18n.AbstractI18nTest;
import io.microsphere.i18n.CompositeServiceMessageSource;
import io.microsphere.i18n.DefaultServiceMessageSource;
import io.microsphere.i18n.EmptyServiceMessageSource;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.logging.test.jupiter.LoggingLevelsClass;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.microsphere.collection.Lists.ofList;
import static io.microsphere.i18n.EmptyServiceMessageSource.INSTANCE;
import static io.microsphere.i18n.util.I18nUtils.findAllServiceMessageSources;
import static io.microsphere.i18n.util.I18nUtils.serviceMessageSource;
import static io.microsphere.i18n.util.I18nUtils.setServiceMessageSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * {@link I18nUtils} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
@LoggingLevelsClass(levels = {"TRACE", "INFO", "ERROR"})
class I18nUtilsTest extends AbstractI18nTest {

    @Test
    void test() {
        assertSame(INSTANCE, serviceMessageSource());

        DefaultServiceMessageSource defaultServiceMessageSource = new DefaultServiceMessageSource(TEST_SOURCE);
        setServiceMessageSource(defaultServiceMessageSource);

        assertSame(defaultServiceMessageSource, serviceMessageSource());
    }

    @Test
    void testFindAllServiceMessageSources() {
        List<ServiceMessageSource> serviceMessageSources = ofList(INSTANCE);
        CompositeServiceMessageSource compositeServiceMessageSource = new CompositeServiceMessageSource(ofList(INSTANCE));
        assertEquals(serviceMessageSources, findAllServiceMessageSources(compositeServiceMessageSource));
        assertEquals(serviceMessageSources, findAllServiceMessageSources(compositeServiceMessageSource, ServiceMessageSource.class));
        assertEquals(serviceMessageSources, findAllServiceMessageSources(compositeServiceMessageSource, EmptyServiceMessageSource.class));
    }
}
