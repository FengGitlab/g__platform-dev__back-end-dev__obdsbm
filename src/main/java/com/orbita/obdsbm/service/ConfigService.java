/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.orbita.obdsbm.service.ConfigService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.core.env.Environment
 *  org.springframework.stereotype.Service
 */
package com.orbita.obdsbm.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class ConfigService {
    public static final String KEY_JAR_PATH = "manager.config.jar-path";
    public static final String KEY_JAR_RUN = "manager.config.jar-run";
    public static final String KEY_LOG_SAVE = "manager.config.log-save";
    @Autowired
    private Environment environment;

    private ConfigService() {
    }

    public String get(String key) {
        return this.environment.getProperty(key);
    }

    public <E> E get(String key, Class<E> clazz) {
        return (E)this.get(key);
    }

    public <E> List<E> list(String key, Class<E> clazz) {
        return Arrays.stream(this.get(key).split(",")).map(String::trim).map(str -> str).collect(Collectors.toList());
    }
}

