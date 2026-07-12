var Store = [];
var SelectedIndex;
var CurrentPage = 1;
var pageType = getQuerystring('type');
$(document).ready(function () {
    BuildGrid();
    $('#PageNumber').change(function () {
        BuildGrid();
    });

//    BuildMainMenu();
    var html = '';
    if(pageType == '1'){
        html = "<li onclick='DeleteVersion();' ><a><img class='icon' src='apps/dms/css/images/Delete.svg' title='" + resources_Delete + "' />"+ resources_Delete + "</a></li>";
        html+= "<li onclick='RestoreVersion();'><a><img class='icon' src='apps/dms/css/images/Restore.svg' title='" + resources_Restore + "' />"+ resources_Restore + "</a></li>";
        html+= "<li onclick='window.parent.CloseDialog();'><a><img class='icon' src='apps/dms/css/images/CancelDialog.svg' title='" + resources_Cancel + "' />"+ resources_Cancel + "</a></li>";    	
    }
    else{
    	html = "<li onclick='DeleteAttachment();' ><a><img class='icon' src='apps/dms/css/images/Delete.svg' title='" + resources_Delete + "' />"+ resources_Delete + "</a></li>";
    }

    $("#site-toolbarId").append(html);
    setTimeout(function () {
        var winHeight = screen.height;
        $('.datagrid').css('height', (screen.height * 41 / 100) + "px");
    }, 200);
});

function compare(a, b) {
    if (Number(a.VersionLabel) > Number(b.VersionLabel))
        return -1;
    else if (Number(a.VersionLabel) < Number(b.VersionLabel))
        return 1;
    else
        return 0;
}

function cmpVersions (version1,version2){
    var result=1;
    if(typeof version1.VersionLabel!=='object'){ version1=version1.VersionLabel.toString().split('.'); }
    if(typeof version2.VersionLabel!=='object'){ version2=version2.VersionLabel.toString().split('.'); }
    for(var i=0;i<(Math.max(version1.length,version2.length));i++){
        if(version1[i]==undefined){ version1[i]=0; }
        if(version2[i]==undefined){ version2[i]=0; }
        if(Number(version1[i])>Number(version2[i])){
            result=-1;
            break;
        }
        if(version1[i]!=version2[i]){
            break;
        }
    }
    return(result);
}

function BuildGrid() {
	var pageType = getQuerystring('type');
    Store = [];
//    alert(getQuerystring('DocumentId'))
    if(getQuerystring('DocumentId') == "undefined" || getQuerystring('DocumentId') =="" ){
    	return;
    }
    var urlStr = '';
    if(pageType == '1')
	{
    	urlStr = document.getElementById("ActionsUrlHidden").value + 'fileversionhistory&attachUri=' + getQuerystring('DocumentId'); 
	}
    else{
    	urlStr = document.getElementById("ActionsUrlHidden").value + 'filecurrentversion&itemId=' + getQuerystring('DocumentId'); 
    }
    
    var recordCount = $('#PageNumber').val();
    $.ajax({
        url: urlStr,
        cache: false
    }).then(function (data) {
       //2016-12-20_17-10-19: GNE
        var html = '';
        html += "<thead><tr class='Header'>";
        html += "<th > </th>";
        html += "<th>"+resources_VersionNumber+"</th>";
        html += "<th>"+resources_ModifiedDate+"</th>";
        html += "<th>"+resources_ModifiedBy+"</th>";
        html += "<th>"+resources_FileName+"</th>";
        html += "<th>"+resources_Size+"</th>";
        html += "<th>"+resources_ViewDocument+"</th>";
//        html += "<th>"+resources_Comments+"</th>";
//        html += "<th>"+resources_NBOfPages+"</th>";
        html += "</tr></thead><tbody>";
        //var sortedData = _.sortBy(data, 'VersionLabel');
        //data.sort(cmpVersions);

        for (var i = 0; i < data.length; i++) {
            var createdDate = '';
            if (data[i].CreatedDate != null) {
                var dt = new Date(data[i].CreatedDate);
                createdDate = dt.getDate() + "/" + (dt.getMonth() + 1) + "/" + dt.getFullYear();
            }
            var modifiedDate = '';
            if (data[i].ModifiedDate != null) {
                var dt = new Date(data[i].ModifiedDate);
                modifiedDate = dt.getDate() + "/" + (dt.getMonth() + 1) + "/" + dt.getFullYear();
            }

            Store.push({
                VersionLabel: data[i].VersionLabel, CreatedDate: createdDate.get, CreatedBy: data[i].CreatedBy,
//                CheckInComment: data[i].CheckInComment, FileSize: data[i].FileSize, FileUrl: data[i].FileUrl,
                NbOfPages: data[i].NbPages, FileSize: data[i].FileSize, FileUrl: data[i].FileUrl,
                FileName: data[i].FileName, ModifiedDate: modifiedDate, RevisionId: data[i].RevisionId
            });

            if (i >= recordCount) {
                html += "<tr class='body visible' id='trbody_" + i + "'>";
            }
            else {
                html += "<tr class='body' id='trbody_" + i + "'>";
            }

            if(pageType == '1'){
	            if (i != 0) {
	                html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
	            } else {
	                html += "<td > </td>";
	            }
            }
            else{
            	html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
            }

            html += "<td class='body'>" + data[i].VersionLabel + '</td>';
            if (modifiedDate != '') {
                var dt = new Date(data[i].ModifiedDate);
                modifiedDate = convertDates('gregorian', calendarType, dt.getFullYear(), dt.getMonth() + 1, dt.getDate());
            }
            html += "<td class='body'>" + modifiedDate + '</td>';
            html += "<td class='body'>" + data[i].CreatedBy + '</td>';
            html += "<td class='body'>" + data[i].FileName + '</td>';
            html += "<td class='body'>" + data[i].FileSize + '</td>';
//            html += "<td class='body'>" + data[i].NbPages + '</td>';
//            html += "<td class='body'>" + data[i].CheckInComment + '</td>';
            html += "<td class='body'><a formtarget='_blank' onclick='openFile("+data[i].RevisionId+","+getQuerystring('nodeId')+")'><i class='fa fa-eye'></i></a></td>";
            html += '</tr>';
        }
        html += '</tbody>';
        $('#table').html(html);

        var htmlDiv = '';
        htmlDiv += "<img src='apps/ctsc/images/Resources/previous.png' id='PreviousImage' style='cursor: pointer; width: 10px;'/> Page <select id='PagingSelect' class='pagingSelect'> ";

        var length = data.length;
        var liCount;
        if (length % recordCount == 0) {
            liCount = length / recordCount;
        } else {
            var realCount = length / recordCount;
            liCount = parseInt(realCount.toString().split(".")[0]) + 1;
        }
        var options = '';
        for (var j = 0; j < liCount ; j++) {
            var page = j + 1;
            options += "<option value=" + page + ">" + page + "</option>";
        }

        htmlDiv += options + "</select> of " + liCount;
        htmlDiv += " <img src='apps/ctsc/images/Resources/next.png' id='NextImage' style='cursor: pointer; width: 10px;'/>";
        $('#footerDiv .Paging').html(htmlDiv);
        $('#PreviousImage').click(function () {
            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number > 1 && number <= liCount) {
                Paging(number - 1);
                $('#PagingSelect').val(number - 1);
                CurrentPage = number - 1;
            }
        });

        $('#NextImage').click(function () {
            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number < liCount && number >= 1) {
                Paging(number + 1);
                $('#PagingSelect').val(number + 1);
                CurrentPage = number + 1;
            }
        });

        $('#PagingSelect').change(function () {
            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number <= liCount && number >= 1) {
                Paging(number);
                CurrentPage = number;
            }
        });

        $('#table').find('tr').click(function () {
            if (this.className != 'Header' && this.className != 'footer') {
                if ($(this).find('input[type="checkbox"]').length != 0) {
                    $('#table tbody tr').removeClass("active");
                    $(this).addClass("active");

                    var id = this.id.split('_')[1];
                    SelectedIndex = id;
                    $('#table tbody tr td input[type="checkbox"]').each(function () {
                        if (this.id != 'cho_' + id) {
                            $(this).prop('checked', false);
                        }
                        else {
                            $(this).prop('checked', true);
                        }
                    });
                } else {
                    SelectedIndex = null;
                }
            }
        });

    }).fail(function (xhr) {
		alert("alert");
    });
}

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'FileHistory.html', 0, 0, 'apps/ctsc/images/Resources/', 'tb_Actions');
}

function DeleteVersion() {
    if (getQuerystring('readOnly') == "true") {
        Alert(resources_CannotDeleteVersion);
    }
    else {
        if (SelectedIndex != null) {
        	//2016-12-27_10-09-30 GNE
            ShowConfirmation('Delete Version', resources_DeleteVersionConfirmation, function () {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'DeleteFileVersion&versionName=' + Store[SelectedIndex].VersionLabel +'&attachUri=' + getQuerystring('DocumentId'),
                    cache: false
                }).then(function (data) {
                    SelectedIndex = null;
                    BuildGrid();
                });
            }, null, true);
        } else {
        	window.parent.ShowAlert("error",resources_Error, resources_select_version_to_delete);
        }
    }
}

function DeleteAttachment() {
    if (getQuerystring('readOnly') == "true") {
        Alert(resources_CannotDeleteVersion);
    }
    else {
        if (SelectedIndex != null) {
            ShowConfirmation('Delete Attachment', resources_DeleteVersionConfirmation, function () {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'deletelink&docskey=' + Store[SelectedIndex].RevisionId +'&docsDBNAME=dPortal',
                    cache: false
                }).then(function (data) {
                    SelectedIndex = null;
                    BuildGrid();
                });
            }, null, true);
        } else {
        	window.parent.ShowAlert("error",resources_Error, resources_select_version_to_delete);
        }
    }
}

function RestoreVersion() {
    if (getQuerystring('readOnly') == "true") {
        Alert(resources_CannotRestoreVersion);
    }
    else {
        if (SelectedIndex != null) {
        	//2016-12-27_10-09-30 GNE
            ShowConfirmation('Restore Version', resources_RestoreVersionConfirmation, function () {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'RestoreFileVersion&versionName=' + Store[SelectedIndex].VersionLabel +'&attachUri=' + getQuerystring('DocumentId'),
                    cache: false
                }).then(function (data) {
                    SelectedIndex = null;
                    BuildGrid();
                    // mfd - auto close form after restore any version
                    //window.parent.RefreshAttachementTreeWithoutClosePopup();
                    window.parent.RefreshAttachementTree(true);
                });
            }, null, true);
        } else {
        	window.parent.ShowAlert("error",resources_Error, resources_select_version_to_restore);
        }
    }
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

function openFile(attchUri, nodeId){//getdocs:///DocMapCSDOCS.dPortal/2892450
		var frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=getdocs:///DocMapCSDOCS.dPortal/'"+attchUri
		+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read&nodeId=" + nodeId;
		window.open(frmthumbnailsFrame,'_blank','left=0,top=0,width='+top.$("body").width()+'px,height='+top.$("body").height()+'px,toolbar=no,menubar=yes,status=yes,resizable=yes');
}