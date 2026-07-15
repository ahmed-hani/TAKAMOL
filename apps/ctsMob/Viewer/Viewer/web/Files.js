function ShowFilesView(attachmentsArray) {
    var mainContainer = document.getElementById("mainContainer");
    $(mainContainer).css("margin-left", "5.6em");

    var sideBarContainer = document.getElementById("sidebarContainer");
    $(sideBarContainer).css("margin-left", "5.5em");

    var filesBar = document.getElementById("filesView");

    CreateOriginalMailView(filesBar, 50);

    $(attachmentsArray).each(function (index) {
        CreateFileView(filesBar, 35, this.Id, this.Title, this.SPUrl, this.ServerUrl);
    });
}

function CreateOriginalMailView(parent, marginTop) {

    var container = document.createElement("div");
    //$(container).css("margin", marginTop + "px 5px 0 5px");

    var currentDocumentId = document.getElementById("hd_CurrentDocumentPhysicalId").value;
    var originalMailId = document.getElementById('TxtCtsDocId').value;

    if (originalMailId == currentDocumentId) {//original mail is selected
        container.classList.add("FileSelection");
    }

    var originalMailButton = document.createElement("IMG");
    originalMailButton.src = "../../Images/folder.png";
    originalMailButton.title = "البريد الأصلي";
    $(originalMailButton).css("float", "left");
    $(originalMailButton).css("cursor", "pointer");
    $(originalMailButton).css("padding", "1.5em 1em");
    $(originalMailButton).css("margin", "0.25em");
    $(originalMailButton).addClass("viewerFile");
    //$(originalMailButton).css("width", "70%");

    container.addEventListener("click", function () {

        $(".FileSelection").each(function () {
            this.classList.remove("FileSelection");
        });
        container.classList.add("FileSelection");

        document.getElementById('hd_CurrentDocumentPhysicalId').value = document.getElementById('TxtCtsDocId').value;
        document.getElementById('hd_ReloadType').value = "1";
        document.getElementById('btn_Reload').click();
    });

    //    var originalMailLabel = document.createElement("div");
    //    originalMailLabel.innerHTML = "Original Mail";
    //    $(originalMailLabel).css("text-align", "center");
    //    $(originalMailLabel).css("color", "white");
    //    $(originalMailLabel).css("padding-top", "30px");
    //    $(originalMailLabel).css("font-family", "\"Droid Arabic Kufi\", \"sans-serif\" !important");
    //    $(originalMailLabel).css("font-size", "10px");
    //    container.appendChild(originalMailLabel);

    container.appendChild(originalMailButton)
    parent.appendChild(container);
}

function CreateFileView(parent, marginTop, fileId, fileTitle, spurl, fileUrl) {

    var container = document.createElement("div");
    //$(container).css("margin", marginTop + "px 5px 0 5px");

    var currentDocumentId = document.getElementById("hd_CurrentDocumentPhysicalId").value;

    if (fileId == currentDocumentId) {//current file is selected
        container.classList.add("FileSelection");
    }

    var fileButton = document.createElement("IMG");
    fileButton.src = "../../Images/file.png";
    fileButton.title = "المرفقات";
    $(fileButton).css("float", "left");
    $(fileButton).css("cursor", "pointer");
    $(fileButton).css("padding", "1.5em 1em");
    $(fileButton).css("margin", "0.25em");
    $(fileButton).addClass("viewerFile");
    //$(fileButton).css("width", "70%");

    container.addEventListener("click", function () {

        $(".FileSelection").each(function () {
            this.classList.remove("FileSelection");
        });
        container.classList.add("FileSelection");

        
        jQuery.ajax({
            url: 'VIPViewer.aspx/DownloadAttachment',
            type: "POST",
            async: true,
            dataType: "json",
            data: "{'fileName': '" + fileTitle +
            "','fileSPUrl': '" + spurl +
            "','documentPhysicalId': '" + fileId +
            "','contactID': '" + document.getElementById('hd_ContactId').value +
            "','structureID': '" + document.getElementById('hd_StructureId').value +
            "','signaturePath': '" + document.getElementById('hd_SignaturePath').value +
            "','defaultBarcodePath': '" + document.getElementById('hd_DefaultBarcodePath').value +
            "','pdfFilePath': '" + document.getElementById('hd_PdfFilePath').value +
            "','CTSDocumentId': '" + document.getElementById('hd_CTSDocumentId').value +
            "','OriginalMailPhysicalId': '" + document.getElementById('hd_OriginalMailPhysicalId').value + "'}",
            contentType: "application/json; charset=utf-8",
            success: function (data) {
                
                var result = JSON.parse(data.d);
                if (result == "failure") {
                    window.parent.ShowAlert('error', "", "Could not check out the file");
                }
                else {
                    document.getElementById("hd_CanEditPdfPages").value = "true"; //---NGH >> attachments are never based on word templates > user can edit attachment file pages

                    var canEditPdfDocument = result['CanEditPdfDocument'];
                    CheckCanEditPdfDocument(canEditPdfDocument);

                    var canUnsignPdfDocument = result['CanUnsignDocument'];
                    CheckCanUnsignPdfDocument(canUnsignPdfDocument);

                    PDFViewerApplication.open(result['DocumentUrl'], 0);

                    $("#editTemplate").css("display", "none");
                    $("#secondaryEditTemplate").css("display", "none"); //hide edit template button in attachments

                    // document.getElementById("hd_DocumentURL").value = result['DocumentUrl'];
                    document.getElementById("hd_CurrentDocumentPhysicalId").value = fileId;
                    document.getElementById("hd_CurrentDocumentName").value = fileTitle;
                    document.getElementById("hd_CurrentDocumentSPUrl").value = spurl;
                    document.getElementById("hd_CurrentDocumentUrl").value = result['DocumentUrl'];
                    document.getElementById("hd_CTSCurrentDocumentID").value = fileId;

                    document.getElementById('hd_AnnotationsArray').value = JSON.stringify(result['AnnotationsArray']);
                    AnnotationsArray = result['AnnotationsArray'];
        
                }
            },
            error: function (error) {
                
                window.parent.ShowAlert('error', "", "An unknown error occured");
            }
        });
    });

    //    var fileLabel = document.createElement("div");
    //    fileLabel.innerHTML = "Attachments"; //fileTitle;
    //    $(fileLabel).css("text-align", "center");
    //    $(fileLabel).css("color", "white");
    //    $(fileLabel).css("padding-top", "30px");
    //    $(fileLabel).css("font-family", "\"Droid Arabic Kufi\", \"sans-serif\" !important");
    //    $(fileLabel).css("font-size", "10px");
    //    container.appendChild(fileLabel);

    container.appendChild(fileButton);
    parent.appendChild(container);
}
