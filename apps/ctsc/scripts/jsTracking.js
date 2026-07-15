var labelType, useGradients, nativeTextSupport, animate;
var nodeDesigner = "<div class='container' onclick='{0}'><div class='{1}'></div><div class='content'><div class='content-text'><span>{2}</span></div><div class={3}></div></div></div>";

String.prototype.format = function () {
    var content = this;
    for (var i = 0; i < arguments.length; i++) {
        var replacement = '{' + i + '}';
        content = content.replace(replacement, arguments[i]);
    }
    return content;
};

(function () {
    var ua = navigator.userAgent,
        iStuff = ua.match(/iPhone/i) || ua.match(/iPad/i),
        typeOfCanvas = typeof HTMLCanvasElement,
        nativeCanvasSupport = (typeOfCanvas == 'object' || typeOfCanvas == 'function'),
        textSupport = nativeCanvasSupport && (typeof document.createElement('canvas').getContext('2d').fillText == 'function');
    labelType = (!nativeCanvasSupport || (textSupport && !iStuff)) ? 'Native' : 'HTML';
    nativeTextSupport = labelType == 'Native';
    useGradients = nativeCanvasSupport;
    animate = !(iStuff || !nativeCanvasSupport);
})();
var width;
var height;
function init(jsonData) {
    width = 0;
    height = 0;
    var countRows = 1;
    var counts = jsonData.split("count:'");

    for (var i = 1 ; i < counts.length ; i++) {

        var number = counts[i].split("'")[0];

        if (number > 0) {
            countRows = countRows + 1;
        }
    }


    if ((counts.length - countRows) < 6) {
        width = viewportwidth;
    }
    else {
        width = (counts.length - countRows) * 240;
    }

    if (countRows > 3) {
        height = countRows * 160;
    }

    getWindowSize();
    var st = new $jit.ST({
        injectInto: 'infovis',
        duration: 800,
        width: width,
        Span: 1,
        height: height,
        transition: $jit.Trans.Quart.easeInOut,
        subtreeOffset: 15,
        span: 1,
        siblingOffset: 10,//space between node vertically 
        constrained: false,
        levelsToShow: 50,
        levelDistance: 65,//space between node horizontally
        multitree: false,
        orientation: 'top',
        Canvas: { type: '2D', width: false, height: false },
        Navigation: { enable: false, panning: true, zooming: true },//enable= to move or lock the graphe
        Node: { height: 90, width: 220, type: 'rectangle', color: 'rgba(255,255,255,0.0)', lineWidth: 0, align: "center", overridable: true },//spacing between images =>width
        Edge: { overridable: true, type: 'arrow', color: 'grey', lineWidth: 2 },

        onBeforeCompute: function (node) {
            //Log.write(node.name);
        },

        onAfterCompute: function () {
            //Log.write("done");
        },

        onCreateLabel: function (label, node) {
            label.id = node.id;
            var taskNode = new TaskNode(node.name);

            label.innerHTML = nodeDesigner.format(taskNode.IconClass == "icon-Root" ? "OpenDocumentWindow({0})".format(taskNode.Id) : "OpenTaskWindow({0})".format(taskNode.Id), taskNode.ColorClass, taskNode.Text, taskNode.IconClass);
            label.onclick = function () {
            };
        },

        onBeforePlotNode: function (node) {
            if (node.getParents() == '') {
            }

            if (node.selected) {
            } else {
            }
        },

        onBeforePlotLine: function (adj) {
        },

        onComplete: function () {

        }
    });
    if (jsonData == "") {
        Log.write(document.getElementById("HddMsg").value);
        document.getElementById('log').style.left = "30%";
        document.getElementById('log').style.top = "25%";
        return;
    }
    st.loadJSON(eval('(' + jsonData + ')'));

    st.compute();

    if (countRows > 3) {
        st.onClick(st.root, { Move: { offsetY: ((countRows - 3) / 2) * 160 + 160 } });
    } else {
        st.onClick(st.root, { Move: { offsetY: 170 } });
    }
}