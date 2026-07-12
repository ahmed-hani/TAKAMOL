var RECORDS = [];

$(function() {
    var t_root;
    $.ajax( {
        type : 'POST',
        url : "CaseManager",
        data : {
            "Action" : "SearchDocuments",
            "DemandKey" : $("#duplicate").attr("demandId"),
            "AddDocs" : true,
            "AddFiles" : true
        },

        success : function(xml) {
            $(xml).find('DEMAND').each(function() {
                t_root = {
                    title : "${tr.Folder}",
                    isFolder : true,
                    expand : true,
                    children : [],
                    uri : $(this).attr("uri"),
                    dbname : $(this).attr("dbname"),
                    tablename : $(this).attr("tablename"),
                    code : $(this).children("ID:first").text(),
                    mode :  $(this).children("RIGHTS:first").attr("update") == "yes"?"UPDATE":"VIEW"
                };
                $(this).find('DOCUMENT').each(function() {
                    var t_d = {
                        title : "${tr.Document}",
                        isFolder : true,
                        expand : true,
                        children : [],
                        uri : $(this).attr("URI"),
                        dbname : $(this).attr("dbname"),
                        tablename : $(this).attr("tablename"),
                        code : $(this).children("ID:first").text(),
                        mode :  $(this).children("RIGHTS:first").attr("update") == "yes"?"UPDATE":"VIEW"
                    };
                    $(this).find('FILE').each(function() {
                        var t_f = {
                            title : $(this).attr("docname"),
                            extension : $(this).attr("extension"),
                            select : true,
                            uri : $(this).attr("uri")
                        }
                        t_d.children.push(t_f);
                    });
                    t_root.children.push(t_d);
                })
            });

            buildTree(t_root);

        },
        dataType : "xml"
    });

    $("#go").button().click(function() {
        var root = $("#tree").dynatree("getRoot");
        var params = getParams(root);
        if (params) {
            $("#doc_content").css("height", "0px");

            $.blockUI( {
                message : '<h1>${tr.Please wait}...</h1>',
                css : {
                    border : 'none',
                    padding : '15px',
                    backgroundColor : '#000',
                    '-webkit-border-radius' : '10px',
                    '-moz-border-radius' : '10px',
                    opacity : .5,
                    color : '#fff'
                }
            });

            $.ajax( {
                type : 'POST',
                url : "CaseManager",
                data : {
                    "Action" : "Duplicate",
                    "DemandKey" : $("#duplicate").attr("demandId"),
                    params : $.toJSON(params)
                },
                contentType: 'application/x-www-form-urlencoded;charset=${se.dcharset}',
                success : function(xml) {
                    var error = $(xml).find('error');
                    if (error.length >0) {
                        $.growlUI('${tr.Error}', $(xml).find('error message:first').text());
                    }
                    else {
                        $(".blockUI h1").html("${tr.DemandDuplicated}");
                        setTimeout(afterDemandCreated, 1000);
                    }
                },
                dataType : "xml"
            });
        }
    });

});

function afterDemandCreated() {
    $.unblockUI();
    window.close();
}

function buildTree(t_root) {
    $("#tree")
            .dynatree(
                    {
                        checkbox : true,
                        selectMode : 3,
                        clickFolderMode : 1,
                        children : [ t_root ],
                        onDeactivate : function(dtnode) {
                            if (!dtnode.data.isFolder) {
                                var current = $("#content").children("div:first");
                                if (current.length > 0) {
                                    $("#docs").append(current);
                                }

                            } else {
                                var current = $("#content").children("div:first");
                                if (current.length > 0) {
                                    $("#records").append(current);
                                }
                            }
                        },

                        onActivate : function(dtnode) {
                            // clean div
                            if (!dtnode.data.isFolder) {
                                $("#toolbar").css("width", "40%");
                                $("#tree").css("width", "40%");
                                $("#content").css("width", "40%");
                                $("#doc").css("left", "40%");
                                $("#doc").show();
                                // display document
                                $("#doc_content").get(0).src = "ShowPage?UseFM=yes&Template=ais/frmAis.htm&Location="
                                        + dtnode.data.uri;

                                // search if it's already loaded
                                var docParamsId = "DP" + dtnode.data.key;
                                var docParams = $("#docs div#" + docParamsId);
                                var extension = dtnode.data.extension;

                                if (docParams.length == 0
                                        && (extension == "PDF" || extension == "TIFF")) {
                                    // display doc params
                                    $.ajax( {
                                                type : 'POST',
                                                url : "AisManager",
                                                data : {
                                                    "Action" : "GetInfo",
                                                    "Template" : "apps/cfs/templates/task/duplicate/pdftoolbox.htm",
                                                    "FullInfo" : "yes",
                                                    "Location" : dtnode.data.uri,
                                                    "DocParamsId" : docParamsId
                                                },
                                                success : function(result) {
                                                    $("#content").html(result);
                                                },
                                                dataType : "html"
                                            });
                                } else {
                                    $("#content").append(docParams);
                                }

                            } else {
                                $("#doc").hide();


                                displayRecord(dtnode);

                            }
                        }
                    })
    var rootNode = $("#tree").dynatree("getRoot");
    rootNode.getChildren()[0].getChildren()[0].activate();
}



function displayRecord(dtnode) {
    var recordId = "R" + dtnode.data.key;
    var record = RECORDS[recordId];
    //search if it's already loaded
    if (!record) {
        // load record
        loadRecord(dtnode, recordId);
    } else {
        $("#content").append($(record.getObj()).parent());
    }
}


function loadRecord(dtnode, recordId) {
    $.ajax( {
        type : 'POST',
        url : "GetRecords",
        data : {
            "Template" : dtnode.data.mode == "UPDATE"?"Records/genUpdate.htm":"Records/gRecord.htm",
            "DBName" : dtnode.data.dbname,
            "TableName" : dtnode.data.tablename,
            "Code" : dtnode.data.code,
            "RecordId" : recordId,
            "IsInclude" : true
        },
        success : function(result) {
            $div = $("<div></div>").html(result);
            $("#content").append($div);
            initRecord(recordId,
                    dtnode.data.mode)
        },
        dataType : "html"
    });
}

function isNodeSelected(node) {
    var bret = node.isSelected();
    if (!bret) {
        $(node.getChildren()).each(function(i, c) {
            if (!bret) {
                bret = isNodeSelected(c);
            }
        })
    }
    return bret;
}

function getParams(node) {
    var demand = node.getChildren()[0];
    var params = null;
    try {
    params = {
        uri : demand.data.uri,
        atts : getRecordAttributes(demand),
        docs : []
    };
    $(demand.getChildren()).each(function(i, d) {
        if (isNodeSelected(d)) {
            params.docs.push(getRecordParams(d));
        }
    });
    }
    catch(e) {
        $.growlUI('${tr.Error}', e);
        params = null;
    }
    return params;
}

function getRecordParams(node) {
    var r = {
        uri : node.data.uri,
        atts : getRecordAttributes(node),
        files : []
    };
    $(node.getChildren()).each(function(i, f) {
        if (isNodeSelected(f)) {
            var docId = "DP" + f.data.key;
            var transform = getTransform("div#" + docId);
            r.files.push( {
                uri : f.data.uri,
                trans : transform
            });

        }
    });
    return r;
}

function getRecordAttributes(node) {
    var atts = [];
    var record = RECORDS["R" + node.data.key];
    if (record) {
        $(record.getModifiedFields(true)).each(function(i, a) {
            atts.push( {
                n : a.getName(),
                v : a.getRealValue()
            });
        })
    }
    return atts;
}

function initRecord(recordId, mode) {
    var record = new Record();
    RECORDS[recordId] = record;
    record.init(recordId, mode);

}

function getRecord(recordId) {
    if (!recordId) {
        recordId = "R" + $("#tree").dynatree("getActiveNode").data.key;
    }
    return RECORDS[recordId];
}

function field_setError(field, toggle) {
    var tree = $("#tree").dynatree("getTree");
    tree.activateKey(field.getRecord().getId().substr(8));

    var obj = field.getAssistObj();
    field.getRealObj().style.backgroundColor = toggle?"#FF0000":"";
    obj.style.backgroundColor = toggle?"#FF0000":"";

    if (toggle) {
        obj.focus();
    }

}