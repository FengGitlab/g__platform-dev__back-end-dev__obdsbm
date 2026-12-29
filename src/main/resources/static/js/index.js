"use strict";

let indexFun = {
    bind: function () {
        let $jarTable = $("#jar-table");
        $jarTable.on("click", ".start", function () {
            let prj = $(this).parents("tr").find(".prj").html();
            indexFun.start(prj);
        });
        $jarTable.on("click", ".stop", function () {
            let pid = $(this).parents("tr").find(".pid").html();
            indexFun.stop(pid);
        });
        $("#refresh-list").on("click", function () {
            indexFun.list();
            coreFun.toast("已刷新列表", "primary")
        });
        $("#a-jar-upload").on("click", function () {
            $("#jar-upload").click();
        });
        $("#jar-upload").on("change", function () {
            let file = document.querySelector("#jar-upload").files[0];
            let formData = new FormData();
            formData.append('file', file);
            indexFun.upload(formData);
            $("#jar-upload").val("");
        });
        $jarTable.on("click", ".delete", function () {
            let prj = $(this).parents("tr").find(".prj").html();
            indexFun.delete(prj);
        });
        $("#jar-search").on("input", function () {
            indexFun.list($(this).val());
        });
        let logModal = $("#log-modal");
        logModal.on("show.bs.modal", function (event) {
            let button = $(event.relatedTarget);
            let title = button.data("title");
            logModal.find(".modal-title").text(title);
            indexFun.log(logModal.find(".modal-body"), title);
        });
        logModal.find("#log-refresh").on("click", function () {
            indexFun.log(logModal.find(".modal-body"), logModal.find(".modal-title").html());
        });
        logModal.find("#log-save").on("click", function () {
            indexFun.saveLog(logModal.find(".modal-title").html());
        });
    },
    list: function (search) {
        $.ajax({
            url: httpUrl.jarList,
            method: "GET",
            data: {
                search: search
            },
            success: function (data) {
                $("#jar-table tbody").html("");
                if (data.code === "100000") {
                    let list = data.data;
                    list.forEach(function (map) {
                        let html = '<tr>\n' +
                            '            <td class="prj">' + map.prj + '</td>\n' +
                            '            <td class="state">\n' +
                            (map.pid ?
                                '                <span class="badge badge-success">运行中</span>\n' :
                                '                <span class="badge badge-secondary">已停止</span>\n') +
                            '            </td>\n' +
                            '            <td class="pid">' + (map.pid ? map.pid : "") + '</td>\n' +
                            '            <td class="cpu">' + (map.pid ? map.cpu : "") + '</td>\n' +
                            '            <td class="mem">' + (map.pid ? map.mem : "") + '</td>\n' +
                            '            <td class="rss">' + (map.pid ? map.rss : "") + '</td>\n' +
                            '            <td class="time">' + (map.pid ? map.time : "") + '</td>\n' +
                            '            <td class="control">\n' +
                            (map.pid ?
                                '                <button class="btn btn-secondary btn-sm stop">停止</button>\n' :
                                '                <button class="btn btn-primary btn-sm start">启动</button>\n') +
                            '                <button class="btn btn-danger btn-sm delete">删除</button>\n' +
                            (map.pid ?
                                '                 <button class="btn btn-info btn-sm log" data-toggle="modal"' +
                                '                 data-target="#log-modal" data-title="' + map.prj + '">日志</button>\n' :
                                "") +
                            '            </td>\n' +
                            '        </tr>';
                        $("#jar-table tbody").append(html);
                    });
                } else {
                    coreFun.toast(data.data, "danger");
                }
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    },
    start: function (prj) {
        $.ajax({
            url: httpUrl.jarStart,
            method: "GET",
            data: {
                prj: prj
            },
            success: function (data) {
                if (data.code === "100000") {
                    coreFun.toast(data.data, "success");
                } else {
                    coreFun.toast(data.data, "danger");
                }
                setTimeout(function () {
                    indexFun.list()
                }, 1000);
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    },
    stop: function (pid) {
        $.ajax({
            url: httpUrl.jarStop,
            method: "GET",
            data: {
                pid: pid
            },
            success: function (data) {
                if (data.code === "100000") {
                    coreFun.toast(data.data, "success");
                } else {
                    coreFun.toast(data.data, "danger");
                }
                setTimeout(function () {
                    indexFun.list()
                }, 1000);
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    },
    upload: function (formData) {
        coreFun.toast("上传中，请稍等", "primary");
        $.ajax({
            url: httpUrl.jarUpload,
            type: "POST",
            data: formData,
            contentType: false,
            processData: false,
            success: function (data) {
                if (data.code === "100000") {
                    coreFun.toast(data.data, "success");
                } else {
                    coreFun.toast(data.data, "danger");
                }
                setTimeout(function () {
                    indexFun.list()
                }, 1000);
            },
        });
    },
    delete: function (prj) {
        $.ajax({
            url: httpUrl.jarDelete,
            method: "GET",
            data: {
                prj: prj
            },
            success: function (data) {
                if (data.code === "100000") {
                    coreFun.toast(data.data, "success");
                } else {
                    coreFun.toast(data.data, "danger");
                }
                setTimeout(function () {
                    indexFun.list()
                }, 1000);
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    },
    log: function ($modalBody, prj) {
        $modalBody.html("");
        $.ajax({
            url: httpUrl.getLog,
            method: "GET",
            data: {
                prj: prj
            },
            success: function (data) {
                if (data.code === "100000") {
                    data.data.forEach(function (line) {
                        $modalBody.append(line + "<br/>");
                    });
                    let height = $modalBody[0].scrollHeight;
                    $modalBody.scrollTop(height);
                } else {
                    coreFun.toast(data.data, "danger");
                }
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    },
    saveLog: function (prj) {
        $.ajax({
            url: httpUrl.saveLog,
            method: "GET",
            data: {
                prj: prj
            },
            success: function (data) {
                if (data.code === "100000") {
                    coreFun.toast(data.data, "success");
                } else {
                    coreFun.toast(data.data, "danger");
                }
            },
            error: function () {
                coreFun.toast("网络连接异常", "danger");
            }
        });
    }
};
