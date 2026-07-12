$(document).ready(function ()
{
	LoadTree();
});

function CancelDialog() {

	window.parent.CloseDialog(0);
}


function reloadTree()
{
	$('#jstreeChoose').jstree(true).refresh();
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
							alertMessage(resources_Warning,
									response.responseText, resources_Ok);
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
			var frmthumbnailsFrame = "GetDMSRecords?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + data.node.original.attchUri+"&ItemGuidHiddenField="+data.node.id+"&fromDMS=true"+"&DmsHdsDkey="+data.node.id+"&fromDMS=true";
			$("#viewerFrame").attr('src', frmthumbnailsFrame);
			$("#viewerDiv").css("height", "100%");
		}
				
	}).on('loaded.jstree', function(node) {

	});
}

function GetFavoriteTreeContextMenu(node) {
	
    var rootMenusItem = {};
    rootMenusItem["ViewProperties"] = {
        "label": "${tr.ViewProperties}",
        "icon": "add-folder",
        "functionName": "AddNewFavoriteFolder",
        "action": function (menu) {
        	ViewRecordProperties(node.original.propertiesData.TableName,
        			node.original.propertiesData.choosenContent,
        			node.original.propertiesData.DocumentTitleLabel,
        			node.original.propertiesData.icon,
        			node.original.propertiesData.DocumentInfosLabel,
        			node.original.propertiesData.CreatedBy,
        			node.original.propertiesData.CreatedOn,
        			node.original.propertiesData.CheckedOutLabel,
        			node.original.propertiesData.NODEID,
        			node.original.propertiesData.Code,
        			node.original.propertiesData.hdsListRecords)
        }
    };
    rootMenusItem["Download"] = {
        "label":  "${tr.Download}",
        "icon": "Refresh.svg",
        "functionName": "",
        "action": function (menu) {
        	var selectItems = $('#jstreeChoose').jstree(true).get_selected()
        	var data ={
        		"s_cmd":"downloaddocuments",
        		"selectItems":JSON.stringify(selectItems)            		
        	}
        	
        	if(selectItems.length >0)
        		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&selectItems="+JSON.stringify(selectItems);
        	else{
        		selectItems =[];
        		selectItems.push( $('#jstreeChoose').jstree(true)	.get_node(menu.reference).id);
        		window.location.href ="DMSC?s_cmd=downloadrecorddocuments&selectItems="+JSON.stringify(selectItems);
        	}
            
        }
    };
    rootMenusItem["DeleteLink"] = {
            "label":  "${tr.DeleteLink}",
            "icon": "Refresh.svg",
            "functionName": "",
            "action": function (menu) {
            	var data ={
            		"s_cmd":"deletelink",
            		"recordId1":getQuerystring("hdsListRecord", ""),
            		"recordId2":$('#jstreeChoose').jstree(true)	.get_node(menu.reference).id,
            	};
            	CallWebMethod(
            			"DMSC",
            			data,
            			function(retVal) {
            				reloadTree();
            				alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
            			}, function(fail) {
            				reloadTree();
            				alertMessage(resources_Warning, response.responseText, resources_Ok);
            			});            	            	
                
            }
        };    
    return rootMenusItem;

}