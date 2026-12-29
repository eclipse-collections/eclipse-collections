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

import org.eclipse.collections.api.InternalIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.ParallelIterable;
import org.eclipse.collections.api.PrimitiveIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.ImmutableCollection;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.SetIterable;
import org.eclipse.collections.impl.utility.Iterate;
import org.eclipse.collections.impl.utility.LazyIterate;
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
    private static final Path PROJECT_ROOT = CategoryTestSources.findProjectRoot();
    private static final Path API_SOURCE_ROOT = PROJECT_ROOT.resolve("eclipse-collections-api/src/main/java");
    private static final Path COLLECTIONS_SOURCE_ROOT = PROJECT_ROOT.resolve("eclipse-collections/src/main/java");
    private static final Path GENERATED_SOURCE_ROOT =
            PROJECT_ROOT.resolve("eclipse-collections-api/target/generated-sources/java");

    private CategoryTestSources()
    {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    /**
     * Finds the repository root by walking up from the working directory until a directory containing both the API and
     * main collections source trees is found, so tests work regardless of the runner's working directory.
     */
    private static Path findProjectRoot()
    {
        Path workingDirectory = Path.of("").toAbsolutePath();
        for (Path candidate = workingDirectory; candidate != null; candidate = candidate.getParent())
        {
            if (Files.isDirectory(candidate.resolve("eclipse-collections-api/src/main/java"))
                    && Files.isDirectory(candidate.resolve("eclipse-collections/src/main/java")))
            {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not locate Eclipse Collections project root from " + workingDirectory);
    }

    static ImmutableList<Arguments> all()
    {
        return CategoryTestSources.automatic().newWithAll(CategoryTestSources.manual());
    }

    static ImmutableList<Arguments> automatic()
    {
        ImmutableList<Arguments> apiSources = Lists.immutable.with(
                        MutableCollection.class,
                        ImmutableCollection.class,
                        MutableList.class,
                        ImmutableList.class,
                        ListIterable.class,
                        MutableSet.class,
                        ImmutableSet.class,
                        SetIterable.class,
                        PrimitiveIterable.class,
                        ParallelIterable.class,
                        InternalIterable.class,
                        LazyIterable.class)
                .collectWith(CategoryTestSources::source, API_SOURCE_ROOT);
        ImmutableList<Arguments> collectionSources = Lists.immutable.with(
                        Iterate.class,
                        LazyIterate.class)
                .collectWith(CategoryTestSources::source, COLLECTIONS_SOURCE_ROOT);
        ImmutableList<Arguments> generatedSources =
                CategoryTestSources.generatedImplementationsOf(PrimitiveIterable.class);
        return Lists.mutable.withAll(apiSources)
                .withAll(collectionSources)
                .withAll(generatedSources)
                .toImmutableList();
    }

    static ImmutableList<Arguments> manual()
    {
        return Lists.immutable.with(CategoryTestSources.source(RichIterable.class, API_SOURCE_ROOT));
    }

    private static ImmutableList<Arguments> generatedImplementationsOf(Class<?> type)
    {
        // Assumes implementations are in the same package as the type, but in the generated source tree.
        Path packageDirectory = GENERATED_SOURCE_ROOT.resolve(type.getPackageName().replace('.', '/'));
        try (Stream<Path> generatedSources = Files.list(packageDirectory))
        {
            return Lists.immutable.fromStream(generatedSources)
                    .collectIf(CategoryTestSources::javaFiles, CategoryTestSources::loadClass)
                    .selectWith(CategoryTestSources::directlyImplements, type)
                    .collectWith(CategoryTestSources::source, GENERATED_SOURCE_ROOT);
        }
        catch (IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    private static boolean javaFiles(Path path)
    {
        return path.getFileName().toString().endsWith(".java");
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

    private static Arguments source(Class<?> type, Path sourceRoot)
    {
        return Arguments.of(type, sourceRoot.resolve(type.getName().replace('.', '/') + ".java"));
    }
}
