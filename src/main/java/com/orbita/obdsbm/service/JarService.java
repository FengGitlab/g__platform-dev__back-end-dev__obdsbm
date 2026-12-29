/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.orbita.obdsbm.service.ConfigService
 *  com.orbita.obdsbm.service.JarService
 *  com.orbita.obdsbm.util.EmptyUtils
 *  com.orbita.obdsbm.util.ShellUtils
 *  org.apache.commons.io.FileUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.web.multipart.MultipartFile
 */
package com.orbita.obdsbm.service;

import com.google.common.collect.Lists;
import com.orbita.obdsbm.service.ConfigService;
import com.orbita.obdsbm.util.EmptyUtils;
import com.orbita.obdsbm.util.ShellUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class JarService {
    @Autowired
    private ConfigService configService;
    private static Map<String, List<String>> logs = new HashMap();

    public List<String> list(String path) {
        File dir = new File(path);
        if (dir.exists() && dir.isDirectory()) {
            List<Object> fileNames = Lists.newArrayList((Object[])Objects.requireNonNull(dir.list()));
            fileNames.removeIf(fileName -> !fileName.toLowerCase().endsWith(".jar"));
            fileNames = fileNames.stream().map(fileName -> fileName.replaceAll("\\.(?i)jar", "")).collect(Collectors.toList());
            return fileNames;
        }
        return null;
    }

    public Map<String, String> getPrjInfo(String prj) {
        String command = "ps -aux | grep '" + prj + "'";
        List result = ShellUtils.call((String[])new String[]{"/bin/sh", "-c", command});
        if (EmptyUtils.isNotEmpty((Collection)result)) {
            result.removeIf(line -> line.contains(" grep ") || line.contains("/bin/sh -c"));
            if (result.size() == 1) {
                HashMap<String, String> info = new HashMap<String, String>();
                String[] infos = ((String)result.get(0)).split("\\s+");
                info.put("pid", infos[1]);
                info.put("cpu", infos[2] + "%");
                info.put("mem", infos[3] + "%");
                info.put("rss", new DecimalFormat("0.00").format((double)Integer.parseInt(infos[5]) / 1024.0) + "MB");
                info.put("time", infos[9]);
                info.put("prj", prj);
                return info;
            }
        }
        return null;
    }

    public Map<String, String> start(String prj) {
        String jarPath = this.configService.get("manager.config.jar-path");
        String jarRun = this.configService.get("manager.config.jar-run");
        String command = jarRun.replace("$path", jarPath).replace("$prj", prj);
        new Thread(() -> {
            try {
                String line;
                int logSave;
                Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", command});
                logs.put(prj, new ArrayList());
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                try {
                    logSave = Integer.parseInt(this.configService.get("manager.config.log-save"));
                    if (logSave < 10) {
                        throw new Exception();
                    }
                }
                catch (Exception e) {
                    logSave = 10000;
                }
                while ((line = bufferedReader.readLine()) != null) {
                    List lines = (List)logs.get(prj);
                    lines.add(line);
                    if (lines.size() < logSave) continue;
                    this.saveLogs(prj);
                    logs.put(prj, new ArrayList());
                }
                bufferedReader.close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        try {
            Thread.sleep(1000L);
        }
        catch (InterruptedException e) {
            e.printStackTrace();
        }
        return this.getPrjInfo(prj);
    }

    public Boolean stop(String pid) {
        ShellUtils.call((String[])new String[]{"/bin/sh", "-c", "kill " + pid});
        return EmptyUtils.isNotEmpty((Collection)ShellUtils.call((String[])new String[]{"/bin/sh", "-c", "ps -aux | grep " + pid}));
    }

    public void upload(MultipartFile multipartFile) throws IOException {
        if (!Objects.requireNonNull(multipartFile.getOriginalFilename()).toLowerCase().endsWith(".jar")) {
            throw new IOException("\u6587\u4ef6\u7c7b\u578b\u9519\u8bef");
        }
        String jarPath = this.configService.get("manager.config.jar-path");
        String prj = multipartFile.getOriginalFilename().substring(0, multipartFile.getOriginalFilename().lastIndexOf("."));
        String filePath = jarPath + File.separator + multipartFile.getOriginalFilename();
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            Map prjInfo = this.getPrjInfo(prj);
            if (EmptyUtils.isNotEmpty((Map)prjInfo) && EmptyUtils.isNotEmpty((String)((String)prjInfo.get("pid")))) {
                this.stop((String)prjInfo.get("pid"));
            }
            String bakPath = filePath.substring(0, filePath.lastIndexOf(".")) + "-" + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()) + ".jar";
            file.renameTo(new File(bakPath));
        }
        FileUtils.copyInputStreamToFile((InputStream)multipartFile.getInputStream(), (File)new File(filePath));
    }

    public void delete(String prj) throws IOException {
        String jar = this.configService.get("manager.config.jar-path") + File.separator + prj + ".jar";
        File file = new File(jar);
        if (file.exists() && file.isFile()) {
            Map prjInfo = this.getPrjInfo(prj);
            if (EmptyUtils.isNotEmpty((Map)prjInfo) && EmptyUtils.isNotEmpty((String)((String)prjInfo.get("pid")))) {
                this.stop((String)prjInfo.get("pid"));
            }
        } else {
            throw new IOException("\u5de5\u7a0b\u4e0d\u5b58\u5728");
        }
        FileUtils.forceDelete((File)file);
    }

    public List<String> getLogs(String prj) {
        return (List)logs.get(prj);
    }

    public void saveLogs(String prj) throws IOException {
        List logList;
        String logPath = this.configService.get("manager.config.jar-path") + File.separator + "log";
        File logDir = new File(logPath);
        if (!logDir.exists() || !logDir.isDirectory()) {
            logDir.mkdirs();
        }
        Date saveTime = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String fileName = prj + "-" + format.format(saveTime) + ".txt";
        String filePath = logDir + File.separator + fileName;
        File logFile = new File(filePath);
        if (!(logFile.exists() && logFile.isFile() || !EmptyUtils.isNotEmpty((Collection)(logList = (List)logs.get(prj))))) {
            FileUtils.writeLines((File)logFile, (Collection)logList, (String)"\r\n", (boolean)false);
        }
    }
}

