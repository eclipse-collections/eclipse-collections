/*
 * Copyright (c) 2021 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.lazy;

import java.util.Locale;

import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.block.function.AddFunction;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.math.IntegerSum;
import org.eclipse.collections.impl.math.Sum;
import org.eclipse.collections.impl.math.SumProcedure;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LazyIterableAdapterTest extends AbstractLazyIterableTestCase
{
    private static final Logger LOGGER = LoggerFactory.getLogger(LazyIterableAdapterTest.class);

    @Override
    protected <T> LazyIterable<T> newWith(T... elements)
    {
        return new LazyIterableAdapter<>(FastList.newListWith(elements));
    }

    @Test
    public void forEach()
    {
        LazyIterable<Integer> select = new LazyIterableAdapter<>(Interval.oneTo(5));
        Sum sum = new IntegerSum(0);
        select.forEach(new SumProcedure<>(sum));
        assertEquals(15, sum.getValue().intValue());
    }

    @Test
    public void into()
    {
        int sum = new LazyIterableAdapter<>(Interval.oneTo(5)).into(FastList.newList()).injectInto(0, AddFunction.INTEGER_TO_INT);
        assertEquals(15, sum);
    }

    @Test
    public void forEachWithIndex()
    {
        LazyIterable<Integer> select = new LazyIterableAdapter<>(Interval.oneTo(5));
        Sum sum = new IntegerSum(0);
        select.forEachWithIndex((object, index) -> {
            sum.add(object);
            sum.add(index);

            LOGGER.info("value={} index={}", object, index);
        });
        assertEquals(25, sum.getValue().intValue());
    }

    @Override
    @Test
    public void iterator()
    {
        LazyIterable<Integer> select = new LazyIterableAdapter<>(Interval.oneTo(5));
        Sum sum = new IntegerSum(0);
        for (Integer each : select)
        {
            sum.add(each);
        }
        assertEquals(15, sum.getValue().intValue());
    }

    @Test
    public void forEachWith()
    {
        LazyIterable<Integer> select = new LazyIterableAdapter<>(Interval.oneTo(5));
        Sum sum = new IntegerSum(0);
        select.forEachWith((each, aSum) -> aSum.add(each), sum);
        assertEquals(15, sum.getValue().intValue());
    }

    @Override
    @Test
    public void distinct()
    {
        super.distinct();
        LazyIterable<Integer> iterable = new LazyIterableAdapter<>(FastList.newListWith(3, 2, 2, 4, 1, 3, 1, 5));
        assertEquals(
                FastList.newListWith(3, 2, 4, 1, 5),
                iterable.distinct().toList());
    }

    @Override
    @Test
    public void distinctBy()
    {
        super.distinctBy();

        assertEquals(
                Lists.immutable.with("A", "b", "c", "D", "E"),
                this.newWith("A", "a", "b", "c", "B", "D", "d", "E", "e").distinctBy(String::toLowerCase).toList());

        assertEquals(
                Lists.immutable.empty(),
                this.<String>newWith().distinctBy(String::toLowerCase).toList());

        // null is a key like any other
        assertEquals(
                Lists.immutable.with("A", "b"),
                this.newWith("A", "b", "C").distinctBy(each -> "b".equals(each) ? each : null).toList());

        // Deferred, evaluates the function once per element, and starts over on each evaluation
        MutableList<String> evaluated = Lists.mutable.empty();
        LazyIterable<String> distinct = this.newWith("A", "a", "b", "B").distinctBy(each ->
        {
            evaluated.add(each);
            return each.toLowerCase(Locale.ROOT);
        });
        assertEquals(Lists.immutable.empty(), evaluated);
        assertEquals(Lists.immutable.with("A", "b"), distinct.toList());
        assertEquals(Lists.immutable.with("A", "a", "b", "B"), evaluated);
        assertEquals(Lists.immutable.with("A", "b"), distinct.toList());
        evaluated.clear();

        // Short circuits, and never passes a duplicate to the predicate
        assertEquals("b", distinct.detect(each -> !"A".equals(each)));
        assertEquals("b", distinct.detectOptional(each -> !"A".equals(each)).get());
        assertTrue(distinct.anySatisfy("b"::equals));
        assertFalse(distinct.allSatisfy("A"::equals));
        assertFalse(distinct.noneSatisfy("b"::equals));
        assertEquals(
                Lists.immutable.with("A", "a", "b", "A", "a", "b", "A", "a", "b", "A", "a", "b", "A", "a", "b"),
                evaluated);
        assertFalse(distinct.anySatisfy("a"::equals));
        assertTrue(distinct.allSatisfy(each -> !"a".equals(each)));
        assertTrue(distinct.noneSatisfy("a"::equals));
    }
}
