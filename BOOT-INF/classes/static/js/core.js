"use strict";

let coreFun = {
    toast: function (msg, type) {
        let $body = $("body");
        $body.find(".toast").remove();
        let html = '<div class="toast">\n' +
            '        <span class="' + type + '">' + msg + '</span>\n' +
            '    </div>';
        $body.append(html);
        let $toast = $body.find(".toast");
        $body.find(".toast").fadeIn(200);
        setTimeout(function () {
            $toast.fadeOut(200, function () {
                $toast.remove();
            });
        }, 4000)
    }
};