$(document).ready(function () {
    var browserInfo = getBrowserInfo();
    if (browserInfo == "MSIE 9" || browserInfo == "MSIE 10") {
        $('#TriggerBrowse').hide();
        $('#txt_BrowsedFileName').hide();
    }
    $('#fileUploadInput').hide();
    $('#btn_UploadAttachments').hide();
    
});

function getBrowserInfo() {
    var ua = navigator.userAgent, tem,
    M = ua.match(/(opera|chrome|safari|firefox|msie|trident(?=\/))\/?\s*(\d+)/i) || [];
    if (/trident/i.test(M[1])) {
        tem = /\brv[ :]+(\d+)/g.exec(ua) || [];
        return 'IE ' + (tem[1] || '');
    }
    if (M[1] === 'Chrome') {
        tem = ua.match(/\b(OPR|Edge)\/(\d+)/);
        if (tem != null) return tem.slice(1).join(' ').replace('OPR', 'Opera');
    }
    M = M[2] ? [M[1], M[2]] : [navigator.appName, navigator.appVersion, '-?'];
    if ((tem = ua.match(/version\/(\d+)/i)) != null)
        M.splice(1, 1, tem[1]);
    return M.join(' ');
}


function SetFileName(name) {

    if (name !== '') {
        //if (!validateFileExtension(name)) {

        //    window.parent.ShowAlert("error", resources_Alert, resources_ChooseValidFileType);
        //} else {

        document.getElementById("txt_BrowsedFileName").value = name;
        //}
    }
}

function validateFileExtension(fileName) {
    var allowedToOriginalMail = GetViewerAllowedExtensions();
    var uploadedExtension = fileName.toLowerCase().substring(fileName.lastIndexOf('.'));
    if ($.inArray(uploadedExtension, allowedToOriginalMail) < 0) {

        return false;
    }
    return true;
}

function GetViewerAllowedExtensions() {

    return ['.rtf', '.doc', '.docx', '.png', '.jpg', '.jpeg', '.gif', '.bmp', '.tif', '.tiff', '.pdf', '.ppt', '.pptx', '.xls', '.xlsx'];
}

function TriggerBrowse() {
    $('#fileUploadInput').click();
}

function UploadAttachment() {
    GetHomeParentWindow(window).ShowMask();
    if (document.getElementById("fileUploadInput").value !== '' && $("#txt_BrowsedFileName").val() !== '') {
        var fileUrl = document.getElementById("fileUploadInput").value;
        var fileName = fileUrl.substring(fileUrl.lastIndexOf('\\') + 1);
        var fileData = document.getElementById("fileUploadInput").files[0];
        if (fileData.size === 0) {
            GetHomeParentWindow(window).HideMask();
            Alert(resources_FileEmpty);
        } else {
            $('#btn_UploadAttachments').click();
        }

    } else {
        GetHomeParentWindow(window).HideMask();
    }
}

function clearFileName() {
    document.getElementById("txt_BrowsedFileName").value = "";
}

