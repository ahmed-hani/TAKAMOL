var toggleGrid = true;
var toolbarHeight;
var maximize = false;
var webTitle = "DMS";
var addingFromEnter = false;
var isUserMenuShown = false;
$(window).resize(function () {
    if (maximize) {
        var width = $(window.parent).width();
        var height = $(window.parent).height();
        ResizeDialog(width, height);
    }
});

var isAdmin = "${se.isAdmin}";

function isMaxNumberOfFoldersExceeded(node){
	var  retVal = false;
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: {"nodeId" : node,"s_cmd":"isMaxNumberOfFoldersExceeded"},
        dataType: "json",
        async: false,
        success: function (response) {
        	retVal= response.d;
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        },

		error:function(response){
			
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
    });   
    
    return retVal;
}

function VerPattern() {
    var height = $(window).height();
    var width = $(window).width();
    OpenDialog('DialogIframe', 'DialogDiv', 'Patterns/ManagePatternsPage.html&UseFM=yes', width, height, resources_ManagePattern, false);
}

function Settings() {
	CreateTab("${tr.Settings}", 'recycleBin', 'apps/dms/templates/Settings/settings.html&Count=yes', true, resources_RecycleBin,undefined,true);

}

function DrawSiteToolbar() {
	url = j2eServerConnector;
    data = {    		 
    		 "s_cmd": "getsitemenus"
    };
    folderId = data.folderId;
    CallWebMethod(url, data, function (retVal) {
    debugger;
    	for (var int = 0; int < retVal.SITEMENUS.length; int++) {
    		var fav = false;
    		if(retVal.SITEMENUS[int].NAME == "ES-DMS-SITE-FAVS")
    		{
    			fav = true;
    		}
    		
            var iDiv = $(document.createElement('div'));
            if(fav)   
            	iDiv.attr("onclick", retVal.SITEMENUS[int].JSBLOC+"();event.stopPropagation();");
            else
            	iDiv.attr("onclick", retVal.SITEMENUS[int].JSBLOC+"();");
            
            if(fav)       
            	iDiv.addClass("topIconContainer FavoritesIconContainer");
            else
            	iDiv.addClass("topIconContainer");
            var iFont = $(document.createElement('i'));
            iFont.attr("title",  retVal.SITEMENUS[int].CAPTION);
            iFont.addClass("fa fa-lg " + retVal.SITEMENUS[int].ICON);
            
            
            $(iDiv).append($(iFont));
            $(iDiv).append('<span class="HeaderSpan" resourceattribute="innerHTML">'+retVal.SITEMENUS[int].CAPTION+'</span>');
            
            if(fav)  
            	$(iDiv).append('<div id="favoritesTreeContainer" class="FavoritesTreeContainer"><div id="jstreeFavorites" class="jstreeFavorites"></div></div>');
           
            $("#siteToolbar").append($(iDiv));

            var iLink = $(document.createElement('li'));
            iLink.attr("class", "ui-menu-item Hiddens");
            var iIcon = $(iFont).clone();
            iIcon.removeClass("fa fa-lg " + retVal.SITEMENUS[int].ICON);
            iIcon.addClass("fa fa-lg " + retVal.SITEMENUS[int].ICON + "-Blue");
            $(iLink).append($(iIcon));
            var iSpan = $(document.createElement('span'));
            $(iSpan).text(retVal.SITEMENUS[int].TITLE);
            $(iLink).append($(iSpan));
            
            if(fav)   
            	iFont.attr("onclick", retVal.SITEMENUS[int].JSBLOC+"();event.stopPropagation();");
            else
            	iFont.attr("onclick", retVal.SITEMENUS[int].JSBLOC+"();");
   
            $("#userMenu").prepend($(iLink));
		}
        LoadFavoritesTree();
    },
    function (retVal) {
        alertMessage(resources_Warning,"${tr.PermissionError}", resources_Ok); 
    });
}

$(document).ready(function () {
	if("${se.language1}" == "AR"){
		if("${se.firstname_ar} ${se.lastname_ar}".trim() == ""){
			$("#currentUser, #lbl_PopupUserName").html("${se.firstname} ${se.lastname}");
		    $("#lbl_PopupUserName").html("${se.firstname} ${se.lastname}");
		}else{
			$("#currentUser, #lbl_PopupUserName").html("${se.firstname_ar} ${se.lastname_ar}");
		    $("#lbl_PopupUserName").html("${se.firstname_ar} ${se.lastname_ar}");
		}
	}else{
		$("#currentUser, #lbl_PopupUserName").html("${se.firstname} ${se.lastname}");
	    $("#lbl_PopupUserName").html("${se.firstname} ${se.lastname}");
	}
    $("#currentDep").html(top.depart);
//    $("#lbl_PopupUserName").html(top.currentUser);
//    $("#lbl_PopupStructureName").html(top.depart);
    $("#currentDep").html("("+top.depart+")");
    $("#currentUserIcon").attr("title", top.currentUser);
    DrawSiteToolbar();
    //DisplayRecentFiles();
    $(document).click(function(e){
    	CloseFavoritesList();
   
    if(isUserMenuShown) {
    	 if ("${se.language1}"=="AR"){
    		 
    		 $('#toggle').animate({left:'-300px',opacity:'0'});
    	    }
    	 else{
    		 $('#toggle').animate({right:'-300px',opacity:'0'});
    	 }
//    	document.getElementById( 'OpenUserMenu' ).style.backgroundColor="#00AE8D";
//   	 	document.getElementById( 'userMenuButton' ).style.color="white";
   	
        isUserMenuShown = false;
    }
    });
    
    LoadLanguages();
    //Menu display
    $("ul.dropdown li").hover(function () {
        $('ul:first', this).slideDown("medium");
    }, function () {
        $('ul:first', this).slideUp("medium");
    });

    $("ul.dropdown li ul li:has(ul)").find("a:first").append("<img class='dropImage' src='apps/dms/scripts/css/images/DropArrow.png' />");

    $.jstree.defaults.core.themes.responsive = true;
    $('#a_cabinets').css("background", "transparent url('apps/dms/scripts/css/images/Minimize.svg') 95% no-repeat");

    if ("${se.language1}"=="AR"){
        $('#a_cabinets').css("background", "transparent url('apps/dms/scripts/css/images/Minimize.svg') 5% no-repeat");
    }
    $("#cabinets").slideDown();
    $(".accordions .ul_accordion .li_accordion .a_accordion").click(function () {
        $(".accordions .ul_accordion .li_accordion").css("height", $(".accordions .ul_accordion .li_accordion > a")[0].clientHeight);
        var ulHeight = $(".accordions .ul_accordion")[0].clientHeight;
        var liGroupHeight = ($(".accordions .ul_accordion .li_accordion").length * $(".accordions .ul_accordion .li_accordion > a")[0].clientHeight) - $(".accordions .ul_accordion .li_accordion > a")[0].clientHeight;
        $(this).parent().css("height", "calc(" + ulHeight + "px - " + liGroupHeight + "px)");
        $("." + $(this).next().attr("class")).slideUp();
        $($(this).attr("href")).slideDown();
        $(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "transparent url('apps/dms/scripts/css/images/Maximize.svg') 95% no-repeat")
        if ("${se.language1}"=="AR"){
            $(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "transparent url('apps/dms/scripts/css/images/MaximizeArabic.svg') 5% no-repeat")
        }

        $(this).css("background", "transparent url('apps/dms/scripts/css/images/Minimize.svg') 95% no-repeat");
        if ("${se.language1}"=="AR"){
            $(this).css("background", "transparent url('apps/dms/scripts/css/images/Minimize.svg') 5% no-repeat");
        }
    });
    LoadTree();
    
    ///////////////////////////////////////////////////////////////////////////
    //////	Drag and Drop functionalities from row in a table to jsTree	///////
    ///////////////////////////////////////////////////////////////////////////
    
	//append the 'blue box' to the body 
	var myDiv = document.createElement("div");
    myDiv.setAttribute("id", "blueBox");
	document.body.appendChild(myDiv);
	$("#blueBox").css("position", "absolute");
	$("#blueBox").css("height", "20px");
	$("#blueBox").css("width", "20px");
	//$("#blueBox").css("z-index", "1000");
	$("#blueBox2").hide();
	
	//////////////////////////
	//		Fire Fox		//
	//////////////////////////
	if (navigator.userAgent.indexOf("Firefox") > 0){
		
	var nodeId ="";
	//mouse entering and leaving the iframe
    $("#div_TabsIframes").mouseleave(function mouseState(e) {
		
    	var nodeId ="";    	
		$('#blueBox').hide();

		//if fire fox surprise me
		setTimeout(function(){ 
			nodeId = $(".jstree-wholerow-hovered").parent().attr("id");
			var items = [$("#blueBox").attr("hdsDataLstId")]
			//open the copy/paste window -- check if there is node id and item id
			if(nodeId != "undefined" && nodeId != undefined && nodeId != null && nodeId != "" && $("#blueBox").attr("myDragging") == 1)
			{
				$("#blueBox").attr("myDragging","0");
				var url = j2eServerConnector;
				var data = {
					filesIds: JSON.stringify(items),
				
					nodeId:	 nodeId,
					"s_cmd": "copyDocument"
				};
				CallWebMethod(url, data, function (retVal){
					if (retVal.d == "1"){
						var url = "Clipboard/PasteAction.html&UseFM=yes&folderId=" + nodeId + "&fromMain=1&CSRFId=${CSRFId}";
						window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '450', '350', resources_PasteAction, false);
					}
				},
				function (response){window.parent.alertMessage(resources_Warning,response.responseText, resources_Ok);});
			}
		//end of set time out
		}, 50);

		nodeId=0;
		$('#blueBox').hide();
    });

    $("body").mouseup(function(){
    	$('#blueBox').hide();
    	setTimeout(function(){ $("#blueBox").attr("myDragging","0");}, 150);
	});
	}

	//////////////////////////
	//		Not Fire Fox	//
	//////////////////////////
	else
	{		
		$('#blueBox').hide();	
		//mouse entering and leaving the iframe
		
		$("#div_TabsIframes").mouseenter(function mouseState(e) {
			$('#blueBox').hide();
	    });
	    
	    $("#div_TabsIframes").mouseleave(function mouseState(e) {
			
			$("body").mousemove(function(e){
				$('#blueBox').css({'top': e.pageY - 0, 'left': e.pageX +1});
			});
			if($("#blueBox").attr("myDragging") == 1){
				$('#blueBox').show();
			}				
		});
	
	    $(document).mouseup(function(){
			//check if something being dragged
			if ($("#blueBox").attr("myDragging") == 1){
				var nodeId = $(".jstree-wholerow-hovered").parent().attr("id");
				var items = [$("#blueBox").attr("hdsDataLstId")]
				
				//open the copy/paste window -- check if there is node id and item id
				if(nodeId != "undefined" && nodeId != undefined && nodeId != null && nodeId != "")
				{
					var url = j2eServerConnector;
					var data = {
						filesIds: JSON.stringify(items),
					
						nodeId:	 nodeId,
						"s_cmd": "copyDocument"
					};
					CallWebMethod(url, data, function (retVal){
						if (retVal.d == "1"){
							var url = "Clipboard/PasteAction.html&UseFM=yes&folderId=" + nodeId + "&fromMain=1&CSRFId=${CSRFId}";
							window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '450', '350', resources_PasteAction, false);
						}
					},
					function (response){window.parent.alertMessage(resources_Warning,response.responseText, resources_Ok);});
				}
			}
			$("#blueBox").attr("myDragging","0")
			$('#blueBox').hide();
		});	
	}

	if($('#txtSearch').length > 0){
	    $('#txtSearch').autocomplete({
	    	source: "DMSC?s_cmd=autosuggest",
	    	response: function () {
	             $(this).data('ui-autocomplete')._renderItem = function (ul, item) {
	            	 
	                 return $('<li>').append("&nbsp;&nbsp;"+item.label).appendTo(ul);
	             	}
	             },
	             select: function (event, ui) {
	            	}
	    });
	}

    url = top.j2eServerConnector;
    data = {    		 
    		 "s_cmd": "getMainMenus"
    };
    folderId = data.folderId;
    CallWebMethod(url, data, function (retVal) {
    	
    	var menus ="";
    	var singleMenu = "";
    	for (var int = 0; int < retVal.MAINMAENUS.length; int++) {
    		 singleMenu = retVal.MAINMAENUS[int];
    		 menus ='<div class="" onclick="'+singleMenu.JSBLOC+'"><a class="">'+singleMenu.TITLE+'</a></div>';
    		 $("#mMenus").prepend(menus);
		}
    },
    function (retVal) {
        alertMessage(resources_Warning,"${tr.PermissionError}", resources_Ok); 
    });

    //To remove the added bacground color when opening the context menu
    window.addEventListener("click", removeContextStyle);
    /*document.getElementById("favoritesTreeContainer").addEventListener("click", function(e){
        e.stopPropagation();
    });*/
		
    $('.LogoImage').mousedown(function(event) {
        switch (event.which) {
            case 3:
            	if("${se.usercode}" == "admin"){
            		window.location = 'GlobalMenu?Template=apps/core/templates/frameset/index.html&CSRFId=${CSRFId}&UseFM=yes'
            	}
            	else{debugger;
            		var userfirstmenu = "${se.firstmenu}";
            		if(userfirstmenu == 'CTSC')
            			window.location = 'CTSC';
            	}
                break;
            default:
            	if($("#ifr_dashboard").length == 0){
        			dashboard();
        		}else{
        			$("#li_dashboard").click();
        		}
        }
    });
});

function OpenFolderIfExist()
{
	var nodeId = getQuerystring("folder","");
	OpenFolder(nodeId);
}
function removeContextStyle() {
    $(".jstree-node .contextStyle").each(function () {
        $(this).removeClass("contextStyle");
    });
}
$("#jstree").bind('loaded.jstree', function (e, data) {

    var folderId = getQuerystring("folderId", '');

    if (folderId != "") {
        var data = JSON.stringify({ itemId: folderId });
        CallWebMethod("Main.aspx/GetParentFolderId", data, function (retVal) {

            GetMainParentWindow(window).$('#jstree').jstree("deselect_all");
            folderStructure = JSON.parse(retVal.d);

            var node = GetMainParentWindow(window).$('#jstree').jstree(true).get_node(GetMainParentWindow(window).$("#" + folderStructure[folderStructure.length - 1].Id));
            folderStructure.splice(folderStructure.length - 1, 1);

            var currentNode = node;

            while (folderStructure.length > 0 && node && node.state.loaded) {
                node = GetMainParentWindow(window).$('#jstree').jstree(true).get_node(GetMainParentWindow(window).$("#" + folderStructure[folderStructure.length - 1].Id));
                if (node) {
                    folderStructure.splice(folderStructure.length - 1, 1);

                    currentNode = node;
                }
            }
            sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
            if (folderStructure.length == 0) {
                GetMainParentWindow(window).$('#jstree').jstree("select_node", node);
            }

            GetMainParentWindow(window).$("#jstree").jstree("open_node", currentNode);
            if (typeof (window.screen.width) == 'number') {
                if ((window.screen.width) < 767) {
                    treeOpen = false;
                    ToggleTreePanel();
                }
            }

        }, function (fail) {

        });
    } 
});

$("#jstree").bind('open_node.jstree', function (e, data) {
    var folderStructureStr = sessionStorage.getItem("folderStructure");
    if (typeof (folderStructureStr) != "undefined" && folderStructureStr != null && JSON.parse(folderStructureStr).length > 0) {
        var folderStructure = JSON.parse(folderStructureStr);
        var selectNodeId = folderStructure[0].Id;
        var nodeToSelect = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + selectNodeId));
        var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
        folderStructure.splice(folderStructure.length - 1, 1);
        sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
        window.parent.$("#jstree").jstree("open_node", node);

        if (nodeToSelect) {
            window.parent.$('#jstree').jstree("select_node", nodeToSelect);
        }
    }
});

$("#jstree").bind("select_node.jstree", function (evt, data) {
    if (data.node.parent != "#") {
        var node = data.node;
        setTimeout(function () {
            window.parent.$('#jstree').scrollTop(findPosition(document.getElementById(node.id))[1] - ($("#jstree")[0].offsetHeight / 2));
        }, 1500);
        //$("#jstree").jstree(true).scrollCheck(document.getElementById(node.id).offsetWidth, findPosition(document.getElementById(node.id))[1] - ($("#jstree")[0].offsetHeight / 2));
    }
});

function UploadSingleFileButton(node) {
	var defaultContentTypeId = "";
	var width = 500;
	var height = 350;
	var url = "";
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: { "folderId": node.id,"s_cmd":"getcontenttypeorder"},
        dataType: "json",
        success: function (retVal) {
        	var data =retVal.d;
        	if(data != "error"){
        		for (var i = 0; i < data.DataSource.length; i++) {
        			if(data.DataSource[i].Order == "1"){
        				defaultContentTypeId = data.DataSource[i].ContentTypeId;
        				url = "Upload/UploadFile.html?folderId=" + node.id + "&ContentTypeId="+defaultContentTypeId +"&TableName="+node.original.tableName+"&Versioning="+data.versioning+"&UseFM=yes";
        			}
        		}
        		if(url == ""){
        			url = "Upload/UploadFile.html?folderId=" + node.id+"&TableName="+node.original.tableName+"&Versioning="+data.versioning+"&UseFM=yes";
        		}
            }
            else{
                url = "Upload/UploadFile.html?folderId=" + node.id+"&TableName="+node.original.tableName+"&Versioning="+data.versioning+"&UseFM=yes";
            }
            OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_UploadSingleFile, false);
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        }
    });
}

function addSingleFileButton(node) {
	var nodeId = node.id;
	var url = "apps/dms/templates/Properties/RecordItemProperties.html&UseFM=yes&folderId="+nodeId+"&NODEID="+nodeId+"&DBName=DMS&TableName=DMS_CTTYPE2";
    // OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', '${tr.Record}', false,function(){/* close handler*/},true);
	OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), '${tr.Record}', false,function(){/* close handler*/},true);
    hideLoading();
}

function UploadMultipleFileButton(node) {
	var browserInfo = getBrowserInfo();
    if (browserInfo === "MSIE 9") {
        GetMainParentWindow(window).alertMessage(resources_Warning, resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	    }	
	var defaultContentTypeId = "";
	var url = "";
	//EAS Get default Content Type ID
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: { "folderId": node.id,"s_cmd":"getcontenttypeorder"},
        dataType: "json",
        success: function (retVal) {
        	var data =retVal.d;
        	if(data != "error"){
        		for (var i = 0; i < data.DataSource.length; i++) {
        			if(data.DataSource[i].Order == "1"){
        				defaultContentTypeId = data.DataSource[i].ContentTypeId;
        				url = "Upload/UploadMultiple.html?folderId=" + node.id +"&ContentTypeId="+defaultContentTypeId+"&UseFM=yes";
        			}
        		}
        		if(url == ""){
        			url = "Upload/UploadMultiple.html?folderId=" + node.id+"&UseFM=yes";
        		}
            }
            else{
            	url = "Upload/UploadMultiple.html?folderId=" + node.id+"&UseFM=yes";
            }
        	OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false);
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        }
    });
}

function SendFolderLinkByEmail(node) {
    var width = 780; //$(window).width() - $(window).width() / 4;
    var height = 500; //$(window).height() - $(window).height() / 4;
    var url = "SendByEmail/SendByEmail.html?UseFM=yes&folderId=" + node.id+"&fromFolder=true";
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_SendByEmail, false);
}

function DeleteFolder_Click(node) {
	
	DeleteFolderOrCabinet(node, "folder");
}

function DeleteCabinet_Click(node) {
	DeleteFolderOrCabinet(node, "cabinet");
}

function DeleteFolderOrCabinet(node, type) {
	confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, false, function () {
      	window.parent.showLoading();
    	
        url = j2eServerConnector;
        data = {
        		 folderId: node.id, 
        		 parentId: node.original.fatherId,
	    "s_cmd": "SoftDeleteFolderOrCabinet", type : type
        };
        folderId = data.folderId;
        CallWebMethod(url, data, function (retVal) {
            //Reload Tree
            //window.location.href = window.location.href;
            window.parent.hideLoading();
            if (retVal.d.indexOf("</nopermission>") > -1) {
                alertMessage(resources_Warning, resources_NoPermissions, resources_Ok);
            } else if (retVal.d.indexOf("</exception>") > -1) {
                alertMessage(resources_Warning, retVal.d.split("</exception>")[0], resources_Ok);
            } else {
                alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
                if (node.parents.length != 2) {
                    $("#jstree").jstree(false).refresh_node(node.parent);
                } else {
                    $("#jstree").jstree("refresh");
                }
                if (document.getElementById("li_" + node.id.toLowerCase()) != null) {
                    $("#ifr_" + node.id.toLowerCase()).remove();
                    SetTheTabsDesignsOnClose($("#li_" + node.id.toLowerCase()));
                }
                if(document.getElementById('ifr_recyclebin'))
                	document.getElementById('ifr_recyclebin').contentWindow.location.reload();
                if(document.getElementById('ifr_recentfiles'))
                	document.getElementById('ifr_recentfiles').contentWindow.location.reload();
            }
        },
            function (retVal) {
             window.parent.hideLoading();
                //setInterval(function(){ alertMessage(resources_Warning, retVal.responseText, resources_Ok); }, 1000);
                alertMessage(resources_Warning,"${tr.PermissionError}", resources_Ok); 

            });
    });
}

var bool = false;
var newDocNodeId;
var newDocNodeText;
var isNewDocClicked = false;
$(window).focus(function () {
    if (isNewDocClicked) {
        isNewDocClicked = false;
        if ($("#ifr_" + newDocNodeId).length > 0) {
            ReBuildGridInActiveTab();
        }
    }
});

function ScanFileButton(node) {
   var width = 900;
   var height = 600;

	var url = "Upload/ScanDocument.html?folderId=" + node.id+"&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_ScanFiles, false);
}

function AuditTrailCab_Click(node) {
	
    var rowItem =node.text;// table.rows('.selected').data()[0];
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    var url = "/AuditTrail/ManageAuditTrail.html?CSRFId=${CSRFId}&itemId=" + node.id + "&itemType=1";
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_AuditTrail + " - " + rowItem, false);
}
function AddBatchFiles(node) {
	var defaultContentTypeId = "";
	var url = "";
	//EAS Get default Content Type ID
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: { "folderId": node.id,"s_cmd":"getcontenttypeorder"},
        dataType: "json",
        success: function (retVal) {
        	var data =retVal.d;
        	if(data != "error"){
        		for (var i = 0; i < data.DataSource.length; i++) {
        			if(data.DataSource[i].Order == "1"){
        				defaultContentTypeId = data.DataSource[i].ContentTypeId;
        				url = "Upload/BatchChooser.html?folderId=" + node.id + "&ContentTypeId="+defaultContentTypeId;
        			}
        		}
        		if(url == ""){
        			url = "Upload/BatchChooser.html?folderId=" + node.id;
        		}
            }
            else{
            	url = "Upload/BatchChooser.html?folderId=" + node.id;
            }
            OpenDialog('DialogIframe', 'DialogDiv', url, '400', '200', resources_AddBatch, false, function () {
                if ($("#DialogIframe").length > 0) {
                    showLoading();
                    if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined") {
                        $("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
                    }
                    hideLoading();
                }
            });
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        }
    });
}

var cacheGuid=guid();
function GoToScanFile(node) {
   		 var url;
   		 url = j2eServerIframe + "Upload/ScanDocument.html&source=batch&folderId=" + node.id + "&cacheGuid=" + guid()+"&UseFM=yes";
   		 
  		  window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', "${tr.ScanFiles}", false, function ()
  				{
  					/*ReBuildGrid();*/
  					if ($("#DialogIframe").length > 0)
  					{
  						if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
  						{
  							$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
  						}
  					}
  				});
}

function GoToUploadFiles(node) {
	cacheGuid=guid();
	var defaultContentTypeId = "";
	var url = "";
		//EAS Get default Content Type ID
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"folderId": node.id,
				"s_cmd": "getcontenttypeorder"
			},
			dataType: "json",
			success: function (retVal)
			{
				
				var data = retVal.d;
				if (data != "error")
				{
				
					for (var i = 0; i < data.DataSource.length; i++)
					{
						if (data.DataSource[i].Order == "1")
						{
							defaultContentTypeId = data.DataSource[i].ContentTypeId;
							url = j2eServerIframe + "Upload/UploadMultiple.html&source=batch&folderId=" + node.id + "&cacheGuid=" + cacheGuid + "&fromMultiple=1&ContentTypeId="+defaultContentTypeId+"&UseFM=yes";
						}
					}
					if (url == "")
					{
						url = j2eServerIframe + "Upload/UploadMultiple.html&source=batch&folderId=" + node.id + "&cacheGuid=" + cacheGuid + "&fromMultiple=1"+"&UseFM=yes";
					}
				}
				else
				{
					url = j2eServerIframe + "Upload/UploadMultiple.html&source=batch&folderId=" + node.id + "&cacheGuid=" + cacheGuid + "&fromMultiple=1"+"&UseFM=yes";
				}
				
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', "${tr.UploadMultipleFile}", false, function ()
				{
					/*ReBuildGrid();*/
					if ($("#DialogIframe").length > 0)
					{
						if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
						{
							$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
						}
					}
				});
			},
			failure: function (response)
			{
				alertMessage(resources_Warning, response.d, resources_Ok);
			},
			error:function(response){
				
				 alertMessage(resources_Warning, response.responseText, resources_Ok);
			}
		});
}

function GoToScanWithSeperator(node) {
	var url;
	cacheGuid = guid();
	url = j2eServerIframe + "Upload/ScanDocument.html&source=batch&folderId=" + node.id + "&cacheGuid=" + cacheGuid + "&fromScanSeperator=1&UseFM=yes";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', "${tr.ScanFilesWithSeperator}", false, function ()
	{
		ReBuildGrid();
		if ($("#DialogIframe").length > 0)
		{
			if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
			{
				$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
			}
		}
	});
}

function openPropertiesDialog(itemId, folderId, isEdit) {
    var editQuery = "";
    if (typeof (isEdit) != "undefined") {
        editQuery = "&mode=Edit&formType=update";
    }
    var url = "Properties/ItemProperties.html&itemId=" + itemId + "&CSRFId=${CSRFId}&UseFM=yes&folderId=" + folderId + "&isViewProp=1" + editQuery;
    url+= "&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, '1500', '600', resources_Properties, false);
}

function Properties_Click(node) {
    var url = "Properties/ItemProperties.html&itemId=" + node.id + "&CSRFId=${CSRFId}&UseFM=yes&folderId=" + node.parents[0];
    url+= "&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, '1500', '600', node.text + " - " + resources_Properties, false);
}

function EditProperties_Click(node) {
    var url = "Properties/FolderProperties.html&itemId=" + node.id + "&CSRFId=${CSRFId}&UseFM=yes&folderId=" + node.parents[0] + "&mode=Edit";
    url+= "&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, '550', '600', node.text + " - " + resources_Properties, false);
}

function NewFolderClick(node) {
    $("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFolder' onkeypress=\"SaveFolderKeyPress(this,event,'"
    		+ node.id + "');\" onblur=\"NewFolderFocusOut(this,'" + node.id + "');\"  autofocus></li></ul>");

    var strLength = $("#txtNewFolder").val().length * 2;

    $("#txtNewFolder")[0].setSelectionRange(strLength, strLength);
    $("#txtNewFolder").focus();
	if(isMaxNumberOfFoldersExceeded(node.id) === "true"){
		GetMainParentWindow(window).alertMessage(resources_Warning, "${tr.MaxNumberOfNodesExceeded} :"+" ${sd.dmsMaxNumberOfNodes}", resources_Ok);
	}
	else{
		var url = "ManageFolder.html&folderId="
			+  node.id  + "&mode=New";
	url+= "&UseFM=yes";
	OpenDialog('DialogIframe', 'DialogDiv', url, '850', '600',
			"${tr.AddFolder}", false,
			function(res){
		  $("#jstree").jstree(true).refresh_node(node.id);
          $("#jstree").jstree(true).open_node(node.id);
          /*var data = {
        			itemId: node.id,
        			"s_cmd": "getrecentaddednode"
        		};
        		CallWebMethod(j2eServerConnector, data, function (retVal)
        		{
        			try
        			{
        				var dataNodes = JSON.parse(retVal.d);
        			}
        			catch (e)
        			{
        				var dataNodes = retVal.d;
        			}$('#jstree').jstree("deselect_all");
        			$("#jstree").jstree(true).toggle_node(dataNodes[dataNodes.length - 1].Id);
        			$("#jstree").bind("open_node.jstree", function (e, data)
        			{
        				
        				if(data.node.children.contains(dataNodes[0].ParentId))
    					{$('#jstree').jstree("deselect_all");
                			$("#jstree").jstree('open_node',dataNodes[0].ParentId);
                			
        				}
        				if(data.node.children.contains(dataNodes[0].Id))
    					{
        					$('#jstree').jstree("deselect_all");
    					$("#jstree").jstree('select_node', dataNodes[0].Id);
            			$("#jstree").jstree('open_node',dataNodes[0].Id);
    					}
        			
        			});
        			$('#jstree').jstree("deselect_all");
        			$("#jstree").jstree('select_node', node.id);
        			$("#jstree").jstree('open_node',node.id);
        		}, function (fail) {
        			
       			 alertMessage(resources_Warning, fail.responseText, resources_Ok);

        		});
	*/});	
	}
}

function GenerateSolo_Click(node) {
    var data = { folderId: node.id };
    data = JSON.stringify(data);
    alertMessage(resources_Information, resources_PublishingStarted, resources_Ok);
    CallWebMethod("Main.html/GenerateSoloFromTree", data, function (retVal) {
        if (retVal.d[0] != "exception") {
            window.location.href = siteUrl + "/_layouts/15/DMS2013/DownloadZipPage.aspx?folderName=" + retVal.d[0] + "&fileName=" + retVal.d[1];
        }
        else {
            alertMessage(resources_Warning, resources_ErrorWhilePublish, resources_Ok);
        }
    }, function (retVal) {
    });
}
var flag = true;
function SaveFolderKeyPress(obj, event, id) {
	
    flag = true;	
    event.stopImmediatePropagation();
    if (event.keyCode == 13) {
	event.preventDefault();
        if ($(obj).val().trim() == "") {
            $(obj).css("border-color", "red");
            event.preventDefault();
            return false;
        }
        
        if(bool == false){
        	bool = true;
        	flag  = false;
	        NewFolderFocusOut(obj, id);
        }

    }
}

function NewFolderFocusOut(obj, id) {
	
  if(flag){
   if ($(obj).val() != "" && $(obj).val().startsWith(".")) {
          alertMessage(resources_Warning, resources_TheFileOrFolderName + $(obj).val() + resources_InvalidCharacters, resources_Ok);
          $($(obj)[0].parentNode).remove();
     }  
    else if ($(obj).val() != "") {
    	bool = true;
        //var url = "Main.aspx/SaveFolder";
        var url = j2eServerConnector;
        var data = { parentFolderId: id, folderName: $(obj).val().trim() ,s_cmd:"SaveFolder" };
        CallWebMethodSync(url, data, function (retVal) {
        bool = false;
            if (retVal.d == "Exist") {
                alertMessage(resources_Warning, resources_FolderExist, resources_Ok);
                $($(obj)[0].parentNode).remove();
            } else {
                $("#jstree").jstree(true).refresh_node(id);
                $("#jstree").jstree(true).open_node(id);
            }
        }, function (fail) {
        bool = false;
        });
    }else {
        $($(obj)[0].parentNode).remove();
    }
    $("#jstree").jstree(true).refresh_node(id);
    }
    flag = true;
}

function NewCabinetClick(node) {
	if(isMaxNumberOfFoldersExceeded(node.id) == "true"){
		GetMainParentWindow(window).alertMessage(resources_Warning, "${tr.MaxNumberOfNodesExceeded} :"+" ${sd.dmsMaxNumberOfNodes}", resources_Ok);
	}
	else{
		var url = "apps/dms/templates/ManageCabinet.html&folderId=0&mode=New&UseFM=yes&parentNode="+node.id;
	   // OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', resources_NewCabinet);
	    
		 OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', resources_NewCabinet,false,function(){},true);

	}

}

function EditCabinetClick(node) {
	console.log(node);
	var url = j2eServerConnector;
	var nodeId = node.id;
	var data = {
		folderData : JSON.stringify(node),
		"nodeId": nodeId,
		"s_cmd" : "getnoderights"
	};
	CallWebMethod(url, data,function (fail) {
	              window.parent.hideLoading();
	            alertMessage("Error", fail.error.toString(), resources_Ok);
	        });
    var url = "apps/dms/templates/ManageCabinet.html&folderId=" + node.id + "&mode=Edit&UseFM=yes&parentNode="+node.original.fatherId;
//    var url = "apps/dms/templates/ManageCabinet.html&folderId=0&mode=New&UseFM=yes";
//    OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', resources_EditCabinet+ " - " + node.text, false);
    OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', resources_EditCabinet+ " - " + node.text,false,function(){},true);
}

function ViewFolderPropertiesClick(node)
{

	var contentTypeId = node.original.contentTypeFolder;
	var contentTypeFolderName = node.original.contentTypeFolderName;

	var recordKey = node.original.recordKey;
	var nodeName = node.original.text;

	var url = "apps/dms/templates/Properties/ViewFolderProperties.html&NODEID="
			+ node.id + "&UseFM=yes&DBName=DMS&Code=" + recordKey
			+ "&CONTENTTYPE=" + contentTypeId
			+ "&TableName=DMSFOLDER&CSRFId=${CSRFId}&NODE_NAME=" + nodeName
			+ "&contentTypeFolderName=" + contentTypeFolderName
			+ "&NODEName=" + node.text;
	
	OpenDialog('DialogIframe', 'DialogDiv', url, '500', '550',
			"${tr.ViewProperties} - " + node.text, false, function() {/* close handler*/
			}, true);

	
}
function EditFolderPropertiesClick(node) {
	
	//dms/scripts/js/Properties/FolderProperties
	//Properties/FolderProperties.html&DBName=DMS&TableName=DMSNODE_CTTYPE2&Code="+recordKey+"&CSRFId=${CSRFId}&UseFM=yes&isEditMode=1&NODEID=" + data.node.id+"&CONTENTTYPE="+contentTypeId ;
	var contentTypeId=	node.original.contentTypeFolder;
	var contentTypeFolderName=	node.original.contentTypeFolderName;
	
	var recordKey=	node.original.recordKey;
	var nodeName=	node.original.text;
	
	 var url = "apps/dms/templates/Properties/FolderProperties.html&NODEID=" + node.id + "&UseFM=yes&DBName=DMS&Code="+recordKey+"&CONTENTTYPE="+contentTypeId+"&TableName=DMSNODE_CTTYPE2&CSRFId=${CSRFId}&mode=Edit&isFolderProperties=true&formType=update";
//	var url = "apps/dms/templates/Properties/ViewFolderProperties.html&NODEID=" + node.id + "&UseFM=yes&DBName=DMS&Code="+recordKey+"&CONTENTTYPE="+contentTypeId+"&TableName=DMSFOLDER&CSRFId=${CSRFId}&NODE_NAME="+nodeName+"&contentTypeFolderName="+contentTypeFolderName;
OpenDialog('DialogIframe', 'DialogDiv', url, '500', '550', "View Properties - "+node.text,false,function(){/* close handler*/},true);
}

function DisplayRecentFiles() {
	
		
	  CreateTab(resources_RecentFiles, 'RecentFiles', "apps/dms/templates/BaseGrid/baseGrid.htm&viewId=&customView=true&isDraggable=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&DBName=DMS&folderId=307&TableName=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&isrecent=true", 
			  undefined, resources_RecentFiles,null,true,false);

}

function NewDocument(node) {
    showLoading();
    sessionStorage.setItem("BreadCrumb_" + node.id, JSON.stringify(node.parents));
    var url = 'DisplayItems.html?folderId=' + node.id+"&UseFM=yes&CSRFId="+getQuerystring("CSRFId");
    CreateTab(node.text, node.id, url, undefined, $("#jstree").jstree(true).get_path(node, "/"));
    CallWebMethod("Main.html/GetDocumentTemplate", JSON.stringify({ folderId: node.id }),
        function (retVal) {
            var data = JSON.parse(retVal.d);
            CreateNewWordDocument(siteUrl + "/" + data[0], data[1] + "/", 'SharePoint.OpenDocuments', false, true);
            isNewDocClicked = true;
            newDocNodeId = node.id;
            newDocNodeText = node.text;
             window.parent.hideLoading();
        },
        function (fail) {
              window.parent.hideLoading();
            alertMessage("Error", fail.error.toString(), resources_Ok);
        });
}

function ViewDocuments(node) {
    if (node.parent != "#") {
        sessionStorage.setItem("BreadCrumb_" + node.id, JSON.stringify(node.parents));
        CreateTab(node.text, node.id, 'apps/dms/templates/DisplayItems.html&param1=DMS&folderId=' + node.id+"&UseFM=yes&TableName2="+node.original.tableName+"&CSRFId="+getQuerystring("CSRFId"), undefined, $("#jstree").jstree(true).get_path(node, "/"),null,true);
    }
}

function Rename_Click(node) {
    Rename(node.id);
}

function SelectPattern_Click(node) {
	if(isMaxNumberOfFoldersExceeded(node.id) == "true"){
		GetMainParentWindow(window).alertMessage(resources_Warning, "${tr.MaxNumberOfNodesExceeded} :"+" ${sd.dmsMaxNumberOfNodes}", resources_Ok);
	}
	else{
	    var url = "Patterns/SelectPattern.html?UseFM=yes&folderId=" + node.id;//"/apps/dms/templates/Patterns/SelectPattern.html?folderId=" + node.id;
	    OpenDialog('DialogIframe', 'DialogDiv', url, '500', '300', resources_SelectPattern);
	}
}
function AlertMe(node)
{
	
	var data ={
			node: node.id,
			"s_cmd" : "nodetype"
			};
	CallWebMethod("DMSC", data, function (retVal) {
        if (retVal.d != "1") {        	
        	var url = "AlertMe/AlertMe.html?folderId=" + node.id+"&CSRFId=${CSRFId}&UseFM=yes&type="+retVal.type +"&nodeName="+retVal.name;
        	OpenDialog('DialogIframe', 'DialogDiv', url, '850', '500', "${tr.AlertMe}");}
       
    }, function (fail) {
    	
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);


    });
	
}

function AlertMe_sendEmail(node)
{
	
	var data ={
			node: node.id,
			"s_cmd" : "test"
			};
	CallWebMethod("DMSC", data, function (retVal) {
       /* if (retVal.d != "1") {        	
        	var url = "AlertMe/AlertMe.html?folderId=" + node.id+"&CSRFId=${CSRFId}&UseFM=yes&type="+retVal.type +"&nodeName="+retVal.name;
        	OpenDialog('DialogIframe', 'DialogDiv', url, '850', '500', "${tr.AlertMe}");}*/
       
    }, function (fail) {
    	
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);


    });
	
}

function Rename(nodeId) {
    $("#jstree #" + nodeId).html("<input type='text' id='txt_" + nodeId + "_anchor' onblur='if(!isNodeStateSavedKeyPress){SaveNodeState(this);}isNodeStateSavedKeyPress=false;' oldValue='" + $('#jstree').jstree(true).get_node($("#" + nodeId)).text + "'  onkeypress='onEnterPress(event,this);'  value='" + $('#jstree').jstree(true).get_node($("#" + nodeId)).text + "' autofocus>");
    var strLength = $("#jstree #" + nodeId +  ' #txt_' + nodeId + "_anchor").val().length * 2;
    $("#jstree #" + nodeId +  ' #txt_' + nodeId + "_anchor")[0].setSelectionRange(strLength, strLength);
    $("#jstree #" + nodeId +  ' #txt_' + nodeId + "_anchor").focus();
    }

function GetResourceValue(key) {
	 //TODO FIX IT !!!
	 var retVal = key;
	 var resource = "resources_" + retVal;
	 retVal = $(this).attr(resource);
	 return retVal;
}

var isNodeStateSavedKeyPress = false;
function onEnterPress(event, obj) {

    if (event.keyCode == 13) {
        isNodeStateSavedKeyPress = true;
        SaveNodeState(obj);
        event.preventDefault();
       // return true;
    }

  // return false;
}

window.addEventListener("keydown", function (event) {

    if (event.defaultPrevented) {

        return;
    }

    var handled = false;
    if (event.keyCode !== undefined && event.keyCode == 113) {

        var node = $("#jstree").jstree("get_selected");
        if (typeof (node) != "undefined" && node.length > 0 && $('#jstree').jstree(true).get_parent(node) != "#" && $('#jstree').jstree(true).get_node(node).original.canberenamed) {
            Rename(node[0]);
        }
        // alert("You can't leave this blank.");
        //$(obj).focus();

        return false;
    }
    if (handled) {
        event.preventDefault();
    }

}, true);

$(document).mouseup(function (e) {
    //var container1 = $("#userMenu");

    //if (!container1.is(e.target) && container1.has(e.target).length === 0) {
    //    $("#langs").slideUp("medium");
    //    $("#userMenu").slideUp("medium");
    //}

    var iframe = $("#div_TabsIframes iframe");
    if (iframe != undefined) {
        for (var i = 0; i < iframe.length; i++) {
            var iframeContent = (iframe[i].contentWindow.document || iframe[i].contentDocument);
            $(iframeContent).find(".ui-contextmenu").each(function () {
                $(this).slideUp("medium");
            });
        }
    }
})

function SaveNodeState(obj) {
       //  window.parent.showLoading();
    var oldValue = $(obj).attr("oldValue");
    var newVal = $(obj).val().trim();
    var nodeid = obj.id.split("_")[1];

    if (newVal == "" || newVal == oldValue) {
        // $(obj).focus();
        $("#jstree").jstree(true).refresh_node(nodeid);
       //  window.parent.hideLoading();
        return false;
    }
    var restrictedChars = getRestrictedChars();
    for (var i = 0; i < restrictedChars.length; i++) {
        if (newVal.indexOf(restrictedChars[i]) > -1) {
            alertMessage(resources_Warning, resources_TheFileOrFolderName + newVal + resources_InvalidCharacters, resources_Ok);
            //alert();
            var strLength = $(obj).val().length * 2;

           // $(obj).focus();
           // $(obj)[0].setSelectionRange(strLength, strLength);
          //      window.parent.hideLoading();
            return false;
        }
    }

    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: { containerId: nodeid, newName: newVal ,"s_cmd":"RenameContainer"},
        dataType: "json",
        success: function (retVal) {
            var data =retVal.d;
            if (data.length == 4) {


                if (data[2].Value == "List") {
                    window.parent.alertMessage(resources_Warning, resources_CabinetAlreadyExists, resources_Ok);
                    $("#jstree").jstree(true).refresh_node(nodeid);

                } else if (data[2].Value == "Folder") {
                    alertMessage(resources_Warning, resources_TheFileOrFolderName + data[1].Value + " " + resources_AlreadyExist, resources_Ok);
                    $("#jstree").jstree(true).refresh_node(nodeid);
                }
                else if (data[2].Key == "Error") {
                    alertMessage(resources_Warning, data[2].Value, resources_Ok);
                    $("#jstree").jstree(true).refresh_node(nodeid);
                } else {
                    $("#jstree").jstree(true).refresh_node(data[0].Value);

                    $("#jstree").jstree('set_text', data[0].Value, data[1].Value);



                    var node = window.parent.$('#jstree').jstree(true).get_node(nodeid);
                    var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
                 
                   // CreateTab(data[1].Value, data[0].Value, 'apps/dms/templates/DisplayItems.html&DBName=DMS&UseFM=yes&folderId=' + data[0].Value+"&TableName="+data[3].Value, undefined, rootNode,null,true);
                }
            } else {
                
                if (data[0].Key == "ExistInRecycleBin" || data[0].Key == "Exist") {
                	
            /*  	  var url = "apps/dms/templates/FolderExist/RenameFolderExistOptions.html" +
            		
            		"?UseFM=yes" +"&oldName="+newVal+"&folderId="+data[0].nodeId;*/
              	   alertMessage("${tr.Warning}","${tr.CabinetAlreadyExists}", "${tr.OK}");
            
            		   	
	            }
                else
            	{
                	alertMessage(resources_Warning, "${tr.PermissionError}", resources_Ok);
            	}
                $("#jstree").jstree(true).refresh_node(nodeid);
            }

            //  window.parent.hideLoading();
        },error:function(response){
			
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		},
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
            // window.parent.hideLoading();
        }
    });

}

function searchContent() {
	
    var text = $('#txtSearch').val();
    if (text.trim() == "") {
    	
        alertMessage(resources_Warning, resources_EnterCriteriaToSearch, resources_Ok);
        $('#txtSearch').focus();
        return false;
    }
    	  sessionStorage.setItem("SearchText", text);
    	 
    	  CreateTab("<span style='font-weight: bolder;'>${tr.ContentSearch} ("+text+")</span>" ,
    			  null,
    			  'apps/dms/templates/Search/ContentSearchResult.html&UseFM=yes&searchText='+encodeURI(text)+"&searchOCR="+$("#searchOCR").val(),
    			  undefined,
    			  "${tr.ContentSearch}",
    			  null
    			  ,true,false);            
}

function onkeypressEnterSearchContent(event) {
    if (event.keyCode == 13) {
        searchContent();
        event.preventDefault();
    }
}

//function onkeypressEnterSearchFolders(event) {
//    if (event.keyCode == 13) {
////        openFolderSearchTab();
//    	var searchText = $("#txtSearchFolder").val();
//    	if(searchText == ""){
//    		$('#jstree').jstree(true).search(searchText);
////    		$('#jstree').jstree("destroy");
////    		LoadTree();
//    	}else{
//        	$("#jstree").jstree("open_all");
//        	var checkAllNodesOpenedInterval = window.setInterval(function(){
//        		if($("#jstree .jstree-closed").length==0){
//      			  	clearInterval(checkAllNodesOpenedInterval);
//            		$('#jstree').jstree(true).search(searchText);
//        		}
//        	}, 100);
//    	}
//        event.preventDefault();
//    }
//}
function onkeypressEnterSearchFolders(event) {
    if (event.keyCode == 13) {
        openFolderSearchTab();
        event.preventDefault();
    }
}

function LoadFavoritesTree() {
	 $('#jstreeFavorites').jstree({
	        plugins:
            ["contextmenu", "wholerow"],//, "json_data", "ui"],
	        "contextmenu": {
	            "items": GetFavoriteTreeContextMenu,
	            "select_node": false
	        },
	        'core': {
	            'data': {
	                'type': 'POST',
					'url': j2eServerConnector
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
//	        	if(data.node.original.TYPE == "record"){
//	        	}else{
	        		//CreateTab("<span style='font-weight: bolder;'> " + data.node.original.parentText + "</span>", data.node.parent, 'DisplayFavItems.html?folderId=' + data.node.parent+"&UseFM=yes&CSRFId=${CSRFId}");
	        		GoToLocation(data.node.original.itemId,data.node.original.nodeId);
//	        	}
	        }
	    }).on('open_node.jstree', function (e, data){
	    	isFavoritesListShown = false;
	    }).on('close_node.jstree', function (e, data){
	    	isFavoritesListShown = false;
	    }); 
}

function GoToLocationFolder(folderStructure,deep)
{
		
	/*window.parent.sessionStorage.dmsGridSelect = true;
	 window.parent.sessionStorage.dmsHdsItem = ukid;*/ //for selected object in Display Item Grid
	if(!deep)
		{
		$('#jstree').jstree("deselect_all");
		}
	
	 var nodeCounter = 0;
	 
	  var node = $('#jstree').jstree(true).get_node(window.parent.parent.$("#" + folderStructure[nodeCounter].Id));
	  
	  if(node)
	  {
	   if(folderStructure.length == 1)
	   {
	    $('#jstree').jstree("select_node", node);
	   }
	   else
	   {
	    $("#jstree").jstree("open_node", node,function(e1,e2)
	    	{ 
	    		folderStructure.shift();
	    		GoToLocationFolder(folderStructure,true);
	    	});
	   }
	  }
	  else
	  {
	   window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2)
			   {
		   			folderStructure.shift();
		   			GoToLocationFolder(folderStructure,true);
		   		});
	  }
	  
	 
	 
	
}

function GoToLocation(itemId,nodeId,adv)
 {
	var data = {
		// itemId: UniqueIdParser(uniqueId),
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
//		 var intervalId = window.setInterval(function(){
//			 if($("#ifr_"+nodeId).contents().find("#searchfield").length == 1){
//				 clearInterval(intervalId);
//				 $("#ifr_"+nodeId).contents().find("#searchfield").val("KEY::"+itemId);
//				 var e = jQuery.Event("keypress");
//				 e.which = 13; //choose the one you want
//				 e.keyCode = 13;
//				 $("#ifr_"+nodeId).contents().find("#searchfield").trigger(e);
//			 }
//		 }, 500);
	}, function(fail) {
		alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}

function downloadZip(node)

{
	

	window.location.href ="DMSC?s_cmd=downloadfolderzip&folderId="+node.id;
	
	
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

function AddNewFavoriteFolder(node) {
	event.stopPropagation();
    $("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFavFolder' onkeypress=\"SaveFavFolderKeyPress(this,event,'" + node.id + "');\" onblur=\"NewFavFolderFocusOut(this,'" + node.id + "');\"  autofocus></li></ul>");

    var strLength = $("#txtNewFavFolder").val().length * 2;

    $("#txtNewFavFolder")[0].setSelectionRange(strLength, strLength);
    $("#txtNewFavFolder").focus();
}

var favoriteListId = "";
/*function SaveFavFolderKeyPress(obj, event, id) {
	
	 event.stopImmediatePropagation();
	    if (event.keyCode == 13) {
	        if ($(obj).val().trim() == "") {
	            $(obj).css("border-color", "red");
	            event.preventDefault();
	            return false;
	        }
	        //$("#txtSearch").focus();
	        
		NewFavFolderFocusOut(obj, id);
		//event.preventDefault();
		//return false;
	    }
	}

function NewFavFolderFocusOut(obj, id) {
	
    if ($(obj).val().trim() != "") {
        var url = j2eServerConnector;
        var data = { listId: favoriteListId, folderId: id, name: $(obj).val().trim() ,"s_cmd": "newFavFolder"};
        CallWebMethod(url, data, function (retVal) {
            if (retVal.d != "1") {
            	GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
            }
            $("#jstreeFavorites").jstree(true).refresh_node(id);
        }, function (fail) {

        });
    } else {
        $($(obj)[0].parentNode).remove();
    }
    return false;


}
*/

function SaveFavFolderKeyPress(obj, event, id)
{
	event.stopImmediatePropagation();
	if (event.keyCode == 13)
	{
		
		if ($(obj).val().trim() == "")
		{
			$(obj).css("border-color", "red");
			event.preventDefault();
			return false;
		}
		
		addingFromEnter = true;
		NewFavFolderKeyPressing(obj, id);
	}
}

function NewFavFolderFocusOut(obj, id)
{
	if (addingFromEnter)
	{
		addingFromEnter = false;
		event.preventDefault();
		return false;
	}
	if ($(obj).val().trim() != "")
	{
		var url = j2eServerConnector;
        var data = { listId: favoriteListId, folderId: id, name: $(obj).val().trim() ,"s_cmd": "newFavFolder"};
        CallWebMethod(url, data, function (retVal) {
            if (retVal.d != "1") {
            	GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
            }
            $("#jstreeFavorites").jstree(true).refresh_node(id);
        }, function (fail) {

        });
	}
	else {
        $($(obj)[0].parentNode).remove();
    }
}

function NewFavFolderKeyPressing(obj, id)
{
	if ($(obj).val().trim() != "")
	{
		var url = j2eServerConnector;
        var data = { listId: favoriteListId, folderId: id, name: $(obj).val().trim() ,"s_cmd": "newFavFolder"};
        CallWebMethod(url, data, function (retVal) {
            if (retVal.d != "1") {
            	GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
            }
            $("#jstreeFavorites").jstree(true).refresh_node(id);
        }, function (fail) {

        });
	}
	else {
        $($(obj)[0].parentNode).remove();
    }
}

function DeleteFolder(node) {
	event.stopPropagation();
    confirmMessage(resources_Confirm, resources_DeleteFavQuestion, resources_Yes, true, function () {
    	var url = j2eServerConnector;
        var data = { folderId: node.id , "s_cmd": "deletefavfolder" };
        CallWebMethod(url, data, function (retVal) {
            if (retVal.d != "1") {
                alertMessage(resources_Warning, retVal.d, resources_Ok);
            } else {
                alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
                $("#jstreeFavorites").jstree(true).refresh_node(node.parent);
            }
        }, function (fail) {
       	 alertMessage(resources_Warning, fail.responseText, resources_Ok);


        });
    });
}

function RefreshFavoriteFolder(node) {
    $('#jstreeFavorites').jstree(true).refresh_node(node.id);
    event.stopPropagation();
}

var items;

//var GetLists = [{ "id": "133d20cf-af78-4bde-ae71-705012624a60", "text": "DMS 2013", "icon": "CabinetFolder", "state": { "opened": true, "disabled": false, "selected": false }, "children": [{ "id": "710d8001-ce44-44ad-9163-165de6097449", "text": "External Broadcast", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "049e1c50-e2c1-45de-a71e-f4e5b0bff2d4", "text": "Incoming", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "3fafc021-9d49-4bc0-a7b3-cf3c605090c7", "text": "Internal", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "16b8f006-a158-4450-a14f-d67b95663e44", "text": "Internal BroadCast", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "72089314-ab33-4957-a7cd-6a0bbe74da73", "text": "Internal Memos", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "5a25aaaa-cea9-4550-9c0b-ae167292103b", "text": "Outgoing", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "2795febc-0c84-47d1-9783-86bdd393682b", "text": "RSA Cab", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "1d5f8bc8-e7f3-4146-9a29-cbd35939207d", "text": "Ø§Ù„Ø§Ø³Ù… 1", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }], "data": null, "menus": null, "canberenamed": false, "hasuniquepermission": false }];
//var GetFoldersOne = [{ "id": "f9c65538-f0cb-4219-9963-0889652cd74d", "text": "External Broadcast", "icon": "OpenedSubFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "d4089d5a-7372-4093-bd48-d95b294ab46a", "text": "New Folder", "icon": "OpenedSubFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }];
//var GetFoldersTwo = [{ "id": "042e4883-8882-47c2-9e37-341938e32176", "text": "Incoming Correspondences", "icon": "OpenedSubFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }];
//var GetSubFoldersOne = [{ "id": "dafd2399-7402-40f8-9924-86daad2d3e10", "text": "2015", "icon": "Leaf", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }];

//var allItems = [{ "id": "133d20cf-af78-4bde-ae71-705012624a60", "text": "DMS 2013", "icon": "CabinetFolder", "state": { "opened": true, "disabled": false, "selected": false }, "children": [{ "id": "710d8001-ce44-44ad-9163-165de6097449", "text": "External Broadcast", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": [{ "id": "f9c65538-f0cb-4219-9963-0889652cd74d", "text": "External Broadcast", "icon": "OpenedSubFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "d4089d5a-7372-4093-bd48-d95b294ab46a", "text": "New Folder", "icon": "OpenedSubFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }], "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "049e1c50-e2c1-45de-a71e-f4e5b0bff2d4", "text": "Incoming", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "3fafc021-9d49-4bc0-a7b3-cf3c605090c7", "text": "Internal", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "16b8f006-a158-4450-a14f-d67b95663e44", "text": "Internal BroadCast", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "72089314-ab33-4957-a7cd-6a0bbe74da73", "text": "Internal Memos", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "5a25aaaa-cea9-4550-9c0b-ae167292103b", "text": "Outgoing", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": false }, { "id": "2795febc-0c84-47d1-9783-86bdd393682b", "text": "RSA Cab", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }, { "id": "1d5f8bc8-e7f3-4146-9a29-cbd35939207d", "text": "Ø§Ù„Ø§Ø³Ù… 1", "icon": "ClosedMainFolder", "state": { "opened": false, "disabled": false, "selected": false }, "children": true, "data": null, "menus": null, "canberenamed": true, "hasuniquepermission": true }], "data": null, "menus": null, "canberenamed": false, "hasuniquepermission": false }];

var mainTree = "";

function LoadTree() {
	mainTree = $('#jstree').jstree({
        'core': {
            "check_callback" : true,
            'data': {
            	"url": function (node) 
            	{
            		var url = "DMSC";
            		return url;
            	},
            	"type": "POST",
            	"dataType" : "JSON",
            	//"contentType" : "application/json; charset=utf-8",
            	"data": function(node){
            		return {
            			"s_cmd":"treemanager",
            			"nodeId" : node.id ,
            			"nodeType": 1 ,
            			"start": 0 ,
            			CSRFId : '${CSRFId}'
            		};
            	},
            	"success": function (new_data) {  	
                    return new_data;
                },
                "error":function(response){
        			
       			 alertMessage(resources_Warning, response.responseText, resources_Ok);
       		}
       		
       		
            }
        },
        plugins:
            ["contextmenu", "types", "wholerow",  "search"],
        "contextmenu": {
            "items": customMenu,
            "select_node": false
        },
        "search": {
            'case_sensitive' : false,
            'show_only_matches' : true
        },
        "types": {
            "OpenedMainFolder": {
                "icon": {
                    "image": "OpenedMainFolder"
                }
            },
            "ClosedMainFolder": {
                "icon": {
                    "image": "ClosedMainFolder"
                }
            },
            "OpenedSubRecordFolder": {
                "icon": {
                    "image": "OpenedSubRecordFolder"
                }
            },
            "ClosedSubRecordFolder": {
                "icon": {
                    "image": "ClosedSubRecordFolder"
                }
            },
            "OpenedMainRecordFolder": {
                "icon": {
                    "image": "OpenedMainRecordFolder"
                }
            },
            "ClosedMainRecordFolder": {
                "icon": {
                    "image": "ClosedMainRecordFolder"
                }
            },
            "OpenedSubRecordFolder": {
                "icon": {
                    "image": "OpenedSubRecordFolder"
                }
            },
            "ClosedSubRecordFolder": {
                "icon": {
                    "image": "ClosedSubRecordFolder"
                }
            }            
        }
    }).on('select_node.jstree', function (e, data) {
    	if(data.node.data != null && data.node.data.LoadMore != null){
    		if(data.node.data.LoadMore = true && data.node.text == "..."){
    			loadNext(data.node.data.Next, data.node.parent, data.node.id, -1, false);
    		}
    	}else{
    		if (data.node.parent != "#" && data.node.original.iscontent=="1") {
                url = 'apps/dms/templates/DisplayItems.html&param1=DMS&UseFM=yes&folderId=' + data.node.id +'&TableName2='+data.node.original.tableName;
                url = url + '&l_tableparams='+data.node.original.tableParams+"&CSRFId=${CSRFId}"/*+ '&l_command='+data.node.original.command;*/	     
                url += '&folderType='+data.node.original.folderType;
                if(data.node.original.relatedColumn != ""){
                	url += '&relatedColumn='+data.node.original.relatedColumn;
                } 
                CreateTab("<span style='font-weight: bolder;'> " + data.node.text + "</span>",
                		data.node.id,url
                		,
                		undefined,
                		$("#jstree").jstree(true).get_path(data.node, "/"),
                		null,
                		true, false);
            }
    	}
    }).on('loaded.jstree', function () {
	    OpenFolderIfExist();
        $("#jstree a").bind("onmousedown",
            function () { 
                $treeView.jstree("show_contextmenu", $(this));
                
            }
        );
    });
}

function Node_Selected(data) {
    if (data.node.parent != "#") {
        sessionStorage.setItem("BreadCrumb_" + data.node.id, JSON.stringify(data.node.parents));    
        CreateTab("<span style='font-weight: bolder;'> " + data.node.text + "</span>", data.node.id, 'DisplayItems.aspx?folderId=' + data.node.id, undefined, $("#jstree").jstree(true).get_path(data.node, "/"), data.node);
    }
}

function loadNext(next, parentId, nodeId, targetNodeId, exactText){
	var targetNodeExist = false;
	if($('#jstree').jstree(true).get_node(nodeId).text == "..."){
		var searchText = "";
		$('#jstree').jstree('rename_node', nodeId, "Loading");
		if ($("#txtSearchFolder").val() != "" && targetNodeId == -1) {
			searchText = $("#txtSearchFolder").val();
	    }
		setTimeout(function () {
			$.ajax({
		        type: "POST",
		        async: false,
		        url: "",
		        data: {
		        	"s_cmd":"treemanager",
					"nodeId" : parentId ,
					"nodeType": 1 ,
					"start": next ,
					"search": searchText,
					"exactText": exactText,
					CSRFId : '${CSRFId}'
		        },
		        dataType: "json",
		        success: function (response) {
		        	$('#jstree').jstree('delete_node', nodeId);
		        	for(var i=0; i< response.length; i++){
		            	$('#jstree').jstree('create_node', parentId, response[i], "last", false, false);
		            	if(targetNodeId == response[i].id){
		            		targetNodeExist = true;
		            	}
		        	}
		        	if(targetNodeId != -1 && !targetNodeExist){
		        		if($('#jstree').jstree(true).get_node(nodeId)){
		        			loadNext($('#jstree').jstree(true).get_node(nodeId).data.Next, parentId, nodeId, targetNodeId, false);
		        		}
		        	}
		        },
		        failure: function (response) {
		        	$('#jstree').jstree('rename_node', nodeId, "...");
		            alertMessage(resources_Warning, response.d, resources_Ok);
		        },
				error:function(response){
					$('#jstree').jstree('rename_node', nodeId, "...");
					 alertMessage(resources_Warning, response.responseText, resources_Ok);
				}
		    });  
		}, 10);
	}
}

function searchTree(nodeId, searchText, exactText, openChild){
	var node = $('#jstree').jstree(true).get_node(nodeId);
	if(node){
		$("#jstree").jstree("open_node", node,function(e1,e2){
			var children = e1.children;
			for(var i=0; i< children.length; i){
				if($('#jstree').jstree(true).get_node(children[i])){
					$('#jstree').jstree('delete_node', children[i]);
				}
			}
			setTimeout(function () {
				$.ajax({
					type: "POST",
					async: false,
					url: "",
					data: {
						"s_cmd":"treemanager",
						"nodeId" : nodeId ,
						"nodeType": 1 ,
						"start": 0 ,
						"search": searchText,
						"exactText": exactText,
						CSRFId : '${CSRFId}'
					},
					dataType: "json",
					success: function (response) {
						for(var i=0; i< response.length; i++){
							if(!$('#jstree').jstree(true).get_node(response[i].id)){
								$('#jstree').jstree('create_node', nodeId, response[i], "last", false, false);
							}
						}
						if(openChild){
							for(var i=0; i< response.length; i++){
								if($('#jstree').jstree(true).get_node(response[i].id)){
									var node = $('#jstree').jstree(true).get_node(response[i].id);
									$('#jstree').jstree('open_node', node);
									if(response.length == 1){
										$('#jstree').jstree('deselect_all');
										$('#jstree').jstree('select_node', node);
									}
								}
							}
						}
					},
					failure: function (response) {
						alertMessage(resources_Warning, response.d, resources_Ok);
					},
					error:function(response){
						alertMessage(resources_Warning, response.responseText, resources_Ok);
					}
				});  
			}, 10);
		});
	}
}

function getBrowserInfo() {
    var ua = navigator.userAgent, tem,
	M = ua.match(/(opera|chrome|safari|firefox|msie|trident(?=\/))\/?\s*(\d+)/i) || [];
    if (/trident/i.test(M[1])) {
        tem = /\brv[ :]+(\d+)/g.exec(ua) || [];
        return 'IE ' + (tem[1] || '');
    }
    if (M[1] === 'Chrome') {
        tem = ua.match(/\b(OPR|Edge)\/(\d+)/);
        if (tem != null) return tem.slice(1).join(' ').replace('OPR', 'Opera');
    }
    M = M[2] ? [M[1], M[2]] : [navigator.appName, navigator.appVersion, '-?'];
    if ((tem = ua.match(/version\/(\d+)/i)) != null)
        M.splice(1, 1, tem[1]);
    return M.join(' ');
}

var browserInfo = getBrowserInfo();
var isChrome = browserInfo.indexOf("Chrome") != -1 ? true : false;
var isFirefox = browserInfo.indexOf("Firefox") != -1 ? true : false;

var hasOwnProperty = Object.prototype.hasOwnProperty;

function isEmpty(obj) {

    // null and undefined are "empty"
    if (obj == null) return true;

    // Assume if it has a length property with a non-zero value
    // that that property is correct.
    if (obj.length > 0)    return false;
    if (obj.length === 0)  return true;

    // If it isn't an object at this point
    // it is empty, but it can't be anything *but* empty
    // Is it empty?  Depends on your application.
    if (typeof obj !== "object") return true;

    // Otherwise, does it have any properties of its own?
    // Note that this doesn't handle
    // toString and valueOf enumeration bugs in IE < 9
    for (var key in obj) {
        if (hasOwnProperty.call(obj, key)) return false;
    }

    return true;
}
var listMenusItem;
function customMenu(node) {
    if (node.parent === '#') {
            document.getElementById(node.id).children[0].className = document.getElementById(node.id).children[0].className + " contextStyle";
            var rootMenusItem = {};
            if("${se.usercode}"=="admin" || isAdmin == "true" || isAdmin == true){
	            rootMenusItem["NewCabinet"] = {
	                "label": resources_NewCabinet,
	                "icon": "add-server.png",
	                "functionName": "NewCabinetClick",
	                "action": function (menu) {
	                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
	                }
	            };
	            rootMenusItem["ManagePermissions"] = {
	                "label": "${tr.ManagePermissions}",
	                "icon": "add-server.png",
	                "functionName": "ManagePermissions",
	                "action": function (menu) {
	                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
	                }
	            };
            }
         /*  rootMenusItem["AuditTrail"] = {
                "label": resources_AuditTrail,
                "icon": "TreeContextMenu-Audit-Trail.png",
                "functionName": "AuditTrailWeb_Click",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };*/
            rootMenusItem["Refresh"] = {
                "label": resources_Refresh,
                "icon": "Refresh.svg",
                "functionName": "RefreshTree_Click",
                "action": function (menu) {
                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                }
            };

            if (typeof (getCustomRootMenusItem) != "undefined") {
                getCustomRootMenusItem(rootMenusItem);
            }

            return rootMenusItem;
    }else {
        if (!node.original.hasuniquepermission) {
            removeContextStyle();
            document.getElementById(node.id).children[0].className = document.getElementById(node.id).children[0].className + " contextStyle";
            if (typeof (listMenusItem) == "undefined") {
                listMenusItem = {};
                for (var i = 0; i < listMenus.length; i++) {
                    if (listMenus[i].ResourceKey == "ExplorerViewer" && (isFirefox || isChrome)) {
                        continue;
                    }
                    else {
                        listMenusItem[listMenus[i].ActionName] = {
                            "label": (listMenus[i].ResourceKey == "Properties" ? window["resources_View" + listMenus[i].ResourceKey] : window["resources_" + listMenus[i].ResourceKey]),
                            //"label": window["resources_" + listMenus[i].ResourceKey],
                            "icon": listMenus[i].Icon,
                            "functionName": listMenus[i].JsAction.split("(")[0],
                            "action": function (menu) {
                                window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                            }
                        };
                    }
                }
            }
            return listMenusItem;
        }
        else {
            return {
                'type': 'POST',
                //'contentType': 'application/json; charset=utf-8',
                 'url' : j2eServerConnector,
                'data': { "id": node.id ,"s_cmd":"GetMenus", "parent":node.parent},
                "success": function (new_data) {
                    removeContextStyle();
                    document.getElementById(node.id).children[1].className = document.getElementById(node.id).children[1].className + " contextStyle";
                    
                    var menus = new_data.TREE;
                    //                    var menus = JSON.parse(new_data.d);
                    var items = {};
                    if("${se.usercode}"=="admin" || isAdmin == "true" || isAdmin == true){
                    	items["NewCabinet"] = {
        	                "label": resources_NewCabinet,
        	                "icon": "add-server.png",
        	                "functionName": "NewCabinetClick",
        	                "action": function (menu) {
        	                    window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
        	                }
        	            };
                    }
                    
                    
                    for (var k = 0; k < menus.length; k++) {
                        if (menus[k].CAPTION == "ExplorerViewer" && (isFirefox || isChrome)) {
                            continue;
                        }
                        else {
	                        items[k] = {
	                        	/*"label":menus[k].NAME,	*/
	                        	"label":menus[k].CAPTION,
	                        	"icon":  (isEmpty(menus[k].ICON)) ? "" : this.ICON,
	                        	/*"arrow":  (menus[k].CHILDREN != null) ? ">" : "",*/
	                            "functionName": (isEmpty(menus[k].JSBLOC)) ? "" : menus[k].JSBLOC.split("(")[0],
	                            "action": function (menu) {
	                                window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
	                            },
	                            "_disabled":function(menu){
	                            	if(menu.item.functionName.toLowerCase().indexOf('paste')!=-1)
	                            		{	
	                            			if(new_data.PASTEFOLDERDISABLED == "true" && new_data.PASTEITEMDISABLED == "true" )
	                            				return true;
	                            			else if( new_data.PASTEITEMDISABLED != "true" && new_data.NODEDEST005 == node.id )
	                            				return false;
	                            			else if( new_data.PASTEFOLDERDISABLED != "true"  )
	                            				return false;
	                            			else
	                            				{
	                            				return true;
	                            				}
	                            		}
	                            	else
	                            		{
	                            			return false;
	                            		}
	                            }	                            
	                        };
	                        
	                        //add the submenus to the tree context
	                        var submenu= {};
	                        if(menus[k].CHILDREN.length !=0 ){
	                        	var childMenus = menus[k].CHILDREN; 
	                        	
	                        	if(k != 0 && k != 1){
	                        		items[k]._class = "li-with-ul";
	                        	}
	                        	
	                        	if(menus[k].CHILDREN != null){
	                        		$(childMenus).each(function(index){
		                        		var item = {};
		                        		item["label"] = this.CAPTION; 
		                        		/*item["label"] = this.NAME;*/ 
		                        		item["icon"] = (isEmpty(this.ICON)) ? "" : this.ICON; 
		                        		item["functionName"] = (isEmpty(this.JSBLOC)) ? "" : this.JSBLOC.split("(")[0]; 
		                        		item["action"] = function (menu) {
			                                window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
			                            };
		                        		submenu["File"+index] = item;
		                        	});
	                        		items[k].submenu = submenu;
	                        	}
	                        	
	                        }
                        }
                    }
                    return items;
                },	
                "error":function(response){
        			
       			 alertMessage(resources_Warning, response.responseText, resources_Ok);
       		}
       		
       		
            };
    }
}
    }

/****** Mohamed + AJD****/
function OpenSearchForm() {
	//GetForm?CSRFId=7a612c726fb9dca531800cdd85f7fcb7ee3487ba222deeb8543ccba66dfa366e&Template=Search/expert.htm&DBName=dPortal&TableName=ESDMS_DEMO&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=
    var flag = false;
    var selectedNode = $('#jstree').jstree(true).get_selected(true);
    if(selectedNode.length > 0){
//      var liId = $("#topTabs li.active").attr("id");
//      var id = liId.replace("li_","");
      var frameId = "#ifr_"+selectedNode[0].id;
      var viewId = 1;
      if($(frameId).contents().find("#ViewsSelect").length == 1){
      	viewId = $(frameId).contents().find("#ViewsSelect").val();
      }else{
    	  viewId = selectedNode[0].original.defaultView;
      }
      $("#jstree .jstree-anchor.jstree-clicked").each(function (nb,obj,data) {
          flag = true;
          if (selectedNode[0].parent != "#") {
//              CreateTab("<span style='font-weight: bolder;'>" + obj.text + "</span> " + "${tr.warning}", "siteSearch", "apps/dms/templates/Search/Search.html&issearch=true&TableName=&issearch=true&UseFM=yes&folderId="+selectedNode[0].id+"&viewId="+selectedNode[0].original.defaultView, true, undefined,null,true,false,false);
              CreateTab("<span style='font-weight: bolder;'>" + obj.text + "</span> " + "${tr.AdvancedSearch}", "siteSearch", "apps/dms/templates/Search/Search.html&issearch=true&TableName=&issearch=true&UseFM=yes&folderId="+selectedNode[0].id+"&viewId="+viewId, true, undefined,null,true,false,false);
          }else{
              alertMessage("${tr.warning}", "${tr.PleaseSelectFolderToSearchIn}", "${tr.OK}");
          }
      });
      if(!flag){
      		alertMessage("${tr.warning}", "${tr.PleaseSelectFolderToSearchIn}", "${tr.OK}");
  		}
    }else{
    	alertMessage("${tr.warning}", "${tr.PleaseSelectFolderToSearchIn}", "${tr.OK}");
    }
    
    //hideLoading();
    $("#searchType").slideUp("medium");
}

function search() {
    var searchType = $("#searchType").val();
    switch (searchType) {
        case "1":
            OpenSearchForm();
            break;
        default:
            break;
    }
}

function openFolderSearchTab() {
    //CreateTab('Folder Search', 'FolderSearch', 'Search/FolderSearch.aspx?folderId=' + );

    var flag = false;
    var selectedNode = $('#jstree').jstree(true).get_selected(true);
    if (selectedNode.length > 0 && selectedNode[0].parent != "#") {
    	searchTree(selectedNode[0].id, $("#txtSearchFolder").val(), false, false);
    }else{
    	if ($("#txtSearchFolder").val() == "") {
            return false;
        }
        $(".jstree-anchor.jstree-clicked").each(function () {
            flag = true;
            if (selectedNode[0].parent != "#") {
                CreateTab("<span style='font-weight: bolder;'>" + $(this).text() + "</span> " + resources_FolderSearch, 'FolderSearch_' + this.id.split('_')[0].toString(), 'apps/dms/templates/Search/FolderSearch.html&issearch=true&UseFM=yes&folderId=' + this.id.split('_')[0].toString() + "&textSearch=" + encodeURI($("#txtSearchFolder").val()), undefined, $("#jstree").jstree(true).get_path(selectedNode[0], "/") + " " + resources_FolderSearch,true,true,false);
            } else {
                CreateTab("<span style='font-weight: bolder;'>DMS</span> " + resources_FolderSearch, 'FolderSearch_DMS', 'apps/dms/templates/Search/FolderSearch.html&issearch=true&UseFM=yes&folderId=00000000-0000-0000-0000-000000000000&isDMS=1' + "&textSearch=" + encodeURI($("#txtSearchFolder").val()), undefined, "DMS " + resources_FolderSearch,true,true,false);
            }
        });
        if (!flag) {
            CreateTab("<span style='font-weight: bolder;'>DMS</span> " + resources_FolderSearch, 'FolderSearch_DMS', 'apps/dms/templates/Search/FolderSearch.html&issearch=true&UseFM=yes&folderId=00000000-0000-0000-0000-000000000000&isDMS=' + "&textSearch=" + encodeURI($("#txtSearchFolder").val()), undefined, "DMS " + resources_FolderSearch,true,true,false);
        }
    }
}

function OpenUserMenu() {
	if ("${se.language1}" == "AR") {
		if (!isUserMenuShown) {
			$('#toggle').stop();
			$('#toggle').animate({
				left : '0px',
				opacity : '1'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#f4f4f4";
//			document.getElementById('userMenuButton').style.color = "black";

			isUserMenuShown = true;

		} else {
			$('#toggle').stop();
			$('#toggle').animate({
				left : '-300px',
				opacity : '0'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#731722";
//			document.getElementById('OpenUserMenu').style.removeProperty("background-color");
//			document.getElementById('userMenuButton').style.color = "white";

			isUserMenuShown = false;
		}
	} else {
		if (!isUserMenuShown) {
			$('#toggle').stop();
			$('#toggle').animate({
				right : '0px',
				opacity : '1'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#f4f4f4";
//			document.getElementById('userMenuButton').style.color = "black";

			isUserMenuShown = true;

		} else {
			$('#toggle').stop();
			$('#toggle').animate({
				right : '-300px',
				opacity : '0'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#731722";
//			document.getElementById('OpenUserMenu').style.removeProperty("background-color");
//			document.getElementById('userMenuButton').style.color = "white";

			isUserMenuShown = false;
		}
	}

	// $('#toggle').blindRightToggle('slow');

	// $( "#toggle" ).toggle( "slide" );
	/*
	 * if (!isUserMenuShown) { $("#userMenu").slideDown("medium");
	 * isUserMenuShown = true;
	 *  } else { $("#userMenu").slideUp("medium"); isUserMenuShown = false; }
	 */
}

function CloseUserMenu() {
	if ("${se.language1}" == "AR") {
		if (isUserMenuShown) {
			$('#toggle').animate({
				left : '-300px',
				opacity : '0'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#731722";
//			document.getElementById('userMenuButton').style.color = "white";

			isUserMenuShown = false;

		}
	} else {
		if (isUserMenuShown) {
			$('#toggle').animate({
				right : '-300px',
				opacity : '0'
			});
//			document.getElementById('OpenUserMenu').style.backgroundColor = "#731722";
//			document.getElementById('userMenuButton').style.color = "white";

			isUserMenuShown = false;

		}
	}
	/*
	 if (isUserMenuShown) {
		 $("#userMenu").slideUp("medium");
		    isUserMenuShown = false;
	 }*/
}

var isFavoritesListShown = false;
function OpenFavoritesList() {
	//event.stopPropagation();
    if (!isFavoritesListShown) {
    	$("#favoritesTreeContainer").stop()
        $("#favoritesTreeContainer").slideDown("medium");
        isFavoritesListShown = true;
    } else {
    	$("#favoritesTreeContainer").stop()
        $("#favoritesTreeContainer").slideUp("medium");
        isFavoritesListShown = false;
    }
}

function CloseFavoritesList() {
	if (isFavoritesListShown)
	{
		$("#favoritesTreeContainer").stop()
	    $("#favoritesTreeContainer").slideUp("medium");
	    isFavoritesListShown = false;
	}
	 //  $("#favoritesTreeContainer").fadeOut("medium");
}
function ChangeUserClick() {
   LogoutUserClick();
}

function LogoutUserClick() {
    window.open("logout?redirect=start","_self");
}

function AdministrationUserClick(){
	location.href = 'ShowPage?Template=frmMainClassic&UseFM=yes';
}

/****** current UserInfo ***********/
function onQuerySucceeded() {
    alertMessage(resources_Finish, user.get_title() + resources_AddedToGroup + visitorsGroup.get_title(), resources_Ok);
}

function onQueryFailed(sender, args) {
    alertMessage(resources_Warning, resources_RequestFailed + " " + args.get_message() + '\n' + args.get_stackTrace(), resources_Ok);
}

function HideLeftPanel() {

    if (toggleGrid) {
        if ("${se.language1}"=="AR"){
            $('.left-panel').hide('slide', { direction: 'right' }, 500);
        }
        else {
            $('.left-panel').hide('slide', { direction: 'left' }, 500);
        }
        //if ($("#ToolBarDiv").length) {
        //    ResizeDataTableDiv();
        //}
        $("#HideTreeIcon").attr("title", resources_ShowTreePanel)
        toggleGrid = false;
    }
    else {
        if ("${se.language1}"=="AR"){
            $('.left-panel').show('slide', { direction: 'right' }, 500);
        }
        else {
            $('.left-panel').show('slide', { direction: 'left' }, 500);
        }
        //if ($("#ToolBarDiv").length) {
        //    ResizeDataTableDiv();
        //}
        $("#HideTreeIcon").attr("title", resources_HideTreePanel)
        toggleGrid = true;
    }
}

function ResizeDataTableDiv() {
    toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
    //test
    toolbarHeight = "48";
    $("#DataTableDiv").css("height", "calc(100% - (" + toolbarHeight + "px))");
    var table = $('#DataTable').DataTable();
 /*   table.columns.adjust().draw();*/
    CheckGridScrollbar();
    CheckGridEmpty();
}

function CheckGridEmpty() {
    if ($('#DataTable tbody tr').length == 1 && $('#DataTable tbody tr td').hasClass("dataTables_empty")) {
        $("#ToggleFilter").click();
    }
}

function CheckGridScrollbar() {
    if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $("#DataTableDiv .dataTables_scrollBody").height()) {
        $("#DataTableDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
        if ("${se.language1}"=="AR"){
            $("#DataTableDiv .dataTables_scrollHead").css("margin-left", "15px");
        }
        else {
            $("#DataTableDiv .dataTables_scrollHead").css("margin-right", "15px");
        }
    }
    else {
        $("#DataTableDiv .dataTables_scrollHead").css("width", "100%");
        if ("${se.language1}"=="AR"){
            $("#DataTableDiv .dataTables_scrollHead").css("margin-left", "0px");
        }
        else {
            $("#DataTableDiv .dataTables_scrollHead").css("margin-right", "0px");
        }
    }
}

function CopyFolder_Click(node) {
	var url = j2eServerConnector;
	var data = {
		folderData : JSON.stringify(node),
		//folderParent : node.parent,
		"s_cmd" : "copyfolder"
	};
		CallWebMethod(url, data, function(retVal) {
		if (retVal.d == "1") {
			if (retVal.notCopy == undefined) {
				alertMessage("${tr.Finish}", "${tr.CopySucceded}","${tr.Ok}");
			} else {

				alertMessage("${tr.Warning}"," ${tr.PermissionError} ", "${tr.Ok}");
			}
		} else {
			alertMessage("${tr.Warning}", "${tr.CopyFailed}", "${tr.Ok}");
		}
	}, function(response) {
		alertMessage("${tr.Warning}", response.responseText, "${tr.Ok}");
	});
}

function CutFolder_Click(node) {
    var url = j2eServerConnector;
    var data = { 
    		folderData:JSON.stringify(node) ,
    		//folderParent:node.parent,
    		"s_cmd":"cutfolder" };
    CallWebMethod(url, data, function (retVal) {
    	if (retVal.d == "1") {
			if (retVal.notCut == undefined) {
				alertMessage("${tr.Finish}", "${tr.CutSucceded}","${tr.Ok}");
			} else {

				alertMessage("${tr.Warning}"," ${tr.PermissionError} ", "${tr.Ok}");
			}
		} else {
			alertMessage("${tr.Warning}", "${tr.CutFolderFailed}", "${tr.Ok}");
        }
    }, function (resource) {
        alertMessage(resources_Warning, resource.resorceText, resources_Ok);
    });	
}

function Paste_Click(node) {
    var url = "Clipboard/PasteAction.html&UseFM=yes&folderId=" + node.id + "&fromMain=1";
    OpenDialog('DialogIframe', 'DialogDiv', url, '450', '370', resources_PasteAction, false);
}

function ManagePermissions(node) {
	var url = "";
	if(node.parents[0]=="#"){
        url = "apps/dms/templates/Permissions/PermissionsList.html&DBName=DMS&TableName=V_DMS_NODE_PERMISSIONS&Count=yes&listId=" + "${sd.nodeDefault_Record_ContentTypeId}" +"&UseFM=yes";
	}else if (node.parents[1] == "#") {
        //url = "apps/dms/templates/Permissions/PermissionsList.html&listId=" + node.id +"&UseFM=yes";
        url = "apps/dms/templates/Permissions/PermissionsList.html&DBName=DMS&TableName=V_DMS_NODE_PERMISSIONS&Count=yes&listId=" + node.id +"&UseFM=yes";
    } else {
        // url = "apps/dms/templates/Permissions/PermissionsList.html&folderId=" + node.id +"&UseFM=yes";
        url = "apps/dms/templates/Permissions/PermissionsList.html&DBName=DMS&TableName=V_DMS_NODE_PERMISSIONS&Count=yes&folderId=" + node.id +"&UseFM=yes";
    
    }
    OpenDialog('DialogIframe', 'DialogDiv', url, '780', '600', "${tr.ManagePermissions}"+ " - " + node.text, false, function () {
        if (node.parents[1] == "#") {
            $("#jstree").jstree("refresh");
        } else {
            $("#jstree").jstree(true).refresh_node(node.parent);
        }
    },true);
}

function EmptyClipboard() {
    confirmMessage(resources_Confirm, resources_ClipboardConfirmation, resources_Yes, false, function () {
    	var url = j2eServerConnector;
        var data = {"s_cmd":"emptyClipboard"};
        CallWebMethod(url, data, function (retVal) {
            if (retVal.d == "1") {
                alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
            } else {
                alertMessage(resources_Warning, retVal.d, resources_Ok);
            }
        }, function (resource) {
            alertMessage(resources_Warning, resource.resouceText, resources_Ok);
        });
    });
}

function OpenRecycleBin() {
	CreateTab(resources_RecycleBin, 'recycleBin', 'apps/dms/templates/RecycleBin/RecycleBin.html&param1=DMS&param2=V_DMS_RECYCLEBIN_VIEW&Count=yes', true, resources_RecycleBin,undefined,true);
}


function OpenReportsPage() {
	CreateTab(resources_Report, 'reports', 'apps/dms/templates/Reports/Reports.html', true, "",undefined,true);
}

function OpenFavoriteFile(obj, event, id) {
    var data = { fileId: id ,"s_cmd":"openfavoritefile"};
    CallWebMethod(j2eServerConnector, data, function (retVal) {
        if (retVal.d == "1") {
        	window.open("AisManager?Action=ViewDoc&Location="+id, 'Download', '_BLANK');
        	
        } else {
            alertMessage(resources_Warning, resources_FileDoesntExist, resources_Ok);
        }
    }, function (fail) {
        alertMessage(resources_Warning, fail.Message, resources_Ok);
    });
}

function OpenFileInWindow(fileUrl, id) {
    var url = "Main.aspx/IsFileExist";
    var data = JSON.stringify({ fileId: id });
    CallWebMethod(url, data, function (retVal) {
        if (retVal.d == "1") {
            window.open(fileUrl);
        } else {
            alertMessage(resources_Warning, resources_FileDoesntExist, resources_Ok);
        }
    }, function (fail) {
        alertMessage(resources_Warning, fail.Message, resources_Ok);
    });
}

function OpenExplorerViewer_Cabinet(node) {
    OpenExplorerViewer_Folder(node);
}

function OpenExplorerViewer_Folder(node) {
    var url = "Main.aspx/GetDocumentTemplate";
    var data = JSON.stringify({ folderId: node.id });
    CallWebMethod(url, data, function (retVal) {
        var result = JSON.parse(retVal.d);
        NavigateHttpFolder(result[1], '_blank');
    }, function (fail) {
        alertMessage(resources_Warning, fail.Message, resources_Ok);
    });
}

function LoadLanguages() {
    var langArray = JSON.parse(top.languages);
    if(!langArray)
		return;
//    for (var int = 0; int < langArray.length; int++) {
//    	if(int == langArray.length-1){
//    		if("${se.language1}"=="AR")
//    			$("#langsItems").append("<li style=\"width:100%; direction:ltr; \" onclick=\"" + langArray[int].action + "\">" + langArray[int].label + "</li>");
//    		else
//    			$("#langsItems").append("<li style=\"width:100%;\"  onclick=\"" + langArray[int].action + "\">" + langArray[int].label + "</li>");
//    	}
//    	else
//		{
//    		if("${se.language1}"=="AR")
//    			$("#langsItems").append("<li style=\"width:100%;  direction:ltr;  border-bottom: #a6a6a6;border-width:1px;border-bottom-style: solid;\" onclick=\"" + langArray[int].action + "\">" + langArray[int].label + "</li>");
//    		else
//    			$("#langsItems").append("<li style=\"width:100%; border-bottom: #a6a6a6;border-width:1px;border-bottom-style: solid;\" onclick=\"" + langArray[int].action + "\">" + langArray[int].label + "</li>");
//		}
    	var menus ="";
    	var singleMenu = "";
    	for (var int = 0; int < langArray.length; int++) {
     		if("${se.language1}"=="AR")
     			menus ='<div class="" onclick="'+langArray[int].action+'"><a class="">'+langArray[int].label+'</a></div>';
     		else
     			menus ='<div class="" onclick="'+langArray[int].action+'"><a class="">'+langArray[int].label+'</a></div>';
    		$("#mMenus").prepend(menus);
		}
//   }
}

function LoadMenuLanguages() {
	$("#langs").stop();
    $("#langs").slideDown("Medium");
}

function closeMenuLanguages() {
	$("#langs").stop();
    $("#langs").slideUp("Medium");
}

function ChangeLanguage(lang, user) {
    var url = "DMSC?s_cmd=changeLanguage&UserLanguage="+lang;
    var data = { language: lang, loginName: user };
    CallWebMethod("CoreMng?Category=User&Action=SetLanguage&UserCode="+user+"&UserLanguage="+lang, data, function () {}, function () {});
    CallWebMethod(url, data, function (retVal) {
//    	location.reload();
    	location.href=location.href + "?dmsapp=true";
        if (lang == "AR") {
            window.location.href =  window.location.href+"?Rtl=true";//siteUrl + "/_layouts/15/DMS2013/Main.aspx?Rtl=true";
        }
        else {
            window.location.href = window.location.href;//siteUrl + "/_layouts/15/DMS2013/Main.aspx?Rtl=false";
        }
    	location.reload();
        location.href=location.href + "?dmsapp=true";
    }, function (response) {
        alertMessage(resources_Warning, response.responseText, resources_Ok);
    });
}

function ManageContentTypes(node) {
    var width = $(window).width();
    var height = $(window).height();
    var url = "ContentTypes/ContentTypeManagement.html&folderId=" + node.id+"&UseFM=yes";
    
   if(node.original.type == 'R' )
	{
	   url += "&type=R";
	}   
	if(node.original.type == 'D' )
	{
		url += "&type=D";
	}
    if (node.parents.length == 2) {
        url += "&fromList=1";
    }
    OpenDialog('DialogIframe', 'DialogDiv', url, '770', '450', resources_ManageContentTypes+ " - " + node.text, false);
}

function OpenFilingPlan(node) {
       //var url = "apps/dms/templates/FilingPlan/FilingPlan.html?NODEID=" + node.id+"&UseFM=yes";
	   var url = "HDSUtilities?HDSDBName=DMS&HDSService=HDSRules&Command=ListObjRule&Template=/apps/hds/prf/templates/IndexRules.htm&ServiceName=HDS&UseFM=yes&ShowPage=dummy";
       OpenDialog('DialogIframe', 'DialogDiv', url, '850', '500', "${tr.FilingPlan}",false,function(){},false);
}

function ManageMenuPermission() {
    CreateTab(resources_ManagePermissions, 'manageMenuPermission', 'apps/dms/templates/Permissions/ManageMenuPermission.html&UseFM=yes', undefined, resources_ManagePermissions,null,function(){},true);
}

function SavedQueries_Click() {
	CreateTab(resources_SavedQueries, 'MyQueries', 'apps/dms/templates/Search/DisplayQueries.html&UseFM=yes', true, resources_SavedQueries,null,true);
}
function RecentFilesClicked() {
    DisplayRecentFiles();
}

function InboxRoute_Click() {
    CreateTab(resources_InboxRoute, 'InboxRoutes', 'apps/dms/templates/Route/ManageRoutes.html&UseFM=yes&param1=DMS&param2=V_DMSROUTE&inbox=1&routeChoice=All', true, resources_InboxRoute,null,true);
}

function OutboxRoute_Click() {
    CreateTab(resources_OutboxRoute, 'OutboxRoutes', 'apps/dms/templates/Route/ManageRoutes.html&UseFM=yes&param1=DMS&param2=V_DMSROUTE&inbox=0&routeChoice=All', true, resources_OutboxRoute,null,true);
}

function EmptyClipboard_Click() {
    EmptyClipboard();
}

function RecycleBin_Click() {
    OpenRecycleBin();
}

function Reports_Click() {
	OpenReportsPage ()
}

function RefreshTree_Click() {
    $('#jstree').jstree("refresh");
}
function RefreshFavTree_Click() {
    $('#jstreeFavorites').jstree("refresh");
}
function SetFrameWidth(obj) {
    if ($(".left-panel").attr("locked") == "1") {
        $(".left-panel").attr("locked", "");
        if ("${se.language1}"=="AR"){
            $(".PinDiv").css("transform", "rotate(-90deg)");
            $(".PinDiv").css("-webkit-transform", "rotate(-90deg)");
            $(".PinDiv").css("-moz-transform", "rotate(-90deg)");
            $(".PinDiv").css("-o-transform", "rotate(-90deg)");
            $(".PinDiv").css("-ms-transform", "rotate(-90deg)");

            $(".left-panel").resizable({
                handles: 'w',
                start: function (e, ui) {
                    $("#InvisibleBlock").show();
                },
                stop: function (e, ui) {
                    $("#InvisibleBlock").hide();
                }
            });
        }
        else {
            $(".PinDiv").css("transform", "rotate(90deg)");
            $(".PinDiv").css("-webkit-transform", "rotate(90deg)");
            $(".PinDiv").css("-moz-transform", "rotate(90deg)");
            $(".PinDiv").css("-o-transform", "rotate(90deg)");
            $(".PinDiv").css("-ms-transform", "rotate(90deg)");
            $(".left-panel").resizable({
                handles: 'e',
                start: function (e, ui) {
                    $("#InvisibleBlock").show();
                },
                stop: function (e, ui) {
                    $("#InvisibleBlock").hide();
                }
            });
        }
    } else {
        var data = { frameWidth: $(".left-panel").width().toString() };
        CallWebMethod("DMSC?s_cmd=savepin", data, function () {
            $(".PinDiv").css("transform", "");
            $(".PinDiv").css("-webkit-transform", "");
            $(".PinDiv").css("-moz-transform", "");
            $(".PinDiv").css("-o-transform", "");
            $(".PinDiv").css("-ms-transform", "");
            $(".left-panel").attr("locked", "1");
            $(".left-panel").resizable('destroy');
      },function(response){
			
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
      );
    }
}

function OpenFolder(rowItem)
{	
	if(rowItem){
	var folderId;
	var data = {
		itemId: rowItem,
		"s_cmd": "GetFolderHeirarchyById"
	};
	var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
	window.parent.$("#jstree").jstree("open_node", rootNode);
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		window.parent.$('#jstree').jstree("deselect_all");
		folderStructure = retVal.d;
		var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
		folderStructure.splice(folderStructure.length - 1, 1);
		var currentNode = node;
		while (folderStructure.length > 0 && node && node.state.loaded)
		{
			node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
			if (node)
			{
				folderStructure.splice(folderStructure.length - 1, 1);
				currentNode = node;
			}
		}
		sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
		if (folderStructure.length == 0)
		{
			window.parent.$('#jstree').jstree("select_node", node);
		}
		// findPosition(window.parent.document.getElementById(currentNode.id))[1]
		// - window.parent.$("#jstree")[0].offsetHeight / 2);
		// if (!currentNode.state.opened) {
		window.parent.$("#jstree").jstree("open_node", currentNode);
		if (typeof (window.screen.width) == 'number')
		{
			if ((window.screen.width) < 767)
			{
				treeOpen = false;
				ToggleTreePanel();
			}
		}
		// }
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
	});
}
}

function closePreviewTab()
{
	if(	document.getElementById("ifr_recentfiles"))
	{
		document.getElementById("ifr_recentfiles").contentWindow.closePreviewTab();
	}
	else
	{
		$("#div_TabsIframes").css("width", "100%");	
		$("#PreviewDiv").css("display", "none");	
	}
}

function ManagePermissionPrivileges() {
    // CreateTab(resources_RecentFiles, 'RecentFiles1', 
    //     "apps/dms/templates/Privilege/baseGrid.htm&viewId=&customView=true&isDraggable=true&SpecificName=yes&CSRFId="
    //     +getQuerystring("CSRFId")+"&DBName=DMS&folderId=306&TableName=DOCUMENT_TYPES_PRIVILEGES&hasSelectAll=true&extraColumnsLeft=icons,"
    //     +"preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&isrecent=false", 
    //     undefined, resources_RecentFiles,null,true,false);
    CreateTab("${tr.ManagePermissionPermission}", 'managePermissionPrivileges',
       'apps/dms/templates/Privilege/DocumentTypePrivilageList.html&DBName=DMS&TableName=V_DOCUMENT_TYPES_PRIVILEGES&Count=yes', true, 'managePermissionPrivileges',undefined,true);
    // CreateTab("Permission Privileges", 'managePermissionPrivileges',
       // 'apps/dms/templates/Permissions/PermissionsList.html&DBName=DMS&TableName=V_DMS_NODE_PERMISSIONS&Count=yes&listId=94', true, 'managePermissionPrivileges',undefined,true);
    // CreateTab("Permission Privileges", 'managePermissionPrivileges',
        // "apps/dms/templates/BaseGrid/baseGrid.htm&viewId=&customView=true&isDraggable=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&DBName=DMS&TableName=V_DOCUMENT_TYPES_PRIVILEGES&hasSelectAll=true&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes", 
              // undefined, "Permission Privileges",null,true,false);
    //CreateTab("Permission Privileges", 'managePermissionPrivileges', 'apps/dms/templates/Privilege/DocumentTypePrivilageList.html&UseFM=yes', undefined, resources_ManagePermissions,null,function(){},true);
}

function OpenReportForm() {
	CreateTab("<span style='font-weight: bolder;'>" + "${tr.ReportGenerator}" + "</span> " , "siteSearch", "apps/dms/templates/Reports/Reports.html&UseFM=yes", true, undefined,null,true,false,false);
}

function UserChangePass(){
	CreateTab("<span style='font-weight: bolder;'>" + "${tr.ChangePassword}" + "</span> " , "siteSearch", "apps/dms/templates/passwordChange/changePassword.htm&UseFM=yes", true, undefined,null,true,false,false);
}

function ChooseDIDept(){
	CreateTab("<span style='font-weight: bolder;'>" + "${tr.ChooseDIDept}" + "</span> " , "siteSearch", "apps/dms/templates/changeDIDept.htm&UseFM=yes", true, undefined,null,true,false,false);
}
function AddMainCategory(){
	var url = "ShowPage?UseFM=yes&Template=Records/frmInsert&DBName=DMS&TableName=DOCUMENT_CATEGORIES_NUMBERS" 
		+ "&ContextParams=R.ProfileURI%3D%3BR.ProfileContext%3DPRF%3BR.MassiveInsert%3DEnable";
	OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', "${tr.AddStreet}",false,function(){},false);
}

function AddCategoryValues(){
	var url = "ShowPage?UseFM=yes&Template=Records/frmInsert&DBName=DMS&TableName=DOCUMENT_CATEGORIES" 
		+ "&ContextParams=R.ProfileURI%3D%3BR.ProfileContext%3DPRF%3BR.MassiveInsert%3DEnable";
	OpenDialog('DialogIframe', 'DialogDiv', url, '850', '550', "${tr.AddProjectSubType}",false,function(){},false);
}

function DownloadUserGuid(){
    var filewithPath="${sd.ContextName}"+"/userguid/TAKAMOL_DMS_UserGuide V1.0.pdf";
    window.open(filewithPath);   
}