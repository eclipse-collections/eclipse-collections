/*
 * Copyright (c) 2026 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.api;

import java.util.Comparator;

import org.eclipse.collections.api.annotation.Beta;
import org.eclipse.collections.api.annotation.category.Aggregating;
import org.eclipse.collections.api.annotation.category.Converting;
import org.eclipse.collections.api.annotation.category.Counting;
import org.eclipse.collections.api.annotation.category.Filtering;
import org.eclipse.collections.api.annotation.category.Finding;
import org.eclipse.collections.api.annotation.category.Grouping;
import org.eclipse.collections.api.annotation.category.Iterating;
import org.eclipse.collections.api.annotation.category.Testing;
import org.eclipse.collections.api.annotation.category.Transforming;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.predicate.Predicate2;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.Procedure2;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.Multimap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;

/**
 * A ParallelIterable is RichIterable which will defer evaluation for certain methods like select, reject, collect, etc.
 * Any methods that do not return a ParallelIterable when called will cause evaluation to be forced. Evaluation occurs
 * in parallel. All code blocks passed in must be stateless or thread-safe.
 *
 * The methods in ParallelIterable are organized into method categories via category annotations.
 * Links are provided below as a convenience to help discover specific methods in Javadoc.
 *
 * <ul>
 * <li><b>Aggregating 📊</b>
 * <ul><li>
 * {@link #aggregateBy(Function, Function0, Function2)}, {@link #aggregateInPlaceBy(Function, Function0, Procedure2)},
 * {@link #sumOfDouble(DoubleFunction)}, {@link #sumOfFloat(FloatFunction)}, {@link #sumOfInt(IntFunction)},
 * {@link #sumOfLong(LongFunction)}
 * </li></ul>
 * <li><b>Converting 🔌</b>
 * <ul><li>
 * {@link #appendString(Appendable)}, {@link #appendString(Appendable, String)},
 * {@link #appendString(Appendable, String, String, String)}, {@link #makeString()},
 * {@link #makeString(Function, String, String, String)}, {@link #makeString(String)},
 * {@link #makeString(String, String, String)}, {@link #toArray()}, {@link #toArray(Object[])}, {@link #toBag()},
 * {@link #toList()}, {@link #toMap(Function, Function)}, {@link #toSet()}, {@link #toSortedBag()},
 * {@link #toSortedBag(Comparator)}, {@link #toSortedBagBy(Function)}, {@link #toSortedList()},
 * {@link #toSortedList(Comparator)}, {@link #toSortedListBy(Function)},
 * {@link #toSortedMap(Comparator, Function, Function)}, {@link #toSortedMap(Function, Function)},
 * {@link #toSortedSet()}, {@link #toSortedSet(Comparator)}, {@link #toSortedSetBy(Function)}
 * </li></ul>
 * <li><b>Counting 🔢</b>
 * <ul><li>
 * {@link #count(Predicate)}, {@link #countWith(Predicate2, Object)}
 * </li></ul>
 * <li><b>Filtering 🚰</b>
 * <ul><li>
 * {@link #asUnique()}, {@link #collectIf(Predicate, Function)}, {@link #reject(Predicate)},
 * {@link #rejectWith(Predicate2, Object)}, {@link #select(Predicate)}, {@link #selectInstancesOf(Class)},
 * {@link #selectWith(Predicate2, Object)}
 * </li></ul>
 * <li><b>Finding 🔎</b>
 * <ul><li>
 * {@link #detect(Predicate)}, {@link #detectIfNone(Predicate, Function0)}, {@link #detectWith(Predicate2, Object)},
 * {@link #detectWithIfNone(Predicate2, Object, Function0)}, {@link #max()}, {@link #max(Comparator)},
 * {@link #maxBy(Function)}, {@link #min()}, {@link #min(Comparator)}, {@link #minBy(Function)}
 * </li></ul>
 * <li><b>Grouping 🏘️</b>
 * <ul><li>
 * {@link #groupBy(Function)}, {@link #groupByEach(Function)}, {@link #groupByUniqueKey(Function)}
 * </li></ul>
 * <li><b>Iterating 🔄</b>
 * <ul><li>
 * {@link #forEach(Procedure)}, {@link #forEachWith(Procedure2, Object)}
 * </li></ul>
 * <li><b>Testing 🧪</b>
 * <ul><li>
 * {@link #allSatisfy(Predicate)}, {@link #allSatisfyWith(Predicate2, Object)}, {@link #anySatisfy(Predicate)},
 * {@link #anySatisfyWith(Predicate2, Object)}, {@link #noneSatisfy(Predicate)},
 * {@link #noneSatisfyWith(Predicate2, Object)}
 * </li></ul>
 * <li><b>Transforming 🦋</b>
 * <ul><li>
 * {@link #collect(Function)}, {@link #collectIf(Predicate, Function)}, {@link #collectWith(Function2, Object)},
 * {@link #flatCollect(Function)}
 * </li></ul>
 * </ul>
 * @since 5.0
 */
@Beta
public interface ParallelIterable<T>
{
    @Filtering
    ParallelIterable<T> asUnique();

    /**
     * Creates a parallel iterable for selecting elements from the current iterable.
     */
    @Filtering
    ParallelIterable<T> select(Predicate<? super T> predicate);

    @Filtering
    <P> ParallelIterable<T> selectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Filtering
    <S> ParallelIterable<S> selectInstancesOf(Class<S> clazz);

    /**
     * Creates a parallel iterable for rejecting elements from the current iterable.
     */
    @Filtering
    ParallelIterable<T> reject(Predicate<? super T> predicate);

    @Filtering
    <P> ParallelIterable<T> rejectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    /**
     * Creates a parallel iterable for collecting elements from the current iterable.
     */
    @Transforming
    <V> ParallelIterable<V> collect(Function<? super T, ? extends V> function);

    @Transforming
    <P, V> ParallelIterable<V> collectWith(Function2<? super T, ? super P, ? extends V> function, P parameter);

    /**
     * Creates a parallel iterable for selecting and collecting elements from the current iterable.
     */
    @Filtering
    @Transforming
    <V> ParallelIterable<V> collectIf(Predicate<? super T> predicate, Function<? super T, ? extends V> function);

    /**
     * Creates a parallel flattening iterable for the current iterable.
     */
    @Transforming
    <V> ParallelIterable<V> flatCollect(Function<? super T, ? extends Iterable<V>> function);

    @Iterating
    void forEach(Procedure<? super T> procedure);

    @Iterating
    <P> void forEachWith(Procedure2<? super T, ? super P> procedure, P parameter);

    @Finding
    T detect(Predicate<? super T> predicate);

    @Finding
    <P> T detectWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Finding
    T detectIfNone(Predicate<? super T> predicate, Function0<? extends T> function);

    @Finding
    <P> T detectWithIfNone(Predicate2<? super T, ? super P> predicate, P parameter, Function0<? extends T> function);

    @Counting
    int count(Predicate<? super T> predicate);

    @Counting
    <P> int countWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Testing
    boolean anySatisfy(Predicate<? super T> predicate);

    @Testing
    <P> boolean anySatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Testing
    boolean allSatisfy(Predicate<? super T> predicate);

    @Testing
    <P> boolean allSatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Testing
    boolean noneSatisfy(Predicate<? super T> predicate);

    @Testing
    <P> boolean noneSatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter);

    @Converting
    MutableList<T> toList();

    @Converting
    default MutableList<T> toSortedList()
    {
        return this.toList().toSortedList();
    }

    @Converting
    MutableList<T> toSortedList(Comparator<? super T> comparator);

    @Converting
    <V extends Comparable<? super V>> MutableList<T> toSortedListBy(Function<? super T, ? extends V> function);

    @Converting
    MutableSet<T> toSet();

    @Converting
    MutableSortedSet<T> toSortedSet();

    @Converting
    MutableSortedSet<T> toSortedSet(Comparator<? super T> comparator);

    @Converting
    <V extends Comparable<? super V>> MutableSortedSet<T> toSortedSetBy(Function<? super T, ? extends V> function);

    @Converting
    MutableBag<T> toBag();

    @Converting
    MutableSortedBag<T> toSortedBag();

    @Converting
    MutableSortedBag<T> toSortedBag(Comparator<? super T> comparator);

    @Converting
    <V extends Comparable<? super V>> MutableSortedBag<T> toSortedBagBy(Function<? super T, ? extends V> function);

    @Converting
    <NK, NV> MutableMap<NK, NV> toMap(Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction);

    @Converting
    <NK, NV> MutableSortedMap<NK, NV> toSortedMap(Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction);

    @Converting
    <NK, NV> MutableSortedMap<NK, NV> toSortedMap(Comparator<? super NK> comparator, Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction);

    @Converting
    default Object[] toArray()
    {
        throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".toArray() not implemented yet");
    }

    @Converting
    <T1> T1[] toArray(T1[] target);

    @Finding
    T min(Comparator<? super T> comparator);

    @Finding
    T max(Comparator<? super T> comparator);

    @Finding
    T min();

    @Finding
    T max();

    @Finding
    <V extends Comparable<? super V>> T minBy(Function<? super T, ? extends V> function);

    @Finding
    <V extends Comparable<? super V>> T maxBy(Function<? super T, ? extends V> function);

    /**
     * Returns the final long result of evaluating function for each element of the iterable in parallel
     * and adding the results together.
     *
     * @since 6.0
     */
    @Aggregating
    long sumOfInt(IntFunction<? super T> function);

    /**
     * Returns the final double result of evaluating function for each element of the iterable in parallel
     * and adding the results together. It uses Kahan summation algorithm to reduce numerical error.
     *
     * @since 6.0
     */
    @Aggregating
    double sumOfFloat(FloatFunction<? super T> function);

    /**
     * Returns the final long result of evaluating function for each element of the iterable in parallel
     * and adding the results together.
     *
     * @since 6.0
     */
    @Aggregating
    long sumOfLong(LongFunction<? super T> function);

    /**
     * Returns the final double result of evaluating function for each element of the iterable in parallel
     * and adding the results together. It uses Kahan summation algorithm to reduce numerical error.
     *
     * @since 6.0
     */
    @Aggregating
    double sumOfDouble(DoubleFunction<? super T> function);

    @Converting
    default String makeString()
    {
        return this.makeString(", ");
    }

    @Converting
    default String makeString(String separator)
    {
        return this.makeString("", separator, "");
    }

    @Converting
    default String makeString(String start, String separator, String end)
    {
        Appendable stringBuilder = new StringBuilder();
        this.appendString(stringBuilder, start, separator, end);
        return stringBuilder.toString();
    }

    @Converting
    default String makeString(Function<? super T, Object> function, String start, String separator, String end)
    {
        return this.collect(function).makeString(start, separator, end);
    }

    @Converting
    default void appendString(Appendable appendable)
    {
        this.appendString(appendable, ", ");
    }

    @Converting
    default void appendString(Appendable appendable, String separator)
    {
        this.appendString(appendable, "", separator, "");
    }

    @Converting
    void appendString(Appendable appendable, String start, String separator, String end);

    @Grouping
    <V> Multimap<V, T> groupBy(Function<? super T, ? extends V> function);

    @Grouping
    <V> Multimap<V, T> groupByEach(Function<? super T, ? extends Iterable<V>> function);

    @Grouping
    <V> MapIterable<V, T> groupByUniqueKey(Function<? super T, ? extends V> function);

    @Aggregating
    <K, V> MapIterable<K, V> aggregateInPlaceBy(Function<? super T, ? extends K> groupBy, Function0<? extends V> zeroValueFactory, Procedure2<? super V, ? super T> mutatingAggregator);

    @Aggregating
    <K, V> MapIterable<K, V> aggregateBy(Function<? super T, ? extends K> groupBy, Function0<? extends V> zeroValueFactory, Function2<? super V, ? super T, ? extends V> nonMutatingAggregator);
}
