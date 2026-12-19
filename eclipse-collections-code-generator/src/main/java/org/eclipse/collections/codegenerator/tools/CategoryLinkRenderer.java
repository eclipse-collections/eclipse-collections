/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.codegenerator.tools;

import java.util.List;
import java.util.Locale;

import org.stringtemplate.v4.AttributeRenderer;

/**
 * Renders newline-separated method signatures as sorted, wrapped Javadoc links
 * for StringTemplate's {@code categoryLinks} format.
 */
final class CategoryLinkRenderer implements AttributeRenderer<String>
{
    private static final int MAX_LINE_LENGTH = 120;
    private static final String LINE_PREFIX = " * ";
    private static final String LINK_SEPARATOR = ", ";

    @Override
    public String toString(String value, String formatString, Locale locale)
    {
        List<String> links = value.lines()
                .map(String::strip)
                .filter(signature -> !signature.isEmpty())
                .map(signature -> "{@link #" + signature + "}")
                .distinct()
                .sorted()
                .toList();

        StringBuilder result = new StringBuilder();
        int lineStart = 0;
        for (String link : links)
        {
            if (result.isEmpty())
            {
                result.append(LINE_PREFIX);
            }
            else if (result.length() - lineStart + LINK_SEPARATOR.length() + link.length() > MAX_LINE_LENGTH)
            {
                result.append(",\n");
                lineStart = result.length();
                result.append(LINE_PREFIX);
            }
            else
            {
                result.append(LINK_SEPARATOR);
            }
            result.append(link);
        }
        return result.toString();
    }
}
