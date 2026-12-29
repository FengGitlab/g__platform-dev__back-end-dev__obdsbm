/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.orbita.obdsbm.controller.api.LogController
 *  com.orbita.obdsbm.service.JarService
 *  com.orbita.obdsbm.view.OperationResult
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.orbita.obdsbm.controller.api;

import com.orbita.obdsbm.service.JarService;
import com.orbita.obdsbm.view.OperationResult;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"log"})
public class LogController {
    @Autowired
    private JarService jarService;

    @GetMapping
    public OperationResult get(@RequestParam String prj) {
        return OperationResult.buildFinishResult((Object)this.jarService.getLogs(prj));
    }

    @GetMapping(value={"save"})
    public OperationResult save(@RequestParam String prj) {
        try {
            this.jarService.saveLogs(prj);
            return OperationResult.buildFinishResult((Object)"\u65e5\u5fd7\u5df2\u4fdd\u5b58\u81f3\u5de5\u7a0b\u540c\u76ee\u5f55\u4e0b\"log\"\u6587\u4ef6\u5939\u4e2d");
        }
        catch (IOException e) {
            e.printStackTrace();
            return OperationResult.buildErrorResult((Object)e.getMessage());
        }
    }
}

