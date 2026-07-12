var Store = [];
var SelectedIndex;
/*
var calendarLanguage = "${se.language1}";    
if("${se.ctsShowHijri}" == "true")
	var calendarType = 'islamic'; 
else
	var calendarType = 'gregorian';    
*/
if(GetQueryString('DocumentId') != "")
	$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
else
	$('#DocumentIdHidden').val(GetQueryString('docId'))
	
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))  
$("#TransferIdHidden").val(GetQueryString('TransferId'))  
var language = document.getElementById("LanguageIdHidden").value;

$(document).ready(function () {
	
	BuildMainMenu();
    BuildGrid();
});

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMenu(document.getElementById('TokenHidden').value, 'NotesList.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    } else {
        $('#tb_Actions').hide();
    }
}

function BuildGrid() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'documentclassifications&folderId=' + document.getElementById('DocumentIdHidden').value,
        cache: false
    }).done(function (rslt) {
    	console.log(rslt);
        if (rslt == '') {
            $("#table").hide();
            $("#footerDiv").hide();
            $(".datagrid div div.NoNotesLabel").show();
        } else {
        	$(".datagrid div div.NoNotesLabel").hide();
        	for (var i = 0; i < rslt.length; i++) {
        	
        		console.log(rslt[i]);
        		
        		Store.push({ 
            	Id: rslt[i].classificationId, 
            	Classification: rslt[i].descriptionAr, 
            	Type: rslt[i].classificationTypeAr,
            	Agency: rslt[i].agencyId, 
            	AddedBy: rslt[i].createdByUser
            	});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            ///append check box to table
            var checkBoxTd = document.createElement("td");
            var checkBox = document.createElement("input");
            checkBox.type = 'checkbox';
            checkBox.id = "cho_" + i;
            checkBoxTd.appendChild(checkBox);
            tr.appendChild(checkBoxTd);

            CreateHiddenTd(tr, rslt[i].classificationId);
            CreateTd(tr, rslt[i].descriptionAr);
            CreateTd(tr, rslt[i].classificationTypeAr);
            CreateTd(tr, rslt[i].agencyId);
            CreateTd(tr, rslt[i].createdByUser);
            $("#table tbody").append(tr);
            $(tr).click(function () {
                $('#table tbody tr').removeClass("active");
                $(this).addClass("active");
                SelectedIndex = this.id.split('_')[1];
                $('#table tbody tr td input[type="checkbox"]').each(function () {
                    if (this.id != 'cho_' + SelectedIndex) {
                        $(this).prop('checked', false);
                    }
                    else {
                        $(this).prop('checked', true);
                    }
                });
            });
            $('#table').find('tr').dblclick(function () {
                if (this.className != 'Header' && this.className != 'footer') {
                    var index = this.id.split('_')[1];
                    if ($('#ContactUserIdHidden').val() != Store[index].AddedBy || $("#ViewModeHidden").val() == 'True') {
                    	Alert(resources_NoPermissionToEditNote);
                    } else {
                    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ClassificationForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name+ '&classificationId=' + Store[SelectedIndex].classificationId, 300, 200, "${tr.Edit}", false, false);
                    }
                }
            });
        }
    }
    }); 

}

function Add() {
	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ClassificationForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name, 300, 200, "${tr.Add}", false, false);
}

function Edit() {
    if (SelectedIndex != null) {    	
        if ($('#TokenHidden').val() != Store[SelectedIndex].UserId) {
            Alert(resources_NoPermissionToEditNote);
        } else {
        	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ClassificationForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name+ '&classificationId=' + Store[SelectedIndex].classificationId, 300, 200, "${tr.Edit}", false, false);
        }
    } else {
        Alert(resources_SelectOneRow);
    }

}

function Delete() {
    if (SelectedIndex != null) {
        if ($('#ContactUserIdHidden').val() != Store[SelectedIndex].AddedBy) {
            Alert(resources_NoPermissionToDeleteNote);
        } else {
            window.parent.ShowConfirmation(resources_DeleteNote, resources_DeleteNoteConfirmation, function () { window.parent.ConfirmDeleteGeneric(Store[SelectedIndex].Id, 'CTS_DOCUMENT_CLASSIFICATION', 'CTS', 'ifr_ClassificationsTab'); }, null, true);
        }
    } else {
        Alert(resources_SelectOneRow);
    }
}