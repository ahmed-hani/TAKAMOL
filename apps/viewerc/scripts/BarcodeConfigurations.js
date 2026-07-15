function Save() {
    if (App.FrmpnlCenter.isValid()) {
        App.direct.SaveConfiguration({
            success: function () {
                Ext.Msg.show(
                    {
                        title: "Info",
                        msg: "Configuration Saved Success",
                        buttons: Ext.Msg.OK,
                        icon: Ext.MessageBox.INFO,
                        fn: function (btn) {
                            if (btn == "ok")
                            window.location = window.location;
                        }
                    });
            }
        });
    }
    else {
        return App.FrmpnlCenter.isValid();
    }
}
function Preview() {
    if (App.FrmpnlCenter.isValid()) {
        App.direct.PreviewConfiguration({
            success: function () {
               // App.FieldContainer1.refresh();
                // window.location = window.location;
            }
        });
    }
    else {
        return App.FrmpnlCenter.isValid();
    }
}
function ClientSidePrint() {
    var w = 100;
    var h = 130;
    var l = (window.screen.availWidth - w) / 2;
    var t = (window.screen.availHeight - h) / 2;

    var sOption = "toolbar=no,location=no,directories=yes,menubar=no,scrollbars=no,width=" + w + ",height=" + h + ",left=" + l + ",top=" + t;
    // Get the HTML content of the div
    var sDivText = window.document.getElementById('imgBcdDiv').innerHTML;
    // Open a new window
    objWindow = window.open("", "Print", sOption);
    //objWindow.focus();
    // Write the div element to the window
    objWindow.document.write(sDivText);
    objWindow.document.close();
    // Print the window            
    objWindow.print();
    // Close the window
    objWindow.close();
}