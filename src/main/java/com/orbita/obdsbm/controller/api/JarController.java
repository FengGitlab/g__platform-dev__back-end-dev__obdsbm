/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.orbita.obdsbm.controller.api.JarController
 *  com.orbita.obdsbm.service.ConfigService
 *  com.orbita.obdsbm.service.JarService
 *  com.orbita.obdsbm.util.EmptyUtils
 *  com.orbita.obdsbm.view.OperationResult
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 */
package com.orbita.obdsbm.controller.api;

import com.orbita.obdsbm.service.ConfigService;
import com.orbita.obdsbm.service.JarService;
import com.orbita.obdsbm.util.EmptyUtils;
import com.orbita.obdsbm.view.OperationResult;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value={"jar"})
public class JarController {
    @Autowired
    private JarService jarService;
    @Autowired
    private ConfigService configService;

    @GetMapping(value={"list"})
    public OperationResult list(@RequestParam(required=false) String search) {
        String jarPath = this.configService.get("manager.config.jar-path");
        List jarList = this.jarService.list(jarPath);
        if (EmptyUtils.isNotEmpty((String)search)) {
            jarList.removeIf(jar -> !jar.toLowerCase().contains(search.toLowerCase()));
        }
        ArrayList jarInfos = new ArrayList();
        if (EmptyUtils.isNotEmpty((Collection)jarList)) {
            jarList.forEach(jarFileName -> {
                HashMap<String, String> info = this.jarService.getPrjInfo(jarFileName);
                if (EmptyUtils.isEmpty((Map)info)) {
                    info = new HashMap<String, String>();
                    info.put("prj", (String)jarFileName);
                }
                jarInfos.add(info);
            });
            return OperationResult.buildFinishResult(jarInfos);
        }
        return OperationResult.buildErrorResult((Object)"\u67e5\u65e0\u5de5\u7a0b");
    }

    @GetMapping(value={"start"})
    public OperationResult start(@RequestParam String prj) {
        if (EmptyUtils.isNotEmpty((Map)this.jarService.getPrjInfo(prj))) {
            return OperationResult.buildErrorResult((Object)"\u5de5\u7a0b\u65e9\u5df2\u8fd0\u884c");
        }
        if (EmptyUtils.isNotEmpty((Map)this.jarService.start(prj))) {
            return OperationResult.buildFinishResult((Object)"\u5de5\u7a0b\u542f\u52a8\u4e2d");
        }
        return OperationResult.buildErrorResult((Object)"\u5de5\u7a0b\u65e0\u6cd5\u8fd0\u884c\uff0c\u8bf7\u91cd\u8bd5");
    }

    @GetMapping(value={"stop"})
    public OperationResult stop(@RequestParam String pid) {
        boolean isStopped = this.jarService.stop(pid);
        if (isStopped) {
            return OperationResult.buildFinishResult((Object)"\u6b63\u5728\u6740\u6b7b\u8fdb\u7a0b");
        }
        return OperationResult.buildErrorResult((Object)"\u68c0\u6d4b\u5230\u8fdb\u7a0bpid\u4f9d\u7136\u5b58\u5728");
    }

    @PostMapping(value={"upload"})
    public OperationResult upload(@RequestParam(value="file") MultipartFile multipartFile) {
        try {
            this.jarService.upload(multipartFile);
            return OperationResult.buildFinishResult((Object)"\u4e0a\u4f20\u6210\u529f");
        }
        catch (IOException e) {
            e.printStackTrace();
            return OperationResult.buildFinishResult((Object)e.getMessage());
        }
    }

    @GetMapping(value={"delete"})
    public OperationResult delete(@RequestParam String prj) {
        try {
            this.jarService.delete(prj);
            return OperationResult.buildFinishResult((Object)"\u5220\u9664\u6210\u529f");
        }
        catch (IOException e) {
            e.printStackTrace();
            return OperationResult.buildFinishResult((Object)e.getMessage());
        }
    }
}

