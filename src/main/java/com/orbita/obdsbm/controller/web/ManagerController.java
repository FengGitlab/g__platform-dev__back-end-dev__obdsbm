/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.orbita.obdsbm.controller.web.ManagerController
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.GetMapping
 */
package com.orbita.obdsbm.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ManagerController {
    @GetMapping(value={""})
    public String index() {
        return "index";
    }
}

