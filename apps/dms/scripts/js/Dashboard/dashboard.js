var colors = ['#ff6384','#36a2eb','#ffce56'];
$(document).ready(function(){
	resizeContainer();
	$.ajax({
		url: 'DMSC?s_cmd=FillDashboarData',
		cache: false,
		success: function(data) {
			console.log(data);
			if(data.Statistic != undefined){
//				for(var i=0;i<data.Statistic.length;i++){
//					// createTopWidget(data.Statistic[i]);
//					createWidget(data.Statistic[i],"Statistic",data.Statistic[i].Position);
//				}
				createWidget(data.Statistic,"Statistic",data.Statistic[0].Position);
			}
			if(data.RecentFiles != undefined){
				createWidget(data.RecentFiles,"RecentFiles",data.RecentFiles.Position);
			}
			if(data.RecentFiles != undefined){
				createWidget(data.RecentOpenedFiles,"RecentOpenedFiles",data.RecentOpenedFiles.Position);
			}
			if(data.Chart != undefined){
				for(var i=0; i<data.Chart.length; i++){
					// createChartWidget(data.Chart[i],i);
					createWidget(data.Chart[i],"Chart",data.Chart[i].Position);
				}
			}
		}
	});
	LoadFavoritesTree();
	if(language1 == "AR" || language1 == "ar")
	{
		$(".dashboardSecondDiv").css("padding-left","5px");
		$(".dashboardFourthDiv").css("padding-right","5px");
	}
	else{
		$(".dashboardSecondDiv").css("padding-right","5px");
		$(".dashboardFourthDiv").css("padding-left","5px");
	}
	$(".dashboardMiddleDiv").css("padding-right","5px");
	$(".dashboardMiddleDiv").css("padding-left","5px");
	
});
$( window ).resize(function() {
	resizeContainer()
});
function resizeContainer(){
	var frameHeight = $(window).height()-20;
	$(".container-fluid").height(frameHeight);
}
function fillChart(ctx,type,data){
	var chart = new Chart(ctx, {
		type: type,
		data: {
			labels: data.labels,
			datasets: [{
				label: 'Serie 1',
				data: data.dataset,
				backgroundColor: data.color,
				borderColor: data.color,
				borderWidth: 1
			}]
		},
		options: {
			scales: {
				yAxes: [{
					ticks: {
						beginAtZero: true
					}
				}]
			}
		}
	});
}
function fillChartMultiDataSet(ctx,type,data){
	var dataSet = [];
	var labels = [];
	for(var i=0;i<data.length;i++){
		var obj = {
			label: 'Serie 1',
			data: data[i].dataset,
			backgroundColor: data[i].color,
			borderColor: data[i].color,
			borderWidth: 1
		}
		dataSet.push(obj);
	}
	var chart = new Chart(ctx, {
		type: type,
		data: {
			labels: data.labels,
			datasets: data.dataset
		},
		options: {
			scales: {
				yAxes: [{
					ticks: {
						beginAtZero: true
					}
				}]
			}
		}
	});
}
var chartIndex = 0;
function createWidget(data,type,position){
	var size = data.Size;
	if(size==undefined){
		size = "col-lg-12 col-md-6";
	}
	if(type=="Statistic"){
		var badgesWidget = "";
		var widget = ""
                +"<div class='card-body'>"
					+"<div class='row no-gutters align-items-center'>"
						+"<div class='col'>"
							+"<div class='text-xs font-weight-bold text-uppercase mb-1 text-secondary'>"+ filesStatistics +"</div><div class='borderBottom'></div>"
							+"<div class='h6 mb-0 text-gray-800' style='color:#32a087;line-height:initial;'>" ;
							
							if(data.length>0){
								badgesWidget = "";
								for(var i=0; i<data.length; i++){		
									widget += "<br><span class='badge badge-"+data[i].Color+"' style='height: 10px;'> </span> "  + data[i].Total + " " + data[i].Title;
									
									if(data[i].Attributes.length>0){
										for(var j=0; j<data[i].Attributes.length; j++){		
											badgesWidget += "<div><small class='mb-0 text-secondary'><span class='badge badge-"+data[i].Color+"'>"+data[i].Attributes[j].Value+"</span> "
											+data[i].Attributes[j].Name+"</small></div>";
										}
									}
									
								}
							}
	    widget +="</div>";
		
	    widget += badgesWidget;

		widget += "</div>"
			+"</div>"
		+"</div>";
		$("."+position).append(widget);
	}
	else if(type=="RecentFiles" || type=="RecentOpenedFiles"){
		var marginStr = "margin-left: 15px;";
		var extensionImg = "";
		if(language1 == "AR" || language1 == "ar")
			marginStr = "margin-right: 15px;";
		
		var widget = "<div class='"+size+" mb-4'>"
        +"<div>"
            +"<div class='card-body'>"
				+"<div class='row no-gutters align-items-center'>"
					+"<div class='col' >"
							+"<div class='text-xs font-weight-bold text-uppercase mb-1 text-secondary'>"+data.Title+"</div> <div class='borderBottom'></div>" 
							+ "<div class='sortable' style='overflow-y:auto; height:450px;'>"
							if(data.Data.length>0){
								for(var i=0; i<data.Data.length; i++){	
									extensionImg = data.Data[i].EXTENSION;
									
									if(extensionImg == "webm" || extensionImg == "mpg" ||extensionImg == "mp2" ||extensionImg == "mpeg" ||extensionImg == "mpe" ||extensionImg == "mpv" 
								    || extensionImg == "ogg" ||extensionImg == "mp4" ||extensionImg == "m4p" ||extensionImg == "m4v" ||extensionImg == "avi" ||extensionImg == "wmv" 
								    || extensionImg == "mov" ||extensionImg == "qt" ||extensionImg == "flv" ||extensionImg == "swf" )
										extensionImg = "video";
									else if(extensionImg == "iso" || extensionImg == "tar" ||extensionImg == "gz" ||extensionImg == "7z" ||extensionImg == "apk" ||extensionImg == "rar" 
								    || extensionImg == "xar" ||extensionImg == "war")
										extensionImg = "archive";
										
									
									widget += "<div class='orderRecent' style='border-bottom: 1px solid lightgray; padding-bottom: 5px; padding-top: 7px;' ";
									if(type=="RecentFiles"){
										widget += "data-index='"+data.Data[i].DKEY+"'> ";
									}
									else{
										widget += "data-index='"+data.Data[i].AUDITDKEY+"'> ";
									}
									widget += "<div style='display: inline-table;" ;
									
									if(extensionImg != 'video' && extensionImg != 'archive'){
										widget += " cursor:pointer;' onClick='openDocumentInViewer("+data.Data[i].DKEY+")'";
									}
									
									widget += "'>" 
											+ 		"<img src='apps/dms/scripts/css/images/"+ extensionImg +".png' style='width: 30px; margin-bottom:-15px'>" 
											+ "</div>"
											+ "<div style='display: inline-table;"+marginStr+"'>" 
											+ 		"<div class='h6' style='color: " + data.Color + "'>" + data.Data[i].DOCNAME + "</div>"
											+ 		"<div><small class='mb-0 text-secondary2'> v."+data.Data[i].VERSION_MAJ + "." + data.Data[i].VERSION_MIN + "." + data.Data[i].VERSION_MDF 
													+ " | " + data.Data[i].USERNAME + " | " + data.Data[i].CREDATE + " | " + data.Data[i].FILESIZE + "</small><br>" ;
											
									if(type=="RecentOpenedFiles"){
												widget += "<small class='mb-0 text-secondary2' >"+openedDate+" : " +data.Data[i].ACTIONDATE+ "</small> ";
									}
											
									widget +=  "</div></div>"
									+ "</div>";
								}
							}
							else{
								widget += "<div class='h6' style='color: #6c757d'>"+ noData +"</div>";						
							}
		
						widget += "</div></div>"
					+"</div>"
				+"</div>"
			+"</div>"
		+"</div>";
	$("."+position).append(widget);
	
	$('.sortable').each(function(){
	    var $this = $(this);
	    $this.append($this.find('.orderRecent').get().sort(function(a, b) {
	        return $(b).data('index') - $(a).data('index'); //desc
//	        return $(a).data('index') - $(b).data('index');	//asc
	    }));
	});
		 
	}
	else if(type=="Chart"){
		var widget ="<div class='card-body'>"
					+"<div class='row no-gutters align-items-center'>"
						+"<div class='col'>"
							+"<div class='text-xs font-weight-bold text-uppercase mb-1 text-secondary'>"+data.Title+"</div>"
							+"<canvas id='chart"+chartIndex+"' height='100'></canvas>"
						+"</div>"
					+"</div>"
        +"</div>";
		$("."+position).append(widget);
		if(data.MultiDataSet!=undefined && data.MultiDataSet==true){
			loadChart(data.Data,document.getElementById('chart'+chartIndex));
		}else{
			loadChart(data,document.getElementById('chart'+chartIndex));
		}
		chartIndex++;
	}
}
function createTopWidget(data){
	var widget = "<div class='col-lg-3 col-md-6 mb-4'>"
	// var widget = "<div class='col-lg-12 col-md-6 mb-4'>"
            +"<div class='card widget-card shadow'>"
                +"<div class='card-body'>"
					+"<div class='row no-gutters align-items-center'>"
						+"<div class='col'>"
							+"<div class='text-xs font-weight-bold text-uppercase mb-1 text-secondary'>"+data.Title+"</div>"
							+"<div class='h4 mb-0 text-gray-800'>"+data.Total+"</div>";
	if(data.Attributes.length>0){
		for(var i=0; i<data.Attributes.length; i++){		
			widget += "<div><small class='mb-0 text-secondary'><span class='badge badge-"+data.Color+"'>"+data.Attributes[i].Value+"</span> "+data.Attributes[i].Name+"</small></div>"
		}
	}
						widget += "</div>"
						+"<div class='widget-icon bg-"+data.Color+" text-white'>"
							+"<i class='fas fa-"+data.Icon+"'></i>"
						+"</div>"
					+"</div>"
                +"</div>"
            +"</div>"
        +"</div>";
	$(".top-widget").append(widget);
}
function createChartWidget(data,index){
	var widget = "<div class='col-lg-6 col-sm-12 mb-4'>"
	// var widget = "<div class='col-lg-12 col-sm-12 mb-4'>"
            +"<div class='card widget-card shadow'>"
                +"<div class='card-body'>"
					+"<div class='row no-gutters align-items-center'>"
						+"<div class='col'>"
							+"<div class='text-xs font-weight-bold text-uppercase mb-1 text-secondary'>"+data.Title+"</div>"
							+"<canvas id='chart"+index+"' height='200'></canvas>"
						+"</div>"
					+"</div>"
                +"</div>"
            +"</div>"
        +"</div>";
	$(".charts").append(widget);
	
	if(data.MultiDataSet!=undefined && data.MultiDataSet==true){
		loadChart(data.Data,document.getElementById('chart'+index));
	}else{
		loadChart(data,document.getElementById('chart'+index));
	}
}
function loadChart(data,ctx){
	if(data.length>1){
		var dataSets = [];
		var labels = [];
		for(var i=0;i<data.length;i++){
			var dataset = []; 
			var color = []; 
			var label = data[i].Title; 
			for(var j=0;j<data[i].Data.length;j++){
				if(!labels.includes(data[i].Data[j].Title)){
					labels.push(data[i].Data[j].Title);
				}else{
					var indexInLabelArray = labels.indexOf(data[i].Data[j].Title);
					var dataIndex = j;
					while(indexInLabelArray>dataIndex){
						dataset.push("0");
						if(data[i].Type=="pie"){
							color.push(colors[dataIndex]);
						}else{
							color.push(colors[1]);
						}
						dataIndex++;
					}
				}
				dataset.push(data[i].Data[j].Count);
				if(data[i].Type=="pie"){
					color.push(colors[j]);
				}else{
					color.push(data[i].Color);
				}
			}
			var obj = {label:label, data:dataset, backgroundColor: color, borderColor: color, borderWidth: 1};
			dataSets.push(obj);
		}
		var obj = {labels: labels, dataset: dataSets};
		fillChartMultiDataSet(ctx,data[0].Type,obj);
	}else{
		var labels = [];
		var dataset = []; 
		var color = []; 
		for(var i=0;i<data.Data.length;i++){
			labels.push(data.Data[i].Title);
			dataset.push(data.Data[i].Count);
			if(data.Type=="pie"){
				color.push(colors[i]);
			}else{
				color.push(colors[1]);
			}
		}
		var obj = {labels:labels, dataset: dataset, color: color};
		fillChart(ctx,data.Type,obj);
	}
}


function LoadFavoritesTree() {
	 $('#jstreeFavoritesDash').jstree({
	        plugins:
           ["contextmenu", "wholerow"],//, "json_data", "ui"],
	        "contextmenu": {
	            "items": GetFavoriteTreeContextMenu,
	            "select_node": false
	        },
	        'core': {
	            'data': {
	                'type': 'POST',
					'url': "DMSC"
	                ,
	                "data": function (node) {
	        	    	isFavoritesListShown = false;
	                    return node.id === '#' ?
	                    		{ "nodeId": "","nodeType" : "1" ,"s_cmd": "getFavoritesTree" } :
	                            { "nodeId": node.id,"nodeType" : "1" ,"s_cmd": "getFavoritesTree" };
	                },
	                "success": function (new_data) {
	                    return new_data.d;
	                }
	            }
	        }
	    }).on('select_node.jstree', function (e, data) {
	    	isFavoritesListShown = false;
	        if (data.node.parent != "#" && data.node.text.indexOf("</a>") < 0 && !data.node.original.TYPE) {
		    	isFavoritesListShown = true;
	        	CreateTab("<span style='font-weight: bolder;'> " + data.node.text + "</span>", data.node.id, 'DisplayFavItems.html?folderId=' + data.node.id+"&UseFM=yes&CSRFId=${CSRFId}");
	        }else if(data.node.parent != "#" && data.node.text.indexOf("</a>") < 0 /*&& data.node.original.parentText*/) {
	        	isFavoritesListShown = true;
        		GoToLocation(data.node.original.itemId,data.node.original.nodeId);
	        }
	    }).on('open_node.jstree', function (e, data){
	    	isFavoritesListShown = false;
	    }).on('close_node.jstree', function (e, data){
	    	isFavoritesListShown = false;
	    }); 
}

function GetFavoriteTreeContextMenu(node) {
	if (node.parent === '#') {
        var rootMenusItem = {};
        rootMenusItem["NewFolder"] = {
            "label": resources_NewFolder,
            "icon": "add-folder",
            "functionName": "AddNewFavoriteFolder",
            "action": function (menu) {
                window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
            }
        };
        rootMenusItem["RefreshFolder"] = {
            "label": resources_Refresh,
            "icon": "Refresh.svg",
            "functionName": "RefreshFavoriteFolder",
            "action": function (menu) {
                window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
            }
        };
        return rootMenusItem;
    } else {
        var rootMenusItem = {};
        if (node.text.indexOf("</a>") < 0 && node.original.TYPE != "record") {
            rootMenusItem["NewFolder"] = {
                "label": resources_NewFolder,
                "icon": "add-folder",
                "functionName": "AddNewFavoriteFolder",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };
            rootMenusItem["DeleteFolder"] = {
                "label": resources_Delete,
                "icon": "TreeContextMenu-Delete-Folder",
                "functionName": "DeleteFolder",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };
            rootMenusItem["RefreshFolder"] = {
                "label": resources_Refresh,
                "icon": "Refresh.svg",
                "functionName": "RefreshFavoriteFolder",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };
        }
        else {
            rootMenusItem["DeleteFolder"] = {
                "label": resources_Delete,
                "icon": "TreeContextMenu-Delete-Item",
                "functionName": "DeleteFolder",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };
        }

        return rootMenusItem;
    }
}

function GoToLocationFolder(folderStructure,deep)
{
	if(!deep) {
		$('#jstree').jstree("deselect_all");
	}
	var nodeCounter = 0;
	var node = window.parent.parent.$('#jstree').jstree(true).get_node(window.parent.parent.$("#" + folderStructure[nodeCounter].Id));
	if(node)
	{
		if(folderStructure.length == 1)
	    {
			window.parent.parent.$('#jstree').jstree("select_node", node);
	    }
		else
		{
			window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2){ 
	    		folderStructure.shift();
	    		GoToLocationFolder(folderStructure,true);
	    	});
		}
	}
}

function GoToLocation(itemId,nodeId,adv)
 {
	var data = {
		itemId : itemId,
		nodeId : nodeId,
		"s_cmd" : "gotolocation"
	};
	CallWebMethod(j2eServerConnector, data, function(retVal) {
		var dataNodes;
		 dataNodes =  retVal.d;
		 window.parent.sessionStorage.dmsGridSelect = true;
		 window.parent.sessionStorage.dmsHdsItem = itemId;
		 GoToLocationFolder(dataNodes);
	}, function(fail) {
		alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}

function openDocumentInViewer(attachUri){
	var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+attachUri
	+"'&UserToken="+usercode+"&Language=ar&viewMode=true&documentMode=Read";
	window.open(frmthumbnailsFrame,'_blank','left=0,top=0,width='+top.$("body").width()+'px,height='+top.$("body").height()+'px,toolbar=no,menubar=yes,status=yes,resizable=yes');

}