/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.api.annotation.category;

import java.lang.reflect.Method;
import java.util.Comparator;

import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.multimap.sortedset.MutableSortedSetMultimap;
import org.eclipse.collections.impl.block.factory.Functions;
import org.eclipse.collections.impl.factory.Multimaps;
import org.eclipse.collections.impl.test.category.CategoryIndex;
import org.eclipse.collections.impl.test.category.MethodCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that every declared method of the categorised types carries at least one category annotation.
 */
class CategoryAnnotationsTest
{
    @ParameterizedTest
    @MethodSource("org.eclipse.collections.api.annotation.category.CategoryTestSources#all")
    void allDeclaredMethodsAreAnnotated(Class<?> type)
    {
        CategoryIndex index = CategoryIndex.fromClass(type);
        assertTrue(
                index.methodsWithoutCategory().isEmpty(),
                () -> type.getSimpleName() + " has methods without a category annotation: "
                        + index.methodsWithoutCategory());
    }

    @Test
    public void plantumlMindMap()
    {
        CategoryIndex categoryIndex = CategoryIndex.fromClass(RichIterable.class);
        MutableSortedSetMultimap<MethodCategory, String> mindmapIndex =
                categoryIndex.categoryMethods()
                        .collectKeyMultiValues(
                                Functions.identity(),
                                Method::getName,
                                Multimaps.mutable.sortedSet.of(
                                        Comparator.<String>naturalOrder()));

        String startMindMap = """
                [plantuml, richiterable-mindmap, svg]
                @startmindmap
                """;

        StringBuilder builder = new StringBuilder();
        mindmapIndex.forEachKeyMultiValues(
                (c, r) -> {
                    builder.append("* " + c.toString() + "\n");
                    r.forEach(m -> builder.append("** " + m + "\n"));
                });

        String endMindMap = """
                @endmindmap""";

        String mindmap = startMindMap + builder.toString() + endMindMap;

        assertEquals("""
                [plantuml, richiterable-mindmap, svg]
                @startmindmap
                * Converting 🔌
                ** appendString
                ** into
                ** makeString
                ** toArray
                ** toBag
                ** toBiMap
                ** toImmutableBag
                ** toImmutableBiMap
                ** toImmutableList
                ** toImmutableMap
                ** toImmutableSet
                ** toImmutableSortedBag
                ** toImmutableSortedBagBy
                ** toImmutableSortedList
                ** toImmutableSortedListBy
                ** toImmutableSortedSet
                ** toImmutableSortedSetBy
                ** toList
                ** toMap
                ** toSet
                ** toSortedBag
                ** toSortedBagBy
                ** toSortedList
                ** toSortedListBy
                ** toSortedMap
                ** toSortedMapBy
                ** toSortedSet
                ** toSortedSetBy
                ** toString
                * Aggregating 📊
                ** aggregateBy
                ** aggregateInPlaceBy
                ** injectInto
                ** injectIntoDouble
                ** injectIntoFloat
                ** injectIntoInt
                ** injectIntoLong
                ** reduce
                ** reduceBy
                ** reduceInPlace
                ** sumByDouble
                ** sumByFloat
                ** sumByInt
                ** sumByLong
                ** sumOfDouble
                ** sumOfFloat
                ** sumOfInt
                ** sumOfLong
                ** summarizeDouble
                ** summarizeFloat
                ** summarizeInt
                ** summarizeLong
                * Counting 🔢
                ** count
                ** countBy
                ** countByEach
                ** countByWith
                ** countWith
                ** size
                * Testing 🧪
                ** allSatisfy
                ** allSatisfyWith
                ** anySatisfy
                ** anySatisfyWith
                ** contains
                ** containsAll
                ** containsAllArguments
                ** containsAllIterable
                ** containsAny
                ** containsAnyIterable
                ** containsBy
                ** containsNone
                ** containsNoneIterable
                ** isEmpty
                ** noneSatisfy
                ** noneSatisfyWith
                ** notEmpty
                * Transforming 🦋
                ** collect
                ** collectBoolean
                ** collectByte
                ** collectChar
                ** collectDouble
                ** collectFloat
                ** collectIf
                ** collectInt
                ** collectLong
                ** collectShort
                ** collectWith
                ** flatCollect
                ** flatCollectBoolean
                ** flatCollectByte
                ** flatCollectChar
                ** flatCollectDouble
                ** flatCollectFloat
                ** flatCollectInt
                ** flatCollectLong
                ** flatCollectShort
                ** flatCollectWith
                ** zip
                ** zipWithIndex
                * Iterating 🔄
                ** asLazy
                ** each
                ** forEach
                ** tap
                * Finding 🔎
                ** detect
                ** detectIfNone
                ** detectOptional
                ** detectWith
                ** detectWithIfNone
                ** detectWithOptional
                ** getAny
                ** getFirst
                ** getLast
                ** getOnly
                ** max
                ** maxBy
                ** maxByOptional
                ** maxOptional
                ** min
                ** minBy
                ** minByOptional
                ** minOptional
                * Grouping 🏘️
                ** chunk
                ** groupBy
                ** groupByAndCollect
                ** groupByEach
                ** groupByUniqueKey
                * Filtering 🚰
                ** partition
                ** partitionWith
                ** reject
                ** rejectWith
                ** select
                ** selectInstancesOf
                ** selectWith
                @endmindmap""", mindmap);
    }

    @Test
    public void mermaidMindMap()
    {
        CategoryIndex categoryIndex = CategoryIndex.fromClass(RichIterable.class);
        MutableSortedSetMultimap<MethodCategory, String> mindmapIndex =
                categoryIndex.categoryMethods()
                        .collectKeyMultiValues(
                                Functions.identity(),
                                Method::getName,
                                Multimaps.mutable.sortedSet.of(
                                        Comparator.<String>naturalOrder()));
        String startMindMap = """
                [mermaid]
                ....
                mindmap
                  root((RichIterable))
                """;

        StringBuilder builder = new StringBuilder();
        mindmapIndex.forEachKeyMultiValues(
                (c, r) -> {
                    builder.append("    " + c.toString() + "\n");
                    r.forEach(m -> builder.append("      " + m + "\n"));
                });

        String endMindMap = """
                ....""";

        String mindmap = startMindMap + builder.toString() + endMindMap;

        assertEquals("""
                [mermaid]
                ....
                mindmap
                  root((RichIterable))
                    Converting 🔌
                      appendString
                      into
                      makeString
                      toArray
                      toBag
                      toBiMap
                      toImmutableBag
                      toImmutableBiMap
                      toImmutableList
                      toImmutableMap
                      toImmutableSet
                      toImmutableSortedBag
                      toImmutableSortedBagBy
                      toImmutableSortedList
                      toImmutableSortedListBy
                      toImmutableSortedSet
                      toImmutableSortedSetBy
                      toList
                      toMap
                      toSet
                      toSortedBag
                      toSortedBagBy
                      toSortedList
                      toSortedListBy
                      toSortedMap
                      toSortedMapBy
                      toSortedSet
                      toSortedSetBy
                      toString
                    Aggregating 📊
                      aggregateBy
                      aggregateInPlaceBy
                      injectInto
                      injectIntoDouble
                      injectIntoFloat
                      injectIntoInt
                      injectIntoLong
                      reduce
                      reduceBy
                      reduceInPlace
                      sumByDouble
                      sumByFloat
                      sumByInt
                      sumByLong
                      sumOfDouble
                      sumOfFloat
                      sumOfInt
                      sumOfLong
                      summarizeDouble
                      summarizeFloat
                      summarizeInt
                      summarizeLong
                    Counting 🔢
                      count
                      countBy
                      countByEach
                      countByWith
                      countWith
                      size
                    Testing 🧪
                      allSatisfy
                      allSatisfyWith
                      anySatisfy
                      anySatisfyWith
                      contains
                      containsAll
                      containsAllArguments
                      containsAllIterable
                      containsAny
                      containsAnyIterable
                      containsBy
                      containsNone
                      containsNoneIterable
                      isEmpty
                      noneSatisfy
                      noneSatisfyWith
                      notEmpty
                    Transforming 🦋
                      collect
                      collectBoolean
                      collectByte
                      collectChar
                      collectDouble
                      collectFloat
                      collectIf
                      collectInt
                      collectLong
                      collectShort
                      collectWith
                      flatCollect
                      flatCollectBoolean
                      flatCollectByte
                      flatCollectChar
                      flatCollectDouble
                      flatCollectFloat
                      flatCollectInt
                      flatCollectLong
                      flatCollectShort
                      flatCollectWith
                      zip
                      zipWithIndex
                    Iterating 🔄
                      asLazy
                      each
                      forEach
                      tap
                    Finding 🔎
                      detect
                      detectIfNone
                      detectOptional
                      detectWith
                      detectWithIfNone
                      detectWithOptional
                      getAny
                      getFirst
                      getLast
                      getOnly
                      max
                      maxBy
                      maxByOptional
                      maxOptional
                      min
                      minBy
                      minByOptional
                      minOptional
                    Grouping 🏘️
                      chunk
                      groupBy
                      groupByAndCollect
                      groupByEach
                      groupByUniqueKey
                    Filtering 🚰
                      partition
                      partitionWith
                      reject
                      rejectWith
                      select
                      selectInstancesOf
                      selectWith
                ....""", mindmap);
    }
}
