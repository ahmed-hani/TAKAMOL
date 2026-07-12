var Store = [];
var CurrentPage = 1;

$(document).ready(function () {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'UserNotifications&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        BuildGrid(data);
    });
    setTimeout(function () { $("#ReferenceNumberInput").focus(); }, 300);
});

function BuildGrid(data) {

    Store = [];
    CurrentPage = 1;
    for (var i = 0; i < data.length; i++) {

        var date = '';
        if (data[i].CreateDate != null && data[i].CreateDate != "") {
        	var array = data[i].CreateDate.split("/");
        	var newDate = array[1]+"/"+array[0]+"/"+array[2];
            var createdDate = new Date(newDate.replace(/-/g, "/")); 
            date = convertDates('gregorian', calendarType, createdDate.getFullYear(), createdDate.getMonth() + 1, createdDate.getDate())
        }
        Store.push({
            Id: data[i].Id, DocumentId: data[i].DocumentId, TransferId: data[i].TransferId, CreateDate: date,
            Reference: data[i].Reference, Sender: data[i].Sender, SenderAr: data[i].SenderAr,
            Note: data[i].Note
        });

        var htmlDiv = '';
        htmlDiv += "<img src='apps/ctsc/images/Resources/previous.PNG' id='PreviousImage' title='" + resources_Previous + "' style='cursor: pointer; width: 10px;'/> " + resources_Page + " <select id='PagingSelect' class='pagingSelect'> ";

        var liCount = data.length;

        var options = '';
        for (var j = 0; j < liCount ; j++) {
            var page = j + 1;
            options += "<option value=" + page + ">" + page + "</option>";
        }

        htmlDiv += options + "</select>" + resources_Of + " " + liCount;

        htmlDiv += " <img src='apps/ctsc/images/Resources/next.PNG' id='NextImage' title='" + resources_Next + "' style='cursor: pointer; width: 10px;'/>";
        $('#footerDiv .Paging').html(htmlDiv);

        $('#PreviousImage').click(function () {

            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number > 1 && number <= liCount) {
                $('#PagingSelect').val(number - 1);
                CurrentPage = number - 1;
                Paging(CurrentPage);
            }

        });

        $('#NextImage').click(function () {
            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number < liCount && number >= 1) {
                $('#PagingSelect').val(number + 1);
                CurrentPage = number + 1;
                Paging(CurrentPage);
            }

        });

        $('#PagingSelect').change(function () {
            var number = parseInt($('#PagingSelect').find(":selected").val());
            if (number <= liCount && number >= 1) {
                CurrentPage = number;
                Paging(CurrentPage);
            }

        });
    }
    Paging(CurrentPage);
}

function Paging(index) {
    if (Store.length > 0 && Store != null) {
        var record = Store[index - 1];
        $('#ReferenceNumberInput').val(record.Reference);
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            $('#SenderInput').val(record.SenderAr);
        } else {
            $('#SenderInput').val(record.Sender);
        }
        $('#DateInput').val(record.CreateDate);
        $('#NoteInput').val(record.Note);
        $('#IdHidden').val(record.Id);
    } else {
        $('#ReferenceNumberInput').val('');
        $('#SenderInput').val('');
        $('#DateInput').val('');
        $('#NoteInput').val('');
        $('#IdHidden').val('');
    }
}

function Delete() {
    if ($('#IdHidden').val() != '') {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'DeleteNotifications&token=' + document.getElementById("TokenHidden").value + '&id=' + $('#IdHidden').val()
        }).then(function (data) {
            BuildGrid(data);
        });
    }
}