   /**
   * Constant for view mode
   * @type String
   */
  Record.MODE_VIEW = "VIEW";
  /**
   * Constant for update mode
   * @type String
   */
  Record.MODE_UPDATE = "UPDATE";

  /**
   * Constant for insert mode
   * @type String
   */
  Record.MODE_INSERT = "INSERT";

  /**
   * Constant for SQL search mode
   * @type String
   */
  Record.MODE_SEARCH_SQL = "SEARCH_SQL";

  /**
   * Constant for or FT search mode
   * @type String
   */
  Record.MODE_SEARCH_FT = "SEARCH_FT";



  /**
   * Get an Record object from id.
   *
   * @param {String} recordId   a record identifiant, which allow to have several
   *                            Record objects in the same HTML document.
   *
   * @return a record Object
   * @type Record
   */
  Record.getFromId = function(recordId) {
      var record = null;
      if (recordId && recordId.substr(0,9) == "RecordSet") {
        var infos = recordId.split('.');
        if (infos.length > 2) {
            var rsId = infos[1];
            var recordIndex = parseInt(infos[2].substr(1));
            record = RecordSet.getFromId(rsId).getRecord(recordIndex);
        }
      }
      else if (recordId && recordId.substr(0,6) == "Record") {
        var infos = recordId.split('.');
        if (infos.length > 1) {
            record = record_getFromId(infos[1]);
        }
      }
      return record;
  }

  /**
   * Get a record from one HTML Element.
   * It's a recursive method which search Record from parent node.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) wich represents
   *                            a record
   *
   * @return a record or null if it's not found
   * @type Record
   */
  Record.getFromObj = function(obj) {
    var record = null;
    if (obj.id) {
      record = Record.getFromId(obj.id);
    }
    var parent = obj.parentNode;
    if (parent  && !record) {
      record = this.getFromObj(parent);
    }
    return record;
  }

  /**
   * Creates a new instance of Record.
   *
   * @class This class is a {@link ESField} container. A record can be identified
   * with its id. This id is used to find HTML element witch represents the
   * record.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="Record.R1" csDBName="DBNAME_test" csTableName="TABLENAME_test" csCode="1"/&gt;<br/>
   * &lt;script&gt;RECORD = new Record();<br/>
   * RECORD.init('R1');
   * &lt;/script&gt;<br/><br/>
   *
   * To init the record, we read HTML element attributes whose name start with
   * 'cs'.
   * This attributes list is :
   * <table cellspacing="0" cellpadding="5">
   * <tr><td>- csDBName</td><td>Record data base name (mandatory)</td></tr>
   * <tr><td>- csTableName</td><td>Record EverSuite table name (mandatory)</td></tr>
   * <tr><td>- csDBTable</td><td>Record SGBD table name (SGBD)</td></tr>
   * <tr><td>- csCode</td><td>Record key</td></tr>
   * </table>
   *
   * @constructor
   */
  function Record() {
    /**
     * @private
     */
    this.id = null;

    /**
     * @private
     */
    this.realIndex = -1;

    /**
     * @private
     */
    this.index = -1;

    /**
     * @private
     */
    this.obj=null;

    /**
     * @private
     */
    this.recordSet=null;

    /**
     * @private
     */
    this.dbName = null;

    /**
     * @private
     */
    this.dbTable = null;

    /**
     * @private
     */
    this.tableName = null;

    /**
     * @private
     */
    this.profileURI = null;

    /**
     * @private
     */
    this.profileContext = null;
    /**
     * @private
     */
    this.key =null;

    /**
     * @private
     */
    this.ukFieldAlpha = false;

    /**
     * @private
     */
    this.fields = new Array();

    /**
     * @private
     */
    this.currentField = null;

    /**
     * @private
     */
    this.docCount=-1;

    /**
     * @private
     */
    this.context=null;
    /**
     * @private
     */
    this.doAfterOKFunc=null;
    /**
     * @private
     */
    this.doAfterKOFunc=null;

    /**
     * @private
     * true if the record is in recording process
     */
    this.inprocessing = false;
  }

  /**
   * @private
   */
  Record.prototype.initFromRecordSet = function(recordSet, obj) {
    this.id =  obj.id;
    if (obj) {
      if (recordSet.isMultiTables()) {
        this.dbName = obj.getAttribute('csDBName');
        this.tableName = obj.getAttribute('csTableName');
        this.dbTable = obj.getAttribute('csDBTable');
        this.profileURI = obj.getAttribute('csProfileURI');
        this.profileContext = obj.getAttribute('csProfileContext');
      }
      else {
        this.dbName = recordSet.getDBName();
        this.tableName = recordSet.getTableName();
        this.dbTable = recordSet.getDBTable();
        this.profileURI = recordSet.getProfileURI();
        this.profileContext = recordSet.getProfileContext();
      }
      if (!this.dbTable) {
        this.dbTable = this.tableName;
      }
      this.recordSet=recordSet;
      this.initKey(obj);
      this.obj = obj;
    }
  }


  /**
   * Get the record params list
   *
   * @return  the record context
   * @type Context
   */
  Record.prototype.getContext = function() {
    if (!this.context) {
      try {
        this.context = new Context(this.getObj());
        if (this.context.isEmpty() ) {
          var recordSet =  this.getRecordSet();
          if (recordSet) {
            this.context = recordSet.getContext();
          }
        }
      }
      catch(e){}
    }
    return this.context;
  }

  /**
   * Init the record from its id.
   *
   * @param {String} id           an record identifiant, which allow to have
   *                              several records in the same HTML
   *                              document.
   * @param {DOM Document} doc    an HTML document (not mandatory)
   */

  Record.prototype.init = function(id, mode) {
    this.id =  'Record.' + id;
    if(this.recordSet != null && this.recordSet.Doc != null){
      var obj = this.recordSet.Doc.getElementById(this.id);
    }
    else{
    var obj =document.getElementById(this.id);
    }
    if (obj) {
      this.dbName = obj.getAttribute('csDBName');
      this.tableName = obj.getAttribute('csTableName');
      this.dbTable = obj.getAttribute('csDBTable');
      if (!this.dbTable) {
        this.dbTable = this.tableName;
      }
      this.profileURI = obj.getAttribute('csProfileURI');
      this.profileContext = obj.getAttribute('csProfileContext');
      this.initKey(obj);
      this.obj = obj;
      this.setMode(mode);
      this.loadFields();
      this.initFields();
    }
  }

  /**
   * Init the record fields.
   * You can implement record_beforeInitFields(record) to make a specific
   * treatment before initFields();
   *
   * For each control, the method <b>onInitField</b> is called back
   * @see ControlGeneric#onInitField
   */

  Record.prototype.initFields = function() {
    try {
    	record_beforeInitFields(this);
    }
    catch(e) {}

    var fields = this.getAllFields(ESField.compOrder);
    for (var i=0; i<fields.length; i++) {
      var controlList = fields[i].getControlList();
      for (var j=0; j<controlList.length; j++) {
        controlList[j].onInitField(fields[i]);
      }
    }
  }

  /**
   * Set record mode.
   *
   * @param {String} mode  a mode identifiant
   * @see #MODE_UPDATE
   * @see #MODE_INSERT
   * @see #MODE_SEARCH_SQL
   * @see #MODE_SEARCH_FT
   */
  Record.prototype.setMode = function(mode) {
    this.mode = mode;
  }

  /**
   * Get the current mode.
   * If mode is not defined, get recordSet mode (if record has recordSet)
   *
   * @see #MODE_UPDATE
   * @see #MODE_INSERT
   * @see #MODE_SEARCH_SQL
   * @see #MODE_SEARCH_FT
   *
   * @return the current mode
   * @type String
   */
  Record.prototype.getMode = function() {
    var mode = this.mode;
    if (!mode && this.recordSet) {
      mode = this.recordSet.getMode();
    }
    return mode;
  }

  /**
   * Get the record container.
   *
   * @return the record list if it exists, null otherwise
   * @type RecordSet
   */
  Record.prototype.getRecordSet = function() {
    return this.recordSet;
  }

  /**
   * Get the value of one custom attribute.
   *
   * @param {String} attributeName  the attribute name
   *
   * @return  the custom attribute value, null if the custom attribute doesn't exist
   * @type String
   */
  Record.prototype.getAttribute = function(attributeName) {
    return this.obj.getAttribute('csATTRIBUTE_' + attributeName);
  }

  /**
   * Set a custom attribute.
   *
   * @param {String} attributeName   the attribute name
   * @param {String} attributeValue  the attribute value
   */
  Record.prototype.setAttribute = function(attributeName, attributeValue) {
    this.obj.setAttribute('csATTRIBUTE_' + attributeName , attributeValue);
  }

  /**
   * Get the record visible date format.
   * This format is defined by csVisibleDateFormat attribute (dd/MM/yyyy by default)
   * If the record have a parent, we call RecordSet.getVisibleDateFormat()
   * @see RecordSet#getVisibleDateFormat
   *
   * @return    the record visible date format
   * @type String
   */
  Record.prototype.getVisibleDateFormat = function() {
    var visibleDateFormat="";
    if (this.recordSet) {
      visibleDateFormat = this.recordSet.getVisibleDateFormat();
    }
    else {
      var visibleDateFormat = this.getObj().getAttribute('csVisibleDateFormat');
      if (!visibleDateFormat) {
        visibleDateFormat = "dd/MM/yyyy"
      }
    }
    return visibleDateFormat;
  }

  /**
   * Get the recors internal date format.
   * This format is defined by csInternalDateFormat attribute (yyyyMMdd by default)
   * If the record have a parent, we call RecordSet.getVisibleDateFormat()
   * @see RecordSet#getInternalDateFormat
   *
   * @return    the recors internal date format
   * @type String
   */
  Record.prototype.getInternalDateFormat = function() {
    var internalDateFormat="";
    if (this.recordSet) {
      internalDateFormat = this.recordSet.getInternalDateFormat();
    }
    else {
      var internalDateFormat = this.getObj().getAttribute('csInternalDateFormat');
      if (!internalDateFormat) {
        internalDateFormat = "yyyyMMdd"
      }
    }
    return internalDateFormat;
  }

  /**
   *@private
   */
  Record.prototype.initKey = function(obj) {
    var key =obj.getAttribute('csCode');
    if (key) {
      if (key.charAt(0) == "\'") {
        this.ukFieldAlpha = true;
      }
      this.key =  key;
    }
  }

  /**
   * Get one field from its name.
   * Each record field must have an unique csName attribute.
   * <br/>
   * <u>sample</u>
   * <td id="Record.R1.F1" csName="FIELD1">FIELD1_VALUE</td>
   * @param {String} fieldName  the field name
   *
   * @return the record correponding to csName attribute, null if it doesn't
   * exist
   * @type ESField
   */
   Record.prototype.getField = function(fieldName) {
    //to Upper is necessary for POSTGRES Data base
    var field = null;
    if (fieldName) {
      fieldName=fieldName.toUpperCase();
      this.loadFields();

      if (fieldName.substring(fieldName.length-4, fieldName.length) == "_LBL"){
          fieldName = fieldName.substring(0, fieldName.length-4);
          field = this.fields[fieldName];
          if (field) {
            field.isLabel = true;
          }

      }
      else if (fieldName.substring(fieldName.length-5, fieldName.length) == "_REAL"){
          
          fieldName = fieldName.substring(0, fieldName.length-5);
          field = this.fields[fieldName];
          if (field) {
            field.isLabel = false;
          }
      }
      else {
        field = this.fields[fieldName];
        if (field) {
          field.isLabel = false;
        }
        //case where field pair is fieldname_REAL (real) and fieldname (visible)
        if (field && field.getObj()!= field.getRealObj() && field.getRealObj().id != fieldName) {
          field.isLabel = true;
        }
      }
    }

    //try to get field from XMLHTTP
    if (!field) {
      field=new ESFieldXML();
      field.init(this, fieldName);
    }

    return field;
  }

  /**
   * Get one field from its index.
   * Each record field must have an id witch looks like 'RECORDID.F<b>fieldIndex</b>
   * <br/>
   * <u>sample</u>
   * <td id="Record.R1.F1" csName="FIELD1">FIELD1_VALUE</td>
   *
   * @param {int} fieldIndex  the field index
   *
   * @return the record correponding to field index, null if it doesn't
   * exist
   * @type ESField
   */
  Record.prototype.getFieldFromIndex = function(fieldIndex) {
    this.loadFields();
    var field = null;
    var currentFieldIndex = 1;
    for (var i in this.fields) {
      if (fieldIndex == currentFieldIndex++) {
        field = this.fields[i];
      }
    }
    return field;
  }

  /**
   * Get all record fields.
   *
   * @return an array of record fields
   * @type ESField[]
   */
  Record.prototype.getAllFields = function(compFunc) {
    this.loadFields();
    var fields = new Array();
    for (var i in this.fields) {
        var field= this.fields[i];
        if (field != null && field instanceof ESField) {
            fields.push(field);
        }
    }
    if(compFunc){
      fields.sort(compFunc)
    }
    return fields;
  }

  /**
   * Get all record fields which have the same group.
   *
   * @param {String} group
   *
   * @return an array of fields which have the same group
   * @type ESField[]
   */
  Record.prototype.getFieldsFromGroup = function(group) {
    this.loadFields();
    var fields = new Array();
    for (var i in this.fields) {
        var field= this.fields[i];
        if (field instanceof ESField && field.getGroup() == group) {
            fields.push(field);
        }
    }
    return fields;
  }

  /**
   * Get the first record field.
   *
   * @return the first record field
   * @type ESField
   */
  Record.prototype.getFirstField = function() {
    this.loadFields();
    var firstField = null;
    var fields = new Array();
    for (var i in this.fields) {
      if (this.fields[i] instanceof ESField) {
        firstField = this.fields[i];
        break;
      }
    }
    return firstField;
  }

  /**
   * Get all modified fields
   *
   * @param {boolean} check  true/false if you wan't/don't want check value and properties field
   *
   * @return an array of fields
   * @type ESField[]
   *
   * @see ESField#isModified
   */
  Record.prototype.getModifiedFields = function(check) {
    var fields = new Array();
    for (var i in this.fields) {
      var field = this.fields[i];
      try {
        if (field instanceof ESField) {
          field_setError(field, false);
        }
      }
      catch (e) {}
    }
    for (var i in this.fields) {
      var field = this.fields[i];
      if (field != null && field instanceof ESField) {
        if (check) {
          field.check();
        }
        //if the field has changed physically or must to be empty
        if (field.isModified() || !field.isEnabled()) {
          fields.push(field);
        }
      }
    }
    return fields;
  }

  /**
   * Get all non null fields
   * A field is non empty if it has a real value or a visible value
   *
   * @param {boolean} check  true/false if you wan't/don't want check value and properties field
   *
   * @return an array of fields
   * @type ESField[]
   */
  Record.prototype.getNonEmptyFields = function(check) {
    var fields = new Array();
    for (var i in this.fields) {
      var field = this.fields[i];
      try {
        if (field instanceof ESField) {
          field_setError(field, false);
        }
      }
      catch (e) {}
    }
    for (var i in this.fields) {
      var field = this.fields[i];
      if (field != null && field instanceof ESField) {
        if (check) {
          field.check();
        }
        if (field.getVisibleValue() || field.getRealValue()) {
          fields.push(field);
        }
      }
    }
    return fields;
  }


  /**
   * @private
   */
  Record.prototype.isLoaded = function() {
    var bRet = false;
    for (var i in this.fields) {
      if (this.fields[i] instanceof ESField) {
        bRet = true;
        break;
      }
    }
    return bRet;
  }

  /**
   * @private
   */
  Record.prototype.loadFields = function() {
    if (!this.isLoaded()) {
      var i=1;
      var obj = null;
      while (true)
      {
        var fieldId = this.id + ".F" + i;
        if(this.recordSet != null && this.recordSet.Doc != null){
          obj = this.recordSet.Doc.getElementById(fieldId);
        }else{
        obj = document.getElementById(fieldId);
        }
        if (obj == null) {
          break;
        }
        var field = new ESField();
        field.init(this, obj);

        this.fields[field.getName()] = field;
        i++;
      }
    }
  }

  /**
   * Determine if record have alpha numerical unique key field.
   *
   * @return  true if record have alpha numerical unique key field,
   *          false otherwise
   * @type boolean
   */
  Record.prototype.isUkFieldAlpha = function() {
    return this.ukFieldAlpha;
  }


  Record.prototype.isUKField = function(fieldname) {
       var bret = false;
       var ukfieldName=this.getObj().getAttribute("csUKField");
       if (ukfieldName && ukfieldName.toUpperCase() == fieldname.toUpperCase()) {
         bret =true;
       }
       return bret;
  }




  /**
   * Get the Record data base name.
   * This data base name is defined by csDBName attribute.
   *
   * @return  the Record data base name
   * @type String
   */
  Record.prototype.getDBName = function() {
    return this.dbName;
  }

  /**
   * Get the Record profile uri.
   * This profile uri by csProfileURI attribute.
   *
   * @return  the Record profile URI
   * @type String
   */
  Record.prototype.getProfileURI = function() {
    return this.profileURI;
  }
  /**
   * Get the Record profile context.
   * This profile uri by csProfileContext attribute.
   *
   * @return  the Record profile Context
   * @type String
   */
  Record.prototype.getProfileContext = function() {
    return this.profileContext;
  }
  /**
   * Get the Record SGBD table name.
   * This SGBD table name is defined by csDBTable attribute.
   * If this attribute is not defined, return the table name
   *
   * @return  the Record SGBD table name
   * @type String
   */
  Record.prototype.getDBTable = function() {
    return this.dbTable;
  }

  /**
   * Get the Record table name.
   * This table name name is defined by csTableName attribute.
   *
   * @return  the Record table name
   * @type String
   */
  Record.prototype.getTableName = function() {
    return this.tableName;
  }


  /**
   * Determine if record is selected.
   * A record is considered like selected if record_isSelected attribute equals "true"
   *
   * @return  true if record is selected
   * @type boolean
   */
  Record.prototype.isSelected = function() {
    //alert('Record.prototype.isSelected :');
    var selected = this.obj.getAttribute('record_isSelected');
    if (selected != "true") {
      selected = false;
    }
    return selected;
  }


  /**
   * @private
   */
  Record.prototype.exists = function() {
    var bRet = false;
    if (this.obj != null) {
      bRet = true;
    }
    return bRet;
  }

  /**
   * Get the record identifiant.
   *
   * @return  the record identifiant
   * @type String
   */
  Record.prototype.getId = function () {
    return this.id;
  }

  /**
   * Get the HTML Element wich represents the record Object.
   *
   * @return  a DOM Element
   * @type DOM Element
   */
  Record.prototype.getObj = function () {
    return this.obj;
  }

  /**
   * Get the record key.
   * This key is defined by csCode attribute.
   *
   * @return  the record key
   * @type String
   */
  Record.prototype.getKey = function () {
    return this.key;
  }

  /**
   * Get the record key without "'"
   *
   * @return  the record clean key
   * @type String
   */
  Record.prototype.getCleanKey = function () {
    var key = this.getKey();
    if (key && this.isUkFieldAlpha()) {
      key = key.substr(1, key.length-2);
    }
    return key;
  }

  /**
   * Set the record key.
   *
   * @param {String}  the record key
   */
  Record.prototype.setKey = function (key) {
    this.key=key;
  }

  /**
   * Get the record docs count.
   * This docs count is defined by csDocCount attribute.
   *
   * @return  the record docs count
   * @type int
   */
  Record.prototype.getDocCount = function() {
    if (this.docCount <0) {
      this.docCount = 0;
      var docCount = this.getObj().getAttribute('csDocCount');
      if (docCount != null) {
        try {
           docCount = parseInt(docCount);
           this.docCount = docCount;
        }
        catch (e) {}
      }
    }
    return this.docCount;
  }

  /**
   * Get the real record index.
   * This real index is defined by csIndex attribute.
   *
   * @return  the record real index
   * @type String
   */
  Record.prototype.getRealIndex = function() {
    if (this.recordSet && this.realIndex <0) {
      this.realIndex = this.getObj().getAttribute('csIndex');
    }
    return this.realIndex;
  }

  /**
   * Get the relative record index.
   * Each record field must have an id witch looks like 'RECORDID.F<b>fieldIndex</b>
   * <br/>
   * <u>sample</u>
   * <td id="Record.R1.F1" csName="FIELD1">FIELD1_VALUE</td>
   * return fieldIndex
   *
   * @return  the relative record index
   * @type String
   */
  Record.prototype.getIndex = function() {
    if (this.recordSet && this.index <0) {
      var recordId = this.getId();
      var idx = recordId.lastIndexOf('.');
      if (idx >0) {
        this.index = parseInt(recordId.substr(idx+2));
      }
    }
    return this.index;
  }


  /**
   * Set the fieldNameDest real value from one recordSet.
   * For each record in recordSetSrc, concat the fieldNameSrc real value with
   * record separator
   *
   * @param {String} fieldNameDest      the destination field name
   * @param {RecordSet} recordSetSrc    the source recordSet
   * @param {String} fieldNameSrc       the source field name
   * @param {boolean} isExpressionMode  true if you want enclose all values with
   *                                    double quotes, false otherwise
   *
   */
  Record.prototype.setValueFromRecordSet = function(fieldNameDest, recordSetSrc, fieldNameSrc, isExpressionMode) {
    var fieldDest = this.getField(fieldNameDest);
    fieldDest.setValueFromRecordSet(recordSetSrc, fieldNameSrc, isExpressionMode);
  }

  /**
   * Set the fieldNameDest real value from fieldNameSrc real value.
   * Concat the fieldNameSrc real value with
   * record separator
   *
   * @param {String} fieldNameDest      the destination field name
   * @param {RecordSet} recordSetSrc    the source recordSet
   * @param {String} fieldNameSrc       the source field name
   * @param {boolean} isExpressionMode  true if you want enclose real value with
   *                                    double quotes, false otherwise
   *
   */
  Record.prototype.setValueFromRecord = function(fieldNameDest, recordSrc, fieldNameSrc, isExpressionMode) {
    var fieldDest = this.getField(fieldNameDest);
    fieldDest.setValueFromRecord(recordSrc, fieldNameSrc, isExpressionMode);
  }


  /**
   * Select one record
   * You can implement <b>record_doAfterSelectOneRecord(record, selected, IsSelection)</b>
   * if you want make a processing after select one record
   *
   * @param {boolean} selected      true, false if want select/unselect the record
   * @param {boolean} IsSelection   true, false if is global/ponctual selection
   */
  Record.prototype.select = function(selected, IsSelection) {
    this.obj.setAttribute('record_isSelected',  '' + selected);
    try {
      record_doAfterSelectOneRecord(this, selected, IsSelection);
    }
    catch (e) {}
  }

  /**
   * Display one record.
   * You must implement record_show(record, mode)
   *
   * @param {String} mode   record mode
   * @param {window} target record mode
   */
  Record.prototype.show = function(mode, target) {
    try {
      record_show(this, mode, target);
    }
    catch (e) {}
  }
  
  /**
   * Display one record.
   * You must implement record_show(record, mode)
   *
   * @param {String} mode   record mode
   * @param {window} target record mode
   */
  Record.prototype.showFaq = function(mode, target) {
    try {
      record_showFaq(this, mode, target);
    }
    catch (e) {}
  }

  /**
   * Display the template for insertion.
   * You must implement record_add(record).
   *
   * @param {window} target record mode
   */
  Record.prototype.add = function(target) {
    try {
      record_add(this, target);
    }
    catch (e) {}
  }

  /**
   * Display the docs records.
   * You must implement record_showDocs(record).
   *
   */
  Record.prototype.showDocs = function() {
    try {
      record_showDocs(this);
    }
    catch (e) {}
  }

  /**
   * Display the template for upload.
   * You must implement record_upload(record).
   *
   */
  Record.prototype.upload = function() {
    try {
      record_upload(this);
    }
    catch (e) {}
  }

  /**
   * Display the template for scan.
   * You must implement record_scan(record).
   *
   */
  Record.prototype.scan = function() {
    try {
      record_scan(this);
    }
    catch (e) {}
  }

  /**
   * Display the template for annotation.
   * You must implement record_annot(record).
   *
   */
  Record.prototype.annot = function() {
    try {
      record_annot(this);
    }
    catch (e) {}
  }

  /**
   * Display the template for record version.
   * You must implement record_showVersion(record).
   *
   * @param {window} target record mode
   */
  Record.prototype.showVersion = function(target) {
    try {
      record_showVersion(this, target);
    }
    catch (e) {}
  }


  /**
   * Display the template for publishing.
   * You must implement record_publish(record).
   *
   */
  Record.prototype.publish = function() {
    try {
      record_publish(this);
    }
    catch (e) {}
  }


  /**
   * Display the template for publishing.
   * You must implement record_printPDF(record, printable, printAnnots, category).
   *
   */
  Record.prototype.printPDF = function( printable, printAnnots, category) {
    try {
      record_printPDF(this, printable, printAnnots, category);
    }
    catch (e) {}
  }


  /**
   * Start processing for record printing.
   * You must implement record_docReport(record).
   *
   */
  Record.prototype.docReport = function() {
    try {
      record_docReport(this);
    }
    catch (e) {}
  }

  /**
   * Start processing for sending mail.
   * You must implement record_sendMail(record).
   *
   */
  Record.prototype.sendMail = function() {
    try {
      record_sendMail(this);
    }
    catch (e) {}
  }

  /**
   * Start processing for adding basket.
   * You must implement record_addToBasket(record, basketName).
   *
   * @param {String} basketName  destination basket name
   */
  Record.prototype.addToBasket = function(basketName) {
    try {
      record_addToBasket(this, basketName);
    }
    catch (e) {}
  }


  /**
   * Search all non null fields, and make a FT search query or a SQL search query
   * according to the record mode.<br/>
   * <u>SQL sample</u> <br/>
   * (UPPER(USERCODE) = UPPER('test')) AND (UPPER(PASSWORD) = UPPER('test2')) <br/>
   * AND (UPPER(LASTNAME) = UPPER('test3')) AND (UPPER(FIRSTNAME) = UPPER('test4'))
   *
   * <u>FT sample</u> <br/>
   * (USERCODE:(test1)) AND (PARAMSEQ:(test2)) AND (DESCRIPTION:(test3))
   *
   * @param {String} interOperator    an inter operator (OR, AND ...)
   * @param {String} intraOperator    an intra operator (OR, AND ...)
   *
   * @return  a search query string for FTSearch and GetRecords servlets
   * @type String
   */
  Record.prototype.getSearchQuery= function(interOperator, intraOperator) {
    var Query = "";
    var fields = this.getNonEmptyFields();
    for (var i=0; i<fields.length; i++) {
      var field = fields[i];
      var searchCriterion = field.getSearchCriterion(intraOperator);
      if (searchCriterion) {
        searchCriterion = "(" + searchCriterion + ")";
        Query += Query?" " + interOperator + " ":"";
        Query+=searchCriterion;
      }
    }
    return Query;

  }

  /**
   * Make a search criteria from one record and a couple of field.<br/>
   * <u>SQL sample</u> <br/>
   * (UPPER(USERCODE) = UPPER('test')) AND (UPPER(PASSWORD) = UPPER('test2')) <br/>
   * AND (UPPER(LASTNAME) = UPPER('test3')) AND (UPPER(FIRSTNAME) = UPPER('test4'))
   *
   * <u>FT sample</u> <br/>
   * ((USERCODE:[test1 TO test2]))
   *
   *
   * @param {String} intraOperator    an inter operator (OR, AND ...)
   * @param {String} operator
   * @param {ESField} field             'from' field
   * @param {ESField} fieldTo           'to' field
   * @param {boolean} isGroup         true/false if you want/don't want to search
   *                                  on field group
   *
   * @return  a search query string for FTSearch and GetRecords servlets
   * @type String
   */
  Record.prototype.getSearchCriteria= function(intraOperator, operator,  field, fieldTo, isGroup) {
    var searchCriteria =""

    var fields = null;
    if (isGroup) {
      fields = this.getFieldsFromGroup(field.getGroup());
    }
    else {
      fields=new Array();
      fields[0] = field;

    }
    for (var i=0; i<fields.length; i++) {
      var fld = fields[i];
      if (isGroup) {
        fld.copy(field);
      }
      var searchCriterion = ESField.getIntervalCriterion(fld, fieldTo, intraOperator , operator);

      if (searchCriterion) {
        searchCriterion = "(" + searchCriterion + ")";
        searchCriteria += searchCriteria?" " + "OR" + " ":"";
        searchCriteria+=searchCriterion;
      }
    }
    return searchCriteria;

  }


  /**
   * Save moddifications of one record if it's necessary.
   * You must implement record_autoSave(record)
   *
   * @return  true/false, the result of record_autoSave (true by default)
   * @type boolean
   */
  Record.prototype.autoSave = function() {
    var bRet = true;
    try {
      bRet = record_autoSave(this);
    }
    catch (e) {}
    return bRet;
  }


  /**
   * Update record; Get all modified fields and send XmlHttp request to Modify
   * servlet.
   *
   * @param {function} doAfterUpdateOK
   * @param {function} doAfterUpdateKO
   *
   * @return  true/false if the modification is efective or not
   * @type boolean
   */
  Record.prototype.update = function(doAfterUpdateOK, doAfterUpdateKO) {
    try {
	    if (this.inprocessing == false) {
	      this.inprocessing = true;
	       return this.sendModify(doAfterUpdateOK, doAfterUpdateKO);
	    }
    }
    finally {
      this.inprocessing = false;
    }

  }

  /**
   * Insert record; Get all non null fields and send XmlHttp request to Modify
   * servlet.
   *
   * @param {function} doAfterInsertOK
   * @param {function} doAfterInsertKO
   *
   * @return  true/false if the modification is efective or not
   * @type boolean
   */
  Record.prototype.insert = function(doAfterInsertOK, doAfterInsertKO) {
    try {
	    if (this.inprocessing == false) {
	      this.inprocessing = true;
	      return this.sendModify(doAfterInsertOK, doAfterInsertKO);
	    }
    }
    finally {
      this.inprocessing = false;
    }
  }
  /**
   * Enlever les espaces et les retours charriots
   */
  function trim(str){
     var sReturn;
     sReturn = str;
     sReturn = sReturn.replace(/^\s*|\s*$/g,"");
     sReturn = sReturn.replace(/\r*|\n*$/g,"");
     return sReturn;
  }


  /**
   * @private
   */
  Record.prototype.sendModify = function(doAfterOK, doAfterKO) {

    var useXmlHttp = RECORD.getAttribute('useXmlHttpForUpdate');
    if (useXmlHttp == 'no') {
      return this.sendModifyUsingPost(doAfterOK, doAfterKO);
    }

    var bRet = false;
    var key = null;

    var xmlModify = this.getXMLModify();
    var xmlHttp = XmlHttp.create();

    var servlet="Modify?";

    xmlHttp.open('POST', servlet + 'DBName='+ this.getDBName() + '&Mode=' + this.getMode() +'&TableName=' + this.getTableName() , false);
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send(xmlModify);
    //alert(document.forms.send.xmldata.value);
    var responseText = xmlHttp.responseText;
    //alert(responseText)
    if (responseText.substr(0, 2) == 'OK' || responseText.substr(0, 6) == 'NewKey') {
      if (responseText.substr(0, 6) == 'NewKey') {
        key = responseText.substr(7);
        this.setKey(trim(key));
      }
      try {
        bRet = true;
        doAfterOK(this);
      }
      catch (e) {}
    }
    else {
      try {
      doAfterKO(responseText);
      }
      catch (e) {}
    }
    return bRet;
  }

  /**
   * @private
   */
  Record.prototype.sendModifyUsingPost = function(doAfterOK, doAfterKO) {
    var bRet = false;
    var key = null;

    var sendForm = this.getSendForm();
    sendForm.DBName.value = this.getDBName();
    sendForm.TableName.value = this.getTableName();
    sendForm.Mode.value = this.getMode();
	sendForm.xmldata.value = this.getXMLModify();
	sendForm.redirect.value= 'none';
	this.doAfterOKFunc = doAfterOK;
	this.doAfterKOFunc = doAfterKO;
	sendForm.submit();

    return bRet;
  }

   /**
   * @private
   */
  Record.prototype.getSendForm = function() {
    var sendForm = document.getElementById('sendForm');
    if (sendForm == null) {

      var div = document.createElement('div');
      div.innerHTML = "<iframe frameborder='0' width='0' height='0' id='hiddenFrame' name='hiddenFrame' onload='window.getRecord().iframeOnLoad()'></iframe>";
      document.body.appendChild(div);
      var ifr = document.getElementById("hiddenFrame");
      ifr.setAttribute('style', 'width:0px; height:0px; border:0px;');

      sendForm = document.createElement('FORM');
      document.body.appendChild(sendForm);
      sendForm.setAttribute('method', 'post');
      sendForm.setAttribute('action', 'Modify');
      sendForm.setAttribute('target', 'hiddenFrame');
      sendForm.appendChild(this.createHiddenInput('DBName', 'DBName'));
      sendForm.appendChild(this.createHiddenInput('TableName', 'TableName'));
      sendForm.appendChild(this.createHiddenInput('Mode', 'Mode'));
      sendForm.appendChild(this.createHiddenInput('redirect', 'redirect'));
      sendForm.appendChild(this.createHiddenInput('xmldata', 'xmlrpc'));
    }
    return sendForm;
  }

  /**
   * @private
   */
  Record.prototype.createHiddenInput = function(id, name) {
    var elt = document.createElement('INPUT');
    elt.type = 'hidden';
    elt.id = id;
    elt.name = name;
    return elt;
  }

  /**
   * @private
   */
  Record.prototype.iframeOnLoad = function () {
    var responseText = document.getElementById("hiddenFrame").contentWindow.document.body.innerHTML;
    // alert(responseText);
    if (responseText.substr(0, 2) == 'OK' || responseText.substr(0, 6) == 'NewKey') {
      if (responseText.substr(0, 6) == 'NewKey') {
        key = responseText.substr(7);
        this.setKey(trim(key));
      }
      try {
        bRet = true;
        this.doAfterOKFunc(this);
      }
      catch (e) {}
    }
    else {
      try {
      this.doAfterKOFunc(responseText);
      }
      catch (e) {}
    }
  }


   /**
   * Copy one record.
   * You must implement record_copy(record, form, formSave)
   *
   * @param form
   * @param formSave
   */
  Record.prototype.copy = function(form, formSave) {
    try {
      record_copy(this, form, formSave);
    }
    catch (e) {}
  }

  /**
   * Paste one record.
   * You must implement record_paste(record, form)
   *
   * @param form
   */
  Record.prototype.paste = function(form) {
    try {
      record_paste(this, form);
    }
    catch (e) {}
  }

  /**
   * @private
   */
  Record.prototype.getXMLModify = function() {
    var xml='';
    var key = "";
    var fields;
    if (this.getMode() == Record.MODE_UPDATE) {
      key =  this.getCleanKey();
      fields =  this.getModifiedFields(true);
    }
    else {
      fields =  this.getNonEmptyFields(true);
    }

    if(self.record_onSave) {
      record_onSave(this);
    }

    var xmlLink = this.getXMLLink();

    xml += this.getXmlPrcHeader(this.getMode()+ "DATA")
    if (xmlLink) {
        xml += '  <record UniqueKeyValue="' + key + '" XmlLink="yes">\n';
        xml += '<fields>\n';
    } else {
        xml += '  <record UniqueKeyValue="' + key + '">\n';
    }

    for (var i=0; i<fields.length; i++) {
      var field =  fields[i];
      xml+= '    <' + field.getName() + '>' + field.getXMLValue() + '</' + field.getName() + '>\n';
    }

    if (xmlLink) {
        xml+='</fields>\n';
    }
    xml += xmlLink;

    xml += '   </record>'

    xml += this.getXmlPrcFooter();
    return xml;
  }


  Record.prototype.getXMLLink = function() {
    var xml = "";

    var fields = this.getAllFields();
    for (var i=0; i<fields.length; i++) {
      var field = fields[i];
      var control =  field.getControl(ControlDetails);
      if (control) {
        xml += control.getXMLLink(field);
        this.hasXMLLink = true;
      }

    }
    return xml;
  }

  /**
   * Determine if record is modified.
   * A record is considered as 'modified' if there at least one modified field
   *
   * @return  true/false if record is/is not modified
   * @type boolean
   *
   * @see #getModifiedFields
   */
  Record.prototype.isModified = function() {
    return this.getModifiedFields().length>0;
  }

  /**
   * @private
   */
  Record.prototype.getXmlPrcHeader = function(mode) {
    var xml = '<?xml version="1.0"?>\n';
    xml += '<methodCall>\n';
    xml += '<methodName>' + mode + '</methodName>\n';
    xml += '  <' + 'params>\n';
    xml += '    <param>\n';
    xml += '      <value>\n';
    xml += '      <struct>\n';
    xml += '        <member>\n';
    xml += '          <name>Data</name>\n';
    xml += '          <value><string><![CDATA[\n';
    xml += '<' + this.getTableName() + '>\n'

    return xml;
  }


  /**
   * @private
   */
	Record.prototype.getXmlPrcFooter = function() {
    var xml = '\n</' + this.getTableName() + '>\n'

    xml += '          ]]></string></value>\n';
    xml += '        </member>\n';
    xml += '        <member>\n';
    xml += '          <name>TableName</name>\n';
    xml += '	        <value><string>' + this.getTableName() + '</string></value>\n';
    xml += '        </member>\n';

    xml += '        <member>\n';
    xml += '          <name>DBName</name>\n';
    xml += '          <value><string>' + this.getDBName() + '</string></value>\n';
    xml += '        </member>\n';

	if (this.getProfileURI() != null && this.getProfileURI() != "") {
      xml += '        <member>\n';
      xml += '          <name>ProfileURI</name>\n';
      xml += '          <value><string>' + this.getProfileURI() + '</string></value>\n';
      xml += '        </member>\n';
    }

	if (this.getProfileContext() != null && this.getProfileContext() != "") {
      xml += '        <member>\n';
      xml += '          <name>ProfileContext</name>\n';
      xml += '          <value><string>' + this.getProfileContext() + '</string></value>\n';
      xml += '        </member>\n';
    }

    xml += '      </struct>\n';
    xml += '	    </value>\n';
    xml += '    </param>\n';
    xml += '  </params>\n';
    xml += '</methodCall>';

    return xml;
  }


Record.prototype.reset = function(){
 var fields=this.getAllFields();
 for (var i=0; i<fields.length; i++) {
     	fields[i].reset();
   }
}






ESField.compOrder = function(f1, f2) {
 var result=0;
  try{
   result=f1.getOrder() - f2.getOrder()
  }
  catch(e){

  }
  return result;
}


function ESField() {
  /**
   * @private
   */
  this.id = null;

  /**
   * @private
   */
  this.order=null;
  /**
   * @private
   */
  this.obj=null;

  /**
   * @private
   */
  this.name = null;

  /**
   * @private
   */
  this.desc = null;

  /**
   * @private
   */
  this.type = null;

  /**
   * @private
   */
  this.sqlType = null;

  /**
   * @private
   */
  this.sqlSize = null;

  /**
   * @private
   */
  this.group = null;

  /**
   * @private
   */
  this.realObj=null;

  /**
   * @private
   */
  this.visibleObj=null;

  /**
   * @private
   */
  this.record=null;

  /**
   * @private
   */
  this.controlList= null;

  /**
   * @private
   */
  this.initialValue = null;

  /**
   * @private
   */
  this.isLabel = false;

  /**
   * @private
   */
  this.enabled = true;

  /**
   * @private
   */
  this.readOnly = false;

  /**
   * @private
   */
  this.mandatory = null;


  /**
   * @private
   */
  this.currentControl = null;
}

  /**
   * Constant for String type
   * @type String
   */
  ESField.TYPE_STRING = "String";

  /**
   * Constant for Numeric type
   * @type String
   */
  ESField.TYPE_NUMERIC = "Numeric";

  /**
   * Constant for Date type
   * @type String
   */
  ESField.TYPE_DATE = "Date";
  /**
   * Constant for Date type
   * @type String
   */
  ESField.TYPE_DATETIME = "Date/Time";

  /**
   * private
   */
  ESField.prototype.init = function(record, obj) {
    this.id =  obj.id;
    if (obj) {
      this.record = record;
      this.obj = obj;
      this.doBeforeInitValue();

      this.initialValue = this.getRealValue();

    }
  }
  /**
   * Determine if field need UPPER in WHERE SQL
   *
   * @return true/false if field need UPPER in WHERE SQL
   * @type boolean
   * @see ControlGeneric#isUpper
   *
   */
  ESField.prototype.isUpper = function() {
    var isUpper = true;
    var controllist = this.getControlList();
    for(var i=0; i<controllist.length && isUpper; i++) {
    	isUpper = controllist[i].isUpper();
    }
    return isUpper;
  }


  /**
   * Determine if field is enabled
   *
   * @return true/false if field is enabled/disabled
   * @type boolean
   * @see #setEnabled
   *
   */
  ESField.prototype.isEnabled = function() {
    return this.enabled;
  }
  /**
   * Enable or disable field.
   *
   * @param {boolean}isEnabled true/false if you want enable/disable field
   * @see #isEnabled
   */
  ESField.prototype.setEnabled = function(isEnabled) {
     this.enabled = isEnabled;
     this.getRealObj().disabled = !isEnabled;
     var visibleobj = this.getVisibleObj();
     if (visibleobj) {
       visibleobj.disabled = !isEnabled;
     }
  }

  /**
   * Determine if field is readonly
   *
   * @return true if field is readonly, false otherwise
   * @type boolean
   * @see #setReadOnly
   *
   */
  ESField.prototype.isReadOnly = function() {
    return this.readOnly;
  }
  /**
   * Set field as read only or modifiable
   *
   * @param {boolean}isReadOnly true/false if you want set field as read only or not
   * @see #isReadOnly
   */
  ESField.prototype.setReadOnly = function(isReadOnly) {
     this.readOnly = isReadOnly;
     this.getRealObj().readOnly = isReadOnly;
     var visibleobj = this.getVisibleObj();
     if (visibleobj) {
       visibleobj.readOnly = readOnly;
     }
  }




  /**
   * private
   */
  ESField.prototype.doBeforeInitValue = function() {
    if (!this.getAttribute("isAlreadyLoaded")) {
      var record =this.getRecord();
      var  mode = record.getMode();
      if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
        var realObj = this.getRealObj();
        if(realObj.tagName == "SELECT") {
          var options = realObj.options;
          var firstOption = options[0];
          if (firstOption.value != "") {
            var emptyOption = new Option("","");
            realObj.insertBefore(emptyOption,firstOption);
            realObj.options[0].selected="true";
          }
          if (mode == Record.MODE_SEARCH_FT) {
            for (var i=1; i<options.length; i++) {
               options[i].value =  '"' + options[i].value + '"';
            }
          }
        }
      }
      if (mode != Record.MODE_SEARCH_FT) {
         var visibleObj = this.getVisibleObj();
         if (visibleObj) {
          visibleObj.readOnly=true;
         }
      }
      this.setAttribute("isAlreadyLoaded", "true");
    }
  }

  /**
   * Get the current mode.
   * If mode is not defined, get record mode
   *
   * @see Record#getMode
   *
   * @return the current mode
   * @type String
   */
  ESField.prototype.getMode = function() {
    var mode = this.mode;
    if (!mode) {
      mode = this.getRecord().getMode();
    }
    return mode;
  }


  /**
   * Get the value of one custom attribute.
   *
   * @param {String} attributeName  the attribute name
   *
   * @return  the custom attribute value, null if the custom attribute doesn't exist
   * @type String
   */
  ESField.prototype.getAttribute = function(attributeName) {
    return this.obj.getAttribute('csATTRIBUTE_' + attributeName);
  }

  /**
   * Set a custom attribute.
   *
   * @param {String} attributeName   the attribute name
   * @param {String} attributeValue  the attribute value
   */
  ESField.prototype.setAttribute = function(attributeName, attributeValue) {
    this.obj.setAttribute('csATTRIBUTE_' + attributeName , attributeValue);
  }

  /**
   * Get the field identifiant.
   * A field Identifaint looks like RecordID.Findex (index between 1 to n)
   *
   * @return  the field identifiant
   * @type String
   */
  ESField.prototype.getId = function() {
    return this.id;
  }


  /**
   * private
   */
  ESField.getUpdateGlobalCriterion = function(fieldSearch, fieldReplace, command) {
    var xml = "<Update>\n";
    xml += "  <Field>" + fieldSearch.getName() + "</Field>\n";
    xml += "  <Command>" + command + "</Command>\n";
    xml += "  <SearchValue>" + fieldSearch.getRealValue() + "</SearchValue>\n";
    xml += "  <ReplaceValue>" + fieldReplace.getRealValue() + "</ReplaceValue>\n";
    xml += "</Update>\n";
    return xml;
  }

  /**
   * Get an ESField object from id.
   *
   * @param {String} fieldId    a field identifiant
   *
   * @return a field
   * @type ESField
   */
  ESField.getFromId = function(fieldId){
    var field = null
    if (fieldId) {
      var idx = fieldId.lastIndexOf('.');
      var recordId = fieldId.substr(0, idx);
      var fieldIndex = fieldId.substr(idx+2);
      var record = Record.getFromId(recordId);
      if (record && fieldIndex) {
        field = record.getFieldFromIndex(fieldIndex);
      }
    }
    return field;
  }


  /**
   * Get an non existing field. This field has been add after record loading.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) wich represents
   *                            a field
   *
   * @return a field
   * @type ESField
   */
  ESField.getAddOnField = function(obj){
    var field = null
    var fieldId = obj.id;
    if (fieldId) {
      var idx = fieldId.lastIndexOf('.');
      var recordId = fieldId.substr(0, idx);
      var fieldIndex = fieldId.substr(idx+2);
      var record = Record.getFromId(recordId);
      if (record && fieldIndex) {
        field = new ESField();
        field.init(record, obj);
      }
    }

    return field;
  }






   /**
   * Get a field from one HTML Element.
   * It's a recursive method which search field from parent Node.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) wich represents
   *                            a field
   *
   * @return a field or null if it's not found
   * @type ESField
   */
  ESField.getFromObj = function(obj){
    var field = null;
    field = ESField.getFromId(obj.id);
    if (!field) {
      field = ESField.getAddOnField(obj)
    }
    var parent = obj.parentNode;
    if (parent  && !field) {
      field = this.getFromObj(parent);
    }
    return field;
  }






  /**
   * Get the field visible date format.
   * This format is defined by <b>VisibleFormat</b> control parameter.
   * If this visible date format is not overload, return the record visible date
   * format.
   * @see Record#getVisibleDateFormat
   *
   * @return    the field visible date format
   * @type String
   */
  ESField.prototype.getVisibleDateFormat = function() {
    var visibleFormat = null;
    var control = this.getControl();

    if (control && control instanceof ControlDate) {
      visibleFormat = control.getParam("VisibleFormat");
    }
    if (!visibleFormat) {
      visibleFormat = this.getRecord().getVisibleDateFormat();
    }
    return visibleFormat;
  }

  /**
   * Get the field internal date format.
   * This format is defined by <b>InternalFormat</b> control parameter.
   * If this internal date format is not overload, return the record internal
   * date format.
   * @see Record#getInternalDateFormat
   *
   * @return    the field internal date format
   * @type String
   */
  ESField.prototype.getInternalDateFormat = function() {
    var internalFormat = null;
    var control = this.getControl();

    if (control && control instanceof ControlDate) {
      internalFormat = control.getParam("InternalFormat");
    }
    if (!internalFormat) {
      internalFormat = this.getRecord().getInternalDateFormat();
    }
    return internalFormat;
  }


  /**
   * Get the parent record.
   *
   * @return the parent record
   * @type Record
   */
  ESField.prototype.getRecord = function() {
    return this.record;
  }

  /**
   * Get the HTML Element wich represents the field.
   *
   * @return  a DOM Element
   * @type DOM Element
   */
  ESField.prototype.getObj = function() {
    return this.obj;
  }

  /**
   * Determine if field is multivalued.
   * This property is defined by csMulti attribute (checked/unchecked).
   *
   * @return  true/false if field is multi/mono valued
   * @type boolean
   */
  ESField.prototype.isMulti = function() {
    var bRet = false;
    var multi = this.getObj().getAttribute('csMulti');
    if (multi == "checked") {
      bRet=true;
    }
    return bRet;
  }

  /**
   * Get the field name.
   * This name is defined by <b>csName</b> attribute
   *
   * @return  the field name (unique for one record)
   * @type String
   */
  ESField.prototype.getName = function() {
    if (this.name == null) {
      this.name = this.getObj().getAttribute('csName');
    }
    return this.name;
  }

  /**
   * Get the order description.
   * This order is defined by <b>csOrder</b> attribute
   *
   * @return  the field order
   * @type String
   */

  ESField.prototype.getOrder = function() {
    if (this.order == null) {
      var orderValue=this.getObj().getAttribute('csOrder');
      if(orderValue==null){
       return 0;
      }
      this.order = parseInt(this.getObj().getAttribute('csOrder'));
    }

    return this.order;
  }

  /**
   * Get the field description.
   * This description is defined by <b>csDesc</b> attribute
   *
   * @return  the field description
   * @type String
   */
  ESField.prototype.getDesc = function() {
    if (this.desc == null) {
      this.desc = this.getObj().getAttribute('csDesc');
    }
    return this.desc;
  }

  /**
   * Get the field type.
   * This type is defined by <b>csType</b> attribute
   *
   * @return  the field type
   * @type String
   */
  ESField.prototype.getType = function() {
    if (this.type == null) {
      this.type = this.getObj().getAttribute('csType');
    }
    return this.type;
  }

  /**
   * Get the SQL field type.
   * This type is defined by <b>csSqlType</b> attribute
   *
   * @return  the SQL field type
   * @type String
   */
  ESField.prototype.getSqlType = function() {
    if (this.sqlType == null) {
      this.sqlType = this.getObj().getAttribute('csSqlType');
    }
    return this.sqlType;
  }

  /**
   * Get the SQL field size.
   * This type is defined by <b>csSqlSize</b> attribute
   *
   * @return  the SQL field size
   * @type String
   */
  ESField.prototype.getSqlSize = function() {
    if (this.sqlSize == null) {
      this.sqlSize = this.getObj().getAttribute('csSqlSize');
    }
    return this.sqlSize;
  }

  /**
   * Get the field group.
   * This group is defined by <b>csGroup</b> attribute
   *
   * @return  the field group
   * @type String
   */
  ESField.prototype.getGroup = function() {
    if (this.group == null) {
      this.group = this.getObj().getAttribute('csGroup');
    }
    return this.group;
  }

  /**
   * Get the field separator.
   * This group is defined by <b>csSep</b> attribute; By deafult '/'
   *
   * @return  the field separator
   * @type String
   */
  ESField.prototype.getSeparator = function() {
    var separator = null;
    var obj = this.getObj();
    if (obj) {
      var separator = obj.getAttribute('csSep');
    }
    if (!separator) {
        separator='/';
    }
    return separator;
  }

  /**
   * private
   */
  ESField.getIntervalCriterion = function(field, fieldTo, intraOperator , operator) {
    var searchCriterion = "";
    if (operator != "[]" && operator != "{}") {
      searchCriterion = field.getSearchCriterion(intraOperator , operator);
    }
    else {
      var values = field.getRealValues(true);
      if (values.length==0) {
        values = field.getVisibleValues(true);
      }
      var valuesTo = fieldTo.getRealValues(true);
      if (valuesTo.length==0) {
        valuesTo = fieldTo.getVisibleValues(true);
      }

      for (var i=0; i<values.length; i++) {
        var value = values[i];
        var valueTo = valuesTo[i];
        if (value && valueTo) {
          searchCriterion += searchCriterion?" " + intraOperator + " ":"";
          searchCriterion += field.getName() 
          	+ ":" + operator.substr(0,1) 
          	+ field.getSearchValue(value, Record.MODE_SEARCH_FT, operator)
          	+ " TO " + fieldTo.getSearchValue(valueTo, Record.MODE_SEARCH_FT, operator) + operator.substr(1,1);
        }
        else {
          break;
        }
      }
    }
    return searchCriterion;
  }

  /**
   * private
   */
  ESField.prototype.getSearchCriterion = function(intraOperator, operator) {
    var searchCriterion = "";
    if (this.getMode() == Record.MODE_SEARCH_FT) {
      searchCriterion = this.getFTCriterion(intraOperator, operator);
    }
    else {
      searchCriterion = this.getSQLCriterion(intraOperator, operator);
    }
    return searchCriterion;
  }


  function isNumeric(value) {
    var validChars = "0123456789.,";
    var signChars = "+-";
    var isNumber=false;
    //11 : One sign character + 10 validChars (HSQLDB)
    if (value && value.length<=11) {
      var character;
      isNumber=true;
      for (i = 0; i < value.length; i++) {
        character = value.charAt(i);
        if (validChars.indexOf(character) == -1) {
           if(i!=0 || signChars.indexOf(character) == -1) {
             isNumber=false;
             break;
           }
        }
      }
    }
    return isNumber;
  }


  /**
   * private
   */
  ESField.prototype.getSQLCriterion = function(intraOperator, operator) {
    var searchCriterion ="";
    var values = this.getRealValues();
    if (values.length==0) {
      values = this.getVisibleValues();
    }
    if(!operator) {
      operator = "=";
    }
    if (operator == "IS NULL" || operator == "IS NOT NULL") {
      searchCriterion = this.getOneSQLCriterion(operator, value);
    }
    else {

      for (var i=0; i<values.length; i++) {
        var value = values[i];

        if (value!="" && value.length>0) {
          var fieldType = this.getType();

          //we must ignore numeric fields, otherwise thre is sql exception
          if (fieldType != ESField.TYPE_NUMERIC || isNumeric(value)) {
            var searchOneCriterion = this.getOneSQLCriterion(operator, value);
            if (searchOneCriterion) {
              searchCriterion += searchCriterion?" " + intraOperator + " ":"";
              searchCriterion += searchOneCriterion;
            }
          }
        }
      }
    }
    return searchCriterion;
  }

  /**
   * private
   */
  ESField.prototype.getFTCriterion = function(intraOperator, operator) {
    var searchCriterion ="";
    var  values = this.getRealValues(true);
    if (values.length==0) {
      values = this.getVisibleValues(true);
    }
    //alert(values);
    if(!operator) {
      operator = ":";
    }
    if (values) {
      for (var i=0; i<values.length; i++) {
        var value = values[i];
        if (value) {
          searchCriterion += searchCriterion?" " + intraOperator + " ":"";
          searchCriterion += this.getName() + operator + "(" + this.getSearchValue(value, Record.MODE_SEARCH_FT, operator) + ")";
        }
      }
    }
    return searchCriterion;
  }

  /**
   * private
   */
  ESField.prototype.getOneSQLCriterion = function(operator, value, isGroup) {
    var searchOneCriterion = "";
    if (operator == "IS NULL" || operator == "IS NOT NULL") {
      searchOneCriterion += this.getName() + " " + operator;
    }
    else if (this.isDate()) {
      var visibleFormat=this.getVisibleDateFormat();
      var date = getDateFromFormat(value , visibleFormat);
      if (date) {
        var dateFrom = new Date(date);
        var searchFrom = formatDate(dateFrom,"yyyy-MM-dd");
        if (operator == "=") {
          var dateTo = new Date(date);
          dateTo.setDate(dateTo.getDate()+1);
          var searchTo = formatDate(dateTo,"yyyy-MM-dd");
          searchOneCriterion +=  this.getName() + ">={d '" + searchFrom + "'}";
          searchOneCriterion +=  " AND " + this.getName() + "<{d '" + searchTo + "'}";
        }
        else {
          searchOneCriterion += this.getName();
          searchOneCriterion += " " + operator + " ";
          searchOneCriterion += "{d '" + searchFrom + "'} ";
        }
      }
      else {
        searchOneCriterion += this.getName();
        searchOneCriterion += " LIKE ";
        searchOneCriterion += "'" + value + "'";
      }
    }

    else if (this.getControl() instanceof ControlDate) {
        
        var visibleFormat=this.getVisibleDateFormat();
        var date = getDateFromFormat(value , visibleFormat);
        if (operator == "="  && date) {
             
             var dateFrom = new Date(date);
             
             var searchFrom = this.getSearchValue(value, Record.MODE_SEARCH_SQL,">="); 
             
             var dateTo = new Date(date);
             dateTo.setDate(dateTo.getDate()+1);
             
             
             var searchTo = this.getSearchValue(formatDate(dateTo,this.getVisibleDateFormat()), Record.MODE_SEARCH_SQL,"<"); 
             
             
             searchOneCriterion +=  this.getName() + ">= '" + searchFrom + "'";
             searchOneCriterion +=  " AND " + this.getName() + "< '" + searchTo + "'";
        }
        else {
            value = this.getSearchValue(value, Record.MODE_SEARCH_SQL,operator); 
            searchOneCriterion += this.getName() +  " " + operator + " '" + value + "'";
        }
    }

    // General case
    else {
      value = this.getSearchValue(value, Record.MODE_SEARCH_SQL,operator);
      
      if (this.isMulti() && value && value != "%") {
        var operation = (operator == "!=")?" AND ":" OR ";
        searchOneCriterion = "("
         + this.getSQLCrit(operator , value +  this.getSeparator() + "%") + operation
         + this.getSQLCrit(operator , "%" + this.getSeparator() + value + this.getSeparator() + "%") + operation
         + this.getSQLCrit(operator , "%" + this.getSeparator() + value ) + operation
         + this.getSQLCrit(operator , value, "UPPER") + ")";
      }
      else {
        searchOneCriterion = this.getSQLCrit(operator , value);
      }
    }
    return searchOneCriterion;
  }

  /**
   * private
   */
  ESField.prototype.getSQLCrit = function (operator, value, operation) {
    var criteria = "";

    var sqlType = this.getSqlType();
    if (value.indexOf('%')>-1 || sqlType == "TEXT" || sqlType == "NTEXT") {
      if(operator == "=") {
        operator = "LIKE"
      }
      else if(operator == "!="){
        operator = "NOT LIKE"
      }
    }
    if(this.getType() == "Numeric") {
      criteria += this.getName() +  " " + operator + " " + value;
    }
    else {
      var isupper = this.isUpper();
      if(isupper) {
       criteria += "UPPER(" + this.getName() + ")";
       criteria += " " + operator + " ";
       criteria += "UPPER('" + value + "')";
      }
      else {
      	criteria += this.getName() +  " " + operator + " '" + value + "'";
      }
    }
    return criteria;
  }

  /**
   * private
   */
  ESField.prototype.getSearchValue = function(value, mode, operator) {
    var searchValue = value;
    if (value) {
      var control = this.getControl();
      if (control) {
        searchValue = control.getSearchValue(this, value, operator)
      }
      if (mode == Record.MODE_SEARCH_SQL) {
        searchValue = searchValue.replace(/'/g, "''");
      }
    }
    return searchValue;
  }

  /**
   * Determine if field is mandatory
   * This property is defined by <b>csMandatory</b> attribute (checked/unchecked)
   *
   * @return  true/false if field is/is not mandatory
   * @type boolean
   * @see #setMandatory
   */
  ESField.prototype.isMandatory = function() {
    if (this.mandatory==null) {
      var mandatory = this.getObj().getAttribute('csMandatory');
      if (mandatory == "checked") {
        this.mandatory = true;
      }
      else {
        this.mandatory = false;
      }
    }
    return this.mandatory;
  }

  /**
   * Set the property mandataory
   *
   * @param  {boolean} mandatory  true/false if field is/is not mandatory
   * @see #isMandatory
   */
  ESField.prototype.setMandatory = function(mandatory) {
    this.mandatory = mandatory;
  }

  /**
   * Determine if field represents a date.
   * A field is considered as 'date' if its type is 'Date/Time' or it have date
   * control.
   *
   * @return  true/false if field is/is a date
   * @type boolean
   */
  ESField.prototype.isDate = function() {
    var bRet = false;
    var control = this.getControl();
    if (control  && control instanceof ControlDate || this.getType == "Date/Time") {
      bRet = true;
    }
    return bRet;
  }
  ESField.prototype.isDateType = function() {
    var bRet = false;
    if (this.getType() == ESField.TYPE_DATE || this.getType() == ESField.TYPE_DATETIME) {
      bRet = true;
    }
    return bRet;
  }

  /**
   * Determine if field is modified.
   * A field is considered as 'modified' if initial value is different of real value.
   *
   * @return  true/false if field is/is not modified
   * @type boolean
   */
  ESField.prototype.isModified = function() {
    var bRet=false;
    bRet = this.initialValue !=  this.getRealValue();
    return bRet;
  }

  /**
   * Set the real value.
   * Update HTML Element wich represents the field real value.
   *
   * @param {String}newValue  the new value to update
   */
  ESField.prototype.setRealValue = function(newValue) {
    var realObj = this.getRealObj();

    this.setValue(realObj, newValue);
  }

  /**
   * Set visible value.
   * Update HTML Element wich represents the field visible value.
   *
   * @param {String}newValue  the new value to update
   */
  ESField.prototype.setVisibleValue = function(newValue) {
    var visibleObj = this.getVisibleObj();
    this.setValue(visibleObj, newValue);
  }

  /**
   * Get the real value.
   * Get the value of HTML Element wich represents the field real value.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the real value
   * @type String
   * @see #getRealValues
   */
  ESField.prototype.getRealValue = function(isExpressionMode) {
       var realValues = this.getRealValues(isExpressionMode);
    var realValue = this.getValueFromArray(realValues, false)
    //alert(realValue);
    return realValue;
  }

  /**
   * Get an array of real values.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the real values
   * @type Array of String
   * @see #getRealValue
   */
  ESField.prototype.getRealValues = function(isExpressionMode) {
    var obj = this.getRealObj();
    var value = this.getValue(obj);
    var values = this.getValues (value, isExpressionMode);
    return values;
  }

  /**
   * Get an array of visible values.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible values
   * @type Array of String
   * @see #getVisbleValue
   */
  ESField.prototype.getVisibleValues = function(isExpressionMode) {
    var obj = this.getVisibleObj();
    var value = this.getValue(obj);
    var values = this.getValues (value, isExpressionMode);
    return values;
  }

  /**
   * @private
  */
  ESField.prototype.getValues = function(value, isExpressionMode) {
    var values = new Array();
    if (value) {
      if (this.isMulti()) {
        var values = value.split(this.getSeparator());
      }
      else {
        values[0] = value;
      }
    }
    if (!isExpressionMode && this.getMode() == Record.MODE_SEARCH_FT) {
      for (var i=0; i<values.length; i++) {
        if (values[i].charAt(0) == '"' && values[i].charAt(values[i].length-1) == '"') {
          values[i] = values[i].substring(1, values[i].length-1);
        }
      }
    }
    return values;
  }



  /**
   * Get the SQL value.
   * Get the realvalue and replace all "'" by "''".
   *
   * @return the SQL value
   * @type String
   * @see #getRealValues
   */
  ESField.prototype.getSQLValue = function() {
    var values = this.getRealValues();
    var sqlValue = this.getSQLValueFromArray(values);
    return sqlValue;
  }



  /**
   * Get the visible value.
   * Get the value of HTML Element wich represents the field visble value.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible value
   * @type String
   * @see #getVisbleValues
   */
  ESField.prototype.getVisibleValue = function(isExpressionMode) {
    var visibleValues = this.getVisibleValues(isExpressionMode);
    var visibleValue = this.getValueFromArray(visibleValues, false);
    //alert(visibleValue);
    return visibleValue;
  }

  /**
   * @private
  */
  ESField.prototype.getXMLValue = function() {
    var xmlvalue = "";
    if (this.isEnabled()) {
      xmlvalue = '[[[[[[' + this.getRealValue() + ']]]]]]';
      var control = this.getControl();
      if (control ){
        if (control instanceof ControlXML || control instanceof ControlHTML) {
              //xmlvalue = '[[[[[[' + xmlvalue + ']]]]]]'
        }
      }
    }
    else {
       var controlDefault = this.getControl(ControlDefault);
       if (controlDefault) {
         xmlvalue = controlDefault.getDefaultValue();
       }
    }
    return xmlvalue;
  }

  /**
   * @private
  */
  ESField.prototype.getValuesFromRecordSet = function(recordSetSrc, fieldNameSrc) {
    var realValues = new Array();
    var recordSrc = recordSetSrc.getNextRecordFromStartRecord(null, false);
    var i=0;
    while (recordSrc) {
      var fieldSrc = recordSrc.getField(fieldNameSrc);
      realValues[i++] = fieldSrc.getRealValue();
      recordSrc = recordSetSrc.getNextRecordFromStartRecord(recordSrc, false);
    }
    return realValues;
  }


  /**
   * @private
  */
  ESField.prototype.getSQLValueFromRecordSet = function(recordSetSrc, fieldNameSrc) {
    var values = this.getValuesFromRecordSet(recordSetSrc, fieldNameSrc);
    var sqlValue = this.getSQLValueFromArray(values);
    return sqlValue;
  }

  /**
   * @private
  */
   ESField.prototype.getRealValueFromRecordSet = function(recordSetSrc, fieldNameSrc) {
    var values = this.getValuesFromRecordSet(recordSetSrc, fieldNameSrc);
    var value = this.getValueFromArray(values);
    return value;
  }

  /**
   * @private
  */
  ESField.prototype.setValueFromRecordSet = function(recordSetSrc, fieldNameSrc, isExpressionMode) {
    var realValues = this.getValuesFromRecordSet(recordSetSrc, fieldNameSrc);
    this.setValueFromArray(realValues, isExpressionMode);
  }

  /**
   * @private
  */
  ESField.prototype.setValueFromRecord = function(recordSrc, fieldNameSrc, isExpressionMode) {
    var fieldValue = "";
    var fieldSrc = recordSrc.getField(fieldNameSrc);
    if(fieldSrc.isLabel){
       fieldValue = fieldSrc.getVisibleValue();
    }
    else {
       fieldValue = fieldSrc.getRealValue();
    }
    this.setValueFromString(fieldValue, isExpressionMode);
  }

  /**
   * @private
  */
  ESField.prototype.getValueFromArray = function(values, isExpressionMode) {
    var value = "";
    var separator = this.getSeparator();
    for (i=0; i<values.length; i++) {
      value+=value?separator:"";
      if (isExpressionMode) {
         value +=  '"' + values[i] + '"';
      }
      else {
         value +=  values[i];
      }
    }
    return value;
  }

  /**
   * @private
  */
  ESField.prototype.getSQLValueFromArray = function(values) {
    var sqlValue = "";
    for (var i=0; i<values.length; i++) {
      if (values[i]) {
        sqlValue+=sqlValue?" ,":""
        sqlValue+= "'" +  values[i].replace(/'/g, "''") + "'" ;
      }
    }
    return sqlValue;
  }

  /**
   * @private
  */
  ESField.prototype.setValueFromArray = function(values, isExpressionMode) {
    var value = this.getValueFromArray(values, isExpressionMode);
    if (this.isLabel){
      this.setVisibleValue(value)
    }
    else {
      this.setRealValue(value);
    }

  }

  /**
   * @private
  */
  ESField.prototype.setValueFromString = function(value, isExpressionMode) {
    var values = new Array();
    values[0] = value;
    this.setValueFromArray(values, isExpressionMode);
  }

  /**
   * @private
  */
  ESField.prototype.getValue = function(obj) {
    var value = "";
    if (obj) {
      switch (obj.tagName)
      {
        case "DIV":
          value = obj.innerHTML;
          break;
        case "SPAN":
          value = trim(obj.innerHTML);
          break;
        case "TEXTAREA":
          value =obj.value;
          break;
        case "TD":
          value =obj.innerHTML;
          break;
        case "IMG":
          value = obj.src;
          break;
        case "SELECT":
          var value = "";
          for (var i = 0 ; i < obj.options.length ; i++) {
            var option = obj.options[i];
            if (option.selected) {
              if (option.value) {
                if (value.length >0){
                  value+=this.getSeparator();
                }
                value+=option.value;
              }
            }
          }
          break;
        case "INPUT":
          value = this.getObjInputValue(obj);
          break;
        default :
          value = obj.value;
          break;
      }
    }
    return value;
  }

  /**
   * @private
  */
  ESField.prototype.setValue = function(obj, newValue) {
    if (obj) {
      switch (obj.tagName)
      {
        case "DIV":
          obj.innerHTML = newValue;
          break;
        case "TEXTAREA":
          obj.value = newValue;
          break;
        case "TD":
          obj.innerHTML = newValue;
          break;
        case "IMG":
          obj.src = newValue;
          break;
        case "SELECT":
          obj.value = newValue;
          for (var i = 0 ; i < obj.options.length ; i++) {
             var option = obj.options[i];
             if (newValue.indexOf (option.value) != -1) {
    	        option.selected = true;
	         }
          }
          break;
        case "INPUT":
          this.setObjInputValue(obj, newValue);
          break;
        default :
          obj.value = newValue;
          break;
      }
    }
  }

  /**
   * Copy fiel from fieldSrc.
   * Copy fieldSrc real and visible value.
   *
   * @param {ESField} fieldSrc  the field to copy
   *
   */
  ESField.prototype.copy = function(fieldSrc) {
    this.setRealValue(fieldSrc.getRealValue());
    this.setVisibleValue(fieldSrc.getVisibleValue());
  }


  /**
   * @private
  */
  ESField.prototype.getControlParamValue = function(paramName, defaultValue) {
    var paramValue = null;
    var control = this.getControl();
    if (control) {
      paramValue = control.getParam(paramName, defaultValue);
    }
    return paramValue;
  }

  /**
   * @private
  */
  ESField.prototype.getObjInputValue = function(obj) {
    var realValue = "";
    if (obj) {
      switch (obj.type)
      {
        case "text":
          realValue = obj.value;
          break;
        case "checkbox":
          var checkValue = this.getControlParamValue('checked', 'true');
          var uncheckValue = this.getControlParamValue('unchecked', 'false');
          if (obj.checked) {
            realValue = checkValue;
          }
          else {
            realValue = uncheckValue;
          }
          break;
        default :
          realValue = obj.value;
          break;
      }
    }
    return realValue;
  }

  /**
   * @private
  */
  ESField.prototype.setObjInputValue = function(obj, newValue) {
    if (obj) {
      switch (obj.type)
      {
        case "text":
          obj.value = newValue;
          break;
        case "checkbox":
          var checkValue = this.getControlParamValue('checked', 'true');
          var uncheckValue = this.getControlParamValue('unchecked', 'false');

          obj.checked = (newValue==checkValue);
          break;
        default :
          obj.value = newValue;
          break;
      }
    }
  }

  /**
   * Get the HTML Element wich represents the field real value.
   *
   * @return the real HTLM Element
   * @type DOM Element
   * @see #getRealValue
   */
  ESField.prototype.getRealObj = function() {
    if (!this.realObj) {
      this.searchObj(this.getObj());
    }
    if (!this.realObj) {
      this.realObj = this.getObj();
    }
    //alert(this.realObj.outerHTML);
    return this.realObj;
  }

  /**
   * Get the HTML Element wich represents the field visible value.
   *
   * @return the real HTLM Element
   * @type DOM Element
   * @see #getVisibleValue
   */
  ESField.prototype.getVisibleObj = function() {
    if (!this.visibleObj && !this.realObj) {
      this.searchObj(this.getObj());
    }
    //alert(this.visibleObj.outerHTML);
    return this.visibleObj;
  }

  /**
   * @private
  */
  ESField.prototype.searchObj = function(fatherNode) {
    var child = null;
    if (fatherNode) {
      child = fatherNode.firstChild;
    }
    while (child) {
      //alert(child.outerHTML);
      if (child.id == this.getName() + "_lbl") {
        this.visibleObj = child;
      }
      else if (child.id == this.getName() + "_real") {
        if (this.realObj) {
          this.visibleObj = this.realObj;
        }
        this.realObj = child;
      }
      else if (child.id == this.getName()) {
        if (!this.realObj){
          this.realObj = child;
        }
        else if (!this.visibleObj) {
          this.visibleObj = child;
        }
      }
      this.searchObj(child);
      child = child.nextSibling;
    }
  }

  /**
   * Get the HTML Element wich represents the field visible value, if it doesn't
   * exist get the HTML Element wich represents the field real value.
   *
   * @return the assistant HTLM Element
   * @type DOM Element
   */
  ESField.prototype.getAssistObj = function() {
    var obj = this.getVisibleObj();
    if (!obj) {
      obj = this.getRealObj()
    }
    return obj;
  }



  /**
   * Set values from its control.
   * Calls control.setValue and send event to all fields to alert this change.
   *
   * @param obj   object witch is used by control.setValue(field, obj)
   * @see ControlGeneric#setValue
   * @see #changeField
   */
  ESField.prototype.setControlValue = function(obj) {
    var control = this.getCurrentControl();
    if (control) {
      control.setValue(this, obj);
    }
    this.setCurrentControl(null);
    this.changeField();
  }



  /**
   * Send event towards  all fields to alert this change.
   * Calls control.onChangeField for each record fields
   *
   * @see ControlGeneric#onChangeField
   */
  ESField.prototype.changeField = function() {
    try {
      field_onchangeField(this);
    }
    catch (e) {}

    var fields = this.getRecord().getAllFields(ESField.compOrder);
    for (var i=0; i<fields.length; i++) {
      var field = fields[i];
      var controlList = field.getControlList();
      for (var j=0; j<controlList.length; j++) {
        controlList[j].onChangeField(fields[i], this);
      }
    }
  }


  /**
   * Display control assistant.
   * Calls control.display
   *
   * @see ControlGeneric#display
   */
  ESField.prototype.assist = function() {
    try {
    field_setCurrent(this);
    }
    catch  (e) {}
    var control = this.getControl();
    if (this.isEnabled() && !this.isReadOnly() && control) {
      this.setCurrentControl(control);
      control.display(this);
    }

  }

  /**
   * Display light control assistant.
   * Calls control.help
   *
   * @see ControlGeneric#help
   */
  ESField.prototype.help = function(obj) {
    try {
    //alert(this.getId());
    field_setCurrent(this);
    }
    catch  (e) {}
    if (this.isEnabled() && !this.isReadOnly()) {
        var control;
        if(!this.isMulti()){
          control = new ControlLink();
          control.initFromField(this);
          this.setCurrentControl(control);
          control.help(this);
        }
        else {
          control = this.getControl();
          if (control) {
            if (control instanceof ControlLink  || control instanceof ControlList) {
                this.setCurrentControl(control);
                control.help(this)
            }
          }
        }
    }
  }

  /**
   * Get control from its class.
   *
   * @see ESField#getControlList
   */
  ESField.prototype.getControl = function(controlClass) {
    var control = null;

    var controlList = this.getControlList();
    for (var i=0; i<controlList.length; i++) {
        if (!controlClass || controlList[i] instanceof controlClass) {
           control = controlList[i];
           break;
        }
    }
    return control
  }




  /**
   * Get control list.
   * Analyse csControl attribute and create control instances
   *
   * @see ControlFactory#getControl
   */
  ESField.prototype.getControlList = function() {
    if (!this.controlList) {
      var control = this.obj.getAttribute('csControl');
      this.controlList = ControlFactory.getControls(control);
    }
    return this.controlList;
  }


  /**
   * Get the currentControl control .
   *
   * @see #getControl
   */
  ESField.prototype.getCurrentControl = function() {
    return this.currentControl;
  }

  /**
   * Set the currentControl control.
   * @param {ControlGeneric} control     the current control
   *
   * @see #help
   * @see #assist
   */
  ESField.prototype.setCurrentControl = function(control) {
    this.currentControl = control;
  }

  /**
   * @private
  */
  ESField.prototype.checkControl = function() {
    var controlList = this.getControlList();
    for (var j=0; j<controlList.length; j++) {
        controlList[j].check(this);
    }
  }

  /**
   * @private
  */
  ESField.prototype.checkMandatory = function() {
    if (this.isMandatory()) {
      if (this.getRealValue().length == 0){
        throw "${tr.FillOutAllMandatoryFieldsPlease}" + " (" + this.getDesc() + ")";
      }
    }
  }

 /**
   * @private
  */
 ESField.prototype.checkNumeric = function() {
    if (this.getType()==ESField.TYPE_NUMERIC) {
      var realValue=this.getRealValue();
      if (realValue.length != 0 && !isNumeric(realValue)){
        throw "${tr.FieldMustBeNumeric}" + " (" + this.getDesc() + ")";
      }
    }
  }


  /**
   * @private
  */
  ESField.prototype.checkSize = function() {
    if (this.getRealObj().tagName == "TEXTAREA") {
      if(this.getSqlSize() > 0 && this.getSqlType() != "CLOB"){ //pour palier au probleme JDBC/HSQLDB SQL Size null
        if (this.getSqlSize() < this.getRealValue().length){
          throw "${tr.MaxLengthDescription} [" + this.getSqlSize() + "]" + " (" + this.getDesc() + ")";
        }
      }
    }
  }

  /**
   * Check field.
   * First check if fiel is mandatory, and if it's non null.
   * Second Call control.check.
   * If checking is not OK, calls  record_ErrorOnCheckField(field) which can be
   * implemented.
   *
   * @see ControlGeneric#check
   */
  ESField.prototype.check = function() {
    if (this && this.isEnabled()) {
      //alert(field.getName());
      try {
        this.checkControl();
        this.checkMandatory();
        this.checkNumeric();
        this.checkSize();
      }
      catch (e) {
        try {
        field_setError(this, true);
        }
        catch (ex) {}
        throw e;
      }
    }
  }

/**
 * reset fields from Its initialValue.
 *
 *
**/

 ESField.prototype.reset=function(){
   if(this.initialValue!=null){
     this.setRealValue(this.initialValue);
   }
  }

/**
 * set fields initial and real value
 *
**/

 ESField.prototype.setInitialValue=function(fieldValue){
   this.initialValue=fieldValue;
   this.setRealValue(fieldValue);
  }








//* ---------------------------------------------------------------------- */
/**
 * Setup ESFieldXML inheritance
 */


ESFieldXML.prototype = new ESField;
ESFieldXML.prototype.constructor = ESFieldXML;
ESFieldXML.superclass = ESField.prototype;

function ESFieldXML() {
  if (!XmlHttp) {
    document.write("<script type=\"text/javascript\" src=\"scripts/xmlextras.js\"></script>");
  }
}

ESFieldXML.prototype.init = function(record, fieldName) {
  this.record = record;
  this.name = fieldName;
  this.realValue = null;
  this.visibleValue = null;
  this.separator = null;
}

/**
   * Get an array of real values.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the real values
   * @type Array of String
   * @see #getRealValue
   */
  ESFieldXML.prototype.getRealValues = function(isExpressionMode) {
    this.load();
    var values = this.getValues (this.realValue, isExpressionMode);
    return values;
  }

  /**
   * Get an array of visible values.
   *
   * @param {boolean} isExpressionMode  true if you want enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible values
   * @type Array of String
   * @see #getVisbleValue
   */
  ESFieldXML.prototype.getVisibleValues = function(isExpressionMode) {
    this.load();
    var values = this.getValues (this.visibleValue, isExpressionMode);
    return values;
  }




  /**
   * @private
  */
  ESFieldXML.prototype.load = function() {
    if (this.realValue == null) {
      var url = "GetRecords?DBName=" + this.record.getDBName();
      url+="&TableName=" + this.record.getTableName();
      url+="&FieldList=" + this.getName();
      url+="&Keys="+this.record.getKey();
      url+="&Indicator=FieldList";
      url+="&LinkType=both";

      var xmlHttp = XmlHttp.create();
      xmlHttp.open('POST', url, false);
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.send(null);
//alert(xmlHttp.responseText)
      var doc = xmlHttp.responseXML;
      if (doc.documentElement) {
        var elts = doc.getElementsByTagName(this.getName());
        if (elts.length >0) {
          var keys = elts.item(0).getAttribute("keys");
          var nodeValue = "";
          if (elts.item(0).firstChild) {
            nodeValue = elts.item(0).firstChild.nodeValue;
          }
          if (keys) {
             this.realValue = keys;
          }
          else {
            this.realValue = nodeValue;
          }
          this.visibleValue = nodeValue;
          this.separator = elts.item(0).getAttribute("separ");
        }
      }
    }
  }






  /**
   * Get the field separator.
   * This group is defined by <b>separ</b> attribute; By default '/'
   *
   * @return  the field separator
   * @type String
   */
  ESFieldXML.prototype.getSeparator = function() {
    this.load();
    return this.separator;
  }

  /**
   * Determine if field is multivalued.
   * Return true if there's a separator.
   *
   * @return  true/false if field is multi/mono valued
   * @type boolean
   */
  ESFieldXML.prototype.isMulti = function() {
    var separator = this.getSeparator();
    return separator?true:false;;
  }







/**
 * Creates a new instance of ControlGeneric.
 *
 * @class This class is the control class reference.
 * All other control class must extend ControlGeneric.
 *
 * @param {String} controlValue  a string representing control parameters
 * @constructor
 */




function ControlGeneric(controlValue) {
   this.init(controlValue);
   this.params = null;
   this.controlType = null;
}

/**
 * Constant for javascript function in control parameters
 * @type String
 */
ControlGeneric.JAVASCRIPT_PREFIX='javascript.';

/**
 * @private
 */
ControlGeneric.prototype.init = function(controlValue) {
  this.controlValue = controlValue;
}

/**
 * @private
 */
ControlGeneric.prototype.setControlType = function(controlType) {
  this.controlType = controlType;
}


ControlGeneric.prototype.getDefaultControlType = function() {
}

ControlGeneric.prototype.getControlType = function() {
  var controlType =  this.controlType;
  if (!controlType) {
    controlType =this.getDefaultControlType();
  }
  return controlType;
}


/**
 * This method indicated the control priority
 * This method return 0 by default, but can be extended.
 *
 */
ControlGeneric.prototype.getRank = function() {
  return 0;
}


/**
 * This method is called when a record is create.
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlGeneric.prototype.onInitField = function(field) {
}


/**
 * This method is called when a field is modified.
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field         the associated field control
 * @param {ESField} changedField  the field which has been modified
 * @see ESField#setControlValue
 */
ControlGeneric.prototype.onChangeField = function(field, changedField) {
}


/**
 * @private
 */
/*ControlGeneric.prototype.isLoaded = function() {
  var bRet = false;
  for (var i in this.params) {
      bRet = true;
      break;
  }
  return bRet;
}
*/

/**
 * @private
 */
ControlGeneric.prototype.loadParams = function(paramName) {

  if (this.params == null) {
    this.params = new Array();
    if(this.controlValue) {
      var params=this.controlValue.split(';')
      //alert(params);
      for (var i=0; i<params.length; i++) {
        var param = params[i];
        var paramName_Value = param.split('=');

        var paramValue = "";
        if (paramName_Value.length==2) {
          paramValue = paramName_Value[1];
        }else{
         if(paramName_Value.length>2){ //= is part of values
         paramValue=paramName_Value[1];
         for(var j=2;j<paramName_Value.length;j++){
           paramValue+="="+paramName_Value[j];
          }
         }
        }
        this.params[paramName_Value[0]] = paramValue;
      }
    }
  }
}


/**
 * @deprecated
 */
ControlGeneric.prototype.getAllParams = function() {
  this.loadParams();
  var params = new Array();
  for (var i in this.params) {
      if (this.params[i] != null) {
            params.push(i);
      }
  }
  return params;
}

/**
 * Build an url with control parameters
 * <u>sample</u><br/>
 * param1=v1&amp;param2=v2&amp;param3=v3
 *
 * @return an url
 * @type String
 */
ControlGeneric.prototype.getURLParams = function() {
  var controlValue = this.controlValue;
  var urlParams = "";
  if (controlValue) {
    re = new RegExp(";", "g");
    urlParams = controlValue.replace(re, "&");
  }
  return urlParams;
}

/**
 * Get the value of one parameter
 *
 * @param {String} paramName      the prameter name
 * @param {String} defaultValue   the default value, null by default
 *
 * @return the pameter value if it exits, otherwise return defaultValue
 * @type String
 */
ControlGeneric.prototype.getParam = function(paramName, defaultValue) {
  this.loadParams();
  var paramValue = this.params[paramName];
  if ( arguments.length > 1 ) {
    if (defaultValue != null && !paramValue) {
      paramValue = defaultValue;
    }
  }
  return paramValue;
}

/**
 * Get an array from one multi value parameter
 *
 * @param {String} paramName      the prameter name
 *
 * @return an array containing all parameter values
 * @type Array
 */
ControlGeneric.prototype.getParamList = function(paramName) {
  this.loadParams();
  var paramList = null;
  var paramValue = this.params[paramName];
  if (paramValue) {
    paramList = paramValue.split(",");
  }
  return paramList;
}

/**
 * Set value from obj. This method is generally used by assistant.
 * This method set field real value by default, but can be extended.
 *
 * @param {ESField} field  the field to treat
 * @param {String} obj   the value to set
 *
 * @see ESField#setRealValue
 */
ControlGeneric.prototype.setValue = function(field, obj) {
  field.setRealValue(obj);
}

/**
 * This method is called when a field need assistance
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field  the field which need assistance
 * @see ESField#assist
 */
ControlGeneric.prototype.display = function(field) {
//  alert('ControlGeneric.prototype.display');
}

/**
 * This method is called when a field need control configuration
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field  the field which need control configuration
 */
ControlGeneric.prototype.configure = function(field) {
//  alert('ControlGeneric.prototype.display');
}


/**
 * This method is called when a record is updated or inserted
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field  the field to check its control
 * @see ESField#check
 */
ControlGeneric.prototype.check = function(field) {
  //alert('ControlGeneric.prototype.check');
}

/**
 * This method is called when a field need light control assistance
 * This method do nothing, but can be extended.
 *
 * @param {ESField} field  the field which need light assistance
 * @see ESField#help
 */
ControlGeneric.prototype.help = function(field) {
    this.display(field);
}


/**
 * This method there is a record serch
 * This method return value by default, but can be extended.
 *
 * @param {ESField} field   the field to get search value
 * @param {String} value  the search value criterion
 *
 * @see ESField#getSearchValue
 */
ControlGeneric.prototype.getSearchValue = function(field, value, operator) {
  return value;
}
/**
 * Determine if control contain IsUpper parameter
 *
 * @return true/false if control contain IsUpper
 * @type boolean
 * @see ControlGeneric#isUpper
 *
 */
ControlGeneric.prototype.isUpper = function() {
  var isUpper = true;
  if(this.getParam("IsUpper", "") == "no")  {
  	isUpper = false;
  }
  return isUpper;
}



ControlGeneric.prototype.toString = function() {
  return this.getControlType() + ":" + this.controlValue;
}


/**
 * Return a string representing all parameters name and value
 * example : DBName=dPortal;TableName=CSROLE;SrcFields=APPNAME,NAME;DestFields=APPNAME,ROLE_lbl;SearchField=NAME;ReturnField=DKEY;RelatedFields=ADMIN;
 *
 * @return the control value
 * @type String
 *
 */
ControlGeneric.prototype.getControlValue = function() {
  return this.controlValue;
}



/**
 * Get parameter value from its name. Analysing the parameter and repace by its evaluation.
 * example :
 * SearchField = javascript.ControlLink.getFilterCriterion('APPNAME','EQ', 'APPNAME', 'AND');
 * parseParameter("SearchField") = AND APPNAME = 'admin'
 *
 *
 * @param {String} paramName   a parameter name
 *
 * @return the contriol value
 * @type String
 *
 */
ControlGeneric.prototype.parseParameter=function(paramName){
  var result = "";

  var paramValue=this.getParam(paramName);

  if(paramValue!= null && paramValue.length>0){
    var strLeft=paramValue;
    var result='';
    var pointPos=0;
    while(true){
      pointPos=strLeft.indexOf(ControlGeneric.JAVASCRIPT_PREFIX);
	  if(pointPos<0){
	    result+=strLeft;
	    strLeft='';
	    break;
	  }
	  var endPos=strLeft.indexOf(')');
	  var functionName=strLeft.substring(pointPos+ControlGeneric.JAVASCRIPT_PREFIX.length,endPos+1);
      var functionValue=eval(functionName);
      result+=strLeft.substr(0,pointPos);
	  result+=functionValue;
	  strLeft=strLeft.substring(endPos+1,strLeft.length);
    }
  }
  return result;
}

/* ---------------------------------------------------------------------- */
/**
 * Setup ControlPhantom inheritance
 */

ControlPhantom.prototype = new ControlGeneric;
ControlPhantom.prototype.constructor = ControlPhantom;
/**
 * @private
 */
ControlPhantom.superclass = ControlGeneric.prototype;


/**
 * Creates a new instance of ControlPhantom.
 *
 * @class This class manage only parameters. there is no constanst to defined it.
 * <u>sample</u><br/>
 * param1=v1;param2=v2<br/>
 * <br/>
 *
 * @param {String} controlValue  a string representing control parameters
 * @constructor
 */
function ControlPhantom(controlValue) {
    this.init(controlValue);
}

/* ---------------------------------------------------------------------- */
/**
 * Setup ControlDefault inheritance
 */

ControlDefault.prototype = new ControlGeneric;
ControlDefault.prototype.constructor = ControlDefault;
/**
 * @private
 */
ControlDefault.superclass = ControlGeneric.prototype;


ControlDefault.CONTROLTYPE = "default";

/**
 * Creates a new instance of ControlDefault.
 *
 * @class This class manage control default <br/>
 * <u>sample</u><br/>
 * default:tes1<br/>
 * <br/>
 *
 * @param {String} controlValue  a string representing default value;
 * @constructor
 *
 * @see ControlFactory#TYPE_DEFAULT
 */
function ControlDefault(controlValue) {
    this.init(controlValue);
}

ControlDefault.prototype.getRank = function() { return 1 };

/**
 * @private
 */
ControlDefault.prototype.init = function(controlValue) {
    // Call superclass method
    ControlDefault.superclass.init.call(this, controlValue);

    // init properties
    var defaultValue = controlValue;
    var idx = defaultValue.indexOf(';');
    if (idx>-1) {
      defaultValue = defaultValue.substr(0,idx);
    }
    this.defaulValue = defaultValue;
}


/**
 * @private
 */
ControlDefault.prototype.getDefaultValue = function(controlValue) {
   return this.defaulValue;
}

/**
 * Verify if the current field is empty (real value), if such is the case
 * set the default value defined by the control.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlDefault.prototype.onInitField = function(field) {
  var mode = field.getMode();
  if (mode == Record.MODE_UPDATE || mode == Record.MODE_INSERT) {
    var realValue =  null;
    if (mode == Record.MODE_UPDATE) {
      realValue = field.getRealValue();
    }
    if (!realValue) {
      field.setInitialValue(this.defaulValue);
    }
  }
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlDate inheritance
 */

ControlDate.prototype = new ControlGeneric;
ControlDate.prototype.constructor = ControlDate;
/**
 * @private
 */
ControlDate.superclass = ControlGeneric.prototype;

ControlDate.CONTROLTYPE = "date" ;
/**
 * Creates a new instance of ControlDate.
 *
 * @class This class manage manage control date <br/>
 * <u>sample</u><br/>
 * date:insert;VisibleFormat=dd/MM/yyyy;InternalFormat=yyyyMMdd<br/>
 * <br/>
 *
 * @param {String} controlValue date control parameters;
 * @constructor
 *
 * @see ControlFactory#TYPE_DATE
 */
function ControlDate(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlDate.prototype.init = function(controlValue) {
    // Call superclass method
    ControlDate.superclass.init.call(this, controlValue);

    // init properties
    this.mode = controlValue;
}


ControlDate.prototype.getMode = function() {
  return this.mode;
}

/**
 * Set value from string.
 *
 * @param {ESField} field  the field to treat
 * @param {String} obj   the value to set
 *
 * @see ESField#setValueFromString
 */
ControlDate.prototype.setValue = function(field, obj) {
  field.setValueFromString(obj);
}

/**
 * This method display date assistance via assistants/date/date.htm template
 *
 * @param {ESField} field  the field which need assistance
 */
ControlDate.prototype.display = function(field) {
  var url = "ShowPage?UseFM=yes&Template=assistants/date/date.htm&FieldName="+field.getName();
  url += "&FieldDesc=" + field.getDesc();
  //alert(url);
  showAssistant(url, "Date", field.getAssistObj(), 240, 200);
}

/**
 * Verify if field value is in accordance with visible format.
 *
 * @param {ESField} field  the field to check
 * @see ESField#getVisibleDateFormat
 */
ControlDate.prototype.check = function(field) {
  var visibleFormat=field.getVisibleDateFormat();
  var realValue = field.getRealValue();
  if (realValue) {
    var date = getDateFromFormat(realValue , visibleFormat);
    if (!date) {
      throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'";
    }
  }
  //alert('ControlDate.prototype.check');
}

/**
 * Tansform value into internal date format
 *
 * @param {ESField} field  the field to treat
 * @param {String} value  the value to transforme
 *
 * @see ESField#getVisibleDateFormat
 * @see ESField#getInternalDateFormat
 *
 * @return the transformed value if it's possible else return value
 * @type String
 */
ControlDate.prototype.getSearchValue = function(field, value, operator) {
  var searchValue = null;
  var visibleFormat=field.getVisibleDateFormat();
  var internalFormat=field.getInternalDateFormat();
  //alert(visibleFormat);
  //alert(internalFormat);
  //alert(value +  "|" + visibleFormat);
  var date = getDateFromFormat(value , visibleFormat);
  //alert(date);
  if (date) {
    date = new  Date(date)
    
    if(operator == ">=" || operator == "<") {
        date.setHours(0);
        date.setMinutes(0);
        date.setSeconds(0);
    }              
    else if (operator == ">" || operator == "<=") {
        date.setHours(23);
        date.setMinutes(59);
        date.setSeconds(59);
    }
      
    searchValue = formatDate(date, internalFormat);
  }
  //alert(searchValue);
  if (!searchValue) {
    searchValue = value
  }
  return searchValue;
}

/**
 * Use the 'default' parameter to store the insert value.
 * If default value equals '#TODAY#', store the date in the visible format else
 * store directly parameter value.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlDate.prototype.onInitField = function(field) {
  var mode = field.getMode();

  if ((mode == Record.MODE_INSERT) ||(mode == Record.MODE_UPDATE)) {
    var visibleFormat=field.getVisibleDateFormat();
    var obj = field.getRealObj();
    var fieldMaxlength = obj.getAttribute("maxlength");

    if (fieldMaxlength < (visibleFormat.length)) {
        var value = obj.getAttribute("value");
        obj.setAttribute("maxlength", visibleFormat.length);
        obj.setAttribute("value", value);
    }
  }

  if (mode == Record.MODE_INSERT) {
    var realValue = field.getRealValue();
    if (!realValue) {
      var defaultValue = this.getParam("default");
      if (defaultValue=="#TODAY#") {
        var visibleFormat=field.getVisibleDateFormat();
        var visibleDate = formatDate(new Date(), visibleFormat);
        field.setInitialValue(visibleDate);
      }
      else if (defaultValue){
        field.setInitialValue(defaultValue);
      }
    }
  }
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlList inheritance
 */

ControlList.prototype = new ControlGeneric;
ControlList.prototype.constructor = ControlList;
/**
 * @private
 */
ControlList.superclass = ControlGeneric.prototype;

ControlList.CONTROLTYPE = "list";

/**
 * Creates a new instance of ControlList.
 *
 * @class This class manage manage control list<br/>
 * <u>sample</u><br/>
 * list:DBName=MYDBName;ListName=MYLIST
 * <br/>
 *
 * @param {String} controlValue list control parameters;
 * @constructor
 *
 * @see ControlFactory#TYPE_LIST
 */
function ControlList(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlList.prototype.init = function(controlValue) {
    // Call superclass method
    ControlList.superclass.init.call(this, controlValue);

    // init properties

}


/**
 * Set value from string if field is mono-valued.
 * Set value from one array if field is multi-valued.
 *
 * @param {ESField} field  the field to treat
 * @param {Object} obj   the value to set
 *
 * @see ESField#setValueFromArray
 * @see ESField#setValueFromString
 */
ControlList.prototype.setValue = function(field, obj) {
  var isExpressionMode=false;
  if (field.getMode() == Record.MODE_SEARCH_FT) {
      isExpressionMode = true;
  }
  if (field.isMulti()) {
    field.setValueFromArray(obj, isExpressionMode);
  }
  else {
    field.setValueFromString(obj, isExpressionMode);
  }
}


/**
 * This method display list assistance via assistants/list/list.htm template
 *
 * @param {ESField} field  the field which need assistance
 */
ControlList.prototype.display = function(field) {
  var url = 'GetRecords?Template=assistants/list/list.htm'
  url += '&ListName=' + this.getParam('ListName');
  var dbName = this.getParam('DBName');
  if (dbName) {
    url += '&DBName=' + dbName;
  }
  url += '&Multi=' + (field.isMulti()?'yes':'no');
  url += '&Sep=' + field.getSeparator();
  url += '&values=' + field.getRealValue();
  url += '&FieldName=' + field.getName();
  url += "&FieldDesc=" + field.getDesc();
  showAssistant(url, "List", field.getAssistObj(), 500, 400);
}



/* ---------------------------------------------------------------------- */
/**
 * Setup ControlJS inheritance
 */

ControlJS.prototype = new ControlGeneric;
ControlJS.prototype.constructor = ControlJS;
/**
 * @private
 */
ControlJS.superclass = ControlGeneric.prototype;

ControlJS.CONTROLTYPE = "js";

/**
 * Creates a new instance of ControlJS.
 *
 * @class This class manage control js:<br/>
 * <u>sample</u><br/>
 * js:alert('monjs');
 * <br/>
 *
 * @param {String} controlValue javascript to execute
 * @constructor
 *
 * @see ControlFactory#TYPE_JS
 */
function ControlJS(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlJS.prototype.init = function(controlValue) {
    // Call superclass method
    ControlJS.superclass.init.call(this, controlValue);
}

/**
 * This method execute the control javascript
 *
 * @param {ESField} field  the field witch asked javascript execution
 */
ControlJS.prototype.display = function(field) {
  eval(this.controlValue);
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlXML inheritance
 */

ControlXML.prototype = new ControlGeneric;
ControlXML.prototype.constructor = ControlXML;
/**
 * @private
 */
ControlXML.superclass = ControlGeneric.prototype;

ControlXML.CONTROLTYPE = "xml";

/**
 * Creates a new instance of ControlXML.
 *
 * @class This class manage control xml<br/>
 * <u>sample</u><br/>
 * xml:TemplateControl=mytemplate
 * <br/>
 *
 * @param {String} controlValue xml control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_XML
 */
function ControlXML(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlXML.prototype.init = function(controlValue) {
    // Call superclass method
    ControlXML.superclass.init.call(this, controlValue);

    // init properties

}


/**
 * Do nothing for the moment

 * @param {ESField} field  the field to treat
 * @param {String} obj   the value to set
 *
 */
ControlXML.prototype.setValue = function(field, obj) {
  //alert('ControlXML.prototype.setValue');
}


/**
 * This method display xml assistance via xml/gredac template or TemplateControl
 * parameter value if it exists.
 *
 * @param {ESField} field  the field which need assistance
 */
ControlXML.prototype.display = function(field) {
  var  url = this.getUrl(field);
  window.open(url, '_blank');
}


/**
 * @private
 */
ControlXML.prototype.getUrl = function(field) {
  var record = field.getRecord();

  var  url = 'GetRecords?Template=';
  url+= this.getParam("TemplateControl", "xml/gredac");
  url += '&DBName=' + record.getDBName();
  url += '&TableName=' + record.getTableName();

  var recordKey = record.getKey();
  var action = "Insert"
  if (recordKey) {
    action="Update";
  }
  url += '&RecKey=' + recordKey;
  url += '&Action=' + action;
  url += '&Root=' + this.getParam('Root');
  url += '&FieldName=' + field.getName();

  var mode = this.getParam('Mode');
  if (mode == "ReturnXML") {
    url += '&SaveMode=' + mode;
    url += '&DocTitle=' + this.getParam('Title');
  }
  else {
    url += '&Code=' + field.getRealValue();
  }
  return url;


}



/* ---------------------------------------------------------------------- */
/**
 * Setup ControlHTML inheritance
 */

ControlHTML.prototype = new ControlGeneric;
ControlHTML.prototype.constructor = ControlHTML;
/**
 * @private
 */
ControlHTML.superclass = ControlGeneric.prototype;

ControlHTML.CONTROLTYPE = "html";

/**
 * Creates a new instance of ControlHTML.
 *
 * @class This class manage control html<br/>
 * <u>sample</u><br/>
 * html:Editor=yes
 * <br/>
 *
 * @param {String} controlValue html control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_HTML
 */
function ControlHTML(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlHTML.prototype.init = function(controlValue) {
    // Call superclass method
    ControlHTML.superclass.init.call(this, controlValue);

    // init properties

}

/**
 * Do nothing for the moment

 * @param {ESField} field  the field to treat
 * @param {Object} obj   the value to set
 *
 */
ControlHTML.prototype.setValue = function(field, obj) {
  //alert('ControlHTML.prototype.setValue');
}

/**
 * Do nothing for the moment

 * @param {ESField} field  the field to treat
 *
 */
ControlHTML.prototype.display = function(field) {
  //alert('ControlHTML.prototype.display');
}


/**
 * if Editor parameter value equals 'yes', replace the textarea (field HTML element)
 * by a HTMLArea object.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlHTML.prototype.onInitField = function(field) {
  try {
    var paramEditor = this.getParam("Editor", "no");
    if (!this.editor && paramEditor == "yes") {
      this.editor =  new HTMLArea(field.getName());
      this.editor.generate();
    }
  }
  catch (e) {}
}


/**
 * Before the update/insert operation, copy HTMLArea contains into field HTML element.
 *
 * @param {ESField} field  the field which is cheched
 * @see ESField#check
 */
ControlHTML.prototype.check = function(field) {
  if (this.editor) {
    this.editor._formSubmit();
  }
}



/* ---------------------------------------------------------------------- */
/**
 * Setup ControlCTR inheritance
 */

ControlCTR.prototype = new ControlGeneric;
ControlCTR.prototype.constructor = ControlCTR;
/**
 * @private
 */
ControlCTR.superclass = ControlGeneric.prototype;

ControlCTR.CONTROLTYPE = "ctrButton";

/**
 * Creates a new instance of ControlCTR.
 * this class manage a dynamic counter
 *
 * @class This class manage control ctr<br/>
 * <u>sample</u><br/>
 * ctrbutton:CounterName=mycounter;
 * <br/>
 *
 * @param {String} controlValue ctr control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_CTR
 */
function ControlCTR(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlCTR.prototype.init = function(controlValue) {
    // Call superclass method
    ControlCTR.superclass.init.call(this, controlValue);

    // init properties

}

/**
 * Set value from string.
 *
 * @param {ESField} field  the field to treat
 * @param {String} obj   the value to set
 *
 * @see ESField#setValueFromString
 */
ControlCTR.prototype.setValue = function(field, obj) {
  field.setValueFromString(obj);
  //alert('ControlCTR.prototype.setValue');
}

/**
 * This method set a dynamic counter value for field
 *
 * @param {ESField} field  the field which need assistance
 */
ControlCTR.prototype.display = function(field) {
  var record = field.getRecord();
  var url = 'DynCounter?Template=assistants/ctr/counter.htm&DBName=' + record.getDBName()
       + '&TableName=' + record.getTableName() + '&FieldName=' + field.getName()
       + '&CounterName=' +  this.getParam('CounterName', '')  + '&Attribute=' + this.getParam('Attribute', '');
  window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=no, width=100, height=100, left=0, top=0");
}




/* ---------------------------------------------------------------------- */
/**
 * Setup ControlIDIR inheritance
 */

ControlIDIR.prototype = new ControlGeneric;
ControlIDIR.prototype.constructor = ControlIDIR;
/**
 * @private
 */
ControlIDIR.superclass = ControlGeneric.prototype;

ControlIDIR.CONTROLTYPE = "idir";
/**
 * Creates a new instance of ControlIDIR.
 * this class allowed the display of filesystem as a tree view
 *
 * @class This class manage control idir<br/>
 * <u>sample</u><br/>
 * idir:
 * <br/>
 *
 * @param {String} controlValue dir control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_IDIR
 */
function ControlIDIR(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlIDIR.prototype.init = function(controlValue) {
    // Call superclass method
    ControlIDIR.superclass.init.call(this, controlValue);

    // init properties

}
/**
 * Set value from string.
 *
 * @param {ESField} field  the field to treat
 * @param {String} obj   the value to set
 *
 * @see ESField#setRealValue
 */
ControlIDIR.prototype.setValue = function(field, obj) {
  field.setRealValue(obj);
  //alert('ControlCTR.prototype.setValue');
}

/**
 * This method display idir assistance via assistants/idir/FileSel.htm template
 *
 * @param {ESField} field  the field which need assistance
 */
ControlIDIR.prototype.display = function(field) {

  var url = 'ShowPage?UseFM=yes&Template=assistants/idir/FileSel&Path=&View=list&AccessMode=open&FieldName=' + field.getName()
  url += "&FieldDesc=" + field.getDesc();
  showAssistant(url, "IDir", field.getAssistObj(), 700, 500);
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlLink inheritance
 */

ControlLink.prototype = new ControlGeneric;
ControlLink.prototype.constructor = ControlLink;
/**
 * @private
 */
ControlLink.superclass = ControlGeneric.prototype;

ControlLink.CONTROLTYPE = "link";
/**
 * Creates a new instance of ControlLink.
 * This class allowed the link between two tables.
 *
 * @class This class manage control link<br/>
 * <u>sample</u><br/>
 * link:DBName=MyDB;TableName=MyTable;ReturnField=MyRField;SearchField=SF1,SF2,SF3;InsertTableName=MyTableName
 * <br/>
 *
 * @param {String} controlValue link control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_LINK
 */
function ControlLink() {
    // init properties
    this.dbName = null;
    this.tableName = null;
    this.returnField = null;
    this.searchFields = null;
    this.destFields = null;
    this.srcFields = null;
    this.insertTableName = null;
    this.searchFields = null;
    this.profileURI = null;
    this.relatedFields=null;
}

/**
 * @private
 */
ControlLink.prototype.initFromField = function(field) {
    var record = field.getRecord();
    this.dbName = record.getDBName();
    this.tableName = record.getTableName();
    this.returnField = field.getName();
}

/**
 * @private
 */
ControlLink.prototype.init = function(controlValue) {
    // Call superclass method
    ControlLink.superclass.init.call(this, controlValue);
}

/**
 * Get the DBName parameter value
 *
 * @return the DBName parameter value
 * @type String
 */
ControlLink.prototype.getDBName = function() {
    if (this.dbName == null) {
      this.dbName = this.getParam("DBName", "");
    }
    return this.dbName;
}


/**
 * Get the TableName parameter value
 *
 * @return the TableName parameter value
 * @type String
 */
ControlLink.prototype.getTableName = function() {
    if (this.tableName == null) {
      this.tableName = this.getParam("TableName", "");
    }
    return this.tableName;
}

/**
 * Get the ReturnField parameter value
 *
 * @return the ReturnField parameter value
 * @type String
 */
ControlLink.prototype.getReturnField = function() {
    if (this.returnField == null) {
      this.returnField = this.getParam("ReturnField", "").toUpperCase();
    }
    return this.returnField;
}

/**
 * Get the ProfileURI parameter value
 *
 * @return the ProfileURI parameter value
 * @type String
 */
ControlLink.prototype.getProfileURI = function(field) {
    if (this.profileURI == null) {
      this.profileURI = this.getParam("PrfURI", "");
      if (this.profileURI != "") {
        if (this.profileURI.indexOf("esprf:///") == -1) {
		  this.profileURI = "esprf:///"+this.profileURI;
		}
      }
    }
    return this.profileURI;
}

/**
 * Get the destination field list
 *
 * @return an array representing the DestFields content
 * @type Array
 */
ControlLink.prototype.getDestFields = function() {
    if (!this.destFields) {
      var destFields = this.getParam("DestFields");
      if (destFields) {
        destFields = destFields.toUpperCase();
        this.destFields = destFields.split(',');
      }
    }
    return this.destFields;
}

/**
 * Get the source field list
 *
 * @return an array representing the SrcFields content
 * @type Array
 */
ControlLink.prototype.getSrcFields = function() {
    if (!this.srcFields) {
      var srcFields = this.getParam("SrcFields");
      if (srcFields) {
        srcFields = srcFields.toUpperCase();
        this.srcFields = srcFields.split(',');
      }
    }
    return this.srcFields;
}

/**
 * Get the search field list
 *
 * @return an array representing the SearchField content
 * @type Array
 */
ControlLink.prototype.getSearchFields = function() {
    if (!this.searchFields) {
      var searchFields = this.getParam("SearchField");
      if (searchFields) {
        searchFields = searchFields.toUpperCase();
        this.searchFields = searchFields.split(',');
      }
    }
    return this.searchFields;
}

/**
 * Get the insert table name
 *
 * @return the InsertTableName parameter value content
 * @type Array
 */
ControlLink.prototype.getInsertTableName = function() {
    if (this.insertTableName == null) {
      this.insertTableName = this.getParam("InsertTableName", "");
    }
    return this.insertTableName;
}

/**
 * Get the related fields. These fields have dependencies to current field.
 *
 * @return the RelatedFields parameter value content
 * @type Array
 *
 * @see ControlLink#clearField
 */
ControlLink.prototype.getRelatedFields=function(){
 if(this.relatedFields==null){
   // initiate related Fields
   var relatedFields=this.getParam("RelatedFields",'');
   this.relatedFields=relatedFields.split(',');
 }
 return (this.relatedFields);
}


/**
 * Set value from one Record if field is mono-valued.
 * Set value from one Record set if field is multi-valued.
 *
 * @param {ESField} field  the field to treat
 * @param {Object} obj   the value to set
 *
 * @see ESField#setValueFromRecord
 * @see ESField#setValueFromRecordSet
 */
ControlLink.prototype.setValue = function(field, obj) {
  var msg = "ControlLink.prototype.setValue";
  msg += "\nDBName : " + this.getDBName();
  msg += "\nTableName : " + this.getTableName();
  msg += "\nReturnField : " + this.getReturnField();
  msg += "\nDestFields : " + this.getDestFields();
  msg += "\nSrcFields : " + this.getSrcFields();
  //alert(msg);
  if (field.isMulti()) {
    this.setLinkMultiValue(field, obj);
  }
  else {
    this.setLinkValue(field, obj);
  }

}

/**
 * @private
 */
ControlLink.prototype.setLinkValue = function(field, recordSrc) {
    field.isLabel = false;
    var isExpressionMode = false;
    if (field.getMode() == Record.MODE_SEARCH_FT) {
      isExpressionMode = true;
    }
    field.setValueFromRecord(recordSrc, this.getReturnField(), isExpressionMode);
    try {
      var destFields = this.getDestFields();
      var srcFields = this.getSrcFields()
      if (destFields && srcFields) {
        for (var i=0; i<destFields.length; i++) {
          var recordDest = field.getRecord();
          recordDest.setValueFromRecord(destFields[i], recordSrc, srcFields[i], isExpressionMode);
        }
      }
    }
    catch (e) {}
}

/**
 * @private
 */
ControlLink.prototype.setLinkMultiValue = function(field, recordSetSrc) {
    field.isLabel = false;
    var isExpressionMode = false;
    if (field.getMode() == Record.MODE_SEARCH_FT) {
      isExpressionMode = true;
    }

    field.setValueFromRecordSet(recordSetSrc, this.getReturnField(), isExpressionMode);
    try {
      var destFields = this.getDestFields();
      var srcFields = this.getSrcFields()
      if (destFields && srcFields) {
        for (var i=0; i<destFields.length; i++) {
          var recordDest = field.getRecord();
          recordDest.setValueFromRecordSet(destFields[i], recordSetSrc, srcFields[i], isExpressionMode);
        }
      }
    }
    catch (e) {}
}



/**
 * This method display link assistance via assistants/link/frmLink.htm template
 *
 * @param {ESField} field  the field which need assistance
 */
ControlLink.prototype.display = function(field) {
  var url = "ShowPage?UseFM=yes&Template="
  url+= this.getParam("TemplateControl", "assistants/link/frmLink.htm");
  url += "&DBName=" + this.getDBName();
  url += "&TableName=" + this.getTableName();
  url += "&IsMulti=" + field.isMulti();
  url += "&FieldDesc=" + field.getDesc();
  url += "&FilterQuery=" + this.getFilterQuery();
  url += "&ContextParams=R.ProfileURI="+this.getProfileURI(field)+";R.ProfileContext="+field.getRecord().getProfileContext();
  //alert(url);
  showAssistant(url, "Link", field.getAssistObj(), 500, 400);
}

/**
 * Display light control assistant via assistants/link_simple/frmLinkSimple.htm template.
 *
 * @see ControlGeneric#help
 */

ControlLink.prototype.help = function(field) {
  var url = "ShowPage?UseFM=yes&Template=assistants/link_simple/frmLinkSimple.htm";
  url += "&DBName=" + this.getDBName();
  url += "&TableName=" + this.getTableName();
  url += "&IsMulti=" + field.isMulti();
  url += "&FieldDesc=" + field.getDesc();
  url += "&FilterQuery=" + this.getFilterQuery();
  url += "&ContextParams=R.ProfileURI="+field.getRecord().getProfileURI()+";R.ProfileContext="+field.getRecord().getProfileContext();
  showAssistant(url, "Link", field.getAssistObj(), null, null);
}




/**
 * Get the additionnal filter for assistant link.
 * This filter is made from SearchFilter parameter.
 *
 * @return the filter query
 * @type String
 *
 * @see ControlGeneric#parseParameter
 */
ControlLink.prototype.getFilterQuery = function() {
  return this.parseParameter("SearchFilter");
}





/*
 * Get a fiter criterion from field name, operator and value.
 *
 * @param {String} fieldName : authority field name
 * @param {String} fieldOperator : EQ,IN,LIKE
 * @param {String} fieldValue : master field name to evaluate
 * @param {String} interOperator : AND,OR
 *
 * @return a filter criterion
 * @type String
 *
 */
ControlLink.getFilterCriterion = function(fieldName,fieldOperator,fieldValue,interOperator){

  var result="";


  var record = getRecord();
  var sqlValues=record.getField(fieldValue).getSQLValue();


  if (sqlValues.length>2) {
    if(fieldOperator=="IN"){

      result+=fieldName+" " + fieldOperator+ " " + sqlValues;
    }


    if(fieldOperator=="LIKE"){
      result+=fieldName + " " + fieldOperator + " " + sqlValues.substr(0,sqlValues.length-1)+"%25'";
    }

    if(fieldOperator=="EQ"){
      result+=fieldName + " = " + sqlValues;
    }
  }

  if(result!=""){
    result= interOperator+" ( "+result+" )";
  }

  return(result);

}



/*
 * Clear field value
 *
 * @param {ESField} field : field to clear
 *
 * @see ESField#setRealValue
 * @see ESField#setVisibleValue
 */
ControlLink.prototype.clearField = function(field){
  if(field!=null){
    field.setRealValue('');
    field.setVisibleValue('');
  }
}



/*
 * If one of related fields send event onChangeField, all destination fields are cleared.
 *
 *
 * @param {ESField} field : field which have link control
 * @param {ESField} changedField : field which have changed
 *
 * @see #clearField
 */
ControlLink.prototype.onChangeField = function(field,changedField){
  var relatedFields=this.getRelatedFields();
  for(var i=0;i<relatedFields.length;i++){
    //Only related fields are treated
    if(changedField.getName().toUpperCase()==relatedFields[i].toUpperCase()){

      //erase cureent field
      this.clearField(field);

      var destFields=this.getDestFields();
      var record=field.getRecord();

      //erase all destnation field
      for(var j=0;j<destFields.length;j++){
        //the field which send change event mustn't be deleted
        if (changedField.getName().toUpperCase()!=destFields[j].toUpperCase()) {
          var fld=record.getField(destFields[j]);
          if(fld!=null){
            this.clearField(fld);
          }
        }
      }
      break;
    }
  }
}

/* ---------------------------------------------------------------------- */
/**
 * Setup ControlTM inheritance
 */
ControlTM.prototype = new ControlLink;
ControlTM.prototype.constructor = ControlTM;
/**
 * @private
 */
ControlTM.superclass = ControlLink.prototype;

ControlTM.CONTROLTYPE = "tm";
/**
 * Creates a new instance of ControlTM.
 * This class manage a topicmap for one field
 *
 * @class This class manage tm<br/>
 * <u>sample</u><br/>
 * tm:DBName=MyDB;TableName=MyTable;ReturnField=MyRField;Lang=FR
 * <br/>
 *
 * @param {String} controlValue topic map control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_TM
 */
function ControlTM(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlTM.prototype.init = function(controlValue) {
    // Call superclass method
    ControlTM.superclass.init.call(this, controlValue);

    // init properties
    this.MicroTM = null;
    this.Lang = null;
    this.CallMode = null;
    this.DefaultSearchMode = "";
    this.SearchModeAllowUpdate = "";

}


/**
 * Get the micro thesaurus
 *
 * @return the MicroTM parameter value
 * @type String
 */
ControlTM.prototype.getMicroTM = function() {
    if (!this.MicroTM) {
      this.MicroTM = this.getParam("MicroTM", "");
    }
    return this.MicroTM;
}

/**
 * Get the language
 *
 * @return the Lang parameter value
 * @type String
 */
ControlTM.prototype.getLang = function() {
    if (!this.Lang) {
      this.Lang = this.getParam("Lang", "");
    }
    return this.Lang;
}

/**
 * @private
 */
ControlTM.prototype.getCallMode = function(rec) {
    if (!this.CallMode) {
      var strCallMode = rec.getMode();
      if(strCallMode == Record.MODE_SEARCH_SQL || strCallMode == Record.MODE_SEARCH_FT){
        strCallMode = "search";
      }
      if(strCallMode == Record.MODE_UPDATE){
        strCallMode = "update";
      }
      if(strCallMode == Record.MODE_INSERT){
        strCallMode = "insert";
      }
      this.CallMode = strCallMode;
    }
    return this.CallMode;
}

/**
 * Get the default search mode<br/>
 * <u>possible values</u>
 * <ul>
 * <li>ft (FullText)</li>
 * <li>sql (SQL)</li>
 * <li>nat (natural)</li>
 *
 * @return the DefaultSearchMode parameter value
 * @type String
 */
ControlTM.prototype.getDefaultSearchMode = function() {
    if (!this.DefaultSearchMode) {
      this.DefaultSearchMode = this.getParam("DefaultSearchMode", "");
    }
    return this.DefaultSearchMode;
}

/**
 * Get the default search mode<br/>
 * <u>possible values</u>
 * <ul>
 * <li>yes</li>
 * <li>no</li>
 *
 * @return the SearchModeAllowUpdate parameter value
 * @type String
 */
ControlTM.prototype.getSearchModeAllowUpdate = function() {
    if (!this.SearchModeAllowUpdate) {
      this.SearchModeAllowUpdate = this.getParam("SearchModeAllowUpdate","");
    }
    return this.SearchModeAllowUpdate;
}

/**
 * This method display topic map assistance via apps/ads/templates/assistant/tm.htm template
 *
 * @param {ESField} field  the field which need assistance
 */
ControlTM.prototype.display = function(field) {
  var rec = field.getRecord();
  var Multi = "NO";
  if(field.isMulti() ==  true){
    Multi = "YES";
  }
  var url = "ShowPage?UseFM=yes&Template=apps/ads/templates/assistant/tm&DBName=" + this.getParam("DBName", rec.getDBName());
  url += "&Multi=" + Multi;
  url += "&ReturnField=" + this.getReturnField() ;
  url += "&OpenerField=" + field.getName();
  url += "&SrcFields=" + this.getSrcFields();
  url += "&DestFields=" + this.getDestFields();
  url += "&Operation=Show";
  url += "&Lang=";
  url += "&InsertTableName=" + this.getInsertTableName();
  url += "&MicroTM=" + this.getMicroTM();
  url += "&csSep=" + field.getSeparator();
  url += "&CallMode=" + this.getCallMode(rec);
  url += "&DefaultSearchMode=" + this.getDefaultSearchMode();
  url += "&SearchModeAllowUpdate=" + this.getSearchModeAllowUpdate();
  url += "&FieldName=" + field.getName();
  url += "&FieldDesc=" + field.getDesc();
  url += "&OccDBName=" + rec.getDBName();
  url += "&OccTableName=" + rec.getTableName();
  showAssistant(url, "Thesaurus", field.getAssistObj(), 650,500);
}




/* ---------------------------------------------------------------------- */
/**
 * Setup ControlCats inheritance
 */

ControlCats.prototype = new ControlGeneric;
ControlCats.prototype.constructor = ControlCats;
/**
 * @private
 */
ControlCats.superclass = ControlGeneric.prototype;

ControlCats.CONTROLTYPE = "cats";
/**
 * Creates a new instance of ControlCats.
 * This class manage a catagorisation for one field
 *
 * @class This class manage cats control<br/>
 * <u>sample</u><br/>
 * cats:DBName=MyDB;TableName=MyTable;ReturnField=MyRField
 * <br/>
 *
 * @param {String} controlValue categorize control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_CATEGORIZE
 */
function ControlCats(controlValue) {
  this.init(controlValue);
}

/**
 * @private
 */
ControlCats.prototype.init = function(controlValue) {
  // Call superclass method
  ControlCats.superclass.init.call(this, controlValue);
}

ControlCats.prototype.display = function(field) {
  var record = field.getRecord();
  var url = "GetRecords?Template=../apps/cts/Templates/assistant/assistant.htm"
          + "&DBName="+record.getDBName()
          + "&TableName="+record.getTableName()
          + "&FieldName="+field.getName()
          + "&RecordKey="+record.getKey()
          + "&Auth_DBName="+this.getParam('DBName')
          + "&Auth_TableName="+this.getParam('TableName')
          + "&value="+field.getRealValue().replace(/\//g,",")
          + "&Auth_LibField="+this.getParam('SrcFields')
          + "&ReturnField="+this.getParam('ReturnField');
  showAssistant(url, "Cats", field.getAssistObj(), 360, 300);
}


/**
 * Get the destination field list
 *
 * @return an array representing the DestFields content
 * @type Array
 */
ControlCats.prototype.getDestFields = function() {
    if (!this.destFields) {
      var destFields = this.getParam("DestFields");
      if (destFields) {
        this.destFields = destFields.split(',');
      }
    }
    return this.destFields;
}

/**
 * Get the source field list
 *
 * @return an array representing the SrcFields content
 * @type Array
 */
ControlCats.prototype.getSrcFields = function() {
    if (!this.srcFields) {
      var srcFields = this.getParam("SrcFields");
      if (srcFields) {
        this.srcFields = srcFields.split(',');
      }
    }
    return this.srcFields;
}

/**
 * Set value from an array corresponding to source field values.
 *
 * @param {ESField} field  the field to treat
 * @param {Array} obj    the values to set
 *
 * @see ESField#setValueFromString
 */
ControlCats.prototype.setValue = function(field, lVals) {
  ControlCats.superclass.setValue.call(this, field, lVals[0]);
  var destFields = this.getDestFields();
  for(var i=0;i<destFields.length;i++) {
    var fld = destFields[i];
    var fieldDest = field.getRecord().getField(fld);
    fieldDest.setValueFromString(lVals[i+1]);
  }
}





//* ---------------------------------------------------------------------- */
/**
 * Setup ControlMandatory inheritance
 */


ControlMandatory.prototype = new ControlGeneric;
ControlMandatory.prototype.constructor = ControlMandatory;
ControlMandatory.superclass = ControlGeneric.prototype;

ControlMandatory.CONTROLTYPE = "mandatory";
/*****
*
*    ControlMandatory constructor
*
*****/

function ControlMandatory(controlValue) {
  this.init(controlValue);
}

ControlMandatory.prototype.getRank = function() { return 1 };

ControlMandatory.prototype.init = function(controlValue) {
    ControlMandatory.superclass.init.call(this, controlValue);
    this.fieldName = null;
    this.fieldOperator = null;
    this.fieldValues = null;
    this.js =null;
    this.mode =null;
}

ControlMandatory.prototype.setFieldName = function(fieldName) {
    this.fieldName =  fieldName;
}

ControlMandatory.prototype.setFieldValues = function(fieldValues) {
    this.fieldValues =  fieldValues;
}

ControlMandatory.prototype.setFieldOperator = function(fieldOperator) {
    this.fieldOperator =  fieldOperator;
}

ControlMandatory.prototype.setJavascript = function(javascript) {
    this.fieldOperator =  fieldOperator;
}


ControlMandatory.prototype.getFieldName = function() {
    if (this.fieldName == null) {
      this.fieldName = this.getParam("fieldName","")
    }
    return this.fieldName;
}

ControlMandatory.prototype.getFieldValues = function() {
    if (this.fieldValues == null) {
      this.fieldValues = this.getParamList("fieldValues");
    }
    return this.fieldValues;
}

ControlMandatory.prototype.getFieldOperator = function() {
    if (this.fieldOperator == null) {
      this.fieldOperator = this.getParam("fieldOper","")
    }
    return this.fieldOperator;
}

ControlMandatory.prototype.getJavascript = function() {
    if (this.js == null) {
      this.js = this.getParam("js","")
    }
    return this.js;
}

ControlMandatory.prototype.getMode = function() {
    if (this.mode == null) {
      this.mode = this.getParam("mode","")
    }
    return this.mode;
}




ControlMandatory.prototype.isConditionTrue = function(field) {


  var isConditionTrue = false;
  var controlFieldName = this.getFieldName();
  var controlfieldValues = this.getFieldValues();
  var controlfieldValue = "";
  if (controlfieldValues != null) {
    controlfieldValue = controlfieldValues[0];
  }
  var controlfieldOper = this.getFieldOperator();


  //error(s) in parameter => display is true
  if (!controlFieldName  || !controlfieldOper) {
    isConditionTrue = true;
  }
  else {

    var controlfield = field.getRecord().getField(controlFieldName);
    var values = controlfield.getRealValues();




    if (!isConditionTrue) {
      for (var i = 0; !isConditionTrue && i < values.length; i++) {
        switch (controlfieldOper) {
          case "EQ":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] == operand[1]);
            break;
          case "NEQ":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] != operand[1]);
            break;
          case "LT":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] < operand[1]);
            break;
          case "GT":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] > operand[1]);
            break;
          case "LTE":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] <= operand[1]);
            break;
          case "GTE":
            var operand = this.getOperand(field, values[i],  controlfieldValue);
            isConditionTrue = (operand[0] >= operand[1]);
            break;
          case "IN":
            if (controlfieldValues) {
	            for (var j=0; j<controlfieldValues.length; j++) {
	              var operand = this.getOperand(field, values[i],  controlfieldValues[j])
	              if (operand[0] == operand[1]) {
	                isConditionTrue = true;
	                break;
	              }
	            }
            }
            break;
		 case "NOTIN":
		    isConditionTrue=true;
            if (controlfieldValues) {
	            for (var j=0; j<controlfieldValues.length; j++) {
	              var operand = this.getOperand(field, values[i],  controlfieldValues[j])
	              if (operand[0] == operand[1]) {
	                isConditionTrue = false;
	                break;
	              }
	            }
            }
            break;
          case "ISNULL":
          	var operand = this.getOperand(field, values[i],  "");
            isConditionTrue = (operand[0] == operand[1]);
            break;
          case "ISNOTNULL":
          	var operand = this.getOperand(field, values[i],  "");
            isConditionTrue = (operand[0] != operand[1]);
            break;
          default:
        		break;
      	}
      }
    }
  }
  return isConditionTrue;
}






ControlMandatory.prototype.getOperand = function(field, fieldValue, valueToCompare) {
  var operand = new Array;
  operand[0] = fieldValue;
  operand[1] = valueToCompare;
  if (valueToCompare == "#TODAY#") {
    var visibleDateFormat = field.getVisibleDateFormat();
    var date1 = getDateFromFormat(fieldValue, visibleDateFormat);
    if (date1) {
      operand[0] = date1;
      operand[1]=new Date().getTime();
    }
  }
  return operand;
}


ControlMandatory.prototype.onInitField = function(field) {
  var isMandatory = false;
  isMandatory =this.isMandatory(field);
  this.setMandatoryField (field, isMandatory);
}

ControlMandatory.prototype.onChangeField = function(field, changedField) {
  this.onInitField(field);
}

ControlMandatory.prototype.isMandatory = function(field) {
  var mode = field.getMode();
  var mandatory;
  //Search mode : mandatory is true if the main real value field is empty
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
    mandatory = false;
  }
  else {
    mandatory = this.evaluateCondition(field);
  }
  return mandatory;
}

ControlMandatory.prototype.evaluateCondition = function(field) {
  var condition  = false;
  var js = this.getJavascript();
  if (js) {
	condition =eval(js);
  }
  else if (this.getMode()) {
    condition = this.isInMode(field);
  }
  else {
    condition = this.isConditionTrue(field);
  }

  return condition;
}


ControlMandatory.prototype.isInMode = function(field) {
  var condition = false;

  var modes = this.getMode();
  if (modes == "ALL") {
    condition = true;
  }
  else {
    var aModes =  modes.split(',');
    for (var i=0; i<aModes.length; i++) {
      if(field.getMode() == aModes[i]) {
        condition = true;
        break;
      }
    }
  }
  return condition;
}


ControlMandatory.prototype.setMandatoryField = function(field, isMandatory) {

  var className = 'tbmchecked';
  if (!isMandatory) {
    className = 'tbmunchecked';
  }
  field.setMandatory(isMandatory);
  field.getAssistObj().className = className;
}



ControlMandatory.prototype.getDefaultControlType = function() {
  return ControlMandatory.CONTROLTYPE;
}

ControlMandatory.prototype.toString = function() {
  var ret = this.getControlType() + ":";
  var js = this.getJavascript();
  if (js) {
    ret += "js=" + js;
  }
  else if(this.getMode()) {
     ret += "mode=" + this.getMode();
  }
  else if(this.getFieldName() &&  this.getFieldOperator() && this.fieldValue)  {
    ret += "fieldName=" + this.getFieldName();
    ret += ";fieldOper="  + this.getFieldOperator();
    if (this.getFieldOperator() != "ISNULL" && this.getFieldOperator() != "ISNOTNULL") {
      ret += ";fieldValues=";
      if(this.fieldValues) {
        ret += this.fieldValues;
      }
    }
    ret+=";"
  }

  return ret;
}


//* ---------------------------------------------------------------------- */
/**
 * Setup ControlDisplay inheritance
 */

ControlDisplay.prototype = new ControlMandatory;
ControlDisplay.prototype.constructor = ControlDisplay;
ControlDisplay.superclass = ControlMandatory.prototype;

ControlDisplay.CONTROLTYPE = "display" ;
/*****
*
*    ControlDisplay constructor
*
*****/
function ControlDisplay(controlValue) {
  this.init(controlValue);
}

ControlDisplay.prototype.init = function(controlValue) {
  ControlDisplay.superclass.init.call(this, controlValue);
  this.mandatory=null;
  this.emptyField=null;
}

ControlDisplay.prototype.onInitField = function(field) {
  this.enableField(field);
  this.setMandatoryField (field, this.isMandatory());
}

ControlDisplay.prototype.onChangeField = function(field, changedField) {
  this.onInitField(field);
}


ControlDisplay.prototype.enableField = function(field) {
  var isEnabled = true;
  isEnabled = this.isDisplay(field);


  if (this.getParam("onHide","") == "disabled") {
    field.setEnabled(isEnabled);
  }

  var styleDisplay = '';
  if (!isEnabled) {
    styleDisplay = 'none';
  }
  var parentObj = this.getParentObj(field);
  parentObj.style.display = styleDisplay;
}


ControlDisplay.prototype.isDisplay = function(field) {
  var mode = field.getMode();
  var display;
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
    display = true;
  }
  else {
    display = this.evaluateCondition(field);
  }
  return display;
}


ControlDisplay.prototype.getParentObj = function(field) {
	var parentObj = document.getElementById(field.getName() + "_div");
	if (!parentObj) {
        parentObj = field.getObj().parentNode;
	}
	return parentObj;

}

ControlDisplay.prototype.isMandatory = function() {
  if (this.mandatory == null) {
    var mandatory = this.getParam("mandatory","no");
    this.mandatory = mandatory.toLowerCase() == "yes";
  }
  return this.mandatory;
}



ControlDisplay.prototype.getDefaultControlType = function() {
  return ControlDisplay.CONTROLTYPE;
}

ControlDisplay.prototype.toString = function() {
  var ret = ControlDisplay.superclass.toString.call(this);
  if (this.isMandatory()) {
    ret += "mandatory=yes";
  }
  return ret;
}


//* ---------------------------------------------------------------------- */
/**
 * Setup ControlReadOnly inheritance
 */

ControlReadOnly.prototype = new ControlMandatory;
ControlReadOnly.prototype.constructor = ControlReadOnly;
ControlReadOnly.superclass = ControlMandatory.prototype;

ControlReadOnly.CONTROLTYPE = "readonly" ;
/*****
*
*    ControlDisplay constructor
*
*****/
function ControlReadOnly(controlValue) {
  this.init(controlValue);
}

ControlReadOnly.prototype.init = function(controlValue) {
    ControlReadOnly.superclass.init.call(this, controlValue);
}

ControlReadOnly.prototype.onInitField = function(field) {
  this.setReadOnly(field);
}

ControlReadOnly.prototype.onChangeField = function(field, changedField) {
  this.onInitField(field);
}


ControlReadOnly.prototype.setReadOnly = function(field) {
  var isReadOnly = this.isReadOnly(field);
  field.setReadOnly(isReadOnly);
}

ControlReadOnly.prototype.isReadOnly = function(field) {
  var mode = field.getMode();
  var readOnly;
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
    readOnly = false;
  }
  else {
    readOnly = this.evaluateCondition(field);
  }
  //alert(readOnly);
  return readOnly;
}

ControlReadOnly.prototype.getDefaultControlType = function() {
  return ControlReadOnly.CONTROLTYPE;
}

ControlReadOnly.prototype.toString = function() {
  var ret = ControlReadOnly.superclass.toString.call(this);
  return ret;
}



//* ---------------------------------------------------------------------- */
/**
 * Setup ControlDisabled inheritance
 */

ControlDisabled.prototype = new ControlMandatory;
ControlDisabled.prototype.constructor = ControlReadOnly;
ControlDisabled.superclass = ControlMandatory.prototype;

ControlDisabled.CONTROLTYPE = "disabled" ;
/*****
*
*    ControlDisplay constructor
*
*****/
function ControlDisabled(controlValue) {
  this.init(controlValue);
}

ControlDisabled.prototype.init = function(controlValue) {
    ControlDisabled.superclass.init.call(this, controlValue);
}

ControlDisabled.prototype.onInitField = function(field) {
  this.setDisabled(field);
}

ControlDisabled.prototype.onChangeField = function(field, changedField) {
  this.onInitField(field);
}


ControlDisabled.prototype.setDisabled = function(field) {
  var disabled = this.isDisabled(field);
  field.setEnabled(!disabled);
}

ControlDisabled.prototype.isDisabled = function(field) {
  var mode = field.getMode();
  var disabled;
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
    disabled = false;
  }
  else {
    disabled = this.evaluateCondition(field);
  }
  return disabled;
}

ControlDisabled.prototype.getDefaultControlType = function() {
  return ControlReadOnly.CONTROLTYPE;
}

ControlDisabled.prototype.toString = function() {
  var ret = ControlDisabled.superclass.toString.call(this);
  return ret;
}



//* ---------------------------------------------------------------------- */
/**
 * Setup ControlDetails inheritance
 */


ControlDetails.prototype = new ControlGeneric;
ControlDetails.prototype.constructor = ControlDetails;
ControlDetails.superclass = ControlGeneric.prototype;

ControlDetails.CONTROLTYPE = "details" ;

var RECORDSETS = new Array();


ControlDetails.getRecordSet = function(rsId) {
     return RECORDSETS[rsId];
}

/*****
*
*    ControlDetails constructor
*
*****/
function ControlDetails(controlValue) {
  this.init(controlValue);
}

ControlDetails.prototype.getDBName=function(){
 return(this.getParam('DBName'));
}

ControlDetails.prototype.getTableName=function(){
 return(this.getParam('TableName'));
}

//For assistant link
ControlDetails.prototype.getReturnField=function(){
  return(this.getParam('LinkChildField'));
}


ControlDetails.prototype.getSrcFields=function(){
  return(this.getParamList('LabelField'));
}


ControlDetails.prototype.getSearchFields=function(){
  return(this.getParamList('SearchField'));
}

ControlDetails.prototype.getViewMode=function(){
  return(this.getParamList('Mode'));
}





ControlDetails.prototype.showRecord=function(field, record) {
  if (field.isEnabled()) {
  var url;
  url = "ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm"
  url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
  url += "&Code=" + record.getCleanKey();
  url += "&Mode=" + field.getMode();
  url += "&FieldName=" + field.getName();

  var win = window.open(url, "_blank", "height=400,width=700");
  win.focus();
  }
}



ControlDetails.prototype.enabledRecord=function(field, record, img) {
  if (field.isEnabled()) {
    var disabled = record.getAttribute("disabled");
    if (disabled == "true") {
      record.setAttribute("disabled", "false");
      img.src="icons/icon16/delete.gif";

      var tr = record.getObj();
      tr.style.fontStyle="normal";
    }
    else {
      record.setAttribute("disabled", "true");
      img.src="icons/icon16/valid.gif";


      var tr = record.getObj();
      tr.style.fontStyle="italic";
    }
  }
}


ControlDetails.prototype.selectRecord=function(field, recordIndex, selected) {
  if (field.isEnabled() && !field.isReadOnly()) {
  field.rs.selectOneRecord(recordIndex, selected);
}
}




ControlDetails.prototype.openNew = function(field) {

  if (field.isEnabled() && !field.isReadOnly()) {
    var h=this.getParam('Width','700');
    var w=this.getParam('Height','400');

    try {field_setCurrent(field);} catch  (e) {}
    field.setCurrentControl(this);

    var url = this.getURLNew(field);

    showAssistant(url, "Link", field.getAssistObj(), h, w);

  }


}

ControlDetails.prototype.getProfileURI = function(field) {
    var profileURI = this.getParam('ProfileURI');

    if (profileURI != null && profileURI.length>0) {
        if (profileURI.indexOf("esprf:///") == -1) {
          profileURI = "esprf:///"+profileURI;
        }
    }
    return profileURI;
}


ControlDetails.prototype.getURLNew = function(field) {
    var dbName=this.getDBName();
    var tableName=this.getTableName();
    tableName=this.getParam('InsertTableName', tableName);

    var profileURI = this.getProfileURI();



    var profileContext = field.getRecord().getProfileContext();

    var url = "GetForm?Template=assistants/details/genInsert.htm&DBName=" + dbName + "&TableName=" + tableName;
    url += "&ContextParams=R.ProfileURI=" + profileURI+";R.ProfileContext=" + profileContext;
    return url;
}

ControlDetails.prototype.searchRecords = function(field) {
  if (field.isEnabled() && !field.isReadOnly()) {
    var h=this.getParam('Width','800');
    var w=this.getParam('Height','600');

    try {field_setCurrent(field);} catch  (e) {}
    field.setCurrentControl(this);
    field.getObj().setAttribute('csMulti', 'checked');
    var url = "ShowPage?UseFM=yes&Template="
    url+= this.getParam("TemplateControl", "assistants/details/frmLink.htm");
    url += "&DBName=" + this.getDBName();
    url += "&TableName=" + this.getTableName();
    url += "&IsMulti=true"
    url += "&FieldDesc=" + field.getDesc();
    url += "&FilterQuery=";
    //alert(url);
    showAssistant(url, "Link", field.getAssistObj(), h, w);
  }
}

ControlDetails.prototype.onInitField = function(field) {
  ControlDetails.superclass.onInitField.call(this, field);
  var fieldname = field.getName();
  field.rs= new RecordSet("RS" + fieldname);
  RECORDSETS["RS" + fieldname] = field.rs;
}


ControlDetails.prototype.setValue = function(field, obj) {
  //Impossible de recuperer le type de l'objet si celui provient d'une fenetre modale
  var id = obj.getId();
  if (id.substr(0,9) == "RecordSet") {
    this.addRecordSet(field, obj);
  }
  //RecordSet
  else {
    this.addRecord(field, obj);
  }
}

ControlDetails.prototype.addRecordSet = function(field, recordSetSrc) {



    //affichage du tableau si vide
    var recordSrc  = recordSetSrc.getNextRecordFromStartRecord(null, false);

    while (recordSrc) {
      this.addRecord(field, recordSrc);


      //passage au record suivant
      recordSrc = recordSetSrc.getNextRecordFromStartRecord(recordSrc, false);
    }

}


ControlDetails.prototype.addRecord = function(field, recordSrc) {
      if (recordSrc) {
        var rsObj = field.rs.getObj();

        rsObj.parentNode.style.display = "";
        document.getElementById(field.rs.getId()+".ER").style.display="none";


        var recordObjSample = document.getElementById("Record." + field.getName());

        var rsIndex = (field.rs.getCount()+1);
        //duplication de la ligne exemple
        var recordObj = recordObjSample.cloneNode(true);
        //modification des id
        this.changeCriteriaIds(recordObj , field, rsIndex);
        //mise a jour de la cle
        recordObj.setAttribute("csCode", recordSrc.getKey());

        //ajout de la ligne au document
        rsObj.appendChild(recordObj);

        //creation d'un objet Record
        var record = field.rs.getRecord(rsIndex);

        //remplissage des champs
        ControlDetails.fillFields(record , recordSrc);


        //affichage de la ligne
        recordObj.style.display = "";
        //incrementation du compteur
        field.rs.incCount();
      }
}


ControlDetails.prototype.getXMLLink = function(field) {
   var rs = field.rs;
   var dbname = rs.getDBName();
   var xml = '<recordset DBName="'+ dbname
   + '" TableName="'+ rs.getTableName()  + '">\n';
   xml += '<link>\n';
   xml += '<DBName>'+ this.getParam('LinkDBName', dbname) +'</DBName>\n';
   xml += '<TableName>'+ this.getParam('LinkTableName') +'</TableName>\n';
   xml += '<ParentField>'+ this.getParam('LinkParentField') +'</ParentField>\n';
   xml += '<ChildField>'+ this.getParam('LinkChildField') +'</ChildField>\n';
   xml += '</link>\n';


   var record  = rs.getNextRecordFromStartRecord(null, false);

    while (record) {
      var disabled = record.getAttribute("disabled");
      if (disabled != "true") {
        xml += '<record  UniqueKeyValue="' + record.getCleanKey() + '"></record>\n';
      }
      record = rs.getNextRecordFromStartRecord(record, false);
    }
    xml +='</recordset>\n';
    return xml;
}



ControlDetails.prototype.changeCriteriaIds = function(obj, field, recordIndex) {
  if (obj.id) {
      obj.id = obj.id.replace("Record." + field.getName(), "RecordSet.RS" + field.getName() + ".R" + recordIndex);
  }
  var child = obj.firstChild;
  while (child) {
    this.changeCriteriaIds(child, field, recordIndex);
    child = child.nextSibling;
  }
}


ControlDetails.prototype.changeToFirstRecordIds = function(obj, recordId, field) {

  if (obj.id) {
      obj.id = obj.id.replace(recordId, "RecordSet.RS" + field.getName() + ".R1");
  }
  var child = obj.firstChild;
  while (child) {
    this.changeToFirstRecordIds(child, recordId, field);
    child = child.nextSibling;
  }
}


ControlDetails.fillFields = function(record, recordSrc) {
  var fields = record.getAllFields();
  for (var i=0; i<fields.length; i++) {
    var field = fields[i];
    var fieldSrc = recordSrc.getField(field.getName());
    var value = fieldSrc.getVisibleValue();
    if (!value) {
    	 value = fieldSrc.getRealValue();
    }
    field.setRealValue(value)
  }
}




/* ---------------------------------------------------------------------- */
/**
 * Constant for date control
 * @type String
 */
ControlFactory.TYPE_DATE = ControlDate.CONTROLTYPE.toUpperCase();

/**
 * Constant for html control
 * @type String
 */
ControlFactory.TYPE_HTML = ControlHTML.CONTROLTYPE.toUpperCase();

/**
 * Constant for xml control
 * @type String
 */
ControlFactory.TYPE_XML = ControlXML.CONTROLTYPE.toUpperCase();

/**
 * Constant for link control
 * @type String
 */
ControlFactory.TYPE_LINK = ControlLink.CONTROLTYPE.toUpperCase();

/**
 * Constant for thesaurus control
 * @type String
 * @deprecated
 */
ControlFactory.TYPE_THES = "THES";

/**
 * Constant for Topic Map control
 * @type String
 */
ControlFactory.TYPE_TM = ControlTM.CONTROLTYPE.toUpperCase();
ControlFactory.TYPE_TM_NEW = "TM_NEW";

/**
 * Constant for dynamic counter
 * @type String
 */
ControlFactory.TYPE_CTR = ControlCTR.CONTROLTYPE.toUpperCase();

/**
 * Constant for files browsing
 * @type String
 */
ControlFactory.TYPE_IDIR = ControlIDIR.CONTROLTYPE.toUpperCase();

/**
 * Constant for  list control
 * @type String
 */
ControlFactory.TYPE_LIST = ControlList.CONTROLTYPE.toUpperCase();

/**
 * Constant for  default control
 * @type String
 */
ControlFactory.TYPE_DEFAULT = ControlDefault.CONTROLTYPE.toUpperCase();
/**
 * Constant for  js control
 * @type String
 */
ControlFactory.TYPE_JS = ControlJS.CONTROLTYPE.toUpperCase();

/**
 * Constant for categorizer control
 * @type String
 */
ControlFactory.TYPE_CATEGORIZE = ControlCats.CONTROLTYPE.toUpperCase();


/**
 * Constant for display control
 * @type String
 */
ControlFactory.TYPE_DISPLAY = ControlDisplay.CONTROLTYPE.toUpperCase();

/**
 * Constant for mandatory control
 * @type String
 */
ControlFactory.TYPE_MANDATORY = ControlMandatory.CONTROLTYPE.toUpperCase();

/**
 * Constant for readonly control
 * @type String
 */
ControlFactory.TYPE_READONLY = ControlReadOnly.CONTROLTYPE.toUpperCase();

/**
 * Constant for readonly control
 * @type String
 */
ControlFactory.TYPE_DISABLED = ControlDisabled.CONTROLTYPE.toUpperCase();


/**
 * Constant for readonly control
 * @type String
 */
ControlFactory.TYPE_DETAILS = ControlDetails.CONTROLTYPE.toUpperCase();

/**
* Constant for standard controls list
* @type String
*/
ControlFactory.CONTROL_LIST = [ControlDate,
                                ControlHTML,
                                ControlXML,
                                ControlLink,
                                ControlTM,
                                ControlCTR,
                                ControlIDIR,
                                ControlList,
                                ControlDefault,
                                ControlJS,
                                ControlCats,
                                ControlDisplay,
                                ControlReadOnly,
                                ControlMandatory,
                                ControlDisabled]

/**
* @class This class is a {@link ControlGeneric} factory
* @constructor
*/

function ControlFactory() {
}

ControlFactory.getControls = function(control) {
  var controlList = new Array();

  if (control) {
    var controls = control.split(":");
    if (controls.length == 1) {
      controlList.push(ControlFactory.getControl(controls[0]));
    }
    else {
      for (var i=0; i<controls.length-1; i++) {
        var controlObj = null;
        var controlValue = controls[i];
        if (controls.length>i+1) {
          var idx = controls[i].lastIndexOf(";");
          if (idx>-1) {
            controlValue = controls[i].substr(idx+1);
          }
          var params = controls[i+1];
          if (controls.length>i+2) {
            idx = params.lastIndexOf(";");
            if (idx>-1) {
              params = params.substr(0,idx);
            }
          }
          controlValue += ":" + params;
        }
         controlList.push(ControlFactory.getControl(controlValue));
      }
    }
  }
  return controlList;
}



/**
 * Creates a new Control instance. The class of this object must inherit from
 * {@link ControlGeneric}.<br/>
 * You can implement <b>ControlFactory_getSpecificControl (controlType, controlParams) </b>
 * if you want manage new controls or extend an existing one.
 * <br/><br/>
 * <u>sample</u> :<br/>
 * <br/>
 * _function_ ControlFactory_getSpecificControl(controlType, controlParams) {<br/>
 * var control = null;<br/>
 * switch (controlType)<br/>
 * {<br/>
 *   case ControlFactory.TYPE_DATE:<br/>
 *     control = new MyControlDate(controlParams);<br/>
 *     break;<br/>
 *   case "DISPLAY" : <br/>
 *     control = new ControlDisplay(controlParams);<br/>
 *     break;<br/>
 * }<br/>
 * return control;<br/>
 * <br/>
 *
 * @return a control instance
 * @type ControlGeneric
 *
 * @see ESField#getControlList
 */
ControlFactory.getControl = function(controlValue) {
  var control = null;

  if (controlValue) {
    var idx = controlValue.indexOf(':');
    if (idx > 0) {
      var controlType = controlValue.substring (0,idx);
      controlType=controlType.replace(/^[\s]+/g,"");
      controlType=controlType.replace(/[\s]+$/g,"");

      var controlTypeUpper = controlType.toUpperCase();
      var controlParams = controlValue.substring (idx+1);
      try {
        control = ControlFactory_getSpecificControl(controlTypeUpper, controlParams);
      }
      catch (e) {}
      if (!control) {
        if (controlTypeUpper.length > 3 && controlTypeUpper.substring (0,4) == ControlFactory.TYPE_LINK) {
            control = new ControlLink();
            control.init(controlParams);
        }
        else {
          switch (controlTypeUpper)
          {
            case ControlFactory.TYPE_DATE:
              control = new ControlDate(controlParams);
              break;
            case ControlFactory.TYPE_HTML:
              control = new ControlHTML(controlParams);
              break;
            case ControlFactory.TYPE_XML:
              control = new ControlXML(controlParams);
              break;

            case ControlFactory.TYPE_THES:
              control = new ControlLink();
              control.init(controlParams);
              break;
            case ControlFactory.TYPE_TM :
            case ControlFactory.TYPE_TM_NEW :
              control = new ControlTM(controlParams);
              break;
            case ControlFactory.TYPE_CTR:
              control = new ControlCTR(controlParams);
              break;
            case ControlFactory.TYPE_IDIR:
              control = new ControlIDIR(controlParams);
              break;
            case ControlFactory.TYPE_JS:
              control = new ControlJS(controlParams);
              break;
            case ControlFactory.TYPE_LIST:
              control = new ControlList(controlParams);
              break;
            case ControlFactory.TYPE_DEFAULT:
              control = new ControlDefault(controlParams);
              break;
            case ControlFactory.TYPE_CATEGORIZE:
              control = new ControlCats(controlParams);
              break;
            case ControlFactory.TYPE_DISPLAY:
              control = new ControlDisplay(controlParams);
              break;
            case ControlFactory.TYPE_MANDATORY:
              control = new ControlMandatory(controlParams);
              break;
            case ControlFactory.TYPE_READONLY:
              control = new ControlReadOnly(controlParams);
              break;
            case ControlFactory.TYPE_DISABLED:
              control = new ControlDisabled(controlParams);
              break;
            case ControlFactory.TYPE_DETAILS:
              control = new ControlDetails(controlParams);
              break;
            default:
              control = new ControlGeneric(controlParams);
              break;
          }

        }
      }
      control.setControlType(controlType);
    }
    //No control but parameters
    else {
      control = new ControlPhantom(controlValue);
      control.setControlType("phantom");
    }
  }
  return control;
}

