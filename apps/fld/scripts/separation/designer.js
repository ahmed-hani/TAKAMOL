Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
var _ISMULTI=false;
var _LEFT_FLD_ID;
var _RIGHT_FLD_ID;
var Tree = Ext.tree;
//node TYPES
var TYPE_PLI=1;
var TYPE_DOC=2;
var TYPE_FILE=3;



var l_tree, l_root,l_pDocs,l_pMetadata,l_docsSTORE,l_dataView,l_panel;
var r_tree, r_root,r_pDocs,r_pMetadata,r_docsSTORE,r_dataView,r_panel;

var lopen="",ldelete="",lnew="",mode,merge;
var ropen="",rdelete="",rnew="";

Ext.onReady(function(){
	Ext.QuickTips.init();
	var frm=document.forms.send;
	if(frm.isMulti.value=="true"){
		_ISMULTI=true;
	}	
	_LEFT_FLD_ID=frm.folderIdLeft.value;
	_RIGHT_FLD_ID=frm.folderIdRight.value;
	  
	
	////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////left part design//////////////////////////////////////////
	////////////////////////////////////////////////////////////////////////////////////////
	
	if(hasRightPliUPDATE  == "yes"){
	lopen = new Ext.Toolbar.Button({ 
							id:'l_btn_open',
							text:tr["Open"],
							iconCls:'icon_open',					        
					        tooltip: {text:tr["Open"], autoHide:true}, 
					       	handler: onButtonClick			           
					    });
	}				    
	if(hasRightPliDELETE == "yes" ){
	ldelete = new Ext.Toolbar.Button({ 
							id:'l_btn_delete',
							text:tr["Delete"],
							disabled:true,
							iconCls:'icon_delete',					        
					        tooltip: {text:tr["Delete"], autoHide:true}, 
					       	handler: onButtonClick			           
					    });
	}				    
	if( hasRightPliADD == "yes"){
	lnew = new Ext.Toolbar.Button({ 
							id:'l_btn_new',
							text:tr["New"],
							iconCls:'icon_new',					        
					        tooltip: {text:tr["New"], autoHide:true}, 
					       	handler: onButtonClick			           
					    });
	}
	
	lduplicate = new Ext.Toolbar.Button({ 
                            id:'l_btn_dup',
                            text:tr["Duplicate"],
                            disabled:true,
                            iconCls:'icon_duplicate',                         
                            tooltip: {text:tr["Duplicate"], autoHide:true}, 
                            handler: onButtonClick                     
                        });
	mode = new Ext.Toolbar.Button({ 
							id:'btn_mode',
							text:tr["MultiEditMode"],
							enableToggle:true,
							pressed:_ISMULTI,
							iconCls:'icon_mode',					        
					        tooltip: {text:tr["MultiEditModeTip"], autoHide:true}, 
					       	handler: onButtonClick			           
					    });
			
	merge = new Ext.Toolbar.Button({ 
							id:'btn_merge',
							text:t("Merge"),							
							disabled:!_ISMULTI,
							iconCls:'icon_merge',					        
					        tooltip: {text:t("Merge"), autoHide:true}, 
					       	handler: onButtonClick			           
					    });

	//define toolbar
	l_toolbar=new Ext.Toolbar({ 
                id:'tbr',
                region:'north',
                height : 25,
                items:[lopen,ldelete,lnew,lduplicate,{	xtype: 'tbfill'},mode,merge,"-", __OTHERS ]
    });
   
    //end toolbar
	
	l_tree=new Ext.ux.MultiSelectTreePanel({
			 	region:'north',
				id:'l_tree_id',
				iconCls:"icon_tree",
				title:tr["TreeView"],							
				header :true,
				split:true,
				height: 350,           
				bodyBorder :false,				
				autoScroll:true,
				animate:true,				
				enableDD:true,
				containerScroll: true,				
				root: new Tree.TreeNode({
                            text: tr["Pli"], 
                            draggable: false, 
                            id: "l_top",
							expanded:true,							
							type:'root',
							iconCls:'icon_pli',
                           	listeners: {
									click: onDocumentClick
									
									}
                }),
              	listeners: {  beforenodedrop  : onDragDrop,nodedrop:afterNodeDrop,contextmenu:onTreeContextMenu} 
	});
	
	
	 l_pMetadata= new Ext.Panel({ // panel to contain tabs
				id:'l_sidebar_metadata',
				            		
               	title:tr["Metadata"],
                region: 'center',               
                bodyBorder :false,              
				autoScroll: false,
				
				html: '<div class="info-div"><font style="padding-left:20px">'+tr["ClickADocument"]+'!</font></div>'
	});
	
	var l_sidebar= new Ext.Panel({ // panel to contain tabs
				id:'l_sidebar_panel',
				layout:'border',				
                region:'center',    
                width:"70%",               	
                items:[l_tree,l_pMetadata]
	});
	
	

	

 l_docsSTORE = getDocumentsStoreDefinition();



	l_dataView= new Ext.DataView({
			        store: l_docsSTORE,
			        id:"l_dataView",
			        tpl: tpl,			       
			        multiSelect: true,
			        overClass:'x-view-over',
			        itemSelector:'div.thumb-wrap',
			        prepareData:prepareThumbailData,
			        plugins: [
                		new Ext.DataView.DragSelector()
                		],    
			       	listeners: {
			       	 	click :onThumbnailClick,
			       	 	dblclick:onThumbnailDoubleClick,
			       	 	contextmenu: onThumbnailRightClick
			       	 }, 
			        emptyText: '<div class="info-div"><font style="padding-left:20px">'+tr["NoFilesFound"]+'!</font></div>'
			    });	 
			
	l_pDocs = new Ext.Panel({ 
				id:'l_images-view',
				title:tr["DocumentList"],
				iconCls:"icon_doclist",
                region:'east',               
                width:"30%",             
            	autoScroll :true,            	
            	items:l_dataView,
            	tbar:getThumbnailToolbar("l")
            	
	});
	
	l_panel=new Ext.Panel({ 
				id:'l_panel_id',				
                region:'center',               
                width:"50%",             
            	layout:"border",            	
            	items:[l_toolbar,l_sidebar,l_pDocs]
            	
		});
	
	////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////right part design/////////////////////////////////////////
	////////////////////////////////////////////////////////////////////////////////////////
	if(_ISMULTI){
	
		if(hasRightPliUPDATE  == "yes"){
		ropen = new Ext.Toolbar.Button({ 
								id:'r_btn_open',
								text:tr["Open"],
								iconCls:'icon_open',					        
						        tooltip: {text:tr["Open"], autoHide:true}, 
						       	handler: onButtonClick			           
						    });
		}
		if(hasRightPliDELETE  == "yes"){
		rdelete = new Ext.Toolbar.Button({ 
								id:'r_btn_delete',
								text:tr["Delete"],
								disabled:true,
								iconCls:'icon_delete',					        
						        tooltip: {text:tr["Delete"], autoHide:true}, 
						       	handler: onButtonClick			           
						    });
		}
		if(hasRightPliADD  == "yes"){							
		rnew = new Ext.Toolbar.Button({ 
							id:'r_btn_new',
							text:tr["New"],
							iconCls:'icon_new',					        
					        tooltip: {text:tr["New"], autoHide:true}, 
					       	handler: onButtonClick			           
					    });
		}
		
		rduplicate = new Ext.Toolbar.Button({ 
                            id:'r_btn_dup',
                            text:tr["Duplicate"],
                            disabled:true,
                            iconCls:'icon_duplicate',                         
                            tooltip: {text:tr["Duplicate"], autoHide:true}, 
                            handler: onButtonClick                     
                        });
		//define toolbar
		r_toolbar=new Ext.Toolbar({ 
	                id:'tbr',
	                region:'north',
	                height : 25,
	                items:[ropen, rdelete, rnew, rduplicate]
	    });
	    
	    //end toolbar
	
		r_tree=new Ext.ux.MultiSelectTreePanel({
			 	region:'north',
				iconCls:"icon_tree",
				title:tr["TreeView"],							
				header :true,
				split:true,
				height: 350,           
				bodyBorder :false,				
				autoScroll:true,
				animate:true,				
				enableDD:true,
				containerScroll: true,				
				root: new Tree.TreeNode({
                            text: tr["Pli"], 
                            draggable: false, 
                            id: "r_top",
							expanded:true,							
							type:'root',
							iconCls:'icon_pli',
                           	listeners: {
									click: onDocumentClick
									
									}
                }),
               listeners: {  beforenodedrop : onDragDrop,nodedrop:afterNodeDrop,contextmenu:onTreeContextMenu}
	});
	
	
	 r_pMetadata= new Ext.Panel({ // panel to contain tabs
				id:'r_sidebar_metadata',
				            		
               	title:tr["Metadata"],
                region: 'center',               
                bodyBorder :false,              
				autoScroll: false,
				html:  '<div class="info-div"><font style="padding-left:20px">'+tr["ClickADocument"]+'!</font></div>'
	});
	
	var r_sidebar= new Ext.Panel({ // panel to contain tabs
				id:'r_sidebar_panel',
				layout:'border',				
                region:'center',    
                width:"70%",               	
                items:[r_tree,r_pMetadata]
	});
	

	

 	r_docsSTORE = getDocumentsStoreDefinition();



	r_dataView= new Ext.DataView({
			        store: r_docsSTORE,
			        id:"r_dataView",
			        tpl: tpl,			       
			        multiSelect: true,
			        overClass:'x-view-over',
			        itemSelector:'div.thumb-wrap',
			        prepareData: prepareThumbailData,
			        plugins: [
                		new Ext.DataView.DragSelector()
                		],
			       	listeners: {
				       	 click :onThumbnailClick,
				       	 dblclick:onThumbnailDoubleClick,
				       	 contextmenu: onThumbnailRightClick
			       	 }, 
			        emptyText: '<div class="info-div"><font style="padding-left:20px">'+tr["NoFilesFound"]+'!</font></div>'
			    });	 
			
	r_pDocs = new Ext.Panel({ 
				id:'r_images-view',
				title:tr["DocumentList"],
				iconCls:"icon_doclist",
                region:'east',               
                width:"30%",             
            	autoScroll :true,            	
            	items:r_dataView,
            	tbar:getThumbnailToolbar("r")
            	
	});
	
	r_panel=new Ext.Panel({ 
				id:'r_panel_id',				
                region:'east',               
                width:"50%",             
            	layout:"border",            	
            	items:[r_toolbar,r_sidebar,r_pDocs]
            	
		});
	}else{
		r_panel=new Ext.Panel({ 
				id:'r_panel_id',
				iconCls:'icon_docview',
				title:tr["Viewer"],				
                region:'east',               
                width:"50%",
            	html:  '<div class="info-div"><font style="padding-left:20px">'+tr["ClickAFILE"]+'!</font></div>'
            	
		});
	}
	////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////render all the design/////////////////////////////////////
	////////////////////////////////////////////////////////////////////////////////////////	
	viewport = new Ext.Viewport({layout:'border',items:[l_panel,r_panel]}); 
	l_tree.root.attributes.TYPE=TYPE_PLI;
	if(r_tree){
		r_tree.root.attributes.TYPE=TYPE_PLI;
	}
	if(_LEFT_FLD_ID&&_LEFT_FLD_ID!="" && _LEFT_FLD_ID.indexOf("${")==-1&&_LEFT_FLD_ID!="-1"){
		openPli(_LEFT_FLD_ID,"l");
		
	}
	if(_ISMULTI&&_RIGHT_FLD_ID&&_RIGHT_FLD_ID!="" && _RIGHT_FLD_ID.indexOf("${")==-1&&_RIGHT_FLD_ID!="-1"	){
		openPli(_RIGHT_FLD_ID,"r");
	}
    
  	    	

});



function getDocumentsStoreDefinition() {
	return new Ext.data.SimpleStore({autoLoad: false, fields: ['id','name', 'URI','docid','type',"fileid","PAGEURI","THUMB_URL","URL","RM","RAP","DM","DD","EXT","multi","shortName"],idIndex: 0});
}

Ext.override(Ext.tree.TreeNodeUI, {
	setIconCls : function(iconCls) {
		if(this.iconNode){
			Ext.fly(this.iconNode).replaceClass(this.node.attributes.iconCls, iconCls);
		}
		this.node.attributes.iconCls = iconCls;
	},
	setIcon : function(icon) {
		if(this.iconNode){
			this.iconNode.src = icon || this.emptyIcon;
			Ext.fly(this.iconNode)[icon ? 'addClass' : 'removeClass']('x-tree-node-inline-icon');
		}
		this.node.attributes.icon = icon;
	}
});

