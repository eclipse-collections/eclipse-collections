# Unrreleased

## Bug Fixes
* Fixed `SynchronizedMutableMap` (and `SynchronizedBiMap`, `SynchronizedSortedMap`) so that `computeIfAbsent`, `computeIfPresent`, `compute`, `replaceAll`, and `putIfAbsent` hold the lock across the entire operation. The Java default implementations were not atomic because they invoked `get()` and `put()` as two separate synchronized calls. ([#147](https://github.com/eclipse-collections/eclipse-collections/issues/147), [#500](https://github.com/eclipse-collections/eclipse-collections/issues/500))
* Fixed `ObjectBooleanHashMap` and `ObjectBooleanHashMapWithHashingStrategy` so that their `keysView()` iterators return `null` instead of an internal sentinel object for a null key. ([#2001](https://github.com/eclipse-collections/eclipse-collections/pull/2001))
* Bag `collect` / `collectWith` / `collectIf` / `flatCollect` / primitive `collect*` methods now apply the function once per occurrence instead of once per distinct element. Stateful functions behave correctly. ([#420](https://github.com/eclipse-collections/eclipse-collections/issues/420))

## Performance Improvements
* `UnifiedMap` and `UnifiedMapWithHashingStrategy` now provide single-lookup overrides for `computeIfAbsent`, `computeIfPresent`, and `compute`, reducing hash lookups from 2–3 (Java default) to 1. ([#147](https://github.com/eclipse-collections/eclipse-collections/issues/147), [#500](https://github.com/eclipse-collections/eclipse-collections/issues/500))

## New Features
* Added `collectEachOccurrences` / `collectWithEachOccurrences` and primitive `collectEachOccurrences*` methods on bags. These apply a pure function once per distinct element and preserve occurrence counts (including `addOccurrences` when the target is a bag). `Bag.countBy` / `countByWith` use this path. ([#420](https://github.com/eclipse-collections/eclipse-collections/issues/420))

## Documentation Changes
* Improved Javadoc for 'Sets' factory class ([#782](https://github.com/eclipse-collections/eclipse-collections/issues/782))
* Rewritten the category index for `RichIterable`
* Added Javadoc category index to:
  * `ImmutableCollection`
  * `ImmutableList`
  * `ImmutableSet`
  * `InternalIterable`
  * `Iterate`
  * `LazyIterable`
  * `LazyIterate`
  * `ListIterable`
  * `MutableCollection`
  * `MutableList`
  * `MutableSet`
  * `ParallelIterable`
  * `PrimitiveIterable`
  * `SetIterable`
  * Generated primitive iterable interfaces (e.g. `BooleanIterable`)

## API Changes
* Added category annotations package
* Added category annotations to:
  * `ImmutableCollection`
  * `ImmutableList`
  * `ImmutableSet`
  * `InternalIterable`
  * `Iterate`
  * `LazyIterable`
  * `LazyIterate`
  * `ListIterable`
  * `MutableCollection`
  * `MutableList`
  * `MutableSet`
  * `ParallelIterable`
  * `PrimitiveIterable`
  * `RichIterable`
  * `SetIterable`
  * Generated primitive iterable interfaces (e.g. `BooleanIterable`)


## Tests
* Upgrade to JUnit 6
* Added tests and utilities to verify category annotations and javadoc category indexes.

## Code Generator
* Replaced generic integer parsing in the string renderer with a dedicated character-literal renderer for Unicode escapes, improving source-generation performance.

13.0.0
====================

This is the 13.0.0 major release.

This release focused on migrating the development baseline from Java 11 to Java 17, and updating our builds for p2 site to publish directly to maven central.

The Eclipse Collections team gives a huge thank you to everyone who participated in this release.

# Documentation Changes
----------------------
* Improved mutablePrimitivePrimitiveMap's remove() and removeKey() Javadoc.

# Build Changes
-----------------
* Upgraded the minimum Java version to Java 17.
* Build a maven p2 site from the reactor content. Fixes #1411, #288
* Upgrade bnd plugin to 7.1.0.
* Publish p2 artifacts to maven central. Fixes #294 . Example [here](https://central.sonatype.com/artifact/org.eclipse.collections/p2-site)


# API Changes
-----------------
* Added `injectIntoWithIndex` to `OrderedIterable`.
* Added `NavigableSet` API (`lower`, `floor`, `ceiling`, `higher`, `descendingSet`, `descendingIterator`, `subSet(T, boolean, T, boolean)`, `headSet(T, boolean)`, `tailSet(T, boolean)`) to `SortedSetIterable` hierarchy. `MutableSortedSet` now extends `NavigableSet`. `ImmutableSortedSet` exposes `NavigableSet` via `castToNavigableSet()`. Fixes #1851.


# Bug Fixes
-----------------
* Fixed ConcurrentHashMap keySet(), values(), and entrySet() spliterators to ensure they are CONCURRENT and not SIZED. Fixes #1801.
* Fixed ConcurrentHashMapUnsafe keySet(), values(), and entrySet() spliterators to ensure they are CONCURRENT and not SIZED.



# Note
-------
_We have taken all the measures to ensure all features are captured in the release notes.
However, release notes compilation is manual, so it is possible that a commit might be missed.
For a comprehensive list of commits please go through the commit log._

Acquiring Eclipse Collections
-----------------------------

### Maven

```xml
<dependency>
    <groupId>org.eclipse.collections</groupId>
    <artifactId>eclipse-collections-api</artifactId>
    <version>13.0.0</version>
</dependency>

<dependency>
    <groupId>org.eclipse.collections</groupId>
    <artifactId>eclipse-collections</artifactId>
    <version>13.0.0</version>
</dependency>

<dependency>
    <groupId>org.eclipse.collections</groupId>
    <artifactId>eclipse-collections-testutils</artifactId>
    <version>13.0.0</version>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.eclipse.collections</groupId>
    <artifactId>p2-site</artifactId>
    <version>13.0.0</version>
</dependency>

<dependency>
    <groupId>org.eclipse.collections</groupId>
    <artifactId>eclipse-collections-forkjoin</artifactId>
    <version>13.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'org.eclipse.collections:eclipse-collections-api:13.0.0'
implementation 'org.eclipse.collections:eclipse-collections:13.0.0'
testImplementation 'org.eclipse.collections:eclipse-collections-testutils:13.0.0'
implementation 'org.eclipse.collections:p2-site:13.0.0'
implementation 'org.eclipse.collections:eclipse-collections-forkjoin:13.0.0'
```

### Ivy

```xml
<dependency org="org.eclipse.collections" name="eclipse-collections-api" rev="13.0.0" />
<dependency org="org.eclipse.collections" name="eclipse-collections" rev="13.0.0" />
<dependency org="org.eclipse.collections" name="eclipse-collections-testutils" rev="13.0.0" />
<dependency org="org.eclipse.collections" name="p2-site" rev="13.0.0" />
<dependency org="org.eclipse.collections" name="eclipse-collections-forkjoin" rev="13.0.0"/>
```
