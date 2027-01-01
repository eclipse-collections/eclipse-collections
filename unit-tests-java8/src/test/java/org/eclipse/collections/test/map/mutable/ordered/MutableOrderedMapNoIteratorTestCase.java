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

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.tuple.ImmutableEntry;
import org.eclipse.collections.test.OrderedIterableNoIteratorTestCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public interface MutableOrderedMapNoIteratorTestCase extends MutableOrderedMapTestCase, OrderedIterableNoIteratorTestCase
{
    @Override
    @Test
    default void Iterable_remove()
    {
        OrderedIterableNoIteratorTestCase.super.Iterable_remove();
    }

    @Override
    @Test
    default void OrderedIterable_takeWhile()
    {
        MutableOrderedMapTestCase.super.OrderedIterable_takeWhile();
    }

    @Override
    @Test
    default void OrderedIterable_dropWhile()
    {
        MutableOrderedMapTestCase.super.OrderedIterable_dropWhile();
    }

    @Override
    @Test
    default void OrderedIterable_partitionWhile()
    {
        MutableOrderedMapTestCase.super.OrderedIterable_partitionWhile();
    }

    @Override
    @Test
    default void MutableMapIterable_entrySet_iterator_remove()
    {
        // TODO: Make entrySet().iterator() throw in the NoIterator maps, and delete this override.
        MutableOrderedMap<Integer, String> map = this.newWithKeysValues(3, "Three", 2, "Two", 1, "One");
        Iterator<Map.Entry<Integer, String>> iterator = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(ImmutableEntry.of(3, "Three"), iterator.next());
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(this.newWithKeysValues(2, "Two", 1, "One"), map);
    }

    @Override
    @Test
    default void MutableMapIterable_removeIf()
    {
        MutableOrderedMap<String, Integer> map = this.newWithKeysValues("A", 1, "B", 2, "C", 3);
        assertTrue(map.removeIf((key, value) -> value % 2 == 0));
        assertEquals(this.newWithKeysValues("A", 1, "C", 3), map);
        assertFalse(map.removeIf((key, value) -> value % 2 == 0));
        assertEquals(this.newWithKeysValues("A", 1, "C", 3), map);
    }

    @Override
    @Test
    default void MutableMapIterable_withoutAllKeys()
    {
        MutableOrderedMap<String, Integer> map = this.newWithKeysValues("A", 1, "B", 2, "C", 3);
        assertSame(map, map.withoutAllKeys(Lists.immutable.with("A", "C", "D")));
        assertEquals(this.newWithKeysValues("B", 2), map);
    }

    @Override
    @Test
    default void MutableMapIterable_updateValue()
    {
        MutableOrderedMap<Integer, Integer> map = this.newWithKeysValues(1, 10);
        assertEquals(11, map.updateValue(1, () -> 0, value -> value + 1));
        assertEquals(1, map.updateValue(2, () -> 0, value -> value + 1));
        assertEquals(this.newWithKeysValues(1, 11, 2, 1), map);
    }

    @Override
    @Test
    default void Object_toString()
    {
        // TODO: Optimize values().toString() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).values().toString());
    }

    @Override
    @Test
    default void Map_values_remove()
    {
        // TODO: Optimize values().remove() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).values().remove(2));
    }

    @Override
    @Test
    default void MapIterable_keysView_valuesView_keyValuesView()
    {
        // TODO: Optimize valuesView() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).valuesView().toBag());
    }

    @Override
    @Test
    default void OrderedIterable_getFirstOptional()
    {
        // TODO: Optimize getFirstOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getFirstOptional());
    }

    @Override
    @Test
    default void OrderedIterable_getFirstOptional_null_element()
    {
        // TODO: Optimize getFirstOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(new Object[]{null}).getFirstOptional());
    }

    @Override
    @Test
    default void OrderedIterable_getLastOptional()
    {
        // TODO: Optimize getLastOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getLastOptional());
    }

    @Override
    @Test
    default void OrderedIterable_getLastOptional_null_element()
    {
        // TODO: Optimize getLastOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(new Object[]{null}).getLastOptional());
    }

    @Override
    @Test
    default void RichIterable_anySatisfy_allSatisfy_noneSatisfy()
    {
        // TODO: Optimize anySatisfy(), allSatisfy(), and noneSatisfy() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).anySatisfy(each -> true));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).allSatisfy(each -> true));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).noneSatisfy(each -> true));
    }

    @Override
    @Test
    default void RichIterable_iterationOrder()
    {
        // TODO: Optimize anySatisfy(), allSatisfy(), noneSatisfy(), and detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).anySatisfy(each -> false));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).allSatisfy(each -> true));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).noneSatisfy(each -> false));
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> false));
    }

    @Override
    @Test
    default void RichIterable_containsAny()
    {
        // TODO: Optimize containsAny() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).containsAny(Lists.mutable.with(3)));
    }

    @Override
    @Test
    default void RichIterable_containsNone()
    {
        // TODO: Optimize containsNone() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).containsNone(Lists.mutable.with(3)));
    }

    @Override
    @Test
    default void RichIterable_detect()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    default void RichIterable_detectOptionalNull()
    {
        // TODO: Optimize detectOptional() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(1, null, 3).detectOptional(Objects::isNull));
    }

    @Override
    @Test
    default void RichIterable_minBy_maxBy()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    default void RichIterable_minByOptional_maxByOptional()
    {
        // TODO: Optimize detect() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).detect(each -> true));
    }

    @Override
    @Test
    default void RichIterable_getFirst()
    {
        // TODO: Optimize getFirst() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getFirst());
    }

    @Override
    @Test
    default void RichIterable_getLast()
    {
        // TODO: Optimize getLast() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getLast());
    }

    @Override
    @Test
    default void RichIterable_getLast_empty_null()
    {
        // TODO: Optimize getLast() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith().getLast());
    }

    @Override
    @Test
    default void RichIterable_getFirst_and_getLast()
    {
        // TODO: Optimize getFirst() and getLast() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getFirst());
        assertThrows(AssertionError.class, () -> this.newWith(3, 2, 1).getLast());
    }

    @Override
    @Test
    default void RichIterable_getOnly()
    {
        // TODO: Optimize getOnly() to avoid delegating to iterator().
        assertThrows(AssertionError.class, () -> this.newWith(3).getOnly());
    }
}
