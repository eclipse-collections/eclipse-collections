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

import java.util.Locale;

import org.stringtemplate.v4.AttributeRenderer;

/**
 * Renders a decimal character code as a Java Unicode escape for StringTemplate's
 * {@code charStringLiteral} format.
 */
final class CharStringLiteralRenderer implements AttributeRenderer<String>
{
    @Override
    public String toString(String value, String formatString, Locale locale)
    {
        return String.format(locale, "\\u%04x", Integer.parseInt(value));
    }
}
