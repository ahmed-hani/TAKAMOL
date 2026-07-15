$(document).ready(function () {
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value + 'GetDMSReports' 
    }).then(function (data) {
        var html = '';
        data.sort(function (a, b) {
            return (a.Id <= b.Id) ? 1 : -1;
        });
        
        html += "";
        for (var i = 0; i < data.length; i++) { 
                var method = 'OpenReport("' + data[i].Function + '","' + data[i].Text + '");'; 
                html += "<div id='" + data[i].Text.toString().replace(' ', '') + "' class='ReportsPageBox' "
                + "onclick='" + method + "'> "
                + "<img src='apps/dms/scripts/css/images/" + data[i].Image + ".svg' alt='' class='Images reportImage'/>"
                + "<div class='Labels'>"
                + "<label id='lbl" + i + "'>" + data[i].Text + " </label>"
                + "</div>"
                + "</div>"; 
        }  
        $('#mainDiv').append(html);
    });
});
    	

function OpenReport(url, text) {
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url.replace('url:',''), width, height, text, false, function(){},false);
}