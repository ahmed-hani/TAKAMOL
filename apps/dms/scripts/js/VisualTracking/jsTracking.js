var labelType, useGradients, nativeTextSupport, animate, json;

function setOrientationForTree(tree, level) {
    if (typeof (tree) == "undefined") {
        return;
    }
    tree.data.$orn = getOrientation(level);
    if (typeof (tree.children) != "undefined") {
        setOrientationForTree(tree.children[0], level + 1);
    }
}
function getOrientation(i) {
    if (i % 6 == 0 || i % 3 == 0) {
        return "top";
    }
    else if ((i % 3 == 1 && i % 2 != 0) || (i % 3 == 2 && i % 2 == 0)) {
        return "left";
    }
    else if ((i % 3 == 1 && i % 2 == 0) || (i % 3 == 2 && i % 2 != 0)) {
        return "right";
    }
}
function beforeInit(jsonString) {
    //json = eval('(' + jsonString + ')');
    setOrientationForTree(jsonString, 1);
    init(jsonString);
}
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


function init(jsonData) {
    var i = 0;
    var st = new $jit.ST({
        injectInto: 'infovis',
        duration: 800,
        transition: $jit.Trans.Quart.easeInOut,
        siblingOffset: 40,
        subtreeOffset: 40,
        span: 1,
        levelDistance: 65,
        constrained: false,
        levelsToShow: 50,
        multitree: false,
        orientation: 'top',
        align: 'center',
        Canvas: { type: '2D', width: false, height: false },
        Navigation: { enable: true, panning: false, zooming: true },
        Node: { height: 100, width: 220, type: 'rectangle', color: 'rgba(255,255,255,0.0)', lineWidth: 0, align: "center", overridable: true },
        Edge: { type: 'arrow', lineWidth: 1, color: 'rgba(166, 166, 166, 1)', overridable: true },

        onBeforeCompute: function (node) {
            //Log.write(node.name);
        },

        onAfterCompute: function () {
            //Log.write("done");
        },

        onCreateLabel: function (label, node) {
            label.id = node.id;
            var taskNode = new TaskNode(node.name);

                var status;
                switch (taskNode.status) {
                    case /*"icon-inProgress"*/"icon-new":
                        status = "InProgress";
                        break;
                    case "icon-closed":
                        status = "Closed";
                        break;
                    case /*"icon-replied"*/"icon-replied_on":
                        status = "SentAsReply";
                        break;
                    case "icon-routed":
                        status = "InProgress";
                        break;
                    default:
                        status = "InProgress";
                } 
            var nodeDesign = "";
            if (taskNode.isRoot == "True" ? true : false) {
                nodeDesign += '<div class="rootNode container">';
                nodeDesign += '<div></div>';
                nodeDesign += '<div class="content">';
                nodeDesign += '<span class="icon-startNode"></span>';
                nodeDesign += '<div class="content-text"><span>' + taskNode.from + '</span>';
                nodeDesign += '<span>' + taskNode.to + '</span>';
                nodeDesign += '<span>' + taskNode.purpose + '</span></div>';
                nodeDesign += '</div></div>';
                nodeDesign += '<div class="actionsList"><a class="icon-notes" onclick="OpenNotes(false);"></a>';
            } else {
                nodeDesign += '<div class="container">';
                nodeDesign += '<div class=' + status + '>&nbsp;</div>';
                nodeDesign += '<div class="content">';
                nodeDesign += '<div class="content-text">';
                nodeDesign += '<i resourcekey="resources_'+status+'" resourceattribute="title" title="resources'+status+'"  class="visualIcon icon-'+status+' icon"></i>';
                nodeDesign += '<span>' + taskNode.from + '</span>';
                nodeDesign += '<span>' + taskNode.to + '</span>';
                //nodeDesign += '<div title="' + taskNode.sendDate + '"><span> Date Send: </span><span class="boldLabel">' + taskNode.sendDate + '</span></div>';
                //nodeDesign += '<div title="' + taskNode.closeDate + '"><span> Date Closed: </span><span class="boldLabel">' + taskNode.closeDate + '</span></div>';
                nodeDesign += '<span>' + taskNode.purpose + '</span></div>';
                
                

               // taskNode.status

                //nodeDesign += '<div><img src="apps/dms/scripts/css/images/' + status + '" title="' + taskNode.status + '"></i></div>';
                nodeDesign += '</div>';
            }
            label.innerHTML = nodeDesign;
            var url = "apps/dms/templates/Route/RouteDetails.html?routeId=" + node.id+"&UseFM=yes";
            label.onclick = function () { OpenDialog('DialogIframe', 'DialogDiv', url, '400', '400', resources_RouteDetails, false,function(){},true); }
        },

        onBeforePlotNode: function (node) {
            if (node.getParents() == '') {
                //alert(node.name);
            }

            if (node.selected) {
                //node.setLabelData('color' ,'#4977b4','end');
            }
            else {
                //delete node.data.$color;
                //if the node belongs to the last plotted level
                //if (!node.anySubnode("exist")) {
                //count children number
                //    var count = 0;
                //    node.eachSubnode(function (n) { count++; });
                //assign a node color based on
                //how many children it has
                //    node.data.$color = ['#aaa', '#baa', '#caa', '#daa', '#eaa', '#faa'][count];
                //}
            }
        },
        //onAfterPlotNode: function (node) {
        //    i++;
        //    if (i % 3 == 0) {
        //        var subtree = $jit.json.getSubtree(st.json, node.id);
        //        if (subtree != null) {
        //            subtree.switchPosition("top", "replot", {
        //                onComplete: function () {
        //                }
        //            });
        //        }
        //    }
        //},
        onBeforePlotLine: function (adj) {
            if (adj.nodeFrom.selected && adj.nodeTo.selected) {
                adj.data.$color = "#f00";
                adj.data.$lineWidth = 3;
            }
            else {
                delete adj.data.$color;
                delete adj.data.$lineWidth;
            }
        },

        onComplete: function () {
        }
    });


    st.loadJSON(jsonData);
    st.compute('end');
    // st.geom.translate(new $jit.Complex(-200, 0), "current");
    //st.onClick(st.root);
    st.onClick(st.root, { Move: { offsetX: 0, offsetY: document.getElementById("infovis-canvas").height / 2 - 55 } });


}

