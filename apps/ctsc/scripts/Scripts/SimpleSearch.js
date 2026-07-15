var Store = [];
var SelectedIndex;

$(document).ready(function () {

    $('#SearchInput').keypress(function (e) {
        var key = e.which;
        if (key === 13)  // the enter key code
        {
            Search();
            e.stopPropagation();
            e.preventDefault();
            return false;
        }
    });
    // mfd - issue m576
    //document.getElementById("SearchInput").value = unescape(GetQueryString('filter'));
    document.getElementById("SearchInput").value = decodeURIComponent(GetQueryString('filter'));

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
    html += "<th >" + resources_ReferenceNumber + "</th>";
    html += "<th>" + resources_Subject + "</th>";
    html += "<th>" + resources_From + "</th>";
    html += "<th>" + resources_To + "</th>";
    html += "<th>" + resources_Date + "</th>";
    html += "<th>" + resources_Purpose + "</th>";
    html += "<th>" + resources_Category + "</th>";
    html += "<th>" + resources_Priority + "</th>";
    html += "<th class='Hidden'>Id</th>";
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
        Alert(resources_FillSearchCriteria);
        $('#table').html('');
    } else {
        SelectedIndex = null;
        Store = [];
        //aaa -> 265
        var where=" (LOWER(REFERENCE_NUMBER) LIKE LOWER('%"+$('#SearchInput').val()+"%')  OR LOWER(LABEL) LIKE LOWER('%"+$('#SearchInput').val()+"%'))" ;
        // var where=" LOWER(REFERENCE_NUMBER) LIKE LOWER('%"+$('#SearchInput').val()+"%') " ;
        //aaa m265 <-
         
        if (typeof (where) != "boolean") {
            if (where != '') {
                document.getElementById('grid_ifr').name=where;
                var url = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=CTS&TableName=CTS_FOLDER_TRANSFER&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere=SimpleSearch";
                document.getElementById("grid_ifr").src=url
                    $("#DisplaySearchResult").show();
                    isOpened = false;
            } else {
                Alert(resources_FillSearchCriteria);
            }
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

function Clear() {
    $('#SearchInput').val('');
    $('#table').html('');
}
