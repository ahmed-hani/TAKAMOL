var Store = [];
var SelectedIndex;
var selectedInexes = [];
$('#DocumentIdHidden').val(GetQueryString('DocumentId'));

$(document).ready(function () {
    $('#PageNumber').change(function () {
        Search();
    });
    BuildGridHeader();

    $('#SearchInput').keypress(function (e) {
        var key = e.which;
        if (key == 13)  // the enter key code
        {
            Search();
            return false;
        }
    });

    setTimeout(function () { $("#SearchInput").focus(); }, 300);
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&fromWhere=searchLinkedMail'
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
        
        var where = "FOLDER_ID <> '"+$("#DocumentIdHidden").val()+"' and (LOWER(LABEL) like LOWER( '%" + $("#SearchInput").val() +"%' )" ;
        where+= " OR LOWER(REFERENCE_NUMBER) LIKE LOWER( '%" + $("#SearchInput").val() +"%'))";
        where+= " and STATUS IN ('Closed') and TYPE='Meeting' ";
        where+= " and (TRANSFER_FROM = '"+$("#ContactGcIdHidden").val()+"' or TRANSFER_TO = '"+$("#ContactGcIdHidden").val()+"') ";
       // where+= " and (TRANSFER_TO = '"+$("#TokenHidden").val()+"')";
        document.getElementById('grid_ifr').name=where;
        url = "GetMMSRecords?Template=apps/mmsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_MEETING_TRANSFER_"+LanguageHidden+"&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere=LinkedSearch&auditOperation=linkedmailsearchwithpaging&disableHeaderWhere=true";
        document.getElementById("grid_ifr").src=url;
        window.parent.HideMask();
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
            for(var i =0 ; i< selected.length ; i++)
        	{
            	linkedDocIds.push(selected[i].FOLDER_ID)
        	}
            var postedData = JSON.stringify({
                token: $("#TokenHidden").val(),
                currentDocumentId: $("#DocumentIdHidden").val(),
                linkedDocumentIds: linkedDocIds,
                delegateFor: GetQueryString("delegateId")
            });
            $.ajax({
                url: url,
                type: "POST",
                data: {"data": postedData},
                dataType: "json",
                processData: true
            }).then(function (result) {
            	window.parent.HideMask();
              window.parent.CloseDialog();
              var frame = window.parent.document.getElementById('ifr_LinkedMailsTab');
              frame.src = frame.src;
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
    BuildGridHeader();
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
/**/
