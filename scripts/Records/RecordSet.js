  /**
   * @fileoverview This file describes RecordSet class
   * @version $Revision
   */

  /**
   * Creates a new instance of RecordSet from its id.
   *
   * @class This class is a {@link Record} container. A recordSet can be identified
   * with its id. This id is used to find HTML element which represents the
   * recordSet.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="RecordSet.RS1" csDBName="DBNAME_test" csTableName="TABLENAME_test"/&gt;<br/>
   * &lt;script&gt;RS = new RecordSet('RS1');&lt;/script&gt;<br/><br/>
   *
   * To init the recordSet, we read HTML element attributes whose name starts with
   * 'cs'.
   * This attributes list is :
   * <table cellspacing="0" cellpadding="5">
   * <tr><td>- csDBName</td><td>Records list data base name (mandatory)</td></tr>
   * <tr><td>- csTableName</td><td>Records list EverSuite table name (mandatory)</td></tr>
   * <tr><td>- csDBTable</td><td>Records list SGBD table name (SGBD)</td></tr>
   * <tr><td>- csCount</td><td>Records count</td></tr>
   * <tr><td>- csPageCount</td><td>Pages count</td></tr>
   * <tr><td>- csMode</td><td>Records list mode</td></tr>
   * <tr><td>- csKeys</td><td>Records list keys</td></tr>
   * <tr><td>- csWhere</td><td>Records list SGBD condition</td></tr>
   * </table>
   *
   * @constructor
   * @param {String} id           an recordSet identifier, which makes it possible to have
   *                              several RecordSet objects in the same HTML
   *                              document.
   * @param {DOM Document} doc    an HTML document (not mandatory)
   *
   */
  function RecordSet(id, doc) {
	this.Doc = null;
	this.firstRecordIndex = 1;
	if(doc == null){
	  this.Doc = document;
	}else{
	  this.Doc = doc;
	}


	this.isMulti = false;
	var obj = this.Doc.getElementById('RecordSet.' + id)
	this.isUnicityId = true;
	this.init(obj);
  }


  /**
   * Init an instance of RecordSet from an element.
   *
   * @param {DOM Element} obj   an element that represents RecordSet object.
   *
   */
  RecordSet.prototype.initFromObj = function (obj) {
      this.isUnicityId = false;
      this.init(obj);
  }


  /**
   * @private
   */
  RecordSet.prototype.init = function (obj) {
      if (obj) {
        this.obj=obj;
        this.id = obj.id;
        this.currentRecord = null;
        this.dbName = obj.getAttribute('csDBName');
        this.tableName = obj.getAttribute('csTableName');
        this.dbTable = obj.getAttribute('csDBTable');
        if (!this.dbName && ! this.tableName) {
          this.isMulti = true;
        }
        this.profileURI = obj.getAttribute('csProfileURI');
        this.profileContext = obj.getAttribute('csProfileContext');
        this.mode = obj.getAttribute('csMode')
        var count = obj.getAttribute('csCount');
        this.count = parseInt(count);
        if (!this.count) {
          this.count=0;
        }
        var pageCount = obj.getAttribute('csPageCount');
        this.pageCount = parseInt(pageCount);
        this.selectedCount =0;
        this.keys = obj.getAttribute('csKeys');
        this.where = obj.getAttribute('csWhere');
        this.setMemorySelectedKeys(obj.getAttribute('csMemorySelectedKeys'));
        this.orderBy = obj.getAttribute('csOrderBy');

        try {
            recordset_afterInit(this);
        }
        catch(e) {}

      }
  }



  /**
   * @private
   */
  RecordSet.prototype.Doc = null;

  /**
   * @private
   */
  RecordSet.prototype.isUnicityId = false;

  /**
   * @private
   */
  RecordSet.prototype.firstRecordIndex = 1;

  /**
   * @private
   */
  RecordSet.prototype.id = null;

  /**
   * The current record for this RecordSet
   * @private
   * @type Record
   */
  RecordSet.prototype.currentRecord = null;

  /**
   * @private
   */
  RecordSet.prototype.dbName = null;

  /**
   * @private
   */
  RecordSet.prototype.tableName = null;


  /**
   * @private
   */
  RecordSet.prototype.profileURI = null;

  /**
   * @private
   */
  RecordSet.prototype.profileContext = null;

  /**
   * @private
   */
  RecordSet.prototype.dbTable = null;

  /**
   * @private
   */
  RecordSet.prototype.isMulti = false;

  /**
   * @private
   */
  RecordSet.prototype.mode = null;

  /**
   * @private
   */
  RecordSet.prototype.count = 0;

  /**
   * @private
   */
  RecordSet.prototype.pageCount = 0;

  /**
   * @private
   */
  RecordSet.prototype.selectedCount = 0;

  /**
   * @private
   */
  RecordSet.prototype.keys = null;

  /**
   * @private
   */
  RecordSet.prototype.where = null;

  /**
   * @private
   */
  RecordSet.prototype.obj = null;


  /**
   * @private
   */
  RecordSet.prototype.context = null;


  /**
   * @private
   */
  RecordSet.prototype.memorySelectedKeys = null;
  
  /**
   * @private
   */
  RecordSet.prototype.orderBy = null;

  /**
   * Get an RecordSet object from id.
   * You must implement recordSet_getFromId(rsId) function.
   *
   * @param {String} rsId  a recordSet identifier, which makes it possible to have several
   *                       RecordSet objects in the same HTML document.
   *
   * @return a recordSet Object
   * @type RecordSet
   */
  RecordSet.getFromId = function (rsId) {
	return recordSet_getFromId(rsId);
  }

  /**
   * @private
   */
  RecordSet.prototype.setMemorySelectedKeys = function (keys) {
      this.memorySelectedKeys = [];
      if (keys) {
          var akeys = keys.split(',');
          for (var i=0; i<akeys.length; i++) {
              var record = this.find(akeys[i]);
              if (record) {
                  record.select(true, true);
                  this.selectedCount++;
              }
              else {
                  this.memorySelectedKeys.push(akeys[i]);
              }
          }
      }
  }


  /**
   * Get the recordSet visible date format.
   * This format is defined by csVisibleDateFormat attribute (dd/MM/yyyy by default)
   *
   * @return    the recordSet visible date format
   * @type String
   */
  RecordSet.prototype.getVisibleDateFormat = function() {
	var visibleDateFormat="";
	var visibleDateFormat = this.getObj().getAttribute('csVisibleDateFormat');
	if (!visibleDateFormat) {
	  visibleDateFormat = "dd/MM/yyyy"
	}
	return visibleDateFormat;
  }


  /**
   * Get the generic internal date format.
   * This format is defined by csInternalDateFormat attribute (yyyyMMdd by default)
   *
   * @return    the generic internal date format
   * @type String
   */
  RecordSet.prototype.getInternalDateFormat = function() {
	var internalDateFormat="";
	var internalDateFormat = this.getObj().getAttribute('csInternalDateFormat');
	if (!internalDateFormat) {
	  internalDateFormat = "yyyyMMdd"
	}
	return internalDateFormat;
  }




  /**
   * Get an xml string representing a global update.
   * This string is used by GlobalUpdate servlet.
   * <br>
   * <u>sample :</u>
   *  <pre>
   *   &lt;Updates&gt;
   *     &lt;Target&gt;
   *       &lt;DBName&gt;name&lt;/DBName&gt;
   *       &lt;TableName&gt;name&lt;/TableName&gt;
   *       &lt;Keys&gt;k1,k2,...,kn&lt;/Keys&gt;
   *       &lt;here&gt;SQL Where conditions&lt;/Where&gt;
   *     &lt;/Target&gt;
   *     &lt;Update&gt;
   *       &lt;Field>name&lt;/Field&gt;
   *       &lt;Command&gt;type&lt;/Type&gt;
   *       &lt;SearchValue&gt;value1&lt;/SearchValue&gt;
   *       &lt;ReplaceValue&gt;value2&lt;/ReplaceValue&gt;
   *     &lt;/Update&gt;
   *     &lt;Update&gt;
   *       ...
   *     &lt;/Update&gt;
   *     ...
   *   &lt;/Updates&gt;
   *  <pre>
   *
   * @param {RecordSet} rsSearch    recordSet used to search values
   * @param {RecordSet} rsReplace   recordSet used to replace values
   * @param {String} where          SQL condition
   * @param {String} keys           keys list (sample :"1,2,3")
   *
   * @return    an xml string comprehensible by GlobalUpdate servlet
   * @type String
   */
  RecordSet.updateGlobal = function(rsSearch, rsReplace, where, keys) {
	var xml = "<Updates>\n";
	xml+="  <Target>\n";
	xml+="    <DBName>" + rsSearch.getDBName() + "</DBName>\n";
	xml+="    <TableName>" + rsSearch.getTableName() + "</TableName>\n";
	xml+="    <ProfileURI>" + rsSearch.getProfileURI() + "</ProfileURI>\n";

	if (keys) {
      xml+="    <Keys><![CDATA[" + keys + "]]></Keys>\n";
	}

	if (where) {
        if (where.indexOf("<![CDATA[")<0) {
            where = "<![CDATA[" + where + "]]>";
        }
	  xml+="    <Where>" + where + "</Where>\n";
	}
	xml+="  </Target>\n";
	var recordSearch  = rsSearch.getNextRecordFromStartRecord(null, false);
	while (recordSearch) {
	  var recordIndex = recordSearch.getIndex();
	  var fieldSearch = recordSearch.getFirstField();
	  var fieldReplace = rsReplace.getRecord(recordIndex).getFirstField();
	  xml += ESField.getUpdateGlobalCriterion(fieldSearch, fieldReplace, recordSearch.getAttribute("GlobalUpdateOperation"));

	  recordSearch = rsSearch.getNextRecordFromStartRecord(recordSearch, false);
	}
	xml += "</Updates>\n";
	return xml;
  }


  /**
   * Get the record set params list
   *
   * @return  the recordSet context
   * @type Context
   */
  RecordSet.prototype.getContext = function() {
	if (!this.context) {
	  try {
		this.context = new Context(this.getObj());
	  }
	  catch (e) {}
	}
	return this.context;
  }


  /**
   * Determine if recordSet contains records which are part of different tables.
   *
   * @return  true if all records have the same table, false otherwise
   * @type boolean
   */
  RecordSet.prototype.isMultiTables = function() {
	return this.isMulti;
  }


  /**
   * Set a custom attribute.
   *
   * @param {String} attributeName   the attribute name
   * @param {String} attributeValue  the attribute value
   */
  RecordSet.prototype.setAttribute = function(attributeName, attributeValue) {
	this.obj.setAttribute('csATTRIBUTE_' + attributeName , attributeValue);
  }


  /**
   * Get the value of one custom attribute.
   *
   * @param {String} attributeName  the attribute name
   *
   * @return  the custom attribute value, null if the custom attribute doesn't exist
   * @type String
   */
  RecordSet.prototype.getAttribute = function(attributeName) {
	return this.obj.getAttribute('csATTRIBUTE_' + attributeName);
  }

  /**
   * Get the recordSet identifier.
   * This id always starts with 'RecordSet.'
   *
   * @return  the recordSet identifier
   * @type String
   */
  RecordSet.prototype.getId = function () {
	return this.id;
  }

  /**
   * Get the HTML Element which represents the recordSet Object.
   *
   * @return  a DOM Element
   * @type DOM Element
   */
  RecordSet.prototype.getObj = function () {
	return this.obj;
  }

  /**
   * Get the RecordSet data base name.
   * This data base name is defined by csDBName attribute.
   *
   * @return  the RecordSet data base name or null if recordSet is multitable
   * @type String
   */
  RecordSet.prototype.getDBName = function() {
	return this.dbName;
  }


  /**
   * Get the RecordSet table name.
   * This table name name is defined by csTableName attribute.
   *
   * @return  the RecordSet table name or null if recordSet is multitable
   * @type String
   */
  RecordSet.prototype.getTableName = function() {
	return this.tableName;
  }

  /**
   * Get the RecordSet SGBD table name.
   * This SGBD table name is defined by csDBTable attribute.
   *
   * @return  the RecordSet table name or null if recordSet is multitable
   * @type String
   */
  RecordSet.prototype.getDBTable = function() {
	return this.dbTable;
  }


  /**
   * Get the RecordSet profile URI.
   * This profile URI is defined by csProfileURI attribute.
   *
   * @return  the RecordSet profile URI
   * @type String
   */
  RecordSet.prototype.getProfileURI = function() {
	return this.profileURI;
  }

  /**
   * Get the Record profile context.
   * This profile URI by csProfileContext attribute.
   *
   * @return  the Record profile Context
   * @type String
   */
  RecordSet.prototype.getProfileContext = function() {
	return this.profileContext;
  }

  /**
   * Get the recordSet key list.
   * This keys list is defined by csKeys attribute
   *
   * @return  a string which represents a key list.
   * @type String
   */
  RecordSet.prototype.getKeys = function() {
	return this.keys;
  }

  /**
   * Get the recordSet DBMS condition.
   * This condition is defined by csWhere attribute
   *
   * @return  a string which represents a DBMS condition.
   * @type String
   */
  RecordSet.prototype.getWhere = function() {
	return this.where;
  }

  /**
   * Get recordSet mode
   *
   * @return      the current recordSet mode
   * @type String
   */
  RecordSet.prototype.getMode = function() {
	return this.mode;
  }

  /**
   * Set recordSet mode.
   * Now, this method is used to set view mode and update mode.
   * You can implement recordSet_doAfterSetMode(recordset), if you want to do
   * processing after set mode.
   *
   * @param {String} mode  a mode identifier
   */
  RecordSet.prototype.setMode = function(mode) {
	this.mode = mode;
	try {
	 recordSet_doAfterSetMode(this);
	}
	catch (e) {}
  }

  /**
   * Get the records count
   * At first, this record count is defined by csCount attribute
   *
   * @return the records count.
   * @type int
   */
  RecordSet.prototype.getCount = function() {
	return this.count;
  }

  /**
   * Set the records count
   *
   * @param {int} count  the new records count
   */
  RecordSet.prototype.setCount = function(count) {
	this.count = count
  }
  
  /**
   * Get the records order by
   *
   * @return the records order by.
   * @type String
   */
  RecordSet.prototype.getOrderBy = function() {
	return this.orderBy;
  }

  /**
   * Set the records order by
   *
   * @param {String} orderby
   */
  RecordSet.prototype.setOrderBy = function(orderby) {
	this.orderBy = orderby;
  }

  /**
   * Increments the records count
   *
   */
  RecordSet.prototype.incCount = function() {
	this.count++;
  }

  /**
   * Decrements the records count
   *
   */
  RecordSet.prototype.decCount = function() {
	this.count--;
  }

  /**
   * Get the records pages count
   * This records pages count is defined by csPageCount attribute
   *
   * @return  the page count.
   * @type int
   */
  RecordSet.prototype.getPageCount = function() {
	return this.pageCount;
  }

  /**
   * Get the next records page
   * You must implement recordSet_gotoNextPage(recordset, postAction).
   *
   * @param {String} postAction  A string for customizable use
   */
  RecordSet.prototype.gotoNextPage = function(postAction) {
	try {
	  recordSet_gotoNextPage(this,postAction);
	}
	catch (e) {}
  }



  /**
   * Get the next record from one record
   *
   * @param startRecord   one record, null if you want the first record
   * @param nextSelected  true if you want the nextSelected record, false otherwise
   *
   * @return the next record, null if startRecord is the last record
   * @type Record
   */
  RecordSet.prototype.getNextRecordFromStartRecord = function(startRecord, nextSelected) {
	var nextRecord = null;
	var obj =  this.getNextRecordObj(startRecord);
	while (obj != null) {
	  var tmpRecord = new Record(this.Doc);
	  tmpRecord.initFromRecordSet(this, obj);
	  if ((nextSelected && tmpRecord.isSelected()) || !nextSelected) {
		  nextRecord = tmpRecord;
		  break;
	  }
	  obj = this.getNextRecordObj(tmpRecord);
	}
	return nextRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.getNextRecordObj = function(startRecord) {
	var obj = null;
	if (startRecord == null) {
	  obj = this.getFirstRecordObj();
	}
	else {
	  obj = startRecord.getObj().nextSibling;
	  while (obj != null && obj.nodeType != 1) {
		obj = obj.nextSibling;
	  }
	}
	if (obj == null && startRecord) {
	  var parentNode = startRecord.getObj().parentNode;
	  var nextParentNode = parentNode.nextSibling;
	  while (nextParentNode != null && nextParentNode.nodeType != 1) {
		nextParentNode = nextParentNode.nextSibling;
	  }
	  if (nextParentNode) {
		var tmpObj = nextParentNode.firstChild;
		while (tmpObj != null && tmpObj.nodeType != 1) {
		  tmpObj = tmpObj.nextSibling;
		}
		if (tmpObj && tmpObj.id && tmpObj.id.indexOf('RecordSet.') == 0) {
		  obj = tmpObj;
		}
	  }
	}
	return obj;
  }

  /**
   * Get the next record.
   * If there is no current record, return the first record.
   * If there is at least one selected record, search the next selected record,
   * else return the next record.
   *
   * @return the next Record object, null if current record is the last record
   * @type Record
   */
  RecordSet.prototype.getNextRecord = function() {
	var nextRecord = null;
	var selectedCount = this.getSelectedCount();
	var selected = false;
	if (selectedCount>0) {
	  selected =true;
	}
	nextRecord = this.getNextRecordFromStartRecord(this.getCurrentRecord(), selected);
	if (nextRecord) {
	  this.setCurrentRecord(nextRecord);
	}
	return nextRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.getNextRecordIndex = function(record) {
	var nextRecordIndex = null;
	if (record) {
	  nextRecordIndex = record.getIndex()+1
	}
	if (!nextRecordIndex) {
	  nextRecordIndex = this.getFirstRecordIndex();
	}
	return nextRecordIndex;
  }

  /**
   * Get the first record index, 1 by default.
   *
   * @return  the first record index
   * @type int
   */
  RecordSet.prototype.getFirstRecordIndex = function() {
	return this.firstRecordIndex;
  }

  /**
   * set the first record index.
   *
   * @param {int} firstRecordIndex
   */
  RecordSet.prototype.setFirstRecordIndex = function(firstRecordIndex) {
	this.firstRecordIndex = firstRecordIndex;
  }

  /**
   * @private
   */
  RecordSet.prototype.getFirstRecordObj = function() {
	return this.getRecordObj(this.getFirstRecordIndex());
  }

  /**
   * Get the first record.
   *
   * @return  the first record
   * @type Record
   */
  RecordSet.prototype.getFirstRecord = function() {
	return this.getRecord(this.getFirstRecordIndex());
  }


  /**
   * Get the previous records page
   * You must implement recordSet_gotoPrevPage(recordset, postAction).
   *
   * @param {String} postAction  A string for customizable use
   */
  RecordSet.prototype.gotoPrevPage = function(postAction) {
	try {
	  recordSet_gotoPrevPage(this,postAction);
	}
	catch (e) {}
  }

  /**
   * Get the previous record from one record
   *
   * @param {Record} startRecord   one record, null if you want the last record
   * @param {boolean} nextSelected  true if you want the nextSelected record, false otherwise*
   *
   * @return the previous Record Object, null if startRecord is the first record
   * @type Record
   */
  RecordSet.prototype.getPrevRecordFromStartRecord = function(startRecord, nextSelected) {
	var prevRecord = null;
	var obj =  this.getPrevRecordObj(startRecord);
	while (obj != null) {
	  var tmpRecord = new Record(this.Doc);
	  tmpRecord.initFromRecordSet(this, obj);
	  if ((nextSelected && tmpRecord.isSelected()) || !nextSelected) {
		  prevRecord = tmpRecord;
		  break;
	  }
	  obj =  this.getPrevRecordObj(tmpRecord);
	}
	return prevRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.getPrevRecordObj = function(startRecord) {
	var obj = null
	if (startRecord == null) {
	  var obj = this.getLastRecordObj();
	}
	else {
	  obj = startRecord.getObj().previousSibling;;
	  while (obj != null && obj.nodeType != 1) {
		obj = obj.previousSibling;
	  }
	}
	if (obj == null && startRecord) {
	  var parentNode = startRecord.getObj().parentNode
	  var prevParentNode = startRecord.getObj().parentNode.previousSibling;
	  while (prevParentNode != null && prevParentNode.nodeType != 1) {
		prevParentNode = prevParentNode.previousSibling;
	  }
	  if (prevParentNode) {
		var tmpObj = prevParentNode.lastChild;
		while (tmpObj != null && tmpObj.nodeType != 1) {
		  tmpObj = tmpObj.previousSibling;
		}
		if (tmpObj && tmpObj.id && tmpObj.id.indexOf('RecordSet.') == 0) {
		  obj = tmpObj;
		}
	  }
	}
	return obj;
  }

  /**
   * Get the previous record.
   * If there is no current record, return the last record.
   * If there is at least one selected record, search the previous selected record,
   * else return the previous record.
   *
   * @return the previous Record object, null if current record is the last record
   * @type Record
   */
  RecordSet.prototype.getPrevRecord = function() {
	var prevRecord = null;
	var selected = false;
	var selectedCount = this.getSelectedCount();

	if(selectedCount>0) {
	  selected =true;
	}
	prevRecord = this.getPrevRecordFromStartRecord(this.getCurrentRecord(), selected);
	if (prevRecord) {
	  this.setCurrentRecord(prevRecord);
	}
	return prevRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.getPrevRecordIndex = function(record) {
	var prevRecordIndex = null;
	if (record) {
	  prevRecordIndex = record.getIndex()-1
	}
	if (prevRecordIndex == null) {
	  prevRecordIndex = this.getLastRecordIndex();
	}
	return prevRecordIndex;
  }


  /**
   * Get the last record index, 1 by default.
   *
   * @param {boolean} seek  true, if you want to read through records list,
   *                        false otherwise
   *
   * @return  the last record index
   * @type int
   */
  RecordSet.prototype.getLastRecordIndex = function(seek) {
	var lastRecordIndex = 0;
	if (seek) {
	  var record = this.getNextRecordFromStartRecord(null, false)
	  while (record) {
		lastRecordIndex = record.getIndex();
		record = this.getNextRecordFromStartRecord(record, false);
	  }
	}
	else {
	  lastRecordIndex = this.getPageCount();
	}
	return lastRecordIndex;

  }

  /**
   * @private
   */
  RecordSet.prototype.getLastRecordObj = function() {
	return this.getRecordObj(this.getPageCount());
  }

  /**
   * Get the last record.
   *
   * @param {boolean} seek  true, if you want to read through records list,
   *                        false otherwise
   *
   * @return  the last record
   * @type Record
   */
  RecordSet.prototype.getLastRecord = function(seek) {
	var lastRecord = null;
	if (seek) {
	  var record = this.getNextRecordFromStartRecord(null, false)
	  while (record) {
		lastRecord = record;
		record = this.getNextRecordFromStartRecord(record, false);
	  }
	}
	else {
	  lastRecord = this.getRecord(this.getPageCount());
	}
	return lastRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.setCurrentRecordFromIndex = function(indexRecord) {
	var currentRecord = this.getRecord(indexRecord);
	return this.setCurrentRecord(currentRecord)
  }

  /**
   * @private
   */
  RecordSet.prototype.setCurrentRecord = function(record) {
	try {
	  recordSet_doBeforeSetCurrentRecord(this);
	}
	catch (e) {}

	if (record && this.isMultiTables()) {
	  var currentTableName  =  null;
	  var currentDBName  =  null;
	  if (this.currentRecord) {
		currentDBName = this.currentRecord.getDBName()
		currentTableName = this.currentRecord.getTableName()
	  }
	  if (record.getTableName() != currentTableName || record.getDBName() != currentDBName) {
		try {
		  recordSet_doOnChangeTable(this, record);
		}
		catch (e) {}
	  }
	}

	this.currentRecord = record;
	try {
	  recordSet_doAfterSetCurrentRecord(this);
	}
	catch (e) {}
	return record;
  }


  /**
   * Get one record from index.
   *
   * @return the record corresponding to indexRecord, null if it doesn't
   * exist
   * @type Record
   */
  RecordSet.prototype.getRecord = function(indexRecord) {
	var tmpRecord = null;
	var obj = this.getRecordObj(indexRecord);
	if (obj) {
	  tmpRecord = new Record(this.Doc);
	  tmpRecord.initFromRecordSet(this, obj);
	}
	return tmpRecord;
  }

  /**
   * @private
   */
  RecordSet.prototype.getRecordObj = function(indexRecord) {
    var obj;
    if(!this.isUnicityId) {
        var children = this.getObj().getElementsByTagName("*");
        for (var i=0; i<children.length; i++) {
            var child = children[i];
            if (child.parentNode == this.getObj()) {
                if (child.id.indexOf(this.getId()+'.R'+indexRecord)>-1) {
                    obj = child;
                    break;
                }
            }
        }
    }
    else {
	   obj = this.Doc.getElementById(this.getId()+'.R'+indexRecord);
    }
	return obj;
  }

  /**
   * Get the current record.
   *
   * @return the current record
   * @type Record
   */
  RecordSet.prototype.getCurrentRecord = function() {
	return this.currentRecord;
  }


  /**
   * Determine if recordSet already contains recordToFind.
   *
   * @return true recordSet already contains recordToFind, false otherwise
   * @type boolean
   */
  RecordSet.prototype.contains = function(recordToFind) {
      var code = recordToFind.getKey();
	  var record = this.find(code);
	  return record?true:false;
  }

  /**
   * Find  if recordSet already contains recordToFind.
   *
   * @return the found record, null otherwise
   * @type Record
   */
  RecordSet.prototype.find = function(code) {
      var record = this.getNextRecordFromStartRecord(null, false)
      var i =0;
      while (record) {
        if (record.getKey() == code) {
          break;
        }
        record = this.getNextRecordFromStartRecord(record, false);
      }
      return record
    }


  /**
   * Determine if there is at least one selected record.
   *
   * @return true if there is at least one selected record, false otherwise
   * @type boolean
   */
  RecordSet.prototype.atLeastOneSelect = function() {
	var firstSelectedRecord = null;
	firstSelectedRecord = this.getNextRecordFromStartRecord(null, true);
	return firstSelectedRecord?true:false;
  }

  /**
   * Get all selected records.
   *
   * @return the selected records
   * @type Record[]
   */
  RecordSet.prototype.getSelectedRecords = function() {
	var selectedRecords = [];
	var record = this.getNextRecordFromStartRecord(null, true)
	var i =0;
	while (record) {
	  selectedRecords[i++] = record;
	  record = this.getNextRecordFromStartRecord(record, true);
	}
	return selectedRecords;
  }


  /**
   * Get selected records count.
   *
   * @return the selected records count
   * @type int
   */
  RecordSet.prototype.getSelectedCount = function() {
	return this.selectedCount + this.memorySelectedKeys.length;
  }

  /**
   * Get all selected records keys.
   * sample :
   * - "1, 2, 3" for numeric unique key field
   * - "'test1', 'test2', 'test3'" for alphanumeric unique key field
   * @param   escapeUtil  escape method. you can use Record.escapeURL for encoding url or Record.escapeXML for encoding xml
   *
   * @return the selected records keys
   * @type String
   */
  RecordSet.prototype.getSelectedKeys = function(escapeUtil) {
	var keys = [];

	var record = this.getNextRecordFromStartRecord(null, true)
	while (record) {
	  var key = record.getKey();
	  if (key) {
	      keys.push(key);
	  }
	  record = this.getNextRecordFromStartRecord(record, true);
	}

	keys = this.memorySelectedKeys.concat(keys);

	if (escapeUtil) {
    	for (var i=0; i<keys.length; i++) {
    	    keys[i] = escapeUtil(keys[i]);
    	}
	}
	return keys.join(",");
  }






  /**
   * Select or unselect all record
   *
   * @param {boolean} selected    true, false to select/unselect all records
   */
  RecordSet.prototype.selectAllRecords = function(selected) {
	var record = this.getNextRecordFromStartRecord(null, false)
	this.selectedCount =0;
	while (record) {
	  if (selected) {
	     this.selectedCount++;
	  }
	  record.select(selected, true);
	  record = this.getNextRecordFromStartRecord(record, false);
	}

  }

  /**
   * Select or unselect one record .
   *
   * @param {int} indexRecord   an int which determines one record
   * @param {boolean} selected      true, false to select/unselect the record
   *
   */
  RecordSet.prototype.selectOneRecord = function(indexRecord, selected) {
	  var selectedRecord = this.getRecord(indexRecord);
	  if(selected) {
		this.selectedCount++;
	  }
	  else {
		this.selectedCount--;
	  }
	  selectedRecord.select(selected, false);
  }



  /**
   * Show one record from its index.
   *
   * @param {int} rowIndex  an int which determines one record
   *
   * @return          the record shown, null if it is not found
   * @type Record
   */
  RecordSet.prototype.showRecord = function(rowIndex) {
	var record = this.getRecord(rowIndex);
	if (record) {
	  this.setCurrentRecord(record);
	  record.show(null);
	}
	return record;
  }

  /**
   * Delete all selected records.
   * You must implement recordSet_deleteRecords(recordset).
   *
   * @param  {boolean} selected  for future use
   *
   */
  RecordSet.prototype.deleteRecords = function(selected) {
	try {
	  recordSet_deleteRecords(this);
	}
	catch (e) {}
	this.memorySelectedKeys =[];
	this.selectAllRecords(false);
  }

  /**
   * Refresh the recordSet.
   * You must implement recordSet_refresh(recordSet, keys).
   *
   * @param {String} keys  the recordSet keys
   *
   */
  RecordSet.prototype.refresh = function(keys) {
	try {
	  recordSet_refresh(this, keys);
	}
	catch (e) {}
  }


  /**
   * Refresh the record.
   * You must implement recordSet_refreshRecord(recordSet, record).
   *
   * @param {String} keys  the recordSet keys
   *
   */
  RecordSet.prototype.refreshRecord = function(record) {
    try {
      recordSet_refreshRecord(this, record);
    }
    catch (e) {}
  }



  /**
   * Sort the recordSet.
   * You must implement recordSet_sort(recordSet).
   *
   * @param {String} orderBy  the recordSet order
   *
   */
  RecordSet.prototype.sort = function(ordeBy) {
	try {
	  recordSet_sort(this, ordeBy);
	}
	catch (e) {}
  }

  /**
   * Display the template for insertion.
   * You must implement recordSet_addRecord(recordSet).
   *
   */
  RecordSet.prototype.addRecord = function() {
	try {
	  recordSet_addRecord(this);
	}
	catch (e) {}
  }


  /**
   * Start processing for publication.
   * You must implement recordSet_publish(recordSet).
   *
   */
  RecordSet.prototype.publish = function() {
	try {
	  recordSet_publish(this);
	}
	catch (e) {}
  }


  /**
   * Display the template for publishing.
   * You must implement recordSet_printPDF(record, printable, printAnnots).
   *
   */
  RecordSet.prototype.printPDF = function( printable, printAnnots) {
    try {
      recordSet_printPDF(this, printable, printAnnots);
    }
    catch (e) {}
  }

  /**
   * Start processing for printing.
   * You must implement recordSet_docReport(recordSet).
   *
   */
  RecordSet.prototype.docReport = function() {
	try {
	  recordSet_docReport(this);
	}
	catch (e) {}
  }


  /**
   * Start processing for OMS printing.
   * You must implement recordSet_printOMS(recordSet).
   *
   */
  RecordSet.prototype.printOMS = function() {
	try {
	  recordSet_printOMS(this);
	}
	catch (e) {}
  }

  /**
   * Start processing for sending mail.
   * You must implement recordSet_sendMail(recordSet).
   *
   */
  RecordSet.prototype.sendMail = function() {
	try {
	  recordSet_sendMail(this);
	}
	catch (e) {}
  }

  /**
   * start processing for adding basket.
   * You must implement recordSet_addToBasket(recordSet, basketName).
   *
   * @param {String} basketName  destination basket name
   */
  RecordSet.prototype.addToBasket = function(basketName) {
	try {
	  recordSet_addToBasket(this, basketName);
	}
	catch (e) {}
  }

  /**
   * Enable/disable recordset mode
   * You must implement recordSet_modeEnable(recordSet, mode, state).
   *
   * @param {String} mode    identifier which represents one recordset mode
   * @param {boolean} state   true/false to enable/disable this mode
   */
  RecordSet.prototype.modeEnable = function(mode, state) {
	try {
	  recordSet_modeEnable(this, mode, state);
	}
	catch (e) {}
  }
