//bea - issue m309 ->
// mfd - issue m375
//if(sessionStorage.isResponsive == "1"){
var checkAll = GetQueryString('checkAll');
if(sessionStorage.isResponsive == "1" && navigator.platform=="iPhone"){
	var winWidth = $(window).width();
	$('body').css('width', winWidth + 'px');
}
//bea - issue m309 <-
var Store = [];
var SelectedIndex;
var selectedInexes = [];
var dateIndexes = [];
var fieldIndexes = [];
var table; //datatable
var dbName = "";
var tableName = "";

var Where ="${Where}";
var readyOnly = "${readOnly}";
if(parent.document.getElementById('grid_ifr')!=null)
{
	Where = parent.document.getElementById('grid_ifr').name;
}

var fromWhere = "${fromWhere}";
var auditOperation = "${auditOperation}";
var auditToken = "${auditToken}";
var nodeId = "${NodeId}";

var textAlign = "${se.language}" == "EN" ? "left" : "right";
var totalDataTableRecords = "";
var searchFields          = "";
var additionalWhere       = "";
var filterText = "";
var allFilter = true;
var readFilter = false;
var newFilter = false;
var CCedFilter = false;
var overDueFilter = false;
var IsFollowup = false;
//bea - issue m255
var transferFromColumnId = -1;

$("#searchfield").keypress(function(event){

    if (event.keyCode === 10 || event.keyCode === 13){
        event.preventDefault();
    SearchFields();
    }

  });
$(document).ready(function () {

	$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
	$('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'));
	$('#DelegatedDeptIdHidden').val(GetQueryString('delegationDeptId'));
	$("#NodeIdHidden").val(GetQueryString('NodeId'));
	$("#TokenHidden").val("${se.ctsUserId}"); 
	$("#ActionsUrlHidden").val('CTSC?C='); 
	$("#ContactGcIdHidden").val("${se.ctsUserId}");
	$("#ContactNameHidden").val("${se.ctsUserFullName}");
	$("#RecallNotificationHidden").val("True");	
	
	var hideMainMenu = "${hideToolbar}";
//	if(hideMainMenu == "true")
//	{
		BuildDataTable();
//	}
//	else
//	{
//		FillHiddenValues();
//	}
});



/**
 * bea - issue m306
 * isResponsive()
 * By resolving issue m310 this function is useless
 */
function isResponsive()
{
	var winWidth = $(window).width();//screen.width;//
	if (typeof (winWidth) == 'number') {
		if (winWidth < 769) {
			return true;
		}
	}
	return false;
}
/**
 * bea - issue m306
 * showDataTableResponsiveActionsMenu()
 */
function showDataTableResponsiveActionsMenu()
{
	debugger
	//mfd - issue m413
	// skl - issue m374
	//if(fromWhere!= "LinkedSearch"){
	if(fromWhere!= "LinkedSearch" && ((GetQueryString('nodeText')!="Completed%20" && GetQueryString('folderView')=="FOLLOWUP_USERS_VIEW")||GetQueryString('folderView')!="FOLLOWUP_USERS_VIEW")){
		//bea - issue m344 ->
		$('#tb_Actions').addClass("correspondence_dt_actions");
		//bea - issue m344 <-
		$('#tb_Actions').hide();
		// mfd - issue m392
		if($("#actionsToggleIcon").length==0){
			var actionsToggleIcon = "<img id='actionsToggleIcon' src='apps/ctsc/images/Resources/GreyBars.svg'>";
			$("#GridControlDiv").prepend($(actionsToggleIcon));
			$("#actionsToggleIcon").click(function(){
				if($('#tb_Actions').is(":visible")){
					$('#tb_Actions').slideUp();
				}else{
					$('#tb_Actions').slideDown();
				}
			});
			$('#searchfield').prependTo("#GridControlDiv");
		}// mfd - issue m392
	//mfd - issue m413
	}
}

//bea - issue m310 ->
if(sessionStorage.isResponsive == "1"){
	showDataTableResponsiveActionsMenu();
}


var sameItemClick;
function BuildDataTable()
{
	debugger
	var rows_selected = [];
	var columnsCust = [];
	var columnDef = [];
	if(nodeId == "")
	{
	tableName = "${TableName}";
	DBName = "${DBName}";
	}
	else
	{
		tableName = "000";
		DBName = "000";
	}
	
	 fillColumns(columnsCust,columnDef);
	  //LEL  No arrows should appear at the initial load of the grid, and at the thrid time of sorting it should hide the arrows. Only 1 arrow appears after sorting and the arrow that appears is vertically aligned with the text
	  $.fn.dataTable.defaults.column.asSorting = ['desc', 'asc', ''];

    //Create the datatable after finish of creating the table above
	table = $('#MailDataTable').DataTable({
			'bJQueryUI'	:true,
	        "processing": true,
	        "serverSide": true,
			"deferRender": true,
	         "ajax": {
	             "url": "GetCTSRecords",
	             "type":"POST",
	             "data": function ( d ) {
	               return $.extend( {}, d, {
	                 /*"DBName"                : DBName,
	                 "TableName"             : tableName,*/
	            	   "NodeName"             	 : GetQueryString('NodeName'),
	                 "Where"         		 : Where,
		             "OrderBy"     			 : "${OrderBy}",
		             "JSONCTS"				 : "true",
		             "Count"       			 : "no",
		             "FieldList"   			 : "min",
		             "totalDataTableRecords" : totalDataTableRecords,
		             "iconsToDisplay"        : "${iconsToDisplay}",
		             "additionalFilter"		 : searchFields,
		             "additionalWhere"       : additionalWhere,
		             "DocCount"	        	 : "${DocCount}",
		             "LinkType" 			 : "both",
		             "auditOperation" 		 : auditOperation,
		             "auditToken" 		     : auditToken,
		             "fromWhere"             :fromWhere
	               } );
	             }
	         },
	         "scrollX": true,
	         //"bSort":true,
//	         "responsive": true,
//            "scrollY": "70vh",
            "scrollCollapse": true,
            "iDisplayLength": 20,
            createdRow: function (row, data, index) {
            },
            "lengthMenu": [10,20, 25, 50, 75, 100],
            "blength":true,
//            "bLengthChange": false,
            "pagingType": "input",
	        "language": {
	            "sSearch": " " + "${tr.Search}" + " ",
	            "zeroRecords": "${tr.NoMatchFound}",
	            "info": "_START_ "+"${tr.to}" + " _END_ " + "${tr.Items} " +"${tr.of}" +" _TOTAL_ ",
	            "infoFiltered": "${tr.of}" + " _TOTAL_ " + "${tr.Items}",
	            "sLengthMenu": " _MENU_ ",
	            "infoEmpty": "${tr.NoEntries}",
	            "sEmptyTable": "${tr.TableIsEmpty}",
	            "sProcessing": "<img src='apps/ctsc/images/Resources/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
	            oPaginate: {
	                "sFirst": "",
	                "sLast": "",
	                "sNext": "",
	                "sPrevious": ""
	            }
	        }, 
             "bAutoWidth": false,
            "initComplete":function(settings,json){
	      	  $("#DataTable_wrapper .Header th > div > span").each(function(index ){
	    		  if($(this).parent().text()!="")
	    			  $(this).addClass("icon");
	    		});
	      	$('.paginate_page').text(resources_Page+" ");
	      	$('.paginate_of').text($('.paginate_of').text().replace( /of/gi,resources_Of));
	      	
           	 addToolTips();
             totalDataTableRecords = json.totalDataTableRecords;
             $("#dataTableHeader1").css("opacity","1");
            },
        	columns: columnsCust,
            columnDefs: columnDef
            ,deferRender: true
           , dom: '<"top">rt<"bottom">ilBp<"clear">'
            ,buttons: [
                  ]
	   });
	if(readyOnly != "true")
	{
//		$("#MailDataTable").on("dblclick", "tr", function() {
//			//bea - issue m502 ->
//			/*
//			//bea - issue m432
//			var noneCorrespondenceTables = ['CTS_BOOKMARKS', 'CTS_ATTACHMENT_TAG', 'CTS_USER_ROLE_FAVORITE_VIEW', 'CTS_TRANSFER_PRIORITY', 'CTS_TRANSFER_PURPOSE', 'CSUSERROLEVIEW'];
//			if ( noneCorrespondenceTables.indexOf('${TableName}') > -1 )
//			{
//				return;
//			}
//			/*
//			//mfd - issue m298
//			//bea - 118, 115
//			//if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG"){
//			if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG" || "${TableName}" == "CTS_USER_ROLE_FAVORITE_VIEW"){		
//				return;
//			}
//			*/
//			if ( !isCorrespondenceTable('${TableName}') )
//			{
//				return;
//			}
//			//bea - issue m502 <-
//		    var selectedRow = table.rows('.selected').data();;
//		    var data = selectedRow[0];
//		    OpenSelected(data);
//		});
	}
	
	 $('#MailDataTable').on('mousedown', 'tbody td, thead th:first-child', function (e) {
	        if (!$(this).children().is("input[type='checkbox']")) {
	            $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
	            $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
	            $(this).parent().find('input[type="checkbox"]').trigger('click');
}//SAUUPDATE260218
	            if ($("#PreviewDiv").length > 0) {
	                var $row = $(this).closest('tr');
	                var data = table.row($row).data();
	                if (data != "undefined" && data != null) {

                        sameItemClick = $(this).parent().closest('tr').hasClass('selected') && table.rows('.selected').data().length == 1;
                        if ($("#PreviewDiv").is(":visible") && !sameItemClick) {
                            LoadDocumentPreview(data, 1);
                        }
                        if (!$("#PreviewDiv").is(":visible")) {
                            firstClick = true;
                        }
                    }

                }
            //}//SAUUPDATE260218
        });
    
    
	 $('#SelectAllCheckBox').on('click', function (e) {
         if (this.checked) {
             $('#MailDataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
         } else {
             $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
         }
         // Prevent click event from propagating to parent
         e.stopPropagation();
     });
	 table.on('draw', function (a, b, c) {
	        table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
	            cell.innerHTML = "<input type='checkbox' style='border: 0px;' /><span class='RowNumber'>" + (i + 1 + b._iDisplayStart) + ".</span>";
	        });
	    });
	 table.on( 'init.dt', function () {
		 if(checkAll == "true"){
		    setTimeout(function () { $('#SelectAllCheckBox').trigger('click'); }, 500);
		 }
	 });
	   // Handle click on checkbox to set state of "Select all" control
		$('#MailDataTable tbody').on('click', 'input[type="checkbox"]', function (e){
			var $row = $(this).closest('tr');
			var data = table.row($row).data();
			$row.addClass('selected');
			var rowId = data[0];
			// Determine whether row ID is in the list of selected row IDs
			var index = $.inArray(rowId, rows_selected);
			// If checkbox is checked and row ID is not in list of selected row IDs
			if (this.checked && index === -1)
			{
				rows_selected.push(rowId);
				// Otherwise, if checkbox is not checked and row ID is in list of
				// selected row IDs
			}
			else if (!this.checked && index !== -1)
			{
				rows_selected.splice(index, 1);
			}
			if (this.checked)
			{
				$row.addClass('selected');
			}
			else
			{
				$row.removeClass('selected');
			}
//			updateSelectAllCheckBox();
			e.stopPropagation();
		});
}


function fillColumns(columnsCust,columnDef)
{
	debugger
	var iconCount = parseInt("${iconsToDisplay}");
	//bea - issue m255 ->
	var i = 0;
	//bea - issue m255 <-
	$("#MailDataTable th").each(function(index )
	{
		   if($(this).attr("DBField"))
		   {
			   var obj = {};
			   var columnName = $(this).attr("DBField");
			   //bea - issue m255 ->
			   if( columnName == 'TRANSFER_FROM')
			   {
				   transferFromColumnId = i-1;
			   }
			   i++;
			   //bea - issue m255 <-
			   if($(this).attr("dateIndex"))   
			   {
				   var index = $(this).attr("dateIndex");
				   dateIndexes.push(parseInt(index)+iconCount+1);
			   }
			   if($(this).attr("index"))   
			   {
				   var index = $(this).attr("index");
				   fieldIndexes.push(parseInt(index)+iconCount+1);
			   }
			   obj["data"] = columnName;
			 
			   columnsCust.push(obj);
		   }
		   else
		   {
			   if($(this).find('#SelectAllCheckBox').attr("id") == "SelectAllCheckBox")
			   {
				   var obj = {};
				   obj["data"] = "CHECKBOX";
				   columnsCust.push(obj);
			   }
		   }
		   $(this).attr("style","");
	});
	
	fillColumnDef(columnDef);
}

function fillColumnDef(columnDef)
{
	var obj = {'targets': 0,
	 			'searchable': false,
	 			'orderable': false,
	 			'className': 'dt-body-center checkBoxWidth',
	 			'render': function (data, type, full, meta)
	 			{
	 				return '<input type="checkbox" style="border: 0px;">';
	 			}
 			  };
	
	columnDef.push(obj);
	
	var iconCount = parseInt("${iconsToDisplay}");
	for(var i = 1 ;i<= iconCount ; i++)
	{
		obj = {};
		obj.targets = i;
		obj.searchable = false;
		obj.orderable = false;
		obj.className = 'MinimumImageColumnWidthIcon';
		obj.render = function(data , type , full,meta)
		{
			return displayStatusIcons(full, i );
		}
		columnDef.push(obj)
	
	}
	
	var columnsCount = parseInt("${columnsCount}");
	for(var j=0 ; j<dateIndexes.length;j++)
	{
		obj = {};
		obj.targets = dateIndexes[j];
		obj.searchable = false;
		obj.orderable = true;
//		includes(2)
		obj.className = 'MaximumColumnWidth';
		obj.render = function(data , type , full,meta)
		{
			return data;
		}
		columnDef.push(obj)
	
	}
	
//	for(var j=0 ; j<fieldIndexes.length;j++)
//	{
//		obj = {};
//		obj.targets = fieldIndexes[j];
//		obj.searchable = false;
//		obj.orderable = true;
//		obj.className = 'MinimumImageColumnWidth';
//		//bea - m255 ->
//		/*obj.render = function(data , type , full,meta)
//		{	
//			return data;
//		}*/
//		if(j == transferFromColumnId)	
//		{
//			obj.render = function(data , type , full,meta)
//			{
//				if (full.DELEGATE_FOR != "" )
//				{
//					data = full.TRANSFER_FROM + " " + resources_OnBehalfOf + " " + full.DELEGATE_FOR;
//				}
//				return data;
//			}
//		}
//		else{
//			obj.render = function(data , type , full,meta)
//			{	
//				return data;
//			}
//		}
//		//bea - m255 <-
//		columnDef.push(obj)
//	
//	}
	
}


function CheckIfDocExistInStore(docId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].DocumentId == docId) {
            return true;
        }
    }
    return false;
}



function Paging(number) {
    var recordCount = $('#PageNumber').val();
    var pageNumber = number * recordCount;
    $('#table tbody tr').each(function () {
        $(this).hide();
    });
    for (var z = pageNumber - recordCount; z < pageNumber ; z++) {
        if ($('#trbody_' + z).length > 0) {
            $('#trbody_' + z).show();
        }
    }
}

function Clear() {
    $('#SearchInput').val('');
    selectedInexes = [];
    $('#table').html('');
    BuildGridHeader();
}

function SearchFields()
{
	searchFields = document.getElementById("searchfield").value;
	if ($('#MailDataTable tbody tr').length > 0) 
  	{
  		  totalDataTableRecords = "";
          var table = $('#MailDataTable').DataTable();
          table.destroy();
      }
	
  	BuildDataTable();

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

function addbtn(dbname,tablename,extraparams)
{
	if(extraparams!="" && extraprams!=null){
		extraparams="&"+extraparms;
	}else{
		extraparams="";
	}
	
window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
					+ dbname + "&TableName=" + tablename + extraparams
					+ "&parentFrame=" + window.name, $(window.parent)
					.width(), $(window.parent).height(), "${tr.Add}",
			false, false, reloadGrid, window.name);
}


function updatebtn(dbname,tablename,extraparams){
	var dataSelected = table.rows('.selected').data();
}

//$('#MailDataTable input[type="checkbox"]').each(function() {
//	if (this.checked) {
//		var tableRowId = $(this).parent().parent().attr('id');
//		var tableDatas = $('#' + tableRowId)[0].children;
//		var recordKey = $(this).parent().parent().attr('UniqueKeyValue');
//		
//		var aRecord = {};
//		$(tableDatas).each(function() {
//			if ($(this).attr("DBFIELD") != undefined) {
//				var dbField = $(this).attr("DBFIELD");
//				var dbFieldValue = $(this).text();
//
//				if (dbField === "DKEY") {
//					choosenItems.push(dbFieldValue);
//				}
//				
//				if (dbField === "DKEY") {
//					aRecord.DKEY = dbFieldValue;
//				}
//
//				if (dbField === "TYPE") {
//					aRecord.TYPE = dbFieldValue;
//				}
//
//				if (dbField === "RECORDKEY") {
//					aRecord.RECORDKEY = dbFieldValue;
//				}
//
//				if (dbField === "TABLENAME") {
//					aRecord.TABLENAME = dbFieldValue;
//				}
//
//			}
//		});
//		allSelectedRecords.push(JSON.stringify(aRecord));
//	}
//
//});

function addToolTips()
{
	var tds=$("#MailDataTable td"); 
	tds.each(function(){
		if($(this).text()){
			$(this).attr("title",$(this).text());
//			if($(this).attr("title")){
//				$(this).attr("title",$(this).text());
//			}
//			$(this).html("<div style='max-width:40%;overflow:hidden;'>"+$(this).text()+"</div>");
//			$(this).css({overflow:"visible"});
		}
	});
}
var mode= $("#Mode").val();

function auditTrail(operation){
	
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&fromWhere=gdtFunctions&auditOperation=" + operation
    }).then(function () {
    }).fail(function () {
    });
}

/**
 * bea - issue 502
 * 
 */
function isCorrespondenceTable()
{
	//bea - issue m502
	var noneCorrespondenceTables = ['CTS_BOOKMARKS', 'CTS_ATTACHMENT_TAG', 'CTS_USER_ROLE_FAVORITE_VIEW', 'CTS_TRANSFER_PRIORITY', 'CTS_TRANSFER_PURPOSE', 'CSUSERROLEVIEW', 'CTS_PROBLEM', 'CTS_EXT_USER', 'CTS_DOCUMENT_CATEGORY', 'CTS_EXT_ORGANIZATION', 'CTS_GROUP_DETAILS_V', 'CTS_NOTIFICATIONS','CTS_USER_ROLE'];

	if ( noneCorrespondenceTables.indexOf(tableName) > -1 )
	{
		return false;
	}
	return true;
}
