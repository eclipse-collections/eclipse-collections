/*
 * Copyright (c) 2022 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.stack.immutable;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.stack.ImmutableStack;
import org.eclipse.collections.api.tuple.Pair;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ImmutableArrayStackTest extends ImmutableStackFactoryTest
{
    @Override
    protected <T> ImmutableStack<T> newStackWith(T... elements)
    {
        return ImmutableArrayStack.newStackWith(elements);
    }

    @Override
    protected <T> ImmutableStack<T> newStackFromTopToBottom(T... elements)
    {
        return ImmutableArrayStack.newStackFromTopToBottom(elements);
    }

    @Override
    protected <T> ImmutableStack<T> newStackFromTopToBottom(Iterable<T> elements)
    {
        return ImmutableArrayStack.newStackFromTopToBottom(elements);
    }

    @Override
    protected <T> ImmutableStack<T> newStack(Iterable<T> elements)
    {
        return ImmutableArrayStack.newStack(elements);
    }

    @Override
    @Test
    public void distinct()
    {
        // This deprecated implementation explicitly does not support distinct().
        assertThrows(UnsupportedOperationException.class, () -> this.newStackWith(1, 1).distinct());
    }

    @Override
    @Test
    public void distinct()
    {
        super.distinct();

        assertEquals(
                Lists.immutable.with(5, 4, 3),
                ImmutableArrayStack.newStackFromTopToBottom(5, 5, 4, 3, 4).distinct().toList());
        assertEquals(
                Lists.immutable.empty(),
                ImmutableArrayStack.newStack().distinct().toList());
    }

    @Test
    public void popMultipleElements()
    {
        ImmutableStack<Integer> stack = this.newStackWith(1, 2, 3);
        assertEquals(this.newStackWith(1), stack.pop(2));
        assertEquals(this.newStackWith(), stack.pop(3));
        assertEquals(this.newStackWith(1, 2, 3), stack);
    }

    @Test
    public void peekAndPopMultipleElements()
    {
        ImmutableStack<Integer> stack = this.newStackWith(1, 2, 3);
        Pair<ListIterable<Integer>, ImmutableStack<Integer>> result = stack.peekAndPop(2);
        assertEquals(Lists.fixedSize.of(3, 2), result.getOne());
        assertEquals(this.newStackWith(1), result.getTwo());
        assertEquals(this.newStackWith(1, 2, 3), stack);
    }
}
