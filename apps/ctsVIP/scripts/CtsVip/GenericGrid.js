﻿﻿var purposeId = 0;
var columns = [];
var table;

function BuildGrid(statusId, element) {
	
	if (element == null) {
        $("#StatusNavigation li.active").removeClass("active");
        $("#StatusNavigation li:first-child").addClass("active");
    }
    else {
        $(element).parent().siblings().removeClass("active");
        $(element).parent().addClass("active");
    }
    if ($('#MailboardTable tbody tr').length > 0) {
        var table = $('#MailboardTable').DataTable();
        table.destroy();
        $('#MailboardTable').empty();
    };
    document.getElementById('StatusIdHidden').value = statusId;
    
    $(".gridContainerFilter .dropdown-menu li").removeClass("active");
    $(".gridContainerFilter .dropdown-menu li:first").addClass("active");
    $(".gridContainerFilter .dropdown a span:first").html($(".gridContainerFilter .dropdown-menu li.active a").html());
    
    //SAUVIPUPDATE260218
    $("#orderByDate").parent().addClass("dropup");
    //SAUVIP05032018
    // GetGridDataWithWhere("and (TRANSFER_TYPE='TO') and TRANSFER_PURPOSE != '29'");
    // SAUUPDATE20032018
//    alert(additionalWhere);
   
     GetGridDataWithWhere(additionalWhere);
//    GetGridData();
}

function GetGridData() {
	
    if ($("div#myOverlay").is(':hidden')) {
        GetHomeParentWindow(window).ShowMask();
    }
    var statusId = (document.getElementById('StatusIdHidden').value == '' || document.getElementById('StatusIdHidden').value == null || document.getElementById('StatusIdHidden').value == undefined) ? 1 : document.getElementById('StatusIdHidden').value;
    // var whereCondition = " 1 = 1 ";
    var whereCondition = " ";
    var methodName = "";
    if (statusId == 1 || statusId == 59) {
        //Get New Correspondences
        if (statusId == 1) {
            if (purposeId == 32 ||purposeId == 33||purposeId == 34||purposeId == 35) {
                methodName = "GetInboxTasks";
            }
            else {
                methodName = "GetInboxTasksWithPurpose";
            }
        }
            //Get Sent Correspondences
        else {
            if (statusId == 59) {
                if (purposeId == 0) {
                    methodName = "GetSentTasksWithoutCategory";
                }
                else {
                    methodName = "GetSentTasksWithPurpose";
                }
            }
        }
    }
    else {
        //Get Completed
        if (purposeId != 0) {
            whereCondition += " and transfer_purpose ='" + purposeId + "' and  Status ='Closed'";
        }
        else {
           // whereCondition = "{Status} ='58' and $ {Status} != 67";
           //SAUVIPUPDATE260218
        //whereCondition +=" and Status ='Closed'";
         }
        var methodName = "CompletedTasks";
        }
    
    var type = (document.getElementById('typeCor').value == '' || document.getElementById('typeCor').value == null || document.getElementById('typeCor').value == undefined) ? '' : document.getElementById('typeCor').value;
    //whereCondition += " and type like '%"+type+"%'";
//        var methodName = document.getElementById("ActionsUrlHidden").value + "AdvancedSearchGlobal";
//    var data = JSON.stringify({
//        token: document.getElementById("TokenHidden").value,
//            delegatedUserGctId: 0,
//            where: whereCondition,
//        recordNumber: 0,
//        pageSize: 7
//    });
//    CallWebMethod(methodName, data, function (data) {
            var tableId = "MailboardTable";
   //     var columns = [];
     //       var resultData = data.AdvancedSearchGlobalResult.data;
    columns = GetColumns();
    
    var dataUrl = document.getElementById("ActionsUrlHidden").value + 'Handler';//document.getElementById("RootUrlHidden").value + "/Handler.aspx";
    FillGridProcessing(columns, dataUrl, tableId, function (data) {
        data.delegateUserGcId = 0;
        data.search = whereCondition;
        // data.search = encodeURI(whereCondition);
        data.type   = type;
        data.methodName = methodName;
        data.purpose = purposeId;
        return data;
    }, methodName);
//    });
//    }
}

function GetColumns() {
    var columns = [];
    columns.push({
        "data": "Purpose.Value",
        "type": "Purpose"
    });
    columns.push({
        "data": "BaseDocument.Subject",
        "type": "Subject"
    });
    columns.push({
        "data": "BaseDocument.ReferenceNumber",
        "type": "ReferenceNumber"
    });
    return columns;
}

function FillGrid(columns, data, tableId, statusId) {
    table = $('#' + tableId).DataTable({
        destroy: true,
        "language": {
            "zeroRecords": resources_NoMatchingRecordsFound,
            "info": resources_Showing + " " + resources_Page + " _PAGE_ " + resources_Of + " _PAGES_",
            "infoEmpty": resources_ShowingZeroEntries,
            "sProcessing": resources_Processing,
            "infoFiltered": "(" + resources_FilteredFrom + " _MAX_ " + resources_TotalEntries + ")",
            "sEmptyTable": resources_NoDataAvailableInTable,
            oPaginate: {
                "sFirst": resources_First,
                "sLast": resources_Last,
                "sNext": resources_Next,
                "sPrevious": resources_Previous
            }
        },
        data: data,
        "deferRender": true,//bea - CTSVIP
        columns: columns,
        "searching": false,
        "lengthChange": false,
        "pageLength": 20,
        "order": [[0, "desc"]],
        /*  */
        createdRow: function (row, data, index, fullData) {  
            var viewMode = "";
            $(row).dblclick(function () {
                //        window.parent.OpenCorrespondence(data, data.BaseDocument.DocumentId, data.BaseDocument.Subject, data.TransferId, true, false, viewMode);
                GetHomeParentWindow(window).Open(data, $(this),"SearchTasks");
            });
        },
        columnDefs: [
            {
                'targets': 0,
                'className': 'MailTypeRow',
                'render': function (data, type, fullData, meta) {
                    var purposeText = "";
                    if(fullData.Purpose != null)
                    {
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        purposeText = fullData.Purpose.TextAr;
                    }
                    else {
                        purposeText = fullData.Purpose.Text;
                        }
                    }
                    if (data == 33) {
                        return '<img class="MailTypeIcon RedirectTypeIcon" /><span>' + purposeText + '</span>';
                    } else if (data == 31) {
                        return '<img class="MailTypeIcon SignTypeIcon" /><span>' + purposeText + '</span>';
                    } else {
                        return '<span>' + purposeText + '</span>';
                    }
                }
            },
            {
                'targets': 1,
                'className': 'MailTitleRow',
                'render': function (data, type, fullData, meta) {
                    var structureNameText = "";
                    var fullNameText = "";
                    // mfd - KSA advance search
                    var categoryName = fullData.BaseDocument.DocumentCategory.Name;
                    if (document.getElementById('StatusIdHidden').value == 59) {
                        //if (fullData.BaseDocument.Status != 58) {
                            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                            	if(fullData.TransferReceivedByStructure != null)
                            	{
                                structureNameText = fullData.TransferReceivedByStructure.FullNameAr;
                            	}
                                if (fullData.TransferReceivedByUser != null) {
                                    fullNameText = fullData.TransferReceivedByUser.FullNameAr;
                                }
                            }
                            else {
                            	if(fullData.TransferReceivedByStructure != null)
                            	{
                                structureNameText = fullData.TransferReceivedByStructure.FullName;
                            	}
                                if (fullData.TransferReceivedByUser != null) {
                                    fullNameText = fullData.TransferReceivedByUser.FullName;
                                }
                            }

                            if (fullNameText == "" && structureNameText == "") {
                                return '<span>' + data + '</span><span>' + categoryName + '</span>';
                            }else {
                                if (fullNameText == "") return '<span>' + data + '</span><span>' + resources_TransferredTo+ " : " + structureNameText + '</span><span>' + categoryName + '</span>';
                                else return '<span>' + data + '</span><span>' + resources_TransferredTo + " : " + structureNameText + " / " + fullNameText + '</span><span>' + categoryName + '</span>';
                            }
                        //}
                    } else {
                        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        	if(fullData.TransferSentByStructure != null)
                        	{
                            structureNameText = fullData.TransferSentByStructure.FullNameAr;
                        	}
                        	if(fullData.TransferSentByUser != null)
                        	{
                            fullNameText = fullData.TransferSentByUser.FullNameAr;
                        	}
                        }
                        else {
                         	if(fullData.TransferSentByStructure != null)
                        	{
                            structureNameText = fullData.TransferSentByStructure.FullName;
                        	}
                        	if(fullData.TransferSentByUser != null)
                        	{
                            fullNameText = fullData.TransferSentByUser.FullName;
                        	}
                        }

                    if (fullNameText == "" && structureNameText == "") { 
                        return '<span>' + data + '</span><span>' + categoryName + '</span>';
                    }else { 
                        if (fullNameText == "") return '<span>' + data + '</span><span>' + resources_TransferredFrom + " : " + structureNameText + '</span><span>' + categoryName + '</span>';
                        else return '<span>' + data + '</span><span>' + resources_TransferredFrom + " : " + structureNameText + " / " + fullNameText + '</span><span>' + categoryName + '</span>';
                    }
                }
                }
            },
            {
                'targets': 2,
                'className': 'MailDataRow',
                'render': function (data, type, fullData, meta) {
                    var purposeText;
                    if(fullData.Purpose != null)
                    {
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        purposeText = fullData.Purpose.Text;
                    }
                    else {
                        purposeText = fullData.Purpose.Text;
                           }
                    }
                    var html = "";
                    var transDateHijri = "";
                    if(fullData.TransferDate != null){
                    	transDate = getDate(fullData.TransferDate);
                        transDateHijri = convertDates('gregorian', 'islamic', transDate.split("/")[0], transDate.split("/")[1], transDate.split("/")[2]);
                    }
                	
                    html += '<span>' + resources_ReferenceNumber + " : " + data + '</span><span>' + resources_TransferDate + " : " + transDate + " - " + transDateHijri + '</span>';


                    //Show if read icon
                   /* if (fullData.IsRead != null) {
                        if (fullData.IsRead == true) {
                            html += '<div id="ReadUnreadIcon"><img id="' + fullData.TransferId + "_ReadIcon" + '" class="MailTypeIcon readIcon" title="' + resources_DocumentOpened + dateRenderer(fullData.ReadDate) + '" alt=""/></div>';
                        } else {
                            html += '<div id="ReadUnreadIcon"><img id="' + fullData.TransferId + "_ReadIcon" + '" class="MailTypeIcon newIcon" title="' + resources_New + '" alt="" /></div>';
                        }
                    }*/


                    //If CCed
                    var cced = false;
                    if ((fullData.Purpose != null && fullData.Purpose.Value == 29) || (fullData.TransferType=="CC")) {
                        cced = true;
                        //if (FromMail) {
                        html += '<div><img class="MailTypeIcon ccedIcon" title=' + resources_Copy + ' alt="" /></div>';
                        //} else {
                            //html += '<div><img class="MailTypeIcon" src="apps/ctsVIP/Resources/Images/New.png" /></div>';
                        //}
                    }


                    var receiverName = '';
                    if (fullData.TransferReceivedByUser != null) {
                        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                            receiverName = fullData.TransferReceivedByUser.FullNameAr;
                        } else {
                            receiverName = fullData.TransferReceivedByUser.FullName;
                        }
                    }
                    
                    if (fullData.IsLocked == "true"  && !cced && (document.getElementById('StatusIdHidden').value == 1 || document.getElementById('StatusIdHidden').value == 59)) {
                        //if (FromMail) {
                        html += '<div id="LockUnlockIcon"><img id="' + fullData.TransferId + "_LockIcon" + '" class="MailTypeIcon lockedIcon" title="' + resources_LockedBy + " " + receiverName + (dateRenderer(data.LockDate) == "" ? "" : resources_AtDate + dateRenderer(fullData.LockDate)) + '" alt="" /></div>';
                    } else {
                        html += '<div id="LockUnlockIcon" class="hideElement"><img id="' + fullData.TransferId + "_LockIcon" + '" class="MailTypeIcon lockedIcon" /></div>';
                    }
                    //Show overdue icon
                    var transferDueDate = null;
                    if (fullData.TransferDueDate != null) {
                    	transferDueDate = new Date(fullData.TransferDueDate);
                        transferDueDate.setHours(0, 0, 0, 0);
                        var currentDate = new Date();
                        currentDate.setHours(0, 0, 0, 0);
                        if (transferDueDate < currentDate) {
                            html += '<div><img class="MailTypeIcon overdueIcon" title=' + resources_Overdue + ' alt="" /></div>';
                        }
                    }
                    if (document.getElementById('StatusIdHidden').value != 59 && document.getElementById('StatusIdHidden').value != 58 &&  1==2) {
                        if(fullData.BaseDocument != null)
                        {
                        if (fullData.BaseDocument.Status != 58) {
                            var fullDataJson = JSON.stringify(fullData);
                            if (cced) {
                                html += '<div><a onclick=\'DismissCopyFromGrid(' + fullDataJson + ')\'>' + resources_DismissCced + '</a></div>';
                            }
                            html += '<div><a onclick=\'CompleteFromGrid(' + fullDataJson + ')\'>' + resources_Complete + '</a></div>';
//                            html += '<div><a id="LockUnlockButton" onclick=\'LockUnlockFromGrid(' + fullDataJson + ')\'>' + resources_Lock + '/' + resources_Unlock + '</a></div>';
                            }
                        }
                    }
                    html += '<div><a onclick=\'VisualTrackSearch(' + JSON.stringify(fullData) + ')\'>' + resources_VisualTracking + '</a></div>';
                    html += '<div><a onclick=\'VisualTrackTblSearch(' + JSON.stringify(fullData) + ')\'>' + resources_VisualTrackingTbl + '</a></div>';
                    if (document.getElementById('StatusIdHidden').value === '59') {
                        html += '<div><a onclick=\'Recall(' + JSON.stringify(fullData) + ')\'>' + resources_Recall + '</a></div>';
                    }
                    //bea - CTSVIP
                    html += '<div><a onclick=\'GetHomeParentWindow(window).Open(' + JSON.stringify(fullData) + ', $(this), "SearchTasks");\'>' + resources_Open + '</a></div>';
                    
                    return html;
                }
            }
        ]
    });
}

function FillGridProcessing(columns, dataUrl, tableId, functionData, methodName) {
	
	
debugger;
	table = $('#' + tableId).DataTable({
        destroy: true,
        "language": {
            "zeroRecords": resources_NoMatchingRecordsFound,
            "info": resources_Showing + " " + resources_Page + " _PAGE_ " + resources_Of + " _PAGES_",
            "infoEmpty": resources_ShowingZeroEntries,
            "infoFiltered": "(" + resources_FilteredFrom + " _MAX_ " + resources_TotalEntries + ")",
            "sEmptyTable": resources_NoDataAvailableInTable,
            "sProcessing": resources_Processing,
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
        ajax: {
            url: dataUrl,
            type: 'POST',
            data: functionData,
        },
        "deferRender": false,//bea - CTSVIP
        "searching": false,
        "lengthChange": false,
        "pageLength": 20,
        "order": [[0, "desc"]],
        /*  */
        createdRow: function (row, data, index, fullData) {
            var viewMode = "";
            $(row).addClass("CursorPointer");
            // SAUUPDATE23 start
            var fullDataJson = JSON.stringify(data);
            $(row).attr("data-action",fullDataJson);
            /*$(row).dblclick(function () {
                if (methodName == "SearchTasks") {
                    GetHomeParentWindow(window).Open(data, $(this), methodName);
                } else {
                    GetHomeParentWindow(window).Open(data, $(this));
                }
            });

            var pressTimer;
            $(row).mouseup(function () {
                clearTimeout(pressTimer);
                return false;
            }).mousedown(function () {
                pressTimer = window.setTimeout(function () {
                    GetHomeParentWindow(window).Open(data, $(this));
                }, 1000)
                return false;
            });*/
            $(row).click(function (e) {
            
                var target = e.target.type;
                if(target==undefined || target.toLowerCase()!="checkbox"){
                    if (methodName == "SearchTasks") {
                        GetHomeParentWindow(window).Open(data, $(this), methodName);
                    } else {
                    	
                        GetHomeParentWindow(window).Open(data, $(this));
                    }
                }else{

                }
            });
            
            // SAUUPDATE23 end
        },
        columnDefs: [
        	{   
                'targets': 0,
                'className': 'MailTypeRow',
                'render': function (data, type, fullData, meta) {
                    
                    var purposeText = "";
                    if (methodName == "SearchTasks") {
                        purposeText = fullData.Purpose.Text;
                    }
                    else {
                        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                            purposeText = fullData.Purpose.TextAr;
                        }
                        else {
                            purposeText = fullData.Purpose.Text;
                        }
                    }
                    if (purposeText === null || purposeText === undefined) {
                        purposeText = '';
                    }
                    var html = ""; 
                    var cced = false;
                    if ((fullData.Purpose != null && fullData.Purpose.Value == 29) || (fullData.TransferType=="CC")) {
                        cced = true;
                        html += '<div class="floatIcon"><img src="" class="MailTypeIcon ccedIcon" title=' + resources_Copy + ' alt="" /></div>';
                    }

                    var receiverName = '';
                    if (fullData.TransferReceivedByUser != null) {
                        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                            receiverName = fullData.TransferReceivedByUser.FullNameAr;
                        } else {
                            receiverName = fullData.TransferReceivedByUser.FullName;
                        }
                    }
                    
                    if (fullData.IsLocked == "true" && fullData.TransferredToContact != "true" && !cced && (document.getElementById('StatusIdHidden').value == 1 || document.getElementById('StatusIdHidden').value == 59)) {
                        html += '<div id="LockUnlockIcon" class="floatIcon"><img src="" id="' + fullData.TransferId + "_LockIcon" + '" class="MailTypeIcon lockedIcon" title="' + resources_LockedBy + " " + receiverName + (dateRenderer(data.LockDate) == "" ? "" : resources_AtDate + dateRenderer(fullData.LockDate)) + '" alt="" /></div>';
                    } else {
                        html += '<div id="LockUnlockIcon" class="hideElement floatIcon"><img src="" id="' + fullData.TransferId + "_LockIcon" + '" class="MailTypeIcon lockedIcon" /></div>';
                    }
                    if (fullData.BaseDocument.DocCount != 0) {
                        html += '<div class="floatIcon"><img src="" class="MailTypeIcon attachIcon" title="'+resources_has+' ' + fullData.BaseDocument.DocCount + ' '+resources_Attachmentss+'" alt="" /></div>';
                    }
                    var transferDueDate = null;
                    if (fullData.TransferDueDate != null) {
                        transferDueDate = new Date(fullData.TransferDueDate);
                        transferDueDate.setHours(0, 0, 0, 0);
                        var currentDate = new Date();
                        currentDate.setHours(0, 0, 0, 0);
                        if (transferDueDate < currentDate) {
                            html += '<div><img src="" class="MailTypeIcon  overdueIcon floatIcon" title=' + resources_Overdue + ' alt="" /></div>';
                        }
                    }

                    var checkBox = "<span class='checkBox'><input type='checkbox'></span>";
                    if (data == 33) {
                        return checkBox+'<span>' + purposeText + '</span> <div id="iconsDiv" class="marginIcon">' + html + '</div>';//<img class="MailTypeIcon RedirectTypeIcon" />
                    } else if (data == 32) {
                        return checkBox+'<span>' + purposeText + '</span> <div id="iconsDiv" class="marginIcon">' + html + '</div>';//<img class="MailTypeIcon SignTypeIcon" /><span>
                    } else {
                        return checkBox+'<span>' + purposeText + '</span> <div id="iconsDiv" class="marginIcon">' + html + '</div>';//<img class="MailTypeIcon DefaultTypeIcon" /><span>
                    }
                    
                }

            },
            {
                'targets': 1,
                'className': 'MailTitleRow',
                'render': function (data, type, fullData, meta) {
                    var structureNameText = "";
                    var fullNameText = "";
                    var transferToStructureName = "";
                    var transferToName = "";
                    if (document.getElementById('StatusIdHidden').value == 59) {
                        //if (fullData.BaseDocument.Status != 58) {
                        if (methodName == "SearchTasks") {
                            structureNameText = fullData.TransferReceivedByStructure.FullName;
                            fullNameText = fullData.TransferReceivedByUser.FullName;
                        }
                        else {
                            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                                structureNameText = fullData.TransferReceivedByStructure.FullNameAr;
                                if (fullData.TransferReceivedByUser != null) {
                                    fullNameText = fullData.TransferReceivedByUser.FullNameAr;
                                }
                            }
                            else {
                                structureNameText = fullData.TransferReceivedByStructure.FullName;
                                if (fullData.TransferReceivedByUser != null) {
                                    fullNameText = fullData.TransferReceivedByUser.FullName;
                                }
                            }
                        }
                        var valueData = (data.indexOf("'") > -1 ? data.replace(/'/g, "&apos;") : data);
                        var retVal = "<span title='" + valueData + "'>" + valueData + "</span>";
                        if (data.length > 170) {
                            retVal = "<span title='" + valueData + "'>" + valueData.substring(0, 170) + " ... </span>"
                        }
                        if (!fullNameText && !structureNameText) {
                        	// At this stage, the structureNameText is not filled so there is no internal recipient.
                        	// Check if transfer recipient parameter is set and treat it as an external organization
                            if(fullData.TransferRecipientAR || fullData.TransferRecipientEN)
                            {
                            	structureNameText = $('#LanguageHidden').val().toLocaleLowerCase() == 'ar' ? fullData.TransferRecipientAR : fullData.TransferRecipientEN;
                            	return retVal + '<span>' + resources_TransferredTo + " : " + structureNameText + '</span>'
                            }
                            return retVal;//'<span>' + data + '</span>'
                        }
                        else {
                            if (!fullNameText) return retVal + '<span>' + resources_TransferredTo + " : " + structureNameText + '</span>'
                            else 
                            {
                            	if(!structureNameText)
                            	{
                            		return retVal + '<span>' + resources_TransferredTo + " : " + fullNameText + '</span>'
                            	}
                            	return retVal + '<span>' + resources_TransferredTo + " : " + structureNameText + " / " + fullNameText + '</span>';
                            }
                        }
                        //}
                    } else {

                        if (methodName == "SearchTasks") {
                            structureNameText = fullData.TransferSentByStructure.FullName;
                            fullNameText = fullData.TransferSentByUser.FullName;
                            transferToStructureName = fullData.TransferReceivedByStructure.FullName;
                            transferToName = fullData.TransferReceivedByUser.FullName;
                            console.log("transferToName.....Search: "+transferToName);
                        }
                        else {
                            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                                structureNameText = fullData.TransferSentByStructure.FullNameAr;
                                fullNameText = fullData.TransferSentByUser.FullNameAr;
                                transferToStructureName = fullData.TransferReceivedByStructure.FullNameAr;
                                transferToName = fullData.TransferReceivedByUser.FullNameAr;
                                console.log("transferToName.....language arabic: "+transferToName);
                            }
                            else {
                                structureNameText = fullData.TransferSentByStructure.FullName;
                                fullNameText = fullData.TransferSentByUser.FullName;
                                transferToStructureName = fullData.TransferReceivedByStructure.FullName;
                                transferToName = fullData.TransferReceivedByUser.FullName;
                                console.log("transferToName.....language english: "+transferToName);
                            }
                        }
                        
                        if(data == null)
                        	data = '';
                        
                        var valueData = (data.indexOf("'") > -1 ? data.replace(/'/g, "&apos;") : data);
                        var retVal = "<span title='" + valueData + "'>" + valueData + "</span>";
                        if (data.length > 170) {
                            retVal = "<span title='" + valueData + "'>" + valueData.substring(0, 170) + " ... </span>"
                        }
                        //SAUVIPUPDATE260218
                        if(transferToName && transferToName.trim()!="null null" && transferToName.trim()!="null" ){
                            retVal += '<span>' + resources_TransferredTo + " : " + transferToStructureName + " / " + transferToName + '</span>';
                        }else if(transferToStructureName){
                            retVal += '<span>' + resources_TransferredTo + " : " + transferToStructureName + '</span>';
                        }
                        
                        if (!fullNameText && !structureNameText) {
                        	// At this stage, the structureNameText is not filled so there is no internal recipient.
                        	// Check if transfer recipient parameter is set and treat it as an external organization
                            if(fullData.TransferRecipientAR || fullData.TransferRecipientEN)
                            {
                            	structureNameText = $('#LanguageHidden').val().toLocaleLowerCase() == 'ar' ? fullData.TransferRecipientAR : fullData.TransferRecipientEN;
                            	return retVal + '<span>' + resources_TransferredTo + " : " + structureNameText + '</span>'
                            }
                            return retVal;
                        }
                        else {
                            if (!fullNameText) return retVal + '<span>' + resources_TransferredFrom + " : " + structureNameText + '</span>'
                            else 
                            {
                            	if(!structureNameText)
                            	{
                            		return retVal + '<span>' + resources_TransferredTo + " : " + fullNameText + '</span>'
                            	}
                            	return retVal + '<span>' + resources_TransferredFrom + " : " + structureNameText + " / " + fullNameText + '</span>';
                            }
                        }
                    }
                }
            },
            {
                'targets': 2,
                'className': 'MailDataRow',
                'render': function (data, type, fullData, meta) {
                    var purposeText;
                    if(fullData.Purpose != null)
                    {
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        purposeText = fullData.Purpose.Text;
                    }
                    else {
                        purposeText = fullData.Purpose.Text;
                           }
                    }
                    var html = "";
                    var transDateHijri = "";
                    if(fullData.TransferDate != null)
                        transDate = getDate(fullData.TransferDate);
                    transDateHijri = convertDates('gregorian', 'islamic', transDate.split("/")[2] , transDate.split("/")[0], transDate.split("/")[1]);

                    html += '<span>' + resources_ReferenceNumber + " : " + data + '</span><span>' + resources_TransferDate + " : " + transDate + " - " + transDateHijri + '</span>';
                    // SAUUPDATE23
                    html += '<span>' + resources_CorrType + " : " + window["resources_"+fullData.BaseDocument.Category.toLowerCase()] + "</span>";
                    return html;
                    
                }
            }
        ],
        "initComplete": function (settings, json) {
            if (methodName == "SearchTasks") {
                $("#StatusNavigation").fadeOut("medium", function () {
                    $("#GridContainer").fadeIn("medium").promise().done(function () {
                        $("#MailboardTable").fadeIn("medium", function () {
                            GetHomeParentWindow(window).HideMask();
                        });
                    });
                });
            } else {
                $("#StatusNavigation, #GridContainer").fadeIn("medium").promise().done(function () {
                    $("#MailboardTable").fadeIn("medium", function () {
                        GetHomeParentWindow(window).HideMask();
                    });
                });
            }
            // SAUUPDATE23 start
            var html="";
            $('.gridContainer .actionBtns').html("");
            if (document.getElementById('StatusIdHidden').value != 59 && document.getElementById('StatusIdHidden').value != 58 && document.getElementById('typeCor').value=="All") {        
                html += '<li><a onclick=\'DismissCopyFromGrid()\'>' + resources_DismissCced + '</a></li>';
                html += '<li><a onclick=\'CompleteFromGrid()\'>' + resources_Complete + '</a></li>';
                html += '<li><a onclick=\'AddToFixTransfer()\'>' + resources_AddToFixTransfer + '</a></li>';
//                html += '<li><a id="LockUnlockButton" onclick=\'LockUnlockFromGrid()\'>' + resources_Lock + '/' + resources_Unlock + '</a></li>';
            }
            html += '<li><a onclick=\'VisualTrack()\'>' + resources_VisualTracking + '</a></li>';
            html += '<li><a onclick=\'VisualTrackTbl()\'>' + resources_VisualTrackingTbl + '</a></li>';
            html += '<li><a onclick=\'AcceptTransfer()\'>' + resources_AcceptTransfer + '</a></li>';
            html += '<li><a onclick=\'RejectTransfer()\'>' + resources_RejectTransfer + '</a></li>';
            if (document.getElementById('StatusIdHidden').value === '59' && document.getElementById('typeCor').value=="All") {
                html += '<li><a onclick=\'Recall()\'>' + resources_Recall + '</a></li>';
            }
            
            $('.gridContainer .actionBtns').append(html);
            // SAUUPDATE23 end
        },
        //$.fn.dataTable.ext.errMode = function ( settings, helpPage, message ) { 
        //    console.log(message);
        //};
    });

    $('#' + tableId).on('click', 'tbody td', function (e) {
        var $row = $(this).closest('tr');
        var data = table.row($row).data();
        // SAUUPDATE23
        //$('#' + tableId + " tbody tr.selected").removeClass("selected");
        //$row.addClass('selected');
        $row.toggleClass('selected');
        if(e.target.type==undefined || e.target.type.toLowerCase()!="checkbox"){
            $('#' + tableId + " input[type='checkbox']").prop('checked', false);
            $('#' + tableId + " tbody tr.selected").removeClass("selected");
            $row.addClass('selected');
            $row.find("input[type='checkbox']").prop('checked', true);
        }
        e.stopPropagation();
    });
}

function dateRenderer(value, withoutTime) {
    var retVal = "";
    if (value != null && value != "") {
        retVal = ""; //"<span class='Hidden'>" + value + "</span>";
        var dateSeparator = '/';
        var timeSeparator = ":";
        var date;
        if (value.split("-").length == 3) {
            date = new Date(value.replace(/-/g, "/"));
        } else {
            date = new Date(value.match(/\d+/)[0] * 1);
        }
        var gregorianDueDate = convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate());
        var day = parseInt(gregorianDueDate.split('/')[0]); //date.getDate();
        day = (day < 10 ? '0' : '') + day;
        retVal += day + dateSeparator;
        var month = parseInt(gregorianDueDate.split('/')[1]); //(date.getMonth() + 1);
        month = (month < 10 ? '0' : '') + month;
        retVal += month + dateSeparator;
        retVal += parseInt(gregorianDueDate.split('/')[2]);//date.getFullYear();
        if (typeof (withoutTime) == "undefined") {
            var hours = date.getHours();
            var amPm = resources_AM;
            if (hours > 12) {
                retVal += " " + (hours - 12) + timeSeparator;
                amPm = resources_PM;
            } else if (hours == 12) {
                retVal += " 12" + timeSeparator;
                amPm = resources_PM;
            } else {
                retVal += " " + (hours < 10 ? '0' : '') + hours + timeSeparator;
                amPm = resources_AM;
            }
            var minutes = date.getMinutes();
            minutes = (minutes < 10 ? '0' : '') + minutes;
            retVal += minutes + " " + amPm;
        }
    }
    return retVal;
}


function GetGridDataWithWhere(cond) {
	
	if(cond=='and transfer_to is not null'){
		var deptt=sessionStorage.currentUserDepartment;
		cond='and transfer_to is not null and transfer_to_dept ='+"'"+deptt+"'";
	}
	
//	alert(cond);
    if ($("div#myOverlay").is(':hidden')) {
        GetHomeParentWindow(window).ShowMask();
    }
    var statusId = (document.getElementById('StatusIdHidden').value == '' || document.getElementById('StatusIdHidden').value == null || document.getElementById('StatusIdHidden').value == undefined) ? 1 : document.getElementById('StatusIdHidden').value;
    var whereCondition = "";
    var methodName = "";
    
    
    
    if (statusId == 1 || statusId == 59) {
        if (statusId == 1) {
            if (purposeId == 0) {
                methodName = "GetInboxTasks";
            }else {
                methodName = "GetInboxTasksWithPurpose";
            }
        }else {
            if (statusId == 59) {
                if (purposeId == 0) {
                    methodName = "GetSentTasksWithoutCategory";
                }else {
                    methodName = "GetSentTasksWithPurpose";
                }
            }
        }
    }else {
        if (purposeId != 0) {
            whereCondition += " and transfer_to is not null and transfer_purpose ='" + purposeId + "' ";
        }
        // SAUUPDATE28032018
        //else {
            // whereCondition +=" and Status ='Closed'";
        //}
        var methodName = "CompletedTasks";
    }
    var type = (document.getElementById('typeCor').value == '' || document.getElementById('typeCor').value == null || document.getElementById('typeCor').value == undefined) ? '' : document.getElementById('typeCor').value;
    whereCondition += cond;
    var tableId = "MailboardTable";
    columns = GetColumns();    
    var dataUrl = document.getElementById("ActionsUrlHidden").value + 'Handler';//document.getElementById("RootUrlHidden").value + "/Handler.aspx";
    FillGridProcessing(columns, dataUrl, tableId, function (data) {
    
        data.delegateUserGcId = 0;
        data.search = whereCondition;
        data.type   = type;
        data.methodName = methodName;
        data.purpose = purposeId;
        return data;
    }, methodName);
}
