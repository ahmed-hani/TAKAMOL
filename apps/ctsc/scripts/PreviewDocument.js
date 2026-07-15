$(document).ready(function () {
    ShowMask();
    HideTabs();
   /* if (GetQueryString('RefreshTree') == 'True') {
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
            window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
        }
    }*/
    //LoadTabs();
    //LoadViewer();
    LoadAttachmentsCombo();
    HideMask();
    
});
