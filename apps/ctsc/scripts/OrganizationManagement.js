$(function() {

	$('#jstree').jstree({
			
  	  "core" : {
  		 "check_callback": true,
  		  "data" : {
          "url" : function(node){
        	   return "CTSC?C=getorgagnizationtreenode";
          },
          "dataType" : "json", // needed only if you do not supply JSON headers
          "data" : function (node) {
              return { "id" : node.id }}
        }
  	  },
  	  "plugins" : [
  	     "contextmenu", "wholerow","search",
  	  ]
	  	,'contextmenu' : {
	        'items' : customMenu
	    },
  	'search': {
        'show_only_matches': true,
        'show_only_matches_children': true
    }
  	}).bind("select_node.jstree", function (event, data) {
  		
  		var evt =  window.event || event;
        
//        if(evt.type =="click" && data.node.parent != '#')
//       	{
        	var id = data.node.id;
        	document.getElementById("FileIdHidden").value="AD";
        	document.getElementById("structureIdHidden").value = data.node.original.dkey;
            document.getElementById("frmGrid").src = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=ORGANIZATION_MGT&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=NAME='"+id+"'"
//       	}url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=LINKED_SEARCH&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere="+fromWhere+"&auditOperation=linkedmailsearchwithpaging&disableHeaderWhere=true";

        
    });
 

	$("#jstreeSearch").on('input',function(e){
		
		document.getElementById("frmGrid").src = "";
			
		var v = $('#jstreeSearch').val();
		
		var parentNode = $("#jstree").jstree(true).get_node($('#CTS_ROLE'));
		var searchNode = $("#jstree").jstree(true).get_node($('#search'));

		$("#jstree").jstree(true).delete_node(parentNode);
		$("#jstree").jstree(true).delete_node(searchNode);

 		$('#search').remove();

		
		if(v.trim() != ''){		
			
			$('#jstree').jstree().create_node('#', {
				"id": "search", "text": v }, "last");
			
				$.ajax({
					url: document.getElementById("ActionsUrlHidden").value +"getorgagnizationtreenodebysearch&id=" + v,
					type:"POST",
				}).then(function (data) {
					data.forEach(function(d) {
					  $('#jstree').jstree(true).create_node("search" , d , "last");  
					}) ; 	
				});
				}else{
					
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value +"getorgagnizationtreenode&id=#",
						type:"POST",
					}).then(function (data) {
						data.forEach(function(d) {
						  $('#jstree').jstree(true).create_node("#" , d , "last");  
						}) ; 	
					});				
				}
			
			setTimeout(function (){
				$('#jstree').jstree(true).search(v);
			}, 100);
	});
	
    });

var to = false;

function addStructure(data)
{
	var inst = $.jstree.reference(data.reference) , item = inst.get_node(data.reference);
	
	var itemObjJson = {};
	itemObjJson.id          = item.id;
	itemObjJson.toolbar = "S";
	
	var win = window.top;
	win.itemObj = itemObjJson; 
	
	var dbType = "${se.cts_db_type}";
	var where = "";
	if(dbType == "sqlserver"){
		where = "NAME NOT IN (SELECT ROLE_NAME FROM PSD_CTS.CTS_ROLE_ORG where ROLE_NAME is not null)";
	}
	else
	{
		where = "NAME NOT IN (SELECT ROLE_NAME FROM PSD_CTS.CTS_ROLE_ORG where ROLE_NAME is not null)";
	}
	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSROLE&iconsToDisplay=1&UseFM=yes&Where=" + where + "&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js", 
			$(window.parent).width()-500, $(window.parent).height()-150, "${tr.Add}",false, false,refreshGroupTree, window.name);
	win.closeWindow = function()
	{
		win.CloseDialog();
		
	};
}

function addRootStructure()
{
	var itemObjJson = {};
	itemObjJson.toolbar = "R";
	var win = window.top;
	win.itemObj = itemObjJson; 
	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=CTS&TableName=CTS_ORGANISATIONS&iconsToDisplay=1&UseFM=yes&hideToolbar=true&readOnly=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js", 
			$(window.parent).width()-750, $(window.parent).height()-300, "${tr.Add}",false, false,refreshGroupTree, window.name);
	win.closeWindow = function()
	{
		win.CloseDialog();
		
	};
}


function addUser(data)
{
	var inst = $.jstree.reference(data.reference) , item = inst.get_node(data.reference);
	
	var itemObjJson = {};
	itemObjJson.id          = item.original.dkey;
	itemObjJson.toolbar = "U";
	var win = window.top;
	win.itemObj = itemObjJson; 
	
	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "+item.original.dkey+")", 
			$(window.parent).width()-500, $(window.parent).height()-150, "${tr.Add}",false, false,refreshGroupGrid, window.name);
	win.closeWindow = function()
	{
		win.CloseDialog();
		document.getElementById("frmGrid").src = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSERROLEVIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=NAME='"+item.id+"'";
	};	
}

function modifyParent(data)
{
	var inst = $.jstree.reference(data.reference) , item = inst.get_node(data.reference);
	
	var itemObjJson = {};
	itemObjJson.id          = item.original.dkey;
	itemObjJson.toolbar = "U";
	var win = window.top;
	win.itemObj = itemObjJson; 
	
	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "+item.original.dkey+")", 
			$(window.parent).width()-500, $(window.parent).height()-150, "${tr.Add}",false, false,refreshGroupGrid, window.name);
	win.closeWindow = function()
	{
		win.CloseDialog();
		document.getElementById("frmGrid").src = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSERROLEVIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=NAME='"+item.id+"'";
	};	
}

        
        function customMenu(node)
        {
            var items = {
                'item1' : {
                    'label' : '${tr.AddStructure}',
                    'ccp' : false,
                    'icon':'apps/ctsc/images/Resources/Add.svg',
                    'action' : function (data) 
                    		  { 
                    	      	addStructure(data);
                    		  }
                }
              , 'item2' : {
                    'label' : '${tr.DeleteStructure}',
                    'icon':'apps/ctsc/images/Resources/Delete.svg',
                    'action' : function (data) 
                    {
                    	deleteStructure(data);
                    }
                }
            , 'item3' : {
                'label' : '${tr.SendingRules}',
                'icon':'apps/ctsc/images/Resources/Organization.svg',
                'action' : function (data) 
                {
                	var inst     = $.jstree.reference(data.reference) , item = inst.get_node(data.reference);
                	var roleId   = item.original.dkey;
            		var roleName = item.original.id;
                	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/Templates/SendingRules.html&CSRFId=${se.CSRFId}&roleName="+roleName+"&roleId="+roleId+"", 
                			$(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}",false, false,refreshGroupGrid, window.name);
                	
                	
                	
                }
            }
            , 'item4' : 
			            {
			                'label' : '${tr.AddUser}',
			                'icon':'apps/ctsc/images/Resources/UserEntity.svg',
			                'action' : function (data) 
			                {
			                	addUser(data);
			                }
			            }
         
            }


            return items;
        }
        
        function refreshGroupTree()
        {
        	$('#jstree').jstree(true).refresh();
        }
        
        function refreshGroupGrid()
        {
        	
        }
        
        
        
        
function deleteStructure(data)
{
	var inst = $.jstree.reference(data.reference) , item = inst.get_node(data.reference)  ;
	if(item.children.length > 0)
	{
		// if structure has children, then prompt the user to delete children nodes first.
		alert("Please delete the children nodes before deleting this structure !!");
		return;
	}
	else
	{
		var id = item.original.structureId;
		var roleID = item.original.dkey;
        window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
		{
        	  ShowMask();
              var data = JSON.stringify({
                  token: $("#TokenHidden").val(),
                  structureId: id,
                  roleID : roleID
          });
          var url = "CTSC?C=deletestructure";
              CallWebMethod(url, data, function (data) {
            	  if(data[0]){
            		  if(data[0].ERROR)
                      {
                		  alert(data[0].ERROR);
                      }
            	  }
            	  else
                  {
            		  refreshGroupTree();
                  }
                  HideMask();
                  
              }, function (error) {
                  HideMask();
              },false);
        });
	}
	 
	
}
        