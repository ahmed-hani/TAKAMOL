
// var strServer = "http://mma-lap:8080/es";
 

$.extend({
  getUrlVars: function(){
    var vars = [], hash;
    var hashes = window.location.href.slice(window.location.href.indexOf('?') + 1).split('&');
    for(var i = 0; i < hashes.length; i++)
    {
      hash = hashes[i].split('=');
      vars.push(hash[0]);
      vars[hash[0]] = hash[1];
    }
    return vars;
  },
  getUrlVar: function(name){
    return $.getUrlVars()[name];
  }
});

//STH: create tab
function CreateTab(title, id, url) {
    //var maxNumber = 8;
    var tab = document.createElement("li");
    tab.id = "li_" + id;

    //Tab doesnt exist, create in all cases
    if (document.getElementById("li_" + id) == null) {

        //showLoading();
        //if ($("#topTabs").children().length >= maxNumber) {
        //    alertMessage("Error", "An opened tab must be closed before you can open an extra tab.", resources_Ok);
        //}
        //else {
            var href = document.createElement("a");
            href.id = "href_" + id;
            href.innerHTML = title;
            href.href = "#";

            var img = document.createElement("img");
            img.src = "css/images/Close.png";
            img.title = "Close Tab";
            img.style["cursor"] = "pointer";
            $(img).click(function () {
                var id = $(this).parent()[0].id.replace("li_", "ifr_");
                $("#" + id).remove();
                SetTheTabsDesignsOnClose($(this).parent());
            });

            tab.appendChild(href);
            tab.appendChild(img);

            var iframe = document.createElement("iframe");
            iframe.id = "ifr_" + id;
            iframe.src = url;
            iframe.height = "90%";
            //iframe.width = "100%";
            iframe.className = "rightPanelFrame";
            $(".rightPanelFrame").css("display", "none");
            $(iframe).css("display", "block");
            $("#div_TabsIframes").append(iframe);

            $(".tab-container").css("display", "block");
            $(tab).click(function () {
                ActivateTab(this);
            });

            $(".tab-container ul").append(tab);

            $(tab).siblings().removeClass("active");
            $(tab).addClass("active");
        //}
    }
    else {
        if (url.toLowerCase().indexOf("displayitems") >= 0 || url.toLowerCase().indexOf("foldersearch") >= 0 || url.toLowerCase().indexOf("queryid") >= 0)
        {
            //showLoading();
           // window.parent.showLoading();
            UpdateTabData(title, id, url);
        }
        else
        {
            ActivateTab(document.getElementById("li_" + id));
        }    
    }
}

function ActivateTab(tab) {
    $(".rightPanelFrame").css("display", "none");
    $("#ifr_" + tab.id.split("i_")[1]).css("display", "block");
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
}

function UpdateTabData(title, id, url) {
    ActivateTab(document.getElementById("li_" + id.toLowerCase()));
    var iframe = document.getElementById("ifr_" + id.toLowerCase());
    var ahref = document.getElementById("href_" + id.toLowerCase());
    ahref.innerHTML = title;
    iframe.src = url;
}

function SetTheTabsDesignsOnClose(tab) {
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    $(tab).remove();
    $(nextTab).click();
}

function ReloadActiveTab() {
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            $("#" + id + "").attr("src", $("#" + id + "").attr("src"));
        }
    }
    else
    {
    	window.location.href = window.location.href;
    }
}

function ReBuildGridInActiveTab() { 
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            $("#" + id + "")[0].contentWindow.ReBuildGrid();
        }
    }
}

function showLoading() {
    //$('#overlay').fadeIn('slow');
    //console.log("show");
    SpinMask(false);
}

function hideLoading() {
    //console.log("hide");
    //$('#overlay').hide().fadeOut('slow');
    //console.log("hide");
    SpinMask(true);
}