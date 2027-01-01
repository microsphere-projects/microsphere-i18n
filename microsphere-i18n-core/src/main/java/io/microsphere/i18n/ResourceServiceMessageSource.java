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

import java.nio.charset.Charset;
import java.util.Set;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * Resource {@link ServiceMessageSource} that manages message resources initialization
 * and tracks initialized resources.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   DefaultServiceMessageSource source = new DefaultServiceMessageSource("test");
 *   source.init();
 *   Set<String> resources = source.getInitializedResources();
 *   // e.g. ["META-INF/i18n/test/i18n_messages_zh_CN.properties",
 *   //        "META-INF/i18n/test/i18n_messages_en.properties"]
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public interface ResourceServiceMessageSource extends ServiceMessageSource {

    /**
     * Initializes the resource
     *
     * @param resource the resource to be loaded for messages
     */
    void initializeResource(String resource);

    /**
     * Initializes the multiple resources.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   source.initializeResources(Arrays.asList("resource1.properties", "resource2.properties"));
     * }</pre>
     *
     * @param resources the resources to be loaded for messages
     */
    default void initializeResources(Iterable<String> resources) {
        resources.forEach(this::initializeResource);
    }

    /**
     * Gets all initialized resources.
     *
     * @return all initialized resources
     */
    @Nonnull
    Set<String> getInitializedResources();

    /**
     * Gets the resource content character encoding.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   Charset encoding = source.getEncoding();
     *   // returns StandardCharsets.UTF_8 by default
     * }</pre>
     *
     * @return the character encoding, UTF-8 by default
     */
    @Nonnull
    default Charset getEncoding() {
        return UTF_8;
    }
}
