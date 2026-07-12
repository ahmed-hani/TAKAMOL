$(document).ready(function () {
    $(".LinesButtonId").attr("src", $(".LinesButtonId").attr("src").replace("{StyleFolderName}", imagePath));
    //LoadViewer();
    if (getQuerystring('viewMode', '') == "true") {
        $("#TransferButton, #CompleteButton, #PrepareForSignatureButton").hide();
        $("#noteUl").hide();
        $("#linkUl").hide();
        //$(".toggleMenu > div:nth-child(3)").hide();
        //$(".toggleMenu > div:nth-child(4)").hide();
        //$(".notesForm .container > div:nth-child(2) > .noteInputList").hide();
    }

    //Get the correspondence data
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
    var params = JSON.stringify({
        documentId: getQuerystring('documentId', '')
    });

    CallWebMethod(getDocUrl, params, function (data) {

        var transferData = data.GetDocumentByIdResult;
        $("#correspondenceTitle").text(transferData.Subject);
        $("#correspondenceTitle").attr("title", transferData.Subject);
        $("#correspondenceTitle").dotdotdot({
            height: null
        });
        for (var i = 1; i < 7; i++) {
            var listLi = document.createElement("li");
            listLi.setAttribute("class", "list-group-item");
            var listLiRow = document.createElement("div");
            listLiRow.setAttribute("class", "row");
            var listPropertyNameColumn = document.createElement("div");
            listPropertyNameColumn.setAttribute("class", "col-xs-12");
            var propertyName = document.createElement("span");
            var listPropertyValueColumn = document.createElement("div");
            listPropertyValueColumn.setAttribute("class", "col-xs-12");
            var propertyValue = document.createElement("span");
            switch (i) {
                case 1:
                    propertyName.innerText = resources_ReferenceNumber;
                    propertyValue.innerText = transferData.ReferenceNumber;
                    break;
                case 2:
                    propertyName.innerText = resources_Sender;
                    propertyValue.innerText = transferData.Sender.FullName;
                    if (document.getElementById("LanguageHidden").value.toLowerCase() == "ar") {
                        propertyValue.innerText = transferData.Sender.FullNameAr;
                    }
                    break;
                case 3:
                    propertyName.innerText = resources_TransferDate;
                    propertyValue.innerText = getDate(transferData.DocumentDate);
                    break;
                case 4:
                    propertyName.innerText = resources_DueDate;
                    propertyValue.innerText = getDate(transferData.DueDate);
                    break;
                case 5:
                    propertyName.innerText = resources_Subject;
                    propertyValue.innerText = transferData.Subject;
                    break;
                case 6:
                    propertyName.innerText = resources_Instructions;
                    propertyValue.innerText = transferData.Comments;
                    break;
            };
            $(listPropertyNameColumn).append(propertyName);
            $(listPropertyValueColumn).append(propertyValue);
            $(listLiRow).append(listPropertyNameColumn);
            $(listLiRow).append(listPropertyValueColumn);
            $(listLi).append(listLiRow);
            $("#indexesList").append(listLi);
        }
    }, function (error) {
    });
    //Get the correspondence attachments
    GetAttachments();

    //Get the correspondence notes
    GetNotes();

    //Get the linked mails
    GetLinkedMails();
});

function GetAttachments() {
    $('#attachmentsList').html("");
    var methodName = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
    var data = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        documentId: getQuerystring('documentId', '')
    });
    CallWebMethod(methodName, data, function (data) {
        var resultData = data.GetDocumentAttachementsResult;
        var fileCount = 0;
        var isOriginalMail = false;
        for (var i = 0; i < resultData.length; i++) {
            if (resultData[i].IsFile !== true) {
                if (resultData[i].Name === 'Attachments') {
                    AttachementFolderId = resultData[i].FolderId;
                }
                continue;
            }
            if (resultData[i].IsOriginalMail !== true) {
                fileCount++;
            } else {
                isOriginalMail = true;
            }
            var listLi = document.createElement("li");
            listLi.setAttribute("class", "list-group-item");
            listLi.setAttribute("data-listid", resultData[i].ListId);
            listLi.setAttribute("data-itemid", resultData[i].ItemId);

            //$(listLi).click(function () {
            //    RefreshViewer($(this).data("itemid"), $(this).data("listid"))
            //});

            var listLiRow = document.createElement("div");
            listLiRow.setAttribute("class", "row");
            var listNumberColumn = document.createElement("div");
            listNumberColumn.setAttribute("class", "col-xs-3 col-sm-2");
            var clipImage = document.createElement("img");
            clipImage.src = "Styles/" + imagePath + "/Resources/Images/Clip.png"
            var listNumber = document.createElement("span");
            if (resultData[i].IsOriginalMail !== true) {
                listNumber.innerText = fileCount;
            }
            //listNumber.innerText = fileCount;
            var listThumbnailColumn = document.createElement("div");
            listThumbnailColumn.setAttribute("class", "col-xs-9 col-sm-10");
            var thumbnailImageAnchor = document.createElement("a");
            thumbnailImageAnchor.setAttribute("class", "thumbnail");

            $(thumbnailImageAnchor).click(function () {
                RefreshViewer($(this).closest("li").data("itemid"), $(this).closest("li").data("listid"))
            });

            var thumbnailImage = document.createElement("img");
            //thumbnailImage.setAttribute("src", "Resources/Images/" + resultData[i].AttachmentImage);
            thumbnailImage.setAttribute("src", "Styles/" + imagePath + "/Resources/Images/SingleReportIcon.png");
            thumbnailImage.setAttribute("id", "singleReportId");
            var thumbnailCaptionAnchor = document.createElement("div");
            thumbnailCaptionAnchor.setAttribute("class", "caption");
            var thumbnailCaption = document.createElement("p");
            $(thumbnailCaption).text(resultData[i].Name);
            $(thumbnailCaptionAnchor).append(thumbnailCaption);
            $(thumbnailImageAnchor).append(thumbnailImage);
            $(listThumbnailColumn).append(thumbnailImageAnchor);
            $(listThumbnailColumn).append(thumbnailCaptionAnchor);
            $(listNumberColumn).append(clipImage);
            $(listNumberColumn).append(listNumber);
            $(listLiRow).append(listNumberColumn);
            $(listLiRow).append(listThumbnailColumn);
            $(listLi).append(listLiRow);
            $("#attachmentsList").append(listLi);
        }
        //$(".container span[resourcekey=resources_Attachments]").html(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
        if (fileCount > 0) {
            $("span[resourcekey='resources_Attachments']").html($("span[resourcekey='resources_Attachments']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image attachementBlink" >' + fileCount + '</span>');
            //$("span[resourcekey='resources_TheAttachments']").html($("span[resourcekey='resources_TheAttachments']").html().split('<')[0] + ' <span class="notificationNumber" >' + fileCount + '</span>');

            $("#attachmentsNumber").text(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
        } else {
            $("span[resourcekey='resources_Attachments']").html($("span[resourcekey='resources_Attachments']").html().split('<')[0]);
            $("#attachmentsNumber").text(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
        }

        if (!isOriginalMail) {
            var obj = $.grep(resultData, function (e) { return e.IsFile == true && e.IsOriginalMail == false; });
            if (obj.length > 0) {
                RefreshViewer(obj[0].ItemId, obj[0].ListId);
                $("#viewerIframe").show();
                $("#noDocument").hide();
            } else {
                var noDocumentImg;
                if (calendarLanguage == "ar") {
                    noDocumentImg = "Styles/" + imagePath + "/Resources/Images/NoDocument-Ar.png";
                } else {
                    noDocumentImg = "Styles/" + imagePath + "/Resources/Images/NoDocument-En.png";
                }
                $("#viewerIframe").hide();
                $("#noDocument").show();
                $("#noDocument").attr("src", noDocumentImg);
            }
        } else {
            var obj = $.grep(resultData, function (e) { return e.IsFile == true && e.IsOriginalMail == true; });
            if (obj.length > 0) {
                RefreshViewer(obj[0].ItemId, obj[0].ListId);
                $("#viewerIframe").show();
                $("#noDocument").hide();
            }
        }

        //$("#attachmentsNumber").text(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
    }, function (error) {
        GetMainParentWindow(window).ShowAlert("error", resources_Error, resources_AnErrorOccured);
    });
}

function HideForm(formToHide) {
    $('#' + formToHide).fadeOut("medium",
        function () {
            if (!isBreakpoint("xs")) {
                //if ($("#CorrespondenceForm").hasClass("col-sm-6")) {
                //    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                //} else 
                if ($("#CorrespondenceForm").hasClass("col-sm-9")) {
                    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-12");
                }
            }
            else {
                $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                $("#CorrespondenceForm").fadeIn("medium");
            }
        });
}

function ShowForm(formToShow) {
    if (formToShow == "NotesForm") {
        GetNotes();
    }
    if (formToShow == "AttachmentForm") {
        GetAttachments();
    }
    if (formToShow == "LinkedMails") {
        GetLinkedMails();
    }
    if ($('#' + formToShow).is(':visible')) return;
    else {
        if (!isBreakpoint("xs")) {
            if (formToShow == "NotesForm" || formToShow == "AttachmentForm" || formToShow == "LinkedMails") {//|| formToShow == "TransferForm"
                $('#IndexesForm').addClass("hideElement");
                $('#IndexesForm').fadeOut("medium");
                if ($('#NotesForm').is(':visible')) {
                    $('#NotesForm').fadeOut("medium",
                            function () {
                                $('#' + formToShow).fadeIn("medium");
                                return;
                            });
                }
                else {
                    if ($('#LinkedMails').is(':visible')) {
                        $('#LinkedMails').fadeOut("medium",
                                function () {
                                    $('#' + formToShow).fadeIn("medium");
                                    return;
                                });
                    }
                    else {
                        if ($('#AttachmentForm').is(':visible')) {
                            $('#AttachmentForm').fadeOut("medium",
                                    function () {
                                        $('#' + formToShow).fadeIn("medium");
                                        return;
                                    });
                        }
                        else {
                            if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                                $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                            }
                            $('#' + formToShow).fadeIn("medium");
                        }
                    }
                }
            }
            else {
                if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                }
                $('#NotesForm').fadeOut("medium");
                $('#LinkedMails').fadeOut("medium");
                $('#AttachmentForm').fadeOut("medium");
                $('#' + formToShow).fadeIn("medium");
                $('#IndexesForm').removeClass("hideElement");
            }
        }
        else {
            $("#CorrespondenceForm, #AttachmentForm, #NotesForm, #LinkedMails, #IndexesForm").fadeOut("medium").promise().done(function () {//, #TransferForm
                $('#' + formToShow).fadeIn("medium");
            });
        }
    }
}

function ExpandData(element, expand) {
    var $input = $(element);
    if ($input.attr("src") == "Styles/" + imagePath + "/Resources/Images/ExpandButton.png") {
        $input.closest(".row").next(".row").slideDown("slow", function () {
            $input.attr("src", "Styles/" + imagePath + "/Resources/Images/CollapseButton.png");
        });
    }
    else {
        if (expand !== true) {
            $input.closest(".row").next(".row").slideUp("slow", function () {
                $input.attr("src", "Styles/" + imagePath + "/Resources/Images/ExpandButton.png");
            });
        }
    }
}

function isBreakpoint(alias) {
    return $('.device-' + alias).is(':visible');
}

function GetNotes() {
    $("#notesList").html("");
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetNotes?token=' + document.getElementById("TokenHidden").value + '&docId=' + getQuerystring('documentId', '')
    }).then(function (data) {
        var noteCount = 0;
        var html = "";
        var author;
        var isPrivate;
        for (var i = 0; i < data.length; i++) {
            noteCount++;
            if (document.getElementById("LanguageHidden").value.toLowerCase() == "ar") { author = data[i].UserNameAr }
            else {
                author = data[i].UserName
            }
            html += '<li class="list-group-item" data-author="' + author + '" data-status="' + data[i].Private +
                '" data-date="' + getDate(data[i].Date) + '" data-count="' + noteCount + '" data-userid="' + data[i].UserId + '" data-noteid="' + data[i].Id + '">' +
                '<div class="row"><div class="col-xs-12">' +
                '<span>' + resources_Author + ' : </span><span>' + author + '</span>' +
                '<img id="ExpandButtonId" title="Expand" class="iconExpandButton" onclick="ExpandData(this)" src="Styles/' + imagePath + '/Resources/Images/ExpandButton.png">' +
                '</div></div>' +
                '<div class="row hideElement">' +
                '<div class="col-xs-12"><span>' + resources_Date + ' : </span><span>' + getDate(data[i].Date) + '</span></div>';
            if (data[i].Private) { isPrivate = resources_Yes }
            else {
                isPrivate = resources_No
            }
            html += '<div class="col-xs-12"><span>' + resources_Private + ' : </span><span>' + isPrivate + '</span></div>' +
                '<div class="col-xs-12"><span>' + resources_Note + ' : </span><span>' + data[i].Text + '</span></div>' +
                '</div>';
            if (getQuerystring('viewMode', '') != "true") {
                html += '<div class="row"><div class="col-xs-12">' +
                '<img id="RemoveButtonId" title="' + resources_Delete + '" class="iconButton" onclick="RemoveNote(this)" src="Styles/' + imagePath + '/Resources/Images/RemoveButton.png"><img id="EditButtonId" title="' + resources_Edit + '" class="iconButton" onclick="EditNote(this)" src="Styles/' + imagePath + '/Resources/Images/EditButton.png"></div>' +
                '</div>';
            }
            html += '</li>';
        }
        $("#notesList").append(html);

        if (noteCount > 0) {
            $("span[resourcekey='resources_Notes']").html($("span[resourcekey='resources_Notes']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image notesBlink" >' + noteCount + '</span>');
            $("#notesFormBlink").html($("span[resourcekey='resources_Notes']").html().split('<')[0] + '');
        } else {
            $("span[resourcekey='resources_Notes']").html($("span[resourcekey='resources_Notes']").html().split('<')[0]);
        }
    });
}

function GetLinkedMails() {
    $("#LinkedList").html("");
    var url = document.getElementById("ActionsUrlHidden").value + 'LinkedMailsList';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: getQuerystring('documentId', '')
    });
    CallWebMethod(url, data, function (data) {
        var linkCount = 0;
        var html = "";
        var author;
        var isPrivate;
        for (var i = 0; i < data.LinkedMailsListResult.length; i++) {
            linkCount++;
            var DocumentCategory = document.getElementById("LanguageHidden").value.toLowerCase() == "ar" ? data.LinkedMailsListResult[i].LinkedDocumentInfo.DocumentCategory.NameAr : data.LinkedMailsListResult[i].LinkedDocumentInfo.DocumentCategory.Name;
            var LinkedBy = document.getElementById("LanguageHidden").value.toLowerCase() == "ar" ? data.LinkedMailsListResult[i].LinkedByAr : data.LinkedMailsListResult[i].LinkedBy;
            html += '<li class="list-group-item" data-ReferenceNumber="' + data.LinkedMailsListResult[i].ReferenceNumber + '" data-date="' + new Date(data.LinkedMailsListResult[i].Date.match(/\d+/)[0] * 1).toISOString().slice(0, 10).replace(/-/g, "/") +
                '" data-docCategoryName="' + DocumentCategory +
                '" data-linkedBy="' + LinkedBy +
                '" data-userid="' + data.LinkedMailsListResult[i].UserId +
                '" data-documentId="' + data.LinkedMailsListResult[i].LinkedDocumentId +
                '" data-linkid="' + data.LinkedMailsListResult[i].Id + '">' +
                '<div class="row"><div class="col-xs-12" style="font-size: 14px;">' +
                '<span>' + resources_ReferenceNumber + ' : </span><span>' + data.LinkedMailsListResult[i].ReferenceNumber + '</span>' +
                '<img id="ExpandButtonId" title="Expand" class="iconExpandButton" onclick="ExpandData(this)" src="Styles/' + imagePath + '/Resources/Images/ExpandButton.png">' +
                '</div></div>' +
                '<div class="row hideElement">' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_LinkedDate + ' : </span><span>' + new Date(data.LinkedMailsListResult[i].Date.match(/\d+/)[0] * 1).toISOString().slice(0, 10).replace(/-/g, "/") + '</span></div>' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_Category + ' : </span><span>' + DocumentCategory + '</span></div>' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_LinkedBy + ' : </span><span>' + LinkedBy + '</span></div>';
            var imgDiv = '<div class="row"><div class="col-xs-12">';
            if (getQuerystring('viewMode', '') != "true") {
                imgDiv += '<img id="RemoveButtonId" title="' + resources_Delete + '" class="iconButton" onclick="RemoveLink(this)" src="Styles/' + imagePath + '/Resources/Images/RemoveButton.png">';
            }
            //imgDiv += '<img id="OpenButtonId" title="' + resources_Open + '" class="iconButton" onclick="OpenLink(this)" src="Styles/' + imagePath + '/Resources/Images/Read.svg">';
            html += imgDiv + '</div></div></li>';
        }
        $("#LinkedList").append(html);
        if (linkCount > 0) {
            $("span[resourcekey='resources_LinkedMails']").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image linksBlink" >' + linkCount + '</span>');
            $("#LinkedMailsForm").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0] + '');
        } else {
            $("span[resourcekey='resources_LinkedMails']").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0]);
        }
        ExpandData($('.iconExpandButton'), true);
    });
}