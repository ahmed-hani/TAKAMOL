﻿var Store = [];
var SelectedIndex;
var selectedInexes = [];
$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$('#isLink').val(GetQueryString('isLink'));

$(document).ready(function () {
	setDefaultHijriYear();
    $('#PageNumber').change(function () {
        Search();
    });
    //BuildGridHeader();

    $('#SearchInput').keypress(function (e) {
        var key = e.which;
        if (key == 13)  // the enter key code
        {
            Search();
            return false;
        }
    });
    
    var categories = [];
    categories.push({ id: '0', text: " ", selected: true });
    categories.push({ id: '1', text: resources_Incoming});
    categories.push({ id: '2', text:resources_Internal });
    categories.push({ id: '3', text: resources_outgoing });

    $('#CategoryInput').select2({
        data: categories
    });
    
    setTimeout(function () { $("#SearchInput").focus(); }, 300);
    var fromWhere = '';
    if($("#isLink").val() == '1'){fromWhere = 'searchLinkedMail';}
//    else{fromWhere = 'searchIcharaMail';}
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&fromWhere='+fromWhere
    }).then(function () {
    }).fail(function () {
    });
});


function CheckIfDocExistInStore(docId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].DocumentId == docId) {
            return true;
        }
    }
    return false;
}

function Search() {
	var LanguageHidden = $("#LanguageHidden").val();
    if (document.getElementById("SearchInput").value != '') {
    	if (document.getElementById("SearchInputYear").value != '') {
        //window.parent.ShowMask();
        SelectedIndex = null;
        Store = [];
        var url = document.getElementById("ActionsUrlHidden").value + 'LinkedMailSearchWihtPaging';
        var data = JSON.stringify({
            token: $("#TokenHidden").val(),
            documentId: $("#DocumentIdHidden").val(),
            filter: $("#SearchInput").val(),
            recordNumber: 0,
            pageSize: 501
        });
        var ctsMaxUserPrivacy = $("#ctsMaxUserPrivacy").val();
        var where = " dkey in ( select t.folder_id from cts_transfer t join csfolder f on t.folder_id = f.dkey where t.FOLDER_ID <> '"+$("#DocumentIdHidden").val()+"' and f.year = '"+$("#SearchInputYear").val()+"'   and  ((f.REFERENCE_NUMBER = '" + $("#SearchInputYear").val() + "/" + $("#SearchInput").val() +"') OR (f.REFERENCE_NUMBER = '"+$("#SearchInput").val()+"' and f.YEAR = "+$("#SearchInputYear").val()+"))  " ;

        if ($('#CategoryInput').select2().val() != null && $('#CategoryInput').select2().val().trim() != '' && $('#CategoryInput').select2().val() != '0') {
        	
        	var categoryType = '5';
        	if($('#CategoryInput').select2().val() == '1')
        		categoryType = 'Incoming';
        	else if($('#CategoryInput').select2().val() == '2')
        			categoryType = 'Internal';
        	else if($('#CategoryInput').select2().val() == '3')
        		categoryType = 'Outgoing';
        	
            if (where != '') {
                where += " and  f.TYPE ='" + categoryType + "'";
            } else {
                where = " f.TYPE ='" + categoryType + "'";
            }
        }
        
        //      var where = " dkey in ( select folder_id from cts_folder_transfer where FOLDER_ID <> '"+$("#DocumentIdHidden").val()+"' and  REFERENCE_NUMBER like '%" + $("#SearchInput").val() +"%' " ;
//      		"" +
//      		"" +
//      		" (LOWER(LABEL) like LOWER( '%" + $("#SearchInput").val() +"%' )" ;
//      where+= " OR LOWER(REFERENCE_NUMBER) LIKE LOWER( '%" + $("#SearchInput").val() +"%'))";
      //where+= " and TRANSFER_STATUS like 'Inbox'";
      // where+= " and (TRANSFER_TO = '"+$("#TokenHidden").val()+"')";
      var fromWhere = '';
      if($("#isLink").val() == '1')
      {
      	var ctsActiveUser = $("#ctsActiveUser").val();
 
      	var ctsDepartment = $("#ctsDepartment").val();
      	var accessAll = $("#accessAll").val();
       	var tasded_all = $("#tasded_all").val();
      	where+= " and t.transfer_type = 'TO' " ;
      	if(tasded_all != '1')
      	{
      	if(accessAll != '1')
      	{
      		where+= " and (t.TRANSFER_TO_DEPT in("+ctsDepartment+") or ( t.TRANSFER_FROM_DEPT in ("+ctsDepartment +") and  t.TRANSFER_TO is null)) ";
      	}
    	
      	
      	
      		where+= " and to_date(f.CREATION_DATE,'dd/MM/yyyy') <= (select to_date(CREATION_DATE,'dd/MM/yyyy') from csfolder where dkey = '"+$("#DocumentIdHidden").val()+"') ";
      	}	
      }
      where+= " )";
      debugger; 
      document.getElementById('grid_ifr').name=where;
        //in order to get all correspondances in ihara and not adding final filter from java  //CTS_FOLDER_TRANSFER_"+LanguageHidden+"
        //url = "GetCTSRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CSFOLDER&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere="+fromWhere+"&auditOperation=linkedmailsearchwithpaging&disableHeaderWhere=true";
		url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=LINKED_SEARCH&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere="+fromWhere+"&auditOperation=linkedmailsearchwithpaging&disableHeaderWhere=true";

        document.getElementById("grid_ifr").src=url;
        window.parent.HideMask();
    	}
    	else
    	{
    		Alert(resources_fillYear);
    	}
    } else {
        Alert(resources_FillSearchCriteria);
    }
}

//var clickedAdd = false;
function Add() 
{
	var table = document.getElementById("grid_ifr").contentWindow.table;
	var selected = table.rows('.selected').data();
	
    if (selected.length > 0) 
    {
            window.parent.ShowMask();
            var url = document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail';
            linkedDocIds = [];
            linkedTransferIds = [];
//            linkedTransferIds.push(0)
            for(var i =0 ; i< selected.length ; i++)
        	{
            	linkedDocIds.push(selected[i].DKEY)
            	linkedTransferIds.push(selected[i].TRANSFER_ID)
        	}
            var postedData = JSON.stringify({
                token: $("#TokenHidden").val(),
                currentDocumentId: $("#DocumentIdHidden").val(),
                isLink: $("#isLink").val(),
                linkedDocumentIds: linkedDocIds,
                linkedTransferIds: linkedTransferIds,
                
                delegateFor: GetQueryString("delegateId")
            });
            $.ajax({
                url: url,
                type: "POST",
                data: {"data": postedData},
                dataType: "json",
                processData: true
            }).then(function (result) {
            	if(result.AddLinkedMail == true)
            	{
            		window.parent.HideMask();
    	              window.parent.CloseDialog();
    	              
    	              if(GetQueryString('isLink') == '1'){
    	              	var frame = window.parent.document.getElementById('ifr_LinkedMailsTab');
    	              }
    	              else{
    	        	    var frame = window.parent.document.getElementById('ifr_IcharaMailsTab');
    	              }
    	              frame.src = frame.src;
            	}
            	else
            	{
            		window.parent.HideMask();
            		Alert(resources_documentNotAccepted);
            	}
            	  
            }).fail(function (result) {
                Alert(resources_CallFailed);
            });

    } 
    else 
    {
        Alert(resources_NoRowsSelected);
    }
}

/**/
function Clear() {
    $('#SearchInput').val('');
    selectedInexes = [];
    $('#table').html('');
   // BuildGridHeader();
}

function ValidateCheckboxes(obj) {
    var allChecked = true;
    var allUnchecked = true;
    selectedInexes = [];
    $(".SearchLinkedMailCheckbox").each(function () {
        if (!$(this).is(":checked")) {
            $(this).parent().parent().removeClass("active");
            allChecked = false;
            $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", true);
        }
        if ($(this).is(":checked")) {
            $(this).parent().parent().addClass("active");
            allUnchecked = false;
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        }
    });
    if (allChecked) {
        $(".SearchLinkedMailCheckbox").addClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", true);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
    if (allUnchecked) {
        $(".SearchLinkedMailCheckbox").removeClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", false);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
}

function CheckAllCtrl(obj) {
    selectedInexes = [];
    if ($(obj).is(':checked')) {
        $(".SearchLinkedMailCheckbox").prop("checked", true);
        $('#table tbody tr').addClass("active");
        $(".SearchLinkedMailCheckbox").each(function () {
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        });
    }
    else {
        $(".SearchLinkedMailCheckbox").prop("checked", false);
        $('#table tbody tr').removeClass("active");

    }
}

function setDefaultHijriYear(){
    var currentDateS = new Date();
    var day = currentDateS.getDate();
    var month = currentDateS.getMonth();
    var year = currentDateS.getFullYear();
    var hijriss = gregorianHijriConvert(day, month+1, year);
    searchYear = hijriss.year;
    $("#SearchInputYear").val(hijriss.year);
}
/**/
