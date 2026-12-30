/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.test.map.mutable.ordered;

import java.util.Collection;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedHashMap;
import org.eclipse.collections.test.map.MapKeySetTestCase;
import org.eclipse.collections.test.map.NoIteratorOrderedMapValuesCollectionTestCase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class OrderedHashMapNoIteratorTest implements MutableOrderedMapNoIteratorTestCase
{
    private static final long CURRENT_TIME_MILLIS = System.currentTimeMillis();

    @Override
    public <T> MutableOrderedMap<Object, T> newWith(T... elements)
    {
        int i = elements.length;
        MutableOrderedMap<Object, T> result = new OrderedHashMapNoIterator<>();
        for (T each : elements)
        {
            assertNull(result.put(i, each));
            i--;
        }
        return result;
    }

    @Override
    public <K, V> MutableOrderedMap<K, V> newWithKeysValues(Object... elements)
    {
        if (elements.length % 2 != 0)
        {
            fail(String.valueOf(elements.length));
        }

        MutableOrderedMap<K, V> result = new OrderedHashMapNoIterator<>();
        for (int i = 0; i < elements.length; i += 2)
        {
            assertNull(result.put((K) elements[i], (V) elements[i + 1]));
        }
        return result;
    }

    @Override
    @Test
    public void Map_values_forEach()
    {
        // TODO: Optimize values().forEach() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).values().forEach(each -> { }));
    }

    @Override
    @Test
    public void OrderedIterable_toStack()
    {
        // TODO: Optimize toStack() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toStack());
    }

    @Override
    @Test
    public void RichIterable_fused_collectMakeString()
    {
        // TODO: Optimize asLazy() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).asLazy().collect(String::valueOf).makeString());
    }

    @Override
    @Test
    public void RichIterable_toArray()
    {
        // TODO: Optimize toArray() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toArray());
    }

    @Override
    @Test
    public void RichIterable_countBy()
    {
        // TODO: Optimize countBy() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).countBy(each -> each % 2));
    }

    @Override
    @Test
    public void RichIterable_countByWith()
    {
        // TODO: Optimize countByWith() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).countByWith((each, parameter) -> each % parameter, 2));
    }

    @Override
    @Test
    public void Object_toString()
    {
        // TODO: Optimize values().toString() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).values().toString());
    }

    public static class OrderedHashMapNoIterator<K, V> extends OrderedHashMap<K, V>
    {
        @Override
        public Iterator<V> iterator()
        {
            throw new AssertionError("No iteration patterns should delegate to iterator()");
        }

        @Override
        public Collection<V> values()
        {
            return new ValuesCollectionNoIterator();
        }

        public class ValuesCollectionNoIterator extends ValuesCollection
        {
            @Override
            public Iterator<V> iterator()
            {
                throw new AssertionError("No iteration patterns should delegate to iterator()");
            }
        }
    }

    @Nested
    public class KeySetView implements MapKeySetTestCase
    {
        @Override
        public OrderingType getOrderingType()
        {
            return OrderingType.INSERTION_ORDER;
        }

        @SafeVarargs
        @Override
        public final <T> Set<T> newWith(T... elements)
        {
            Random random = new Random(CURRENT_TIME_MILLIS);
            MutableOrderedMap<T, Object> result = new OrderedHashMapNoIterator<>();
            for (T element : elements)
            {
                assertNull(result.put(element, random.nextDouble()));
            }
            return result.keySet();
        }
    }

    @Nested
    public class ValuesCollectionView implements NoIteratorOrderedMapValuesCollectionTestCase
    {
        @SafeVarargs
        @Override
        public final <T> Collection<T> newWith(T... elements)
        {
            return OrderedHashMapNoIteratorTest.this.newWith(elements).values();
        }

        @Override
        @Test
        public void Object_toString()
        {
            // TODO: Optimize values().toString() to avoid delegating to iterator().
            assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toString());
        }

        @Override
        @Test
        public void Collection_toArray()
        {
            // TODO: Optimize values().toArray() to avoid delegating to iterator().
            assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toArray());
        }
    }
}
