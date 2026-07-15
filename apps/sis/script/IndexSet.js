  /**
   * @fileoverview This file describes IndexSet class
   * @version $Revision
   */
  
  /**
   * Creates a new instance of IndexSet from its id.
   *
   * @class This class is a {@link Index} container. A IndexSet can be identified
   * with its id. This id is used to find HTML element witch represents the  
   * IndexSet.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="IndexSet.RS1"/&gt;<br/>
   * &lt;script&gt;RS = new IndexSet('RS1');&lt;/script&gt;<br/><br/>
   *
   *
   * @constructor
   * @param {String} id           an IndexSet identifiant, which allow to have 
   *                              several IndexSet objects in the same HTML 
   *                              document.
   * @param {DOM Document} doc    an HTML document (not mandatory)
   * 
   */
  function IndexSet(id) {
    this.id = 'IndexSet.' + id;
    var obj = document.getElementById(this.id)
    if (obj) {
      this.CurrentIndex = null;
      this.obj=obj;
    }
  }

  /**
   * @private
   */
  IndexSet.prototype.id = null;
  
  /**
   * The current index for this IndexSet
   * @private
   * @type Index
   */
  IndexSet.prototype.CurrentIndex = null;

  /**
   * @private
   */
  IndexSet.prototype.obj = null;
  
  /**
   * Get the IndexSet identifiant.
   * This id always start with 'IndexSet.'
   *
   * @return  the IndexSet identifiant
   * @type String
   */
  IndexSet.prototype.getId = function () {
    return this.id;
  }
  
  /**
   * Get the HTML Element wich represents the IndexSet Object.
   * 
   * @return  a DOM Element
   * @type DOM Element
   */
  IndexSet.prototype.getObj = function () {
    return this.obj;
  }

  /**
   * Set the index current.
   *
   * @return  index current
   * @type Index
   */
  IndexSet.prototype.setCurrentIndexFromRank = function(dKeyIndex) {
    this.CurrentIndex = this.getIndex(dKeyIndex);
    return this.CurrentIndex;
  }

  /**
   * Get one index from indexSet.
   *
   * @return the index correponding to rankIndex, null if it doesn't
   * exist
   * @type Index
   */
  IndexSet.prototype.getIndex = function(dKeyIndex) {
    var tmpIndex = null;
    var obj = this.getIndexObj(dKeyIndex);
    if (obj) {
      tmpIndex = new Index();
      tmpIndex.initFromIndexSet(this, obj);
    }
    return tmpIndex;
  }
  
  /**
   * @private
   */
  IndexSet.prototype.getIndexObj = function(dKeyIndex) {

    var obj = document.getElementById(this.getId()+'.R'+dKeyIndex);
    return obj;
  }

  /**
   * Get the current index.
   *
   * @return the current index
   * @type Index 
   */
  IndexSet.prototype.getCurrentIndex = function() {
    return this.CurrentIndex;
  }

/**
   * Uncheck all index.
   *
   * @type IndexSet
   */
  IndexSet.prototype.UnSelectIndex = function() {
     var vElems = this.obj.getElementsByTagName('INPUT');
        for (var i = 0; i < vElems.length; i++) {
              var obj = vElems[i];
              obj.checked = false;
        }
  }
  
   /**
   * Creates a new instance of Index.
   *
   * @class This class is a {@link Field} container. A index can be identified
   * with its id. This id is used to find HTML element witch represents the
   * index.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="IndexSet.RS1.R1" csIndexName="INDEXNAME_test" csIndexDkey="1"/&gt;<br/>
   * &lt;script&gt;INDEX = new Index();<br/>
   * &lt;/script&gt;<br/><br/>
   *
   * To init the index, we read HTML element attributes whose name start with
   * 'cs'.
   * This attributes list is :
   * <table cellspacing="0" cellpadding="5">
   * <tr><td>- csIndexName</td><td>Index name from csftpar</td></tr>
   * <tr><td>- csIndexDkey</td><td>Index key</td></tr>
   * </table>
   *
   * @constructor 
   */    
  function Index() {
    /** 
     * @private
     */
    this.id = null;
    
    /**
     * @private
     */
    this.obj=null;
    
    /** 
     * @private
     */
    this.indexSet=null;

    /**
     * @private
     */
    this.indexName = null;
    
    /**
     * @private
     */
    this.indexDkey = null;
    
    /**
     * @private
     */
    this.indexDkeyFTDIR = null;

    /**
     * @private
     */
    this.indexRank = null;
    
    /**
     * @private
     */
    this.tablesAssociated = "";
    
    /**
     * @private
     */
    this.selectedTablesAssociated = null;
    
    /**
     * @private
     */
    this.dbnamesAssociated = "";
    
 }
  
  /**
   * @private
   */
  Index.prototype.initFromIndexSet = function(indexSet, obj) {
    this.id =  obj.id;
    if (obj) {
      this.indexName = obj.getAttribute('csIndexName');
      this.indexDkey = obj.getAttribute('csIndexDkey');
      this.indexDkeyFTDIR = obj.getAttribute('csIndexDkeyFTDIR');
      this.indexRank = obj.getAttribute('csCurrentRank');
      this.indexSet=indexSet;
      this.obj = obj;
    }
  }
    /**
   * Get the Index name.
   * This index name is defined by csIndexName attribute.
   *
   * @return  the Index name
   * @type String
   */
  Index.prototype.getIndexName = function() {
    return this.indexName;
  }
  
  /**
   * Get the Index dkey.
   * This index dkey is defined by csIndexDkey attribute.
   *
   * @return  the Index dkey
   * @type String
   */
  Index.prototype.getIndexDkey = function() {
    return this.indexDkey;
  }

   /**
   * Get the Index rank.
   * This index dkey is defined by csCurrentRank attribute.
   * 
   * @return  the Index rank
   * @type String
   */
  Index.prototype.getIndexRank = function() {
    return this.indexRank;
  }
  
  /**
   * Get the Index tables associated.
   *
   * @return  the tables associated
   * @type String
   */
  Index.prototype.getIndexAssociated = function() {
    return this.tablesAssociated;
  }
  

  /**
   * Display the associated and noassociated tables.
   * @param {int} currIndex    the index rank
   * @param {String} nname     the index name
   * 
   * @type Index
   */
  Index.prototype.loadTables = function() {
    var activeIndexName = this.getIndexName();
    //var activeIndexName = vFramePhantom.indexName
    var frm = document.getElementById('tabAssoForm');
    //var vUrl = "GetRecords?Template=../apps/sis/templates/_getAssoTables2Input.htm&Name=" + activeIndexName + "&TableIndexerOption=" + RSIndex.tableIndexerOption;
    var vUrl = "SisManager?Action=GetTableList&Template=/apps/sis/templates/_getAssoTables2Input.htm&Not=true&IndexName=" + activeIndexName;
    var tete = this.OpenXmlHttpSync( vUrl);
    frm.innerHTML = tete;
    RSTable.initTables(RSTable, TableSet.RS1);
    for (var i = 0; i < RSTable.getTables().length; i++) {
        var obj = RSTable.getTables()[i];
        //var typeIndexer = vFramePhantom.hTableIndexer[obj.tableName];
        //var arrayTableIndexer = vFramePhantom.arrayTableIndexer;
        var indexerName = obj.indexerName
        var elt = document.getElementById("select_" + obj.tableName);
        if (indexerName != undefined && indexerName != "") {
          for (var j=0 ; j < elt.options.length ; j++) {
              /*if (typeIndexer != arrayTableIndexer[j]) {
                var elt = document.getElementById("select_" + obj.tableName);
                for(var k=0; k <elt.options.length; k++) {
                    if (elt.options[k].id != typeIndexer) {
                      elt.options[k] = null;
                    }
                  }
              }*/
              //alert(indexerName + "/" + elt.options[j].value);
              if (indexerName == elt.options[j].value) {
                break;
              }
               // si l'indexeur n'est pas trouv� dans la liste, celui-ci est est initailis� avec le premier de la liste des indexeurs d�fini pour cette table
              else if (j == elt.options.length - 1) {
                indexerName = elt.options[0].value;
                elt.setAttribute('csIndexerName',elt.options[0].value);
                var selectTable = document.getElementById(obj.tableName + "_" + indexerName);
                obj.setSupInfo(selectTable, indexerName);
                obj.changerSupInfo('SUPINFO', obj.getSupInfo(), obj.DBName);
              }
          }
        }
        // L'indexeur est initailis� avec le premier de la liste des indexeurs pour cette table
        else {
          if (elt.tagName == "SELECT" ) {
            indexerName = elt.options[0].value;
            var selectTable = document.getElementById(obj.tableName + "_" + indexerName);
            obj.setSupInfo(selectTable, indexerName);
            obj.changerSupInfo('SUPINFO', obj.getSupInfo(), obj.DBName);
          }
        }
        if (this.tablesAssociated == null || this.tablesAssociated == "") {
          this.tablesAssociated = obj.tableName;
          this.dbnamesAssociated = obj.DBName;
        }
        else {
          this.tablesAssociated = this.tablesAssociated + "," + obj.tableName;
          this.dbnamesAssociated = this.dbnamesAssociated + "," + obj.DBName;
        }
        initIndexeur(obj.tableName,indexerName);
        //initSelectProp(document.getElementById(obj.tableName + "_" + indexerName));
     }

    var frm = document.getElementById('tabNonAssoForm');
    //var vUrl = "GetRecords?Template=../apps/sis/templates/_getFreeTables2Input1.htm&Not=true&Name=" + activeIndexName ;
    var vUrl = "SisManager?Action=GetFreeTablesList&Template=/apps/sis/templates/_getFreeTables2Input.htm&Not=true&IndexName=" + activeIndexName;
    var tete = this.OpenXmlHttpSync( vUrl);
    frm.innerHTML = tete;
    RSTableNotAssociated.initTables(RSTableNotAssociated, TableSet.RS2);
  }

   /**
     * @private
     */
    Index.prototype.OpenXmlHttpSync = function(urlToOpen) {
        var xmlHttp = XmlHttp.create();
        var async = false;
        xmlHttp.open("POST", urlToOpen, async);
        xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xmlHttp.setRequestHeader('charset', 'UTF-8');
        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
        xmlHttp.send(null);
        return xmlHttp.responseText;
      }
      
   /**
   * Add tables to index .
   *
   * @type Index
   */
  Index.prototype.AddSelectedTablesToIndex = function () {
	  
     var tables = RSTableNotAssociated.getSelectedFreeTables();
     if (tables != "") {
       var vUrl = "SisManager?Action=AddTablesToIndex";
       //vUrl += "&Template=../apps/sis/templates/message.htm";
       //vUrl +="&Template=apps/sis/templates/manage_main.htm";
       //vUrl +="&TemplateRedirect=apps/sis/templates/manage_main.htm";
       vUrl += "&TablesName=" + tables;
       vUrl += "&IndexName=" + this.getIndexName();
       //window.open(vUrl,'_self');
       
       $.ajax({
			url: vUrl,
			method:"GET",
			async:false,
			success: function(response) {
				
				reloadmanageMain(vFramePhantom.currentIndex.indexDkey);

			},
			error: function(error) {
				console.log(error);
			}
		});
     }
  }

  /**
   * remove tables from index .
   *
   * @type Index
   */
  Index.prototype.RemoveSelectedTablesFromIndex = function () {

     var tables = RSTable.getSelectedAssocTables();
     if (tables != "") {
       var vUrl = "SisManager?Action=RemoveTablesFromIndex";
       //Url += "&Template=../apps/sis/templates/message.htm";
       //vUrl +="&TemplateRedirect=apps/sis/templates/manage_main.htm";
       //vUrl += "&TemplateRedirect=" + vFramePhantom.templateRedirect;
       vUrl += "&TablesName=" + tables;
       vUrl += "&IndexName="+this.getIndexName();
      // window.open(vUrl,'_self');
       
       $.ajax({
			url: vUrl,
			method:"GET",
			async:false,
			success: function(response) {
				
				reloadmanageMain(vFramePhantom.currentIndex.indexDkey);

			},
			error: function(error) {
				console.log(error);
			}
		});
       
     }
  } 

 /**
   * @private
   */
  Index.prototype.doSelectTables = function () {
      this.tablesAssociated = RSTable.getSelectedAssocTables();
      this.dbnamesAssociated = RSTable.getSelectedAssocDBname();
  }
