/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.orbita.obdsbm.util.ShellUtils
 */
package com.orbita.obdsbm.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

public class ShellUtils {
    private ShellUtils() {
    }

    public static List<String> call(String ... command) {
        try {
            Process process = Runtime.getRuntime().exec(command);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            List<String> result = bufferedReader.lines().collect(Collectors.toList());
            bufferedReader.close();
            return result;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

