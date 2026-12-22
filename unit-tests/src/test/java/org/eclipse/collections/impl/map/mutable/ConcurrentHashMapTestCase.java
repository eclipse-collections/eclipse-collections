/*
 * Copyright (c) 2021 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.map.mutable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Spliterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.stream.IntStream;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.parallel.ParallelIterate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class ConcurrentHashMapTestCase extends MutableMapTestCase
{
    protected ExecutorService executor;

    @BeforeEach
    public void setUp()
    {
        this.executor = Executors.newFixedThreadPool(20);
    }

    @AfterEach
    public void tearDown()
    {
        this.executor.shutdown();
    }

    @Override
    protected abstract <K, V> ConcurrentMutableMap<K, V> newMap();

    @Override
    @Test
    public void updateValue()
    {
        super.updateValue();

        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        ParallelIterate.forEach(Interval.oneTo(100), each -> map.updateValue(each % 10, () -> 0, integer -> integer + 1), 1, this.executor);
        assertEquals(Interval.zeroTo(9).toSet(), map.keySet());
        assertEquals(FastList.newList(Collections.nCopies(10, 10)), FastList.newList(map.values()));
    }

    @Override
    @Test
    public void updateValue_collisions()
    {
        super.updateValue_collisions();

        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        MutableList<Integer> list = Interval.oneTo(100).toList().shuffleThis();
        ParallelIterate.forEach(list, each -> map.updateValue(each % 50, () -> 0, integer -> integer + 1), 1, this.executor);
        assertEquals(Interval.zeroTo(49).toSet(), map.keySet());
        assertEquals(
                FastList.newList(Collections.nCopies(50, 2)),
                FastList.newList(map.values()),
                HashBag.newBag(map.values()).toStringOfItemToCount());
    }

    @Override
    @Test
    public void updateValueWith()
    {
        super.updateValueWith();

        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        ParallelIterate.forEach(Interval.oneTo(100), each -> map.updateValueWith(each % 10, () -> 0, (integer, parameter) -> {
            assertEquals("test", parameter);
            return integer + 1;
        }, "test"), 1, this.executor);
        assertEquals(Interval.zeroTo(9).toSet(), map.keySet());
        assertEquals(FastList.newList(Collections.nCopies(10, 10)), FastList.newList(map.values()));
    }

    @Override
    @Test
    public void updateValueWith_collisions()
    {
        super.updateValueWith_collisions();

        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        MutableList<Integer> list = Interval.oneTo(200).toList().shuffleThis();
        ParallelIterate.forEach(list, each -> map.updateValueWith(each % 100, () -> 0, (integer, parameter) -> {
            assertEquals("test", parameter);
            return integer + 1;
        }, "test"), 1, this.executor);
        assertEquals(Interval.zeroTo(99).toSet(), map.keySet());
        assertEquals(
                FastList.newList(Collections.nCopies(100, 2)),
                FastList.newList(map.values()),
                HashBag.newBag(map.values()).toStringOfItemToCount());
    }

    @Test
    public void keySetValuesEntrySetSpliteratorsAreConcurrentAndNotSized()
    {
        ConcurrentMap<Integer, String> map = this.newMap();
        map.put(1, "1");

        Spliterator<Integer> ks = map.keySet().spliterator();
        assertFalse(ks.hasCharacteristics(Spliterator.ORDERED));
        assertTrue(ks.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(ks.hasCharacteristics(Spliterator.SORTED));
        assertFalse(ks.hasCharacteristics(Spliterator.SIZED));
        assertTrue(ks.hasCharacteristics(Spliterator.NONNULL));
        assertFalse(ks.hasCharacteristics(Spliterator.IMMUTABLE));
        assertTrue(ks.hasCharacteristics(Spliterator.CONCURRENT));
        assertFalse(ks.hasCharacteristics(Spliterator.SUBSIZED));

        Spliterator<String> vs = map.values().spliterator();
        assertFalse(vs.hasCharacteristics(Spliterator.ORDERED));
        assertFalse(vs.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(vs.hasCharacteristics(Spliterator.SORTED));
        assertFalse(vs.hasCharacteristics(Spliterator.SIZED));
        assertTrue(vs.hasCharacteristics(Spliterator.NONNULL));
        assertFalse(vs.hasCharacteristics(Spliterator.IMMUTABLE));
        assertTrue(vs.hasCharacteristics(Spliterator.CONCURRENT));
        assertFalse(vs.hasCharacteristics(Spliterator.SUBSIZED));

        Spliterator<Map.Entry<Integer, String>> es = map.entrySet().spliterator();
        assertFalse(es.hasCharacteristics(Spliterator.ORDERED));
        assertTrue(es.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(es.hasCharacteristics(Spliterator.SORTED));
        assertFalse(es.hasCharacteristics(Spliterator.SIZED));
        assertTrue(es.hasCharacteristics(Spliterator.NONNULL));
        assertFalse(es.hasCharacteristics(Spliterator.IMMUTABLE));
        assertTrue(es.hasCharacteristics(Spliterator.CONCURRENT));
        assertFalse(es.hasCharacteristics(Spliterator.SUBSIZED));
    }

    @Test
    public void computeIfAbsent()
    {
        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        ParallelIterate.forEach(Interval.oneTo(100), each ->
        {
            map.computeIfAbsent(each % 10, k -> k + 1);
        }, 1, this.executor);
        assertEquals(Interval.zeroTo(9).toSet(), map.keySet());
        for (int i = 0; i < 10; i++)
        {
            assertEquals(Integer.valueOf(i + 1), map.get(i));
        }
    }

    @Test
    public void computeIfPresent()
    {
        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        for (int i = 0; i < 10; i++)
        {
            map.put(i, 0);
        }
        ParallelIterate.forEach(Interval.oneTo(100), each ->
        {
            map.computeIfPresent(each % 10, (k, v) -> v + 1);
        }, 1, this.executor);
        assertEquals(Interval.zeroTo(9).toSet(), map.keySet());
        assertEquals(Collections.nCopies(10, 10), Lists.mutable.withAll(map.values()));
    }

    @Test
    public void compute()
    {
        ConcurrentMutableMap<Integer, Integer> map = this.newMap();
        ParallelIterate.forEach(Interval.oneTo(100), each ->
        {
            map.compute(each % 10, (k, v) -> v == null ? 1 : v + 1);
        }, 1, this.executor);
        assertEquals(Interval.zeroTo(9).toSet(), map.keySet());
        assertEquals(Collections.nCopies(10, 10), Lists.mutable.withAll(map.values()));
    }

    @Test
    public void raceConditionReproductionTest()
    {
        ConcurrentMap<Integer, String> eclipseMap = this.newMap();
        IntStream.range(0, 200000)
                .boxed()
                .forEach(i -> eclipseMap.put(i, String.valueOf(i)));

        CompletableFuture.allOf(
                CompletableFuture.runAsync(
                        () -> eclipseMap.values()
                                .stream()
                                .peek(s -> randomWait())
                                .toArray(String[]::new)),
                CompletableFuture.runAsync(
                        () -> IntStream.range(200000, 400000)
                                .boxed()
                                .peek(i -> randomWait())
                                .forEach(i -> eclipseMap.put(i, String.valueOf(i))))).join();
    }

    /**
     * A thread that waits for a resize to finish must not lose its interrupt status.
     * See <a href="https://github.com/eclipse-collections/eclipse-collections/issues/2010">#2010</a>.
     */
    @Test
    public void waitForAllResizersPreservesInterruptStatus() throws Exception
    {
        Class<?> resizeContainerClass = Class.forName(this.newMap().getClass().getName() + "$ResizeContainer");
        Constructor<?> constructor = resizeContainerClass.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        Object nextArray = constructor.getParameterTypes()[0] == AtomicReferenceArray.class
                ? new AtomicReferenceArray<>(16)
                : new Object[16];
        // A new container starts with one active resizer, so waitForAllResizers() blocks until it is released.
        Object resizeContainer = constructor.newInstance(nextArray, 8);
        Method waitForAllResizers = resizeContainerClass.getDeclaredMethod("waitForAllResizers");
        waitForAllResizers.setAccessible(true);
        Method decrementResizerAndNotify = resizeContainerClass.getDeclaredMethod("decrementResizerAndNotify");
        decrementResizerAndNotify.setAccessible(true);

        AtomicBoolean interruptedAfterWait = new AtomicBoolean();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread waiter = new Thread(() ->
        {
            Thread.currentThread().interrupt();
            try
            {
                waitForAllResizers.invoke(resizeContainer);
                interruptedAfterWait.set(Thread.currentThread().isInterrupted());
            }
            catch (Throwable t)
            {
                failure.set(t);
            }
        });
        waiter.start();

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (waiter.isAlive() && waiter.getState() != Thread.State.WAITING && System.nanoTime() < deadline)
        {
            Thread.yield();
        }
        assertEquals(Thread.State.WAITING, waiter.getState());

        decrementResizerAndNotify.invoke(resizeContainer);
        waiter.join(TimeUnit.SECONDS.toMillis(10));

        assertFalse(waiter.isAlive());
        assertNull(failure.get());
        assertTrue(interruptedAfterWait.get(), "The interrupt status was cleared while waiting for resizers");
    }

    private static void randomWait()
    {
        try
        {
            if (ThreadLocalRandom.current().nextInt(1000) == 0)
            {
                Thread.sleep(1);
            }
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }
}
