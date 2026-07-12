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
        url: document.getElementById("ActionsUrlHidden").value + 'getnotes&token=' + document.getElementById('TokenHidden').value + '&docId=' + document.getElementById('DocumentIdHidden').value+'&delegatedId='+ $('#DelegatedUserGtIdHidden').val(),
        cache: false
    }).done(function (rslt) {
        if (rslt == '') {
            $("#table").hide();
            $("#footerDiv").hide();
            $(".datagrid div div.NoNotesLabel").show();
        } else {
        	$(".datagrid div div.NoNotesLabel").hide();
        	for (var i = 0; i < rslt.length; i++) {
        	var UserNames = "";
        	var delegateOnBehalf = "";
        	if (rslt[i].DelegateFor != null && rslt[i].DelegateFor != "") {
                delegateOnBehalf = rslt[i].UserName + " " + resources_OnBehalfOf + " ";
                UserNames = delegateOnBehalf + rslt[i].DelegateFor;
            }
       	 	else
       	 	{
       	 		UserNames = delegateOnBehalf;
       	 		if(language =="AR")
   	 			{
   	 				UserNames+=	rslt[i].UserNameAr
   	 			}
       	 		else
   	 			{
       	 			UserNames+= rslt[i].UserName;
   	 			}
       	 	}
        	//2017-01-20_12-03-11 [GNE]
        	var title = $('<div>').html(rslt[i].Text)[0].innerText;
        	
            Store.push({ 
            	Id: rslt[i].Id, 
            	Text: rslt[i].Text, 
            	Date: new Date(rslt[i].Date.replace(/-/g, "/")).toString("dd-MM-yyyy"), 
            	UserName: UserNames, 
            	UserId: rslt[i].UserId 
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

            CreateHiddenTd(tr, rslt[i].Id);
            CreateTd(tr, UserNames);
            var noteDate = new Date(rslt[i].Date.replace(/-/g, "/"));
            CreateTd(tr, convertDates('gregorian', calendarType, noteDate.getFullYear(), noteDate.getMonth() + 1, noteDate.getDate()));//new Date(rslt[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            CreateTd(tr, rslt[i].Text,title);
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
                    if ($('#ContactUserIdHidden').val() != Store[index].UserId || $("#ViewModeHidden").val() == 'True') {
                        window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/NotesForm.html&UseFM=yes&ViewMode=true&DocumentId=' + $('#DocumentIdHidden').val() + '&noteId=' + Store[index].Id + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val(), 700, 420, resources_ViewNote, false, false);
                    } else {
                        window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/NotesForm.html&UseFM=yes&DocumentId=' + $('#DocumentIdHidden').val() + '&noteId=' + Store[index].Id + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val(), 700, 420, resources_EditNote, false, false);
                    }
                }
            });
        }
    }
    }); 

}

function Add() {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/NotesForm.html&UseFM=yes&TransferId=' + $('#TransferIdHidden').val() +'&DocumentId=' + $('#DocumentIdHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val(), 700, 420, resources_NewNote, false, false);
}

function Edit() {
    if (SelectedIndex != null) {    	
        if ($('#TokenHidden').val() != Store[SelectedIndex].UserId) {
            Alert(resources_NoPermissionToEditNote);
        } else {
            window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/NotesForm.html&UseFM=yes&DocumentId=' + $('#DocumentIdHidden').val() + '&noteId=' + Store[SelectedIndex].Id + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val(), 700, 420, resources_EditNote, false, false);
        }
    } else {
        Alert(resources_SelectOneRow);
    }

}

function Delete() {
    if (SelectedIndex != null) {
        if ($('#TokenHidden').val() != Store[SelectedIndex].UserId) {
            Alert(resources_NoPermissionToDeleteNote);
        } else {
            window.parent.ShowConfirmation(resources_DeleteNote, resources_DeleteNoteConfirmation, function () { window.parent.ConfirmDeleteNote(Store[SelectedIndex].Id, $('#DocumentIdHidden').val(), $('#TransferIdHidden').val()); }, null, true);
        }
    } else {
        Alert(resources_SelectOneRow);
    }
}


//function Delete() {
//    if (SelectedIndex != null) {
//    	
//        if ($('#TokenHidden').val() != Store[SelectedIndex].UserId) {
//            Alert(resources_NoPermissionToDeleteNote);
//        } else {
//            window.parent.ShowConfirmation(resources_DeleteNote, resources_DeleteNoteConfirmation, function () {
//                window.parent.ConfirmDeleteNote(Store[SelectedIndex].Id);
//                var mainFrame = window.parent.document.getElementById("ifr_NotesTab");
//                //console.log(mainFrame);
//                mainFrame.contentWindow.location.reload(true);
//                //parent.frames["ifr_NotesTab"].window.location.reload();
//                
//            }, null, true);
//        }
//    } else {
//        Alert(resources_SelectOneRow);
//    }
//	 
//}