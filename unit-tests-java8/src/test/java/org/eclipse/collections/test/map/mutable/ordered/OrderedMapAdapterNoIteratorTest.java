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

import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.collection.mutable.CollectionAdapter;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.test.map.MapKeySetTestCase;
import org.eclipse.collections.test.map.NoIteratorOrderedMapValuesCollectionTestCase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class OrderedMapAdapterNoIteratorTest implements MutableOrderedMapNoIteratorTestCase
{
    private static final long CURRENT_TIME_MILLIS = System.currentTimeMillis();

    @Override
    public boolean supportsEntrySetSerialization()
    {
        // TODO: Make OrderedMapAdapter.entrySet() serializable.
        return false;
    }

    @Override
    public <T> MutableOrderedMap<Object, T> newWith(T... elements)
    {
        int i = elements.length;
        MutableOrderedMap<Object, T> result = new OrderedMapAdapterNoIterator<>(new LinkedHashMap<>());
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

        MutableOrderedMap<K, V> result = new OrderedMapAdapterNoIterator<>(new LinkedHashMap<>());
        for (int i = 0; i < elements.length; i += 2)
        {
            assertNull(result.put((K) elements[i], (V) elements[i + 1]));
        }
        return result;
    }

    @Override
    @Test
    public void OrderedIterable_corresponds()
    {
        // TODO: Optimize corresponds() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).corresponds(Lists.immutable.with(3, 2, 1), Integer::equals));
    }

    @Override
    @Test
    public void OrderedIterable_detectIndex()
    {
        // TODO: Optimize detectIndex() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detectIndex(each -> true));
    }

    @Override
    @Test
    public void ReversibleIterable_detectLastIndex()
    {
        // TODO: Support detectLastIndex() for OrderedMapAdapter.
        assertThrows(UnsupportedOperationException.class, () -> this.newWith(3, 2, 1).detectLastIndex(each -> true));
    }

    @Override
    @Test
    public void OrderedIterable_forEach_from_to()
    {
        // TODO: Support indexed traversal for OrderedMapAdapter.
        assertThrows(UnsupportedOperationException.class, () -> this.newWith(3, 2, 1).forEach(0, 1, each -> { }));
    }

    @Override
    @Test
    public void OrderedIterable_forEachWithIndex_from_to()
    {
        // TODO: Support indexed traversal for OrderedMapAdapter.
        assertThrows(UnsupportedOperationException.class, () -> this.newWith(3, 2, 1).forEachWithIndex(0, 1, (each, index) -> { }));
    }

    @Override
    @Test
    public void ReversibleIterable_reverseForEach()
    {
        // TODO: Support reverseForEach() for OrderedMapAdapter.
        assertThrows(UnsupportedOperationException.class, () -> this.newWith(3, 2, 1).reverseForEach(each -> { }));
    }

    @Override
    @Test
    public void RichIterable_detect()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    public void RichIterable_detectOptionalNull()
    {
        // TODO: Optimize detectOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(1, null, 3).detectOptional(Objects::isNull));
    }

    @Override
    @Test
    public void RichIterable_minBy_maxBy()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    public void RichIterable_minByOptional_maxByOptional()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    public void RichIterable_iterationOrder()
    {
        // TODO: Optimize anySatisfy(), allSatisfy(), noneSatisfy(), and detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).anySatisfy(each -> false));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).allSatisfy(each -> true));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).noneSatisfy(each -> false));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> false));
    }

    @Override
    @Test
    public void InternalIterable_forEachWith()
    {
        // TODO: Optimize forEachWith() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).forEachWith((each, parameter) -> { }, 10));
    }

    @Override
    @Test
    public void InternalIterable_forEachWithIndex()
    {
        // TODO: Optimize forEachWithIndex() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).forEachWithIndex((each, index) -> { }));
    }

    @Override
    @Test
    public void RichIterable_into()
    {
        // TODO: Optimize into() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).into(Lists.mutable.empty()));
    }

    @Override
    @Test
    public void RichIterable_toList()
    {
        // TODO: Optimize toList() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toList());
    }

    @Override
    @Test
    public void RichIterable_toSortedList()
    {
        // TODO: Optimize toSortedList() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toSortedList());
    }

    @Override
    @Test
    public void RichIterable_toSet()
    {
        // TODO: Optimize toSet() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toSet());
    }

    @Override
    @Test
    public void RichIterable_toSortedSet()
    {
        // TODO: Optimize toSortedSet() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toSortedSet());
    }

    @Override
    @Test
    public void RichIterable_toBag()
    {
        // TODO: Optimize toBag() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toBag());
    }

    @Override
    @Test
    public void RichIterable_toSortedBag()
    {
        // TODO: Optimize toSortedBag() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toSortedBag());
    }

    @Override
    @Test
    public void RichIterable_reduceInPlaceCollector()
    {
        // TODO: Optimize toList() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).toList());
    }

    public static class OrderedMapAdapterNoIterator<K, V> extends OrderedMapAdapter<K, V>
    {
        public OrderedMapAdapterNoIterator(Map<K, V> delegate)
        {
            super(delegate);
        }

        @Override
        public Iterator<V> iterator()
        {
            throw new AssertionError("No iteration patterns should delegate to iterator()");
        }

        @Override
        public MutableCollection<V> values()
        {
            return CollectionAdapter.adapt(new CollectionNoIterator<>(super.values()));
        }
    }

    public static class CollectionNoIterator<V> extends AbstractCollection<V>
    {
        private final Collection<V> delegate;

        public CollectionNoIterator(Collection<V> delegate)
        {
            this.delegate = delegate;
        }

        @Override
        public Iterator<V> iterator()
        {
            throw new AssertionError("No iteration patterns should delegate to iterator()");
        }

        @Override
        public void forEach(Consumer<? super V> action)
        {
            this.delegate.forEach(action);
        }

        @Override
        public int size()
        {
            return this.delegate.size();
        }

        @Override
        public boolean contains(Object object)
        {
            return this.delegate.contains(object);
        }

        @Override
        public Object[] toArray()
        {
            return this.delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] array)
        {
            return this.delegate.toArray(array);
        }

        @Override
        public void clear()
        {
            this.delegate.clear();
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

        @Override
        public boolean allowsSerialization()
        {
            return false;
        }

        @SafeVarargs
        @Override
        public final <T> Set<T> newWith(T... elements)
        {
            Random random = new Random(CURRENT_TIME_MILLIS);
            MutableOrderedMap<T, Object> result = new OrderedMapAdapterNoIterator<>(new LinkedHashMap<>());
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
        @Override
        public boolean allowsSerialization()
        {
            return false;
        }

        @SafeVarargs
        @Override
        public final <T> Collection<T> newWith(T... elements)
        {
            return OrderedMapAdapterNoIteratorTest.this.newWith(elements).values();
        }
    }
}
