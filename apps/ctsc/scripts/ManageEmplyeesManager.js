$(function() {

	$('#jstree')
			.jstree({

				"core" : {
					"data" : {
						"url" : "CTSC?C=getorgagnizationtreenodemanager",
						"token": "${se.usercode}",
						"dataType" : "json" // needed only if you do not supply
											// JSON headers
					}
				},
				"plugins" : [ "contextmenu", "wholerow", "search" ],
				'contextmenu' : {
					'items' : customMenu
				},
				'search' : {
					'show_only_matches' : true,
					'show_only_matches_children' : true
				}
			})
			.bind(
					"select_node.jstree",
					function(event, data) {
//						 if(event.type =="click" && data.node.parent != '#')
//						 {
						var id = data.node.id;
							document.getElementById("FileIdHidden").value = "AD";
							document.getElementById("structureIdHidden").value = data.node.original.dkey;
							document.getElementById("frmGrid").src = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=ORGANIZATION_MGT&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementEmplyee_Addon.js&Where=NAME='"
									+ id + "'"								
					//	}

					});

});
var to = false;
$('#jstreeSearch').on('keydown', function(e) {
	if (e.which == 13) {
		e.preventDefault();
	}
});
$('#jstreeSearch').on('input', function() {
	if (to) {
		clearTimeout(to);
	}
	to = setTimeout(function() {
		var v = $('#jstreeSearch').val();
		$('#jstree').jstree(true).search(v);
	}, 250);
});

 
 
function addUser(data) {
	var inst = $.jstree.reference(data.reference), item = inst
			.get_node(data.reference);

	var itemObjJson = {};
	itemObjJson.id = item.original.dkey;
	itemObjJson.toolbar = "U";
	var win = window.top;
	win.itemObj = itemObjJson;
	debugger;
	var insertWindow = window.top
			.OpenWindow(
					"DialogIframe",
					"DialogDiv",
					"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSUSER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementEmplyee_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "
							+ item.original.dkey + ")", $(window.parent)
							.width() - 500, $(window.parent).height() - 150,
					"${tr.Add}", false, false, refreshGroupGrid, window.name);
	win.closeWindow = function() {
		win.CloseDialog();
		document.getElementById("frmGrid").src = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=ORGANIZATION_MGT&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementEmplyee_Addon.js&Where=NAME='"
				+ item.id + "'";
	};
}

function customMenu(node) {
	var items = {
		'item4' : {
			'label' : '${tr.AddUser}',
			'icon' : 'apps/ctsc/images/Resources/UserEntity.svg',
			'action' : function(data) {
				 
			}
		}
	}

	return items;
}

function refreshGroupTree() {
	$('#jstree').jstree(true).refresh();
}

function refreshGroupGrid() {

}

function deleteStructure(data) {
	var inst = $.jstree.reference(data.reference), item = inst
			.get_node(data.reference);
	if (item.children.length > 0) {
		// if structure has children, then prompt the user to delete children
		// nodes first.
		alert("Please delete the children nodes before deleting this structure !!");
		return;
	} else {
		var id = item.original.structureId;
		var roleID = item.original.dkey;
		window.parent.ShowConfirmation(resources_Delete,
				resources_DeleteConfirmation, function() {
					ShowMask();
					var data = JSON.stringify({
						token : $("#TokenHidden").val(),
						structureId : id,
						roleID : roleID
					});
					var url = "CTSC?C=deletestructure";
					CallWebMethod(url, data, function(data) {
						if (data[0]) {
							if (data[0].ERROR) {
								alert(data[0].ERROR);
							}
						} else {
							refreshGroupTree();
						}
						HideMask();

					}, function(error) {
						HideMask();
					}, false);
				});
	}

}
