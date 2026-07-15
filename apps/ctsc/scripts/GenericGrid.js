var table;
var hiddenIndexes = [];
var dateColumnIndexes = [];
var generalSearchIndexes = [];
var otherColumnsIndexes = [];
var delegatedContacts = [];
var IsFollowup = false;
if("${se.ctsShowHijri}" == "true")
	var calendarType = 'islamic'; 
else
	var calendarType = 'gregorian';

$(document).ready(function () {

/*    var methodName = document.getElementById("ActionsUrlHidden").value + "AddressBookAvailableContactsToDelegate";
    var data = JSON.stringify({
        token: $("#TokenHidden").val()
    });
    CallWebMethod(methodName, data, function (retVal) {
        delegatedContacts = retVal.AddressBookAvailableContactsToDelegateResult;
    }, function (fail) {
        alert('fail');
    });*/

});

function BuildDataGrid(columns, dataUrl, tableId) {
    var rows_selected = [];
    hiddenIndexes = [];
    dateColumnIndexes = [];
    generalSearchIndexes = [];
    otherColumnsIndexes = [];
    var isImageHidden = false;
    $.each(columns, function (index, value) {
        if (typeof (value.visible) != "undefined" && !value.visible) {
            hiddenIndexes.push(index);
        }
        if (typeof (value.searchable) != "undefined" && value.searchable) {
            generalSearchIndexes.push(index);
        }
        if (typeof (value.type) != "undefined" && value.type == "date") {
            dateColumnIndexes.push(index);
        } else {
            otherColumnsIndexes.push(index);
        }
    });
    isImageHidden = $.inArray(1, hiddenIndexes) > -1;
    if (isImageHidden) {
        hiddenIndexes.splice($.inArray(1, hiddenIndexes), 1);
    }
    table = $("#" + tableId).DataTable({
    	 "pagingType": "input",
	        "language": {
	            "sSearch": " " + "${tr.Search}" + " ",
	            "zeroRecords": "${tr.NoMatchingRecordsFound}",
	            "info": "",//"(" + resources_Showing + " " + resources_Page + " _PAGE_ " + resources_Of + " _PAGES_ )",
	            "infoFiltered": "(" + "${tr.FilteredFrom}" + " _MAX_ " + "${tr.TotalEntries}" + ")",
	            "sLengthMenu": "${tr.Show}" + " _MENU_ " + "${tr.Entries}",
	            "infoEmpty": "${tr.ShowingZeroEntries}",
	            "sEmptyTable": "${tr.NoDataInTable}",
	            //"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
	            oPaginate: {
	            	"sFirst": "",
	                "sLast": "",
	                "sNext": "",
	                "sPrevious": ""
	            }
	        }, 
        /*"initComplete":function(settings,json){
        	 addToolTips();
        },*/
        "initComplete":function(settings,json){
	      	  $("#DataTable_wrapper .Header th > div > span").each(function(index ){
	    		  if($(this).parent().text()!="")
	    			  $(this).addClass("icon");
	    		});
	      	$('#SearchDataTable_first').addClass(tableId+'_first');
	      	$('#SearchDataTable_previous').addClass(tableId+'_previous');
	      	$('#SearchDataTable_next').addClass(tableId+'_next');
	      	$('#SearchDataTable_last').addClass(tableId+'_last');
	      	$('.paginate_page').text("${tr.Page}"+" ");
	      	$('.paginate_of').text($('.paginate_of').text().replace( /of/gi,"${tr.Of}"));
	      	
	      	
         	 addToolTips();
//           totalDataTableRecords = json.totalDataTableRecords;
           $("#dataTableHeader1").css("opacity","1");
          },
        data: dataUrl,
        columns: columns,
        scrollX: true,
        scrollCollapse: false,
        scrollY: "calc(100% - (30px))",
        bAutoWidth: false,
        bLengthChange: true,
        lengthMenu: [5, 10, 25, 50, 75, 100],
        dom: '<"top">rt<"bottom">ilBp<"clear">',
        buttons: [
			{
			    header: true,
			    text: "${tr.Refresh}",
			    className: 'refreshbtn',
			    action: function(){
			    	if ($('#MailDataTable tbody tr').length > 0) {
			            var table = $('#MailDataTable').DataTable();
			            table.destroy();
			            $('#MailDataTable').empty();
			        }
			        BuildGrid();
//			        table.columns.adjust().draw();
			    }
			},
            {
                extend: 'print',
                header: true,
                text: "${tr.Print}"
            },
            {
                extend: 'excel',
                header: true,
                text: "${tr.Excel}"
            },
             {
                 extend: 'pdf',
                 header: true,
                 text: "${tr.Pdf}",
                 orientation: 'landscape',
                 pageSize: 'LEGAL'
             }
        ],
        deferRender: true,
        "iDisplayLength": 10,
        "bDestroy": true,
        //dom: 'rt<"bottom"ilp<"clear">>',
        //order: [2, 'desc'],
        //responsive: true,
        createdRow: function (row, data, index) {
            if (!isImageHidden) {
                $('td', row).eq(1).html(displayStatusIcons(data, index));
                $(row).dblclick(function () {
                    var rowData = table.row($(this)).data();
                    Open(rowData);
                });
            } else {
                $(row).dblclick(function () {
                    var rowData = table.row($(this)).data();
                    OpenTransferSearch(rowData);
                });
            }
        },
        columnDefs: [
            {
                'targets': 0,
                'searchable': false,
                'orderable': false,
                'className': 'checkBoxWidth',
                //'className': 'dt-body-center checkBoxWidth',
                'render': function (data, type, full, meta) {
                    return '<input type="checkbox" style="border: 0px;" />';
                }
            },
        {
            'targets': 1,
            'searchable': false,
            'orderable': false,
            'className': 'MinimumImageColumnWidth',
            'visible': !isImageHidden,
            'render': function (data, type, full, meta) {
                return '<img/ >';
            }
        },
        {
            'targets': dateColumnIndexes,
            'searchable': false,
            'orderable': false,
            'className': 'MinimumColumnWidth',
            'render': function (data, type, full, meta) {
                return dateRenderer(data);
            }
        }, {
            'targets': hiddenIndexes,
            'visible': false
        }, {
            'targets': otherColumnsIndexes,
            'orderable': true,
            'className': 'MinimumColumnWidth',
            'render': function (data, type, full, meta) {
                var retVal = "";
                switch (meta.settings.aoColumns[meta.col].type) {
                    case "DocumentMultipleRecipient":
                        $.each(data, function (index, value) {
                            retVal += value.FullName + ", ";
                        });
                        return retVal.substring(0, retVal.length - 2);
                        break;
                    case "correspondenceFrom":
                        if (data != "") {
                            var delegateOnBehalf = "";
                            //if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                            //    if (full.TransferDelegateFrom != null) {
                            //        delegateOnBehalf = full.TransferDelegateFrom.FullNameAr + " " + resources_OnBehalfOf;
                            //    }
                            //    retVal = full.TransferSentByStructure.FullNameAr + "/" + delegateOnBehalf + " " + full.TransferSentByUser.FullNameAr;
                            //}
                            //else {
                            if (full.TransferDelegateFrom != null) {
                                delegateOnBehalf = full.TransferDelegateFrom.FullName + " " + resources_OnBehalfOf;
                            }
                            retVal = full.TransferSentByStructure.FullName + "/" + delegateOnBehalf + " " + full.TransferSentByUser.FullName;
                            //}
                        }
                        break;
                    case "correspondenceTo":
                        //if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        //    retVal = full.TransferReceivedByStructure.FullNameAr;
                        //    if (full.TransferReceivedByUser != null) {
                        //        retVal = full.TransferReceivedByStructure.FullNameAr + "/" + full.TransferReceivedByUser.FullNameAr;
                        //    }
                        //}
                        //else {
                    	if(full.TransferReceivedByStructure.FullName == null)
                    		retVal = "";
                    	else
                    		retVal = full.TransferReceivedByStructure.FullName;
                        if (full.TransferReceivedByUser.FullName != null) {
                            retVal = retVal + "/" + full.TransferReceivedByUser.FullName;
                            //}
                        }
                        break;

                        //case "Purpose":
                        //    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        //        retVal = full.Purpose.TextAr;
                        //    }
                        //    else {
                        //        retVal = full.Purpose.Text;
                        //    }
                        //    break;

                    case "DocumentCategory":
                        //if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        //    retVal = full.BaseDocument.DocumentCategory.NameAr;
                        //}
                        //else {
                        retVal = full.BaseDocument.DocumentCategory.Name;
                        //}
                        break;

                    case "SenderName":
                        //if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        //    retVal = full.BaseDocument.Sender.FullNameAr;
                        //}
                        //else {
                    	var dataitem=full.BaseDocument.Sender.FullName;
                        retVal =(dataitem==undefined?"":dataitem) ;
                        //}
                        break;

                    default:
                        retVal = data;
                        break;
                }
                return retVal;
            }
        }],

    });
    //var rowNumber;
    //table.on('order.dt search.dt', function () {
    //    table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
    //        //rowNumber = i + 1;
    //        cell.innerHTML = "<input type='checkbox' style='border: 0px;' /><span class='RowNumber'>" + ( i + 1 ) + ".</span>";
    //    })
    //}).draw();

    table.on('draw', function () {
        table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
            //rowNumber = i + 1;
            cell.innerHTML = "<input type='checkbox' style='border: 0px;' /><span class='RowNumber'>" + (i + 1) + ".</span>";
        })
    });

    $('#' + tableId + ' tbody').on('click', 'input[type="checkbox"]', function (e) {
        var $row = $(this).closest('tr');
        var data = table.row($row).data();
        $row.addClass('selected');

        var rowId = data[0];

        // Determine whether row ID is in the list of selected row IDs 
        var index = $.inArray(rowId, rows_selected);

        // If checkbox is checked and row ID is not in list of selected row IDs
        if (this.checked && index === -1) {
            rows_selected.push(rowId);

            // Otherwise, if checkbox is not checked and row ID is in list of selected row IDs
        } else if (!this.checked && index !== -1) {
            rows_selected.splice(index, 1);
        }

        if (this.checked) {
            $row.addClass('selected');
        } else {
            $row.removeClass('selected');
        }
        updateSelectAllCheckBox();
        e.stopPropagation();
    });

    $('#' + tableId).on('mousedown', 'tbody td, thead th:first-child', function (e) {
        if (!$(this).children().is("input[type='checkbox']")) {
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
            $(this).parent().find('input[type="checkbox"]').trigger('click');
        }
    });

    $('#SelectAllCheckBox').on('click', function (e) {
        if (this.checked) {
            $('#' + tableId + ' tbody input[type="checkbox"]:not(:checked)').trigger('click');
        } else {
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
        }
        // Prevent click event from propagating to parent
        e.stopPropagation();
    });

    // Handle table draw event
    table.on('draw', function () {
        // Update state of "Select all" control
        updateSelectAllCheckBox(table);
    });

}

function updateSelectAllCheckBox() {
    var $table = table.table().node();
    var $chkbox_all = $('tbody input[type="checkbox"]', $table);
    var $chkbox_checked = $('tbody input[type="checkbox"]:checked', $table);
    var chkbox_select_all = $('#SelectAllCheckBox', $table).get(0);

    if ($chkbox_checked.length === 0) {
        $('thead input[name="select_all"]').prop("checked", false);
        if ('indeterminate' in chkbox_select_all) {
            $('#SelectAllCheckBox').prop("indeterminate", false);
        }

        // If all of the checkboxes are checked
    } else if ($chkbox_checked.length === $chkbox_all.length) {
        $('thead input[name="select_all"]').prop("checked", true);
        if ('indeterminate' in chkbox_select_all) {
            $('#SelectAllCheckBox').prop("indeterminate", false);
        }

        // If some of the checkboxes are checked
    } else {
        chkbox_select_all.checked = true;
        if ('indeterminate' in chkbox_select_all) {
            $('#SelectAllCheckBox').prop("indeterminate", true);
        }
    }
}

function Open(data) {
    var nodeText = GetQueryString("nodeText", " ");
    var transferReceivedByUser = '';
    if (data.TransferReceivedByUser != null) {
        transferReceivedByUser = data.TransferReceivedByUser.GctId
    }
    var documentId = data.BaseDocument.DocumentId;
    var categoryId = data.BaseDocument.Category;
    var transferId = data.TransferId;
    var isRead = data.IsRead
    var statusId = document.getElementById('StatusIdHidden').value;
    var transferType = data.TransferType;
    OpenDocument(documentId, transferId, statusId, categoryId, data.BaseDocument.DocumentCategory.Name, transferReceivedByUser, data.IsLocked, data.TransferredToContact, data.Purpose.Value, isRead, transferType);
}

function OpenSelected() {
    var row = $(table.rows({ order: 'applied', search: 'applied' }).nodes()[table.rows({ order: 'applied', search: 'applied' }).nodes().indexOf(table.row('.selected').node())]);
    var data = table.row(row).data();
    Open(data);
}

function dateRenderer(value) {
    var retVal = "";
    if (value != null && value != "") {
        retVal = "<span class='Hidden'>" + value + "</span>";
        var dateSeparator = '/';
        var timeSeparator = ":";
        var date;
        if (value.split("-").length == 3) {
            date = new Date(value.replace(/-/g, "/"));
        } else {
            date = new Date(value.replace(/-/g, "/"));
        }
        var gregorianDueDate = convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate());
        var day = parseInt(gregorianDueDate.split('/')[0]); //date.getDate();
        day = (day < 10 ? '0' : '') + day;
        retVal += day + dateSeparator;
        var month = parseInt(gregorianDueDate.split('/')[1]); //(date.getMonth() + 1);
        month = (month < 10 ? '0' : '') + month;
        retVal += month + dateSeparator;
        retVal += parseInt(gregorianDueDate.split('/')[2]);//date.getFullYear();
        var hours = date.getHours();
        var amPm = "AM";
        if (hours > 12) {
            retVal += " " + (hours - 12) + timeSeparator;
            amPm = "PM";
        } else if (hours == 12) {
            retVal += " 12" + timeSeparator;
            amPm = "PM";
        } else {
            retVal += " " + (hours < 10 ? '0' : '') + hours + timeSeparator;
            amPm = "AM";
        }
        var minutes = date.getMinutes();
        minutes = (minutes < 10 ? '0' : '') + minutes;
        retVal += minutes + " " + amPm;
    }
    return retVal;
}

function displayStatusIcons(data, i) {
    var html = '';
    if(data.TransferStatusId == "Created"){
    	html += "<img class='GenericgridIcons' src='apps/ctsc/images/Resources/OpenTransfer-genericgrid.png' title='" + resources_OpenTransfer + "' onclick='OpenSelected()'/>";
    }
    else{
    if (IsFollowup == true) {
        html += "<img class='GenericgridIcons' src='apps/ctsc/images/Resources/OpenTransfer-genericgrid.png' title='" + resources_OpenTransfer + "' onclick='OpenSelected()'/>";
    } else {
    html += "<img class='GenericgridIcons' src='apps/ctsc/images/Resources/OpenTransfer-genericgrid.png' title='" + resources_OpenTransfer + "' onclick='OpenSelected()'/>";
    }
    if (data.IsRead != null) {
    if (data.IsRead == "true") {
        html += "<img class='GenericgridIcons docStatus' src='apps/ctsc/images/Resources/Opened-document.png' title='" + resources_DocumentOpened + "'/>";
    } else {
        html += "<img class='GenericgridIcons docStatus' src='apps/ctsc/images/Resources/New-genericgrid.png' title='" + resources_New + "'/>";
    }
    }
    var cced = false;
    if ((data.Purpose != null && data.Purpose.Value == 29) || (data.TransferType == "CC")) {
        cced = true;
        html += "<img class='GenericgridIcons' src='apps/ctsc/images/Resources/cced.png' title='" + resources_Copy + "'/>";
    }

    var receiverName = '';

    if (data.TransferReceivedByUser != null) {
        //if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        //    receiverName = data.TransferReceivedByUser.FullNameAr;
        //} else {
        receiverName = data.TransferReceivedByUser.FullName;
        //}
    }
    if(!IsFollowup){
    	 if(data.TransferStatusId == 'Sent'){
    	    }
    	    else{
    	    	if (data.IsLocked == 'true' && data.TransferredToContact != 'true' && cced != "true") {
    	    		html += "<img class='GenericgridIcons'  id='lockImage_" + i + "' src='apps/ctsc/images/Resources/LI_Lock.png' title='" + resources_LockedBy + receiverName + "'/>";
    	    	} else {
    	    		html += "<img class='Hidden GenericgridIcons' id='lockImage_" + i + "' src='apps/ctsc/images/Resources/LI_Lock.png' title=''/>";
    	    	}
    	    }
    }

    var transferDueDate = '';
    if (data.TransferDueDate != null && data.TransferDueDate != "" && data.TransferDueDate != undefined) {
        transferDueDate = data.TransferDueDate.replace(/-/g, "/");
    }
    if (transferDueDate != '' && new Date(transferDueDate) < new Date()) {
        html += "<img src='apps/ctsc/images/Resources/Overdue-genericgrid.png' title='" + resources_Overdue + "'/>";
    }
    }
    return html;
}

function OpenTransferSearch(row) {
    var documentId = row.BaseDocument.DocumentId;
    var categoryId = row.BaseDocument.Category;
    var transferId = row.TransferId;
    var url =showPage + "Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);

}
function ReDrawGridColumns() {
    table.columns.adjust().draw();
}

function BuildDataGridWithProcessing(columns, dataUrl, tableId, dataFunctio) {
    var rows_selected = [];
    hiddenIndexes = [];
    dateColumnIndexes = [];
    generalSearchIndexes = [];
    otherColumnsIndexes = [];
    var isImageHidden = false;
    $.each(columns, function (index, value) {
        if (typeof (value.visible) != "undefined" && !value.visible) {
            hiddenIndexes.push(index);
        }
        if (typeof (value.searchable) != "undefined" && value.searchable) {
            generalSearchIndexes.push(index);
        }
        if (typeof (value.type) != "undefined" && value.type == "date") {
            dateColumnIndexes.push(index);
        } else {
            otherColumnsIndexes.push(index);
        }
    });
    isImageHidden = $.inArray(1, hiddenIndexes) > -1;
    if (isImageHidden) {
        hiddenIndexes.splice($.inArray(1, hiddenIndexes), 1);
    }
    table = $("#" + tableId).DataTable({
        "language": {
            "zeroRecords": "${tr.NoMatchingRecordsFound}",
            "info": "(" + resources_Showing + " " + resources_Page + " _PAGE_ " + resources_Of + " _PAGES_ )",
            "infoEmpty": resources_ShowingZeroEntries,
            "infoFiltered": "(" + resources_FilteredFrom + " _MAX_ " + resources_TotalEntries + ")",
            "sEmptyTable": resources_NoDataInTable,
            "sLengthMenu": resources_Show + " _MENU_ " + resources_Entries,
            oPaginate: {
                "sFirst": resources_First,
                "sLast": resources_Last,
                "sNext": resources_Next,
                "sPrevious": resources_Previous
            }
        },
        columns: columns,
        processing: true,
        serverSide: true,
        searchable: true,
        info: true,
        ajax: {
            url: dataUrl,
            type: 'POST',
            data: dataFunctio,
        },

        scrollX: true,
        scrollCollapse: false,
        scrollY: "calc(100% - (30px))",
        bAutoWidth: false,
        bLengthChange: true,
        lengthMenu: [10, 25, 50, 75, 100],
        dom: '<"top">rt<"bottom">ilBp<"clear">',
        buttons: [
            {
                extend: 'print',
                header: true,
                text: resources_Print
            },
            {
                extend: 'excel',
                header: true,
                text: resources_Excel
            },
             {
                 extend: 'pdf',
                 header: true,
                 text: resources_Pdf
             }
        ],
        deferRender: true,
        "bDestroy": true,
        responsive: false,
        "iDisplayLength": 25,
        createdRow: function (row, data, index) {
            if (!isImageHidden) {
                $('td', row).eq(1).html(displayStatusIcons(data, index));
                $(row).dblclick(function () {
                    var rowData = table.row($(this)).data();
                    Open(rowData);
                });
            } else {
                $(row).dblclick(function () {
                    var rowData = table.row($(this)).data();
                    OpenTransferSearch(rowData);
                });
            }
        },
        columnDefs: [
            {
                'targets': 0,
                'searchable': false,
                'orderable': false,
                'className': 'checkBoxWidth',
                'render': function (data, type, full, meta) {
                    return '<input type="checkbox" style="border: 0px;" />';
                }
            },
            {
                'targets': 1,
                'searchable': false,
                'orderable': false,
                'className': 'MinimumImageColumnWidth',
                'visible': !isImageHidden,
                'render': function (data, type, full, meta) {
                    return '<img/ >';
                }
            },
            {
                'targets': dateColumnIndexes,
                'searchable': false,
                'orderable': true,
                'className': 'MinimumColumnWidth',
                'render': function (data, type, full, meta) {
                    return dateRenderer(data);
                }
            },
            {
                'targets': hiddenIndexes,
                'visible': false
            },
            {
                'targets': otherColumnsIndexes,
                'orderable': true,
                'className': 'MinimumColumnWidth',
                'render': function (data, type, full, meta) {
                    var retVal = "";
                    switch (meta.settings.aoColumns[meta.col].type) {
                        case "DocumentMultipleRecipient":
                            $.each(data, function (index, value) {
                                retVal += value.FullName + ", ";
                            });
                            return retVal.substring(0, retVal.length - 2);
                            break;
                        case "correspondenceFrom":
                            if (data != "") {
                                var delegateOnBehalf = "";
                                if (full.TransferDelegateFrom != null) {
                                    delegateOnBehalf = full.TransferDelegateFrom.FullName + " " + resources_OnBehalfOf;
                                }
                                retVal = full.TransferSentByStructure.FullName + "/" + delegateOnBehalf + " " + full.TransferSentByUser.FullName;
                            }
                            break;
                        case "correspondenceTo":
                            retVal = full.TransferReceivedByStructure.FullName;
                            if (full.TransferReceivedByUser != null) {
                                retVal = full.TransferReceivedByStructure.FullName + "/" + full.TransferReceivedByUser.FullName;
                                //}
                            }
                            break;
                        case "DocumentCategory":
                            retVal = full.BaseDocument.DocumentCategory.Name;
                            break;

                        case "SenderName":
                            retVal = full.BaseDocument.Sender.FullName;
                            break;

                        default:
                            retVal = data;
                            break;
                    }
                    return retVal;
                }
            }],

    });

    table.on('draw', function (a, b, c) {
        table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
            cell.innerHTML = "<input type='checkbox' style='border: 0px;' /><span class='RowNumber'>" + (i + 1) + ".</span>";
        });
    });

    $('#' + tableId + ' tbody').on('click', 'input[type="checkbox"]', function (e) {
        var $row = $(this).closest('tr');
        var data = table.row($row).data();
        $row.addClass('selected');

        var rowId = data[0];

        var index = $.inArray(rowId, rows_selected);

        if (this.checked && index === -1) {
            rows_selected.push(rowId);

        } else if (!this.checked && index !== -1) {
            rows_selected.splice(index, 1);
        }

        if (this.checked) {
            $row.addClass('selected');
        } else {
            $row.removeClass('selected');
        }
        updateSelectAllCheckBox();
        e.stopPropagation();
    });

    $('#' + tableId).on('mousedown', 'tbody td, thead th:first-child', function (e) {
        if (!$(this).children().is("input[type='checkbox']")) {
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
            $(this).parent().find('input[type="checkbox"]').trigger('click');
        }
    });

    $('#SelectAllCheckBox').on('click', function (e) {
        if (this.checked) {
            $('#' + tableId + ' tbody input[type="checkbox"]:not(:checked)').trigger('click');
        } else {
            $('#' + tableId + ' tbody input[type="checkbox"]:checked').trigger('click');
        }
        e.stopPropagation();
    });
    table.on('draw', function (a, b, c) {
        updateSelectAllCheckBox(table);
    });
    $('.buttons-print').hide();
    $('.buttons-pdf').hide();
    $('.buttons-excel').hide();
}



function fnExcelReport(htmlTable) {

    var ua = window.navigator.userAgent;
    var msie = ua.indexOf("MSIE ");
    //var hiddenIframeDownload = document.getElementById("hiddenIframeDownload");
    if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./))      // If Internet Explorer
    {
        hiddenIframeDownload.document.open("txt/html", "replace");
        hiddenIframeDownload.document.write(htmlTable);
        hiddenIframeDownload.document.close();
        hiddenIframeDownload.focus();
        sa = hiddenIframeDownload.document.execCommand("SaveAs", true, "correspondencesExcel.xls");
    }
    else //other browser not tested on IE 11
        sa = window.open('data:application/vnd.ms-excel,' + encodeURIComponent(htmlTable));
    return (sa);
}

function PrintDiv(htmlexportPDF) {
    //var pdf = new jsPDF('p', 'pt', 'ledger');
    //pdf.setFontSize(7);
    //// source can be HTML-formatted string, or a reference
    //// to an actual DOM element from which the text will be scraped.

    //// we support special element handlers. Register them with jQuery-style 
    //// ID selector for either ID or node name. ("#iAmID", "div", "span" etc.)
    //// There is no support for any other type of selectors 
    //// (class, of compound) at this time.
    //specialElementHandlers = {
    //    // element with id of "bypass" - jQuery style selector
    //    '#bypassme': function (element, renderer) {
    //        // true = "handled elsewhere, bypass text extraction"
    //        return true
    //    }
    //};
    //margins = {
    //    top: 20,
    //    bottom: 10,
    //    left: 20,
    //    width: 1000
    //};
    //// all coords and widths are in jsPDF instance's declared units
    //// 'inches' in this case
    //pdf.fromHTML(htmlexportPDF, // HTML string or DOM elem ref.
    //10, // x coord
    //10, {
    //    'width': 170
    //},
    //function (dispose) {
    //    pdf.save('CorrespondencesPDF.pdf');
    //}, {});
    var url = document.getElementById("ActionsUrlHidden").value + "ExportCorrespondencesList";
    var data = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        correspondencesAsHtmlTable: htmlexportPDF,
        asposeLicenseUrl: document.getElementById("AsposeLicenseUrl").value
    });
    CallWebMethod(url, data, function (retVal) {
        if (retVal.ExportCorrespondencesListResult != '') {
            var hiddenIframeDownload = document.getElementById("hiddenIframeDownload");
            hiddenIframeDownload.src = retVal.ExportCorrespondencesListResult;
        }
    }, function (fail) {

    });


    //var table = tableToJson($(htmlexportPDF).get(0))
    //var doc = new jsPDF('p', 'pt', 'a4', true);
    //doc.cellInitialize();
    //$.each(table, function (i, row) {
    //    doc.setFontSize(6);
    //    if (i == 0) {
    //        //doc.setTextColor(255, 255, 255);
    //        //doc.printingHeaderRow = true;
    //    } else {
    //        //doc.setTextColor(0, 0, 0);
    //        //doc.printingHeaderRow = false;
    //    }
    //    $.each(row, function (j, cell) {
    //        //if (j == 'purpose') {
    //        //    doc.cell(10, 50, 60, 30, cell, i);
    //        //}
    //        //else if (j == 'from') {
    //        //    var splitTitle = doc.splitTextToSize(cell, 50);
    //        //    doc.cell(10, 50, 60, 30, splitTitle, i);
    //        //}
    //        //else if (j == 'track') {
    //        //    doc.cell(10, 50, 40, 30, cell, i);
    //        //}
    //        //else 

    //        if (j == 'purpose' || j == 'privacy') {

    //            var splitTitle = doc.splitTextToSize(cell, 30);
    //            doc.cell(10, 50, 40, 30, cell, i);
    //        }
    //        else {

    //            var splitTitle = doc.splitTextToSize(cell, 50);
    //            doc.cell(10, 50, 60, 30, splitTitle, i);
    //        }
    //    });
    //});

    //doc.save('CorrespondencesPDF.pdf');

}


function tableToJson(table) {
    var data = [];

    // first row needs to be headers
    var headers = [];
    for (var i = 0; i < table.rows[0].cells.length; i++) {
        headers[i] = table.rows[0].cells[i].innerHTML.toLowerCase().replace(/ /gi, '');
    }


    // go through cells
    for (var i = 0; i < table.rows.length; i++) {

        var tableRow = table.rows[i];
        var rowData = {};

        for (var j = 0; j < tableRow.cells.length; j++) {

            rowData[headers[j]] = tableRow.cells[j].innerHTML;

        }

        data.push(rowData);
    }

    return data;
}

function addToolTips(){
	var tds=$("#MailDataTable td"); 
	tds.each(function(){
		if($(this).text()){
			$(this).attr("tooltip",$(this).text());
			if($(this).attr("title")){
				$(this).attr("title","");
			}
			$(this).html("<div style='width:100%;overflow:hidden;'>"+$(this).text()+"</div>");
			$(this).css({overflow:"visible"});
		}
	});
}