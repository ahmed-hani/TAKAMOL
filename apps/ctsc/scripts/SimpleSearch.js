var Store = [];
var SelectedIndex;

$(document).ready(function () {

    $('#SearchInput').keypress(function (e) {
        var key = e.which;
        if (key == 13)  // the enter key code
        {
            Search();
            return false;
        }
    });

    document.getElementById("SearchInput").value = GetQueryString('filter');

    $('#PageNumber').change(function () {
        Search();
    });

    if (document.getElementById("SearchInput").value != '') {
        Search();
    } else {
        BuildGridHeader();
    }
    setTimeout(function () { $("#SearchInput").focus(); }, 300);
});

function BuildGridHeader() {
    var html = '';
    html += "<thead><tr class='Header'>";
    html += "<th width='50px'> </th>";
    html += "<th >Reference Number</th>";
    html += "<th>Subject</th>";
    html += "<th>From</th>";
    html += "<th>To</th>";
    html += "<th>Date</th>";
    html += "<th>Purpose</th>";
    html += "<th>Category Name</th>";
    html += "<th>Priority</th>";
    html += "<th class='visible'>Id</th>";
    html += "</tr></thead><tbody>";
    html += '</tbody>';
    $('#table').html(html);
    $("#table").colResizable({
        minWidth: 150,
        fixed: false
    });
}

function Search() {
    if ($('#SearchInput').val() == '') {
        Alert('Please fill the search criteria');
    } else {
        SelectedIndex = null;
        Store = [];
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'SimpleSearch?token='
                + document.getElementById("TokenHidden").value
                + '&filter=' + document.getElementById("SearchInput").value
                + '&recordNumber=0&pageSize=501'
        }).then(function (data) {
            $('#PageSizeLabel').show();
            $('#PageNumber').show();
            Store = [];
            var html = '';
            html += "<thead><tr class='Header'>";
            html += "<th width='50px'> </th>";
            html += "<th >Reference Number</th>";
            html += "<th>Subject</th>";
            html += "<th>Sending Entity</th>";
            html += "<th>Receiving Entity</th>";
            html += "<th>Date</th>";
            html += "<th>Category Name</th>";
            html += "<th class='visible'>Id</th>";
            html += "</tr></thead><tbody>";
            var recordCount = $('#PageNumber').val();
            for (var i = 0; i < data.length; i++) {

                var gctId;
                if (data[i].TransferReceivedByUser != null) {
                    gctId = data[i].TransferReceivedByUser.GctId;
                } else {
                    gctId = '';
                }
                var date = '';
                if (data[i].BaseDocument.DocumentDate != null) {
                    date = new Date(data[i].BaseDocument.DocumentDate.match(/\d+/)[0] * 1).toString("dd/MM/yyyy");
                }
                Store.push({
                    ReferenceNumber: data[i].BaseDocument.ReferenceNumber,
                    Subject: data[i].BaseDocument.Subject,
                    StructureSenderName: data[i].TransferSentByStructure.FullName,
                    StructureReceiverName: data[i].TransferReceivedByStructure.FullName,
                    PurposeText: data[i].Purpose.Text,
                    PriorityText: data[i].BaseDocument.Priority.Text,
                    DocumentDate: date,
                    TransferId: data[i].TransferId,
                    DocumentId: data[i].BaseDocument.DocumentId,
                    ReceivedByUser: gctId,
                    IsLocked: data[i].IsLocked,
                    CategoryName: data[i].BaseDocument.DocumentCategory.Name,
                    PurposeValue: data[i].Purpose.Value,
                    CategoryId: data[i].BaseDocument.Category,
                    TransferredToContact: data[i].TransferredToContact
                });

                var receipients = '';
                for (var z = 0; z < data[i].BaseDocument.Recipient.length; z++) {
                    if (receipients == '') {
                        receipients = data[i].BaseDocument.Recipient[z].FullName;
                    } else {
                        receipients += ',' + data[i].BaseDocument.Recipient[z].FullName;
                    }

                }

                if (i >= recordCount) {
                    html += "<tr class='body visible' id='trbody_" + i + "'>";
                } else {
                    html += "<tr class='body' id='trbody_" + i + "'>";
                }

                html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
                html += "<td class='body'>" + data[i].BaseDocument.ReferenceNumber + '</td>';
                html += "<td class='body'>" + data[i].BaseDocument.Subject + '</td>';
                html += "<td class='body'>" + data[i].BaseDocument.Sender.FullName + '</td>';
                html += "<td class='body'>" + receipients + '</td>';
                html += "<td class='body'>" + date + '</td>';
                html += "<td class='body'>" + data[i].BaseDocument.DocumentCategory.Name + '</td>';
                html += "<td class='body visible'>" + data[i].BaseDocument.DocumentId + '</td>';
                html += '</tr>';

            }

            html += '</tbody>';

            $('#table').html(html);

            var htmlDiv = '';
            htmlDiv += "<img src='../Resources/Images/previous.png' style='cursor: pointer; width: 10px;'  id='PreviousImage'/> Page <select class='pagingSelect' id='PagingSelect'> ";

            var length = data.length;
            var liCount;
            if (length % recordCount == 0) {
                liCount = length / recordCount;
            } else {
                var realCount = length / recordCount;
                liCount = parseInt(realCount.toString().split(".")[0]) + 1;
            }
            var options = '';
            for (var j = 0; j < liCount; j++) {
                var page = j + 1;
                options += "<option value=" + page + ">" + page + "</option>";
            }

            htmlDiv += options + "</select> of " + liCount;

            htmlDiv += " <img src='../Resources/Images/next.png' style='cursor: pointer; vertical-align: middle;'  id='NextImage'/>";
            $('#footerDiv .Paging').html(htmlDiv);


            $('#PreviousImage').click(function () {

                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number > 1 && number <= liCount) {
                    Paging(number - 1);
                    $('#PagingSelect').val(number - 1);
                }

            });


            $('#NextImage').click(function () {
                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number < liCount && number >= 1) {
                    Paging(number + 1);
                    $('#PagingSelect').val(number + 1);
                }

            });

            $('#PagingSelect').change(function () {
                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number <= liCount && number >= 1) {
                    Paging(number);
                }

            });

            $('#table').find('tr').click(function () {
                if (this.className != 'Header' && this.className != 'footer') {
                    $('#table tbody tr').removeClass("active");
                    $(this).addClass("active");

                    var id = this.id.split('_')[1];
                    SelectedIndex = id;
                    $('#table tbody tr td input[type="checkbox"]').each(function () {
                        if (this.id != 'cho_' + id) {
                            $(this).prop('checked', false);
                        } else {
                            $(this).prop('checked', true);
                        }
                    });

                }
            });

            $('#table').find('tr').dblclick(function () {
                if (this.className != 'Header' && this.className != 'footer') {
                    var id = this.id.split('_')[1];
                    var documentId = Store[id].DocumentId;
                    var categoryId = Store[id].CategoryId;
                    var transferId = Store[id].TransferId;
                    var url = "Templates/DocumentMainPage.aspx?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true";
                    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), 'Search', false, false);
                    //window.parent.CreateWindow('OpenDocument', 'Search', url, 1300, 580, true);
                }
            });
        });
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