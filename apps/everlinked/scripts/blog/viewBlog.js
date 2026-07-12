var categoryArray = new Array();
var SpaceId = '${fmroot.el.BlogPostImpls.@spaceId._text}';
var BlogId = '${fmroot.el.BlogPostImpls.BlogPostImpl.id._text}';
var comb;

Ext.onReady(function(){

	var tb = new Ext.Toolbar("toolbar");	
    tb.addButton({text: "${tr.NewComment}", icon: "apps/everlinked/images/add.gif", cls: "x-btn-text-icon",handler:addComment});
    tb.addButton({text: "${tr.Reset}", icon: "apps/everlinked/images/table_refresh.png", cls: "x-btn-text-icon",handler:function(){document.location=location}});
	
	if("${fmroot.el.BlogPostImpls.BlogPostImpl.nbComments._text}" == "0" && "${fromSearch}" != "true") {
		if("${fmroot.el.BlogPostImpls.@userCode._text}" == "${fmroot.el.BlogPostImpls.BlogPostImpl.authCode._text}" || "${fmroot.el.BlogPostImpls.@userRight._text}" == "1"){
			tb.addButton({text: "${tr.EditPost}", icon: "apps/everlinked/images/cog_edit.png", cls: "x-btn-text-icon",handler:editPost});
		}
	}

	<if fmroot.el.BlogPostImpls.BlogPostImpl.Documents>
		$('tr_attachements').style.display="";
		displayDocs()
	</if>
	
	var xmlBlog="<?xml version='1.0' encoding='ISO-8859-1'?>"
	xmlBlog +="<PostCommentImpls>"
	<list fmroot.el.BlogPostImpls.BlogPostImpl.PostCommentImpls.PostCommentImpl as comment>
		xmlBlog += "<PostCommentImpl>"
		xmlBlog += "<id>${comment.id._text}</id>"
		xmlBlog += "<blogPost>${comment.blogPost._text}</blogPost>"
		xmlBlog += "<creDate>${comment.creDate.@jsValue._text}</creDate>"
		xmlBlog += "<userCode>${comment.userCode._text}</userCode>"
		xmlBlog += "<nbCmntDocs>${comment.nbCmntDocs._text}</nbCmntDocs>"
		xmlBlog += "<content>${comment.content.@jsValue._text}</content>"
		xmlBlog += "</PostCommentImpl>"
	</list>
	xmlBlog +="</PostCommentImpls>"
	
	if (window.ActiveXObject)
	{
		var doc=new ActiveXObject("Microsoft.XMLDOM");
		doc.async="false";
		doc.loadXML(xmlBlog);
	}
	//load XML string code for Mozilla, Firefox, Opera, etc.
	else
	{
		var parser=new DOMParser();
		var doc=parser.parseFromString(xmlBlog,"text/xml");
	}
	xmlObject = doc.documentElement;
	
	var Field = Ext.data.Record.create([
		{name: 'id', type:'string'},
		{name: 'blogPost', type:'string'},
		{name: 'creDate', type: 'string'},
		{name: 'userCode', type:'string'},
		{name: 'nbCmntDocs', type:'string'},
		{name: 'content', type:'string'}
	]);
// try to fill the store from the freemarker
    // create the Data Store
    var store = new Ext.data.Store({
        // load using script tags for cross domain, if the data in on the same domain as
        // this page, an HttpProxy would be better
        proxy: new Ext.data.MemoryProxy(xmlObject),

        // create reader that reads the Topic records
		reader: new Ext.data.XmlReader({
               // records will have a "PostCommentImpl" tag
               record: 'PostCommentImpl'
           }, Field)
      
    });
    
    // pluggable renders
    function renderTopic(value, p, record){
		var newValue=ESdecode(value);
        return String.format(
                '<p>{0}</p>',
                newValue, record.data.id);
    }
    function renderLast(value, p, r){
		var newValue=ESdecode(value);
		var tmp = "";
		var tmp_blogId = r.data.blogPost;
		var tmp_comment =  r.data.id;
		if("${fmroot.el.BlogPostImpls.@userCode._text}" == r.data['userCode'] || "${fmroot.el.BlogPostImpls.@userRight._text}" == "1"){
			tmp = '<img title="${tr.Delete}" style="cursor:pointer"  onClick="deleteComment('+tmp_blogId+','+tmp_comment+')" src="apps/everlinked/images/delete.gif" />&nbsp;&nbsp;';
		}
		
        return String.format(tmp+'{0}<br/>by {1}', 
		newValue, r.data['userCode'], r.data.blogPost, r.data.id);
    }
   
	$('input_title').innerHTML=Ext.util.Format.htmlEncode(ESdecode('${fmroot.el.BlogPostImpls.BlogPostImpl.title.@jsValue._text}'));
	$('input_user').innerHTML='${fmroot.el.BlogPostImpls.BlogPostImpl.authCode._text}';
	$('input_creDate').innerHTML='${fmroot.el.BlogPostImpls.BlogPostImpl.creDate._text}';
	$('input_category').innerHTML=ESdecode('${fmroot.el.BlogPostImpls.BlogPostImpl.categoryName._text}');
	$('initial_post_panel').innerHTML = ESdecode('${fmroot.el.BlogPostImpls.BlogPostImpl[0].tagedContent.@jsValue._text}');
	
    // the column model has information about grid columns
    // dataIndex maps the column to the specific data field in
    // the data store
    var cm = new Ext.grid.ColumnModel([{
           id: 'last',
		   header: "${tr.Comment}",
           dataIndex: 'creDate',
           width: 300,
		   renderer: renderLast
        },{
			id: 'topic', // id assigned so we can apply custom css (e.g. .x-grid-col-topic b { color:#333 })
			header: "${tr.Description}",
			dataIndex: 'content',
           width: 600,
           renderer: renderTopic
        },{
			id: 'docs', // id assigned so we can apply custom css (e.g. .x-grid-col-topic b { color:#333 })
			header: "${tr.Documents}",
			dataIndex: 'nbCmntDocs',
           width: 78,
           align: 'center'
        }]);
if(Ext.isIE){
newwidht='100%';
}else{
newwidht='900px'
}
    var grid = new Ext.grid.GridPanel({
        el:'post-comments-grid',
         width:newwidht,
        //height:500,
		height:215,
        title:'${fmroot.el.BlogPostImpls.BlogPostImpl.nbComments._text} ${tr.Comments}',
        store: store,
        cm: cm,
        trackMouseOver:false,
        sm: new Ext.grid.RowSelectionModel({selectRow:Ext.emptyFn}),
        loadMask: true,
        viewConfig: {
            forceFit:true,
            enableRowBody:true,
            //showPreview:true,
            getRowClass : function(record, rowIndex, p, store){
				
				
                if(this.showPreview){
                    p.body = '<p>'+ESdecode(record.data.content)+'</p>';
                    return 'x-grid3-row-expanded';
                }
                return 'x-grid3-row-collapsed';
            }
        }
    });

    // render it
    grid.render();

    // trigger the data store load
    store.load({params:{start:0, limit:25}});
	
});

function addComment() {
	openNewWindow('${tr.NewComment}',"ShowPage?Template=apps/everlinked/templates/blog/newComment.htm&BlogId="+BlogId+"&SpaceId="+SpaceId+"&UseFM=yes",false,'icon_add',700,350);
}

function editPost() {
	openNewWindow("${tr.EditBlogPost}","ELUtilities?Service=Blog&action=editBlog&SpaceId="+SpaceId+"&BlogId="+BlogId+"&Template=apps/everlinked/templates/blog/editPost.htm&UseFM=yes",false,'icon_edit',780,350);
	
}
function deleteComment(blogId,CommentId) {
	var frm = document.forms.work;
	frm.action.value = "deleteComment";
	frm.SpaceId.value = SpaceId;
	frm.BlogId.value = blogId;
	frm.CommentId.value = CommentId;
	frm.CategoryId.value = '${fmroot.el.BlogPostImpls.BlogPostImpl[0].category._text}';
	frm.Template.value = "apps/everlinked/templates/blog/viewBlog.htm";
	frm.submit();
}

function displayDocs() {
	var docsTable = $('attachmentList')
	
	<list fmroot.el.BlogPostImpls.BlogPostImpl.Documents.DocumentImpl as docs>
		var fileName = '${docs.name._plaintext}'
		var docURI = '${docs.Document.Revisions.Revision[0].URI._text}'
		var dockey = '${docs.Document.Revisions.Revision[0].ID._text}'
		var fileExt = '${docs.Document.Revisions.Revision[0].File.Extension._text}'
		
		
		var cell = document.createElement("TD")
		var image = document.createElement("IMG")
		switch(fileExt.toLowerCase()) {
			
			case 'docx':
			case 'doc': image.src="apps/everlinked/images/docType_doc.gif";break;
			case 'pdf': image.src="apps/everlinked/images/docType_pdf.gif";break;
			case 'ppt': 
			case 'pptx': image.src="apps/everlinked/images/docType_ppt.gif";break;
			case 'xls': 
			case 'xlsx': image.src="apps/everlinked/images/docType_xls.gif";break;
			case 'txt': image.src="apps/everlinked/images/docType_txt.gif";break;
			case 'tif':
			case 'gif': 
			case 'jpg': image.src="apps/everlinked/images/docType_img.gif";break;
			
			default: image.src="apps/everlinked/images/docType_mime.gif";
		}
		cell.appendChild(image)
		cell.appendChild(document.createTextNode(fileName));
	
		
		var fextAttr = document.createAttribute("fExtension");
		fextAttr.nodeValue = fileExt
		cell.setAttributeNode(fextAttr); 
		image.fExtension=fileExt;
		var furiAttr = document.createAttribute("fUri");
		furiAttr.nodeValue = docURI
		cell.setAttributeNode(furiAttr); 
		image.fUri=docURI;
		var fkeyAttr = document.createAttribute("fKey");
		fkeyAttr.nodeValue = dockey
		cell.setAttributeNode(fkeyAttr); 
		image.fKey=dockey;
		addEvent(cell,"click",getUrlViewDoc);
		
		
		cell.style.cursor="pointer"
		cell.index = cell.cellIndex ;
	
		docsTable.getElementsByTagName('tr')[0].appendChild(cell)
		
	</list>
}
	
function addEvent(obj, evType, fn)
{
  if (obj.addEventListener)
  {
    obj.addEventListener(evType, fn, false);
	
    return true;
  }
  else if (obj.attachEvent)
  {
  var r = obj.attachEvent("on"+evType, fn);
    return r;
  }
  else
  {
    return false;
  }
}


function getUrlViewDoc(event) {
	if (event == undefined) {
		event = window.event;
	  }
	    var extension
	    var docURI ;
	  var docKey ;
	 
	if(event.srcElement) {
	extension = event.srcElement.getAttribute("fExtension");
	   docURI = event.srcElement.getAttribute("fUri");
	   docKey = event.srcElement.getAttribute("fKey");
	}
	else if(event.target) {
	   extension = event.target.getAttribute("fExtension");
	   docURI = event.target.getAttribute("fUri");
	   docKey = event.target.getAttribute("fKey");
	}
	 
	if(extension&&docURI&&docKey){
	
    var url = 'ShowPage?UseFM=yes&Template=apps/everlinked/templates/document/frmAis.htm&Location=' + docURI + '&Scale=FULLWIDTH';
    
    var page = "1";
    switch (extension.toLowerCase()) {
      case "svg" :
        url += '&Format=application/pdf';break;
   
     case "pdf" :
	  url += '&Format=application/pdf';break;
      case "TIF" :
    }
    url += "&Page="+ page;


    switch (extension.toLowerCase()) {
      case "mov" :
      case "avi" :
      case "wma" :
        url = "GetVideo?UniqueKeyValue="+ docKey;
      break;

      }

    openNewWindow("${tr.DocumentView}",url,false,'',800);  
    }
   
  }
 
