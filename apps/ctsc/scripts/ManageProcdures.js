$(function() {

	var branchId= "${se.branch_id}";
	$('#jstree')
			.jstree({

				"core" : {
					"data" : {
						"url" : "CTSC?C=getorgagnizationtreeprocdures&branchId=" + branchId ,
						"token" : "${se.usercode}",
						"dataType" : "json"
					}
				},
				"plugins" : [ "wholerow", "search" ],
				'contextmenu' : {
					'items' : customMenu
				},
				'search' : {
					'show_only_matches' : true,
					'show_only_matches_children' : true
				}
			}).bind("select_node.jstree", function(event, data) {

						var evt = window.event || event;
						
						if (evt.type == "click" && data.node.parent != '#') {
							var id = data.node.id;
							document.getElementById("FileIdHidden").value = "AD";
							document.getElementById("structureIdHidden").value = data.node.original.dkey;
							document.getElementById("frmGrid").src = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=BRANCH_PROCSDURE&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementProcdures_Addon.js&Where=BRANCH_ID='"
									+ id + "'AND IS_DELETED is null ORDER BY DKEY DESC"
						}else{
							document.getElementById("frmGrid").src = '';
						}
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




