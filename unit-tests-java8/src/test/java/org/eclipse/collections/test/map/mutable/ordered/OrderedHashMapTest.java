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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedHashMap;
import org.eclipse.collections.impl.test.SerializeTestHelper;
import org.eclipse.collections.test.CollisionsTestCase;
import org.eclipse.collections.test.map.MapKeySetTestCase;
import org.eclipse.collections.test.map.MapValuesCollectionTestCase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class OrderedHashMapTest implements MutableOrderedMapTestCase
{
    private static final long CURRENT_TIME_MILLIS = System.currentTimeMillis();

    @Override
    public <T> MutableOrderedMap<Object, T> newWith(T... elements)
    {
        int i = elements.length;
        MutableOrderedMap<Object, T> result = new OrderedHashMap<>();
        for (T each : elements)
        {
            assertNull(result.put(i, each));
            i--;
        }
        return result;
    }

    private static int getOrderedKeyValuesOccupied(OrderedHashMap<?, ?> map)
    {
        return getIntField(map, "orderedKeyValuesOccupied");
    }

    private static int getIndicesHashTableLength(OrderedHashMap<?, ?> map)
    {
        try
        {
            Field field = OrderedHashMap.class.getDeclaredField("indicesHashTable");
            field.setAccessible(true);
            return ((int[]) field.get(map)).length;
        }
        catch (ReflectiveOperationException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static int getIndicesHashTableOccupied(OrderedHashMap<?, ?> map)
    {
        return getIntField(map, "indicesHashTableOccupied");
    }

    private static int getOrderedKeyValuesLength(OrderedHashMap<?, ?> map)
    {
        try
        {
            Field field = OrderedHashMap.class.getDeclaredField("orderedKeyValues");
            field.setAccessible(true);
            return ((Object[]) field.get(map)).length;
        }
        catch (ReflectiveOperationException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static int getOrderedKeyValueCapacity(OrderedHashMap<?, ?> map)
    {
        return getOrderedKeyValuesLength(map) >> 1;
    }

    private static int getIntField(OrderedHashMap<?, ?> map, String fieldName)
    {
        return (int) getField(map, fieldName);
    }

    private static Object getField(OrderedHashMap<?, ?> map, String fieldName)
    {
        try
        {
            Field field = OrderedHashMap.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(map);
        }
        catch (ReflectiveOperationException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Test
    public void Map_put()
    {
        MutableOrderedMapTestCase.super.Map_put();

        // Null key support
        OrderedHashMap<String, Integer> nullKeyMap = new OrderedHashMap<>();
        nullKeyMap.put("A", 1);
        nullKeyMap.put(null, 2);
        nullKeyMap.put("B", 3);

        assertEquals(Integer.valueOf(2), nullKeyMap.get(null));
        assertTrue(nullKeyMap.containsKey(null));
        assertEquals(Arrays.asList("A", null, "B"), new ArrayList<>(nullKeyMap.keySet()));

        nullKeyMap.put(null, 99);
        assertEquals(Arrays.asList("A", null, "B"), new ArrayList<>(nullKeyMap.keySet()));
        assertEquals(Integer.valueOf(99), nullKeyMap.get(null));

        assertEquals(Integer.valueOf(99), nullKeyMap.removeKey(null));
        assertFalse(nullKeyMap.containsKey(null));
        assertEquals(List.of("A", "B"), new ArrayList<>(nullKeyMap.keySet()));

        // Null value support
        OrderedHashMap<String, Integer> nullValMap = new OrderedHashMap<>();
        nullValMap.put("A", 1);
        nullValMap.put("B", null);
        nullValMap.put("C", 3);

        assertNull(nullValMap.get("B"));
        assertTrue(nullValMap.containsKey("B"));
        assertTrue(nullValMap.containsValue(null));
        assertEquals(3, nullValMap.size());

        nullValMap.put("B", 2);
        assertEquals(Integer.valueOf(2), nullValMap.get("B"));
        assertFalse(nullValMap.containsValue(null));

        nullValMap.put("A", null);
        assertNull(nullValMap.get("A"));
        assertTrue(nullValMap.containsValue(null));

        // Hash collisions preserve insertion order
        OrderedHashMap<Integer, String> collisionMap = new OrderedHashMap<>();
        for (int i = 0; i < 100; i++)
        {
            collisionMap.put(i, "v" + i);
        }
        List<Integer> keys = new ArrayList<>(collisionMap.keySet());
        for (int i = 0; i < 100; i++)
        {
            assertEquals(Integer.valueOf(i), keys.get(i));
        }

        collisionMap.removeKey(50);
        collisionMap.removeKey(25);
        collisionMap.removeKey(75);
        List<Integer> remaining = new ArrayList<>(collisionMap.keySet());
        int prev = -1;
        for (int key : remaining)
        {
            assertTrue(key > prev);
            prev = key;
        }

        // A map created with the no-argument constructor holds no arrays until its first put, and every operation works on it.
        {
            OrderedHashMap<Integer, Integer> defaultMap = new OrderedHashMap<>();
            assertNull(getField(defaultMap, "indicesHashTable"));
            assertNull(getField(defaultMap, "orderedKeyValues"));
            defaultMap.clear();
            assertNull(getField(defaultMap, "indicesHashTable"));
            assertNull(defaultMap.get(1));
            assertFalse(defaultMap.containsKey(1));
            assertFalse(defaultMap.containsValue(1));
            assertNull(defaultMap.removeKey(1));
            assertNull(defaultMap.remove(1));
            assertFalse(defaultMap.removeIf((key, value) -> true));
            assertNull(defaultMap.getIfAbsent(1, () -> null));
            assertEquals(0, defaultMap.size());
            assertTrue(defaultMap.isEmpty());
            assertTrue(defaultMap.keySet().isEmpty());
            assertTrue(defaultMap.values().isEmpty());
            assertTrue(defaultMap.entrySet().isEmpty());
            assertFalse(defaultMap.iterator().hasNext());
            assertFalse(defaultMap.keySet().iterator().hasNext());
            assertFalse(defaultMap.entrySet().iterator().hasNext());
            assertEquals("{}", defaultMap.toString());
            assertEquals(0, defaultMap.hashCode());
            assertEquals(new OrderedHashMap<>(), defaultMap);
            assertEquals(defaultMap, new LinkedHashMap<>());
            assertEquals(List.of(), new ArrayList<>(defaultMap.keySet()));
            defaultMap.forEachKeyValue((key, value) -> fail());
            defaultMap.forEachKey(key -> fail());
            defaultMap.forEachValue(value -> fail());
            assertNull(defaultMap.getFirst());
            assertNull(defaultMap.getLast());
            assertNull(getField(defaultMap, "indicesHashTable"));

            defaultMap.put(1, 1);
            assertEquals(8, getIndicesHashTableLength(defaultMap));
            assertEquals(10, getOrderedKeyValuesLength(defaultMap));
            assertEquals(5, getOrderedKeyValueCapacity(defaultMap));

            OrderedHashMap<Integer, Integer> map = new OrderedHashMap<>(16);

            assertEquals(32, getIndicesHashTableLength(map));
            assertEquals(42, getOrderedKeyValuesLength(map));
            assertEquals(21, getOrderedKeyValueCapacity(map));
        }

        // Growth: the sixth put into a default map exceeds its usable capacity of 5 and doubles the tables.
        {
            OrderedHashMap<Integer, Integer> map = new OrderedHashMap<>();
            for (int i = 0; i < 5; i++)
            {
                map.put(i, i);
            }

            assertEquals(8, getIndicesHashTableLength(map));
            assertEquals(10, getOrderedKeyValuesLength(map));
            assertEquals(5, getIndicesHashTableOccupied(map));
            assertEquals(5, getOrderedKeyValuesOccupied(map));

            map.put(5, 5);

            assertEquals(16, getIndicesHashTableLength(map));
            assertEquals(20, getOrderedKeyValuesLength(map));
            assertEquals(6, getIndicesHashTableOccupied(map));
            assertEquals(6, getOrderedKeyValuesOccupied(map));
        }

        // Compaction: index-table tombstones are cleared without growing.
        {
            OrderedHashMap<Integer, Integer> map = new OrderedHashMap<>(10);
            for (int i = 0; i < 10; i++)
            {
                map.put(i, i);
            }
            for (int i = 9; i >= 5; i--)
            {
                map.removeKey(i);
            }

            assertEquals(16, getIndicesHashTableLength(map));
            assertEquals(10, getIndicesHashTableOccupied(map));
            assertEquals(5, getOrderedKeyValuesOccupied(map));
            assertEquals(5, map.size());

            map.put(10, 10);

            assertEquals(16, getIndicesHashTableLength(map));
            assertEquals(20, getOrderedKeyValuesLength(map));
            assertEquals(6, getIndicesHashTableOccupied(map));
            assertEquals(6, getOrderedKeyValuesOccupied(map));
            assertEquals(6, map.size());
        }

        // Compaction: dense-storage tombstones are cleared without growing.
        {
            OrderedHashMap<Integer, Integer> map = new OrderedHashMap<>();
            map.put(0, 0);
            map.put(1, 1);

            while (getOrderedKeyValuesOccupied(map) < getOrderedKeyValueCapacity(map))
            {
                map.removeKey(0);
                map.put(0, 0);
                if (getOrderedKeyValuesOccupied(map) < getOrderedKeyValueCapacity(map))
                {
                    map.removeKey(1);
                    map.put(1, 1);
                }
            }

            assertEquals(8, getIndicesHashTableLength(map));
            assertEquals(10, getOrderedKeyValuesLength(map));
            assertEquals(5, getOrderedKeyValuesOccupied(map));
            assertEquals(2, map.size());

            map.removeKey(1);
            map.put(1, 1);

            assertEquals(8, getIndicesHashTableLength(map));
            assertEquals(10, getOrderedKeyValuesLength(map));
            assertEquals(2, getIndicesHashTableOccupied(map));
            assertEquals(2, getOrderedKeyValuesOccupied(map));
            assertEquals(2, map.size());
        }

        // Delete-heavy churn reuses the same capacity instead of growing.
        {
            OrderedHashMap<String, Integer> map = new OrderedHashMap<>();
            map.put("A", 1);
            map.put("B", 2);

            for (int i = 0; i < 10_000; i++)
            {
                assertEquals(Integer.valueOf(1), map.removeKey("A"));
                assertNull(map.put("A", 1));
                assertEquals(Integer.valueOf(2), map.removeKey("B"));
                assertNull(map.put("B", 2));
            }

            assertEquals(8, getIndicesHashTableLength(map));
            assertEquals(10, getOrderedKeyValuesLength(map));
            assertEquals(2, getIndicesHashTableOccupied(map));
            assertEquals(2, getOrderedKeyValuesOccupied(map));
            assertEquals(List.of("A", "B"), new ArrayList<>(map.keySet()));
        }
    }

    @Override
    @Test
    public void Map_remove()
    {
        MutableOrderedMapTestCase.super.Map_remove();

        // Probe chain: remove and reinsert, key still reachable
        OrderedHashMap<Integer, String> map = new OrderedHashMap<>();
        for (int i = 0; i < 1000; i++)
        {
            map.put(i, "v" + i);
        }
        for (int i = 100; i < 200; i++)
        {
            map.removeKey(i);
        }
        for (int i = 2000; i < 2100; i++)
        {
            map.put(i, "v" + i);
        }
        for (int i = 2000; i < 2100; i++)
        {
            map.removeKey(i);
        }
        for (int i = 0; i < 100; i++)
        {
            assertEquals("v" + i, map.get(i), "Key " + i + " should be reachable");
        }
        for (int i = 200; i < 1000; i++)
        {
            assertEquals("v" + i, map.get(i), "Key " + i + " should be reachable");
        }

        // Stress test: add/remove 4096 different keys
        OrderedHashMap<String, Integer> stressMap = new OrderedHashMap<>();
        for (int i = 0; i < 4096; i++)
        {
            stressMap.put(String.valueOf(i), i);
        }
        assertEquals(4096, stressMap.size());

        List<String> stressKeys = new ArrayList<>(stressMap.keySet());
        for (int i = 0; i < 4096; i++)
        {
            assertEquals(String.valueOf(i), stressKeys.get(i));
        }

        for (int i = 0; i < 4096; i++)
        {
            assertEquals(Integer.valueOf(i), stressMap.removeKey(String.valueOf(i)));
            if (i + 1 < 4096)
            {
                assertEquals(Integer.valueOf(i + 1), stressMap.get(String.valueOf(i + 1)));
            }
        }
        assertTrue(stressMap.isEmpty());

        // Stress test: repeated add/remove same key
        OrderedHashMap<String, Integer> repeatMap = new OrderedHashMap<>();
        for (int i = 0; i < 10_000; i++)
        {
            repeatMap.put("1", 1);
            assertEquals(1, repeatMap.size());
            assertEquals(Integer.valueOf(1), repeatMap.removeKey("1"));
            assertTrue(repeatMap.isEmpty());
        }
        assertEquals(0, getOrderedKeyValuesOccupied(repeatMap));

        // Cascading removal of trailing tombstones
        OrderedHashMap<String, Integer> cascadeMap = new OrderedHashMap<>();
        cascadeMap.put("A", 1);
        cascadeMap.put("B", 2);
        cascadeMap.put("C", 3);

        cascadeMap.removeKey("C");
        assertEquals(2, getOrderedKeyValuesOccupied(cascadeMap));
        assertEquals(2, cascadeMap.size());

        cascadeMap.put("D", 4);
        assertEquals(3, getOrderedKeyValuesOccupied(cascadeMap));
        cascadeMap.removeKey("B");
        assertEquals(3, getOrderedKeyValuesOccupied(cascadeMap));
        assertEquals(2, cascadeMap.size());

        cascadeMap.removeKey("D");
        assertEquals(1, getOrderedKeyValuesOccupied(cascadeMap));
        assertEquals(1, cascadeMap.size());

        assertEquals(Integer.valueOf(1), cascadeMap.get("A"));
        assertNull(cascadeMap.get("B"));
        assertNull(cascadeMap.get("C"));
        assertNull(cascadeMap.get("D"));

        // Cascading stops at live entries
        OrderedHashMap<String, Integer> cascadeMap2 = new OrderedHashMap<>();
        cascadeMap2.put("A", 1);
        cascadeMap2.put("B", 2);
        cascadeMap2.put("C", 3);
        cascadeMap2.put("D", 4);

        cascadeMap2.removeKey("B");
        cascadeMap2.removeKey("D");
        assertEquals(3, getOrderedKeyValuesOccupied(cascadeMap2));

        cascadeMap2.removeKey("C");
        assertEquals(1, getOrderedKeyValuesOccupied(cascadeMap2));

        assertEquals(Integer.valueOf(1), cascadeMap2.get("A"));
        assertEquals(1, cascadeMap2.size());

        OrderedHashMap<Integer, Integer> capacityMap = new OrderedHashMap<>(10);
        for (int i = 0; i < 9; i++)
        {
            capacityMap.put(i, i);
        }
        assertEquals(16, getIndicesHashTableLength(capacityMap));

        capacityMap.removeKey(1);
        capacityMap.removeKey(3);
        capacityMap.removeKey(5);
        capacityMap.put(100, 100);
        capacityMap.removeKey(7);

        assertEquals(6, capacityMap.size());
        assertEquals(10, getOrderedKeyValuesOccupied(capacityMap));

        capacityMap.put(101, 101);
        assertEquals(32, getIndicesHashTableLength(capacityMap));
        assertEquals(7, getOrderedKeyValuesOccupied(capacityMap));

        // Hash collision: remove first colliding key, second still reachable
        MutableOrderedMap<Integer, String> collisionMap = this.newWithKeysValues(
                CollisionsTestCase.COLLISION_1, "collision1",
                CollisionsTestCase.COLLISION_2, "collision2");
        assertEquals("collision1", collisionMap.get(CollisionsTestCase.COLLISION_1));
        assertEquals("collision2", collisionMap.get(CollisionsTestCase.COLLISION_2));

        collisionMap.remove(CollisionsTestCase.COLLISION_1);
        assertNull(collisionMap.get(CollisionsTestCase.COLLISION_1));
        assertEquals("collision2", collisionMap.get(CollisionsTestCase.COLLISION_2));

        collisionMap.remove(CollisionsTestCase.COLLISION_2);
        assertNull(collisionMap.get(CollisionsTestCase.COLLISION_2));
        assertTrue(collisionMap.isEmpty());

        // Hash collision: remove second colliding key, first still reachable
        MutableOrderedMap<Integer, String> collisionMap2 = this.newWithKeysValues(
                CollisionsTestCase.COLLISION_1, "collision1",
                CollisionsTestCase.COLLISION_2, "collision2",
                CollisionsTestCase.COLLISION_3, "collision3");

        collisionMap2.remove(CollisionsTestCase.COLLISION_2);
        assertEquals("collision1", collisionMap2.get(CollisionsTestCase.COLLISION_1));
        assertNull(collisionMap2.get(CollisionsTestCase.COLLISION_2));
        assertEquals("collision3", collisionMap2.get(CollisionsTestCase.COLLISION_3));

        // Hash collision chain with non-colliding key interspersed
        MutableOrderedMap<Integer, String> collisionMap3 = this.newWithKeysValues(
                CollisionsTestCase.COLLISION_1, "collision1",
                CollisionsTestCase.COLLISION_2, "collision2",
                CollisionsTestCase.COLLISION_3, "collision3",
                100, "hundred");

        collisionMap3.remove(CollisionsTestCase.COLLISION_1);
        collisionMap3.remove(CollisionsTestCase.COLLISION_3);
        assertNull(collisionMap3.get(CollisionsTestCase.COLLISION_1));
        assertEquals("collision2", collisionMap3.get(CollisionsTestCase.COLLISION_2));
        assertNull(collisionMap3.get(CollisionsTestCase.COLLISION_3));
        assertEquals("hundred", collisionMap3.get(100));

        OrderedHashMap<String, Integer> tombstoneMap = new OrderedHashMap<>();
        tombstoneMap.put("A", 1);
        tombstoneMap.put("B", 2);
        tombstoneMap.put("C", 3);
        tombstoneMap.put("D", 4);
        tombstoneMap.put("E", 5);
        tombstoneMap.removeKey("C");
        assertEquals(4, tombstoneMap.size());

        List<String> forEachWith = new ArrayList<>();
        tombstoneMap.forEachWith((value, prefix) -> forEachWith.add(prefix + value), "v");
        assertEquals(List.of("v1", "v2", "v4", "v5"), forEachWith);

        List<Integer> forEachWithIndexValues = new ArrayList<>();
        tombstoneMap.forEachWithIndex((value, index) -> forEachWithIndexValues.add(value));
        assertEquals(List.of(1, 2, 4, 5), forEachWithIndexValues);

        List<Integer> entrySetValues = new ArrayList<>();
        for (Map.Entry<String, Integer> each : tombstoneMap.entrySet())
        {
            entrySetValues.add(each.getValue());
        }
        assertEquals(List.of(1, 2, 4, 5), entrySetValues);

        assertEquals(List.of(4, 5), tombstoneMap.select(value -> value > 2));
        assertEquals(List.of(1, 2), tombstoneMap.reject(value -> value > 2));

        assertEquals(OrderedHashMap.newWithKeysValues("A", 1, "B", 2, "D", 4, "E", 5), tombstoneMap);
        assertEquals("{A=1, B=2, D=4, E=5}", tombstoneMap.toString());
    }

    @Override
    @Test
    public void Map_replaceAll()
    {
        MutableOrderedMapTestCase.super.Map_replaceAll();

        OrderedHashMap<String, Integer> map = new OrderedHashMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // Replace all values.
        map.replaceAll((key, value) -> value * 10);

        assertEquals(Integer.valueOf(10), map.get("A"));
        assertEquals(Integer.valueOf(20), map.get("B"));
        assertEquals(Integer.valueOf(30), map.get("C"));
        assertEquals(List.of("A", "B", "C"), new ArrayList<>(map.keySet()));

        // Replacing values with null must not remove keys.
        map.replaceAll((key, value) -> null);

        assertEquals(3, map.size());
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("B"));
        assertTrue(map.containsKey("C"));
        assertNull(map.get("A"));

        // An exception must leave previous entries modified
        // and the current and subsequent entries unchanged.
        OrderedHashMap<String, Integer> exceptionMap = new OrderedHashMap<>();
        exceptionMap.put("A", 1);
        exceptionMap.put("B", 2);
        exceptionMap.put("C", 3);

        RuntimeException exception = new RuntimeException("Test exception");

        RuntimeException actual = assertThrows(
                RuntimeException.class,
                () -> exceptionMap.replaceAll((key, value) -> {
                    if (key.equals("B"))
                    {
                        throw exception;
                    }
                    return value * 10;
                }));

        assertSame(exception, actual);
        assertEquals(Integer.valueOf(10), exceptionMap.get("A"));
        assertEquals(Integer.valueOf(2), exceptionMap.get("B"));
        assertEquals(Integer.valueOf(3), exceptionMap.get("C"));

        // Entries are visited in order, skipping removed ones
        OrderedHashMap<String, Integer> tombstoneMap = OrderedHashMap.newWithKeysValues("C", 3, "A", 1, "D", 4, "B", 2);
        tombstoneMap.removeKey("C");
        tombstoneMap.removeKey("D");
        List<String> visited = new ArrayList<>();
        tombstoneMap.replaceAll((key, value) ->
        {
            visited.add(key + value);
            return value * 10;
        });
        assertEquals(List.of("A1", "B2"), visited);
        assertEquals("{A=10, B=20}", tombstoneMap.toString());

        // Values are replaced in place, without hashing the keys
        AtomicInteger hashCodeCalls = new AtomicInteger();
        Object key = new Object()
        {
            @Override
            public boolean equals(Object other)
            {
                return this == other;
            }

            @Override
            public int hashCode()
            {
                hashCodeCalls.incrementAndGet();
                return 1;
            }
        };
        OrderedHashMap<Object, Integer> hashCodeMap = OrderedHashMap.newWithKeysValues(key, 1);
        assertEquals(1, hashCodeCalls.get());
        hashCodeMap.replaceAll((k, v) -> v + 1);
        assertEquals(1, hashCodeCalls.get());
        assertEquals(List.of(2), hashCodeMap.toList());
    }

    @Test
    public void OrderedHashMap_constructor()
    {
        assertThrows(IllegalArgumentException.class, () -> new OrderedHashMap<>(-1));
        new OrderedHashMap<>(0); // should not throw

        LinkedHashMap<String, Integer> source = new LinkedHashMap<>();
        source.put("C", 3);
        source.put("A", 1);
        source.put("B", 2);
        OrderedHashMap<String, Integer> fromMap = new OrderedHashMap<>(source);
        assertEquals(List.of("C", "A", "B"), new ArrayList<>(fromMap.keySet()));
        assertEquals(List.of(3, 1, 2), new ArrayList<>(fromMap.values()));

        source.put("D", 4);
        assertEquals(3, fromMap.size());

        OrderedHashMap<String, Integer> mapIterableSource = new OrderedHashMap<>();
        mapIterableSource.put("C", 3);
        mapIterableSource.put("A", 1);
        mapIterableSource.put("B", 2);
        OrderedHashMap<String, Integer> fromMapIterable = new OrderedHashMap<>((MapIterable<String, Integer>) mapIterableSource);
        assertEquals(List.of("C", "A", "B"), new ArrayList<>(fromMapIterable.keySet()));

        mapIterableSource.put("D", 4);
        assertEquals(3, fromMapIterable.size());

        OrderedHashMap<String, Integer> fromEmpty = new OrderedHashMap<>(new LinkedHashMap<>());
        assertTrue(fromEmpty.isEmpty());
    }

    @Override
    @Test
    public void Object_equals_hashCode()
    {
        MutableOrderedMapTestCase.super.Object_equals_hashCode();

        // Serialization preserves insertion order, including for an empty map.
        OrderedHashMap<String, Integer> map = OrderedHashMap.newWithKeysValues("A", 1, "B", 2, "C", 3);
        OrderedHashMap<String, Integer> deserialized = SerializeTestHelper.serializeDeserialize(map);
        assertEquals(map, deserialized);
        assertEquals(List.of("A", "B", "C"), new ArrayList<>(deserialized.keySet()));
        assertEquals(List.of(1, 2, 3), new ArrayList<>(deserialized.values()));
        assertEquals(List.of(Map.entry("A", 1), Map.entry("B", 2), Map.entry("C", 3)), new ArrayList<>(deserialized.entrySet()));
        assertTrue(SerializeTestHelper.serializeDeserialize(new OrderedHashMap<>()).isEmpty());

        // The entrySet view and its entries serialize too.
        Set<Map.Entry<String, Integer>> entrySet = SerializeTestHelper.serializeDeserialize(map.entrySet());
        assertEquals(map.entrySet(), entrySet);
        assertEquals(List.of(Map.entry("A", 1), Map.entry("B", 2), Map.entry("C", 3)), new ArrayList<>(entrySet));
        assertEquals(Map.entry("A", 1), SerializeTestHelper.serializeDeserialize(map.entrySet().iterator().next()));
    }

    @Test
    public void Object_clone()
    {
        OrderedHashMap<String, Integer> map = new OrderedHashMap<>();
        map.put("A", 1);
        assertThrows(UnsupportedOperationException.class, () -> map.clone());
    }

    @Override
    public <K, V> MutableOrderedMap<K, V> newWithKeysValues(Object... elements)
    {
        if (elements.length % 2 != 0)
        {
            fail(String.valueOf(elements.length));
        }

        // Exercise the static factories for the sizes they cover
        switch (elements.length)
        {
            case 0:
                return OrderedHashMap.newMap();
            case 2:
                return OrderedHashMap.newWithKeysValues((K) elements[0], (V) elements[1]);
            case 4:
                return OrderedHashMap.newWithKeysValues((K) elements[0], (V) elements[1], (K) elements[2], (V) elements[3]);
            case 6:
                return OrderedHashMap.newWithKeysValues((K) elements[0], (V) elements[1], (K) elements[2], (V) elements[3], (K) elements[4], (V) elements[5]);
            case 8:
                return OrderedHashMap.newWithKeysValues((K) elements[0], (V) elements[1], (K) elements[2], (V) elements[3], (K) elements[4], (V) elements[5], (K) elements[6], (V) elements[7]);
            default:
                MutableOrderedMap<K, V> result = new OrderedHashMap<>();
                for (int i = 0; i < elements.length; i += 2)
                {
                    assertNull(result.put((K) elements[i], (V) elements[i + 1]));
                }
                return result;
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
            MutableOrderedMap<T, Object> result = new OrderedHashMap<>();
            for (T element : elements)
            {
                assertNull(result.put(element, random.nextDouble()));
            }
            return result.keySet();
        }
    }

    @Nested
    public class ValuesCollectionView implements MapValuesCollectionTestCase
    {
        @Override
        public OrderingType getOrderingType()
        {
            return OrderingType.INSERTION_ORDER;
        }

        @SafeVarargs
        @Override
        public final <T> Collection<T> newWith(T... elements)
        {
            return OrderedHashMapTest.this.newWith(elements).values();
        }
    }
}
