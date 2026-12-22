/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.lazy;

import java.util.Iterator;
import java.util.Optional;

import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.primitive.ObjectIntProcedure;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.block.procedure.AdaptObjectIntProcedureToProcedure;
import org.eclipse.collections.impl.lazy.iterator.SelectIterator;
import org.eclipse.collections.impl.utility.Iterate;

/**
 * A DistinctByIterable is an iterable that eliminates duplicates from a source iterable as it iterates,
 * comparing elements by the results of a function.
 *
 * @since 14.0
 */
public class DistinctByIterable<T, V>
        extends AbstractLazyIterable<T>
{
    private final Iterable<T> adapted;
    private final Function<? super T, ? extends V> function;

    public DistinctByIterable(Iterable<T> newAdapted, Function<? super T, ? extends V> function)
    {
        this.adapted = newAdapted;
        this.function = function;
    }

    @Override
    public void each(Procedure<? super T> procedure)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        Iterate.forEach(this.adapted, each ->
        {
            if (seenSoFar.add(this.function.valueOf(each)))
            {
                procedure.value(each);
            }
        });
    }

    @Override
    public void forEachWithIndex(ObjectIntProcedure<? super T> objectIntProcedure)
    {
        this.each(new AdaptObjectIntProcedureToProcedure<>(objectIntProcedure));
    }

    @Override
    public boolean anySatisfy(Predicate<? super T> predicate)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return Iterate.anySatisfy(this.adapted, each -> seenSoFar.add(this.function.valueOf(each)) && predicate.accept(each));
    }

    @Override
    public boolean allSatisfy(Predicate<? super T> predicate)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return Iterate.allSatisfy(this.adapted, each -> !seenSoFar.add(this.function.valueOf(each)) || predicate.accept(each));
    }

    @Override
    public boolean noneSatisfy(Predicate<? super T> predicate)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return Iterate.allSatisfy(this.adapted, each -> !seenSoFar.add(this.function.valueOf(each)) || !predicate.accept(each));
    }

    @Override
    public T detect(Predicate<? super T> predicate)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return Iterate.detect(this.adapted, each -> seenSoFar.add(this.function.valueOf(each)) && predicate.accept(each));
    }

    @Override
    public Optional<T> detectOptional(Predicate<? super T> predicate)
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return Iterate.detectOptional(this.adapted, each -> seenSoFar.add(this.function.valueOf(each)) && predicate.accept(each));
    }

    @Override
    public Iterator<T> iterator()
    {
        MutableSet<V> seenSoFar = Sets.mutable.empty();

        return new SelectIterator<>(this.adapted, each -> seenSoFar.add(this.function.valueOf(each)));
    }
}
