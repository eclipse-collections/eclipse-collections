/*
 * Copyright (c) 2021 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.api.set;

import org.eclipse.collections.api.annotation.category.Converting;
import org.eclipse.collections.api.annotation.category.Filtering;
import org.eclipse.collections.api.annotation.category.Grouping;
import org.eclipse.collections.api.annotation.category.Iterating;
import org.eclipse.collections.api.annotation.category.Mutating;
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
import org.eclipse.collections.api.factory.primitive.BooleanSets;
import org.eclipse.collections.api.factory.primitive.ByteSets;
import org.eclipse.collections.api.factory.primitive.CharSets;
import org.eclipse.collections.api.factory.primitive.DoubleSets;
import org.eclipse.collections.api.factory.primitive.FloatSets;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.factory.primitive.ShortSets;
import org.eclipse.collections.api.multimap.set.MutableSetMultimap;
import org.eclipse.collections.api.ordered.OrderedIterable;
import org.eclipse.collections.api.partition.set.PartitionMutableSet;
import org.eclipse.collections.api.set.primitive.MutableBooleanSet;
import org.eclipse.collections.api.set.primitive.MutableByteSet;
import org.eclipse.collections.api.set.primitive.MutableCharSet;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.set.primitive.MutableFloatSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableShortSet;
import org.eclipse.collections.api.tuple.Pair;

/**
 * A MutableSet is an extension java.util.Set which provides methods matching the Smalltalk Collection protocol.
 * <p>
 * The methods in MutableSet are organized into method categories via category annotations.
 * Links are provided below as a convenience to help discover specific methods in Javadoc.
 *
 * <ul>
 * <li><b>Converting 🔌</b>
 * <ul><li>
 * {@link #clone()}, {@link #newEmpty()}, {@link #toImmutable()}, {@link #toImmutableSet()}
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
 * {@link #asSynchronized()}, {@link #asUnmodifiable()}, {@link #tap(Procedure)}
 * </li></ul>
 * <li><b>Mutating 🧬</b>
 * <ul><li>
 * {@link #with(Object)}, {@link #withAll(Iterable)}, {@link #without(Object)}, {@link #withoutAll(Iterable)}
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
public interface MutableSet<T>
        extends UnsortedSetIterable<T>, MutableSetIterable<T>, Cloneable
{
    @Override
    @Mutating
    default MutableSet<T> with(T element)
    {
        this.add(element);
        return this;
    }

    @Override
    @Mutating
    default MutableSet<T> without(T element)
    {
        this.remove(element);
        return this;
    }

    @Override
    @Mutating
    default MutableSet<T> withAll(Iterable<? extends T> elements)
    {
        this.addAllIterable(elements);
        return this;
    }

    @Override
    @Mutating
    default MutableSet<T> withoutAll(Iterable<? extends T> elements)
    {
        this.removeAllIterable(elements);
        return this;
    }

    @Override
    @Converting
    MutableSet<T> newEmpty();

    @Converting
    MutableSet<T> clone();

    @Override
    @Iterating
    MutableSet<T> tap(Procedure<? super T> procedure);

    @Override
    @Filtering
    MutableSet<T> select(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> MutableSet<T> selectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    MutableSet<T> reject(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> MutableSet<T> rejectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    PartitionMutableSet<T> partition(Predicate<? super T> predicate);

    @Override
    @Filtering
    <P> PartitionMutableSet<T> partitionWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Override
    @Filtering
    <S> MutableSet<S> selectInstancesOf(Class<S> clazz);

    @Override
    @Transforming
    <V> MutableSet<V> collect(Function<? super T, ? extends V> function);

    @Override
    @Transforming
    default MutableBooleanSet collectBoolean(BooleanFunction<? super T> booleanFunction)
    {
        return this.collectBoolean(booleanFunction, BooleanSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableByteSet collectByte(ByteFunction<? super T> byteFunction)
    {
        return this.collectByte(byteFunction, ByteSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableCharSet collectChar(CharFunction<? super T> charFunction)
    {
        return this.collectChar(charFunction, CharSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableDoubleSet collectDouble(DoubleFunction<? super T> doubleFunction)
    {
        return this.collectDouble(doubleFunction, DoubleSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableFloatSet collectFloat(FloatFunction<? super T> floatFunction)
    {
        return this.collectFloat(floatFunction, FloatSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableIntSet collectInt(IntFunction<? super T> intFunction)
    {
        return this.collectInt(intFunction, IntSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableLongSet collectLong(LongFunction<? super T> longFunction)
    {
        return this.collectLong(longFunction, LongSets.mutable.empty());
    }

    @Override
    @Transforming
    default MutableShortSet collectShort(ShortFunction<? super T> shortFunction)
    {
        return this.collectShort(shortFunction, ShortSets.mutable.empty());
    }

    @Override
    @Transforming
    <P, V> MutableSet<V> collectWith(Function2<? super T, ? super P, ? extends V> function, P parameter);

    @Override
    @Transforming
    <V> MutableSet<V> collectIf(Predicate<? super T> predicate, Function<? super T, ? extends V> function);

    @Override
    @Transforming
    <V> MutableSet<V> flatCollect(Function<? super T, ? extends Iterable<V>> function);

    /**
     * @since 9.2
     */
    @Override
    @Transforming
    default <P, V> MutableSet<V> flatCollectWith(Function2<? super T, ? super P, ? extends Iterable<V>> function, P parameter)
    {
        return this.flatCollect(each -> function.apply(each, parameter));
    }

    /**
     * Returns an unmodifiable view of the set.
     *
     * @return an unmodifiable view of this set
     */
    @Override
    @Iterating
    MutableSet<T> asUnmodifiable();

    @Override
    @Iterating
    MutableSet<T> asSynchronized();

    /**
     * Returns an immutable copy of this set. If the set is immutable, it returns itself.
     */
    @Override
    @Converting
    ImmutableSet<T> toImmutable();

    @Override
    @Grouping
    <V> MutableSetMultimap<V, T> groupBy(Function<? super T, ? extends V> function);

    @Override
    @Grouping
    <V> MutableSetMultimap<V, T> groupByEach(Function<? super T, ? extends Iterable<V>> function);

    /**
     * @deprecated in 6.0. Use {@link OrderedIterable#zip(Iterable)} instead.
     */
    @Override
    @Transforming
    @Deprecated
    <S> MutableSet<Pair<T, S>> zip(Iterable<S> that);

    /**
     * @deprecated in 6.0. Use {@link OrderedIterable#zipWithIndex()} instead.
     */
    @Override
    @Transforming
    @Deprecated
    MutableSet<Pair<T, Integer>> zipWithIndex();

    @Override
    @SetAlgebra
    MutableSet<T> union(SetIterable<? extends T> set);

    @Override
    @SetAlgebra
    MutableSet<T> intersect(SetIterable<? extends T> set);

    @Override
    @SetAlgebra
    MutableSet<T> difference(SetIterable<? extends T> subtrahendSet);

    @Override
    @SetAlgebra
    MutableSet<T> symmetricDifference(SetIterable<? extends T> setB);

    @Override
    @SetAlgebra
    MutableSet<UnsortedSetIterable<T>> powerSet();

    /**
     * Converts the MutableSet to the default ImmutableSet implementation.
     *
     * @since 11.0
     */
    @Override
    @Converting
    default ImmutableSet<T> toImmutableSet()
    {
        return this.toImmutable();
    }
}
