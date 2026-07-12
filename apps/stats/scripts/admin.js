var configuration;

$(function() {
    var confid = $("body").attr("csConfId");

    initDBName();

    if (confid) {
        $.ajax({
            type : 'GET',
            contentType : 'application/json',
            url : 'rest/stats/' + confid,
            dataType : "json",
            success : function(conf, textStatus, jqXHR) {

                configuration = conf;

                displayConfiguration(conf);
            },
            error : function(jqXHR, textStatus, errorThrown) {
            }
        });
    } else {
        configuration = {};
        displayConfiguration(configuration);
    }

    $("#save").click(save);

    $("#duplicate").click(duplicate);

    $("#interval\\.duration").change(initInterval);

    $("#add").click(function() {
        var dtnode = $("#tree").dynatree("getRoot");
        //var query = {};
        //configuration.queries.push(query);
        var childNode = dtnode.addChild({
            title : "Child node 1",
            tooltip : "${tr.ChildAddedProgrammatically}",
            query : {}

        });
        childNode.activate();

    });

    $("#remove").click(function() {
        var dtnode = $("#tree").dynatree("getActiveNode");
        dtnode.remove();
    });

});

function initDBName() {
    $.ajax({
        type : 'GET',
        url : 'GetRecords?DBName=dPortal&TableName=CSDATABASES',
        dataType : "xml",
        data : JSON.stringify(configuration),
        success : function(data, textStatus, jqXHR) {
            $(data).find("record").each(function(index) {
                var db = $(this).find("DBNAME").text();
                $("#dbname").append(new Option(db, db));
            });
        }
    });
}

function save() {
    var dtnode = $("#tree").dynatree("getActiveNode");
    updateQuery(dtnode);

    configuration.title = $("#name").val();
    configuration.context = $("#context").val();

    var rootNode = $("#tree").dynatree("getRoot");
    configuration.queries = [];
    $(rootNode.getChildren()).each(function(index, child) {
        configuration.queries.push(child.data.query);
    });

    $.ajax({
        type : 'PUT',
        contentType : 'application/json',
        url : 'rest/stats/save',
        dataType : "json",
        data : JSON.stringify(configuration),
        success : function(data, textStatus, jqXHR) {
            alert('${tr.SaveStatsConfigurationSuccessfully}');

        },
        error : function(jqXHR, textStatus, errorThrown) {
            alert('${tr.SaveStatsConfigurationError} : ' + errorThrown);
        }
    });
}

function duplicate() {
    var rootNode = $("#tree").dynatree("getRoot");
    configuration.queries = [];
    $(rootNode.getChildren()).each(function(index, child) {
        configuration.queries.push(child.data.query);
    });

    $.ajax({
        type : 'PUT',
        contentType : 'application/json',
        url : 'rest/stats/duplicate',
        dataType : "json",
        data : JSON.stringify(configuration),
        success : function(data, textStatus, jqXHR) {
            alert('${tr.DuplicateStatsConfigurationSuccessfully}');
            configuration.id = data.id;
        },
        error : function(jqXHR, textStatus, errorThrown) {
            alert('${tr.DuplicateStatsConfigurationError}' + errorThrown);
        }
    });
}

function displayConfiguration(configuration) {
    var children = [];

    $(configuration.queries).each(function() {
        var child = {
            title : this.title,
            query : this
        };
        children.push(child);
    });

    $("#name").val(configuration.title);
    $("#context").val(configuration.context);

    $("#tree").dynatree({
        clickFolderMode : 1,
        children : children,
        onDeactivate : function(dtnode) {
            updateQuery(dtnode);
        },
        onActivate : function(dtnode) {
            displayQuery(dtnode);
        },
        dnd : {
            preventVoidMoves : true, // Prevent dropping nodes 'before self', etc.
            onDragStart : function(node) {
                /** This function MUST be defined to enable dragging for the tree.
                 *  Return false to cancel dragging of node.
                 */
                return true;
            },
            onDragEnter : function(node, sourceNode) {
                /** sourceNode may be null for non-dynatree droppables.
                 *  Return false to disallow dropping on node. In this case
                 *  onDragOver and onDragLeave are not called.
                 *  Return 'over', 'before, or 'after' to force a hitMode.
                 *  Return ['before', 'after'] to restrict available hitModes.
                 *  Any other return value will calc the hitMode from the cursor position.
                 */
                // Prevent dropping a parent below another parent (only sort
                // nodes under the same parent)
                if (node.parent !== sourceNode.parent) {
                    return false;
                }
                // Don't allow dropping *over* a node (would create a child)
                return [ "before", "after" ];
            },
            onDrop : function(node, sourceNode, hitMode, ui, draggable) {
                /** This function MUST be defined to enable dropping of items on
                 *  the tree.
                 */
                sourceNode.move(node, hitMode);
            }
        }
    });

    var rootNode = $("#tree").dynatree("getRoot");
    if (rootNode.hasChildren()) {
        rootNode.getChildren()[0].activate();
    }

}

function displayQuery(dtnode) {
    clearQuery();

    var query = dtnode.data.query;
    $("#title").val(query.title);
    $("#dbname").val(query.dbname);
    $("#statement").val(query.statement);
    $("#yaxis").val(query.yaxis.field.name);
    $("#zaxis").val(query.zaxis.field.name);
    var xaxis = "";
    if (query.xaxis) {
        xaxis = query.xaxis.field.name;
    }
    $("#xaxis").val(xaxis);

    var duration;
    var fieldname;
    if (query.interval) {
        duration = query.interval.duration;
        fieldname = query.interval.fieldname;
    }
    $("#interval\\.fieldname").val(fieldname);
    $("#interval\\.duration").val(duration);

    initInterval();

}

function clearQuery() {
    $("div#details input").val("");
    $("div#details textarea").val("");
    $("div#details select").val("");

}

function updateQuery(dtnode) {
    var query = dtnode.data.query;
    query.title = $("#title").val();
    query.dbname = $("#dbname").val();
    query.statement = $("#statement").val();

    if (!query.yaxis) {
        query.yaxis = {
            field : {
                name : ""
            }
        };
    }
    query.yaxis.field.name = $("#yaxis").val();

    if (!query.zaxis) {
        query.zaxis = {
            field : {
                name : ""
            }
        };
    }
    query.zaxis.field.name = $("#zaxis").val();


    var fieldname = "";
    var duration = $("#interval\\.duration").val();
    if (duration) {
        fieldname = $("#interval\\.fieldname").val();

    } else {
        if (!query.xaxis) {
            query.xaxis = {
                field : {
                    name : ""
                }
            };
        }
        query.xaxis.field.name = $("#xaxis").val();
    }

    if (duration || fieldname) {
        if (!query.interval) {
            query.interval = {};
        }
        query.interval.duration = duration;
        query.interval.fieldname = fieldname;
    }

}

function initInterval() {
    var fieldname = "";
    var duration = $("#interval\\.duration").val();

    if (parseInt(duration) > 0) {
        $("#interval_group_name").show();
        $("#xaxis_group").hide();
    } else {
        $("#interval_group_name").hide();
        $("#xaxis_group").show();
    }

}
