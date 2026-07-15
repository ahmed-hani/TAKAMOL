﻿﻿$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$('#TransferIdHidden').val(GetQueryString('TransferId'));
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

var NoteStore = [];


$(document).ready(function () {
	$('#form1').show();
    $('.jqte-test').jqte({
        'titletext': varsTitle
    });
    var jqteStatus = true;
    $(".status").click(function () {
        jqteStatus = jqteStatus ? false : true;
        $('.jqte-test').jqte({
            "status": jqteStatus,
            'titletext': varsTitle
        });
    });
    FillTemplate();
    
    var noteId = GetQueryString('noteId');
    if (noteId != null) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetNote&token=' + document.getElementById('TokenHidden').value + '&noteId=' + noteId + '&documentId=' + ﻿﻿$('#DocumentIdHidden').val() + '&transferId=' + $('#TransferIdHidden').val(),
            cache: false
        }).then(function (data) {
            if (data != null) {
                $('#PrivateInput').prop('checked', data.Private);
                $('.jqte_editor').html(data.Text);
            }
        });
    }
    if (GetQueryString('ViewMode') == 'true') {
        $('#tb_Actions').hide();
    }
    setTimeout(function () { $('.jqte_editor').focus(); }, 500);
});

function FillTemplate() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'NotesTemplates',
        cache: false
    }).then(function (data) {
        var htmlTempalte = "";
        for (var i = 0; i < data.length ; i++) {
            htmlTempalte += "<option value='" + i + "'>" + data[i].Key + "</option>";
            NoteStore.push({ Id: i, Value: data[i].Value });
        }
        $('#NotesInput').html(htmlTempalte);
//        $('#NotesInput').scombobox({
//            beforeOpen: function () {
//                ScomboboxRelativeToParent(this);
//            }
//        });
        $('#NotesInput').change(function () {
            var noteIndex = $('#NotesInput').find(":selected").val();
            $('.jqte_editor').html(NoteStore[noteIndex].Value);
        });
    });
}

var doubleClick = false;
function Save() {
	
    if ($('.jqte_editor').text().trim() == '') {
        Alert(resources_EnterANote);
    }//Bug 2016-12-16_11-45-28 -- Huge notes not saved!!-- [JMS]
    else if($('.jqte_editor').text().length >2000)
    {
    	window.parent.ShowAlert('error', resources_Error, resources_maxLengthJSONString);
    } 
    else {
//            var noteId = GetQueryString('noteId', '');

        if (!doubleClick) {
            doubleClick = true;
            if (GetQueryString("isMulti", "") == "1") {
        var delegateUser;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
                } else {
                    delegateUser = 0;
                }
                data = {
                    token: document.getElementById('TokenHidden').value,
                    documentIds: GetQueryString("DocumentIds", "").split(","),
                    transferIds: GetQueryString("TransferIds", "").split(","),
                    //Bug 2016-12-16_11-48-24 -- [JMS]
                    note: $('.jqte_editor').html(),
                    isPrivate: $('#PrivateInput').prop('checked'),
                    delegatedUserGctId: delegateUser
                };
                postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + 'AddNoteMultiple',
                    data:{"data" :postedData},
//                  contentType: "application/json; charset=utf-8",
//                  dataType: "json",
                    processData: true,
                    error: function (xhr) {
                    }
                }).then(function () {
                    window.parent.CloseDialog();
                }).fail(function (xhr) {
                    alert(xhr);
                });
            } else {
                var noteId = GetQueryString('noteId', '');
                var delegateUser;
                if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                    delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
                } else {
                    delegateUser = 0;
                }
                var data = null;
                var postedData = '';
                var methodName = 'AddNote';
                if (noteId === '') {
                    data = {
                        token: document.getElementById('TokenHidden').value,
                        documentId: document.getElementById('DocumentIdHidden').value,
                        transferId: document.getElementById('TransferIdHidden').value,
                        //Bug 2016-12-16_11-48-24 -- [JMS]
                        note: $('.jqte_editor').html(),
                        isPrivate: $('#PrivateInput').prop('checked'),
                        delegatedUserGctId: delegateUser
                    };
                    postedData = JSON.stringify(data);

                } else {
                    data = {
                        token: document.getElementById('TokenHidden').value,
                        noteId: noteId,
                        documentId: document.getElementById('DocumentIdHidden').value,
                        noteText: $('.jqte_editor').html(),
                        isPrivate: $('#PrivateInput').prop('checked')
                    };
                    postedData = JSON.stringify(data);
                    methodName = 'EditNote';
                }
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + methodName,
                    data:{"data" :postedData},
//                  contentType: "application/json; charset=utf-8",
//                  dataType: "json",
                    processData: true,
                    error: function (xhr) {
                    }
                }).then(function () {
                    window.parent.CloseDialog();
                    var noteFrame = window.parent.document.getElementById("ifr_NotesTab");
                    noteFrame.src = noteFrame.src;
                }).fail(function (xhr) {
                    alert(xhr);
                });
            }
        }
    }
}
