function CheckOutFile() {

    //document.getElementById("btn_CheckOutFile").click();
    
    jQuery.ajax({
        url: 'VIPViewer.aspx/CheckOutFile',
        type: "POST",
        dataType: "json",
        data: "{'txtSiteId': '" + document.getElementById('txtSiteId').value + "','txtWebId': '" + document.getElementById('txtWebId').value + "','txtFileId': '" + document.getElementById('txtFileId').value + "'}",
        contentType: "application/json; charset=utf-8",
        success: function (data) {
            
            var result = data.d;
            if (result == "failure") {
                window.parent.ShowAlert('error', "", "Could not check out the file");
            }
        },
        error: function (error) {
            
            window.parent.ShowAlert('error', "", "An unknown error occured");
        }
    });
}

function Refresh() {

    //window.location.href = "iPadApp://reload";
	location.reload();
}

function PrintWithoutAnnotationsold() {
    
    var menu = document.getElementById('printbar');
    menu.classList.add('hidden');
    var url = document.getElementById("hd_CurrentDocumentUrl").value;
    LoadAndPrint(url);
    
}

function PrintWithAnnotationsold() {
   
    var pdfFilePath = document.getElementById("hd_PdfFilePath").value;
    alert(pdfFilePath);
    var pdfPathFolders = pdfFilePath.split("/");
    var pdfFileName = pdfPathFolders[pdfPathFolders.length - 3] + "/" + pdfPathFolders[pdfPathFolders.length - 2] + "/" + pdfPathFolders[pdfPathFolders.length - 1];
    window.location.href = "iPadApp://printFile?fileName=" + pdfFileName;
    //var barcodeImageContainer = $(".img_defaultBarcode").parent().parent();
    //var scaleValue = PDFView.currentScaleValue;

    //jQuery.ajax({
    //    url: 'VIPViewer.aspx/BurnDocumentAnnotations',
    //    type: "POST",
    //    dataType: "json",
    //    async: true,
    //    data: "{'pdfFileUrl': '" + document.getElementById("hd_CurrentDocumentUrl").value +
    //    "','contactID': '" + document.getElementById('hd_ContactId').value +
    //    "','structureID': '" + document.getElementById('hd_StructureId').value +
    //    "','defaultBarcodePath': '" + document.getElementById('hd_DefaultBarcodePath').value +
    //    "','CTSCurrentDocumentID': '" + document.getElementById('hd_CTSCurrentDocumentID').value +
    //    "','OriginalMailPhysicalId': '" + document.getElementById('hd_OriginalMailPhysicalId').value +
    //    "','CTSDocumentId': '" + document.getElementById('hd_CTSDocumentId').value +
    //    "','BarcodeX': '" + (barcodeImageContainer.length > 0 ? Math.floor($(barcodeImageContainer).css("left").replace("px", "") / scaleValue) : "none") +
    //    "','BarcodeY': '" + (barcodeImageContainer.length > 0 ? Math.floor($(barcodeImageContainer).css("top").replace("px", "") / scaleValue) : "none") +
    //    "','action': 'print'}",

    //    contentType: "application/json; charset=utf-8",
    //    success: function (data) {
            
    //        var result = data.d;
    //        if (result == "failure") {
    //            window.parent.ShowAlert('error', "", "Could not print the file");
    //        }
    //        else {
    //            LoadAndPrint(result);
    //        }
    //    },
    //    error: function (error) {
            
    //        window.parent.ShowAlert('error', "", "An unknown error occured");
    //    }
    //});
}

function DownloadWithAnnotations() {
    //    var menu = document.getElementById('downloadbar');
    //    menu.classList.add('hidden');
    
    var barcodeImageContainer = $(".img_defaultBarcode").parent().parent();
    var scaleValue = PDFView.currentScaleValue;

    jQuery.ajax({
        url: 'VIPViewer.aspx/BurnDocumentAnnotations',
        type: "POST",
        async: true,
        dataType: "json",
        data: "{'pdfFileUrl': '" + document.getElementById("hd_CurrentDocumentUrl").value +
        "','contactID': '" + document.getElementById('hd_ContactId').value +
         "','structureID': '" + document.getElementById('hd_StructureId').value +
        "','defaultBarcodePath': '" + document.getElementById('hd_DefaultBarcodePath').value +
        "','CTSCurrentDocumentID': '" + document.getElementById('hd_CTSCurrentDocumentID').value +
        "','OriginalMailPhysicalId': '" + document.getElementById('hd_OriginalMailPhysicalId').value +
        "','CTSDocumentId': '" + document.getElementById('hd_CTSDocumentId').value +
        "','BarcodeX': '" + (barcodeImageContainer.length > 0 ? Math.floor($(barcodeImageContainer).css("left").replace("px", "") / scaleValue) : "none") +
        "','BarcodeY': '" + (barcodeImageContainer.length > 0 ? Math.floor($$(barcodeImageContainer).css("top").replace("px", "") / scaleValue) : "none") +
        "','action': 'download'}",
        contentType: "application/json; charset=utf-8",
        success: function (data) {
            
            var result = data.d;
            if (result == "failure") {
                window.parent.ShowAlert('error', "", "Could not download the file");
            }
            else {
                PDFViewerApplication.downloadWithAnnotations(result);
            }

        },
        error: function (error) {
            
            window.parent.ShowAlert('error', "", "An unknown error occured");
        }
    });
}

function DownloadWithoutAnnotations() {
    var menu = document.getElementById('downloadbar');
    menu.classList.add('hidden');
}

function PreviewDocTemplate() {
    
    document.getElementById('linkMe').href = document.getElementById("hd_CurrentDocumentSPUrl").value.replace('.pdf', '.docx');
    DispEx(document.getElementById('linkMe'), event, 'TRUE', 'FALSE', 'FALSE', 'SharePoint.OpenDocuments.3', '1', 'SharePoint.OpenDocuments', '', '', '', '9', '1', '0', '0x7fffffffffffffff', '', '');
    
}

function ConfirmRefreshViewer(url) {
    //var executionWindow = window.parent.GetDesignParent(document.location.pathname.match(/[^\/]+$/)[0]);
    //setTimeout(function () {
    //    window.parent.ShowConfirmation("تأكيد",
    //                                   "لقد تم تعديل الوثيقة, هل تريد اعادة تحميل الصفحة؟",
    //                                   "executionWindow.document.getElementById('hd_ConvertToPDFOnRefresh').value = 'true'; executionWindow.Refresh()", '',
    //                                    executionWindow);
    //}, 300);
}
