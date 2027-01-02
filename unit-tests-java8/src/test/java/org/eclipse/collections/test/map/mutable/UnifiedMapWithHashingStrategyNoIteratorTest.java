/*
 * Copyright (c) 2022 Hiroshi Ito and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.test.map.mutable;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.impl.block.factory.HashingStrategies;
import org.eclipse.collections.impl.map.strategy.mutable.UnifiedMapWithHashingStrategy;
import org.eclipse.collections.impl.tuple.ImmutableEntry;
import org.eclipse.collections.test.NoIteratorTestCase;
import org.eclipse.collections.test.map.NoIteratorMapKeySetTestCase;
import org.eclipse.collections.test.map.NoIteratorMapValuesCollectionTestCase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class UnifiedMapWithHashingStrategyNoIteratorTest implements MutableMapTestCase, NoIteratorTestCase
{
    private static final long CURRENT_TIME_MILLIS = System.currentTimeMillis();

    @SafeVarargs
    @Override
    public final <T> MutableMap<Object, T> newWith(T... elements)
    {
        Random random = new Random(CURRENT_TIME_MILLIS);
        MutableMap<Object, T> result = new UnifiedMapWithHashingStrategyNoIterator<>();
        for (T each : elements)
        {
            assertNull(result.put(random.nextDouble(), each));
        }
        return result;
    }

    @Override
    public <K, V> MutableMap<K, V> newWithKeysValues(Object... elements)
    {
        if (elements.length % 2 != 0)
        {
            fail(String.valueOf(elements.length));
        }

        MutableMap<K, V> result = new UnifiedMapWithHashingStrategyNoIterator<>();
        for (int i = 0; i < elements.length; i += 2)
        {
            assertNull(result.put((K) elements[i], (V) elements[i + 1]));
        }
        return result;
    }

    @Override
    @Test
    public void Iterable_remove()
    {
        NoIteratorTestCase.super.Iterable_remove();
    }

    @Override
    @Test
    public void RichIterable_getOnly()
    {
        // TODO: Optimize getOnly() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(1).getOnly());
    }

    @Override
    @Test
    public void MapIterable_keysView_valuesView_keyValuesView()
    {
        // TODO: Optimize UnifiedMapWithHashingStrategy.keysView(), valuesView(), and keyValuesView() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.<Integer, String>newWithKeysValues(3, "Three").keysView().toBag());
        assertThrows(AssertionError.class, () -> this.<Integer, String>newWithKeysValues(3, "Three").valuesView().toBag());
        assertThrows(AssertionError.class, () -> this.<Integer, String>newWithKeysValues(3, "Three").keyValuesView().toBag());
    }

    @Override
    @Test
    public void Map_values_forEach()
    {
        // TODO: Optimize UnifiedMapWithHashingStrategy.values().forEach() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWithKeysValues(3, "Three", 2, "Two", 1, "One").values().forEach(each -> { }));
    }

    @Override
    @Test
    public void Map_values_remove()
    {
        // TODO: Optimize UnifiedMapWithHashingStrategy.values().remove() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWithKeysValues(3, "Three", 2, "Two", 1, "One").values().remove("Two"));
    }

    @Override
    @Test
    public void RichIterable_anySatisfy_allSatisfy_noneSatisfy()
    {
        /*
         * TODO: {@link UnifiedMapWithHashingStrategy#anySatisfy(Predicate)} should be optimized to not use an iterator
         */

        /*
         * TODO: {@link UnifiedMapWithHashingStrategy#allSatisfy(Predicate)} should be optimized to not use an iterator
         */

        /*
         * TODO: {@link UnifiedMapWithHashingStrategy#noneSatisfy(Predicate)} should be optimized to not use an iterator
         */
    }

    @Override
    @Test
    public void MutableMapIterable_updateValue()
    {
        /*
         * TODO: {@link UnifiedMapWithHashingStrategy#KeySet#equals)} should be optimized to not use an iterator
         */

        /*
         * TODO: {@link org.eclipse.collections.impl.set.strategy.mutable.UnifiedSetWithHashingStrategy#addAll(Collection)} should be optimized to not use an iterator when another UnifiedSet is passed in.
         */
    }

    @Override
    @Test
    public void Map_keySet_equals()
    {
        // UnifiedSetWithHashingStrategy.keySet().equals() delegates to the other Map's entrySet()
        Map<Integer, String> map = this.newWithKeysValues(3, "Three", 2, "Two", 1, "One");
        Set<Integer> expected = new MapTestCase.HashSetNoIterator<>();
        expected.add(3);
        expected.add(2);
        expected.add(1);
        assertThrows(AssertionError.class, () -> map.keySet().equals(expected));
    }

    @Override
    @Test
    public void Map_entrySet_equals()
    {
        // UnifiedSetWithHashingStrategy.entrySet().equals() delegates to the other Map's entrySet()
        Map<Integer, String> map = this.newWithKeysValues(1, "One", 2, "Two", 3, "Three");
        Set<Map.Entry<Integer, String>> expected = new MapTestCase.HashSetNoIterator<>();
        expected.add(ImmutableEntry.of(1, "One"));
        expected.add(ImmutableEntry.of(2, "Two"));
        expected.add(ImmutableEntry.of(3, "Three"));
        assertThrows(AssertionError.class, () -> map.entrySet().equals(expected));
    }

    @Override
    @Test
    public void MapIterable_keySet_equals()
    {
        this.Map_keySet_equals();
    }

    @Override
    @Test
    public void MapIterable_entrySet_equals()
    {
        this.Map_entrySet_equals();
    }

    public static class UnifiedMapWithHashingStrategyNoIterator<K, V> extends UnifiedMapWithHashingStrategy<K, V>
    {
        public UnifiedMapWithHashingStrategyNoIterator()
        {
            super(HashingStrategies.nullSafeHashingStrategy(HashingStrategies.defaultStrategy()));
        }

        @Override
        public Iterator<V> iterator()
        {
            throw new AssertionError("No iteration patterns should delegate to iterator()");
        }

        @Override
        public Set<Entry<K, V>> entrySet()
        {
            return new EntrySetNoIterator();
        }

        @Override
        public Set<K> keySet()
        {
            return new KeySetNoIterator();
        }

        @Override
        public Collection<V> values()
        {
            return new ValuesCollectionNoIterator();
        }

        public class EntrySetNoIterator extends EntrySet
        {
            @Override
            public Iterator<Entry<K, V>> iterator()
            {
                throw new AssertionError("No iteration patterns should delegate to iterator()");
            }
        }

        public class KeySetNoIterator extends KeySet
        {
            @Override
            public Iterator<K> iterator()
            {
                throw new AssertionError("No iteration patterns should delegate to iterator()");
            }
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
    public class KeySetView implements NoIteratorMapKeySetTestCase
    {
        @SafeVarargs
        @Override
        public final <T> Set<T> newWith(T... elements)
        {
            Random random = new Random(CURRENT_TIME_MILLIS);
            MutableMap<T, Object> result = new UnifiedMapWithHashingStrategyNoIterator<>();
            for (T element : elements)
            {
                assertNull(result.put(element, random.nextDouble()));
            }
            return result.keySet();
        }
    }

    @Nested
    public class ValuesCollectionView implements NoIteratorMapValuesCollectionTestCase
    {
        @SafeVarargs
        @Override
        public final <T> Collection<T> newWith(T... elements)
        {
            return UnifiedMapWithHashingStrategyNoIteratorTest.this.newWith(elements).values();
        }

        @Override
        @Test
        public void Collection_remove_removeAll()
        {
            // TODO: Optimize UnifiedMapWithHashingStrategy.values().remove() to avoid delegating to iterator().
            assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).remove(2));
        }
    }
}
