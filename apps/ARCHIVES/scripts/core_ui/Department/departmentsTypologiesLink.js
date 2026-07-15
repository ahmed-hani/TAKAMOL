//extends helper
function extend(ChildClass, ParentClass) {
    ChildClass.prototype = new ParentClass();
    ChildClass.prototype.constructor = ChildClass;
}

// check if variable exists
function isDefined(data) {
    return (data != null && typeof data != "undefined");
}

var genericFancyTree = null;
var departmentsFancyTree = null;
var typoAttributesFancyTree = null;

var typologiesFancyTree = null;
var typologiesSearchFancyTree = null;
var referentialsFancyTree = null;

// ///////////////////////////////////////////////////////////////////////////////////////
// FANCYTREE SUPERCLASS /////////////////////////////////////////////////
function FancyTree() {

    this.title;
    this.location;

    this.tree = null;
    this.root = null;

    // tree options
    this.hasCheckbox;
    this.isAutoCollapse;
    this.isLazy;
    this.selectMode;
    this.autoExpand;

    // extensions
    this.extensions = [ "filter" ];
    this.filter = {
        autoApply : true, // Re-apply last filter if lazy data is loaded
        mode : "dimm",
        counter : false
    };

    // generic events
    this.onRender = function(event, data) {
    }
    this.onCreateNode = function(event, data) {
    }
    this.onClick = function(event, data) {
    }
    this.onSelect = function(event, data) {
    }
    this.onBeforeSelect = function(event, data) {
    }
    this.onInit = function(event, ctx) {
    }
    this.onLoadChildren = function(event, ctx) {
    }

    this.destroy = function() {

        try {

            $(this.location).fancytree("destroy");

            // clear location and title
            var htmlNode = $(this.location).empty().clone();
            var container = $(this.location).parent();

            $(this.location).remove();

            $(container).parent().find(".treeTitle").empty();
            $(container).append(htmlNode);

        } catch (e) {
        }
    }

    this.reload = function(data) {

        try {
            this.getTree().reload(data);
        } catch (e) {
            this.create(data);
        }

    }

    this.create = function(data) {

        try {

            var self = this;

            $(this.location).fancytree({

                extensions : this.extensions,
                filter : this.filter,

                autoCollapse : this.isAutoCollapse,
                checkbox : this.hasCheckbox,
                source : data,
                selectMode : this.selectMode,

                renderNode : function(event, data) {
                    self.onRender(event, data);
                },

                lazyLoad : function(event, data) {
                    self.onLazyLoad(event, data);
                },

                click : function(event, data) {
                    self.onClick(event, data);
                },
                select : function(event, data) {
                    self.onSelect(event, data);
                },
                createNode : function(event, data) {
                    self.onCreateNode(event, data);
                },
                init : function(event, ctx) {
                    self.onInit(event, ctx);
                },
                loadChildren : function(event, ctx) {
                    self.onLoadChildren(event, ctx);
                }
            });

        } catch (e) {

            throw e;
        }
    }

    this.getTree = function() {

        var tree;
        try {

            tree = $(this.location).fancytree("getTree");

        } catch (e) {

            tree = null;
        }
        return tree;
    }

    this.getRoot = function() {

        var root;
        try {
            root = $(this.location).fancytree("getRootNode");
        } catch (e) {
            root = null;
        }
        return root;
    }

    this.clearFilter = function() {

        var tree = this.getTree();

        if (isDefined(tree)) {
            tree.clearFilter();
        }
    }

    // methods to override
    this.clear = function() {
    }
    this.filterOn = function(object) {
    }
    this.parseObjectFromAdapter = function(data) {
    }

}
// ////////////////////////////////////////////////////////////////////////////////////SERVICES
// FANCYTREE - EXTENDS FANCYTREE
// ////////////////////////////////////////////////////////////////
function DepartmentsFancyTree() {

    this.title = null;
    this.location = "#departmentsTree";
    this.isLazy = false;
    this.isAutoCollapse = true;
    this.selectedDepartment = null;
    this.autoExpand = true;

    this.typosTreesFilterBtn = "<input type='button'  title='${tr.selectTreeViewsToDisplay}' class='selectTreeViewsBtn' value='-->' />";

    // filter nodes from a departments list
    this.filterOn = function(departments) {

        var exp = "(";
        for (i = 0; i < departments.length; i++) {

            if (i != 0) {
                exp += "|";
            }
            exp += departments[i].name;
        }

        exp += ")";

        var regEx = new RegExp(exp);
        this.getTree().filterNodes(function(node) {

            return regEx.test(node.title);
        });
    }

    // build full departments tree
    this.build = function() {

        try {

            var departmentsTree = this.loadDepartmentsTree();

            if (this.getTree() != null) {
                this.destroy();
            }

            if (isDefined(departmentsTree)) {

                var data = this.parseDepartmentsFromAdapter(departmentsTree);
                this.create(data);
            }

        } catch (e) {
            alert(e.message);
        }
    }

    // on department node click
    this.onClick = function(event, data) {

        var targetType = $.ui.fancytree.getEventTargetType(event.originalEvent);
        this.clearFilter();

        try {

            // don't check click event on expander
            if (targetType != "expander") {

                this.selectedDepartment = data.node.data.object;

                if (targetType == "icon" || targetType == "title") {

                    // display typologies tree
                    typologiesFancyTree.build();
                }
            }

        } catch (e) {

            this.selectedDepartment = null;
            alert("Error : " + e.message);
        }
    }

    // on render : add a button for root departments
    this.onRender = function(event, data) {

        try {

            var department = data.node.data.object;
            if (department != null && department.parentId == 0) {

                if (!$(data.node.span).parent().find(".selectTreeViewsBtn").length) {

                    $(data.node.span).parent().append(this.typosTreesFilterBtn);
                    $(data.node.span).css("display", "inline");
                }
            }

        } catch (e) {
            alert("Error : " + e.message);
        }

    }

    // return a well-formed object structure from a department object and usable
    // for FancyTree
    this.parseObjectFromAdapter = function(department) {

        var nodeData = {};

        if (department.children.length > 0 || department.hasSub) {

            nodeData.folder = true;
            nodeData.children = this
                    .parseDepartmentsFromAdapter(department.children);

        } else {
            nodeData.folder = false;
            nodeData.children = [];
        }

        nodeData.title = department.name;
        nodeData.object = department;
        nodeData.expanded = this.autoExpand;

        return nodeData;
    }

    // parse a list of departments to fancytreeNodes
    this.parseDepartmentsFromAdapter = function(departments) {

        var fancytreeNodes = new Array();

        for (var i = 0; i < departments.length; i++) {

            fancytreeNodes.push(this.parseObjectFromAdapter(departments[i]));
        }

        return fancytreeNodes;
    }

    // load each departments trees
    this.loadDepartmentsTree = function() {

        var departmentsTrees = null;

        try {

            var self = this;

            $.ajax({
                url : "rest/archives/departments?format=tree",
                method : "GET",
                async : false,
                dataType : "json",
                contentType : "application/json; charset=utf-8",
                headers : {
                    'X_CSRF_TOKEN' : '${se.CSRFId}'
                },
                success : function(departments) {

                    departmentsTrees = new Array();

                    for (i = 0; i < departments.length; i++) {
                        departmentsTrees.push(departments[i]);
                    }
                },
                error : function(error) {
                    alert(error);
                }
            });

        } catch (e) {
            throw e;
        }

        return departmentsTrees;
    }

    $(document).on("click", ".selectTreeViewsBtn", function() {

        referentialsFancyTree.build();
        $(this).addClass("selected");
    });
}

// //////////////////////////////////////////////////////TYPO-ATTRIBUTES
// FANCYTREE - EXTENDS FANCYTREE
// ////////////////////////////////////////////////////////////////

function TypoAttributesFancyTree() {

    // 1 : ReferentialsFancyTree , 2 : TypologiesFancyTree , 3 :
    // TypologiesSearchFancyTree
    this.id;
    this.isLazy;
    this.isAutoCollapse;
    this.hasCheckbox = true;
    this.fancyTreeActive = null;

    // check if the tree active location element exists or not, and create it if
    // needed
    this.checkLocation = function() {

        var treeLocation = $("#typoAttrTrees").find(
                this.fancyTreeActive.location);

        if (treeLocation.length == 0) {

            var id = this.fancyTreeActive.location.replace("#", "");

            $("#typoAttrTrees").append("<div id=" + id + ">");
        }

    }

    // function used as a fancytree managing system, for typologiesTrees
    this.setFancyTreeActive = function(fancyTree) {

        this.fancyTreeActive = fancyTree;
        this.checkLocation();

        $(".selectTreeViewsBtn").removeClass("selected");

        // 1 : ReferentialsFancyTree
        if (fancyTree.id == 1) {

            if (typologiesSearchFancyTree != null) {

                typologiesSearchFancyTree.clear();
                typologiesSearchFancyTree.destroy();
            }

            if (typologiesFancyTree != null) {
                typologiesFancyTree.destroy();
            }
        } else {

            // 2 : TypologiesFancyTree
            if (fancyTree.id == 2) {

                if (referentialsFancyTree != null) {
                    referentialsFancyTree.destroy();
                }

                if (typologiesSearchFancyTree != null) {
                    typologiesSearchFancyTree.destroy();
                }

            } else {

                // 3 : TypologiesSearchFancyTree
                if (fancyTree.id == 3) {

                    typologiesSearchFancyTree.destroy();
                    departmentsFancyTree.clearFilter();

                    if (referentialsFancyTree != null) {
                        referentialsFancyTree.destroy();
                    }

                    if (typologiesFancyTree != null) {
                        typologiesFancyTree.save();
                        typologiesFancyTree.destroy();
                    }

                }
            }
        }
    }

    // parse a list of typoNodes to fancytreeNodes
    this.parseTypoNodesFromAdapter = function(typoNodes) {

        var fancytreeNodes = new Array();

        // to resolve recursive context issues, declare i as a variable
        for (var i = 0; i < typoNodes.length; i++) {

            var nodeData = this.parseObjectFromAdapter(typoNodes[i]);
            fancytreeNodes.push(nodeData);
        }

        return fancytreeNodes;
    }

    // methods to override
    this.parseObjectFromAdapter = function(typoNode) {
    }
}

// ////////////////////////////////////////////////////////////////////////////////////REFERENTIALS
// FANCYTREE - EXTENDS TYPOATTRIBUTES FANCYTREE
// ////////////////////////////////////////////////////////////////
function ReferentialsFancyTree() {

    this.id = 1;
    this.location = "#ReferentialsTree";
    this.title = "${tr.selectTreeViewsToDisplay}";

    // on node select, link or unlink department/typo attribute
    this.onSelect = function(event, data) {

        try {

            var department = departmentsFancyTree.selectedDepartment;
            var referential = data.node.data.typoNode;

            if (isDefined(department) && isDefined(referential)
                    && isDefined(data.node.selected)) {

                var type;

                if (data.node.selected) {
                    type = "POST";
                } else {
                    type = "DELETE";
                }

                $.ajax({
                    url : "rest/archives/departments/" + department.id
                            + "/typoAttributes/" + referential.id,
                    method : type,
                    dataType : 'text',
                    contentType : "application/json; charset=utf-8",
                    headers : {
                        'X_CSRF_TOKEN' : '${se.CSRFId}'
                    },
                    error : function(error) {
                        alert(error.responseText);
                    }
                });
            }

        } catch (e) {

            alert(e.message);

        }
    }

    // build first level referentials tree
    this.build = function() {

        try {

            var referentials = this.loadReferentials();

            if (isDefined(referentials) && referentials.length > 0) {

                this.setFancyTreeActive(this);
                var data = this.parseReferentialsFromAdapter(referentials);

                if (isDefined(this.getTree())) {

                    this.reload(data);

                } else {

                    this.create(data);
                }

                $("#typoAttrTitle").text(this.title);
            }

        } catch (e) {
            alert(e.message);
        }
    }

    // load all referentials (first level)
    this.loadReferentials = function() {

        var referentials = new Array();

        try {

            $.ajax({
                url : "rest/archives/typostree?departmentid="
                        + departmentsFancyTree.selectedDepartment.id
                        + "&linked=false",
                method : "GET",
                contentType : "application/json; charset=utf-8",
                async : false,
                headers : {
                    'X_CSRF_TOKEN' : '${se.CSRFId}'
                },
                success : function(typoNodes) {

                    for (i = 0; i < typoNodes.length; i++) {
                        referentials.push(typoNodes[i]);
                    }

                },
                error : function(error) {
                    alert(error);
                }
            });

        } catch (e) {
            referentials = null;
            throw e;
        }

        return referentials;
    }

    // parse referentials to fancytreeNodes
    this.parseReferentialsFromAdapter = function(referentials) {

        var fancytreeNodes = new Array();

        for (i = 0; i < referentials.length; i++) {

            var node = this.parseObjectFromAdapter(referentials[i]);
            fancytreeNodes.push(node);
        }

        return fancytreeNodes;
    }

    this.parseObjectFromAdapter = function(typoNode) {

        var nodeData = {};
        nodeData.id = typoNode.id;
        nodeData.title = typoNode.value + " (" + typoNode.typosLinkedCount
                + ")";
        nodeData.typoNode = typoNode;
        nodeData.lazy = this.isLazy;

        if (typoNode.parent) {
            nodeData.folder = true;
            nodeData.children = null;

        } else {
            nodeData.folder = false;
            nodeData.children = [];
        }

        if (typoNode.selectMode == "UNCHECKED") {
            nodeData.selected = false;
        } else {

            if (typoNode.selectMode == "CHECKED") {
                nodeData.selected = true;
            }
        }
        return nodeData;
    }
}

// ////////////////////////////////////////////////////////////////////////////////////TYPOLOGIES
// FANCYTREE - EXTENDS TYPOATTRIBUTES FANCYTREE
// ////////////////////////////////////////////////////////////////
function TypologiesFancyTree() {

    this.id = 2;

    this.title = "${tr.inputRightsForDepartment}";
    this.location = "#TypologiesTree";
    this.hasCheckbox = true;
    this.isLazy = true;
    this.isAutoCollapse = false;
    this.autoExpand = false;
    this.selectMode = 3;

    this.treeData = null;

    // save the current tree state
    this.save = function() {

        var root = this.getRoot();

        if (root != null) {

            this.treeData = root.children;
        }
    }

    // restore the last saved tree state
    this.restore = function() {

        try {

            if (this.treeData != null) {

                this.reload(this.treeData);
                this.setTreeTitle();

                this.treeData = null;
            }

        } catch (e) {

            throw (e);

        }
    }

    this.setTreeTitle = function() {

        var title = this.title + " "
                + departmentsFancyTree.selectedDepartment.name;

        var titleContainer = $("#typoAttrTreesSection").find(".treeTitle");
        titleContainer.empty().append(
                $("<span>" + this.title + " </span>").append(
                        "<span class='bold'>"
                                + departmentsFancyTree.selectedDepartment.name
                                + "</span>"));
    }

    // link or unlink a department and typologies, from typoNode select state
    this.onSelect = function(event, data) {

        try {

            var department = departmentsFancyTree.selectedDepartment;
            var typoNode = data.node.data.typoNode;

            if (isDefined(department) && isDefined(typoNode)
                    && isDefined(typoNode.links.CHILDREN)
                    && typoNode.links.CHILDREN != "") {

                var type;
                if (data.node.selected) {

                    type = "POST";
                } else {

                    type = "DELETE";
                }

                var url = "rest/archives/typosrightstree";

                var departmentTypoNodeContainer = {};
                departmentTypoNodeContainer.node = typoNode;
                departmentTypoNodeContainer.department = department;

                $.ajax({
                    url : url,
                    method : type,
                    data : JSON.stringify(departmentTypoNodeContainer),
                    dataType : 'text',
                    contentType : "application/json; charset=utf-8",
                    headers : {
                        'X_CSRF_TOKEN' : '${se.CSRFId}'
                    },
                    error : function(error) {
                        alert(error.responseText);
                    }
                });
            }

        } catch (e) {

            alert(e.message);
        }
    }

    // load next typoNodes by children path
    this.onLazyLoad = function(event, data) {

        var lastTypoAttr = data.node.data.typoNode;
        var loadedTypoAttributes = this
                .loadChildNodes(lastTypoAttr.links.CHILDREN);
        data.result = this.parseTypoNodesFromAdapter(loadedTypoAttributes);

    }

    this.onRender = function(event, data) {

        // manage partial select statement
        if (data.node.data.typoNode.selectMode == "PARTIAL") {
            $(data.node.span).addClass("fancytree-partsel");
        }
    }

    // build typologies tree. Load the first level nodes
    this.build = function() {

        try {

            var firstLevelNodes = this.loadChildNodes(null);

            if (isDefined(firstLevelNodes) && firstLevelNodes.length > 0) {

                this.setFancyTreeActive(this);
                var data = this.parseTypoNodesFromAdapter(firstLevelNodes);

                if (isDefined(this.getTree())) {

                    this.reload(data);

                } else {

                    this.create(data);
                }

                this.setTreeTitle();

                $("#typoAttrTitle").text("${tr.Typologies}");

                typologiesSearchFancyTree.init();

            }

        } catch (e) {
            alert(e.message);
        }

    }

    this.loadChildNodes = function(parentNodesPath) {

        var typoAttributes = null;
        try {

            if (departmentsFancyTree.selectedDepartment != null) {

                var url = "rest/archives/typosrightstree/";

                var childNodesPath = parentNodesPath;
                var linked = false;

                if (!isDefined(parentNodesPath)) {
                    childNodesPath = "";
                    linked = true;
                }

                url += childNodesPath + "?linked=" + linked + "&departmentid="
                        + departmentsFancyTree.selectedDepartment.id;
                $.ajax({
                    url : url,
                    method : "GET",
                    dataType : 'json',
                    contentType : "application/json; charset=utf-8",
                    async : false,
                    headers : {
                        'X_CSRF_TOKEN' : '${se.CSRFId}'
                    },
                    success : function(typoNodes) {

                        typoAttributes = new Array();

                        for (i = 0; i < typoNodes.length; i++) {
                            typoAttributes.push(typoNodes[i]);
                        }

                    },
                    error : function(error) {
                        alert(error.responseText);
                    }
                });
            }

        } catch (e) {
            throw e;
        }

        return typoAttributes;
    }

    this.parseObjectFromAdapter = function(typoNode) {

        var nodeData = {};
        nodeData.id = typoNode.id;
        nodeData.title = typoNode.value + " (" + typoNode.typosLinkedCount
                + ")";
        nodeData.typoNode = typoNode;
        nodeData.lazy = this.isLazy;
        nodeData.focusOnSelect = false;

        if (typoNode.parent) {
            nodeData.folder = true;
            nodeData.children = null;
        } else {
            nodeData.folder = false;
            nodeData.children = [];
        }

        if (typoNode.selectMode == "UNCHECKED") {
            nodeData.selected = false;
        } else {

            if (typoNode.selectMode == "CHECKED") {
                nodeData.selected = true;
            }
        }
        return nodeData;
    }
}

// ////////////////////////////////////////////////////////////////////////////////////TYPOLOGIES
// SEARCH FANCYTREE - EXTENDS TYPOATTRIBUTES FANCYTREE
// ////////////////////////////////////////////////////////////////
function TypologiesSearchFancyTree() {

    this.id = 3;
    this.userText = null;
    this.selectedTypology;
    this.inputLocation = "#searchInput";
    this.outputLocation = "#searchResult";
    this.location = "#TypologiesSearchTree";
    this.hasCheckbox = false;
    this.isLazy = false;
    this.isAutoCollapse = false;
    this.autoExpand = true;
    this.selectMode = 3;

    this.minAutoCompleteLength = 2;

    // filter tree nodes on text
    this.filterOn = function(text) {

        this.getTree().filterNodes(function(node) {

            var contains = node.title == text;

            if (!contains) {
                contains = text.indexOf(node.title) > -1;
            }

            return contains;
        });
    }

    this.init = function() {

        $("#searchTypologiesToolbar").css('visibility', 'visible');
        this.resetSearch();
    }

    // reset search inputs data
    this.resetSearch = function() {

        $(this.inputLocation).val("");
        $(this.outputLocation).empty();
        this.userText = null;

    }

    // clear and hide search input
    this.clear = function() {

        this.resetSearch();
        $("#searchTypologiesToolbar").css('visibility', 'hidden');
    }

    // display linked departments for a given typology
    this.onClick = function(event, data) {

        var typology = data.node.data.typoNode.typology;

        if (typology != null) {

            departmentsFancyTree.clearFilter();
            var departments = typology.departments;

            if (departments.length > 0) {

                departmentsFancyTree.filterOn(departments);

            }
        }
    }

    // when user clicks on a typology label, build typologies trees
    this.build = function(typology) {

        try {

            this.selectedTypology = typology;
            var data = this.loadTypoTreesFromTypology(typology);

            this.setFancyTreeActive(this);

            if (isDefined(data) && data.length > 0) {

                if (isDefined(this.getTree())) {
                    this.reload(data);
                } else {
                    this.create(data);
                }

                this.filterOn(typology.label);
            } else {

                // handle no data case
                alert("no data")
            }

            $(this.outputLocation).empty();
            $(this.inputLocation).val(this.selectedTypology.label);
        } catch (e) {

            alert(e.message);
        }
    }

    // display a list of typologies from a search
    this.displayTypologiesResults = function(typologies) {

        var listElement;

        if (isDefined(typologies) && typologies.length > 0) {

            var liNode;
            var typoLabel;
            var regEx = new RegExp("(" + this.userText + ")", "gi");

            for (i = 0; i < typologies.length; i++) {

                typoLabel = typologies[i].label;
                typoLabel = typoLabel.replace(regEx, "<strong>$1</strong>");

                listElement = $("<li class='searchResultElement hoverable' id='"
                        + typologies[i].id + "'>" + typoLabel + "</li>");
                listElement.data("typology", typologies[i]);

                $(this.outputLocation).append(listElement);
            }
        } else {

            listElement = $("<li>${tr.noResultsAvailable}</li>");
            $(this.outputLocation).append(listElement);
        }
    }

    // when user is typing typology label into search input, find all typologies that precisely match data
    this.search = function() {

        try {

            $(this.outputLocation).empty();
            this.userText = $(this.inputLocation).val().trim();

            if (this.userText != ""
                    && (this.userText.length >= this.minAutoCompleteLength)) {

                var self = this;

                $.ajax({
                    url : encodeURI("rest/archives/typologies?label="
                            + self.userText),
                    method : "GET",
                    async : false,
                    dataType : "json",
                    contentType : "application/json; charset=utf-8",
                    headers : {
                        'X_CSRF_TOKEN' : '${se.CSRFId}'
                    },
                    success : function(typologies) {

                        self.displayTypologiesResults(typologies);
                    },
                    error : function(error) {
                        alert(error);
                    }
                });
            } else {

                if (this.userText == "") {

                    // restore the last typologies state
                    typologiesFancyTree.restore();
                    this.setFancyTreeActive(typologiesFancyTree);

                    // clear filters
                    departmentsFancyTree.clearFilter();

                }

            }

        } catch (e) {

            alert(e.message);
        }

    }

    // load all typologies trees from a selected typology
    this.loadTypoTreesFromTypology = function(typology) {

        var loadedTypoTrees = null;

        try {

            if (isDefined(typology)) {

                var self = this;
                var department = departmentsFancyTree.selectedDepartment;

                $
                        .ajax({
                            url : encodeURI("rest/archives/typosrightstree/search?typologyLabel="
                                    + typology.label
                                    + "&departmentid="
                                    + department.id),
                            method : "GET",
                            async : false,
                            dataType : "json",
                            contentType : "application/json; charset=utf-8",
                            headers : {
                                'X_CSRF_TOKEN' : '${se.CSRFId}'
                            },
                            success : function(typoNodes) {

                                loadedTypoTrees = self
                                        .parseTypoNodesFromAdapter(typoNodes);
                            },
                            error : function(error) {
                                alert(error);
                            }
                        });
            }

        } catch (e) {
            throw e;
        }

        return loadedTypoTrees;
    }

    // parse a typoNode to a fancytreeNode
    this.parseObjectFromAdapter = function(typoNode) {

        var nodeData = {};
        nodeData.id = typoNode.id;
        nodeData.title = typoNode.value;
        nodeData.typoNode = typoNode;
        nodeData.lazy = this.isLazy;

        if (typoNode.parent) {

            nodeData.folder = true;

            if (typoNode.childrenNodes.length > 0 && !this.isLazy) {

                nodeData.children = this
                        .parseTypoNodesFromAdapter(typoNode.childrenNodes);
                nodeData.expanded = this.autoExpand;
            } else {
                nodeData.children = null;
            }

        } else {
            nodeData.folder = false;
            nodeData.children = [];
        }

        if (this.hasCheckbox) {

            if (typoNode.selectMode == "UNCHECKED") {
                nodeData.selected = false;
            } else {

                if (typoNode.selectMode == "CHECKED") {
                    nodeData.selected = true;
                }
            }
        }

        return nodeData;
    }

    // events
    $(document).on("keyup", "#searchInput", function(event) {

        typologiesSearchFancyTree.search();
    });

    $(document).on("click", ".searchResultElement", function() {

        var typology = $(this).data("typology");
        typologiesSearchFancyTree.build(typology);
    });
}

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

$(document).ready(function() {

    // set inheritance features
    extend(DepartmentsFancyTree, FancyTree);
    extend(TypoAttributesFancyTree, FancyTree);
    extend(ReferentialsFancyTree, TypoAttributesFancyTree);
    extend(TypologiesFancyTree, TypoAttributesFancyTree);
    extend(TypologiesSearchFancyTree, TypoAttributesFancyTree);

    genericFancyTree = new FancyTree();

    departmentsFancyTree = new DepartmentsFancyTree();
    typoAttributesFancyTree = new TypoAttributesFancyTree();

    referentialsFancyTree = new ReferentialsFancyTree();
    typologiesFancyTree = new TypologiesFancyTree();
    typologiesSearchFancyTree = new TypologiesSearchFancyTree();

    // start to build departments tree
    departmentsFancyTree.build();

});
