
    /*MHA*/
	var viewerLanguage = "${se.language}";
	var viewerOpenMode =0;
	var signatureEntry = {"Description":null,"Id":"00000000-0000-0000-0000-000000000000","ImageFilePath":null,"ImageUrl":null,"Name":null,"Pin":null,"Type":0};
	var isPinEnabled = "false";
	var oldPin= "false";  
	var fromHomee=GetQueryVariable("fromHome");
	/*MHA*/
	  $(document).ready(function () {
		  
		  if(GetQueryVariable("fromHome") === "yes"){
		$(".closebuttonn").hide();  
		  }
	  });
	       
        function ChangePadPin() {
            var newPin = $("#NewPinTextBox").val();
            var oldPin = $("#PinTextBox").val();
            if (typeof (oldPin) == "undefined") {
                oldPin = "";
            }
            var data = {
                oldPin: oldPin,
                newPin: newPin
            }
            var params = JSON.stringify(data);
            $.ajax({
                type: "POST",
                url: "ManageSignatures.aspx/ChangePadPin",
                data: params,
                contentType: "application/json; charset=utf-8",
                dataType: "json",
                success: function (retVal) {
                    if (retVal.d == "success") {
                        CloseDialog(0);
                        $("#oldPinDiv").show();
                    }
                    else {
                        if (retVal.d == "Pin_Dont_Match") {
                            alertMessage(resources_Warning, resources_PinsDontMatch, resources_Okay);
                        }
                        else {
                            if (retVal.d == "pin_empty") {
                                alertMessage(resources_Warning, resources_PinEmpty, resources_Okay);
                            }
                            else {
                                alertMessage(resources_Error, resources_ErrorHasOccured + resources_ContactYourAdministrator, resources_Okay);
                            }
                        }
                    }
                },
                error: function (retVal) {
                }
            });
        }
        var isIEAndAboveEight = bowser.msie == true && bowser.name == 'Internet Explorer' && bowser.version != "8.0" && bowser.version != "7.0" && bowser.version != "6.0";
        $(document).ready(function () {
        	$.ajax({
                type: "POST",
                url: "EctsPdfjsViewerConnector?C=GetAllSignatures",
                dataType: "json",
                success: function (retVal) {
                	var signatureEntries = retVal;
               	    DrawGrid(signatureEntries);
                    Translate();
                },
                error: function (retVal) {
                }
            });
        	
            if (!isIEAndAboveEight) {
                $("#ManagePadPinButton").hide();
                $("#PadSeparator").hide();
            }
        });

        function OpenPadPin() {
            var width = $(window).width() * 0.5;
            var height = $(window).height() * 0.5;
            if (height < 200) {
                height = 200;
            }
            if (width < 280) {
                width = 280;
            }
            currentDialog = $("#PadPinDialog").dialog({
                autoOpen: false,
                height: height,
                width: width,
                modal: true,
                resizable: false,
                title: resources_ManagePadPin,
                options: {
                    closeText: resources_Close
                },
                close: function (event, ui) {
                    $('#NewPinTextBox').val('');
                    $('#PinTextBox').val('');
                }
            });
            currentDialog.dialog("open");
        }

        var table;

        function AddSignature_Click() {
            var width = $(window).width() * 0.75;
            var height = $(window).height() * 0.95;
            if (height < 400) {
                height = 400;
            }
            if (width < 280) {
                width = 280;
            }
            var fromOutMenus = GetQueryVariable("fromOutMenus");
            var url = "ShowPage?Template=apps/ects/pdfjs/viewerc/templates/AddEditSignature.html&fromHome="+fromHomee+"&CSRFId=${CSRFId}&UseFM=yes&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + window.parent.$("[id$='ItemGuidHiddenField']").val();
            	url += "&fromOutMenus="+ fromOutMenus;

            OpenDialog('SignatureIframe', 'SignatureEntryDialog', url, width, height, resources_AddSignature, function (result, data) {
                RefreshSignatureEntries();
            }, false);
        }

        function EditSignature_Click() {
        	debugger;
            var width = $(window).width() * 0.75;
            var height = $(window).height() * 0.95;
            if (height < 350) {
                height = 350;
            }
            if (width < 250) {
                width = 250;
            }
            var selectedRows = table.rows('.selected').data();
            if (selectedRows.length > 1 || selectedRows.length == 0) {
                alertMessage(resources_Warning, resources_ChooseOnlyOneToEdit, resources_Okay);
            }
            else {
            	var fromOutMenus = GetQueryVariable("fromOutMenus");
                var url = "ShowPage?Template=apps/ects/pdfjs/viewerc/templates/AddEditSignature.html&fromHome="+fromHomee+"&CSRFId=${CSRFId}&UseFM=yes&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + window.parent.$("[id$='ItemGuidHiddenField']").val() + "&signatureEntryId=" + selectedRows[0].Id;
                url += "&fromOutMenus="+ fromOutMenus;
                OpenDialog('SignatureIframe', 'SignatureEntryDialog', url, width, height, resources_EditSignature, function (result, data) {
                    RefreshSignatureEntries();
                }, false);
            }
        }

        function DeleteSignature_Click() {
        	debugger;
            var selectedRows = table.rows('.selected').data();
            var fromOutMenus = GetQueryVariable("fromOutMenus");
            if (selectedRows.length != 0) {
			/*	confirmMessage(resources_DeleteConfirmation, resources_DeleteSelectedSignatureConfirm, resources_Okay, true,
                    function () {
                        var selectedSignatures = new Array();
                        debugger;
                        for (var i = 0; i < selectedRows.length; i++) {
                            selectedSignatures.push(selectedRows[i]);
                        }
                        var data = { signatureEntries: selectedSignatures };
                        var params = JSON.stringify(data);
                        $.ajax({
                            type: "POST",
                            url: "EctsPdfjsViewerConnector?C=DeleteSignatures",
                            data: {"data" : params},
//`                          contentType: "application/json; charset=utf-8",
                            dataType: "json",
                            success: function (retVal) {
                                if (retVal.d != "failure") {
                                	signatureEntries = retVal.d;
  //                              	signatureEntries = signatureEntries.filter(function (obj) { return selectedRows.indexOf(obj) == -1; });
                                    RefreshGrid(signatureEntries); 
                                    if(fromOutMenus != "true"){
                               	 		if(GetQueryVariable("fromHome") === "yes"){
                    				 		window.location.reload(); 
                   					  	}else{
                   						  	window.parent.location.reload(); 
                   					  	}
                                    }
                                    else{
                                    	RefreshSignatureEntries();
                                    }
                                }
                            },
                            error: function (retVal) {
                            }
                        });
                    });
            }*/
            Swal.fire({
                title: resources_DeleteConfirmation,
                text: resources_DeleteSelectedSignatureConfirm,
                icon: "warning",
                showCancelButton: true,
                confirmButtonText: resources_Okay,
				cancelButtonText: resources_Cancel
            }).then((result) => {

                if (result.value === true) {
			debugger;
                    var selectedSignatures = [];

                    for (var i = 0; i < selectedRows.length; i++) {
                        selectedSignatures.push(selectedRows[i]);
                    }

                    var data = { signatureEntries: selectedSignatures };

                    $.ajax({
                        type: "POST",
                        url: "EctsPdfjsViewerConnector?C=DeleteSignatures",
                        data: { "data": JSON.stringify(data) },
                        dataType: "json",
                        success: function (retVal) {

                            signatureEntries = retVal.d;
                            RefreshGrid(signatureEntries);

                            if (fromOutMenus != "true") {

                                if (GetQueryVariable("fromHome") === "yes")
                                    window.location.reload();
                                else
                                    window.parent.location.reload();

                            } else {
                                RefreshSignatureEntries();
                            }
                        }
                    });

                }

            });
        }
            else {
                alertMessage(resources_Warning, resources_ChooseAtLeastOneToDelete, resources_Okay);
            }
        }

        function RefreshSignatureEntries() {
            $.ajax({
                type: "POST",
                url: "EctsPdfjsViewerConnector?C=RefreshData",
    //          contentType: "application/json; charset=utf-8",
                dataType: "json",
                success: function (retVal) {
                    if (retVal.d != "exception") {
                        signatureEntries = retVal.d;
                        RefreshGrid(signatureEntries);
                    }
                },
                error: function (retVal) {
                }
            });
        }

        function RefreshGrid(newData) {
            $("#SignatureDiv").hide();
            if ($('#SignaturesTable tbody tr').length > 0) {
                table.destroy();
                $('#SignaturesTable').empty();
            }
            DrawGrid(newData);
            $("#SignatureDiv").show();
            table.columns.adjust().draw();
        }

        function DrawGrid(dataSource) {
            var columns = new Array();
            columns = GetColumns();
            var rows_selected = [];

            table = $("#SignaturesTable").DataTable({
                data: dataSource,
                columns: columns,
                paging: false,
                info: false,
//                 scrollX: true,
//                 scrollCollapse: false,
//                 scrollY: "300px",
                bAutoWidth: false,
                deferRender: true,
                "order": [1, 'asc'],
                bLengthChange: false,
                searching: false,
                responsive: true,
                columnDefs: [
                    {
                        'targets': 0,
                        'searchable': false,
                        'orderable': false,
                        'className': 'dt-body-center checkBoxWidth',
                        'render': function (data, type, full, meta) {
                            return '<input class="SelectSignatureCheckBox" type="checkbox" style="border: 0px;">';
                        }
                    },
                    {
                        targets: "_all",
                        className: "text-right"
                    },                 
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    targets: -1,
                    render: function (data, type, row, meta) {
                        switch (data) {
                            case "signature":
                                return "${tr.signature}";
                                break;
                            case "stampsign":
                                return "${tr.stampsign}";
                                break;
                        }
                    }
                }],

            });

            $('#SignaturesTable tbody').on('click', 'input[type="checkbox"]', function (e) {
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

            $('#SignaturesTable').on('mousedown', 'tbody td, thead th:first-child', function (e) {
                if (!$(this).children().is("input[type='checkbox']")) {
                    $('#SignaturesTable tbody input[type="checkbox"]:checked').trigger('click');
                    $(this).parent().find('input[type="checkbox"]').trigger('click');
                }
            });

            $('.SelectAllCheckBox').on('click', function (e) {
                if (this.checked) {
                    $('#SignaturesTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
                } else {
                    $('#SignaturesTable tbody input[type="checkbox"]:checked').trigger('click');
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

        function GetColumns() {
            var cols = new Array();
            cols.push({
                "title": '<input name="select_all" class="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
                "data": ''
            });

            cols.push({
                "title": resources_Name,
                "data": "Name"
            });

            cols.push({
                "title": resources_Type,
                "data": "Type"
            });

            return cols;
        }

        function updateSelectAllCheckBox() {
            var $table = table.table().node();
            var $chkbox_all = $('tbody input[type="checkbox"]', $table);
            var $chkbox_checked = $('tbody input[type="checkbox"]:checked', $table);
            var chkbox_select_all = $('.SelectAllCheckBox', $table).get(0);

            if ($chkbox_checked.length === 0) {
                $('thead input[name="select_all"]').prop("checked", false);
                if ('indeterminate' in chkbox_select_all) {
                    $('.SelectAllCheckBox').prop("indeterminate", false);
                }

                // If all of the checkboxes are checked
            } else if ($chkbox_checked.length === $chkbox_all.length) {
                $('thead input[name="select_all"]').prop("checked", true);
                if ('indeterminate' in chkbox_select_all) {
                    $('.SelectAllCheckBox').prop("indeterminate", false);
                }

                // If some of the checkboxes are checked
            } else {
                chkbox_select_all.checked = true;
                if ('indeterminate' in chkbox_select_all) {
                    $('.SelectAllCheckBox').prop("indeterminate", true);
                }
            }
        }
    