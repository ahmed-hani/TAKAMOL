if (!es) {
	var es = {};
}

es.TreePanel = Ext.extend(Ext.tree.TreePanel, {
    enableEdit: true,
    expandAfterLoad: true,
    allowEdit: false,
    newNodeText: "New Node",
    allowRemoveParent: true,
    atts: [],
    
    initComponent: function(){
        es.TreePanel.superclass.initComponent.call(this);
        if (this.allowEdit) {
            this.editor = new Ext.tree.TreeEditor(this, {
                cancelOnEsc: true,
                hideEl: true,
                ignoreNoChange: true,
                revertInvalid: true,
                shadow: 'sides',
                selectOnFocus: true,
                swallowKeys: false
            });
            
            this.curKeyMap = new Ext.KeyMap(this.getEl(), [{
                key: 45, // Insert Key
                scope: this,
                fn: this._insertNode
            }, {
                key: 46, // Delete Key
                scope: this,
                fn: this._deleteNode
            } ]);
            
        }
    },
    
    setAtts: function(atts) {
        this.atts = atts;
    },
    
    toJSON: function() {
        return (this.nodeToJSON(this.root));
    },
    
    nodeToJSON: function(node) {
        var a = [];
        a.push('{"text": "' + node.text + '"');
        for (var i = 0; i < this.atts.length; i++) {
            if (node.attributes[this.atts[i]]) {
                a.push(', "' + this.atts[i] + '": "' + node.attributes[this.atts[i]] + '"');
            }
        }
        if (node.childNodes && node.childNodes.length > 0) {
            a.push(', "children": [');
            var cn = this.childrenToJSON(node.childNodes);
            a.push(cn);
            a.push(']');
        }
        a.push('}');
        return a.join(''); 
    },
    
    childrenToJSON: function(nodes) {
        var a = [];
        for (var i = 0; i < nodes.length; i++) {
            var nj = this.nodeToJSON(nodes[i]);
            a.push(nj);
        }
        return a.join(',');
    },
    
    fromJSON: function(json){
        var obj = Ext.decode(json);
        this.root.setText(obj.text);
        var origAnimate = this.animate;
        this.animate = false;
        this._loadChildren(this.root, obj);
        if (this.expandAfterLoad) {
            this.expandAll();
        }
        this.animate = origAnimate;
    },
    
    loadPaths: function(str, title) {
        var sm = this.getSelectionModel();
        
        var paths = str.replace(/\r/g, "").split("\n");
        this.root.setText(title);
        
        while (this.root.childNodes.length > 0) {
            this.root.lastChild.remove();
        }
        
        for (var i = 0; i < paths.length; i++) {
            var path = paths[i];
            if (path.strip() == "") continue;
            var nodes = path.split("/");
            var n = nodes.pop();
            var id = nodes.join("/");
            if (nodes.length > 1) {
                var partId = "";
                var last = this.root;
                for (var j = 0; j < nodes.length; j++) {
                    var oneNode = nodes[j];
                    if (oneNode == "") continue;
                    partId += "/" + oneNode;
                    if (!this.getNodeById(partId)) {
                        var nn = new Ext.tree.TreeNode({id: partId, text: oneNode});
                        last.appendChild(nn);
                        last = nn;
                    } else {
                        last = this.getNodeById(partId);
                    }
                }
            }
            var fn =  this.getNodeById(id) || this.root;
            var nn = new Ext.tree.TreeNode({id: path, text: n});
            fn.appendChild(nn);
        }
        if (this.expandAfterLoad) {
            this.expandAll();
        }
    },
    
    clear: function() {
        while (this.root.childNodes.length > 0) {
            this.root.lastChild.remove();
        }
    },
    
    _loadChildren: function(node, obj){
        if (obj.children && node.childNodes.length < 1) {
            var cs = obj.children;
            for (var i = 0, len = cs.length; i < len; i++) {
                var csi = cs[i];
                var nn = new Ext.tree.TreeNode({
                    text: csi.text
                });
                
                for (var j = 0; j < this.atts.length; j++) {
                    if (csi[this.atts[j]]) {
                        nn.attributes[this.atts[j]] = csi[this.atts[j]];
                    }
                }
                var cn = node.appendChild(nn);
                if (obj.children) {
                    this._loadChildren(nn, cs[i]);
                }
            }
        }
    },
    
    _insertNode: function(key, event) {
        var sm = this.getSelectionModel();
		var node = sm.getSelectedNode();
        var nn = new Ext.tree.TreeNode({text: this.newNodeText});
        node.expand();
        node.appendChild(nn);
        this.editor.triggerEdit(nn);
    },
    
    _deleteNode: function(key, event) {
        var sm = this.getSelectionModel();
		var node = sm.getSelectedNode();
        if (node.childNodes && node.childNodes.length > 0 && !this.allowRemoveParent) return;
        node.parentNode.removeChild(node);
    }

})

es.MultiSelectionModel = Ext.extend(Ext.tree.MultiSelectionModel, {
    onNodeClick: function(node, e){
        if (node.isSelected()) {
            this.unselect(node);
        } else {
            this.select(node, e, e.ctrlKey);
        }  
    }
})

