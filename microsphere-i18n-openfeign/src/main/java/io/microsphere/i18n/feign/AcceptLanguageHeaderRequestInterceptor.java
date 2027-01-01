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
package io.microsphere.i18n.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.microsphere.logging.Logger;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import static io.microsphere.logging.LoggerFactory.getLogger;
import static org.springframework.http.HttpHeaders.ACCEPT_LANGUAGE;
import static org.springframework.util.StringUtils.hasText;
import static org.springframework.web.context.request.RequestContextHolder.getRequestAttributes;

/**
 * HTTP Header "Accept-Language" {@link RequestInterceptor} that propagates the
 * {@code Accept-Language} header from the current HTTP request to Feign client requests.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Register as a Feign RequestInterceptor bean
 *   @Bean
 *   public AcceptLanguageHeaderRequestInterceptor acceptLanguageInterceptor() {
 *       return new AcceptLanguageHeaderRequestInterceptor();
 *   }
 *   // The interceptor automatically copies the Accept-Language header
 *   // from the incoming request to outgoing Feign requests
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see AcceptHeaderLocaleResolver
 * @since 1.0.0
 */
public class AcceptLanguageHeaderRequestInterceptor implements RequestInterceptor {

    private static final Logger logger = getLogger(AcceptLanguageHeaderRequestInterceptor.class);

    public static final String HEADER_NAME = ACCEPT_LANGUAGE;

    @Override
    public void apply(RequestTemplate template) {
        RequestAttributes requestAttributes = getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            if (logger.isTraceEnabled()) {
                logger.trace("Feign calls in non-Spring WebMVC scenarios, ignoring setting request headers: '{}'", HEADER_NAME);
            }
            return;
        }

        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) requestAttributes;

        HttpServletRequest request = servletRequestAttributes.getRequest();

        String acceptLanguage = request.getHeader(HEADER_NAME);

        if (hasText(acceptLanguage)) {
            template.header(HEADER_NAME, acceptLanguage);
            if (logger.isTraceEnabled()) {
                logger.trace("Feign has set HTTP request header [name: '{}', value: '{}']", HEADER_NAME, acceptLanguage);
            }
        } else {
            if (logger.isTraceEnabled()) {
                logger.trace("Feign could not set HTTP request header [name: '{}'] because the requester did not pass: '{}'", HEADER_NAME, acceptLanguage);
            }
        }
    }
}
