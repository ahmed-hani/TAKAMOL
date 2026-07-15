$(document).ready(function () {
    //$('#Li_Upload').click(function () {
    //    $("#ScanContainer").css("display", "none");
    //    $("#UploadContainer").css("display", "block");
    //    $('#Li_Upload').siblings().removeClass("active");
    //    $('#Li_Upload').addClass("active");
    //});

    //$('#Li_Scan').click(function () {
    //    //$("#ScanContainer").prepend('<script type="text/javascript" src="Resources/dynamsoft.webtwain.initiate.js"></script>');
    //    //$("#ScanContainer").prepend('<script type="text/javascript" src="Resources/dynamsoft.webtwain.config.js"></script>');
    //    //pageonload();
    //    $("#UploadContainer").css("display", "none");
    //    $("#ScanContainer").css("display", "block");
    //    $('#Li_Scan').siblings().removeClass("active");
    //    $('#Li_Scan').addClass("active");
    //});

    //$('#Li_Upload').click();

    $("#CaptureTabs").tabs();

    $('#Li_Upload').click(function () {
        $('#Li_Upload').siblings().removeClass("active");
        $('#Li_Upload').addClass("active");
    });

    $('#Li_Scan').click(function () {
        $('#Li_Scan').siblings().removeClass("active");
        $('#Li_Scan').addClass("active");
    });

    var ifr_UploadContainer = document.getElementById("ifr_UploadContainer");
 
   // alert(showPage+ "Templates/UploadForm.html&UseFM=yes&" + window.location.href.split("?")[1]);
    ifr_UploadContainer.src = "ShowPage?Template=apps/ects/pdfjs/web/UploadFileRelated/UploadForm.html&" + window.location.href.split("?")[1];
    
    LoadScanner();
});

var isScanLoaded = false;
function LoadScanner() {
    if (!isScanLoaded) {
        isScanLoaded = true;
        var ifr_ScannerContainer = document.getElementById("ifr_ScannerContainer");
        ifr_ScannerContainer.src = "ShowPage?Template=apps/ects/pdfjs/web/UploadFileRelated/ScanForm.html&UseFM=yes&" + window.location.href.split("?")[1];
    }
}

