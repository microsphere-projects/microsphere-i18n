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

import io.microsphere.i18n.ServiceMessageSource;
import io.microsphere.logging.Logger;

import java.util.Locale;

import static io.microsphere.constants.SymbolConstants.DOT;
import static io.microsphere.constants.SymbolConstants.LEFT_CURLY_BRACE;
import static io.microsphere.constants.SymbolConstants.RIGHT_CURLY_BRACE;
import static io.microsphere.i18n.util.I18nUtils.serviceMessageSource;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.util.StringUtils.isNotBlank;
import static io.microsphere.util.StringUtils.substringBetween;

/**
 * Message Utilities class for resolving internationalized messages from message patterns.
 * Message patterns use the format {@code {messageCode}} where the code is resolved
 * via the global {@link ServiceMessageSource}.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Plain text returned as-is
 *   assertEquals("a", MessageUtils.getLocalizedMessage("a"));
 *   // Message code pattern resolved
 *   assertEquals("测试-a", MessageUtils.getLocalizedMessage("{a}"));
 *   // With locale and arguments
 *   assertEquals("Hello,World", MessageUtils.getLocalizedMessage("{hello}", Locale.ENGLISH, "World"));
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public abstract class MessageUtils {

    private static final Logger logger = getLogger(MessageUtils.class);

    /**
     * Message Code pattern prefix
     */
    public static final String MESSAGE_PATTERN_PREFIX = LEFT_CURLY_BRACE;

    /**
     * Message Code pattern suffix
     */
    public static final String MESSAGE_PATTERN_SUFFIX = RIGHT_CURLY_BRACE;

    /**
     * Message Source separator
     */
    public static final String SOURCE_SEPARATOR = DOT;

    /**
     * Gets the i18n message
     *
     * @param messagePattern the message or message pattern
     * @param args           the arguments of the message pattern
     * @return the internationalized message, or the original message if no message is found
     */
    public static String getLocalizedMessage(String messagePattern, Object... args) {
        ServiceMessageSource serviceMessageSource = serviceMessageSource();
        Locale locale = serviceMessageSource.getLocale();
        return getLocalizedMessage(messagePattern, locale, args);
    }

    /**
     * Gets the i18n message
     * <pre>{@code
     * // Testing Simplified Chinese
     * // null
     * assertEquals(null, MessageUtils.getLocalizedMessage(null));
     * // If the message argument is "a", the pattern "{" "}" is not included, and the original content is returned
     * assertEquals("a", MessageUtils.getLocalizedMessage("a"));
     * // "{a}" is the Message Code template, where "a" is Message Code
     * assertEquals("测试-a", MessageUtils.getLocalizedMessage("{a}"));
     *
     * // The same is true for overloaded methods with Message Pattern arguments
     * assertEquals("hello", MessageUtils.getLocalizedMessage("hello", "World"));
     * assertEquals("您好,World", MessageUtils.getLocalizedMessage("{hello}", "World"));
     *
     * // If message code does not exist, return the original content of message
     * assertEquals("{code-not-found}", MessageUtils.getLocalizedMessage("{code-not-found}"));
     * assertEquals("code-not-found", MessageUtils.getLocalizedMessage("{microsphere-test.code-not-found}"));
     * assertEquals("code-not-found", MessageUtils.getLocalizedMessage("{common.code-not-found}"));
     *
     * // The test of English
     * assertEquals("hello", MessageUtils.getLocalizedMessage("hello", Locale.ENGLISH, "World"));
     * assertEquals("Hello,World", MessageUtils.getLocalizedMessage("{hello}", Locale.ENGLISH, "World"));
     * }</pre>
     *
     * @param messagePattern the message or message pattern
     * @param locale         {@link Locale}
     * @param args           the arguments of the message pattern
     * @return the internationalized message, or the original message if no message is found
     */
    public static String getLocalizedMessage(String messagePattern, Locale locale, Object... args) {
        if (messagePattern == null) {
            return null;
        }

        String messageCode = resolveMessageCode(messagePattern);

        if (messageCode == null) {
            if (logger.isTraceEnabled()) {
                logger.trace("Message code not found in messagePattern: '{}'", messagePattern);
            }
            return messagePattern;
        }

        ServiceMessageSource serviceMessageSource = serviceMessageSource();
        String localizedMessage = serviceMessageSource.getMessage(messageCode, locale, args);
        if (isNotBlank(localizedMessage)) {
            if (logger.isTraceEnabled()) {
                logger.trace("Message Pattern ['{}'] corresponds to Locale ['{}'] with Message: '{}'", messagePattern, locale, localizedMessage);
            }
        } else {
            int afterDotIndex = messageCode.indexOf(SOURCE_SEPARATOR) + 1;
            if (afterDotIndex > 0 && afterDotIndex < messageCode.length()) {
                localizedMessage = messageCode.substring(afterDotIndex);
            } else {
                localizedMessage = messagePattern;
            }
            if (logger.isTraceEnabled()) {
                logger.trace("No Message['{}'] found for Message Pattern ['{}'], returned: {}", messageCode, messagePattern, localizedMessage);
            }
        }

        return localizedMessage;
    }

    /**
     * Resolves the message code from a message pattern by extracting the content between
     * {@code {}} braces.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   String code = MessageUtils.resolveMessageCode("{hello}"); // returns "hello"
     *   String noCode = MessageUtils.resolveMessageCode("plain"); // returns null
     * }</pre>
     *
     * @param messagePattern the message pattern
     * @return the resolved message code, or {@code null} if the pattern doesn't match
     */
    public static String resolveMessageCode(String messagePattern) {
        return substringBetween(messagePattern, MESSAGE_PATTERN_PREFIX, MESSAGE_PATTERN_SUFFIX);
    }

    private MessageUtils() {
    }
}
