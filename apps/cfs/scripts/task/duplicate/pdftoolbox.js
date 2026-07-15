function preview(div) {
    var transform = getTransform("div#" + div);
    var location = $("div#" + div).attr("csLocation");
    var uurl = "AisManager?Action=ViewDoc&Location=" + location
            + "&MaxSize=100&Transform=" + transform;
    window.open(uurl);
}

function getTransform(div) {
    var transform = ""

    var div = $(div);
    var range = div.find("#range:checked").val();
    if (range) {
        var pages = div.find("#pdfPages").val();
        var inverted = div.find("#inverted:checked").val();
        if (inverted) {
            transform += "PageSetExcluded=" + pages
        } else {
            transform += "PageSet=" + pages
        }
        if (div.find("#convert:checked").val() && transform.length > 0) {
            transform += ",Convert=PDFA1b";
        }
    }
    return transform;
}

function animate(div) {
    var range = $("div#" + div).find("#extractDiv").toggle();
}