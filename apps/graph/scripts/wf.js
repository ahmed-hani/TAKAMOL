var ToolManager;
var selectTool = new Graphic.WFSelectTool();
var linkTool = new Graphic.WFLinkTool();
var panTool = new Graphic.WFPanTool();
var selShape;
var curProcName = "";
var curCategory = "";
var curDialog;
var selRecord;
var layout;

var mode = "select";


if ((typeof Range !== "undefined") && !Range.prototype.createContextualFragment) {
    Range.prototype.createContextualFragment = function(html) {
        var frag = document.createDocumentFragment(), div = document
                .createElement("div");
        frag.appendChild(div);
        div.outerHTML = html;
        return frag;
    };
}


function saveNodeInfo(e) {
    if (selShape) {
        selShape.setText($F("shapeName"));
        selShape.data.setDescription($F("shapeDesc"));
    }
}

function initRenderer(id) {
    if (!!document.createElementNS && !!document.createElementNS('http://www.w3.org/2000/svg', 'svg').createSVGRect) {
        renderer = new Graphic.SVGRenderer(id);
    }
    else {
        renderer = new Graphic.MixedVMLRenderer(id);
    }
}


function init(processName) {
    initRenderer("whiteboard");
    doTest();
    createGrid();
    initLayout();
    initToolBar();
    initProperties();
    loadHiddenData();

	var loading = Ext.get('loading');
	var mask = Ext.get('loading-mask');
	mask.setOpacity(0.7);
	mask.shift({
		xy:loading.getXY(),
		width:loading.getWidth(),
		height:loading.getHeight(),
		remove:true,
		duration:2,
		opacity:0.3,
		easing:'bounceOut',
		callback : function(){
			loading.fadeOut({duration:0.2,remove:true});
		}
	});
	selectTool.doubleClick = showShapeData;
	selectTool.onSelect = doOnSelectShape;
	linkTool.onSelect = doOnSelectShape;


    if (processName) {
        searchAndDrawProcess(processName);
    }

}


function searchAndDrawProcess(processName) {
    curProcName = processName;
    var url = "GetRecords";
    var ajax = new Ajax.Request(url, {
        method: "post",
        parameters : {"DBName" : "dPortal",
                      "TableName" : "CSPROC",
                      "command" : "select PROC_KEY, PROC_CAT from CSPROC where PROC_NAME='"  + processName + "'"
        },
        onSuccess: function(resp) {
          if (resp.responseText.indexOf("<error>") > -1) {
            alert(getErrorMsg(resp.responseText));
          } else {
            curCategory = resp.responseXML.getElementsByTagName('PROC_CAT').item(0).firstChild.nodeValue;
            var processKey = resp.responseXML.getElementsByTagName('PROC_KEY').item(0).firstChild.nodeValue;
            var params = "Exec?DataFlow=apps/jbpm/flows/getSavedProc.dfl&ProcId=" + processKey;
            new Ajax.Updater("resp", "Exec", {method: 'post', evalScripts: false, parameters: params, onComplete: drawProcess});
          }
        },
        onFailure: function(resp) {
          alert("${tr.Error:} " + resp.responseText);
        }
    });
}


function initLayout() {
   layout = new Ext.BorderLayout(document.body, {
        north: {
            split: false,
            initialSize: 30
        },
        south: {
            split: false,
            initialSize: 20
        },
        west: {
            title: "${tr.Tools}",
            split: true,
            initialSize: 120,
            maxSize: 120,
            titlebar: true,
            collapsible: true,
            animate: true
        },
        center: {
            autoScroll: true
        },
        east: {
            title: "${tr.VariablesProperties}",
            split: true,
            initialSize: 240,
            titlebar: true,
            collapsible: true,
            animate: true
        }
    });
    layout.beginUpdate();
    layout.add('north', new Ext.ContentPanel('toolbar', {fitToFrame:true}));
    //layout.add('south', new Ext.ContentPanel('footer', {fitToFrame:true}));
    layout.add('west', new Ext.ContentPanel('tools', {fitToFrame:true}));


    layout.add('center', new Ext.ContentPanel('whiteboardContainer', {title: '${tr.Graph}', autoScroll:true, fitToFrame:true, closable: false}));
    cpSource =  new Ext.ContentPanel('source', {autoCreate: true, title: '${tr.SourceXML}', closable: false});
    cpSource.on("activate", viewSource);
    cpSource.on("deactivate", viewGraph);
    layout.add('center', cpSource);

    layout.getRegion("center").getTabs().activate(0);

    layout.add('east', new Ext.ContentPanel('properties', {title: '${tr.Properties}', closable: false}));
    layout.add('east', new Ext.ContentPanel('variables', {autoCreate: true, title: '${tr.Variables}', closable: false}));
    layout.getRegion("east").getTabs().activate(0);

    layout.endUpdate();



    //layout.getRegion("east").collapse();
}

function viewSource(cpSource) {
   var xml = prepProcDef(curProcName);
   var offset = 2;
   if (navigator.appName == 'Microsoft Internet Explorer') {
       offset = 6;
   }
   var center = layout.getRegion("center");
   var height = center.getTabs().bodyEl.getHeight();
   var width = center.getTabs().bodyEl.getWidth();
	$("source-container").setStyle({
  		height: (height - offset) + "px",
  		width: (width - offset) + "px",
	});

   $("source-container").value =  xml;
   cpSource.getEl().appendChild("hd-source");
}

function viewGraph(cpSource) {
   var xml = $("source-container").value;
   try {
     drawProcessFromXML(xml);
   }
   catch (e) {
        alert(e);
   }
}

/*
function createGrid() {
    // shorthand alias
    var fm = Ext.form, Ed = Ext.grid.GridEditor;

    // the column model has information about grid columns
    // dataIndex maps the column to the specific data field in
    // the data store (created below)
    var v_cm = new Ext.grid.ColumnModel([
        //{
        //   header: " ",
        //   dataIndex: 'dd',
        //   width: 10
        //},
        {
           header: trName,
           dataIndex: 'varName',
           width: 100,
           editor: new Ed(new fm.TextField({
               allowBlank: false,
               selectOnFocus: true
           }))
        },{
           header: trAccess,
           dataIndex: 'access',
           width: 50,
           editor: new Ed(new Ext.form.ComboBox({
               typeAhead: true,
               triggerAction: 'all',
               transform:'read-write',
               lazyRender:true,
               selectOnFocus: true
            }))
        },{
           header: trValue,
           dataIndex: 'value',
           width: 60,
           align: 'left',
           editor: new Ed(new fm.TextField({
               allowBlank: true,
               selectOnFocus: true
           }))
        }]);

    // by default columns are sortable
    v_cm.defaultSortable = false;

    // this could be inline, but we want to define the Variable record
    // type so we can add records dynamically
    var v_variable = Ext.data.Record.create([
           //{name: 'dd', type: 'string', mapping: 0},
           {name: 'varName', type: 'string', mapping: 1},
           {name: 'access', type: 'string', mapping: 2},
           {name: 'value', type: 'string', mapping: 3}
      ]);



    // create the Data Store
    var v_ds = new Ext.data.Store({
        proxy: new Ext.data.MemoryProxy([]),
        reader: new Ext.data.ArrayReader({}, v_variable)
    });

    // create the editor grid
    var v_grid = new Ext.grid.EditorGrid('editor-grid', {
        ds: v_ds,
        cm: v_cm,
        sm: new Ext.grid.RowSelectionModel({singleSelect:true}),
        enableColLock:false
    });

    var v_layout = Ext.BorderLayout.create({
        center: {
            margins:{left:3,top:3,right:3,bottom:3},
            panels: [new Ext.GridPanel(v_grid)]
        }
    }, 'grid-panel');


    // render it
    v_grid.render();

    var v_gridHead = v_grid.getView().getHeaderPanel(true);
    var v_tb = new Ext.Toolbar(v_gridHead);
    v_tb.addButton({text: trAddVariable, icon: "apps/graph/images/new.png", cls: "x-btn-text-icon", handler:function (){
            var v = new v_variable({
                varName: '',
                access:'',
                value:''
            });
            v_grid.stopEditing();
            v_ds.insert(0, v);
            v_grid.startEditing(0, 0);}
    });

    v_tb.addButton({text: trDeleteVariable, icon: "apps/graph/images/new.png", cls: "x-btn-text-icon", handler:function (){
        var sm = v_grid.getSelectionModel();
        var record = sm.getSelected();
        v_ds.remove(record);}
    });

}*/


function createGrid() {
//////////////Create Controlller grid
    // shorthand alias
    var fm = Ext.form, Ed = Ext.grid.GridEditor;

    // the column model has information about grid columns
    // dataIndex maps the column to the specific data field in
    // the data store (created below)
    var cm = new Ext.grid.ColumnModel([
        {
           header: trName,
           dataIndex: 'name',
           width: 160,
           editor: new Ed(new fm.TextField({
               allowBlank: false,
               selectOnFocus: true
           }))
        },/*{
           header: trAccess,
           dataIndex: 'access',
           width: 100,
           editor: new Ed(new Ext.form.ComboBox({
               typeAhead: true,
               triggerAction: 'all',
               transform:'read-write',
               lazyRender:true,
               selectOnFocus: true
            }))
        },*/
        {
           header: trMappedName,
           dataIndex: 'mappedName',
           width: 160,
           align: 'left',
           editor: new Ed(new fm.TextField({
               allowBlank: true,
               selectOnFocus: true
           }))
        }]);

    // by default columns are sortable
    cm.defaultSortable = false;

    // this could be inline, but we want to define the Variable record
    // type so we can add records dynamically
    var variable = Ext.data.Record.create([
           {name: 'name', type: 'string', mapping: '@name' },
           //{name: 'access', type: 'string', mapping: '@access'},
           {name: 'mappedName', type: 'string', mapping: '@mappedName'}

      ]);

    // create the Data Store
    var ds = new Ext.data.Store({
        //proxy: new Ext.data.MemoryProxy(null),
        reader: new Ext.data.XmlReader({record: "variable"}, variable)
    });

    /*ds.on("add", onAddVariable);
    ds.on("update", onUpdateVariable);
    ds.on("remove", onRemoveVariable);*/



    // create the editor grid
    GRID_VARIABLES = new Ext.grid.EditorGrid('node_editor-grid', {
        ds: ds,
        cm: cm,
        sm: new Ext.grid.RowSelectionModel({singleSelect:true}),
        enableColLock:false
    });

    var layout = Ext.BorderLayout.create({
        center: {
            margins:{left:3,top:3,right:3,bottom:3},
            panels: [new Ext.GridPanel(GRID_VARIABLES)]
        }
    }, 'node_grid-panel');


    // render it
    GRID_VARIABLES.render();




    var gridHead = GRID_VARIABLES.getView().getHeaderPanel(true);
    var tb = new Ext.Toolbar(gridHead);
    tb.addButton({text:  trAddVariable, icon: "apps/graph/images/new.png", cls: "x-btn-text-icon", handler:function (){
            var v = new variable({name:'', access:'', mappedName:''});
            GRID_VARIABLES.stopEditing();
            ds.insert(0, v);
            GRID_VARIABLES.startEditing(0, 0);}
    });

    tb.addButton({text: trDeleteVariable, icon: "apps/graph/images/new.png", cls: "x-btn-text-icon", handler:function (){
        var sm = GRID_VARIABLES.getSelectionModel();
        var record = sm.getSelected();
        ds.remove(record);}
    });
}



function initProperties() {
    var form = new Ext.form.Form({labelAlign: 'top', labelWidth: 75});
    var nn = new Ext.form.TextField({id: 'shapeName', fieldLabel: '${tr.NodeName}', name: 'shapeName', allowBlank: true});
    var nd = new Ext.form.TextArea({id: 'shapeDesc', fieldLabel: '${tr.Description}', name: 'shapeDesc', allowBlank: true,
                 grow: true, growMin: 60, growMax: 300,
                 autoCreate: {tag: "textarea", style:"width: 100%; height: 60px;", autocomplete: "off"}


                 });
    form.fieldset({id: 'genForm', legend:'${tr.General}'}, nn, nd);
    nn.on("change", saveNodeInfo);
    form.render("gen-div");
}

function initToolBar() {
    var tb = new Ext.Toolbar("toolbar");
    tb.addButton({text: "${tr.New}", icon: "apps/graph/images/new.png", cls: "x-btn-text-icon", handler: newFile});
    tb.addButton({id: "openBtn", text: "${tr.Open}", icon: "apps/graph/images/open.png", cls: "x-btn-text-icon", handler: showOpenDialog});
    tb.addButton({text: "${tr.Save}", icon: "apps/graph/images/save.gif", cls: "x-btn-text-icon", handler: saveCurProc});
    tb.addButton({text: "${tr.SaveAs}", icon: "apps/graph/images/save.gif", cls: "x-btn-text-icon", handler: showSaveAsDialog});
    tb.addSeparator();
    tb.addButton({id: "loadBtn", text: "${tr.Load}", icon: "apps/graph/images/load.png", cls: "x-btn-text-icon", handler: showLoadDialog});
    tb.addButton({text: "${tr.Deploy}", icon: "apps/graph/images/deploy.png", cls: "x-btn-text-icon", handler: showDeployDialog});
    tb.addSeparator();
    tb.addButton({text: "${tr.ZoomIn}", icon: "apps/graph/images/zoom_in.png", cls: "x-btn-text-icon", handler: zoomIn});
    tb.addButton({text: "${tr.ZoomOut}", icon: "apps/graph/images/zoom_out.png", cls: "x-btn-text-icon", handler: zoomOut});
    tb.addButton({text: "${tr.Pan}", icon: "apps/graph/images/pan.png", cls: "x-btn-text-icon", handler: selectPanMode});
}

function loadHiddenData() {
    var params = "DataFlow=apps/graph/flows/getActions.dfl&Template=apps/graph/templates/action";
    new Ajax.Updater("hd-actions", "Exec", {method: 'post', evalScripts: true, parameters: params, onComplete: function() {
        showLoadMsg("${tr.ActionListloaded}");
        loadFieldsForActions();
    }});
}

function loadFieldsForActions() {
    var sel = $("wf-actions");
    if (!sel) return;
    var nbr = sel.options.length;
    for (var i = 0; i < nbr; i++) {
        var opt = sel.options[i];
        var cls = opt.value;
        var id = opt.id;
        if (id == null || id == "") id = cls;
        if (cls != "") {
            var div = document.createElement("div");
            div.id = "div-" + id;
            $("hidden-divs").appendChild(div);
            var url = opt.getAttribute("csUI");
            if (url != null && url != "") {
                new Ajax.Updater(div, url, {method: 'post', evalScripts: true});
            } else {
                var params = "DataFlow=apps/graph/flows/getActionFields.dfl&Template=apps/graph/templates/fields&ClassName=" + cls + "&id=" + id;
                new Ajax.Updater(div, "Exec", {method: 'post', evalScripts: true, parameters: params});
            }
        }
    }
}

function doTest() {
    if (ToolManager)
        ToolManager.setRenderer(renderer);
    else {
        ToolManager = new Graphic.ToolManager(renderer);
        ToolManager.setTool(new Graphic.WFSelectTool());
    }
}

function selectPanMode() {
    ToolManager.setTool(panTool);
}

function setMode(m) {
    mode = m;
    switch (mode) {
    	case "select":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = null;
    		break;
    	case "start":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFStart;
    		break;
    	case "state":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFState;
    		break;
    	case "end":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFEnd;
    		break;
    	case "endCFS":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFCFSEnd;
            break;
    	case "fork":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFFork;
    		break;
    	case "join":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFJoin;
    		    break;
    	case "decision":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFDecision;
    		break;
    	case "node":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFNode;
    		break;
    	case "task":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFTask;
    		break;
    	case "procState":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFProcState;
    		break;
    	case "superState":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFSuperState;
    		break;
        case "taskCFS":
            ToolManager.setTool(selectTool);
            selectTool.nodeType = Graphic.WFCFSTask;
            break;
    	case "link":
            ToolManager.setTool(linkTool);
    		break;
    	default:
    		break;
    }
}

function newFile() {
    renderer.clear();
    linkTool.selPoint = null;
    linkTool.dirLine = null;
    curCategory = "";
    curProcName = "";
}

function getNewDialog(title, width, height, buttons) {
    var dlg = new Ext.BasicDialog(Ext.id, {modal:true, width: width, height: height, shadow:true, title: title, autoCreate: true});
    dlg.addKeyListener(27, deleteDlg, dlg);
    for (var i = 0; i < buttons.length; i++) {
        var btn = buttons[i];
        dlg.addButton(btn.label, btn.action, dlg);
    }
    curDialog = dlg;
    Element.update(dlg.body.dom, "${tr.Loading}...");
    dlg.show();
    return dlg;
}



function showLoadDialog() {
    var dlg = getNewDialog("${tr.DeployedProcesses}", 500, 300, [{label: "${tr.Open}", action: openProcess}, {label: "${tr.Cancel}", action: deleteDlg}]);
    var params = "DataFlow=apps/jbpm/flows/getProcList.dfl&Template=apps/jbpm/templates/procList";
	new Ajax.Updater(dlg.body.dom, "Exec", {method: 'post', evalScripts: true, parameters: params});
}

function showOpenDialog() {
    var dlg = getNewDialog("${tr.SavedProcesses}", 500, 300, [{label: "${tr.Open}", action: openSavedProc}, {label: "${tr.Cancel}", action: deleteDlg}]);
    var params = "Exec?DataFlow=apps/jbpm/flows/getSavedProcList.dfl&Template=apps/jbpm/templates/savedProcList";
    new Ajax.Updater(dlg.body.dom, "Exec", {method: 'post', evalScripts: true, parameters: params});
}

function openSavedProc(dlg) {
    curCategory = selRecord.data.cat;
    curProcName = selRecord.data.name;
    var params = "Exec?DataFlow=apps/jbpm/flows/getSavedProc.dfl&ProcId=" + selRecord.data.key;
    new Ajax.Updater("resp", "Exec", {method: 'post', evalScripts: false, parameters: params, onComplete: drawProcess});
    deleteDlg(dlg);
}

function showDeployDialog() {
    Ext.Msg.show({title: trName, msg: trProcessName, width: 200, prompt: true, buttons: Ext.MessageBox.OKCANCEL, fn: deploy, value: curProcName});
}

function saveCurProc() {
    if (!curProcName || !curCategory) {
        showSaveAsDialog();
    } else {
        saveProcess();
    }
}

function showSaveAsDialog() {
    var dlg = getNewDialog("${tr.ProcessDefinition}", 400, 180, [{label: "${tr.Save}", action: updateCurProcAndSave}, {label: "${tr.Cancel}", action: deleteDlg}]);
    var params = "Exec?DataFlow=apps/jbpm/flows/getCatList.dfl&Template=apps/graph/templates/saveDlg&Category=" + curCategory + "&ProcName=" + curProcName;
   new Ajax.Updater(dlg.body.dom, "Exec", {method: 'post', evalScripts: true, parameters: params});
}

function updateCurProcAndSave(dlg) {
    curProcName = $F("procName");
    curCategory = window._catField.getValue();
    dlg.scope.destroy(true);
    saveProcess();
}

function deleteDlg(dlg) {
    if (dlg instanceof Ext.BasicDialog) {
        dlg.destroy(true);
    } else if (dlg.scope) {
        dlg.scope.destroy(true);
    } else if (curDialog) {
        curDialog.destroy(true);
        curDialog = null;
    }
}

function saveProcess() {
    var url = "ProcessPackager";

    var ajax = new Ajax.Request(url, {
        method: "post",
        parameters :{   "Action"  : "save",
                        "Category" : curCategory,
                        "Process" : prepProcDef(curProcName),
                        "ProcName" : curProcName
                    },
        onSuccess: function(resp) {
          if (resp.responseText.indexOf("<error>") > -1) {
            alert(getErrorMsg(resp.responseText));
          } else {
            Ext.MessageBox.alert('', trSuccess);
          }
        },
        onFailure: function(resp) {
          alert("${tr.Error:} " + resp.responseText);
        }
    });
}

function openProcess(dlg) {
    curCategory = "";
    curProcName = selRecord.data.name;
    var params = "ProcessPackager?Action=getprocdef&ProcessId=" + selRecord.data.key;
    new Ajax.Updater("resp", "ProcessPackager", {method: 'post', evalScripts: false, parameters: params, onComplete: drawProcess});
    deleteDlg(dlg);
}

function drawProcess(response) {
    var xml = response.responseText;
    try {
      drawProcessFromXML(xml);
    }
    catch (e){
        alert(e);
    }

}




function loadXMLProcess(xml) {
    if (window.DOMParser) {
        parser=new DOMParser();
        xmlDoc=parser.parseFromString(xml,"text/xml");
    }
    else { // Internet Explorer
        xmlDoc=new ActiveXObject("Microsoft.XMLDOM");
        xmlDoc.async=false;
        xmlDoc.loadXML(xml);
    }
    return xmlDoc;
}





function drawProcessFromXML(xml) {
    var shapes = [];
    if (xml) {
        renderer.clear();
        linkTool.selPoint = null;
        linkTool.dirLine = null;

        var doc = loadXMLProcess(xml);
        var root = doc.documentElement;

        if (root == null || root.tagName=="parsererror") {
            throw "${tr.ParserError}";
        }
        var processdefinition = Jpdl.ProcessDefinition.parseXML(doc.documentElement);
        //Start Shape
        var startState = processdefinition.getStartState();

        var nodes = processdefinition.getNodes();
        if (startState) {
            nodes.push(startState);
        }

        //Build shapes
        for (var i = 0; i < nodes.length; i++) {
           var shape = buildShape(nodes[i]);
           if(nodes[i].active=="true") {
               shape.setFill({r: 255, g: 171, b: 76, a: 175});
               shape.setStroke({r: 255, g: 171, b: 76, a: 250, w: 0.5});
           }

           shapes[shape.getName()] = shape;
        }

        //Build link
        for (var i = 0; i < nodes.length; i++) {
            buildLinks(nodes[i], shapes);
        }

        renderer.draw();
        ToolManager.setTool(selectTool);
    }
}



function buildShape(jpdlnode) {
    var shape = null;
    switch (jpdlnode.getClass().TAGNAME) {
        case "start-state":
            shape = new Graphic.WFStart(renderer);
            break;
        case "state":
            shape = new Graphic.WFState(renderer);
            break;
        case "end-state":
            shape = new Graphic.WFEnd(renderer);
            break;
        case "task-node":
            shape = new Graphic.WFTask(renderer);
            break;
        case "node":
            shape = new Graphic.WFNode(renderer);
            break;
        case "fork":
            shape = new Graphic.WFFork(renderer);
            break;
        case "join":
            shape = new Graphic.WFJoin(renderer);
            break;
        case "decision":
            shape = new Graphic.WFDecision(renderer);
            break;
        case "super-state":
            shape = new Graphic.WFSuperState(renderer);
            break;
        case "process-state":
            var subprocess = jpdlnode.getSubProcess();
            if (subprocess && subprocess.name == "CFSProc") {
                var taskType;
                var event = jpdlnode.getEvent("node-enter");
                var ascc = event.getASCC();
                if (ascc.length > 0) {
                    var script = ascc[0];
                    if (script) {
                        var expression = script.expression.content;
                        var i1 = expression.indexOf('"');
                        var i2 = expression.lastIndexOf('"');
                        taskType = expression.substring(i1+1, i2);
                    }
                }
                shape = new Graphic.WFCFSTask(renderer, taskType);
            }
            else {
                shape = new Graphic.WFProcState(renderer);
            }
            break;
        default:
            break;

    }
    if (shape) {
        shape.setData(jpdlnode);
        shape.setText(jpdlnode.name);
        var pos = jpdlnode.getBounds();
        if (pos.w < 0 || pos.h < 0) {
            shape.setLocation(round(pos.x), round(pos.y));
        } else {
            shape.setBounds(round(pos.x), round(pos.y), round(pos.w), round(pos.h));
        }
        renderer.add(shape);
    }
    return shape;
}



function buildLinks(node, shapes) {
    var nodeName = node.name;

    var transitions = node.getTransitions();
    for (var i = 0; i < transitions.length; i++) {
        var transition = transitions[i];
        var to = transition.getTo();

        //End shape
        var endShape = shapes[to];
        var dest = endShape.getBounds();

        //Start shape
        var startShape = shapes[nodeName];
        var pos = startShape.getBounds();

        var ss, es;
        if (pos.y + pos.h < dest.y) {
            es = "n";
            if (pos.x > dest.x + dest.w / 2) {
                ss = "w";
            } else if (pos.x + pos.w < dest.x + dest.w /2) {
                ss = "e";
            } else {
                ss = "s";
            }
        } else if (pos.y < dest.y + dest.h) {
            if (pos.x > dest.x + dest.w) {
                ss = "w"; es = "e";
            } else {
                ss = "e"; es = "w";
            }
        } else {
            es = "s";
            if (pos.x > dest.x + dest.w) {
                ss = "w";
            } else if (pos.x + pos.w < dest.x) {
                ss = "e";
            } else {
                ss = "n";
            }
        }

        var startPos = transition.getStartPos();
        var endPos = transition.getEndPos();

        var link = new Graphic.WFLink(renderer);
        link.setStroke({r: 128, g: 128, b: 128, a: 128, w: 2});
        link.setStartShape(startShape, startPos);
        if (!startPos) {
            link.startSide = ss;
        }
        link.setEndShape(endShape, endPos);
        if (!endPos) {
          link.endSide = es;
        }
        endShape.addInLink(link);
        startShape.addOutLink(link);
        link.setData(transition);
        renderer.add(link);
        link.drawLink();
        if (transition.name) {
          link.setText(transition.name);
        }
    }

}



function deploy(btn, procName) {
    if (btn != 'ok') return;
    curProcName = procName;
    var ajax = new Ajax.Request("ProcessPackager", {
        method: "post",
        parameters : {"Action" : "deploy",
                      "ProcName" : procName,
                      "Process"  : prepProcDef(curProcName)
                     },
        onSuccess: function(resp) {
          if (resp.responseText.indexOf("<error>") > -1) {
            alert(getErrorMsg(resp.responseText));
          } else {
            Ext.MessageBox.alert('', trSuccess);
          }
        },
        onFailure: function(resp) {
          alert("${tr.Error:} " + resp.responseText);
        }
    });
}

function getAllTransitions() {
    var transitions = [];
    for (var i = 0; i < shapes.length; i++) {
        var shape = shapes[i];
        if (!shape.canLink) continue;

        //Get all transition and set to attribute
        var outlinks = shape.getOutLinks();
        for (var j=0; j<outlinks.length; j++) {
            var outlink = outlinks[j];
            var transition = new Jpdl.Transition(outlink.textString, outlink.endShape.getName(), outlink.startLinkPoint, outlink.endLinkPoint);
            transitions.push(transition);
        }
    }
    return transitions;
}


function prepProcDef(procName) {
    //create a process definition
    var processDefinition = new Jpdl.ProcessDefinition(procName);
    //get all shapes
    var shapes = renderer.shapes();

    //add all shapes to processdefinition
    for (var i = 0; i < shapes.length; i++) {
        var shape = shapes[i];
        if (!shape.canLink) continue;

        //Get all transition and set to attribute
        var jpdlNode = shape.getData();
        //Clear all recurencies transitions
        jpdlNode.clearTransitions();
        jpdlNode.name = shape.textString;
        var outlinks = shape.getOutLinks();
        for (var j=0; j<outlinks.length; j++) {
            var outlink = outlinks[j];
            var transition = outlink.getData();
            //Update transition from outlink properties
            transition.setName(outlink.textString);
            transition.setTo(outlink.endShape.getName());
            transition.setStartPos(outlink.startLinkPoint);
            transition.setEndPos(outlink.endLinkPoint);
            jpdlNode.addTransition(transition);
        }
        //Add bounds
        jpdlNode.setBounds(shape.getBounds());
        if (jpdlNode instanceof Jpdl.StartState) {
            processDefinition.setStartState(jpdlNode);
        }
        else {
            processDefinition.addNode(jpdlNode);
        }

    }
    //get xml result
    return  processDefinition.toXML();
}

function round(n) {
    var mid = 5;
    var dif = n % 10;
    var val = n;
    if (dif <= mid) {
      val -= dif;
    } else {
      val = val - dif + 10;
    }
    return val;
}

function zoomIn() {
    var viewing = renderer.getViewing();
    viewing.sx *= 1.1;
    viewing.sy *= 1.1;
    renderer.setViewing(viewing);
}

function zoomOut() {
    var viewing = renderer.getViewing();
    viewing.sx *= 1/1.1;
    viewing.sy *= 1/1.1;
    renderer.setViewing(viewing);
}

function doOnSelectShape(shape) {
    if (shape.select) {
        shape.select();
    }
}

function showLoadMsg(msg) {
    var div = document.createElement("div");
    Element.update(div, msg);
    var loaded = $("loaded");
    if (loaded) {
        loaded.appendChild(div);
    }
}

function getErrorMsg(xml) {
  var str = xml;
  var p1 = xml.indexOf("<![CDATA[");
  var p2 = xml.indexOf("]]>");
  if (p1 > -1 && p2 > p1) {
    str = xml.substring(p1 + 9, p2);
  }
  return str;
}
