$(function() {
 $('#jstree').jstree({
    	
  	  "core" : {
  	  	"data" : {
          "url" : "CTSC?C=getsearchrulestreenode&userId="+document.getElementById("userId").value,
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
//       	}
//        
    });



    });

function saveSelectedNode()
{
	var selectedSendingDepartment = $("#jstree").jstree("get_selected"); 
	var array  = [];
	for (var i = 0; i<selectedSendingDepartment.length;i++)
	{
	  var data = $("#jstree").jstree().get_selected(true)[i];
	  	var obj      = {};
	  	obj.userId   = document.getElementById("userId").value;
	  	obj.userName = document.getElementById("userCode").value;
	  	obj.roleId   = data.original.dkey
	  	obj.roleName = data.original.id;
	  	array.push(obj);
	}
		ShowMask();
		var data = JSON.stringify({
		    token: $("#TokenHidden").val(),
		    userRole:JSON.stringify(array)
		});
		
		var url = "ADMINC?C=saveusersearchstructure";
		CallWebMethod(url, data, function (data) {
		    HideMask();
		    refreshGroupTree();
		}, function (error) {
		    HideMask();
		},false);

}

function refreshGroupTree()
{
	$('#jstree').jstree(true).refresh();
}

var checkedAll = false;
function SelectAllTreeNode() {
    if (!checkedAll) {
        checkedAll = true;
        $("#jstree").jstree("check_all");
        $("#wholeRowAll").addClass("jstree-wholerow-clicked");
        $("#anchorAll").addClass("jstree-clicked");
        $("#AllChk").attr("selected", "true");
    } else {
        checkedAll = false;
        $("#jstree").jstree("uncheck_all");
        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
        $("#anchorAll").removeClass("jstree-clicked");
        $("#AllChk").attr("selected", "false");
    }
}