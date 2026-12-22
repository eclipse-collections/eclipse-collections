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

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

import org.eclipse.collections.api.ParallelIterable;
import org.eclipse.collections.api.PrimitiveIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.ImmutableCollection;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.SetIterable;
import org.eclipse.collections.impl.collector.Collectors2;
import org.eclipse.collections.impl.utility.Iterate;
import org.junit.jupiter.params.provider.Arguments;

/**
 * Argument sources for the method-category tests. Each argument is a {@code (Class, Path)} pair: the type under test and
 * the source file holding its Javadoc category index.
 * <p>
 * "Automatic" types are expected to have their Javadoc index match reflection exactly, while "manual" types are only
 * expected to contain every reflected method and no unknown categories.
 */
final class CategoryTestSources
{
    private static final Path API_SOURCE_ROOT = Path.of("..", "eclipse-collections-api", "src", "main", "java");
    private static final Path COLLECTIONS_SOURCE_ROOT = Path.of("..", "eclipse-collections", "src", "main", "java");
    private static final Path GENERATED_SOURCE_ROOT =
            Path.of("..", "eclipse-collections-api", "target", "generated-sources", "java");

    private CategoryTestSources()
    {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    static Stream<Arguments> all()
    {
        return Stream.concat(automatic(), manual());
    }

    static Stream<Arguments> automatic()
    {
        return Stream.concat(
                Stream.of(
                        Arguments.of(MutableCollection.class, sourcePath(API_SOURCE_ROOT, MutableCollection.class)),
                        Arguments.of(ImmutableCollection.class, sourcePath(API_SOURCE_ROOT, ImmutableCollection.class)),
                        Arguments.of(MutableList.class, sourcePath(API_SOURCE_ROOT, MutableList.class)),
                        Arguments.of(ImmutableList.class, sourcePath(API_SOURCE_ROOT, ImmutableList.class)),
                        Arguments.of(ListIterable.class, sourcePath(API_SOURCE_ROOT, ListIterable.class)),
                        Arguments.of(MutableSet.class, sourcePath(API_SOURCE_ROOT, MutableSet.class)),
                        Arguments.of(ImmutableSet.class, sourcePath(API_SOURCE_ROOT, ImmutableSet.class)),
                        Arguments.of(SetIterable.class, sourcePath(API_SOURCE_ROOT, SetIterable.class)),
                        Arguments.of(PrimitiveIterable.class, sourcePath(API_SOURCE_ROOT, PrimitiveIterable.class)),
                        Arguments.of(ParallelIterable.class, sourcePath(API_SOURCE_ROOT, ParallelIterable.class)),
                        Arguments.of(Iterate.class, sourcePath(COLLECTIONS_SOURCE_ROOT, Iterate.class))),
                generatedImplementationsOf(PrimitiveIterable.class));
    }

    static Stream<Arguments> manual()
    {
        return Stream.of(
                Arguments.of(RichIterable.class, sourcePath(API_SOURCE_ROOT, RichIterable.class)));
    }

    private static Stream<Arguments> generatedImplementationsOf(Class<?> type)
    {
        // Assumes implementations are in the same package as the type, but in the generated source tree.
        Path packageDirectory = GENERATED_SOURCE_ROOT.resolve(type.getPackageName().replace('.', '/'));
        try (Stream<Path> generatedSources = Files.list(packageDirectory))
        {
            return generatedSources
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .map(CategoryTestSources::loadClass)
                    .filter(candidate -> CategoryTestSources.directlyImplements(candidate, type))
                    .collect(Collectors2.toSortedListBy(Class::getName))
                    .stream()
                    .map(candidate -> Arguments.of(candidate, sourcePath(GENERATED_SOURCE_ROOT, candidate)));
        }
        catch (IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    private static Class<?> loadClass(Path sourcePath)
    {
        String relativeName = GENERATED_SOURCE_ROOT.relativize(sourcePath).toString();
        String className = relativeName
                .substring(0, relativeName.length() - ".java".length())
                .replace(File.separatorChar, '.');
        try
        {
            return Class.forName(className, false, CategoryTestSources.class.getClassLoader());
        }
        catch (ClassNotFoundException exception)
        {
            throw new AssertionError("Could not load generated class " + className, exception);
        }
    }

    private static boolean directlyImplements(Class<?> candidate, Class<?> type)
    {
        return !candidate.equals(type)
                && (type.equals(candidate.getSuperclass()) || Arrays.asList(candidate.getInterfaces()).contains(type));
    }

    private static Path sourcePath(Path sourceRoot, Class<?> type)
    {
        return sourceRoot.resolve(type.getName().replace('.', '/') + ".java");
    }
}
