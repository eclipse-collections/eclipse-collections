/*
 * Copyright (c) 2026 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.test.lazy;

import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.block.factory.Functions;
import org.eclipse.collections.impl.lazy.DistinctByIterable;
import org.eclipse.collections.test.RichIterableUniqueTestCase;
import org.eclipse.collections.test.list.TransformsToListTrait;
import org.junit.jupiter.api.Test;

/**
 * Covers {@link DistinctByIterable#iterator()}, which {@link DistinctByIterableTestNoIteratorTest} forbids.
 */
public class DistinctByIterableTest implements RichIterableUniqueTestCase, TransformsToListTrait
{
    @Override
    public <T> LazyIterable<T> newWith(T... elements)
    {
        return new DistinctByIterable<>(Lists.mutable.with(elements), Functions.getPassThru());
    }

    @Override
    public boolean allowsRemove()
    {
        return false;
    }

    @Override
    public boolean allowsSerialization()
    {
        return false;
    }

    @Override
    public <T> ListIterable<T> getExpectedFiltered(T... elements)
    {
        return Lists.immutable.with(elements);
    }

    @Override
    public <T> MutableList<T> newMutableForFilter(T... elements)
    {
        return Lists.mutable.with(elements);
    }

    @Override
    @Test
    public void Iterable_sanity_check()
    {
        // DistinctByIterable wraps an instance that has duplicates and behaves like it has no duplicates,
        // so the parent's sanity check doesn't apply; just verify construction doesn't throw.
        String s = "";
        this.newWith(s, s);
    }
}
