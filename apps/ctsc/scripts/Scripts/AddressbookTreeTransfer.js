var Store = [];
var SelectedIndex = [];
var filterText = "";
var favoritesGridListRank = [];
$(document).ready(function () {
	$(".rightPanelFrame").css("display", "none");
    $('#div_General').css("display", "block");
    $(".tab-container").css("display", "block");
    if(GetQueryString('FrameName')=="home")
    {
    	$("#SubmitLi").css("display", "none");
    }


    $('#Li_General').click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#div_" + this.id.split("_")[1]).css("display", "block");
        $('#Li_General').siblings().removeClass("active");
        $('#Li_General').addClass("active");
    });

    $('#Li_Advanced').click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#div_" + this.id.split("_")[1]).css("display", "block");
        $('#Li_Advanced').siblings().removeClass("active");
        $('#Li_Advanced').addClass("active");
    });

    $('#Li_General').siblings().removeClass("active");
    $('#Li_General').addClass("active");

//    if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && GetQueryString("Multi", '') == 'true') {
//        BuildCurrentStructureContactsTree();
//    } else {
	if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && GetQueryString("Multi", '') == 'true' && GetQueryString("isCarbon")=="true") {
		//InternalStructure();
	} else {
//		if (GetQueryString("DocumentCategoryId", '') == 'Outgoing'){
//			ExternalSrtucture();
//		}
//		else{
			if (GetQueryString('Internal', "") == "true") {
				//InternalStructure();
			} else {
				ExternalSrtucture();
			}
//		}
    }
	
    var isMulti = false;
    if (GetQueryString('Multi') == "true") {
        isMulti = true;
    }

    var privacy = GetQueryString('privacy');
    
    $('#jstreeAddressBook').jstree({
        'plugins':
            ["wholerow", "search", "checkbox", "ui", "html_data"],
       'types' : {
            'types': {
            'disabled' : { 
                  'check_node' : false, 
                  'uncheck_node' : false 
                } 
            }
        },  
        'animation': 0,
        'search': {
            'show_only_matches': true,
            'show_only_matches_children': true
        },
        "checkbox": {
            'keep_selected_style': false,
            'three_state': false
        },
    	  "core" : {
    		      "multiple": isMulti,
    		      "check_callback": true,
    	  		  "data" : {
    	          "url" : function(node){
    	        	   return "CTSC?C=AddressBookAllInternalStructuresAndContactsForJstree&privacy="+privacy;
    	          },
    	          "dataType" : "json", 
    	          "data" : function (node) { 
    	              return { "id" : node.id }}
    	        }
    	  	  },
    }).bind("select_node.jstree", function (event, data) {
    	
    	var node = data.node;
            Store.push({
            Id		: node.id,
            GctId	: node.data.GctId,
            Name	: node.data.Name,
            IsContact	: node.data.IsContact,
            ForGrouping	: node.data.ForGrouping,
            Type: node.data.Type,
            Code: node.data.Code,
            genericId:node.data.Id  });
            
    	//alert(JSON.stringify(Store));
    }).bind("changed.jstree", function (event, data) {
        if (data.action == "deselect_node") {
            checkedAll = false;
            $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
            $("#anchorAll").removeClass("jstree-clicked");
            $("#AllChk").attr("selected", "false");
        } else if (data.action == "select_node") {
            if (data.instance.get_json('#', { "flat": true }).length == data.selected.length) {
                checkedAll = true;
                $("#wholeRowAll").addClass("jstree-wholerow-clicked");
                $("#anchorAll").addClass("jstree-clicked");
                $("#AllChk").attr("selected", "true");
            }
        }
    }).bind("dblclick.jstree", function (event) {
    	Submit();
    	});

    var to = false;
    
/*    $('#jstreeSearch').on('input', function () {
        if (to) { clearTimeout(to); }
        to = setTimeout(function () {
            var v = $('#jstreeSearch').val();
            $('#jstreeAddressBook').jstree(true).search(v);
        }, 250);
    });
*/
	$("#jstreeSearch").on('input',function(e , data){
					
		
		var v = $('#jstreeSearch').val();
		var privacy = GetQueryString('privacy');
		
		var selectedNodes = [];
		var index = 0;

			$.each($("#jstreeAddressBook").jstree("get_checked",true),function(){
				selectedNodes[index] = this;
				index++;
			});        
		
		var parentNode = $("#jstreeAddressBook").jstree(true).get_node($('#CTS_ROLE'));
		var searchNode = $("#jstreeAddressBook").jstree(true).get_node($('#search'));

		$("#jstreeAddressBook").jstree(true).delete_node(parentNode);
		$("#jstreeAddressBook").jstree(true).delete_node(searchNode);

 		$('#search').remove();
		
		if(v.trim() != ''){		
			
			$('#jstreeAddressBook').jstree().create_node('#', {"id": "search", "text": v }, "last");
			
			for(i = 0 ; i < selectedNodes.length ; i++){
				 $('#jstreeAddressBook').jstree(true).create_node("search" , selectedNodes[i] , "last"); 
			}
			
				$.ajax({
					url: document.getElementById("ActionsUrlHidden").value +"addressbookallinternalstructuresandcontactsforjstreebysearch&id=" + v +"&privacy="+privacy,
					type:"POST",
				}).then(function (data) {
					data.forEach(function(d) {
					  $('#jstreeAddressBook').jstree(true).create_node("search" , d , "last");  
					}) ; 	
				});
				}else{
					
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value +"addressbookallinternalstructuresandcontactsforjstree&id=#&privacy="+privacy,
						type:"POST",
					}).then(function (data) {
						data.forEach(function(d) {
						  $('#jstreeAddressBook').jstree(true).create_node("#" , d , "last");  
						}) ; 	
					});				
				}
			
			setTimeout(function (){
				$('#jstreeAddressBook').jstree(true).search(v);
			}, 100);
	});
	
    
    $('#searchfield').on('input', function () {
        if ($("#SearchDataTable tbody tr").length > 0) {
            filterText = this.value;
            $("#SearchDataTable").DataTable().draw();
        }
    });
    
    
    GetFavorites();
    
    
    BuildMainMenu();
    $('#form1').show();
    
	/*$("#jstreeAddressBook").bind('ready.jstree', function(event, data) {
		  var $tree = $(this);
		  $($tree.jstree().get_json($tree, {
		      flat: true
		    }))
		    .each(function(index, value) {
		      var node = $("#jstreeAddressBook").jstree().get_node(this.id);
		      var lvl = node.parents.length;
		      var idx = index;
		      console.log('node index = ' + idx + ' level = ' + lvl);
		    });
		});*/
});

$(window.parent).on('resize', function (event) {
    window.parent.ResizeDialog($(window.parent).width(), $(window.parent).height());
    var table = $("#MailDataTable").DataTable();
    table.columns.adjust().draw();
});

window.onresize = function (event) {
    //RefreshMainToolbar();
    ResizeRightPanelContent();
};

$.fn.dataTable.ext.search.push(
		function (settings, data, dataIndex) {
			var isValidFilter = true;
			 if (isValidFilter) {
		            if (filterText != '') {
		                isValidFilter = false;
		                for (var i = 0; i < generalSearchIndexes.length; i++) {
		                    if (data[generalSearchIndexes[i]].toLowerCase().indexOf(filterText.toLowerCase()) > -1) {
		                        isValidFilter = true;
		                    }
		                }
		            } else {
		                isValidFilter = true;
		            }
		        }
		        return isValidFilter;
		}
);


function BuildCurrentStructureContactsTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'StructureContacts?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        LoadTree(data, false, true, false);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function ExternalSrtucture() {
    var withDesignated = ((GetQueryString('isCarbon', "") == "true") ? false : true);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllIExternalStructures&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        //BuildGrid(data);
        var isMulti = false;
        if (GetQueryString('Multi') == "true") {
            isMulti = true;
        }
        LoadTree(data, false, isMulti, true);

    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function InternalStructure() {
    //var withDesignated = ((GetQueryString('isCarbon', "") == "true") ? false : true);
	//alert();
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (isDelegationSelection) {
        var structureGctId = GetQueryString("structureGctId", "");
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts&structureGctId=' + structureGctId,
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (GetQueryString('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, isDelegationSelection, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    } else 
    {
    	var delegateUser = GetQueryString('DelegatedUserGtIdHidden', "");
    	if(delegateUser != "")
		{
    		document.getElementById("TokenHidden").value = delegateUser;
		}
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts&token=' + document.getElementById("TokenHidden").value,
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (GetQueryString('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, isDelegationSelection, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    }
}


function ContactAlreadySelected(gctid, gctIds) {
    for (var i = 0; i < gctIds.length; i++) {
        if (gctIds[i] == gctid) {
//            SelectedIndex.push(index);
            return true;
        }
    }
    return false;
}

function Submit() {
	debugger;
	var isCC = GetQueryString('isCarbon', "") == "true";
    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (checked_ids.length > 0) {
        if (GetQueryString('isTransferMultipleForm') == 'true') {
            window.parent.BuildGridMultiple(checked_ids, isDelegationSelection, Store);
        } else
        if (GetQueryString('Multi') == 'true') {
            var names = '';
            var ids = '';
            var isContacts = '';
            var isGroups = '';
            window.parent.parent.frames[GetQueryString('FrameName')].ClearMultiSelect(GetQueryString('DivName'));
            $('#' + GetQueryString('FrameName')).contents().find('#' + GetQueryString('DivName') + ' div').remove();
            window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).html = '';
            for (var i = 0; i < checked_ids.length; i++) {
                var currentObj = null;
                if (isDelegationSelection) {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                } else {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                }
                if (ids == '') {
                    ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
                    names = currentObj[0].Name;
                    isContacts = currentObj[0].IsContact;//MHA
                    isGroups = currentObj[0].ForGrouping;//MHA
                } else {
                    ids = ids + ',' + currentObj[0].GctId;
                    names = names + '/' + currentObj[0].Name;
                    isContacts = isContacts + '/' + currentObj[0].IsContact;//MHA
                    isGroups = isGroups + '/' + currentObj[0].ForGrouping;//MHA
                }

                window.parent.parent.frames[GetQueryString('FrameName')].writediv(currentObj[0].Name, currentObj[0].GctId, GetQueryString('DivName'), GetQueryString('ValueField'), GetQueryString('Prefix'));
            }
            window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = ids;
            window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = names;
            if(isCC)//MHA
            {
            	window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById('CarbonCopyIsContactHidden').value = isContacts;
        	}
        } else {
            var currentObj = null;
            var checkId = "";
            if(checked_ids[0].indexOf("_")>-1)
        	{
            	checkId = checked_ids[0].split("_")[1];
        	}else
        	{
        		checkId = checked_ids[0];
        	}
            if (isDelegationSelection) {
                currentObj = $.grep(Store, function (e) { return e.GctId == checkId; });
            } else {
                currentObj = $.grep(Store, function (e) { return e.GctId == checkId; });
            }
            window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = currentObj[0].GctId;
            window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = currentObj[0].Name;
            if (GetQueryString('DivName') != '' && GetQueryString('DivName') != null) {
                window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).value = currentObj[0].Name;
            }

            if (GetQueryString('isDelegation', '') !== "") {
                window.parent.parent.frames[GetQueryString('FrameName')].SelectedContactName = currentObj[0].Name;
            }
            if(isCC)//MHA
            {
            	window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById('TransferToTypeHidden').value = currentObj[0].IsContact;
        	}

        }
        window.parent.CloseDialog();
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function CreateTree(id, data, isMulti) {

    $('#' + id).jstree({
        'plugins':
            ["wholerow", "search", "checkbox", "ui", "html_data"],
       'types' : {
            'types': {
            'disabled' : { 
                  'check_node' : false, 
                  'uncheck_node' : false 
                } 
            }
        },  
        'animation': 0,
        'search': {
            'show_only_matches': true,
            'show_only_matches_children': true
        },
        "checkbox": {
            'keep_selected_style': false,
            'three_state': false
        },
        'core':
            {
                data: eval(data),
                multiple: isMulti,
                'strings': { 'Loading ...': resources_Loading }
            }
    }).bind("load_node.jstree", function (event, data) {
        //$(this).jstree("open_all");
        // $('#' + id).jstree("open_all");
    	var nodes = data.instance.get_json('#', { "flat": true });
    	for(i = 0 ; i < nodes.length ; i++){
            Store.push({
            Id		: nodes[i].Id,
            GctId	: nodes[i].GctId,
            Name	: nodes[i].Name,
            IsContact	: nodes[i].IsContact,
            ForGrouping	: nodes[i].ForGrouping,
            Type: nodes[i].Type,
            Code: nodes[i].Code
        });
    	}
    	alert(JSON.stringify(Store));
        hideGeneralMask();
    }).bind("changed.jstree", function (event, data) {
        if (data.action == "deselect_node") {
            checkedAll = false;
            $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
            $("#anchorAll").removeClass("jstree-clicked");
            $("#AllChk").attr("selected", "false");
        } else if (data.action == "select_node") {
            if (data.instance.get_json('#', { "flat": true }).length == data.selected.length) {
                checkedAll = true;
                $("#wholeRowAll").addClass("jstree-wholerow-clicked");
                $("#anchorAll").addClass("jstree-clicked");
                $("#AllChk").attr("selected", "true");
            }
        }
    }).bind("dblclick.jstree", function (event) {
//    	   var node = $(event.target).closest("li");
//    	   var data = node.data("jstree");
    	   // Do my action
    	Submit();
    	});


    //.bind('before.jstree', function (event, data) {
    //    switch (data.plugin) {
    //        case 'checkbox':
    //            if (data.inst.is_leaf(data.args[0])) {
    //                return false;
    //            }
    //            break;
    //        default:
    //            break;
    //    }
    //})

}

function LoadTree(data, isDelegationSelection, isMulti, isExternal) {

    var arrayCollection = [];// [{ "id": -1, "parent": "#", "text": resources_AddressBook, "icon": '', "data": '' }];
    var categories = [];
    var gctIds = [];
    if (!isMulti) {
        $("#jstreeAddressBookAll").hide();
    }
//    if (window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != '' && window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != null) {
//        gctIds = window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value.toString().split(',');
//    }
    // mfd - issue m271
    var delegationGctCode = $("#TokenHidden").val();
    for (var i = 0; i < data.length; i++) {
    	// mfd - issue m271
    	if(data[i].Code != delegationGctCode && data[i].GctId!= delegationGctCode){
	        var isShow = true;
	        var iconNode = "apps/ctsc/images/Resources/organisation.png";
	        if (isExternal) {
	            iconNode = "apps/ctsc/images/Resources/organisation.png";
	        }
	        
	        if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && isMulti == true) {
	        	if(data[i].IsContact =="true")
	        		if(GetQueryString("isCarbon") == "false")
	        			isShow = false;
	        } else {
	        if (data[i].IsContact== "true" && GetQueryString('ShowContact') != "true") {
	            isShow = false;
	            }
	        }
	        if (data[i].IsCustomStructure== "true" && GetQueryString('ShowCustomStructure') != "true") {
	            isShow = false;
	        }
	        if (data[i].ForGrouping== "true") {
	            isShow = true;
	        }
	        if (data[i].ParentId != '' && data[i].ParentId != null) {
	            var parents = $.grep(data, function (e) { return (e.GctId == data[i].ParentId); });
	            if (parents.length == 0) {
	                isShow = false;
	            }
	        }
	        // mfd - issue m518 ->
	        if(data[i].Disabled=="true"){
//                isShow = false;
            }
	        // mfd - issue m518 <-
	        if ((!isDelegationSelection || (isDelegationSelection && data[i].GctId != parseInt(document.getElementById("ContactGcIdHidden").value)))) {
	            if (data[i].IsContact == "true") {
	                iconNode = "apps/ctsc/images/Resources/business-contact.png";
	            }
	            if (data[i].ForGrouping == "true") {
	                iconNode = "apps/ctsc/images/Resources/group.png";
	            }
	            var newObj = null;
	            var stateNode = { "selected": false };
	            if (ContactAlreadySelected(data[i].GctId, gctIds)) {
	                stateNode = { "selected": true };
	            }
	            if (data[i].Disabled == "true")
	            {
	            	stateNode = { "disabled": true };
	            }
	            var idTree = data[i].Id;
	            /*mfd - issue m444 ->
				if( data[i].Id.indexOf("_") == -1)
	        	{
	            	idTree = data[i].GctId;
	        	}*/
//				if( data[i].Id.indexOf("_") != -1){
//                    if((data[i].Id.replace("_", "")).match(/^[0-9]+$/) == null){
//                        idTree = data[i].GctId;
//                    }
//                }else{
//                    idTree = data[i].GctId;
//                }
				
				var nameAR = data[i].FullNameAr;
	            var nameEN = data[i].FullName;
	            if(data[i].roleNumber != null)
	        	{
	            	nameAR = nameAR+" - "+data[i].roleNumber;
	            	nameEN = nameEN+" - "+data[i].roleNumber;
	        	}
	            
				//mfd - issue m444 <-
	            if (isDelegationSelection) {
	                newObj = { "id": idTree, "parent": '#', "text": ((calendarLanguage.toLowerCase() == "ar") ? nameAR : nameEN), "icon": "apps/ctsc/images/Resources/business-contact.png",  "state": stateNode };
	            } else {
	                newObj = { "id": idTree, "parent": ((data[i].ParentId == null) ? "#" : data[i].ParentId), "text": ((calendarLanguage.toLowerCase() == "ar") ? nameAR : nameEN), "icon": iconNode,  "state": stateNode };
	            }
//	            Store.push({
//	                Id		: data[i].Id,
//	                GctId	: data[i].GctId,
//	                Name	: ((calendarLanguage.toLowerCase() == "ar") ? data[i].FullNameAr : data[i].FullName),
//	                IsContact	: data[i].IsContact,
//	                ForGrouping	: data[i].ForGrouping,
//	                Type: data[i].Type,
//	                Code: data[i].Code
//	            });
	            
	            if(data[i].Type == "User")
	            	arrayCollection.unshift(newObj);
	            else
	            	arrayCollection.push(newObj);
	        }
	    // mfd - issue m271
        }
    }
    CreateTree("jstreeAddressBook", arrayCollection, isMulti);
}
/**
 * @author:JMS
 * QA_BU_  addressbook in transfer empty fields
 */
var checkedAll = false;
function SelectAllTreeNode() {
 /*if (!checkedAll) {
        checkedAll = true;
        $("#jstreeAddressBook").jstree("check_all");
        $("#wholeRowAll").addClass("jstree-wholerow-clicked");
        $("#anchorAll").addClass("jstree-clicked");
        $("#AllChk").attr("selected", "true");
    } else {
        checkedAll = false;
        $("#jstreeAddressBook").jstree("uncheck_all");
        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
        $("#anchorAll").removeClass("jstree-clicked");
        $("#AllChk").attr("selected", "false");
    }*/
	
//	 $("#jstreeAddressBook").jstree("check_all");
//	 $("#jstreeAddressBook").jstree("uncheck_all");
	if (!checkedAll) {
		checkedAll = true;
		$($("#jstreeAddressBook").jstree().get_json($("#jstreeAddressBook"), {
			flat: true
		//bea - PI >
		}));
			/*}))
		    .each(function(index, value) {
		      var node = $("#jstreeAddressBook").jstree().get_node(this.id);
		      
		      var nodeState = node.state.disabled;
		      
		      if(nodeState ==false)
		      {
		    	  $("#jstreeAddressBook").jstree().select_node("#"+this.id+""); 
		      }
		      
		    });*/
		$("#jstreeAddressBook").jstree("check_all");
		//bea - PI <
		
	  	//check the select all checkbox
      	$("#wholeRowAll").addClass("jstree-wholerow-clicked");
        $("#anchorAll").addClass("jstree-clicked");
        $("#AllChk").attr("selected", "true");
        //check the select all checkbox
	 }
	 else
	 {
		 	checkedAll = false;
		  	$("#jstreeAddressBook").jstree("uncheck_all");
		  	//uncheck the select all checkbox
	        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
	        $("#anchorAll").removeClass("jstree-clicked");
	        $("#AllChk").attr("selected", "false");
	        //uncheck the select all checkbox
		
	 }
	

}

function GetFavorites(){
	/*$.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetFavorites',
        dataType: "json",
        processData: true
    }).then(function (result) {
        $("#DisplaySearchResult").show();
        var columns = [];
        columns = GetColumns(result);
        if ($('#SearchDataTable tbody tr').length > 0) {
            var table = $('#SearchDataTable').DataTable();
            table.destroy();
            $('#SearchDataTable').empty();
        }
        BuildDataGrid(columns, result, "SearchDataTable");
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });*/
	
		var where = "";
		
		var addressBookUserCode = $("#addressBookUserCode").val();
		
		where = "USER_CODE='"+addressBookUserCode+"'";
		
        if (where != "") {
            GetHomeParentWindow(window).ShowMask();
            document.getElementById('grid_ifr').name=where;
            //fromWhere=followupSearch it is filled with followupSearch to do not add the condtions in GETCTSRecords -> fillSearchFields
            var url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=CTS&TableName=CTS_USER_ROLE_FAVORITE_VIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere=followupSearch";
            document.getElementById("grid_ifr").src=url;
                GetHomeParentWindow(window).HideMask();
                $("#DisplaySearchResult").show();
        } else {
            Alert(resources_CallFailed);
        }
}


function BuildMainMenu() {
	if(GetQueryString('FrameName')=="home")
	{
	    BuildMenu(document.getElementById('TokenHidden').value, 'AddressBookTreeTransfer.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions','home');

	}
	else
	{
		BuildMenu(document.getElementById('TokenHidden').value, 'AddressBookTreeTransfer.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
	}
}

function Cancel(){
	window.parent.CloseDialog();
}

/**
 * JMS
 * Insert roles and users from favorite grid
 */
function Insert() {
	var table  = document.getElementById("grid_ifr").contentWindow.table;
	var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
	var selectedRows = table.rows('.selected').data();
	if (GetQueryString('isTransferMultipleForm') == 'true') {
		if(selectedRows.length > 0) 
		{
			//calling method from TransferInlineForms.js
	        window.parent.buildTransferGridFromFavorite(isDelegationSelection, selectedRows);
	        // mfd - issue m299
	        window.parent.CloseDialog();
		}
		else
		{
			Alert(resources_NoRowsSelected);
		}
      }
	else
	{
	    if(selectedRows.length > 0) {
	    	var names = '';
	        var ids = '';
	        var isContacts = '';
	        var isGroups = '';
	//      var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
	        var isCC = GetQueryString('isCarbon', "") == "true";
	        
	//        window.parent.parent.frames[GetQueryString('FrameName')].ClearMultiSelect(GetQueryString('DivName'));
	//        $('#' + GetQueryString('FrameName')).contents().find('#' + GetQueryString('DivName') + ' div').remove();
	//        
	//        window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).html = '';
	//        
	    	var currentObj = table.rows('.selected').data();
	    	
	    	for(var i=0;i<currentObj.length;i++)
	    	{
	    		  if (ids == '') {
	                  ids = currentObj[0].GCTID; //Store[SelectedIndex[i]].GctId;
	                  names = currentObj[0].FULLNAME;
	                  isContacts = currentObj[0].ISCONTACT;
	                  isGroups = currentObj[0].FORGOUPING;//MHA
	              } else {
	                  ids = ids + ',' + currentObj[i].GCTID; 
	                  names = names + '/' + currentObj[i].FULLNAME;
	                  isContacts = isContacts + '/' + currentObj[i].ISCONTACT;;//MHA
	                  isGroups = isGroups + '/' + currentObj[i].FORGOUPING;//MHA
	              }	
	//    		  window.parent.parent.frames[GetQueryString('FrameName')].writediv(currentObj[0].Name, currentObj[0].GctId, GetQueryString('DivName'), GetQueryString('ValueField'), GetQueryString('Prefix'));
	    		
	    	}
	    	window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = ids;
	        window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = names;
	 	
	        if(isCC)//MHA
	        {
	        	window.parent.parent.frames[GetQueryString('FrameName')].document.getElementById('CarbonCopyIsContactHidden').value = isContacts;
	    	}
	        window.parent.CloseDialog();
	    }
	    else
	    {
	    	Alert(resources_NoRowsSelected);
	    }
	}
}

function Delete() {
	var table  = document.getElementById("grid_ifr").contentWindow.table;
	var selectedRows = table.rows('.selected').data();
	
	if (selectedRows.length > 0) 
	{
		ShowConfirmation(resources_DeleteFavorites, resources_DeleteFavoritesConfirmation, function () {
			
			var favoritesGridList = [];
//			console.log("selectedRows >> "+JSON.stringify(selectedRows));
		    
		    for (var i = 0; i < selectedRows.length; i++) 
		    {
		        favoritesGridList.push({ gctId:selectedRows[i].GCTID , type: selectedRows[i].TYPE });
		    }
		    
		    favoritesGridList = '{"favoritesGridList":'+JSON.stringify(favoritesGridList)+'}';
		    
		    var formData = {"token":$("#TokenHidden").val(),
					"favoritesGridList":favoritesGridList};
			
			$.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'DeleteFavorite',//&token=' + document.getElementById("TokenHidden").value+'&type=' + data.TYPE + '&gctId=' + data.GCTID,
	            data:formData,
	            cache: false
	        }).then(function (data) {
	        	Alert(resources_DeletedSuccessfully);
	        	GetFavorites();
	        }).fail(function (xhr) {
	            Alert(resources_CallFailed);
	        });
			}, null, true);
	}
	else
	{
		Alert(resources_NoRowsSelected);
	}
}
    
function AddToFavorites() {
	var isCC = GetQueryString('isCarbon', "") == "true";
    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    
    var favoritesGridList = [];
    if (checked_ids.length > 0) {
    	ShowConfirmation(resources_AddToFavorites, resources_AddToFavoritesConfirmation, function () { 
    		
    	    for (var i = 0; i < checked_ids.length; i++) {
    	        var currentObj = null;
    	        if (isDelegationSelection) {
    	            currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i].split('_')[1]; });
    	        } else  
    	    	{
    	            currentObj = $.grep(Store, function (e) {
    	            	if(e.IsContact== "true")
    		        	{ 
    		        		 return e.GctId == checked_ids[i].split('_')[1]; 
    		         	}else
    		    		{
    		    			return e.GctId == checked_ids[i];
    		    		}  
    	    	    });
    	        }
    	        
    	        favoritesGridList.push({ gctId:currentObj[0].GctId , type: currentObj[0].Type });
    	    }
    		
    	    favoritesGridList ='{"favoritesGridList":'+JSON.stringify(favoritesGridList)+'}';
    	    
    	    var formData = {"token":$("#TokenHidden").val(),
    	    			"favoritesGridList":favoritesGridList};
    	    
    	    			
	       $.ajax({//CTSC?C=
                url: document.getElementById("ActionsUrlHidden").value + 'AddToFavorites',
                data:formData,
                type:"POST",
                cache: false
            }).then(function (data) {
            	Alert(resources_AddedSuccessfully);
            	GetFavorites();
            }).fail(function (xhr) {
                Alert(resources_CallFailed);
            });
	       
    	}, null, true);
            

    } else {
        Alert(resources_NoRowsSelected);
    }
}

function SaveRanks(element) {
    debugger;
    var table  = document.getElementById("grid_ifr").contentWindow.table;
    var selectedRows = table.rows('.selected').data();
    currentRow =	document.getElementById("grid_ifr").contentWindow.table.row($(element.parentElement.parentElement));
    for (var i = 0; i < selectedRows.length; i++) 
    {
    	favoritesGridListRank.push({ favoritename:selectedRows[i].FAVORITE_NAME , rank: $(element).val()});
    	break;
    }
  }
function SaveRank()
{
window.parent.ShowMask();
debugger;
var data = {};
data.favoritelist = favoritesGridListRank;
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'saverank',   
		data:JSON.stringify(data),
		type:"POST",
		async: false,
		dataType    : 'json', // what type of data do we expect back from the server
        encode          : true,
        contentType: 'application/json; charset=utf-8' 
	}).then(function (result) {
		setTimeout(function(){
			window.parent.HideMask();
		},500);
	}).fail(function (xhr) {
	});	
}