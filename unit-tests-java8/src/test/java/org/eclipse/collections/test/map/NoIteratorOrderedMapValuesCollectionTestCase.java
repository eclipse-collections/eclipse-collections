/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.test.map;

import org.eclipse.collections.api.factory.Lists;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public interface NoIteratorOrderedMapValuesCollectionTestCase extends NoIteratorMapValuesCollectionTestCase
{
    @Override
    default OrderingType getOrderingType()
    {
        return OrderingType.INSERTION_ORDER;
    }

    @Override
    @Test
    default void Collection_retainAll()
    {
        // TODO: Optimize values().retainAll() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).retainAll(Lists.mutable.with(1, 2)));
    }

    @Override
    @Test
    default void Object_toString()
    {
        // TODO: Optimize values().toString() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toString());
    }
}
