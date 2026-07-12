var es_ew = {}; 

es_ew.Uploader = Class.create({
    initialize: function() {
        this.tbl = $F("TableName");
        this.key = $F("Code");
    },
    
    refresh: function() {
        window.location.reload();
    },
    
    deleteFile: function(docUri) {
        if (!confirm("Voulez-vous supprimer ce fichier ?")) return;
        var pb = "Action=Delete&DocURI=" + docUri + "&redirect=LastURL";
        var tmp = new Ajax.Updater(document.body, "Doc", {evalScripts: true, postBody: pb});
    },
    
    lockFile: function(docUri) {
        var pb = "Action=Lock&DocURI=" + docUri + "&redirect=LastURL";
        var tmp = new Ajax.Updater(document.body, "Doc", {evalScripts: true, postBody: pb});
    },
    
    unlockFile: function(docUri) {
        var pb = "Action=Unlock&DocURI=" + docUri + "&redirect=LastURL";
        var tmp = new Ajax.Updater(document.body, "Doc", {evalScripts: true, postBody: pb});
    },
    
    newFileVersion: function(docUri) {
        $(curTab).down("input#DocURI").value = docUri;
        $(curTab).down("input#Action").value = "AddRevision";
        var form = $(curTab).down("form#docs");
        AIM.submit(form, {"onComplete" : this.refresh.bind(this)});
        form.submit();
    }
})
