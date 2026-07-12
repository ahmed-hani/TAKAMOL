var Store = [];
var SelectedIndex = [];

$(document).ready(function () { 
    $('#AddStructureLi').hide();
    document.getElementById("isInternal").value=GetQueryString("isInternal", '');
    document.getElementById("isMulti").value=GetQueryString("Multi", '');
    document.getElementById("inputid").value=GetQueryString("inputid", '');
    if(document.getElementById("isInternal").value == "true")
	{
    	InternalStructure();
	}
    else
	{
    	 ExternalSrtucture();
	}
	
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
            $('#jstreeAddressBook').jstree(true).search(v);
        }, 250);
    });
    $('#form1').show();
});

function BuildCurrentStructureContactsTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getstructurecontacts&token=' + document.getElementById("TokenHidden").value,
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
        var isMulti = false;
        if (document.getElementById("isMulti") == "true") {
            isMulti = true;
        }
        LoadTree(data, false, isMulti, true);

    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function InternalStructure() { 
	debugger;
    var isDelegationSelection =false;// ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (isDelegationSelection) {
        var structureGctId = GetQueryString("structureGctId", "");
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts&structureGctId=' + structureGctId,
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (document.getElementById("isMulti") == "true") {
                isMulti = true;
            }
            LoadTree(data, isDelegationSelection, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    } else {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts&IsInternal=true&token=123',
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (GetQueryString('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, false, isMulti, false);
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
	var isCC = GetQueryString('isCarbon', "") == "true";
    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (checked_ids.length > 0) {
        if (GetQueryString('Multi') == 'true') {
            var names = '';
            var ids = '';
            var isContacts = '';
           window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].ClearMultiSelect(GetQueryString('DivName'));
            $('#' + GetQueryString('FrameName')).contents().find('#' + GetQueryString('DivName') + ' div').remove();
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).html = '';
            //JMS -- 2017-01-03_15-29-49
            var existingIds =  window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).childNodes;
            for (var i = 0; i < checked_ids.length; i++) {
            	
                var currentObj = null;
                if (isDelegationSelection) {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                } else {
                	if(checked_ids[i].indexOf("_")!=-1)//in case user is selected
                		currentObj = $.grep(Store, function (e) { return e.Id == checked_ids[i]; });
                	else
                		currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                }
                if (ids == '') {
//                    ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
                    ids = currentObj[0].Id; //Store[SelectedIndex[i]].GctId;
                    names = currentObj[0].Name;
                    isContacts = currentObj[0].IsContact;//MHA
                } else {
//                    ids = ids + ',' + currentObj[0].GctId;
                    ids = ids + ',' + currentObj[0].Id;
                    names = names + '/' + currentObj[0].Name;
                    isContacts = isContacts + '/' + currentObj[0].IsContact;//MHA
                }
                window.parent.frames['ifr_AttributesTab'].writedivfromAddressBook(currentObj[0].Name, currentObj[0].Id, GetQueryString('TextField'), GetQueryString('ValueField'), GetQueryString('Prefix'),GetQueryString('FrameName'));
            }
            var checkedIds = ids.split(",");
            for(var j=0;j<existingIds.length;j++){
                if(existingIds[j] !=undefined && existingIds[j] !='' && existingIds[j]!='undefined' && existingIds[j] != null){
                    var spanId = existingIds[j].id;
                    if (checkedIds.indexOf(spanId) == -1) {
                        window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).childNodes[j].remove();
                    }
                }
            }
            // mfd - issue m270 <-
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = ids;
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('FieldName')+'_real').value = ids;
            //window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).innerHTML = names;
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById('IsContactHidden').value = isContacts;
            if(isCC)//MHA
            { 
            }
        } else {
            var currentObj = null;
            if (isDelegationSelection) {
                currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
            } else {
                currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
            }
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = currentObj[0].GctId;
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('FieldName')+'_real').value = currentObj[0].GctId;
            window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = currentObj[0].Name;
            if (GetQueryString('DivName') != '' && GetQueryString('DivName') != null) {
            	if(GetQueryString('DivName') != GetQueryString('ValueField')) 
            	{
            		window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).value = currentObj[0].Name;
            	}
            }
            
            if (GetQueryString('isDelegation', '') !== "") {
                window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].SelectedContactName = currentObj[0].Name;
            }

        }
        window.parent.CloseDialog();
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function Submit()
{
	
	var inputId = document.getElementById("inputid").value;
	
	 var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    if (checked_ids.length > 0) 
	{
    	 if (document.getElementById("isMulti").value == "true")
    	 {
    		 for(var j=0 ; j< checked_ids.length;j++)
			 {
    			 currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[j]; });
        		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).append("<option selected value='"+currentObj[0].GctId+"'>"+currentObj[0].Name+"</option>");
			 }
    		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).trigger('change.select2');
    	 }
    	 else
		 {
    		 currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
    		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).append("<option selected value='"+currentObj[0].GctId+"'>"+currentObj[0].Name+"</option>");
    		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).trigger('change.select2');
		 }
    	
    	debugger;
    	 
//    	 window.parent.frames['ifr_BarcodeTab'].$("#SingleEntityInput_Miled").append('<option selected value="10545">إدارة الإستثمار وتنمية الموارد - 10545</option>');
//		 window.parent.frames['ifr_BarcodeTab'].$("SingleEntityInput_Miled").trigger('change.select2');
		 window.parent.CloseDialog();
	}
    else 
    {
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
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        // $('#' + id).jstree("open_all");
        $('#' + id).jstree(true).open_node(-1);
    }).bind("select_node.jstree", function (event, data) {
        if (data.node.parent != '#') {

        }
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

 
}

function LoadTree(data, isDelegationSelection, isMulti, isExternal) {
	debugger
    var arrayCollection = [];// [{ "id": -1, "parent": "#", "text": resources_AddressBook, "icon": '', "data": '' }];
    var categories = [];
    var gctIds = [];
    if (!isMulti) {
        $("#jstreeAddressBookAll").hide();
    }
//    if (window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != '' && window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != null) {
//        gctIds = window.parent.frames['ifr_AttributesTab'].frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value.toString().split(',');
//    }
    for (var i = 0; i < data.length; i++) {
        var isShow = true;
        var iconNode = "apps/ctsc/images/Resources/organisation.png";
        if (isExternal) {
            iconNode = "apps/ctsc/images/Resources/organisation.png";
        }

        if (GetQueryString("DocumentCategoryId",'', parent.window.location.href) == 'Outgoing' && isMulti == true) {
        	if(data[i].IsContact =="true")
        		if(GetQueryString("isCarbon") == "false")
        			isShow = false;
        } 
        else 
        {
	        if (data[i].IsContact== "true" && GetQueryString('ShowContact') != "true") 
		        {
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
            var parents = $.grep(data, function (e) { return (e.GctId == data[i].ParentId && !e.ForGrouping); });
            if (parents.length == 0) {
                isShow = false;
            }
        }
        if (isShow && (!isDelegationSelection || (isDelegationSelection && data[i].GctId != parseInt(document.getElementById("ContactGcIdHidden").value)))) {
            if (data[i].IsContact == "true") {
                iconNode = "apps/ctsc/images/Resources/business-contact.png";
            }
            var newObj = null;
            var stateNode = { "selected": false };
            if (ContactAlreadySelected(data[i].Id, gctIds)) {
                stateNode = { "selected": true };
            }
            if(data[i].Disabled == "true")
        	{
            	stateNode = { "disabled": true };
        	}
            
            var idTree = data[i].Id;
            /*mfd - issue m444 ->
			if( data[i].Id.indexOf("_") == -1)
        	{
            	idTree = data[i].GctId;
        	}*/
			if( data[i].Id.indexOf("_") != -1){
                if((data[i].Id.replace("_", "")).match(/^[0-9]+$/) == null){
                    idTree = data[i].GctId;
                }
            }else{
                idTree = data[i].GctId;
            }
			
			var nameAR = data[i].FullNameAr;
            var nameEN = data[i].FullName;
            if(data[i].roleNumber != null)
        	{
            	nameAR = nameAR+" - "+data[i].roleNumber;
            	nameEN = nameEN+" - "+data[i].roleNumber;
        	}
            
            if (isDelegationSelection) {
                newObj = { "id": data[i].GctId, "parent": '#', "text": ((calendarLanguage.toLowerCase() == "ar") ? nameAR : nameEN), "icon": "apps/ctsc/images/Resources/business-contact.png", "data": JSON.stringify(data[i]), "state": stateNode };
            } else {
                newObj = { "id": data[i].GctId, "parent": ((data[i].ParentId == null) ? "#" : data[i].ParentId), "text": ((calendarLanguage.toLowerCase() == "ar") ? nameAR : nameEN), "icon": iconNode, "data": JSON.stringify(data[i]), "state": stateNode };
            }
            Store.push({
                Id: data[i].Id,
                GctId: data[i].GctId,
                Name: ((calendarLanguage.toLowerCase() == "ar") ? data[i].FullNameAr : data[i].FullName),
                IsContact: data[i].IsContact,
                Type: '',
                Code: data[i].Code
            });
            arrayCollection.push(newObj);
        }
    }
    CreateTree("jstreeAddressBook", arrayCollection, isMulti);
}
var checkedAll = false;
function SelectAllTreeNode() {
    if (!checkedAll) {
        checkedAll = true;
        $("#jstreeAddressBook").jstree("check_all");
        $("#wholeRowAll").addClass("jstree-wholerow-clicked");
        $("#anchorAll").addClass("jstree-clicked");
//        $("#AllChk").attr("selected", "true");
        getAllSelectedNodesText($("#jstreeAddressBook"));
    } else {
        checkedAll = false;
        $("#jstreeAddressBook").jstree("uncheck_all");
        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
        $("#anchorAll").removeClass("jstree-clicked");
        $("#AllChk").attr("selected", "false");
    }

}

function getAllSelectedNodesText(jsTree) {
	   var selectedNodes = jsTree.jstree("get_selected"); 
	   // mfd - issue m450
	   // mfd - issue m518
	   //$("#jstreeAddressBook").jstree("uncheck_all");
	   $.each(selectedNodes, function (i, nodeId) {
	       var node = jsTree.jstree("get_node", nodeId);
	       if(node.state.disabled)
    	   {
	    	   node.state.selected = false;
    	   }else
		   {
    		   // mfd - issue m487
    		   // mfd - issue m518
    		   //$("#jstreeAddressBook").jstree().select_node("#"+nodeId);
    		   node.state.selected = true;
    		   // mfd - issue m450
    		   //$("#jstreeAddressBook").jstree("check_node","#"+nodeId);
		   }
	   });
	}

//daf
function CreateNew() {
    var url = showPage + 'Templates/AddExternalStructureForm.html&UseFM=yes';
    OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), 400, resources_AddExternalStructure, false, false);
}
