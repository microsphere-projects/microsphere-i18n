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

import io.microsphere.annotation.Nonnull;

import java.util.Locale;

/**
 * Empty {@link ServiceMessageSource} that always returns {@code null} for any message code.
 * Used as a no-op fallback.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   ServiceMessageSource empty = EmptyServiceMessageSource.INSTANCE;
 *   empty.init();
 *   assertNull(empty.getMessage("any-code"));
 *   assertEquals("Empty", empty.getSource());
 *   empty.destroy();
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class EmptyServiceMessageSource implements ServiceMessageSource {

    public static final EmptyServiceMessageSource INSTANCE = new EmptyServiceMessageSource();

    /**
     * Default constructor.
     */
    public EmptyServiceMessageSource() {
    }

    @Override
    public void init() {
    }

    @Override
    public void destroy() {
    }

    @Override
    public String getMessage(String code, Locale locale, Object... args) {
        return null;
    }

    @Nonnull
    @Override
    public Locale getLocale() {
        return getDefaultLocale();
    }

    @Override
    public String getSource() {
        return "Empty";
    }
}
