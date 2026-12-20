/*
 * Copyright (c) 2022 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.api.set;

import java.util.Set;

import org.eclipse.collections.api.annotation.category.Converting;
import org.eclipse.collections.api.annotation.category.Filtering;
import org.eclipse.collections.api.annotation.category.Grouping;
import org.eclipse.collections.api.annotation.category.Iterating;
import org.eclipse.collections.api.annotation.category.SetAlgebra;
import org.eclipse.collections.api.annotation.category.Transforming;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.primitive.BooleanFunction;
import org.eclipse.collections.api.block.function.primitive.ByteFunction;
import org.eclipse.collections.api.block.function.primitive.CharFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.function.primitive.ShortFunction;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.predicate.Predicate2;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.multimap.set.ImmutableSetMultimap;
import org.eclipse.collections.api.ordered.OrderedIterable;
import org.eclipse.collections.api.partition.set.PartitionImmutableSet;
import org.eclipse.collections.api.set.primitive.ImmutableBooleanSet;
import org.eclipse.collections.api.set.primitive.ImmutableByteSet;
import org.eclipse.collections.api.set.primitive.ImmutableCharSet;
import org.eclipse.collections.api.set.primitive.ImmutableDoubleSet;
import org.eclipse.collections.api.set.primitive.ImmutableFloatSet;
import org.eclipse.collections.api.set.primitive.ImmutableIntSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.ImmutableShortSet;
import org.eclipse.collections.api.tuple.Pair;

/**
 * ImmutableSet is the non-modifiable equivalent interface to {@link MutableSet}. {@link MutableSet#toImmutable()} will
 * give you an appropriately trimmed implementation of ImmutableSet. All ImmutableSet implementations must implement
 * the java.util.Set interface in order to satisfy the equals() contract and be compared against other set structures
 * like UnifiedSet or HashSet.
 * <p>
 * The methods in ImmutableSet are organized into method categories via category annotations.
 * Links are provided below as a convenience to help discover specific methods in Javadoc.
 *
 * <ul>
 * <li><b>Converting 🔌</b>
 * <ul><li>
 * {@link #castToSet()}, {@link #newWith(Object)}, {@link #newWithAll(Iterable)}, {@link #newWithout(Object)},
 * {@link #newWithoutAll(Iterable)}, {@link #toImmutableSet()}
 * </li></ul>
 * <li><b>Filtering 🚰</b>
 * <ul><li>
 * {@link #partition(Predicate)}, {@link #partitionWith(Predicate2, Object)}, {@link #reject(Predicate)},
 * {@link #rejectWith(Predicate2, Object)}, {@link #select(Predicate)}, {@link #selectInstancesOf(Class)},
 * {@link #selectWith(Predicate2, Object)}
 * </li></ul>
 * <li><b>Grouping 🏘️</b>
 * <ul><li>
 * {@link #groupBy(Function)}, {@link #groupByEach(Function)}
 * </li></ul>
 * <li><b>Iterating 🔄</b>
 * <ul><li>
 * {@link #tap(Procedure)}
 * </li></ul>
 * <li><b>SetAlgebra 🧮</b>
 * <ul><li>
 * {@link #difference(SetIterable)}, {@link #intersect(SetIterable)}, {@link #powerSet()},
 * {@link #symmetricDifference(SetIterable)}, {@link #union(SetIterable)}
 * </li></ul>
 * <li><b>Transforming 🦋</b>
 * <ul><li>
 * {@link #collect(Function)}, {@link #collectBoolean(BooleanFunction)}, {@link #collectByte(ByteFunction)},
 * {@link #collectChar(CharFunction)}, {@link #collectDouble(DoubleFunction)}, {@link #collectFloat(FloatFunction)},
 * {@link #collectIf(Predicate, Function)}, {@link #collectInt(IntFunction)}, {@link #collectLong(LongFunction)},
 * {@link #collectShort(ShortFunction)}, {@link #collectWith(Function2, Object)}, {@link #flatCollect(Function)},
 * {@link #flatCollectWith(Function2, Object)}, {@link #zip(Iterable)}, {@link #zipWithIndex()}
 * </li></ul>
 * </ul>
 */
public interface ImmutableSet<T>
        extends UnsortedSetIterable<T>, ImmutableSetIterable<T>
{
    @Override
    @Converting
    ImmutableSet<T> newWith(T element);

    @Override
    @Converting
    ImmutableSet<T> newWithout(T element);

    @Override
    @Converting
    ImmutableSet<T> newWithAll(Iterable<? extends T> elements);

    @Override
    @Converting
    ImmutableSet<T> newWithoutAll(Iterable<? extends T> elements);

    @Override
    @Iterating
    ImmutableSet<T> tap(Procedure<? super T> procedure);

    @Override
    @Filtering
    ImmutableSet<T> select(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> ImmutableSet<T> selectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    ImmutableSet<T> reject(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> ImmutableSet<T> rejectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    PartitionImmutableSet<T> partition(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> PartitionImmutableSet<T> partitionWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    <S> ImmutableSet<S> selectInstancesOf(Class<S> clazz);

    @Override
    @Transforming
    <V> ImmutableSet<V> collect(Function<? super T, ? extends V> function);

    @Override
    @Transforming
    ImmutableBooleanSet collectBoolean(BooleanFunction<? super T> booleanFunction);

    @Override
    @Transforming
    ImmutableByteSet collectByte(ByteFunction<? super T> byteFunction);

    @Override
    @Transforming
    ImmutableCharSet collectChar(CharFunction<? super T> charFunction);

    @Override
    @Transforming
    ImmutableDoubleSet collectDouble(DoubleFunction<? super T> doubleFunction);

    @Override
    @Transforming
    ImmutableFloatSet collectFloat(FloatFunction<? super T> floatFunction);

    @Override
    @Transforming
    ImmutableIntSet collectInt(IntFunction<? super T> intFunction);

    @Override
    @Transforming
    ImmutableLongSet collectLong(LongFunction<? super T> longFunction);

    @Override
    @Transforming
    ImmutableShortSet collectShort(ShortFunction<? super T> shortFunction);

    @Override
    @Transforming
    <P, V> ImmutableSet<V> collectWith(Function2<? super T, ? super P, ? extends V> function, P parameter);

    @Override
    @Transforming
    <V> ImmutableSet<V> collectIf(Predicate<? super T> predicate, Function<? super T, ? extends V> function);

    @Override
    @Transforming
    <V> ImmutableSet<V> flatCollect(Function<? super T, ? extends Iterable<V>> function);

    /**
     * @since 9.2
     */
    @Override
    @Transforming
    default <P, V> ImmutableSet<V> flatCollectWith(Function2<? super T, ? super P, ? extends Iterable<V>> function, P parameter)
    {
        return this.flatCollect(each -> function.apply(each, parameter));
    }

    @Override
    @Grouping
    <V> ImmutableSetMultimap<V, T> groupBy(Function<? super T, ? extends V> function);

    @Override
    @Grouping
    <V> ImmutableSetMultimap<V, T> groupByEach(Function<? super T, ? extends Iterable<V>> function);

    /**
     * @deprecated in 6.0. Use {@link OrderedIterable#zip(Iterable)} instead.
     */
    @Override
    @Transforming
    @Deprecated
    <S> ImmutableSet<Pair<T, S>> zip(Iterable<S> that);

    /**
     * @deprecated in 6.0. Use {@link OrderedIterable#zipWithIndex()} instead.
     */
    @Override
    @Transforming
    @Deprecated
    ImmutableSet<Pair<T, Integer>> zipWithIndex();

    @Converting
    Set<T> castToSet();

    @Override
    @SetAlgebra
    ImmutableSet<T> union(SetIterable<? extends T> set);

    @Override
    @SetAlgebra
    ImmutableSet<T> intersect(SetIterable<? extends T> set);

    @Override
    @SetAlgebra
    ImmutableSet<T> difference(SetIterable<? extends T> subtrahendSet);

    @Override
    @SetAlgebra
    ImmutableSet<T> symmetricDifference(SetIterable<? extends T> setB);

    @Override
    @SetAlgebra
    ImmutableSet<UnsortedSetIterable<T>> powerSet();

    /**
     * Overrides toImmutableSet in RichIterable to return this.
     *
     * @since 11.0
     */
    @Override
    @Converting
    default ImmutableSet<T> toImmutableSet()
    {
        return this;
    }
}
