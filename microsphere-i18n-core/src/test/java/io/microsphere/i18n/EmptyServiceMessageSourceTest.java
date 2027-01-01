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
package io.microsphere.i18n;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.microsphere.collection.Sets.ofSet;
import static io.microsphere.i18n.EmptyServiceMessageSource.INSTANCE;
import static java.util.Locale.ENGLISH;
import static java.util.Locale.getDefault;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link EmptyServiceMessageSource} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see EmptyServiceMessageSource
 * @since 1.0.0
 */
class EmptyServiceMessageSourceTest extends AbstractI18nTest {

    private EmptyServiceMessageSource serviceMessageSource = INSTANCE;

    @BeforeEach
    protected void before() {
        super.before();
        serviceMessageSource.init();
    }

    @AfterEach
    protected void after() {
        super.after();
        serviceMessageSource.destroy();
    }

    @Test
    void testGetMessage() {
        assertNull(serviceMessageSource.getMessage(TEST_SOURCE));
        assertNull(serviceMessageSource.getMessage(TEST_SOURCE, "a"));
        assertNull(serviceMessageSource.getMessage(TEST_SOURCE, ENGLISH, "a"));
    }

    @Test
    void testGetSource() {
        assertEquals("Empty", serviceMessageSource.getSource());
    }

    @Test
    void testGetDefaultLocale() {
        assertEquals(getDefault(), serviceMessageSource.getDefaultLocale());
    }

    @Test
    void testGetLocale() {
        assertEquals(getDefault(), serviceMessageSource.getLocale());
    }

    @Test
    void testGetSupportedLocales() {
        assertEquals(ofSet(getDefault(), ENGLISH), serviceMessageSource.getSupportedLocales());
    }
}
