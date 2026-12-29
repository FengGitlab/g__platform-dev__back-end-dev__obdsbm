/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.orbita.obdsbm.util.EmptyUtils
 */
package com.orbita.obdsbm.util;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Map;

/*
 * Exception performing whole class analysis ignored.
 */
public class EmptyUtils {
    private EmptyUtils() {
    }

    public static boolean isEmpty(String str) {
        return str == null || "".equals(str.trim());
    }

    public static <K, V> boolean isEmpty(Map<K, V> map) {
        return map == null || map.isEmpty();
    }

    public static <E> boolean isEmpty(Collection<E> collection) {
        return collection == null || collection.isEmpty();
    }

    public static <T> boolean isEmpty(T[] array) {
        return EmptyUtils.isEmpty((Collection)Lists.newArrayList((Object[])array));
    }

    public static boolean isNotEmpty(String str) {
        return !EmptyUtils.isEmpty((String)str);
    }

    public static <E> boolean isNotEmpty(Collection<E> collection) {
        return !EmptyUtils.isEmpty(collection);
    }

    public static <K, V> boolean isNotEmpty(Map<K, V> map) {
        return !EmptyUtils.isEmpty(map);
    }

    public static <T> boolean isNotEmpty(T[] array) {
        return !EmptyUtils.isEmpty((Object[])array);
    }
}

