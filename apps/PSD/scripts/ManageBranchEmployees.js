$(document).ready(function() {
	var rtlVal = "rtl";
	
	$('#depts').select2({
		minimumInputLength: 1,
	    placeholder: '' ,
	    dir: rtlVal,
		ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
	        url:  "CTSC?C=getbranchdepts",
	        params: { contentType: 'application/json; charset=utf-8' },
	        dataType: 'json',
	        type:'POST',
	        delay: 250,
	        data: function (params) {
	            var query = {
	              search: params.term,
	              page: params.page || 1
	            } // Query parameters will be ?search=[term]&page=[page]
	            return query;
	          },
	        processResults: function (result) { // parse the results into the format expected by Select2.
	            // since we are using custom formatting functions we do not need to alter the remote JSON data
	        	deptartments = [];
	        	deptartments.push({ id: '0', text: " ", selected: true });
	            for (var i = 0; i < result.length ; i++) {
	            	deptartments.push({ id: result[i].id, text: result[i].description + "-" + result[i].code, value: true});
	            }
	            return { results: deptartments };
	        }
	    }
	});
});

function addStructure(data) {
	var inst = $.jstree.reference(data.reference), item = inst
			.get_node(data.reference);

	var itemObjJson = {};
	itemObjJson.id = item.id;
	itemObjJson.toolbar = "S";
	var win = window.top;
	win.itemObj = itemObjJson;

	var dbType = "${se.cts_db_type}";
	var where = "";
	if (dbType == "sqlserver") {
		where = "NAME NOT IN (SELECT ROLE_NAME FROM PSD_CTS.CTS_ROLE_ORG where ROLE_NAME is not null)";
	} else {
		where = "NAME NOT IN (SELECT ROLE_NAME FROM PSD_CTS.CTS_ROLE_ORG where ROLE_NAME is not null)";
	}

	var insertWindow = window.top
			.OpenWindow(
					"DialogIframe",
					"DialogDiv",
					"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSROLE&iconsToDisplay=1&UseFM=yes&Where="
							+ where
							+ "&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js",
					$(window.parent).width() - 500,
					$(window.parent).height() - 150, "${tr.Add}", false, false,
					refreshGroupTree, window.name);
	win.closeWindow = function() {
		win.CloseDialog();

	};
}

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
		// 'item1' : {
		// 'label' : '${tr.AddRole}',
		// 'ccp' : false,
		// 'icon' : 'apps/ctsc/images/Resources/Add.svg',
		// 'action' : function(data) {
		// addStructure(data);
		// }
		// }
		// ,
		'item' : {
			'label' : '${tr.AddUser}',
			'icon' : 'apps/ctsc/images/Resources/UserEntity.svg',
			'action' : function(data) {
				addUser(data);
			}
		}
	// ,
	// 'item3' : {
	// 'label' : '${tr.ManageOrg}',
	// 'icon' : 'apps/ctsc/images/Resources/UserEntity.svg',
	// 'action' : function(data) {
	// addUser(data);
	// }
	// }
	}

	return items;
}

// function customMenu(node) {
// var items = {
// 'item4' : {
// 'label' : '${tr.AddUser}',
// 'icon' : 'apps/ctsc/images/Resources/UserEntity.svg',
// 'action' : function(data) {
//				 
// }
// }
// }
//
// return items;
// }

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
