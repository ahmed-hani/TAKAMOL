$(function() {
 $('#jstree').jstree({
    	
  	  "core" : {
  	  	"data" : {
          "url" : "CTSC?C=getsendingrulestreenode&roleId="+document.getElementById("roleId").value,
          "dataType" : "json" // needed only if you do not supply JSON headers
        }
  	  },
  	"checkbox" : {
  	   "keep_selected_style" : false,
  	    "three_state": false
  	},
  	  
  	  "plugins" : [
  	    "contextmenu", "wholerow", "checkbox"
  	  ]
//	  	,'contextmenu' : {
//	        'items' : customMenu
//	    }
  	}).bind("select_node.jstree", function (event, data) {
  		
  		var evt =  window.event || event;
        
//        if(evt.type =="click" && data.node.parent != '#')
//       	{
//        	var id = data.node.id;
//        	document.getElementById("FileIdHidden").value="AD";
//        	document.getElementById("structureIdHidden").value = data.node.original.dkey;
//            document.getElementById("frmGrid").src = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=portal_momra&TableName=CSUSERROLEVIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/OrganizationManagement_Addon.js&Where=NAME='"+id+"'"
//       	}
        
    });



    });

function saveSelectedNode()
{
	debugger;
var CTS_ROLE =$("#CTS_ROLE").val();
if(CTS_ROLE != '0')
	return false;
var selectedSendingDepartment = $("#jstree").jstree("get_selected"); 
var array  = [];
for (var i = 0; i<selectedSendingDepartment.length;i++)
{
  var data = $("#jstree").jstree().get_selected(true)[i];
  	var obj  = {};
  	obj.id   = data.original.id;
  	obj.type = data.original.type;
  	obj.branch = data.original.branch;
  	obj.dkey = data.original.dkey
  	array.push(obj);
}
	ShowMask();
	var data = JSON.stringify({
	    token: $("#TokenHidden").val(),
	    sendingDepartment:JSON.stringify(array),
	    sendingDepName :document.getElementById("roleName").value
	});
	
	var url = "CTSC?C=savesendingroles";
	CallWebMethod(url, data, function (data) {
	    HideMask();
	    refreshGroupTree();
	}, function (error) {
	    HideMask();
	},false);


//savesendingroles



}

function refreshGroupTree()
{
	$('#jstree').jstree(true).refresh();
}