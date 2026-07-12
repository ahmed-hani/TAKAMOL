var dialog;
var selShape;
var CloneJpdlNode;
var CurAction;
var CurEvent;

function createDialog() {
    if (!dialog) {
        dialog = new Ext.BasicDialog("dlg", {
                modal:true,
                width:600,
                height:400,
                shadow:true,
                minWidth:300,
                minHeight:300
        });
        dialog.addKeyListener(27, cancelShapeData, dialog);
        dialog.addButton('${tr.Save}', updateShapeData, dialog);
        dialog.addButton('${tr.Cancel}', cancelShapeData, dialog);
        dialog.on('hide', closeShape, dialog);
    }
}


function closeShape() {
    CloneJpdlNode = null;
    CurAction= null;
    CurEvent= null;
    cancelEditAction();
    selShape.close();
}

function showShapeData(x, y, event) {
    //clear controller
    $("dlg-content").update("");

    initController();

    createDialog();
    dialog.resizeTo(600, 400);
    CloneJpdlNode = Jpdl.Utils.clone(selShape.getData());
    selShape.showDialog();
    dialog.show();
}

function cancelShapeData() {
    cancelEditAction();

    dialog.hide();
}


function updateShapeData() {
    if (selShape instanceof Graphic.WFTask || selShape instanceof Graphic.WFStart) {
        saveController();
    }
    selShape.setData(CloneJpdlNode);
    try {
        var bret = selShape.update();
        if (bret == false) {
            //there is a blocker 
            //otherwise, even undefined close the dialog
        }
        else {
            dialog.hide();
        }
    }
    catch (e) {
        alert(e);
    }
    
}

function initController() {
    var store = GRID_VARIABLES.getDataSource();
    store.removeAll();
}

function saveController() {
    var store = GRID_VARIABLES.getDataSource();
    var count = store.getCount();

    //Clear controller
    var controller = null;

    //Update controller
    if (count>0) {
        controller = new Jpdl.Controller();
        //add current variables
        for (var i=0; i<count; i++) {
            var record = store.getAt(i);
            controller.addVariable(new Jpdl.Variable(record.get('name'),  "read,write", record.get('mappedName')));
        }
    }

    CloneJpdlNode.getTask().setController(controller);



}

function showController(tab) {
    if (!tab.bodyEl.dom.getElementsByTagName("div").length) {
        tab.bodyEl.appendChild($("node_grid-panel"));
    }

    var controller = CloneJpdlNode.getTask().getController();
    if (controller) {
        var doc = XmlDocument.create();
        doc.loadXML(controller.toXML());
        var store = GRID_VARIABLES.getDataSource();
        store.proxy = new Ext.data.MemoryProxy(doc);
        store.load();
    }

}






function showActionsBefore() {
    CurEvent = CloneJpdlNode.getEvent(Jpdl.Event.TYPE__NODE_ENTER);
    showEvent();

}


function showActionsAfter() {
    CurEvent = CloneJpdlNode.getEvent(Jpdl.Event.TYPE__NODE_LEAVE);
    showEvent();
}

function showEvent() {
    var html = "";
    var containerToDisplay;
    var containerToHide;

    if (CurEvent) {
        if (CurEvent.type == Jpdl.Event.TYPE__NODE_ENTER) {
            containerToDisplay = selShape.prefix + "_actionsBeforeContainer";
            containerToHide = selShape.prefix + "_actionsAfterContainer";
        }
        else {
            containerToDisplay = selShape.prefix + "_actionsAfterContainer";
            containerToHide = selShape.prefix + "_actionsBeforeContainer";
        }

        var template = TrimPath.parseTemplate($("tmpl-actions").value);
        var asccs = CurEvent.getASCC();
        for(var i=0; i<asccs.length; i++) {
            var ascc = asccs[i];
            //only display actions
            if (ascc.getClassName) {
                var action = ascc.getClassName();
                ascc.label = getActionLabel(action);
            }
        }
        html = template.process({event: CurEvent});
        
        Element.update(containerToDisplay, html);
        Element.update(containerToHide, "");
    }
}


function addAction(element, type) {
    cancelEditAction();
    CurAction = new Jpdl.Action();
    CurAction.isNew = true;


    var elt = $(element);
    var newAction = elt.next('div',1);

    $(newAction).appendChild($("f-action"));
    $("wf-actions").focus();
}

function editAction(index) {

    var div = $("action-" + index);
    div.update("");

    div.appendChild($("f-action"));

    CurAction = CurEvent.getOneASCC(index);
    $("wf-actions").value = CurAction.getClassName();

    var classId = $("wf-actions").options[$("wf-actions").selectedIndex].id;
    var actionDiv = "div-" + classId;
    Element.update("action-fields", $(actionDiv).innerHTML);
    //$("action-fields").appendChild($(actionDiv));
    var parameters = CurAction.getParameters();
    for (var i = 0; i < parameters.length; i++) {
        var parameter = parameters[i];
        var obj=null;
        var elements = $("action-fields").getElementsByTagName("*");
        for (var j=0; j<elements.length; j++) {
            if (elements[j].getAttribute("name") == parameter.getName()) {
                obj = elements[j];
                break;
            }
        }
        if (obj) {
            if (parameter.isSimple()) {
                if (obj.type == "checkbox") {
                    obj.checked = parameter.getValue() == obj.value;
                }
                else {
                    obj.value = parameter.getValue();
                }
            }
            else {
                var array =  parameter.getValue();
                for (var j=0; j<array.length; j++) {
                    var row = addRow(obj);
                    var input = row.getElementsByTagName("INPUT")[0];
                    input.value = array[j];
                }
            }
        }

    }
}

function searchAscendantTagName(obj, tagname) {
    var searchObj = null;
    var i=0;
    while (searchObj == null && i<100) {
        i++;
        if (obj.tagName == tagname) {
            searchObj = obj;
            break;
        }
        obj = obj.parentNode;
    }
    return searchObj;
}


function addRow(obj){
    var row =null;
    var table = searchAscendantTagName(obj, "TABLE");

    if (table) {
        row = $("hd-fieldlist").cloneNode(true);
        row.id = "";
        table.tBodies[0].appendChild(row);
    }
    return row;
}


function removeRow(obj){
    var row = searchAscendantTagName(obj, "TR");

    if (row) {
        row.parentNode.removeChild(row);
    }
}






function getActionFields(sel) {
    var action = $F(sel);
    if (action == null || action == "") return;

    var opt = sel.options[sel.selectedIndex];
    var divId = opt.id;
    if (divId == null || divId == "") divId = opt.value;
    divId = "div-" + divId;

    Element.update("action-fields", $(divId).innerHTML);

    CurAction.setClassName(sel.value);
}



function getActionLabel(className) {
    var label = className;
    var options = $("wf-actions").options;
    for (var i=0; i<options.length; i++) {
        var opt = options[i];
        if (className == opt.value) {
            label = opt.label; 
            break;
        }
        
    }    
    return label;
}










function cancelEditAction() {
   //init all action part
    $("hd-actions").appendChild($("f-action"));

    $("wf-actions").value = "";
    Element.update("action-fields", "");
    showEvent();

}



function updateAction() {


    //Simple type
    var parameters = [];
    var elts = $("action-fields").getElementsByClassName("fld");
    for (var i = 0; i < elts.length; i++) {
        var container = elts[i];
        if (container.tagName == "TABLE") {
            var rows = container.tBodies[0].rows;
            var array = [];
            for (j=0;j<rows.length; j++) {
                var input = rows[j].getElementsByTagName("INPUT")[0];
                array.push(input.value);
            }
            parameters.push(new Jpdl.Parameter(elts[i].getAttribute("name"), array));
        }
        else {
            if (elts[i].type != "checkbox" || (elts[i].type == "checkbox" && elts[i].checked)) {
                parameters.push(new Jpdl.Parameter(elts[i].getAttribute("name"), elts[i].value));
            }
        }
    }
    CurAction.setParameters(parameters);



    if (CurAction.isNew) {
        CurEvent.addASCC(CurAction);
        CurAction.isNew = false;
    }
    //init all action part
     cancelEditAction();
     showEvent();
}











function deleteAction(index) {
    var ascc = CurEvent.getASCC();
    ascc = ascc.without(ascc[index]);
    CurEvent.setASCC(ascc);
    showEvent();
}
