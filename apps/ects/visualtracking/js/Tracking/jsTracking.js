var labelType, useGradients, nativeTextSupport, animate;

var nodeDesigner = 
"<div class='nodeBox {1}' onclick='{0}'>"+
"<div class='nodeIcons'>"+
"    <i title='{15}' class='{14}'></i>replaceVar"+
"</div>"+
"<div class='nodeInfo'>"+
"    <p class='info0' title='{6}'>{7}</p>"+
"    <p class='info1' title='{4}'><i class='fa fa-circle'></i>&nbsp;{5}</p>"+
"    <p class='info2' title='{9}'><span class='cc {16} {8}'>cc</span><i class='fa fa-circle'></i>&nbsp;{10}</p>"+
"    <div class='divide'></div>"+
"    <p class='info5'><i class='fa fa-user-circle-o'></i>&nbsp;{18}</p>"+
"    <p class='info3'><i class='fa fa-clock-o'></i>&nbsp;{13}</p>"+
"    <p class='info4'><i class='fa fa-calendar'></i>&nbsp;{12}&nbsp;&nbsp;<i class='fa fa-calendar'></i>&nbsp;{11}</p>"+
"</div>"+
"</div>";

var rootNodeDesigner = 
"<div class='nodeBox nodeRoot' onclick='{0}'>"+
"<div class='nodeIcons'>"+
"    <i class='{1}'></i>replaceVar"+
"</div>"+
"<div class='nodeInfo'>"+
"    <p class='info0' title='{2}'><i class='fa fa-circle'></i>&nbsp;{3}</p>"+
"    <p class='info1' title='{4}'><i class='fa fa-circle'></i>&nbsp;{5}</p>"+
"    <div class='divide'></div>"+
"    <p class='info3'><i class='fa fa-clock-o'></i>&nbsp;{8}</p>"+
"    <p class='info4'><i class='fa fa-calendar'></i>&nbsp;{7}&nbsp;&nbsp;<i class='fa fa-calendar'></i>&nbsp;{6}</p>"+
"</div>"+
"</div>"+
"<i class='fa fa-thumb-tack rootTack' title='Root'></i>"+
"<i class='fa fa-comments-o rootComments' title="+resources_Notes+" onclick='OpenNotes({9});'></i>";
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
        siblingOffset: 30,//space between node vertically 
        constrained: false,
        levelsToShow: 1500,
        levelDistance: 70,//space between node horizontally
        multitree: false,
        orientation: 'top',
        Canvas: { type: '2D', width: false, height: false },
        Navigation: { type: 'Native', enable: true, panning: true, zooming: 10 },//enable= to move or lock the graph
        Node: { height: 115, width: 220, type: 'rectangle', color: 'rgba(360,360,360, 0)', lineWidth: 0, align: "center", overridable: true },//spacing between images =>width
        Edge: { overridable: false, type: 'bezier', color: '#333', lineWidth: 0.3 }, // type: 'bezier'
        onBeforeCompute: function (node) {
            //Log.write(node.name);
        },
        onAfterCompute: function () {
            //Log.write("done");
        },
        onCreateLabel: function (label, node) {
            label.id = node.id;
			debugger;
            var taskNode = new TaskNode(node.name);
            // MKAMAL
            var transferDate=taskNode.TransferDate;
            var d1= transferDate.split("(")[1];
            var hijridate=d1.slice(0, -1);
              
            var time=transferDate.split("-")[0];
         
            var d2=transferDate.split("(")[0];
            var englishDate=d2.split("-")[1];
        	// ================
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
                var root_icon;
                switch (taskNode.IconClass) {
                    case "icon-startNode":
                    	root_icon = "fa fa-pause";
                        break;
                    case "icon-startClosedNode":
                    	root_icon = "fa fa-play";
                        break;
                    default:
                    	root_icon = "fa fa-pause";
                }
                if(generalSearch=="1"& privacy!=1){

                	 html = rootNodeDesigner.format("OpenDocumentWindowForGeneralSearch({0},{1})".format(taskNode.FolderId, withoutLogin), root_icon, taskNode.Structure, structure, taskNode.User, user, hijridate, englishDate, time, withoutLogin, dataWithoutLogin);
                     
                }else{
                 html = rootNodeDesigner.format("OpenDocumentWindow({0},{1})".format(taskNode.FolderId, withoutLogin), root_icon, taskNode.Structure, structure, taskNode.User, user, hijridate, englishDate, time, withoutLogin, dataWithoutLogin);
                }
                if(taskNode.isLinked == 'true')
                {
			debugger;
                	var linkedImage = "<span style='display:block'><i id='linkedImage' title='Linked' class='fa fa-unlink'></i><input id='linkingType' type='hidden' value='"+taskNode.LinkType+"' /></span>";	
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
                    //    iconStatusTitle = resources_Completed + " " + resources_On + " " + taskNode.CompletedDate.split(" ")[0];
						iconStatusTitle = resources_Completed ;
                    } else {
                        if (taskNode.IconClass == "icon-overdue") {
                            iconStatusTitle = resources_Overdue + " " + resources_Since + " " + Math.floor((new Date() - new Date(taskNode.DueDate.replace(/-/g, '/'))) / (1000 * 60 * 60 * 24)) + " " + resources_Days;
                        } else {
                            if (taskNode.IconClass == "icon-completedWithDelay") {
                         iconStatusTitle=  resources_Completed + " "+  resources_WithDelayOf
 //    iconStatusTitle = resources_Completed + " " + resources_On + " " + taskNode.CompletedDate.split(" ")[0] + " " + resources_WithDelayOf + " " + Math.floor((new Date(taskNode.CompletedDate.replace(/-/g, '/')) - new Date(taskNode.DueDate.replace(/-/g, '/'))) / (1000 * 60 * 60 * 24)) + " " + resources_Days;
                            } 
							 else if (taskNode.IconClass == "icon-received") {
							     iconStatusTitle = resources_Accepted2 ;
							                            } 
							else if (taskNode.IconClass == "icon-notreceived") {
								 iconStatusTitle = resources_NotAccepted ;
											    } 						
							else {
                                iconStatusTitle = resources_NotAccepted;
                            }
                        }
                    }
                }
                var icon;
				
				
                switch (taskNode.IconClass) {

                    case "icon-completedWithDelay":
                        icon = "fa fa-check lateColor";
                        break;
                    case "icon-completed":
                        icon = "fa fa-check";
                        break;
                    case "icon-overdue":
                        icon = "fa fa-clock-o";
                        break;
                    case "icon-opened":
                        icon = "fa fa-envelope-open-o";
                        break;
                    case "icon-new":
                        icon = "fa fa-check lateColor";
                        break;
					case "icon-notreceived":
					    icon = "fa fa-envelope"; 
					    break;	
					case "icon-received":
					    icon = "fa fa-envelope-open"; 
					    break;		
                    default:
                        icon = "fa fa-envelope-open";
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
					if(taskNode.rejected != "" && taskNode.rejected != "0" ){
						color = "colorToStructureRej";
					}
                }
                var html = "";

                //if(taskNode.originaldocuments==0 || taskNode.originaldocuments == null){
                	debugger;
                 html = nodeDesigner.format(
                	"OpenTaskWindow({0},{1})".format(taskNode.Id, withoutLogin),
                	color,
                    iconStatusTitle,
                    taskNode.IconClass,
                    taskNode.Structure,
                    structure,
    				delegateFor == ""? taskNode.User : taskNode.User + " " + resources_OnBehalfOf + " " + delegateFor,
    				delegateFor == ""? user : (user + " " + resources_OnBehalfOf + " " + delegateFor).substring(0, 20) + "...",
                    taskNode.IsCC == "true" ? "" : "",
                    taskNode.Purpose,
                    purpose,
                    hijridate,
                    englishDate,
                    time,
                    icon,
                    iconStatusTitle,
                    taskNode.IsCC == "true" ? " " : "Hidden",
                    status,
                    taskNode.acceptedName == "null" ? " " : taskNode.acceptedName);
                //}else{
                //	html = "";
                //}
                var corresPlaceDiv = "<i  title='"+taskNode.CorresPlace+ "' class='fa fa-search'></i>";
                if(taskNode.accepted == "" && taskNode.rejected == "")
            	{
                	 html = html.replace("replaceVar", corresPlaceDiv);
            	}
                else
            	{
                	if(taskNode.accepted == "1")
            		{
                	  var accpetedDiv = "<i  title='"+taskNode.acceptedName+"' class='fa fa-user-circle-o'></i>";
            		  html = html.replace("replaceVar", accpetedDiv+""+corresPlaceDiv);
            		}
                	else if(taskNode.rejected != "" && taskNode.rejected != "0" )
            		{
                	   var accpetedDiv = "<i title='Rejected' class='fa fa-window-close' style='color : red'></i>";
              		   html = html.replace("replaceVar", accpetedDiv+""+corresPlaceDiv);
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