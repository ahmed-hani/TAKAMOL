var viewportwidth, viewportheight, viewport;

var TaskNode = function (data) {
    var attributes = data.split('~');
    this.Id = attributes[0];
    this.Text = attributes[1];
    this.IconClass = attributes[2];
    this.ColorClass = attributes[3];
}
var Log = {
    elem: false,
    write: function (text) {
        if (!this.elem)
            this.elem = document.getElementById('log');
        this.elem.innerHTML = text;
        // this.elem.style.right = (700 - this.elem.offsetWidth / 2) + 'px';
    }
};

get = function (id) {
    return document.getElementById(id);
};

stringExists = function (data, keyword) {
    var pos = data.indexOf(keyword);
    if (eval(pos == -1))
        return false;
    else
        return true;
};

getWindowSize = function () {
    if (typeof window.innerWidth != 'undefined') {
        viewportwidth = window.innerWidth;
        viewportheight = window.innerHeight;
    } else if (typeof document.documentElement != 'undefined'
        && typeof document.documentElement.clientWidth != 'undefined'
        && document.documentElement.clientWidth != 0) {
        viewportwidth = document.documentElement.clientWidth;
        viewportheight = document.documentElement.clientHeight;
    } else {
        viewportwidth = document.getElementsByTagName('body')[0].clientWidth;
        viewportheight = document.getElementsByTagName('body')[0].clientHeight;
    }
};

expandCanvas = function () {
    viewport = get('infovis');
    logconsole = get('log');
    getWindowSize();
    viewport.style.width = viewportwidth + 'px';
    viewport.style.height = viewportheight - 109 + 'px';
};
createHelpLegend = function () {
    var legendeTitle = document.getElementById("HdLegendeTitle").value;
    return new Tip('imghelp', {
        title: legendeTitle,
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
};

function OpenTaskWindow(transferId) {
    jQuery.colorbox({ href: "TransferDetails.aspx?TransferId=" + transferId, width: '480px', height: '345px', iframe: true, scrolling: false, closeButton: true });
}

function OpenDocumentWindow(documentId) {
    jQuery.colorbox({ href: "DocumentDetails.aspx?DocumentId=" + documentId, width: '480px', height: '320px', iframe: true });
}