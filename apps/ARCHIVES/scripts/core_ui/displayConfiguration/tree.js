var myApp = angular.module("tree", [ "ngRoute" ]);

myApp.controller("Ctrl", function($scope, $timeout, $routeParams, $http) {
    var tableID = parseInt($routeParams.tableID);
    $scope.tableName = $routeParams.tableName;
    $scope.trSave = $routeParams.trSave;
    $scope.assets = [];
    $scope.selected = {
        name : "Nothing selected"
    };
    $scope.hierarchy = "1,11";
    $scope.configuration;
    $scope.hasSelectedConfiguration = false;
    $scope.serviceBaseArchive = "rest/archives";
    $scope.serviceBaseCore = "rest/core/manage/tables/"
            + tableID + "/dm/configs";

    $scope.assets = [ {
        label : "Root",
        parent : true
    } ];

    // load children node (lazy loading)
    $scope.loadChildren = function(node, event) {
        var parentNode = event.$parent.$parent.node;
        var parentConfiguration;
        var path = "";
        if (parentNode) {
            parentConfiguration = parentNode.configuration;
        }

        if (parentConfiguration) {
            var cc = parentConfiguration;
            while (cc != null) {
                path = cc.id + "/" + path;
                cc = cc.parent;
            }
        }
        // when expending node , create it if not exists
        $http.post($scope.serviceBaseCore + "/" + path, {
            fieldName : node.fieldName,
            fieldValue : node.id
        }).success(function(data, status) {
            node.configuration = data;
        }).error(function(data, status) {
            alert("Error: " + status);
        });

        var path = "";
        if (node.links) {
            path = node.links.CHILDREN;
        }

        var children = $http.get(
                $scope.serviceBaseArchive + '/typostree/' + path).success(
                function(data, status) {
                }).error(function(data, status) {
            alert("Error: " + status);
        });
        return children;

    }

    /**
     * Listen to the node selected event
     */
    $scope.$on("nodeSelected", function(event, node) {
        $scope.selected = node;
        $scope.$broadcast("selectNode", node);

        // get the current node parent
        var parentNode = event.targetScope.$parent.$parent.node;
        var parentConfiguration;
        var path = "";
        if (parentNode) {
            parentConfiguration = parentNode.configuration;
        }

        if ((parentConfiguration != undefined) && (parentConfiguration.id != undefined)) {
            var cc = parentConfiguration;
            while (cc != null) {
                path = cc.id + "/" + path;
                cc = cc.parent;
            }
        }

        // get the configuration associated with the current node
        $http.get($scope.serviceBaseCore + "/" + path, {
            params : {
                fieldName : node.fieldName,
                fieldValue : node.id,
                skeleton : true
            }
        }).success(function(data, status) {
            $scope.configuration = data;
            $scope.hasSelectedConfiguration = true;
            if (!data.id) {
                $scope.configuration.parent = parentConfiguration;
            }
        }).error(function(data, status) {
            alert("Error: " + status);
        });
    });

    $scope.getNewSkeleton = function(fieldName, fieldValue) {
        var configuration = {
            id : "0",
            dbName : "",
            tbName : "",
            fieldName : fieldName,
            fieldValue : fieldValue
        };

    }

    /**
     * Save or modify the current configuration
     */
    $scope.saveConfiguration = function() {
        if($scope.configuration){
            var value = $scope.configuration.id;
            if ((isNaN(value)) && (value != null) && (value != undefined) && (value !="")) {// update configuration
                $http.put($scope.serviceBaseCore + '/' + $scope.configuration.id,
                        $scope.configuration);
            } else {// create new configuration
                $http.post($scope.serviceBaseCore, $scope.configuration);
            }
        }
    }

    /**
     * check all displayed configuration field
     */
    $scope.checkAll = function() {
        if ($scope.selectedAll) {
            $scope.selectedAll = false;
        } else {
            $scope.selectedAll = true;
        }
        if ($scope.configuration != null) {
            angular.forEach($scope.configuration.displayedFields,
                    function(item) {
                        item.displayed = $scope.selectedAll;
                    });

        }

    };
});

myApp
        .directive(
                'uiTree',
                function() {
                    return {
                        template : '<ul class="uiTree"><ui-tree-node ng-repeat="node in tree"></ui-tree-node></ul>',
                        replace : true,
                        transclude : true,
                        restrict : 'E',
                        scope : {
                            tree : '=ngModel',
                            attrNodeId : "@",
                            loadFn : '=',
                            expandTo : '=',
                            selectedId : '='
                        },
                        controller : function($scope, $element, $attrs) {
                            $scope.loadFnName = $attrs.loadFn;
                            if ($scope.$parent.loadFn)
                                $scope.loadFn = $scope.$parent.loadFn;
                            if ($scope.expandTo && $scope.expandTo.length) {
                                $scope.expansionNodes = angular
                                        .copy($scope.expandTo);
                                var arrExpandTo = $scope.expansionNodes
                                        .split(",");
                                $scope.nextExpandTo = arrExpandTo.shift();
                                $scope.expansionNodes = arrExpandTo.join(",");
                            }
                        }
                    };
                })
        .directive(
                'uiTreeNode',
                [
                        '$compile',
                        '$timeout',
                        function($compile, $timeout) {
                            return {
                                restrict : 'E',
                                replace : true,
                                template : '<li>'
                                        + '<div class="node" data-node-id="{{ nodeId() }}">'
                                        + '<a class="icon" ng-click="toggleNode(nodeId())""></a>'
                                        + '<a ng-hide="selectedId" ng-href="#/assets/{{ nodeId() }}">{{ node.label }}</a>'
                                        + '<span ng-show="selectedId" ng-class="css()" ng-click="setSelected(node)">'
                                        + '{{ node.label }}</span>' + '</div>'
                                        + '</li>',
                                link : function(scope, elm, attrs) {
                                    scope.nodeId = function(node) {
                                        var localNode = node || scope.node;
                                        return localNode
                                    };
                                    scope.toggleNode = function(nodeId) {
                                        var isVisible = elm
                                                .children(".uiTree:visible").length > 0;
                                        var childrenTree = elm
                                                .children(".uiTree");
                                        if (isVisible) {
                                            scope
                                                    .$emit('nodeCollapsed',
                                                            nodeId);
                                        } else if (nodeId) {
                                            scope.$emit('nodeExpanded', nodeId);
                                        }
                                        if (!isVisible && scope.loadFn
                                                && childrenTree.length === 0) {
                                            var callback = function(resp) {
                                                scope.node.children = resp.data;
                                                scope.appendChildren();
                                                elm.find("a.icon i").show();
                                                elm.find("a.icon img").remove();
                                                scope.toggleNode(); // show it
                                            };
                                            var promiseOrNodes = scope.loadFn(
                                                    nodeId, scope, callback);
                                            if (promiseOrNodes
                                                    && promiseOrNodes.then) {
                                                promiseOrNodes
                                                        .then(
                                                                callback,
                                                                function(resp) {
                                                                    alert("Error: "
                                                                            + resp.status)
                                                                });
                                            } else {
                                                $timeout(function() {
                                                    callback(promiseOrNodes);
                                                }, 100);
                                            }
                                            elm.find("a.icon i").hide();
                                            var imgUrl = "apps/ARCHIVES/Templates/core_ui/displayConfiguration/img/ajax-loader.gif";
                                            elm
                                                    .find("a.icon")
                                                    .append(
                                                            '<img src="'
                                                                    + imgUrl
                                                                    + '" width="50" height="50">');

                                        } else {
                                            childrenTree.toggle(!isVisible);
                                            elm.find("a.icon i").toggleClass(
                                                    "icon-chevron-right");
                                            elm.find("a.icon i").toggleClass(
                                                    "icon-chevron-down");
                                        }
                                    };
                                    scope.getConfigParent = function() {

                                    }

                                    scope.appendChildren = function() {
                                        // Add children by $compiling and doing
                                        // a new ui-tree directive
                                        // We need the load-fn attribute in
                                        // there if it has been provided
                                        var childrenHtml = '<ui-tree ng-model="node.children" attr-node-id="'
                                                + scope.attrNodeId + '"';
                                        if (scope.loadFn)
                                            childrenHtml += ' load-fn="'
                                                    + scope.loadFnName + '"';

                                        // pass along all the variables
                                        if (scope.expansionNodes)
                                            childrenHtml += ' expand-to="expansionNodes"';

                                        if (scope.selectedId)
                                            childrenHtml += ' selected-id="selectedId"';

                                        childrenHtml += ' style="display: none"></ui-tree>';
                                        return elm
                                                .append($compile(childrenHtml)(
                                                        scope));
                                    };

                                    scope.css = function() {
                                        return {
                                            nodeLabel : true,
                                            selected : scope.selectedId
                                                    && scope.nodeId() === scope.selectedId
                                        };
                                    };
                                    scope.setSelected = function(node) {
                                        scope.$emit("nodeSelected", node);
                                    };
                                    scope.$on("selectNode", function(event,
                                            node) {
                                        scope.selectedId = scope.nodeId(node);
                                    });

                                    if (scope.node.parent) {
                                        elm
                                                .find("a.icon")
                                                .append(
                                                        '<i class="icon-chevron-right"></i>');
                                    }
                                }
                            };
                        } ]);

myApp.directive('ngConfirmClick', [ 
                                   function(){
                                       return {
                                         priority: -1,
                                         restrict: 'A',
                                         link: function(scope, element, attrs){
                                           element.bind('click', function(e){
                                             var message = attrs.ngConfirmClick;
                                             if(message && !confirm(message)){
                                               e.stopImmediatePropagation();
                                               e.preventDefault();
                                               
                                             }
                                           });
                                         }
                                       }
                                     }
    ]);

myApp
        .config([
                '$routeProvider',
                '$locationProvider',
                function($routeProvider, $locationProvider) {
                    $routeProvider
                            .when(
                                    "/typostreeconfiguration/:tableID/:tableName/:trSave/:data",
                                    {
                                        templateUrl : "ShowPage?UseFM=yes&Template=apps/ARCHIVES/Templates/core_ui/displayConfiguration/partials/typostreeconfiguration.html",
                                        controller : "Ctrl"
                                    }).otherwise({
                                redirectTo : "/"
                            });
                } ]);