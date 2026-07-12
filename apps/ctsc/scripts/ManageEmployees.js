$(function() {

    $('#jstree').jstree({
    	
  	  "core" : {
  	  	"data" : {
          "url" : "CTSC?C=getorganizationtreebymanager",
          "token": "${se.usercode}",
          "dataType" : "json" // needed only if you do not supply JSON headers
        }
  	  },
  	  "plugins" : [
  	    "contextmenu", "wholerow","search" 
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
            document.getElementById("frmGrid").src = "GetCTSRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSERROLEVIEW&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/ManageEmployees_Addon.js"
//       	}
        
    });


    });
var to = false;
$('#jstreeSearch').on('keydown', function(e) {
    if (e.which == 13) {
    	e.preventDefault();
    }
});
$('#jstreeSearch').on('input', function () {
    if (to) { clearTimeout(to); }
    to = setTimeout(function () {
        var v = $('#jstreeSearch').val();
        $('#jstree').jstree(true).search(v);
    }, 250);
});

        function customMenu(node)
        {
            var items = {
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
