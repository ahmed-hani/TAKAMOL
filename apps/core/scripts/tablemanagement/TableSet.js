   /**
   * @fileoverview This file describes TableSet class
   * @version $Revision
   */
  
  /**
   * Creates a new instance of TableSet from its id.
   *
   * @class This class is a {@link Table} container. A TableSet can be identified
   * with its id. This id is used to find HTML element witch represents the
   * TableSet.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="TableSet.RS1"/&gt;<br/>
   * &lt;script&gt;RS = new TableSet('RS1');&lt;/script&gt;<br/><br/>
   *
   *
   * @constructor
   * @param {String} id           an TableSet identifiant, which allow to have 
   *                              several TableSet objects in the same HTML 
   *                              document.
   * @param {DOM Document} doc    an HTML document (not mandatory)
   * 
   */
  function TableSet(id) {
    this.id = 'TableSet.' + id;
    var obj = document.getElementById(this.id)
    if (obj) {
      this.obj=obj;
    }
  }

  /**
   * @private
   */
  TableSet.prototype.id = null;
  
  /**
   * @private
   */
  TableSet.prototype.obj = null;
  
  /**
   * @private
   */
  TableSet.prototype.tables = null;
  
  /**
   * Get the associated tables from the tableSet.
   * This id always start with 'TableSet.'
   *
   * @return the associated tables.
   * @type Array
   */
  TableSet.prototype.getTables= function () {
    return this.tables;
  }
  
  /**
   * Get the TableSet identifiant.
   * This id always start with 'TableSet.'
   *
   * @return  the TableSet identifiant
   * @type String
   */
  TableSet.prototype.getId = function () {
    return this.id;
  }
  
  /**
   * Get the HTML Element wich represents the TableSet Object.
   * 
   * @return  a DOM Element
   * @type DOM Element
   */
  TableSet.prototype.getObj = function () {
    return this.obj;
  }

   /**
   * Get the cheched free tables .
   *
   * @return the current checked tables not associated to the index
   * @type Array
   */
  TableSet.prototype.getSelectedFreeTables = function() {
    var vRet = new Array();
    var vElems = this.obj.getElementsByTagName('INPUT');
    for (var i = 0; i < vElems.length; i++) {
      var obj = vElems[i];
      if (obj.checked){
        var oldIndex = obj.getAttribute('csindexname');
        if ((oldIndex!="no")&&(oldIndex!=null)&&(oldIndex!="")){
          var a = confirm("${tr.sisBuildIndex} ["+oldIndex+"]","${tr.sisConfirm}","${tr.sisDoNotassociate}");
          if (a == true){
            vRet.push(obj.getAttribute('csdbname')+"."+obj.getAttribute('cstablename'));
          }
        } else {
          vRet.push(obj.getAttribute('csdbname')+"."+obj.getAttribute('cstablename'));
        }
      }
    }
    return vRet;
  }
  
  /**
   * Get the cheched associated tables .
   *
   * @return the current checked tables associated to the index.
   * @type Array
   */
  TableSet.prototype.getSelectedAssocTables = function() {
    var vRet = new Array();
    var vElems = this.obj.getElementsByTagName('INPUT');
    for (var i = 0; i < vElems.length; i++) {
      var obj = vElems[i];
      //alert(obj.getAttribute('id') + "/" +obj.getAttribute('id').indexOf("TableSet.RS1.R"));
      if (obj.checked){
        if (obj.getAttribute('name') != "selectAll" && obj.getAttribute('id').indexOf("TableSet.RS") != -1) {
          vRet.push(obj.getAttribute('csdbname')+"."+obj.getAttribute('cstablename'));
        }
      }
    }
    return vRet;
  }
  
    /**
   * Get the cheched associated dbname .
   *
   * @return the dbname associated for each checked table.
   * @type Array
   */
  TableSet.prototype.getSelectedAssocDBname = function() {
     var vRet = new Array();
     var vElems = this.obj.getElementsByTagName('INPUT');
        for (var i = 0; i < vElems.length; i++) {
          var obj = vElems[i];
          if (obj.checked){
              if (obj.getAttribute('name') != "selectAll" && obj.getAttribute('id').indexOf("TableSet.RS") != -1) {
                vRet.push(obj.getAttribute('csDBName'));
              }
          }
        }
      return vRet;
  }
  
  /**
   * Get the object table by name.
   *
   * @return the table
   * @type Table
   */
  TableSet.prototype.getSelectedAssocTableByName = function(tableSet, tableName) {
    var obj = tableSet.getTables();
    var vRet;
    for (var i = 0; i < obj.length; i++) {
        var elt = obj[i];
        if (elt != null && (elt.getTableName() == tableName)) {
          vRet = obj[i];
          break;
        }
    }
    return vRet;
  }
  
   /**
   * Get the name of the data base for the tableSet.
   *
   * @return the data base name
   * @type String
   */
  TableSet.prototype.getDBName = function() {
     var vDBName = "";
     var vElems = this.obj.getElementsByTagName('INPUT');
        for (var i = 0; i < vElems.length; i++) {
          var obj = vElems[i];
          if (obj.checked){
              if (obj.getAttribute('name') != "selectAll" && obj.getAttribute('id').indexOf("TableSet.RS") != -1) {
                vDBName = obj.getAttribute('csDBName');
                break;
              }
          }
        }
        return vDBName;
  }
  
  /**
   * init the array tables for this tableset.
   *
   */
  TableSet.prototype.initTables = function(tableSet, id) {
    this.tables = new Array();
    var obj = tableSet.getObj();
    var vTabs = obj.getElementsByTagName('INPUT');
    for (var i = 0; i < vTabs.length + 1; i++) {
        var tmpTable = new Table();
        var elt = vTabs[i];
        if (elt != null && (elt.getAttribute('name') != "selectAll" && elt.getAttribute('id').indexOf("TableSet.RS") != -1)) {
          tmpTable.initFromTableSet(tableSet, elt);
          this.tables.push(tmpTable);
        }
    }
  }

  /**
   * Creates a new instance of Table.
   *
   * @class This class represents one table. A table can be identified
   * with its id. This id is used to find HTML element witch represents the table.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="TableSet.RS1.R1" csDBName="dPortal" csTableName="CSUSER" csIndexName="tablesapplication" csIndexerName="hds" /&gt;<br/>
   * &lt;script&gt;TABLE = new Table();<br/>
   * &lt;/script&gt;<br/><br/>
   *
   * To init the table, we read HTML element attributes whose name start with
   * 'cs'.
   * This attributes list is :
   * <table cellspacing="0" cellpadding="5">
   * <tr><td>- csDBName</td><td>name from database</td></tr>
   * <tr><td>- csTableName</td><td>name from table</td></tr>
   * <tr><td>- csIndexName</td><td>index name associated to table</td></tr>
   * <tr><td>- csIndexerName</td><td>indexer name associated to table</td></tr>
   * </table>
   *
   * @constructor 
   */    
  function Table() {
    /** 
     * @private
     */
    this.id = null;
    
    /** 
     * @private
     */
    this.dkey = null;
    
    /**
     * @private
     */
    this.obj=null;
    
    /** 
     * @private
     */
    this.tableSet=null;

    /**
     * @private
     */
    this.DBName = null;

    /**
     * @private
     */
    this.tableName = null;
    
    /**
     * @private
     */
    this.indexName = null;
    
    /**
     * @private
     */
    this.indexerName = null;
    
    /**
     * @private
     */
    this.supInfo = null;
    
 }

   /**
   * Get the Table name.
   * This table name is defined by csTableName attribute.
   *
   * @return  the Table name
   * @type String
   */
  Table.prototype.getTableName = function() {
    return this.tableName;
  }
  
   /**
   * Get the Table dkey.
   * This table name is defined by csDkey attribute.
   *
   * @return  the Table dkey.
   * @type String
   */
  Table.prototype.getDkey = function() {
    return this.dkey;
  }
  
  /**
   * Get the SupInfo.
   *
   * @return  the SupInfo.
   * @type String
   */
  Table.prototype.getSupInfo = function() {
    return this.supInfo;
  }
 
  /**
   * @private
   */
  Table.prototype.initFromTableSet = function(TableSet, obj) {
    this.id =  obj.id;
    if (obj) {
      this.indexName = obj.getAttribute('csIndexName');
      this.indexerName = obj.getAttribute('csIndexerName');
      this.tableName = obj.getAttribute('csTableName');
      this.DBName = obj.getAttribute('csDBName');
      this.dkey = obj.getAttribute('csDkey');
      this.tableSet= TableSet;
      this.obj = obj;
    }
  }

  /**
   * set the Supinfo value for this table.
   *
   * @return  the Supinfo
   * @type String
   */

  Table.prototype.setSupInfo = function(elt, indexerName, initSupInfo){
    var propValue = "";
    var obj;
    var XMLsqueleton = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\n<metadata>\n<indexer>\n<name>" + indexerName + "</name>";
    // propriétés du type select
    var vElems = elt.getElementsByTagName('select');
    for (var i = 0; i < vElems.length; i++) {
        obj = vElems[i];
        if (initSupInfo) {
           propValue = obj.getAttribute('csDefaultValue');
           XMLsqueleton = XMLsqueleton + "\n<" + obj.getAttribute('csPropName') + ">" + propValue + "</" + obj.getAttribute('csPropName') + ">";
        }
        else {
           propValue = obj.value;
           XMLsqueleton = XMLsqueleton + "\n<" + obj.getAttribute('csPropName') + ">" + propValue + "</" + obj.getAttribute('csPropName') + ">";
        }
        for (var k = 0 ; k < obj.length ; k++) {
            var theRightOption = obj.options[k];
            if(theRightOption.value == propValue){
              theRightOption.selected = true;
              theRightOption.setAttribute('selected', true);
            }else{
              theRightOption.selected = false;
              theRightOption.removeAttribute('selected');
            }
        }
     }

     // propriétés du type chechedbox
    vElems = elt.getElementsByTagName('input');
    for (var i = 0; i < vElems.length; i++) {
        var obj = vElems[i];
        if (obj.getAttribute('type') == "checkbox"){
          if (initSupInfo) {
             propValue = obj.getAttribute('csDefaultValue');
             obj.setAttribute('checked', "checked");
             XMLsqueleton = XMLsqueleton + "\n<" + obj.getAttribute('csPropName') + ">" + propValue + "</" + obj.getAttribute('csPropName') + ">";
          }
          else {
             propValue = obj.value;
             XMLsqueleton = XMLsqueleton + "\n<" + obj.getAttribute('csPropName') + ">" + propValue + "</" + obj.getAttribute('csPropName') + ">";
          }
          if (propValue != "yes") {
            obj.removeAttribute('checked');
            obj.checked = false;
          }
          else {
            obj.checked = true;
            obj.setAttribute('checked', true);
          }
        }
     }
     this.supInfo = XMLsqueleton + ">\n</indexer>\n</metadata>";
  }

  /**
  * @private
  */
  Table.prototype.changerSupInfo= function (fieldName, fieldValue, DBName) {
  //Table.prototype.changerSupInfo= function (fieldName, DBName) {
    var xmlHttp = XmlHttp.create();
    var bAsync = false;
    var xml = '';
    xml = getXmlPrcHeader('UpdateData', 'CSTABLES');
    xml += '<record UniqueKeyValue=' + this.getDkey() + '>\n';
    xml += '<' + fieldName + '>' + "<![CDATA[" + fieldValue  + '</' + fieldName + '>\n';
    //xml += '<SUPINFO>' + "<![CDATA[" + this.getSupInfo()  + '</SUPINFO>\n';
    xml += '</record>\n';
    xml += getXmlPrcFooter('InsertData', 'CSTABLES', 'dPortal');
    xmlHttp.open('POST', 'Modify?DBName=' + DBName + '&TableName=CSTABLES&Mode=update', bAsync);
    //xmlHttp.open('POST', 'Modify?DBName=dPortal&TableName=CSTABLES&Mode=update', bAsync);
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    //alert(xml);
    xmlHttp.send(xml);
    var vStr = xmlHttp.responseText;
    /*var formSend = document.forms.send;
    formSend.xmldata.value = xml;
    formSend.submit();*/
    var formReload = document.forms.reload;
    formReload.submit();
  }
