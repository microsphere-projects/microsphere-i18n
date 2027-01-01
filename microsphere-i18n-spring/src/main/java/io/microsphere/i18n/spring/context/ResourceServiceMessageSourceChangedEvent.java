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
package io.microsphere.i18n.spring.context;

import io.microsphere.i18n.ResourceServiceMessageSource;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.event.ApplicationContextEvent;

/**
 * {@link ResourceServiceMessageSource} Changed {@link ApplicationEvent Event},
 * published when i18n resource files are modified at runtime.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   ApplicationContext context = ...;
 *   context.publishEvent(new ResourceServiceMessageSourceChangedEvent(
 *       context, Arrays.asList("META-INF/i18n/test/i18n_messages_en.properties")));
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see ApplicationEvent
 * @since 1.0.0
 */
public class ResourceServiceMessageSourceChangedEvent extends ApplicationContextEvent {

    private final Iterable<String> changedResources;

    /**
     * Constructs the event.
     *
     * @param source           the {@link ApplicationContext} that publishes this event
     * @param changedResources the changed resource paths
     */
    public ResourceServiceMessageSourceChangedEvent(ApplicationContext source, Iterable<String> changedResources) {
        super(source);
        this.changedResources = changedResources;
    }

    /**
     * Gets the changed resource paths.
     *
     * @return the changed resource paths
     */
    public Iterable<String> getChangedResources() {
        return changedResources;
    }
}
