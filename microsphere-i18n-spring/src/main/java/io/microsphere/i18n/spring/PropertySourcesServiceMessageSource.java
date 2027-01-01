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
package io.microsphere.i18n.spring;

import io.microsphere.annotation.Nonnull;
import io.microsphere.annotation.Nullable;
import io.microsphere.i18n.PropertiesResourceServiceMessageSource;
import io.microsphere.i18n.ReloadableResourceServiceMessageSource;
import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.i18n.spring.constants.I18nConstants;
import io.microsphere.i18n.util.I18nUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySources;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

import static io.microsphere.collection.Lists.ofList;
import static io.microsphere.collection.SetUtils.newFixedLinkedHashSet;
import static io.microsphere.i18n.spring.util.I18nBeanUtils.getServiceMessageSource;
import static io.microsphere.i18n.util.I18nUtils.findAllServiceMessageSources;
import static io.microsphere.i18n.util.MessageUtils.SOURCE_SEPARATOR;
import static io.microsphere.lang.function.Predicates.and;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;
import static org.springframework.util.CollectionUtils.isEmpty;
import static org.springframework.util.StringUtils.hasText;

/**
 * Spring {@link PropertySources} {@link ServiceMessageSource} that loads i18n messages
 * from Spring {@link Environment} properties and supports runtime reloading.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   PropertySourcesServiceMessageSource source = new PropertySourcesServiceMessageSource("test");
 *   source.setEnvironment(environment);
 *   source.setSupportedLocales(Arrays.asList(Locale.getDefault(), Locale.ENGLISH));
 *   source.init();
 *   String propertyName = source.getPropertyName(Locale.ENGLISH);
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class PropertySourcesServiceMessageSource extends PropertiesResourceServiceMessageSource implements
        ReloadableResourceServiceMessageSource, EnvironmentAware {

    private Environment environment;

    /**
     * Constructs with the given source identifier.
     *
     * @param source the source identifier
     */
    public PropertySourcesServiceMessageSource(String source) {
        super(source);
    }

    @Override
    public boolean canReload(Iterable<String> changedResources) {
        for (String changedResource : changedResources) {
            if (canReload(changedResource)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canReload(String changedResource) {
        String propertyName = getPropertyName(changedResource);
        return this.environment.containsProperty(propertyName);
    }

    @Override
    protected String getResource(String resourceName) {
        return getSource() + SOURCE_SEPARATOR + resourceName;
    }

    @Override
    @Nullable
    protected Locale getInternalLocale() {
        return LocaleContextHolder.getLocale();
    }

    @Override
    protected List<Reader> loadAllPropertiesResources(String resource) throws IOException {
        String propertiesContent = getPropertiesContent(resource);
        return hasText(propertiesContent) ? ofList(new StringReader(propertiesContent)) : emptyList();
    }

    /**
     * Gets the properties content string from the Spring {@link Environment}.
     *
     * @param resource the resource identifier
     * @return the properties content, or {@code null} if not found
     */
    protected String getPropertiesContent(String resource) {
        String propertyName = getPropertyName(resource);
        String propertiesContent = environment.getProperty(propertyName);
        return propertiesContent;
    }

    /**
     * Gets the property name for the specified {@link Locale}.
     *
     * @param locale the target {@link Locale}
     * @return the property name
     */
    public String getPropertyName(Locale locale) {
        return getPropertyName(getResource(locale));
    }

    /**
     * Gets the property name for the specified resource.
     *
     * @param resource the resource identifier
     * @return the property name
     */
    public String getPropertyName(String resource) {
        return resource;
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /**
     * Finds all {@link PropertySourcesServiceMessageSource} beans from the specified {@link BeanFactory}
     *
     * @param beanFactory {@link ListableBeanFactory}
     * @return non-null
     * @see I18nConstants#SERVICE_MESSAGE_SOURCE_BEAN_NAME
     * @see I18nUtils#findAllServiceMessageSources(ServiceMessageSource)
     * @see #findAllPropertySourcesServiceMessageSources(Collection, Predicate...)
     */
    @Nonnull
    public static List<PropertySourcesServiceMessageSource> findAllPropertySourcesServiceMessageSources(BeanFactory beanFactory) {
        ServiceMessageSource serviceMessageSource = getServiceMessageSource(beanFactory);
        return serviceMessageSource == null ? emptyList() : findAllPropertySourcesServiceMessageSources(findAllServiceMessageSources(serviceMessageSource));
    }

    /**
     * Finds all {@link PropertySourcesServiceMessageSource} beans from the specified {@link ServiceMessageSource ServiceMessageSources}
     * filtered by the specified {@link Predicate predicates}
     *
     * @param serviceMessageSources {@link ServiceMessageSource ServiceMessageSources}
     * @param predicates            {@link Predicate predicates}
     * @return non-null
     */
    @Nonnull
    public static List<PropertySourcesServiceMessageSource> findAllPropertySourcesServiceMessageSources(
            Collection<? extends ServiceMessageSource> serviceMessageSources,
            Predicate<? super PropertySourcesServiceMessageSource>... predicates) {
        if (isEmpty(serviceMessageSources)) {
            return emptyList();
        }
        return serviceMessageSources.stream()
                .filter(PropertySourcesServiceMessageSource.class::isInstance)
                .map(PropertySourcesServiceMessageSource.class::cast)
                .filter(and(predicates))
                .collect(toList());
    }

    /**
     * Reloads all {@link PropertySourcesServiceMessageSource} beans from the specified {@link BeanFactory}
     *
     * @param beanFactory          {@link BeanFactory}
     * @param changedPropertyNames {@link Set} of changed property names
     * @see #findAllPropertySourcesServiceMessageSources(BeanFactory)
     */
    public static void reloadAll(BeanFactory beanFactory, Set<String> changedPropertyNames) {
        List<PropertySourcesServiceMessageSource> propertySourcesServiceMessageSources = findAllPropertySourcesServiceMessageSources(beanFactory);
        for (PropertySourcesServiceMessageSource propertySourcesServiceMessageSource : propertySourcesServiceMessageSources) {
            Set<String> resources = propertySourcesServiceMessageSource.getResources();
            Set<String> changedResources = newFixedLinkedHashSet(changedPropertyNames.size());
            for (String resource : resources) {
                String propertyName = propertySourcesServiceMessageSource.getPropertyName(resource);
                if (changedPropertyNames.contains(propertyName)) {
                    changedResources.add(resource);
                }
            }
            if (propertySourcesServiceMessageSource.canReload(changedResources)) {
                propertySourcesServiceMessageSource.reload(changedResources);
            }
        }
    }
}
