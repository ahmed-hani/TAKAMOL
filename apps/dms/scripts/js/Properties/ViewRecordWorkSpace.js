var menusObj = null;
var attachmentTypesCount = 0;
$(document).ready(function ()
{
	GetMenus();
	loadAttachmentToolbarMenu();
	try
	{
		window.parent.parent.$("#DialogIframe").show();		
	}
	catch(e){}
	
	LoadViewProperties();
	
	var frmthumbnailsFrame;

	if (getQuerystring("fileRef") == "" || getQuerystring("fileRef") == null  ) 
		frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
	else
		{
//		frmthumbnailsFrame = "GetDMSRecords?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + getQuerystring("fileRef")+"&ItemGuidHiddenField="+getQuerystring("hdsListRecord")+"&fromDMS=true"+"&DmsHdsDkey="+getQuerystring("hdsListRecord");
		frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=ais/frmAis.htm&Scale_=FULLWIDTH&Location=" + getQuerystring("fileRef");
		}
	
	$("#viewerFrame").attr('src', frmthumbnailsFrame);
	$("#viewerDiv").css("height", "100%");
	LoadTree();
//	checkType();
});

function checkAttachmentNamesAndTypes(){
	var htmlCategory;
	var contact = '';
    $.ajax({
        url: 'DMSC?s_cmd=getattachmentnamesandtypes&nodeId='+ getQuerystring("NODEID", "") +'&itemIds=' + getQuerystring("hdsListRecord", ""),
        async: true
    }).then(function (result) {
    	attachmentTypesCount = result.atachmentTypes.length;
    }); 
}

function LoadTree() {
	$('#jstreeChoose').jstree(
			{
				'core' : {
					'data' : {
						"url" : function(node) {
							var url = "DMSC";
							return url;
						},
						"type" : "POST",
						"dataType" : "JSON",
						"data" : function(node) {
							var getId ;
							
							
							if(node.id == "#")
								getId = getQuerystring("hdsListRecord", "");
							else
								getId = node.id
							
							return {
								"s_cmd" : "linksTree",
								"hdsListRecord" :getId,
								"nodeParent" : node.parent,
								"nodeType" : 1
							};
						},
						"success" : function(new_data) {
							return new_data;
						},
						"error" : function(response) {
							alertMessage(resources_Warning, response.responseText, resources_Ok);
						}
					}
				},

				plugins : ["contextmenu", "wholerow"],
		        "contextmenu": {
		            "items": GetFavoriteTreeContextMenu,
		            "select_node": false
		        },
			}).on('select_node.jstree', function(e, data) {
		if (data.node.original.type == "D" ) 
		{	
//			var frmthumbnailsFrame = "GetDMSRecords?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + data.node.original.attchUri+"&ItemGuidHiddenField="+data.node.id+"&fromDMS=true"+"&DmsHdsDkey="+data.node.id+"&fromDMS=true";
//			frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=ais/frmAis.htm&Scale_=FULLWIDTH&Location=" + data.node.original.attchUri;
			var nodeId = data.node.original.propertiesData.NODEID;
//			frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+data.node.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'"
//			frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+data.node.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'"
			frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+data.node.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read"
			 + "&nodeId=" + nodeId;
			
			$("#viewerFrame").attr('src', frmthumbnailsFrame);
			$("#viewerDiv").css("height", "100%");
			
			$("#jstreeChoose").css("width", "100%");
		 	$("#ocrDataFrame").hide();
		}
				
	}).on('loaded.jstree', function(node) {
		//modified by ARA on 30/07/2018
		//in the record workspace, the first attachment should be displayed by default 
//		$('#jstreeChoose').jstree('select_node', 'ul.jstree-children > li:nth-child(1) > ul.jstree-children > li:nth-child(1)');
		$('#jstreeChoose ul.jstree-children > li:nth-child(1) > ul.jstree-children > li:nth-child(1) a').click();
	});
}
function ReloadTree(){
    $('#jstreeChoose').jstree("refresh");
}

function GetFavoriteTreeContextMenuOld(node) {
        var rootMenusItem = {};
        if(node.original.type == "D")
        {
            rootMenusItem["Download"] = {
                "label":  "${tr.Download}",
                "icon": "Refresh.svg",
                "functionName": "RefreshFavoriteFolder",
                "action": function (menu) {
                	var selectItems = $('#jstreeChoose').jstree(true).get_selected();
                	var selectedNode = $('#jstreeChoose').jstree(true).get_node(menu.reference);
                	var data ={
                		"s_cmd":"downloaddocuments",
                		"selectItems":JSON.stringify(selectItems)            		
                	}
                	
                	if(selectItems.length >0)
                		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&docsDBNAME="+ selectedNode.original.propertiesData.DocsDBName+"&selectItems="+JSON.stringify(selectItems);
                	else{
                		selectItems =[];
                		selectItems.push( $('#jstreeChoose').jstree(true)	.get_node(menu.reference).id);
                		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&selectItems="+JSON.stringify(selectItems);
                	}
                }
            };
        	
            rootMenusItem["openFullMode"] = {
                "label":  "${tr.openFullMode}",
                "icon": "Refresh.svg",
                "functionName": "openFullMode",
                "action": function (menu) {
                	//var selectItems = $('#jstreeChoose').jstree(true).get_selected()
                	var selectedNode = $('#jstreeChoose').jstree(true)	.get_node(menu.reference);
                	
            		if (selectedNode.original.type == "D" ) 
            		{	
            			var nodeId = selectedNode.original.propertiesData.NODEID;
            			//var frmthumbnailsFrame = "GetDMSRecords?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + selectedNode.original.attchUri+"&ItemGuidHiddenField="+selectedNode.id+"&fromDMS=true"+"&DmsHdsDkey="+selectedNode.id+"&fromDMS=true";
//            			var frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'"
            			var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read"
            			+ "&nodeId=" + nodeId;
            			window.open(frmthumbnailsFrame,'_blank','left=0,top=0,width=1000px,height=500px,toolbar=no,menubar=yes,status=yes,resizable=yes');
            		}
                    
                }
            };   
            rootMenusItem["downloadOriginal"] = {
                "label":  "${tr.downloadOriginal}",
                "icon": "Refresh.svg",
                "functionName": "downloadOriginal",
                "action": function (menu) {
                	var selectedNode = $('#jstreeChoose').jstree(true)	.get_node(menu.reference);
            		if (selectedNode.original.type == "D" ) 
            		{	debugger;
            		    var url="AisManager?Action=ViewDoc&VisuMode=Save&Location=" + selectedNode.original.attchUri + '&TableName=' + selectedNode.original.propertiesData.TableName +'&DBName=' + selectedNode.original.propertiesData.DBName;
            		    window.open(url,'frmDoc')
            		}
                }
            };   
            rootMenusItem["UploadNewVersion"] = {
                "label":  "${tr.UploadNewVersion}",
                "icon": "Refresh.svg",
                "functionName": "UploadNewVersion",
                "action": function (menu) {
                	var selectedNode = $('#jstreeChoose').jstree(true)	.get_node(menu.reference);
            		if (selectedNode.original.type == "D" ) 
            		{	
            			UploadSingleFileOnRecordMenu(selectedNode.original.attchUri);
            		}
                }
            };
            if("${sd.OCR_URL}" != ""){
	            rootMenusItem["OCR"] = {
	                "label":  "${tr.OCR}",
	                "icon": "Refresh.svg",
	                "functionName": "RefreshFavoriteFolder",
	                "action": function (menu) {
	                 	var selectItems = $('#jstreeChoose').jstree(true).get_selected();
	                	var selectedNode = $('#jstreeChoose').jstree(true).get_node(menu.reference);
	 
	                    	
	                    	if(selectItems.length >0){
		    				var ocrl = "GetRecords?UseFM=yes&Template=Templates/DMS/ocrData.htm&attid="+node.original.id;
		
		    				$("#ocrDataFrame").attr('src', ocrl);
		    				$("#jstreeChoose").css("width", "30%");
		    			 	$("#ocrDataFrame").show();
		    			 	$("#ocr").show();
	                	}
	                }
	            };
	        }
            rootMenusItem["FileVersionHistory"] = {
                    "label":  "${tr.FileVersionHistory}",
                    "icon": "Refresh.svg",
                    "functionName": "UploadNewVersion",
                    "action": function (menu) {
                		var selectedNode = $('#jstreeChoose').jstree(true)	.get_node(menu.reference);
                		var url = "apps/dms/templates/FileHistory.html&type=1&UseFM=yes&DocumentId=" + selectedNode.original.attchUri+"&readOnly=false";
                		OpenDialog('DialogIframe','DialogDiv', url, '1000','400', resources_FileHistory, false,function () {$("#jstreeChoose").jstree("refresh");/*window.location.href = window.location.href;*/});
                    }
                }; 
            if(node.original.propertiesData.CreatedBy == "${se.usercode}")
            {
                rootMenusItem["RenameLink"] = {
                        "label":  "${tr.RenameLink}",
                        "icon": "Refresh.svg",
                        "functionName": "",
                        "action": function (menu) {
                        	
	                        messagePrompt("${tr.RenameLink}", "", resources_FileName, function (inputValue) {
	                            if (inputValue === false) {
	                                HideMask();
	                            } else if(inputValue === "" || inputValue.trim() ==="") {
	                            	Alert(resources_RenameFileFirst);
	                            }
	                            else {
		                        	var data ={
		                        		"s_cmd":"renamelink",
		                        		"docsDBNAME":$('#jstreeChoose').jstree(true)	.get_node(menu.reference).original.propertiesData.DocsDBName,
		                        		"docskey":$('#jstreeChoose').jstree(true)	.get_node(menu.reference).id,
		                        		"attachmentName":inputValue,
		                        		"hdsListRecord":getQuerystring("hdsListRecord", ""),
		                        	};
		                        	CallWebMethod(
		                        			"DMSC",
		                        			data,
		                        			function(retVal) {
		                        				$("#jstreeChoose").jstree("refresh");
		                        				frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
		                        				$("#viewerFrame").attr('src', frmthumbnailsFrame);
		                        				alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
		                        			}, function(fail) {
		                        				$("#jstreeChoose").jstree("refresh");
		                        				alertMessage(resources_Warning, response.responseText, resources_Ok);
		                        			});            	            	
	                            }
	                        });
                        }
                    };
                
                rootMenusItem["UpdateAttachName"] = {
                        "label":  "${tr.AttachmentType}",
                        "icon": "Refresh.svg",
                        "functionName": "",
                        "action": function (menu) {
                    	 selectPromptCustom("${tr.ChooseFileType}", "", function (inputValue) {
	                            if (inputValue === false) {
	                                HideMask();
	                            } 
	                            else {
		                        	var data ={
		                        		"s_cmd":"updateattachmenttype",
		                        		"docsDBNAME":$('#jstreeChoose').jstree(true).get_node(menu.reference).original.propertiesData.DocsDBName,
		                        		"docskey":$('#jstreeChoose').jstree(true).get_node(menu.reference).id,
		                        		"attachmentType":inputValue,
		                        		"hdsListRecord":getQuerystring("hdsListRecord", ""),
		                        	};
		                        	CallWebMethod(
                        			"DMSC",
                        			data,
                        			function(retVal) {
                        				$("#jstreeChoose").jstree("refresh");
                        				frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
                        				$("#viewerFrame").attr('src', frmthumbnailsFrame);
                        				alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
                        			}, function(fail) {
                        				$("#jstreeChoose").jstree("refresh");
                        				alertMessage(resources_Warning, response.responseText, resources_Ok);
                        			});
	                            }
	                            setTimeout(function(){ $("#jstreeChoose").jstree("open_all"); }, 200);
	                        });
                        }
                    };
                
            	rootMenusItem["DeleteLink"] = {
	                    "label":  "${tr.DeleteLink}",
	                    "icon": "Refresh.svg",
	                    "functionName": "",
	                    "action": function (menu) {
	                    	var data ={
	                    		"s_cmd":"deletelink",
	                    		"docsDBNAME":$('#jstreeChoose').jstree(true)	.get_node(menu.reference).original.propertiesData.DocsDBName,
	                    		"docskey":$('#jstreeChoose').jstree(true)	.get_node(menu.reference).id,
	                    	};
	                    	CallWebMethod(
	                    			"DMSC",
	                    			data,
	                    			function(retVal) {
	                    				$("#jstreeChoose").jstree("refresh");
	                    				frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
	                    				$("#viewerFrame").attr('src', frmthumbnailsFrame);
	                    				alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
	                    			}, function(fail) {
	                    				$("#jstreeChoose").jstree("refresh");
	                    				alertMessage(resources_Warning, response.responseText, resources_Ok);
	                    			});            	            	
	                    }
	                };   
            	
            	rootMenusItem["EditInViewer"] = {
            			"label":  "${tr.EditInViewer}",
            			"icon": "Refresh.svg",
            			"functionName": "",
            			"action": function (menu) {
            				var selectedNode = $('#jstreeChoose').jstree(true)	.get_node(menu.reference);
                			var nodeId = selectedNode.original.propertiesData.NODEID;
//                			var frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Created'"
                			var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&viewMode=false&documentMode=Created"
                			+ "&nodeId=" + nodeId;
                			$("#viewerFrame").attr('src', frmthumbnailsFrame);
                			$("#viewerDiv").css("height", "100%");
            			}
            	};   
            }	
        }
        return rootMenusItem;
}
function GetFavoriteTreeContextMenu(node) {
	/*return {
		'type': 'POST',
        //'contentType': 'application/json; charset=utf-8',
        'url' : j2eServerConnector,
        'data': {"s_cmd":"GetMenus", "folderId":getQuerystring("NODEID")},
        "success": function (new_data) {
//            removeContextStyle();
//            document.getElementById(node.id).children[1].className = document.getElementById(node.id).children[1].className + " contextStyle";
            var menus = new_data.WORKSPACE_ATTACHMENT;
            var items = {};
            for (var k = 0; k < menus.length; k++) {
                if (menus[k].CAPTION == "ExplorerViewer" && (isFirefox || isChrome)) {
                    continue;
                }else {
                	if(menus[k].CAPTION == "OCR" && "${sd.OCR_URL}" == ""){
                		continue;
                	}
                	if(menus[k].CAPTION == "RenameLink" && node.original.propertiesData.CreatedBy != "${se.usercode}"){
                		continue;
                	}
                    items[k] = {
                    	"label":menus[k].CAPTION,
                    	"icon":  (isEmpty(menus[k].ICON)) ? "" : this.ICON,
                        "functionName": (isEmpty(menus[k].JSBLOC)) ? "" : menus[k].JSBLOC.split("(")[0],
                        "action": function (menu) {
                            window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                        },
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
	}*/
		var menus = menusObj.WORKSPACE_ATTACHMENT;
        var items = {};
        for (var k = 0; k < menus.length; k++) {
            if (menus[k].CAPTION == "ExplorerViewer" && (isFirefox || isChrome)) {
                continue;
            }else {
            	if(menus[k].CAPTION == "OCR" && "${sd.OCR_URL}" == ""){
            		continue;
            	}
            	if(menus[k].CAPTION == "RenameLink" && node.original.propertiesData.CreatedBy != "${se.usercode}"){
            		continue;
            	}
            	if(menus[k].NAME == "ES-DMS-W-UpdateAttachName" && attachmentTypesCount == 0){
            		continue;
            	}
                items[k] = {
                	"label":menus[k].CAPTION,
                	"icon":  (isEmpty(menus[k].ICON)) ? "" : this.ICON,
                    "functionName": (isEmpty(menus[k].JSBLOC)) ? "" : menus[k].JSBLOC.split("(")[0],
                    "action": function (menu) {
                        window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
                    },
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
}
function removeContextStyle() {
    $("#jstreeChoose .contextStyle").each(function () {
        $(this).removeClass("contextStyle");
    });
}
function isEmpty(obj) {
    if (obj == null) return true;
    if (obj.length > 0)    return false;
    if (obj.length === 0)  return true;
    if (typeof obj !== "object") return true;
    for (var key in obj) {
        if (hasOwnProperty.call(obj, key)) return false;
    }
    return true;
}
function EditPropertiesWorkspace(){
	
	var url = "GetDMSRecords?UseFM=yes&Template=apps/dms/templates/Properties/NewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
    	+getQuerystring("choosenContent", "")
    	+"&DocumentTitleLabel="+getQuerystring("DocumentTitleLabel", "")
    	+"&icon="+getQuerystring("icon", "")
    	+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
    	+"&CreatedBy="+getQuerystring("CreatedBy", "")
    	+"&CreatedOn="+getQuerystring("CreatedOn", "")
    	+"&LastModifiedBy="+getQuerystring("LastModifiedBy", "")
    	+"&LastModifiedOn="+getQuerystring("LastModifiedOn", "")
    	+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")
    	+"&NODEID="+getQuerystring("NODEID", "")
    	+"&Code="+getQuerystring("Code", "")
    	+"&hdsListRecord="+getQuerystring("hdsListRecord", "")+"&dblClick=true&LockedDoc=true&fromWorkspace=true";
	$("#metadataFrame").attr('src', url);
}

function addAuditWorkspace(){
	var url = "apps/dms/templates/AuditTrail/AddHDSAudit.html&UseFM=yes&NODEID="+getQuerystring("NODEID", "")
		+"&hdsListRecord=" +getQuerystring("hdsListRecord", "")+"&tableName=" + getQuerystring("TableName", "");
	OpenDialog('DialogIframe', 'DialogDiv', url, '600', '600', '${tr.AddAudit}', true,function(){/* close handler*/},true);
}

function ViewRecordProperties(TableName,choosenContent,DocumentTitleLabel,icon,DocumentInfosLabel,CreatedBy,CreatedOn,CheckedOutLabel,NODEID,Code,hdsListRecords)
{	
	var url = "apps/dms/templates/Properties/NewViewItemProperties.html&DBName=DMS&TableName="+TableName
	+"&choosenContent="+choosenContent
	+"&DocumentTitleLabel="+DocumentTitleLabel
	+"&icon="+icon
	+"&DocumentInfosLabel="+DocumentInfosLabel
	+"&CreatedBy="+CreatedBy
	+"&CreatedOn="+CreatedOn
	+"&CheckedOutLabel="+CheckedOutLabel
	+"&NODEID="	+ NODEID
	+"&Code="+Code
	+"&hdsListRecord="+hdsListRecords+"&HideToolBar=true"
	+"&ContextParams="+getQuerystring("ContextParams", "")
	+"&HideToolBar=true";
	
	OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '500', '${tr.ViewProperties}', false,function(){/* close handler*/},true);
}

function LoadViewProperties()
{	
	var isEditable = 'false';
	if(getQuerystring("showUpload", "") == "true" || getQuerystring("showScan", "") == "true")
	{
		isEditable = 'true';
	}	
	
	var url = "ShowPage?UseFM=yes&Template=apps/dms/templates/Properties/NewViewItemProperties.html&DBName=DMS&TableName=" 
		+getQuerystring("TableName", "")
		+"&choosenContent="+getQuerystring("choosenContent", "")
		+"&DocumentTitleLabel=Record Label"
		+"&icon=link"
		+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
		+"&CreatedBy="+getQuerystring("CreatedBy", "")
		+"&CreatedOn="+getQuerystring("CreatedOn", "")
		+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")+"&NODEID="
		+getQuerystring("NODEID", "")+"&Code="
		+getQuerystring("Code", "")+"&hdsListRecord="
		+getQuerystring("hdsListRecord", "")+"&HideToolBar=true"
		+"&ContextParams="+getQuerystring("ContextParams", "")+"&isEditable="+isEditable;
	
	$("#metadataFrame").attr('src', url);
	$("#metadataFrame").show();		
	$("#jstreeChoose").hide();
	$("#GeneralInfoDiv").hide();		
	
	$("#li_Properties").addClass("active");
	$("#li_Attachs").removeClass("active");
	$("#li_Links").removeClass("active");
}

function ViewAttachs()
{
	$("#metadataFrame").hide();
	$("#jstreeChoose").show();
	$("#GeneralInfoDiv").show();		
	
	$("#li_Properties").removeClass("active");
	$("#li_Attachs").addClass("active");
	$("#li_Links").removeClass("active");
}

function ViewOCR()
{
	$("#metadataFrame").hide();
	$("#jstreeChoose").show();
	$("#GeneralInfoDiv").show();		
	
	$("#li_Properties").removeClass("active");
	$("#li_Attachs").addClass("active");
	$("#li_Links").removeClass("active");
}

function EditProperties(){
		var url = "apps/dms/templates/Properties/NewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
	    	+getQuerystring("choosenContent", "")
	    	+"&DocumentTitleLabel="+getQuerystring("DocumentTitleLabel", "")
	    	+"&icon="+getQuerystring("icon", "")
	    	+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
	    	+"&CreatedBy="+getQuerystring("CreatedByLabel", "")
	    	+"&CreatedOn="
	    	+"&LastModifiedBy="
	    	+"&LastModifiedOn="
	    	+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")
	    	+"&NODEID="+getQuerystring("NODEID", "")
	    	+"&Code="+getQuerystring("Code", "")
	    	+"&hdsListRecord="+getQuerystring("hdsListRecord", "")+"&LockedDoc=true";
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.EditProperties}', false,function(){/* close handler*/},true);
}

function viewMerged() {
	var selectItems = $('#jstreeChoose').jstree(true).get_selected()
	var data ={
		"s_cmd":"viewmerged",
		"selectItems":JSON.stringify(selectItems)            		
	}
	
	if(selectItems.length >0)
	{
    	CallWebMethod("DMSC", data, function (retVal) {
    		url = retVal.fileUrl;
//    		$("#viewerFrame").attr('src', url);
//    		$("#viewerDiv").css("height", "100%");
    		window.open(url,'_blank','left=0,top=0,width=1000px,height=500px,toolbar=no,menubar=yes,status=yes,resizable=yes');
    		window.parent.hideLoading();
        }, function (error) {
            alertMessage(resources_Error, resources_ErrorHasOccured, resources_Ok);
        });
	}
}

function CancelDialog() {
		window.parent.CloseDialog(0);
}

function UploadMultiOnRecordMenu() {
	
/*	+ "TableName={0}&"
	+ "choosenContent={1}&"
	+ "DocumentTitleLabel=undefined&"
	+ "icon=undefined&"
	+ "DocumentInfosLabel={2}&"
	+ "CreatedBy={3}&"
	+ "CreatedOn={4}&"
	+ "LastModifiedOn={5}&"
	+ "CheckedOutLabel=undefined&"
	+ "NODEID={6}&"
	+ "hdsListRecord={7}&"
	+ "fileRef=&"
	+ "Code={8}";*/	
	
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindowView(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId=getQuerystring("NODEID");
		var hdsdatalstdkey =getQuerystring("hdsListRecord");
/*		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
			folderId = getQuerystring("folderId");
		} else {
			folderId = selectedFolderId;
		}*/
		var fromMilitary = getQuerystring("fromMilitary","0");
		url = "/Upload/UploadMultiple.html?hdsDatalst="+hdsdatalstdkey+"&folderId=" + folderId + "&UseFM=yes&close=FromMenu&RecordMulti=yes"+"&CSRFId="+getQuerystring("CSRFId","")+"&fromMilitary="+fromMilitary;
		OpenDialog('DialogIframe', 'DialogDiv', url, '900',
				'600', resources_UploadMultipleFiles, false,function () {
					$("#jstreeChoose").jstree("refresh");
					setTimeout(function(){ $("#jstreeChoose").jstree("open_all"); }, 200);
				});
	}
}

function UploadSingleFileOnRecordMenu(oldVersion)
{
    var width = 500;
    var height = 350;
    var folderId=getQuerystring("NODEID");
    
	url = "/Upload/UploadFileNewVersion.html?nodeId="+folderId+"&attchUri=" + oldVersion +"&UseFM=yes&Versioning=true";

	OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_UploadSingleFile, false,function () {$("#jstreeChoose").jstree("refresh")});
}

function ScanMultiOnRecordMenu() {
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindowView(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId=getQuerystring("NODEID");
		var hdsdatalstdkey =getQuerystring("hdsListRecord");
		var fromMilitary = getQuerystring("fromMilitary","0");		
		//window.parent.sessionStorage.backToUrl = window.location.href;
		url = "Upload/ScanDocument.html?hdsDataList="+hdsdatalstdkey+"&folderId=" + folderId + "&UseFM=yes&RecordScan=true"+"&CSRFId="+getQuerystring("CSRFId","")+"&fromMilitary="+fromMilitary;
		OpenDialog('DialogIframe', 'DialogDiv', url, '900',
				'600', resources_UploadMultipleFiles, false,function () {
				window.location.href = window.location.href;
				setTimeout(function(){ $("#jstreeChoose").jstree("open_all"); }, 200);
				});
	}
}

function GetMainParentWindowView(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    var CurrWin=currentWindow.parent.location.href.toLowerCase();
    if (CurrWin.indexOf("main.html") > -1 || CurrWin.indexOf("ctsvip") > -1 ) {
        return currentWindow.parent;
    }
    else {
        return GetMainParentWindowView(currentWindow.parent);
    }
}

function messagePrompt(title, text, placeholder, confirmFunction, cancelFunction, inputType, required) {
    if (typeof (inputType) == "undefined" || inputType == '') {
        inputType = "text";
    }
    swal({
        title: title,
        text: text,
        type: "input",
        inputType: inputType,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false,
        inputPlaceholder: placeholder
    }, function (inputValue) {
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {
            if (typeof (required) == "undefined") {
                required = false;
            }
            if (inputValue.trim() !== "" || !required) {
                confirmFunction(inputValue);
                sweetAlert.close();
            }
        }
    });
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        }
        else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
}

function selectPromptCustom(title, text, confirmFunction, cancelFunction, inputType, required) {
	var htmlCategory;
	var contact = '';
    $.ajax({
        url: 'DMSC?s_cmd=getattachmentnamesandtypes&nodeId='+ getQuerystring("NODEID", "") +'&itemIds=' + getQuerystring("hdsListRecord", ""),
        async: false
    }).then(function (result) {
    	comboList=result.atachmentTypes;
    	htmlCategory = "<option value=''></option>";
        for (var i = 0; i < comboList.length; i++) {
        	if ("${se.language1}"=="AR")
	    	{ contact = comboList[i].attachTypeAr; }
	    	else
	    	{ contact = comboList[i].attachTypeEn; }
    		htmlCategory += "<option value=" + comboList[i].attachTypeId + ">" + contact + "</option>";
        }
    }); 

    swal({
        title: title,
        html:true,
        text: "<p style='display: block;'>"+text+"</p>" +
        		"<input class='comment-sweet-alert' id='comment' type='text' /> <br>" +
        		"<select id='description' class='description-sweet-alert attachmentType'>"+htmlCategory+"</select>",
//        inputType: "select",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {
        		var resVal = $("#description option:selected").val();
                confirmFunction(resVal);
                sweetAlert.close();
        }
    });
    
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
    	var language = "${se.language1}";
        if (language.toLowerCase() == 'ar') {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        }
        else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
}
function Download(menu){
	var selectItems = $('#jstreeChoose').jstree(true).get_selected();
	var selectedNode = menu;
	var data ={
		"s_cmd":"downloaddocuments",
		"selectItems":JSON.stringify(selectItems)            		
	}
	if(selectItems.length >0)
		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&docsDBNAME="+ selectedNode.original.propertiesData.DocsDBName+"&selectItems="+JSON.stringify(selectItems);
	else{
		selectItems =[];
		selectItems.push(selectedNode.id);
		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&selectItems="+JSON.stringify(selectItems);
	}
 /*   var UserToken='${se.usercode}';
    var itemId= menu.original.id;
    var language="${se.language1}";
    $.ajax({
  		url: "/es/AnnotationsServlet/action/DownloadPDFwithAnnotations?Token="+UserToken+"&attachmentId="
   	 +itemId+"&folderId=&transferId=&ctsAttachmentId=&language="+language+"&ctsDepartmentID=&ctsUserId=",
 	 	type: "GET",
   	success: function(data){
   		data=JSON.parse(data);
   	    var filewithPath=data.pdfUrl;
        var fileName = data.pdfName; 
        download_file(filewithPath, fileName);
    },
   	error: function(XMLHttpRequest, textStatus, errorThrown) {}
    });
*/
}

function download_file(fileURL, fileName) {
	  var link = document.createElement('a');
	  link.href = fileURL;
	  link.download = fileName;
	  document.body.appendChild(link);
	  link.click();
	  document.body.removeChild(link);
}

function openFullMode(menu){
	var selectedNode = menu;
	if (selectedNode.original.type == "D" ) {	
		var nodeId = selectedNode.original.propertiesData.NODEID;
//		var frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'"
		var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read"
		+ "&nodeId=" + nodeId;
		window.open(frmthumbnailsFrame,'_blank','left=0,top=0,width='+top.$("body").width()+'px,height='+top.$("body").height()+'px,toolbar=no,menubar=yes,status=yes,resizable=yes');
	}
}
function downloadOriginal(menu){
	var selectedNode = menu;
	if (selectedNode.original.type == "D" ) {
//	    var url="AisManager?Action=ViewDoc&VisuMode=Save&Location=" + selectedNode.original.originUri + '&TableName=' + selectedNode.original.propertiesData.TableName +'&DBName=' + selectedNode.original.propertiesData.DBName;
//	    window.open(url,'frmDoc')
		window.location.href= "DMSC?s_cmd=downloadFile&attachmentId="+selectedNode.original.originUri;
	}
};   
function UploadNewVersion(menu){
	var selectedNode = menu;
	if (selectedNode.original.type == "D" ) {	
		UploadSingleFileOnRecordMenu(selectedNode.original.attchUri);
	}
}
function OCR(menu){
 	var selectItems = $('#jstreeChoose').jstree(true).get_selected();
	var selectedNode = menu;
	if(selectItems.length >0){
		var ocrl = "GetRecords?UseFM=yes&Template=Templates/DMS/ocrData.htm&attid="+selectedNode.original.id;
		$("#ocrDataFrame").attr('src', ocrl);
		$("#jstreeChoose").css("width", "30%");
	 	$("#ocrDataFrame").show();
	 	$("#ocr").show();
	}
}
function FileVersionHistory(menu){
	var selectedNode = menu;
	var nodeId = selectedNode.original.propertiesData.NODEID;
    var url = "apps/dms/templates/FileHistory.html&type=1&UseFM=yes&DocumentId=" + selectedNode.original.attchUri+"&readOnly=false&nodeId="+nodeId;
    OpenDialog('DialogIframe','DialogDiv', url, '1000','400', resources_FileHistory, false,function () {$("#jstreeChoose").jstree("refresh");/*window.location.href = window.location.href;*/});
}
function RenameLink(menu){
	messagePrompt("${tr.RenameLink}", "", resources_FileName, function (inputValue) {
		if (inputValue === false) {
			HideMask();
		} else if(inputValue === "" || inputValue.trim() ==="") {
			Alert(resources_RenameFileFirst);
		}else {
			var data ={
					"s_cmd":"renamelink",
                    "docsDBNAME":menu.original.propertiesData.DocsDBName,
                    "docskey":menu.id,
                    "attachmentName":inputValue,
                    "hdsListRecord":getQuerystring("hdsListRecord", ""),
			};
            CallWebMethod("DMSC", data, function(retVal) {
            	$("#jstreeChoose").jstree("refresh");
                frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
                $("#viewerFrame").attr('src', frmthumbnailsFrame);
                alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
            }, function(fail) {
            	$("#jstreeChoose").jstree("refresh");
                alertMessage(resources_Warning, response.responseText, resources_Ok);
            });            	            	
		}
	});
}
function UpdateAttachName(menu){
	selectPromptCustom("${tr.ChooseFileType}", "", function (inputValue) {
		if (inputValue === false) {
			HideMask();
		} else {
			var data ={
					"s_cmd":"updateattachmenttype",
                    "docsDBNAME":menu.original.propertiesData.DocsDBName,
                    "docskey":menu.id,
                    "attachmentType":inputValue,
                    "hdsListRecord":getQuerystring("hdsListRecord", ""),
			};
            CallWebMethod("DMSC", data, function(retVal) {
            	$("#jstreeChoose").jstree("refresh");
                frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
                $("#viewerFrame").attr('src', frmthumbnailsFrame);
                alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
            }, function(fail) {
            	$("#jstreeChoose").jstree("refresh");
                alertMessage(resources_Warning, response.responseText, resources_Ok);
            });     
            setTimeout(function(){ $("#jstreeChoose").jstree("open_all"); }, 200);
		}
	});
}
function DeleteLink(menu){
	var data ={
			"s_cmd":"deletelink",
            "docsDBNAME":menu.original.propertiesData.DocsDBName,
            "docskey":menu.id,
	};
    CallWebMethod("DMSC", data, function(retVal) {
    	$("#jstreeChoose").jstree("refresh");
        frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
        $("#viewerFrame").attr('src', frmthumbnailsFrame);
        alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
    }, function(fail) {
    	$("#jstreeChoose").jstree("refresh");
        alertMessage(resources_Warning, response.responseText, resources_Ok);
    });            	            	
}
function EditInViewer(menu){
	var selectedNode = menu;
	var nodeId = selectedNode.original.propertiesData.NODEID;
//	var frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&documentMode='Created'"
	var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+selectedNode.original.attchUri+"'&UserToken=${se.usercode}&Language=ar&viewMode=false&documentMode=Created"
	+ "&nodeId=" + nodeId;
	$("#viewerFrame").attr('src', frmthumbnailsFrame);
	$("#viewerDiv").css("height", "100%");
}
function ScanNewVersion(menu){
	var selectedNode = menu;
	if (selectedNode.original.type == "D" ) {	var browserInfo = getBrowserInfo();
		if (browserInfo === "MSIE 9") {
			GetMainParentWindowView(window).alertMessage(resources_Warning,resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
		} else {
			var folderId=getQuerystring("NODEID");
			var hdsdatalstdkey =getQuerystring("hdsListRecord");
			var fromMilitary = getQuerystring("fromMilitary","0");	
			var uri = selectedNode.original.attchUri;		
			url = "Upload/ScanDocument.html?hdsDataList="+hdsdatalstdkey+"&folderId=" + folderId + "&UseFM=yes&RecordScan=true"+"&CSRFId="+getQuerystring("CSRFId","")+"&fromMilitary="+fromMilitary;
			url += "&attachUri="+uri;
			OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false,function () {
//				$("#jstreeChoose").jstree("refresh");
				window.location.href = window.location.href;
			});
		}
	}
}
function GetMenus() {
	$.ajax({
        url: j2eServerConnector,
        'data': {
        	"s_cmd":"GetMenus", 
        	"folderId":getQuerystring("NODEID"),
			"recordPermissionId": getQuerystring('RecordPermissionId')
        },
        async: false
    }).then(function (result) {
    	menusObj = result;
    }); 
}
function loadAttachmentToolbarMenu(){
	var listMenus = menusObj.WORKSPACE_ATTACHMENT_TOOLBAR;
	if(listMenus.length==0){
		$("#GeneralInfoDiv #ToolBarDiv").hide();
	}else{
		for(var i=0; i<listMenus.length; i++){
			$("#GeneralInfoDiv #ToolBarDiv").append("<li id='"+listMenus[i].NAME+"' onclick='"+listMenus[i].JSBLOC+"'"
				+" class='dialog-input-button'><a>"
				+"<i class='mainGridMenuIcons icon fa fa-lg' title="+listMenus[i].CAPTION
				+" style='background-image: url(&quot;apps/dms/scripts/css/images/"+listMenus[i].ICON+"&quot;);'></i> "+listMenus[i].CAPTION+"</a></li>");
		}
	}
}