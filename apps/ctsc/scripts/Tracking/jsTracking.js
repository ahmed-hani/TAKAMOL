var labelType, useGradients, nativeTextSupport, animate;
var nodeDesigner = "<div class='container' onclick='{0}'>" +
    "<div class='{1}'></div><div class='content'><span title='{2}' style='position:relative'><span style='writing-mode:vertical-lr;vertical-align: bottom;hight: 100%;position: absolute;bottom: 0;margin-bottom:10px'>{15}</span></span>" +
    "<div class='content-text'><span title='{4}'>{5}</span><span title='{6}'>{7}</span>" +
    "<img id='CCImage' class='{14}' src='apps/ctsc/images/Resources/{8}.svg' /><span title='{9}'>{10}</span><span>{11}</span>replaceVar</div><img title='{13}' src='apps/ctsc/images/Resources/{12}.svg' /></div></div>";
var rootNodeDesigner = "<div class='rootNode container' onclick='{0}'><div></div><div class='content'><span class={1}></span><div class='content-text'><span title='{2}'>{3}</span><span title='{4}'>{5}</span><span title='{9}'>{10}</span><span>{6}</span>replaceVar</div></div></div><div class='actionsList'><a class='icon-notes' onclick='OpenNotes({7});'></a></div>";
var withoutLogin = false;
var dataWithoutLogin ="";

String.prototype.format = function () {
    var content = this;
    for (var i = 0; i < arguments.length; i++) {
        var replacement = '{' + i + '}';
//        console.log(i + ": " + arguments[i]);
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
	
	
	var generalSearch = GetQueryString('GeneralSearch');//privacy
	var privacy = GetQueryString('privacy');
	//bea - issue m255 ->
	var delegateForArr = jsonData.split("DELEGATE_FOR");
	var delegateFor = delegateForArr[1];
	if (delegateFor != null){
        // mfd - issue m482
		//delegateFor = delegateFor.replace('":"', '').replace('"}],"', '');
		delegateFor = delegateFor.split('"')[2];
    }else{
        delegateFor = "";
    }
	//bea - issue m255 <-
    width = 0;
    height = 0;
    var countRows = 1;
    var counts = jsonData.split("count\":\"");

    for (var i = 1 ; i < counts.length ; i++) {

        var number = counts[i].split("\"")[0];
        number = parseInt(number);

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
        height = countRows * 200;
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
        levelsToShow: 500,
        levelDistance: 65,//space between node horizontally
        multitree: false,
        orientation: 'top',
        Canvas: { type: '2D', width: false, height: false },
        Navigation: { enable: false, panning: true, zooming: true },//enable= to move or lock the graphe
        Node: { height: 115, width: 220, type: 'rectangle', color: 'rgba(255,255,255,0.0)', lineWidth: 0, align: "center", overridable: true },//spacing between images =>width
        Edge: { overridable: true, type: 'arrow', color: 'rgba(166, 166, 166, 1)', lineWidth: 1 },

        onBeforeCompute: function (node) {
            //Log.write(node.name);
        },

        onAfterCompute: function () {
            //Log.write("done");
        },

        onCreateLabel: function (label, node) {
            label.id = node.id;
            var taskNode = new TaskNode(node.name);
            if (taskNode.IconClass == "icon-startNode" || taskNode.IconClass == "icon-startClosedNode") {
                var structure = taskNode.Structure;
                var user = taskNode.User;;
                if (taskNode.Structure.length > 18) {
                    structure = $.trim(taskNode.Structure.substring(0, 17)) + "...";
                }
                if (taskNode.User.length > 20) {
                    user = $.trim(taskNode.User.substring(0, 19)) + "...";
                }
                var html ="";
                if(generalSearch=="1"& privacy!=1){
                	alert(22222);
                	 html = rootNodeDesigner.format("OpenDocumentWindowForGeneralSearch({0},{1})".format(taskNode.FolderId, withoutLogin), taskNode.IconClass, taskNode.Structure, structure, taskNode.User, user, taskNode.TransferDate, withoutLogin, dataWithoutLogin);
                     
                }else{
                 html = rootNodeDesigner.format("OpenDocumentWindow({0},{1})".format(taskNode.FolderId, withoutLogin), taskNode.IconClass, taskNode.Structure, structure, taskNode.User, user, taskNode.TransferDate, withoutLogin, dataWithoutLogin, taskNode.Purpose, taskNode.Purpose);
                }
                if(taskNode.isLinked == 'true')
                {
                	var linkedImage = "<span style='display:block'><img id='linkedImage' title='Linked' src='apps/PSD/images/Resources/linked.png' style='position:relative' width='35px' height='35px'/><input id='linkingType' type='hidden' value='"+taskNode.LinkType+"' /></span>";	
              		html = html.replace("replaceVar", linkedImage);
                }
                else
                {
                	html = html.replace("replaceVar", "");
                }
                label.innerHTML = html;
            } else {
                var structure = taskNode.Structure;
                var user = taskNode.User;
                var purpose = taskNode.Purpose;
                if (taskNode.Structure.length > 20) {
                    structure = $.trim(taskNode.Structure.substring(0, 19)) + "...";
                }
                if (taskNode.User.length > 20) {
                    user = $.trim(taskNode.User.substring(0, 19)) + "...";
                }
                if (taskNode.Purpose.length > 20) {
                    purpose = $.trim(taskNode.Purpose.substring(0, 19)) + "...";
                }

                var iconStatusTitle;
                var currentDate = new Date();
                currentDate.setHours(0, 0, 0, 0);
                if (taskNode.IconClass == "icon-opened") {
                    iconStatusTitle = resources_InProgress + " " + resources_Since + " " + taskNode.ActionDate.split(" ")[0];
                } else {
                    if (taskNode.IconClass == "icon-completed") {
                        iconStatusTitle = resources_Completed + " " + resources_On + " " + taskNode.CompletedDate.split(" ")[0];
                    } else {
                        if (taskNode.IconClass == "icon-overdue") {
                            iconStatusTitle = resources_Overdue + " " + resources_Since + " " + Math.floor((new Date() - new Date(taskNode.DueDate.replace(/-/g, '/'))) / (1000 * 60 * 60 * 24)) + " " + resources_Days;
                        } else {
                            if (taskNode.IconClass == "icon-completedWithDelay") {
                                iconStatusTitle = resources_Completed + " " + resources_On + " " + taskNode.CompletedDate.split(" ")[0] + " " + resources_WithDelayOf + " " + Math.floor((new Date(taskNode.CompletedDate.replace(/-/g, '/')) - new Date(taskNode.DueDate.replace(/-/g, '/'))) / (1000 * 60 * 60 * 24)) + " " + resources_Days;
                            } else {
                                iconStatusTitle = "New";
                            }
                        }
                    }
                }
                var icon;
                switch (taskNode.IconClass) {
                    case "icon-completedWithDelay":
                        icon = "VTracker_CompleteWithDelay";
                        break;
                    case "icon-completed":
                        icon = "VTracker_Complete";
                        break;
                    case "icon-overdue":
                        icon = "VTracker_Overdue";
                        break;
                    case "icon-opened":
                        icon = "VTracker_InProgress";
                        break;
                    case "icon-new":
                        icon = "VTracker_New";
                        break;
                    default:
                        icon = "VTracker_New";
                }

                var lang = document.getElementById("HdUserLanguage");
                
                var color = taskNode.ColorClass;
                var status = taskNode.transferStatus;
                if (status) {
                	status = status.toLowerCase();
                	if(status == "withdrawn")
                	{
                		status = resource_transferStatus_withdrawn;
                		color = "colorRecall";
                	}
                	else
                	{
                		status = "";
                	}
                }
                var html = "";
//              if(taskNode.originaldocuments==0 || taskNode.originaldocuments == null){
//            	alert("tp");
//            html = rootNodeDesigner.format("OpenDocumentWindow({0},{1})".format(taskNode.FolderId, withoutLogin), taskNode.IconClass, taskNode.Structure, structure, taskNode.User, user, taskNode.TransferDate, withoutLogin, dataWithoutLogin);
//            }else{
//            	alert("dw");
//                html = rootNodeDesigner.format("OpenDocumentWindow({0},{1})".format(taskNode.FolderId, withoutLogin), taskNode.IconClass, taskNode.Structure, structure, taskNode.User, user, taskNode.TransferDate, withoutLogin, dataWithoutLogin);
//
//            }
                if(taskNode.originaldocuments==0 || taskNode.originaldocuments == null){
                	html = nodeDesigner.format("OpenTaskWindow({0},{1})".format(taskNode.Id, withoutLogin),
                	color,
                    iconStatusTitle,
                    taskNode.IconClass,
                    taskNode.Structure,
                    structure,
                    /*bea - issue m255 ->
    				taskNode.User,
    				user,
    				*/
    				delegateFor == ""? taskNode.User : taskNode.User + " " + resources_OnBehalfOf + " " + delegateFor,
    				delegateFor == ""? user : (user + " " + resources_OnBehalfOf + " " + delegateFor).substring(0, 20) + "...",
    				//bea - issue m255 <-
                    taskNode.IsCC == "true" ? "VTracker_CarbonCopy" : "",
                    taskNode.Purpose,
                    purpose,
                    taskNode.TransferDate,
                    icon,
                    iconStatusTitle,
                    taskNode.IsCC == "true" ? " " : "Hidden",
                    status);
                }else{
                	html = "";
                }
                
                if(taskNode.accepted == "" && taskNode.rejected == "")
            	{
                	 html = html.replace("replaceVar", "");
            	}
                else
            	{
                	if(taskNode.accepted == "1")
            		{
                	  var accpetedDiv = "<img title='"+taskNode.acceptedName+"' src='apps/PSD/images/Resources/accepted.png' />"
            		  html = html.replace("replaceVar", accpetedDiv);
            		}
                	else if(taskNode.accepted == "1")
            		{
                	   var accpetedDiv = "<img title='Rejected' src='apps/PSD/images/Resources/rejected.png' />"
              		   html = html.replace("replaceVar", accpetedDiv);
            		}
                	
            	}
                
                html = html.replace("replaceVar", "");
                label.innerHTML = html;
            }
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

function GetDatePart(date) {
    return new Date(date.split(" ")[0]);
}

function ResizeTracker() {
    var MainDivHeight = document.getElementById("MainDiv").clientHeight;
    var VTrackerLegendHeight = document.getElementById("VisualTrackingHeader").clientHeight;
    var VTrackerLegendTop = document.getElementById("VisualTrackingHeader").offsetTop;
    if ((VTrackerLegendHeight + VTrackerLegendTop) > MainDivHeight) {
        $(".VisualTrackingHeader").css("height", (MainDivHeight - VTrackerLegendTop - 20) + "px");
    } else {
        $(".VisualTrackingHeader").css("height", "auto");
    }
}