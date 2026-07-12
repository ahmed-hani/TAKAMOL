function DocSet(id) {
  this.id = 'DocSet.' + id;
  this.dbName = null;
  this.tableName = null;
  this.dbTable = null;
  this.code =null;
  this.currentDoc = null;
  this.selectedCount = 0;
  this.count=-1;
  
  var obj = document.getElementById(this.id)
  if (obj) {
    this.currentDoc = null;
    this.dbName = obj.getAttribute('csDBName');
    this.dbTable = obj.getAttribute('csDBTable');
    this.tableName = obj.getAttribute('csTableName');
    this.code = obj.getAttribute('csCode');
    var count = obj.getAttribute('csCount');
    this.count = parseInt(count);
    this.obj=obj;
  }
  
  DocSet.prototype.init = function() {
    try {
      DocSet_init(this);
    }
    catch(e) {}
    try {
        DocSet_doAfterInit(this);
    }
    catch(e) {}
  }
  
  DocSet.prototype.getObj = function() {
    return this.obj;
  }
  
  DocSet.prototype.getAttribute = function(attributeName) {
    return this.getObj().getAttribute('csATTRIBUTE_' + attributeName);
  }
  
  DocSet.prototype.getSelectedCount = function() {
     return this.selectedCount;
  }
  
  DocSet.prototype.getCount = function() {
     return this.count;
  }
  
  DocSet.prototype.getDBName = function() {
    return this.dbName;
  }
  
  DocSet.prototype.getTableName = function() {
    return this.tableName;
  }
  DocSet.prototype.getDBTable = function() {
    var dbTable = this.dbTable;
    if (!dbTable) {
      dbTable = this.getTableName();
    }
    return dbTable;
  }
  
  DocSet.prototype.getCode = function () {
    return this.code;
  }  
    
  DocSet.prototype.getId = function () {
    return this.id;
  }
  
  DocSet.prototype.showDoc = function(docIndex, openWay) {
    var currentDoc = this.setCurrentDoc(docIndex);
    if (currentDoc) {
      currentDoc.show(openWay);
    }
    return currentDoc;
  }  
  
  DocSet.prototype.setCurrentDoc = function(docIndex) {
    return this.setCurrentDocFromDoc(this.getDoc(docIndex));
  }
  
  
  DocSet.prototype.setCurrentDocFromDoc = function(currentDoc) {
    if (currentDoc) {
      this.selectedCount=1;
      this.currentDoc = currentDoc;
      this.selectAll(false);
      currentDoc.select(true);
    }
    try {
      DocSet_doAfterSetCurrentDoc(this);
    }
    catch(e) {}
    return currentDoc;
  }
  
  
  DocSet.prototype.selectAll = function(selected) {
    var doc  = this.getNext(null);
    while (doc) {
      doc.select(false);
      doc = this.getNext(doc);
    }  
  
  }
  
  
  DocSet.prototype.getPrev = function(startDoc, selected) {
    var prevDoc = null;
    var obj =  this.getPrevDocObj(startDoc);
    while (obj != null) {
      var tmpDoc = new Doc();
      tmpDoc.initFromDocSet(this, obj); 
      if ((selected && tmpDoc.isSelected()) || !selected) {
          prevDoc = tmpDoc;
          break;
      }
      obj =  this.getPrevDocObj(tmpDoc);
    }
    return prevDoc;
  }

  DocSet.prototype.getPrevDocObj = function(startDoc) {
    var obj = null;
    if (!startDoc) {
      obj=document.getElementById(this.getId() + ".D1")
    }
    else {
      obj = startDoc.getObj().previousSibling;
      while (obj != null && obj.nodeType != 1) {
        obj = obj.previousSibling;
      }
    }
    return obj;
  }
  

  DocSet.prototype.getNext = function(startDoc, selected) {
    var nextDoc = null;
    var obj =  this.getNextDocObj(startDoc);
    while (obj != null) {
      var tmpDoc = new Doc();
      tmpDoc.initFromDocSet(this, obj); 
      if ((selected && tmpDoc.isSelected()) || !selected) {
          nextDoc = tmpDoc;
          break;
      }
      obj =  this.getNextDocObj(tmpDoc);
    }
    return nextDoc;
  }

  DocSet.prototype.getNextDocObj = function(startDoc) {
    var obj = null;
    if (!startDoc) {
      obj=document.getElementById(this.getId() + ".D1")
    }
    else {
      obj = startDoc.getObj().nextSibling;
      while (obj != null && obj.nodeType != 1) {
        obj = obj.nextSibling;
      }
    }
    return obj;
  }
  
  
  DocSet.prototype.getSelectedDocs = function() {
    var selectedDocs = [];
    var doc = this.getNext(null, true)
    var i =0;
    while (doc) {
      selectedDocs[i++] = doc;
      doc = this.getNext(doc, true);
    }
    return selectedDocs;
  }
  
  
  DocSet.prototype.selectDoc = function(docIndex) {
    var currentDoc = this.getDoc(docIndex);
    if (currentDoc) {
      var selected = currentDoc.isSelected();
      if (currentDoc.isSelected()) {
        this.selectedCount--;
        currentDoc.select(false);
      }
      else {
        this.selectedCount++;
        currentDoc.select(true);
      }
      if (this.selectedCount==1) {
        currentDoc.select(false);
        var doc  = this.getNext(null);
        while (doc) {
          if (doc.isSelected()) {
            break;
          }
          doc = this.getNext(doc);
        }  
        this.currentDoc= doc;
      }
      else {
        this.currentDoc = null;
      }
    }
    try {
      DocSet_doAfterSelectDoc(this);
    }
    catch(e){}
  }
  
  
  DocSet.prototype.getCurrentDoc = function() {
    return this.currentDoc;
  }

  
  DocSet.prototype.getFirstDoc = function() {
    var doc = this.getDoc(1);
    if (doc) {
      this.setCurrentDocFromDoc(doc);
    }
    return doc
  }
  
  DocSet.prototype.getNextDoc = function(selected) {
    var doc = this.getNext(this.getCurrentDoc(), selected);
    if (doc) {
      this.setCurrentDocFromDoc(doc);
    }
    return doc
  }
  
  DocSet.prototype.getPreviousDoc = function(selected) {
    var doc = this.getPrev(this.getCurrentDoc(), selected);
    if (doc) {
      this.setCurrentDocFromDoc(doc);
    }
    return doc
  }
  
  DocSet.prototype.getLastDoc = function() {
    var doc = this.getDoc(this.getCount());
    if (doc) {
      this.setCurrentDocFromDoc(doc);
      
    }
    return doc
  }
  
  DocSet.prototype.getDocFromIndex = function(docIndex) {
    var doc = this.getDoc(docIndex);
    if (doc) {
      this.setCurrentDocFromDoc(doc);
    }
    return doc
  }
  
       
   /**
		duplication for getdoc but using the doc id
	*/
  DocSet.prototype.getDocFromId = function(docId) {
    var tmpDoc = null;
    var obj = this.getDocObjFromId(docId);
    if (obj) {
      tmpDoc = new Doc();
      tmpDoc.initFromDocSet(this, obj); 
    }
    return tmpDoc;
  }
  
  DocSet.prototype.getDocObjFromId = function(docID) {
    var obj = document.getElementById(docID);
    return obj;
  }
  

  
  DocSet.prototype.getDoc = function(docIndex) {
    var tmpDoc = null;
    var obj = this.getDocObj(docIndex);
    if (obj) {
      tmpDoc = new Doc();
      tmpDoc.initFromDocSet(this, obj); 
    }
    return tmpDoc;
  }
  
  DocSet.prototype.getDocObj = function(docIndex) {
    var obj = document.getElementById(this.getId()+'.D'+docIndex);
    return obj;
  }
  
  
  DocSet.prototype.refresh = function(autoview) {
    try {
      DocSet_refresh(this, autoview);
    }
    catch (e) {}
  }
  
  DocSet.prototype.setAutoView = function(toggle) {
    try {
      DocSet_setAutoView(this, toggle);
    }
    catch (e) {}
  }  
  
  DocSet.prototype.merge = function(all, catfilter) {
	    try {
	      DocSet_merge(this, all, catfilter);
	    }
	    catch (e) {}
	  }  
	  
  DocSet.prototype.mergeTiff = function(all, catfilter) {
	    try {
	      DocSet_mergeTiff(this, all, catfilter);
	    }
	    catch (e) {}
	  }  
  
  DocSet.prototype.zipDocs = function() {
	  try {
		  DocSet_zipDocs();
	  }
	  catch (e) {}
  }
	  
  DocSet.prototype.getAutoDoc = function() {
    try {
      var doc = DocSet_getAutoDoc(this);
      this.setCurrentDocFromDoc(doc);
      return doc;
    }
    catch (e) {}
  } 
  
  /**
   * Get the doc set params list
   * 
   * @return  the docset context
   * @type Context
   */
  DocSet.prototype.getContext = function() {
    if (!this.context) {
      try {
        this.context = new Context(this.getObj());
      }
      catch (e) {}
    }
    return this.context;
  } 
   
} 

Doc.REVISION_MAJ = "MAJ";
Doc.REVISION_MIN = "MIN";
Doc.REVISION_MDF = "MDF";
Doc.REVISION_REPLACE = "REPLACE"

function Doc() {
  this.id = null;
  this.obj = null;
  this.dbName = null;
  this.tableName = null;
  this.dbTable = null;
  this.recordKey = null;
  this.docDBName = null;
  this.docSet =null;
  this.fileName=null;
  this.extension=null;
  this.raster=null;
  this.key =null;
  this.URI = null;
  this.display = false;
  this.index=0;
}  
  
  Doc.prototype.initFromDocSet = function(docSet, obj) {
    this.id =  obj.id;
    if (obj) {
      this.dbName = docSet.getDBName();
      this.tableName = docSet.getTableName();
      this.dbTable = docSet.getDBTable();
      this.recordKey = docSet.getCode();
      this.key =  obj.getAttribute('csKey');
      this.status = obj.getAttribute('csStatus');
      this.docDBName = obj.getAttribute('csDocsDBName');
      this.URI=obj.getAttribute('csURI');
      this.obj = obj;
      this.docSet = docSet;
      this.fileName=obj.getAttribute('csFileName');
      this.verified=obj.getAttribute('csVerified');
      this.reference=obj.getAttribute('csReference');
      this.virtual=obj.getAttribute('csVirtual');
      this.authorized=obj.getAttribute('csAuthorized');
      this.extension=obj.getAttribute('csExt');
      this.raster=obj.getAttribute('csRaster');
      this.index=parseInt(obj.getAttribute('csIndex'));
    }
  }
  
  Doc.prototype.getIndex = function() {
    return this.index;
  }
  
  
  Doc.prototype.init = function(id) {
    this.id =  'Doc.' + id;
    var obj =document.getElementById(this.id);
    if (obj) {
      this.dbName = obj.getAttribute('csRecordDBName');
      this.tableName = obj.getAttribute('csRecordTableName');
      this.dbTable = obj.getAttribute('csRecordDBTable');
      this.recordKey = obj.getAttribute('csRecordCode');
      this.key =  obj.getAttribute('csKey')
      this.status = obj.getAttribute('csStatus');
      this.URI=obj.getAttribute('csURI');
      this.obj = obj;
      this.fileName=obj.getAttribute('csFileName');
      this.verified=obj.getAttribute('csVerified');
      this.reference=obj.getAttribute('csReference');
      this.virtual=obj.getAttribute('csVirtual');
      this.authorized=obj.getAttribute('csAuthorized');
      this.extension=obj.getAttribute('csExt');
      this.raster=obj.getAttribute('csRaster');
    }
  }
  
  Doc.prototype.select = function(selected) {
    this.getObj().setAttribute('Doc_isSelected',  '' + selected);
    try {
      Doc_doAfterSelect(this, selected);
    }
    catch (e) {}
  }
  
  
  Doc.prototype.isSelected = function() {
    var selected = this.obj.getAttribute('Doc_isSelected');
    if (selected != "true") {
      selected = false;
    }
    return selected;
  }
  
  Doc.prototype.getDocSet = function() {
    return this.docSet;
  }
  
  
  Doc.prototype.getDBName = function() {
    var dbName = this.dbName;
    var docSet = this.getDocSet();
    if (!dbName && docSet) {
      dbName = docSet.getDBName();
    }
    return dbName;
  }
  
  
  Doc.prototype.getTableName = function() {
    var tableName = this.tableName;
    var docSet = this.getDocSet();
    if (!tableName && docSet) {
      tableName = docSet.getTableName();
    }
    return tableName;
  }
  
  Doc.prototype.getDBTable = function() {
    var dbTable = this.dbTable;
    if (!dbTable) {
      dbTable = this.getTableName();
    }
    return dbTable;
  }
  
  Doc.prototype.getCode = function() {
    var code = this.recordKey;
    var docSet = this.getDocSet();
    if (!code && docSet) {
      code = docSet.getCode();
    }
    return code;
  }
  
  Doc.prototype.getStatus = function() {
    return this.status;
  }
  
  Doc.prototype.getFileName = function() {
    return this.fileName;
  }
  
  Doc.prototype.isReference = function() {
    return  this.reference == "true";
  }  
  
  Doc.prototype.isVirtual = function() {
    return  this.virtual == "true";
  }  
  
  Doc.prototype.isAuthorized = function() {
    return  this.authorized == "true";
  }  
  
  Doc.prototype.isVerified = function(seek) {
    var bRet =false;
    
    var verifiedStatus = this.verified;
    if (verifiedStatus == "0") {
    	bRet = !seek;
    }
    else if (verifiedStatus == "1") {
    	bRet = false;
    }
    else if (verifiedStatus == "2") {
    	bRet = true;
    }
    return bRet;
  }  
  
  Doc.prototype.getExtension = function() {
	    return this.extension;
	  }

  Doc.prototype.isRaster = function() {
	    return this.raster == "true";
	  }

  Doc.prototype.getDocsDBName = function() {
    return this.docDBName;
  }
  
  Doc.prototype.getId = function() {
    return this.id;
  }
  
  
  Doc.prototype.getObj = function () {
    return this.obj;
  }
  
  
  Doc.prototype.getKey = function () {
    return this.key;
  }
  
  Doc.prototype.getURI = function () {
    try {
      return this.URI;
    }
    catch (e) {}
  }
     
  Doc.prototype.show = function(openWay) {
    try {
      this.display = true;
      Doc_show(this, openWay);
    }
    catch (e) {}
  }
  
  Doc.prototype.isDisplay = function() {
    return this.display;
  }
  
  Doc.prototype.getRight = function(rightCode) {
    try {
      return Doc_getRight(this, rightCode);
    }
    catch (e) {}
  }
  
  Doc.prototype.update = function() {
    try {
      Doc_update(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.selfdelete = function() {
    try {
      Doc_selfdelete(this);
    }
    catch (e) {}
  }

  Doc.prototype.download = function() {
    try {
      Doc_download(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.sign = function() {
    try {
      Doc_sign(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.updateRights = function() {
    try {
      Doc_updateRights(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.moveUp = function() {
    try {
      Doc_moveUp(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.moveDown = function() {
    try {
      Doc_moveDown(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.lock = function() {
    try {
      Doc_lock(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.unlock = function() {
    try {
      Doc_unlock(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.addRevision = function(revisionType) {
    switch (revisionType)
	  {
  		case Doc.REVISION_MAJ :
        this.addMAJRevision()
  			break;
      case Doc.REVISION_MIN :
        this.addMINRevision()
  			break;
      case Doc.REVISION_MDF :
        this.addMDFRevision()
  			break;
      case Doc.REVISION_REPLACE :
        this.replace()
        break;
    }
  }
  
  Doc.prototype.addMAJRevision = function() {
    try {
     Doc_addMAJRevision(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.addMINRevision = function() {
    try {
     Doc_addMINRevision(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.addMDFRevision = function() {
    try {
     Doc_addMDFRevision(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.replace = function() {
    try {
      Doc_replace(this);
    }
    catch (e) {}
  }
  
  Doc.prototype.setAsFinalVersion = function() {
    try {
      Doc_setAsFinalVersion(this);
    }
    catch (e) {}
  }

  Doc.prototype.setAttribute = function(attributeName, attributeValue) {
    this.getObj().setAttribute('csATTRIBUTE_' + attributeName, attributeValue);
  }
  
  Doc.prototype.getAttribute = function(attributeName) {
    return this.getObj().getAttribute('csATTRIBUTE_' + attributeName);
  }

  Doc.prototype.getAutoPage = function() {
    try {
      return Doc_getAutoPage();
    }
    catch(e) { }
  }
  
  /**
   * Get the doc params list
   *
   * @return  the doc context
   * @type Context
   */
  Doc.prototype.getContext = function() {
    if (!this.context) {
      try {
        this.context = new Context(this.getObj());
        if (this.context.isEmpty() ) {
          var docSet =  this.getDocSet();
          if (docSet) {
            this.context = docSet.getContext();
          }
        }
      }
      catch(e){}
    }
    return this.context;
  }