/*function UndoButton_Click() {
    if (actions.length > 0) {
        var lastAction = actions[actions.length - 1];
        ShowActionInProgressScreen("Undo...Please Wait");
        CallWebMethod("EverSuiteViewer.aspx/Undo", GetUndoRedoData(lastAction), function (msg) {
            undo.push(actions.pop());
            EnableRedoButton();
            if (actions.length == 0) {
                DisableUndoButton();
            }
            for (var i = 0; i < msg.d.length; i++) {
                RefreshViewerPage(msg.d[i]);
            }
            HideActionInProgressScreen();
        }, onError);
    }
}*/

/*function RedoButton_Click() {
    if (undo.length > 0) {
        var lastUndoAction = undo[undo.length - 1];
        ShowActionInProgressScreen("Redo...Please Wait");
        CallWebMethod("EverSuiteViewer.aspx/Redo", GetUndoRedoData(lastUndoAction), function (msg) {
            actions.push(undo.pop());
            EnableUndoButton();
            if (undo.length == 0) {
                DisableRedoButton();
            }
            for (var i = 0; i < msg.d.length; i++) {
                RefreshViewerPage(msg.d[i]);
            }
            HideActionInProgressScreen();
        }, onError);
    }
    else {

    }
}*/

function RotatePage(pageIndex, angle) {
    var jsonAction = JSON.stringify({
        PageIndex: pageIndex,
        Angle: angle
    });

    var action = JSON.stringify({
        ClassName: "RotateAction",
        JSONAction: jsonAction
    });
    var data= JSON.parse(action);

    ShowActionInProgressScreen("Rotating page...Please Wait");
    //
    CallWebMethod("ViewerConnector?C=RotatePage", data, function (msg) {
        ActionPerformed();
        actions.push(GetActionData(data));
       RefreshViewerPage(pageIndex);
        HideActionInProgressScreen();
    	//must be called
    	// loadAfterRotation(2);
    }, onError);
}

function loadAfterRotation(fetchedPageIndex)
{
	LoadThumbnailByPageIndex(fetchedPageIndex);
	//alert("else (fetchedPageIndex == currentPageIndex) go LoadAnnotations: ")
    LoadAnnotations(fetchedPageAnnotations);
	//alert("else (fetchedPageIndex == currentPageIndex)  go ShowAnnotationsForPage: ")
    ShowAnnotationsForPage(currentPageIndex);
}

function RotateCurrentPageRightButton_Click() {
    RotatePage(currentPageIndex, 90);
}

function RotateCurrentPageLeftButton_Click() {
    RotatePage(currentPageIndex, 270);
}

function RotateCurrentPageUpsideDownButton_Click() {
    RotatePage(currentPageIndex, 180);
}

function RotateByAngleButton_Click() {
    RotatePage(currentPageIndex, 110);
}

function FlipPage(pageIndex, flipVertical, flipHorizontal) {
    var jsonAction = JSON.stringify({
        PageIndex: pageIndex,
        FlipVertical: flipVertical,
        FlipHorizontal: flipHorizontal
    });

    var action = JSON.stringify({
        ClassName: "FlipPageAction",
        JSONAction: jsonAction
    });

    ShowActionInProgressScreen("Flip page in progress...Please Wait");
    CallWebMethod("EverSuiteViewer.aspx/FlipCanvas", GetActionData(action), function (msg) {
        ActionPerformed();
        actions.push(action);
        RefreshViewerPage(pageIndex);
        HideActionInProgressScreen();
    }, onError);
}

function FlipVerticalButton_Click() {
    FlipPage(currentPageIndex, true, false);
}

function FlipHorizontalButton_Click() {
    FlipPage(currentPageIndex, false, true);
}

function SelectRegionForCropButton_Click() {
    //CancelCropButtonLi
    if (jcrop_api == null) {
        EnableRegionSelection();
        $("#CancelCropButtonLi").show();
    }
    else {
        //crop
        $("#CancelCropButtonLi").hide();
        StopRegionSelection();
        if (selectedRegion != null) {
            CropPage(currentPageIndex, Math.ceil(selectedRegion.x), Math.ceil(selectedRegion.y), Math.ceil(selectedRegion.w), Math.ceil(selectedRegion.h));
        }
    }
}

function CancelCropButton_Click() {
    StopRegionSelection();
    $("#CancelCropButtonLi").hide();
}

function CropPage(pageIndex, startX, startY, width, height) {
    var viewerFilePage = GetSelectedViewerFilePage();
    var jsonAction = JSON.stringify({
        PageIndex: pageIndex,
        TopLeftX: startX,
        TopLeftY: startY,
        Width: width,
        Height: height,
        ContainerSize: { "height": viewerFilePage.PageImageHeight, "width": viewerFilePage.PageImageWidth }
    });

    var action = JSON.stringify({
        ClassName: "CropAction",
        JSONAction: jsonAction
    });
    var data= JSON.parse(action);
    CallWebMethod("ViewerConnector?C=CropPage", data, function (msg) {
        ActionPerformed();
        actions.push(action);
        RefreshViewerPage(pageIndex);
    }, onError);
}

function DeskewButton_Click() {
    DeskewAction(currentPageIndex);
}

function DeskewAction(pageIndex) {
    var pages = new Array();
    pages.push(pageIndex);

    var jsonAction = JSON.stringify({
        PageIndex: pageIndex,
        PagesIndexes: pages
    });

    var action = JSON.stringify({
        ClassName: "DeskewPagesAction",
        JSONAction: jsonAction
    });
    ShowWaitScreen("Deskewing page...Please Wait");
    var data= JSON.parse(action);
    CallWebMethod("ViewerConnector?C=DeskewPages", data, function (msg) {
        actions.push(data);
        RefreshViewerPage(pageIndex);
        HideWaitScreen();
    }, onError);
}

var deskewMultipleDialog;
function DeskewMultipleButton_Click() {
    deskewMultipleDialog = $("#DeskewDialogDiv").dialog({
        autoOpen: false,
        height: 175,
        width: 300,
        modal: true,
        resizable: false,
        title: resources_DeskewMultiple,
        closeText: resources_Close,
    });
    deskewMultipleDialog.dialog("open");
}

function DeskewMultiple_Click() {
    var valid = true;
    if ($("#SpecificRadio").prop("checked")) {
        if ($("#SpecificInput").trim() == "") {
            $("#SpecificInput").css("border", "1px solid red");
            valid = false;
        }
    }
    if (valid) {
        if ($("#AllRadio").prop("checked")) {
            for (var i = 0; i < pagesCount; i++) {
                DeskewAction(i)
            }
        }
        else {
            //([0-9])+((;|-)?[0-9]+)*
        }
    }
}

function CancelDeskewDialog() {
    deskewMultipleDialog.dialog('close');
    deskewMultipleDialog.dialog('destroy');
}

function EnableDisableSpecificPages() {
    if ($("#AllRadio").prop("checked")) {
        $("#SpecificInput").prop("disabled", true);
    }
    else {
        $("#SpecificInput").prop("disabled", false);
    }
}

//Helpers
function GetUndoRedoData(action) {
    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        jsonAction: action,
        viewerOpenMode: viewerOpenMode
    });
    return data;
}

function GetActionData(jsonViewerAction) {
    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        action: jsonViewerAction,
        viewerOpenMode: viewerOpenMode
    });
    return data;
}

function DisableUndoButton() {
    var buttonLi = $("#UndoButtonLi");
    buttonLi.addClass("disabled");
    var buttonImage = $("#UndoButtonImage");
    buttonImage.prop('src', '/_layouts/15/EverSuite.Viewer/Icons/undoDisabled.png');
    var buttonAnchor = $("#UndoButtonAnchor");
    buttonAnchor.unbind('click');
}

function DisableRedoButton() {
    var buttonLi = $("#RedoButtonLi");
    buttonLi.addClass("disabled");
    var buttonImage = $("#RedoButtonImage");
    buttonImage.prop('src', '/_layouts/15/EverSuite.Viewer/Icons/redoDisabled.png');
    var buttonAnchor = $("#RedoButtonAnchor");
    buttonAnchor.unbind('click');
}

function EnableUndoButton() {
    var buttonLi = $("#UndoButtonLi");
    buttonLi.removeClass("disabled");
    var buttonImage = $("#UndoButtonImage");
    buttonImage.prop('src', '/_layouts/15/EverSuite.Viewer/Icons/undo.png');
    var buttonAnchor = $("#UndoButtonAnchor");
    buttonAnchor.unbind('click');
    buttonAnchor.bind('click', UndoButton_Click);
}

function EnableRedoButton() {
    var buttonLi = $("#RedoButtonLi");
    buttonLi.removeClass("disabled");
    var buttonImage = $("#RedoButtonImage");
    buttonImage.prop('src', '/_layouts/15/EverSuite.Viewer/Icons/redo.png');
    var buttonAnchor = $("#RedoButtonAnchor");
    buttonAnchor.unbind('click');
    buttonAnchor.bind('click', RedoButton_Click);
}

function ActionPerformed() {
    undo = new Array();
    EnableUndoButton();
    DisableRedoButton();
}
