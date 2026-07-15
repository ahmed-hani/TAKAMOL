    			var eventsList=[{"Text":"All","Value":""}];
    			var auditEntries={"ColumnsHeader":[{"Name":"User","Value":"UserId","Type":"user","DisplayFormat":null,"Hidden":false},{
    				"Name":"Event","Value":"Event","Type":"eventType","DisplayFormat":null,"Hidden":false},
    				{"Name":"Occurred","Value":"Occurred","Type":"dateTime","DisplayFormat":null,"Hidden":false},
    				{"Name":"Location","Value":"DocLocation","Type":"text","DisplayFormat":null,"Hidden":false},
    				{"Name":"Event Source","Value":"EventSource","Type":"sourceName","DisplayFormat":null,"Hidden":false},
    				{"Name":"Object Type","Value":"ItemType","Type":"itemType","DisplayFormat":null,"Hidden":false}],
    				"DataSource":[{"SiteId":"97bbd170-a873-4945-9fc3-d921b8624d62","ItemId":"ec0d7ccb-7970-4ffe-a0ce-a16e9125cff1","ItemType":1,"UserId":1073741823,"AppPrincipalId":0,"MachineName":null,"MachineIP":null,"DocLocation":"Theta/16 Pages Signed.pdf","LocationType":0,"Occurred":"\/Date(1467615127000)\/","Event":14,"EventName":null,"EventSource":0,"SourceName":null,"EventData":"\u003cNewAuditMask\u003e0\u003c/NewAuditMask\u003e"},
    				              {"SiteId":"97bbd170-a873-4945-9fc3-d921b8624d62","ItemId":"ec0d7ccb-7970-4ffe-a0ce-a16e9125cff1","ItemType":1,"UserId":26,"AppPrincipalId":0,"MachineName":null,"MachineIP":null,"DocLocation":"Theta/16 Pages Signed.pdf","LocationType":0,"Occurred":"\/Date(1467615069000)\/","Event":3,"EventName":null,"EventSource":1,"SourceName":"ItemProperties.aspx","EventData":"\u003cViewProperties\u003e\u003c/ViewProperties\u003e"},
    				              {"SiteId":"97bbd170-a873-4945-9fc3-d921b8624d62","ItemId":"ec0d7ccb-7970-4ffe-a0ce-a16e9125cff1","ItemType":1,"UserId":1073741823,"AppPrincipalId":0,"MachineName":null,"MachineIP":null,"DocLocation":"Theta/16 Pages Signed.pdf","LocationType":0,"Occurred":"\/Date(1467614974000)\/","Event":14,"EventName":null,"EventSource":0,"SourceName":null,"EventData":"\u003cNewAuditMask\u003e4294967295\u003c/NewAuditMask\u003e"}]};
    			var calendarType = 'gregorian';
    			var currentLanguage = 'en-us'
    			function afterLoad(){

                var eventsListObj = eventsList; //JSON.parse(eventsList);
                
                var html = "";
                 $.each(eventsListObj, function (index, value) {
                    if (isValidEvent(value.Value) || value.Value == "") {
                        html += "<option class='dialog-input-text' value='" + (value.Value === "" ? value.Text : value.Value) + "'>" + value.Text + "</option>";//"<option value='" + value.Value + "'>" + value.Text + "</option>";
                    }
                }); 
                $("#eventsAudit").html(html);
                $("#eventsAudit").scombobox({
                    beforeOpen: function () {
                        ScomboboxRelativeToParent(this);
                    }
                });
                
                BuildGrid(auditEntries);//JSON.parse(auditEntries));
                
                InitializeDatePicker(calendarType, currentLanguage);


                //var dpFrom = [new Date().setHours(0, 0, 0, 0)];
                //var dpTo = [new Date().setHours(0, 0, 0, 0)];
                //$("body").on("click", ".dateField", function () {
                //    var datefieldObj = $(this);
                //    $(this).datepicker({
                //        dateFormat: 'dd/mm/yy',
                //        onSelect: function (d) {
                //            if (this.id == "txtFrom") {
                //                dpFrom = [];
                //                dpFrom.push(new Date(d.split("/")[2], parseInt(d.split("/")[1]) - 1, d.split("/")[0]).setHours(0, 0, 0, 0));
                //            }
                //            if (this.id == "txtTo") {
                //                dpTo = [];
                //                dpTo.push(new Date(d.split("/")[2], parseInt(d.split("/")[1]) - 1, d.split("/")[0]).setHours(0, 0, 0, 0));
                //            }
                //        },
                //        beforeShowDay: function (tmpCurrentDate) {
                //            var fromDate = new Date(dpFrom[0]);
                //            var toDate = new Date(dpTo[0]);
                //            if (tmpCurrentDate.getDate() == fromDate.getDate() && fromDate.getMonth() == tmpCurrentDate.getMonth() && fromDate.getFullYear() == tmpCurrentDate.getFullYear() && this.id == "txtFrom") {
                //                return [true, "grayHighlight", ''];
                //            }
                //            if (tmpCurrentDate.getDate() == toDate.getDate() && toDate.getMonth() == tmpCurrentDate.getMonth() && toDate.getFullYear() == tmpCurrentDate.getFullYear() && this.id == "txtTo") {
                //                return [true, "grayHighlight", ''];
                //            }
                //            return [true, '', ''];
                //        }
                //    });
                //    $(this).datepicker("show");
                //    $(this).datepicker('setDate', $(this).val());

                //    $('.ui-datepicker-today a').removeClass('ui-state-highlight');
                //});

                if (getQuerystring("itemType", "") == "8" || getQuerystring("itemType", "") == "16" || getQuerystring("itemType", "") == "32") {
                    $("#li_chkWithChilds").show();
                }

                var height = (document.getElementById("TableFilterForm").clientHeight + 35) + "px";
                $("#DataTableDiv").css("height", "calc(100% - " + height + ")");
             // 	$("#DialogDiv",parent.document).parent().css("display", "block");
            	//window.parent.hideLoading();
            }

            var table;
            function BuildGrid(dataSource) {
                var columns = [];
                var renderCol = [];
                for (var i = 0; i < dataSource.ColumnsHeader.length  ; i++) {
                    columns.push({
                        "title": dataSource.ColumnsHeader[i].Name,
                        "data": dataSource.ColumnsHeader[i].Value,
                        "DataType": dataSource.ColumnsHeader[i].Type
                    });
                    renderCol.push(i);
                }
                table = $('#DataTable').DataTable({
                    dom: 'C<"clear">RZlfrtip',
                    data: dataSource.DataSource,
                    columns: columns,
                    scrollX: true,
                    scrollCollapse: false,
                    scrollY: "calc(100% - (80px))",
                    bAutoWidth: false,
                    deferRender: true,
                    bLengthChange: false,
                    searching: true,
                    "oLanguage": {
                        "sSearch": " " + resources_Search + " "
                    },
                    responsive: true,
                    columnDefs: [
                        {
                            'className': 'fixingWidth',
                            "autoWidth": false,
                            "bAutoWidth": false,
                            render: function (data, type, row, meta) {
                                if (isValidEvent(row.Event)) {
                                    switch (meta.settings.aoColumns[meta.col].DataType) {
                                        case "eventType":
                                            return eventTypeParser(data);
                                            break;
                                        case "user":
                                            return userParser(data);
                                            break;
                                        case "itemType":
                                            return itemTypeParser(data);
                                            break;
                                        case "sourceName":
                                            if (data == "1") {
                                                return resources_ObjectModel;
                                            } else {
                                                return resources_SharePoint;
                                            }
                                            break;
                                        case "dateTime":
                                            return dateRenderer(data);
                                            break;
                                        default:
                                            return data;
                                            break;
                                    }
                                } else {
                                    return null;
                                }
                            },
                            targets: renderCol
                        }]
                });
                table.order([2, "desc"]).draw();

                $('div.dataTables_filter input').addClass('dialog-input-text');
                $('div.dataTables_filter').css("display", "block", "important");
            }

            var isOpened = true;
            function openAuditTrailResults() {
                if (isOpened) {
                    $(".TableFilterForm").slideDown("medium", function () {
                        $("#arrowUpDown").attr("src", "apps/dms/files/Images/Maximize-up.png");
                        var height = (document.getElementById("TableFilterForm").clientHeight + 35) + "px";
                        $("#DataTableDiv").css("height", "calc(100% - " + height + ")");
                    });
                    isOpened = false;
                } else {
                    $("#arrowUpDown").attr("src", "apps/dms/files/Images/Minimize.png");
                    $(".TableFilterForm").slideUp("medium", function () {
                        $("#DataTableDiv").css("height", "calc(100% - 35px)");
                    });
                    isOpened = true;
                }
            }

            function eventTypeParser(id) {
                var retVal = "";
                //var auditEventTypesObj = JSON.parse(auditEventTypes);
                //for (var i = 0; i < auditEventTypesObj.length && retVal == ""; i++) {
                //    if (auditEventTypesObj[i].Value == id) {
                //        swi
                //        retVal = auditEventTypesObj[i].Name;
                //    }
                //}
                switch (id.toString()) {
                    case "1":
                        retVal = resources_Checkout;
                        break;
                    case "2":
                        retVal = resources_CheckIn;
                        break;
                    case "3":
                        retVal = resources_View;
                        break;
                    case "4":
                        retVal = resources_Delete;
                        break;
                    case "5":
                        retVal = resources_Update;
                        break;
                    case "6":
                        retVal = resources_ProfileChange;
                        break;
                    case "8":
                        retVal = resources_SchemaChange;
                        break;
                    case "10":
                        retVal = resources_Undelete;
                        break;
                    case "14":
                        retVal = resources_AuditMaskChange;
                        break;
                    case "30":
                        retVal = resources_SecGroupCreate;
                        break;
                    case "31":
                        retVal = resources_SecGroupDelete;
                        break;
                    case "32":
                        retVal = resources_SecGroupMemberAdd;
                        break;
                    case "33":
                        retVal = resources_SecGroupMemberDel;
                        break;
                    case "34":
                        retVal = resources_SecRoleDefCreate;
                        break;
                    case "35":
                        retVal = resources_SecRoleDefDelete;
                        break;
                    case "36":
                        retVal = resources_SecRoleDefModify;
                        break;
                    case "37":
                        retVal = resources_SecRoleDefBreakInherit;
                        break;
                    case "38":
                        retVal = resources_SecRoleBindUpdate;
                        break;
                    case "39":
                        retVal = resources_SecRoleBindInherit;
                        break;
                    case "40":
                        retVal = resources_SecRoleBindBreakInherit;
                        break;
                    default:
                        retVal = id;
                        break;

                }
                return retVal;
            }

            function itemTypeParser(id) {
                var retVal = "";return retVal;
                var itemTypesObj = JSON.parse(itemTypes);
                for (var i = 0; i < itemTypesObj.length && retVal == ""; i++) {
                    if (itemTypesObj[i].Value == id) {
                        retVal = itemTypesObj[i].Name;
                    }
                }
                return retVal;
            }

            function isValidEvent(Event) {
                var retVal = false;

                switch (Event.toString()) {
                    case "1":
                        retVal = true;
                        break;
                    case "2":
                        retVal = true;
                        break;
                    case "3":
                        retVal = true;
                        break;
                    case "4":
                        retVal = true;
                        break;
                    case "5":
                        retVal = true;
                        break;
                    case "6":
                        retVal = true;
                        break;
                    case "8":
                        retVal = true;
                        break;
                    case "10":
                        retVal = true;
                        break;
                    case "14":
                        retVal = true;
                        break;
                    case "30":
                        retVal = true;
                        break;
                    case "31":
                        retVal = true;
                        break;
                    case "32":
                        retVal = true;
                        break;
                    case "33":
                        retVal = true;
                        break;
                    case "34":
                        retVal = true;
                        break;
                    case "35":
                        retVal = true;
                        break;
                    case "36":
                        retVal = true;
                        break;
                    case "37":
                        retVal = true;
                        break;
                    case "38":
                        retVal = true;
                        break;
                    case "39":
                        retVal = true;
                        break;
                    case "40":
                        retVal = true;
                        break;
                    default:
                        retVal = false;
                        break;
                }
                return retVal;
            }

            function userParser(userId) {
                var retVal = "";return retVal;
                for (var i = 0; i < GetMainParentWindow(window).allUsers.length && retVal == ""; i++) {
                    if (GetMainParentWindow(window).allUsers[i].UserId == userId) {
                        retVal = GetMainParentWindow(window).allUsers[i].DisplayName
                    }
                }
                return retVal;
            }

            function dateRenderer(value) {
                var retVal = "";
                if (value != null && value != "") {
                    retVal = "<span style='display:none'>" + value + "</span>";
                    var dateSeparator = '/';
                    var timeSeparator = ":";
                    var date;
                    if (value.split("-").length == 3) {
                        date = new Date(value.replace(/-/g, "/"));
                    } else {
                        date = new Date(value.match(/\d+/)[0] * 1);
                    }

                    var day = date.getDate();
                    day = (day < 10 ? '0' : '') + day;
                    retVal += day + dateSeparator;
                    var month = (date.getMonth() + 1);
                    month = (month < 10 ? '0' : '') + month;
                    retVal += month + dateSeparator;
                    retVal += date.getFullYear();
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
                    //var seconds = date.getSeconds();
                    //seconds = (seconds < 10 ? '0' : '') + seconds;
                    //retVal += "00" + timeSeparator;
                    //retVal = retVal.substring(0, retVal.lastIndexOf(timeSeparator));
                }
                return retVal;
            }

            function AuditSearching() {

                var fromDate = $("#txtFrom").val();
                var toDate = $("#txtTo").val();
                if (fromDate != "" || toDate != "") {
                    $("#txtFrom").css("border-color", "");
                    if (fromDate == "") {
                        $("#txtFrom").css("border-color", "red", "important");
                        GetMainParentWindow(window).alertMessage(resources_Warning, resources_YouCantLeaveThisBlank, resources_Ok);
                        return false;
                    }
                    $("#txtTo").css("border-color", "");
                    if (toDate == "") {
                        $("#txtTo").css("border-color", "red", "important");
                        GetMainParentWindow(window).alertMessage(resources_Warning, resources_YouCantLeaveThisBlank, resources_Ok);
                        return false;
                    }
                    if (!isDate(fromDate) || !isDate(toDate)) {
                        return false;
                    }
                }
                var fromDateVal = new Date(fromDate.split("/")[2], parseInt(fromDate.split("/")[1]) - 1, fromDate.split("/")[0]).setHours(0, 0, 0, 0);
                var toDateVal = new Date(toDate.split("/")[2], parseInt(toDate.split("/")[1]) - 1, toDate.split("/")[0]).setHours(0, 0, 0, 0);
                if (fromDateVal > toDateVal) {
                    GetMainParentWindow(window).alertMessage(resources_Warning, resources_FromDateLessThanToDate, resources_Ok);
                    return false;
                }
                GetMainParentWindow(window).showLoading();
                $("#DataTableDiv").hide();
                var url = "AuditTrailTracking.html/GetAuditData";
                var eventVal = $("#eventsAudit").scombobox('val');
                if (eventVal.toLowerCase() == "all") {
                    eventVal = "";
                }
                var data = JSON.stringify({ itemId: getQuerystring("itemId", ""), itemType: getQuerystring("itemType", ""), Event: eventVal, fromDate: $("#txtFrom").val(), toDate: $("#txtTo").val(), withChildren: $("#chkWithChilds").is(":checked"), lang: currentLanguage.toLowerCase() == "ar-sa" ? "ar-lb" : currentLanguage });
                CallWebMethod(url, data, function (retVal) {
                    GetMainParentWindow(window).hideLoading();
                    if (retVal.d.indexOf("</error>") > -1) {
                        GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.split("</error>")[0], resources_Ok);
                    } else {
                        var objAudit = JSON.parse(retVal.d);
                        if ($('#DataTable tbody tr').length > 0) {
                            var table = $('#DataTable').DataTable();
                            table.destroy();
                            $('#DataTable').empty();
                        }
                        BuildGrid(objAudit);
                        isOpened = false;
                        openAuditTrailResults();
                        $("#DataTableDiv").show();
                        if ($('#DataTable tbody tr').length > 0) {
                            ResizeDataTableDiv();
                        }
                    }
                }, function (fail) {

                });
            }

            function ResizeDataTableDiv() {
                toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
                $("#DataTableDiv").css("height", "calc(100% - (" + toolbarHeight + "px))");
                var table = $('#DataTable').DataTable();
                table.columns.adjust().draw();
                CheckGridScrollbar();
                CheckGridEmpty();
            }

            function CheckGridEmpty() {
                if ($('#DataTable tbody tr').length == 1 && $('#DataTable tbody tr td').hasClass("dataTables_empty")) {
                    $("#ToggleFilter").click();
                }
            }

            function CheckGridScrollbar() {
                if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $("#DataTableDiv .dataTables_scrollBody").height()) {
                    $("#DataTableDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
                    if ("${se.language1}"=="AR") {
                        $("#DataTableDiv .dataTables_scrollHead").css("margin-left", "15px");
                    }
                    else {
                        $("#DataTableDiv .dataTables_scrollHead").css("margin-right", "15px");
                    }
                }
                else {
                    $("#DataTableDiv .dataTables_scrollHead").css("width", "100%");
                    if ("${se.language1}"=="AR") {
                        $("#DataTableDiv .dataTables_scrollHead").css("margin-left", "0px");
                    }
                    else {
                        $("#DataTableDiv .dataTables_scrollHead").css("margin-right", "0px");
                    }
                }
            }

            function resetSearch() {
                window.location.href = window.location.href;
            }