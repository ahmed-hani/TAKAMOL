//vievers class

function viewers() {
    this.defaultW = "STANDARD";
    //ext viewerName association
    this.assoc = [];
}

viewers.prototype.init = function(document) {
    var content = document.getElementById('divViewersConfiguration');

   var list = document.getElementsByTagName('viewer');

   for( var i = 0; i< list.length; i++) {
       var exts = list[i].getAttribute("exts");
       var name = list[i].getAttribute("name");
       var isDefault = list[i].getAttribute("default");
       if (isDefault == "yes") {
           this.defaultW = name;
       }
       
       if ( canUseViewer(name) == "yes") {
           
           var reg=new RegExp("[,]+", "g");
           var tableau=exts.split(reg);
           for (var j=0; j<tableau.length; j++) {
               this.assoc[tableau[j]] = name;
           }
       }
   }
};

viewers.prototype.getForExt = function(ext) {
    var ret = this.assoc[ext];
    if (!ret) {
        ret = this.defaultW;
    }
    return ret;
};


var VIEWERS = new viewers();

// initializing user right to use viewer    
   
var usableViewer = []

<if "${hasRight(DOCUMENT_VIEWER.%,ihm,user,${se.usercode})}" == "yes" >
<if "${hasRight(DOCUMENT_VIEWER.STANDARD,ihm,user,${se.usercode})}" == "yes" >
usableViewer["STANDARD"] = "yes";
</if>
<if "${hasRight(DOCUMENT_VIEWER.AUTOVUE.%,ihm,user,${se.usercode})}" == "yes" >
usableViewer["AUTOVUE"] = "yes";
</if>
<if "${hasRight(DOCUMENT_VIEWER.VIEWONLY,ihm,user,${se.usercode})}" == "yes" >
usableViewer["VIEWONLY"] = "yes";
</if>
</if>

function canUseViewer(name) {
    if (usableViewer[name]) {
        if (usableViewer[name] == "yes") {
            return "yes"
        }
    }
    return "no";
}

// shortcut used by ihm to allow to change doc 
// without reloading ais sub-frameset.
function currentViewerCanOpenThisDoc(doc) {
    var ret = false;
    //VIEWONLY implementation
    var frm = findFrame("frmDoc");
    if (frm) {
        //current Viewer is : 
        var current_viewer_name = frm.VIEWER_NAME;
        if (!current_viewer_name ) {
            current_viewer_name  = "STANDARD"
        }
        // current viewer can handle file change. 
        if (frm.setURL) {
            var extension = doc.getExtension();
            var viewerName = VIEWERS.getForExt(extension);
            if (viewerName == current_viewer_name) {
                ret = true;
            }
        }
    }
    return ret;
}

// shortcut to open new URL without reloading entire frame
// see : currentViewerCanOpenThisDoc
function currentViewerSetDoc(doc) {
    var frm = findFrame("frmDoc");
    if(frm) {
        //VIEWONLY implementation
        if(frm.setURL) {
            frm.setURL(doc.getURI());
        } 
    } 
}



function getDocumentViewerURL( doc) {
    // cas par d�faut, trait� en d�but de fct
    var url = _getStandardURL(doc);
    

    //initialise relation beetween exts and viewer
    // according right
    VIEWERS.init(document);
    
//    les viewers sont param�tr�s
    var page = doc.getAutoPage();
    var extension = doc.getExtension();
    var viewerName = VIEWERS.getForExt(extension);

    if (viewerName == 'STANDARD' ) {
        url = _getStandardURL(doc);
    }
    else if (viewerName == 'AUTOVUE' ) {
        url = "Doc?UseFM=yes&Template=apps/ais/templates/autoVueApplet.htm&Action=OpenInAutoVue&DocURI="+ doc.getURI();
    }
    else if (viewerName == 'VIEWONLY' ) {
        url = "ShowPage?UseFM=yes&Template=ais/imgApplet&url="+ doc.getURI();
    }

    return url;

}

function _getStandardURL( doc) {
    var extension = doc.getExtension();
    //defaultMode
    var url = 'ShowPage?UseFM=yes&Template=ais/frmAis.htm&Location=' + doc.getURI() + '&Scale_=FULLWIDTH';
    var page = "1";
    switch (extension) {
    case "SVG" :
        url = 'AisManager?Action=ViewDoc&Location=' + doc.getURI() + '&TableName=' + doc.tableName +'&DBName=' + doc.dbName;
        url += '&Format=application/pdf';
        break;
    case "PDF" :
        url = 'AisManager?Action=ViewDoc&Location=' + doc.getURI() + '&TableName=' + doc.tableName +'&DBName=' + doc.dbName;
        url += '&Format=application/pdf';
        break;
    case "TIF" :
    case "TIFF" :
        page = doc.getAutoPage();
        url += "&Page="+ page;
        break;
    }

    switch (extension) {
    case "MOV" :
    case "AVI" :
    case "WMA" :
        url = "GetVideo?UniqueKeyValue="+ doc.getKey();
        break;
    }
    var context = doc.getContext();
    if (context) {
        url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    switch (extension) {
    case "ODS" :
    case "SXC" :
    case "ODT" :
    case "SXW" :
    case "ODP" :
    case "SXI" :
    case "ODG" :
    case "SXD" :
    case "DOC" :
    case "DOCX" :
    case "XLS" :
    case "XLSx" :
    case "PPT" :
    case "PPTX" :
    case "PPS" :
        url = "AisManager?Action=ViewDoc&Location="+ doc.getURI() + '&TableName=' + doc.tableName +'&DBName=' + doc.dbName;
        break;
    case "DWG" :
        url = "AisManager?Action=ViewDoc&Location="+ doc.getURI() + '&TableName=' + doc.tableName +'&DBName=' + doc.dbName;
        //url = "Doc?UseFM=yes&Template=apps/ais/templates/autoVueApplet.htm&Action=OpenInAutoVue&DocURI="+ doc.getURI();
        break;
    case "EML" :
        url = "MMSAPI?Action=getMailInfos&Template=apps/mms/templates/viewmail.htm&edit=false&mode=HTML&uri="+ doc.getURI();
        break;
    }
    return url;

}

//utilities



function findFrameRec(parentFrame, frameName) {
    if ( parentFrame ) {
        if ( parentFrame.frames ) {
            if ( parentFrame.frames[frameName] ) {
                return parentFrame.frames[frameName];
            } else {
                for (var i=0; i<parentFrame.frames.length; i++) {
                    var frame = findFrameRec(parentFrame.frames[i], frameName);
                    if ( frame ) { return frame; }
                }
            }
        }
    }
    return null;
}

function findFrame(fn) {
    // cherche d'abord dans tous les enfants du parent
    var ret = findFrameRec(parent, fn);
    // si ne trouve pas, recherche &agrave; partir de top
    if ( ! ret ) {
        ret = findFrameRec(top, fn);
    }
    return ret;
}


