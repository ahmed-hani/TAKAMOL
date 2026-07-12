var viewportwidth, viewportheight, viewport;

var TaskNode = function (data) {
    var attributes = data.split('~');
    this.isRoot = attributes[0];
    this.from = attributes[1];
    this.to = attributes[2];
    this.purpose = attributes[3];
    this.sendDate = attributes[4];
    this.closeDate = attributes[5];
    this.status = attributes[5];
    this.expiryDate = attributes[6];
    this.color = attributes[7];
    this.status = attributes[8];
}

var Log = {
    elem: false,
    write: function (text) {
        if (!this.elem)
            this.elem = document.getElementById('log');
        this.elem.innerHTML = text;
        this.elem.style.left = (500 - this.elem.offsetWidth / 2) + 'px';
    }
}

get = function (id) {
    return document.getElementById(id);
}

stringExists = function (data, keyword) {
    var pos = data.indexOf(keyword);
    if (eval(pos == -1))
        return false;
    else
        return true;
}

getWindowSize = function () {
    if (typeof window.innerWidth != 'undefined') {
        viewportwidth = window.innerWidth;
        viewportheight = window.innerHeight;
    }
    else if (typeof document.documentElement != 'undefined'
             && typeof document.documentElement.clientWidth != 'undefined'
             && document.documentElement.clientWidth != 0) {
        viewportwidth = document.documentElement.clientWidth;
        viewportheight = document.documentElement.clientHeight;
    }
    else {
        viewportwidth = document.getElementsByTagName('body')[0].clientWidth;
        viewportheight = document.getElementsByTagName('body')[0].clientHeight;
    }
}

expandCanvas = function () {
    viewport = get('infovis');
    logconsole = get('log');
    getWindowSize();
    viewport.style.width = viewportwidth;
    viewport.style.height = viewportheight;
    if (logconsole != null) {
        logconsole.style.left = ((viewportwidth / 2) - 250);
    }
}

createTips = function () {
    return "";
}

createTip = function (elem, url) {
    return new Tip(elem, {
        title: resources_CorrTransferDetails,
        target: $(elem),
        style: 'default',
        showOn: 'click',
        ajax: {
            url: url,
            options: {
                onComplete: function (transport) {
                    // you could do something here after the ajax call is finished
                }
            }
        },
        hideOn: { element: 'closeButton', event: 'click' },
        width: 'auto',
        hook: { target: 'bottomMiddle', tip: 'topMiddle' },
        stem: { position: 'topMiddle', width: 12, height: 12 },
        offset: { x: 0, y: 0 }
    });
}

openDetailsWindow = function (id) {
    wndTaskDetails.loadIFrame({ url: 'TransferDetails.aspx?id=' + id, showMask: true })
    if (wndTaskDetails.hidden) {
        wndTaskDetails.show();
    }
}

createHelpLegend = function () {
    return new Tip('imghelp', {
        title: resources_Legends,
        target: 'imghelp',
        style: 'default',
        showOn: 'click',
        ajax: {
            url: 'help.aspx',
            options: {
                onComplete: function (transport) {
                    // you could do something here after the ajax call is finished
                }
            }
        },
        hideOn: { element: 'closeButton', event: 'click' },
        width: 'auto',
        hook: { target: 'bottomLeft', tip: 'topRight' },
        stem: { position: 'topRight', width: 12, height: 12 },
        offset: { x: 0, y: 0 }
    });
}