$(document).ready(function () {
    $("#CaptureTabs").tabs();

    $('#Li_Upload').click(function () {
        $('#Li_Upload').siblings().removeClass("active");
        $('#Li_Upload').addClass("active");
    });

    var ifr_UploadContainer = document.getElementById("ifr_UploadContainer");
    ifr_UploadContainer.src = showPage+ "Templates/UploadForm.html&" + window.location.href.split("?")[1];
    
//    LoadScanner();
});

var isScanLoaded = false;
function LoadScanner() {
    if (!isScanLoaded) {
        isScanLoaded = true;
        var ifr_ScannerContainer = document.getElementById("ifr_ScannerContainer");
        ifr_ScannerContainer.src = showPage+ "Templates/Resources/ScanForm.html&UseFM=yes&" + window.location.href.split("?")[1];
    }
}

