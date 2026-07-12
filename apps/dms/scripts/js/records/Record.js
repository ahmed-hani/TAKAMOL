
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
   * Constant for replace mode
   * @type String
   */
  Record.MODE_REPLACE = "REPLACE";


  /**
   * Get a Record object from id.
   *
   * @param {String} recordId   a record identifier, which makes it possible to have several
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
   * This is a recursive method which searches Record from parent node.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) which represents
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
    if (parent && !record) {
      record = this.getFromObj(parent);
    }
    return record;
  }

  /**
   * Creates a new instance of Record.
   *
   * @class This class is a {@link ESField} container. A record can be identified
   * with its id. This id is used to find HTML element which represents the
   * record.
   * <br/><br/>
   * <u>HTML sample</u> :<br/>
   * &lt;table id="Record.R1" csDBName="DBNAME_test" csTableName="TABLENAME_test" csCode="1"/&gt;<br/>
   * &lt;script&gt;RECORD = new Record();<br/>
   * RECORD.init('R1');
   * &lt;/script&gt;<br/><br/>
   *
   * To init the record, we read HTML element attributes whose name starts with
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
    this.hasDefaultConfiguration = null;
    /**
     * @private
     */
    this.versionType = "MAJ";

    /**
     * @private
     */
    this.profileURI = null;
    this.bProfileLoaded = false;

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
    
    
    /**
     * @private
     * display manager structure
     */
    this.dm = {path: "", fields:new Array(), active:true}
    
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
    if (this.context != null) {
      var sProfileURI = this.context.getParam("R.ProfileURI");
      var sProfileCtx = this.context.getParam("R.ProfileContext");
      if (sProfileURI == null) {
        sProfileURI = this.getProfileURI();
        if (sProfileURI != null) {
          this.context.setParams("R.ProfileURI",sProfileURI);
          if (sProfileCtx == null) {
            this.context.setParams("R.ProfileContext","PRF");
    }
        }
      }
    }
    return this.context;
  }

  /**
   * Init the record from its id.
   *
   * @param {String} id           a record identifier, which makes it possible to have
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
      this.initConfigurations(mode);
      
    }
  }

  /**
   * Execute root configuration
   */
  Record.prototype.initConfigurations = function(mode){
      if(mode){
          if(mode.localeCompare(Record.MODE_SEARCH_FT) != 0  && mode.localeCompare(Record.MODE_SEARCH_SQL) != 0){
              var tableName = this.getDBTable();
              var self = this;
              if(tableName){
                  if(tableName == "DOCUMENT"){
                      $.ajax({
                          type : 'GET',
                          url : 'rest/archives/documents/inputs',
                          async: false,
                          success : function(data) {
                              for(var i=0; i< data.length;i++){
                                  self.dm.fields[data[i]] = "";
                              }
                          }
                      });
                  }
              }
              this.executeConfiguration();
              if(mode == Record.MODE_UPDATE){
                  this.initConfigurationsInUpdateMode(mode);
              }
              
          }
      }
  }
  
  /**
   * this function is executed when the current record is in update mode.
   */
  Record.prototype.initConfigurationsInUpdateMode = function(mode){
      var fields = this.dm.fields;
      if(fields){
          var field
          for (var i in fields) {
              var field = this.getField(i);
              if(field){
                  this.applyConfiguration(field);
              }
          }
      }
  }
  
/**
 * Apply configuration
 */
  Record.prototype.applyConfiguration = function(field){
          this.executeConfiguration(field);
          var tmpfields = this.dm.fields;
          this.updateConfigurations(tmpfields);
  }
  
  /**
   * Update configurations when field changed
   */
  Record.prototype.updateConfigurations = function(fields){
      if(fields){
          var fieldParent;
          for (var i in fields) {
              var fieldTmp= fields[i];
              if(fieldTmp){
                  var path = fieldTmp.path;
                  if(path && path != ""){
                      this.executeConfiguration(fieldTmp);
                  }else{
                      if(fieldParent){
                          var pathParent = fieldParent.path;
                          if(pathParent && pathParent != ""){
                              fieldTmp.path = "";
                              this.executeConfiguration(fieldTmp);
                          }
                      }
                  }
              }
              fieldParent = fields[i];
          }
      }
  }
  
  /**
   * Run the configuration
   * if field is null , This means that the root configuration is executed
   * dm.active is true if the root configuration is active
   */
  Record.prototype.executeConfiguration = function(field){
      if(this.dm.active){ 
          var path ="";
          var self = this;
          var defaultConfiguration = true;
          var data = {skeleton:true};
          if (field) {
              defaultConfiguration = false;
              data.fieldName = field.getName();
              data.fieldValue = field.getRealValue();
              if(field.path && field.path !=""){
                  path = field.path;
              }else{
                  path = self.dm.path;
              }
          }
           var tablekey = this.getObj().getAttribute("csTableKey");
           if (tablekey) {
             $.ajax({
               type : 'GET',
               url : 'rest/core/manage/tables/' + tablekey +'/dm/configs/' + path,
               data : data,
               dataType : "json",
               async: false,
               success : function(data) {
                       if (data.id) {
                           if(defaultConfiguration){
                               self.dm.active = data.active;
                           }
                           
                           if(self.dm.active){
                               var configuration = data;
                               self.dm.path = data.path;
                               var length = configuration.displayedFields.length;
                               var obj = configuration.displayedFields;
                               for(var i=0; i<length; i++){
                                   var fieldName = configuration.displayedFields[i].fieldName ;
                                   var displayed = configuration.displayedFields[i].displayed;
                                   var tmp_field = self.getField(fieldName);
                                   
                                   if (tmp_field.getObj()) {
                                       // check if the control Dispalay Manager is active and if the field hasn't an ControlDetails.
                                       // if the conditions are true, the control displayManager is not applied on the field
                                       var fieldhasControDisplay = false;
                                       if(tmp_field.getControl(ControlDisplay)){
                                           fieldhasControDisplay = true;
                                       }
                                       if(!fieldhasControDisplay){
                                           var parentObj = ControlDisplay.getParentObj(tmp_field);
                                           if(displayed){
                                               parentObj.style.display = "";
                                               tmp_field.setEnabled(true);
                                           }else{
                                               parentObj.style.display = "none";
                                               tmp_field.setEnabled(false);
                                           }
                                       }
                                   }
                               }
                               if (field) {
                                   field.dmIsApplied =true;
                                   field.path = path;
                                   self.dm.fields[field.getName()] = field;
                               }
                           }
                       }else{
                           if (field && self.dm.active) {
                               field.path = "";
                               self.dm.fields[field.getName()] = field;
                           }
                       }
               },
               error : function(jqXHR, textStatus, errorThrown) {
               }
           });
        }
      }
  }

  /**
   * Init the record fields.
   * You can implement record_beforeInitFields(record) to do specific
   * processing before initFields();
   *
   * For each control, the <b>onInitField</b> method is called back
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
    try {
        record_afterInitFields(this);
      }
      catch(e) {}
  }

  /**
   * Set record mode.
   *
   * @param {String} mode  a mode identifier
   * @see #MODE_UPDATE
   * @see #MODE_INSERT
   * @see #MODE_SEARCH_SQL
   * @see #MODE_SEARCH_FT
   */
  Record.prototype.setMode = function(mode) {
    this.mode = mode;
  }

  /**
   * Set record version
   *
   * @param {String} version  a version identifier
   * @see #VERSION_MAJ
   * @see #VERSION_MIN
   * @see #VERSION_MDF
   */
  Record.prototype.setVersion = function(version) {
	  debugger;
    this.versionType = version;
  }

  /**
   * Get the Record version type
   *
   * @return  the Record version type
   * @type String
   */
  Record.prototype.getVersion = function() {
	  debugger;
    return this.versionType;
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
   * If the record has a parent, we call RecordSet.getVisibleDateFormat()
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
        visibleDateFormat = "dd/MM/yyyy";
      }
    }
    return visibleDateFormat;
  }

  /**
   * Get the records internal date format.
   * This format is defined by csInternalDateFormat attribute (yyyyMMdd by default)
   * If the record has a parent, we call RecordSet.getVisibleDateFormat()
   * @see RecordSet#getInternalDateFormat
   *
   * @return    the records internal date format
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
        internalDateFormat = "yyyyMMdd";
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

  Record.prototype.fieldToUpperCase = function(obj) {
    return fFieldToUpperCase(obj);
  }
  function fFieldToUpperCase(obj) {
    var beforeUpper = obj;
    var start =  obj.indexOf("$");
    obj=obj.toUpperCase();
     while(start!=-1){
       var end = obj.indexOf("}", start);
       if(end!=-1 && start <= end){
         var variable = obj.substring(start+2,end);
         var varBeforeUpper = beforeUpper.substring(start+2,end);
         obj = obj.replace(variable, varBeforeUpper);
       }
       start =  obj.indexOf("$", end);

     }
     return obj;
  }

  /**
   * Get one field from its name.
   * Each record field must have a unique csName attribute.
   * <br/>
   * <u>sample</u>
   * <td id="Record.R1.F1" csName="FIELD1">FIELD1_VALUE</td>
   * @param {String} fieldName  the field name
   * @param {boolean} notLoad does not load info if there is no value
   * @return the record corresponding to csName attribute, null if it doesn't
   * exist
   * @type ESField
   */
  Record.prototype.getField = function(fieldName, notLoad) {
    //to Upper is necessary for POSTGRES Data base
    var field = null;
    var isLabel =  false;

    if (fieldName) {
      fieldName=this.fieldToUpperCase(fieldName);
      this.loadFields();

      if (fieldName.substring(fieldName.length-4, fieldName.length) == "_LBL"){
          fieldName = fieldName.substring(0, fieldName.length-4);
          isLabel = true;
          field = this.fields[fieldName];
          if (field) {
              field.isLabel = isLabel;
          }

      }
      else if (fieldName.substring(fieldName.length-5, fieldName.length) == "_REAL"){
          fieldName = fieldName.substring(0, fieldName.length-5);
          field = this.fields[fieldName];
          if (field) {
            field.isLabel = isLabel;
          }
      }
      else {
        field = this.fields[fieldName];
        if (field) {
          field.isLabel = isLabel;
        }
      }
    }

    //try to get field from XMLHTTP
    if (!field && !notLoad) {
      field=new ESFieldXML();
      field.init(this, fieldName);
      if (field) {
          field.isLabel = isLabel;
      }
    }

    return field;
  }

  /**
   * Get one field from its index.
   * Each record field must have an id which looks like 'RECORDID.F<b>fieldIndex</b>
   * <br/>
   * <u>sample</u>
   * <td id="Record.R1.F1" csName="FIELD1">FIELD1_VALUE</td>
   *
   * @param {int} fieldIndex  the field index
   *
   * @return the record corresponding to field index, null if it doesn't
   * exist
   * @type ESField
   */
  Record.prototype.getFieldFromIndex = function(fieldIndex) {
      this.loadFields();
      var field = null;
      var currentFieldIndex = 1;
      for (var i in this.fields) {
        var fieldTmp= this.fields[i];
        if (fieldTmp != null && fieldTmp instanceof ESField) {
            if (fieldIndex == currentFieldIndex++) {
                field = this.fields[i];
            }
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
      fields.sort(compFunc);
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
        //if the field has changed physically or must be empty
        if (field.isModified() || !field.isEnabled()) {
          fields.push(field);
        }
      }
    }
    return fields;
  }

  /**
   * Get all non null fields
   * A field is not empty if it has a real value or a visible value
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
        var obj;
        var fieldId = this.id + ".F" + i;
        if(this.recordSet != null && this.recordSet.Doc != null){
            obj = this.recordSet.Doc.getElementById(fieldId);
            if(obj && !this.recordSet.isUnicityId) {
                var children = this.getObj().getElementsByTagName(obj.tagName);
                for (var j=0; j<children.length; j++) {
                    var child = children[j];
                    if (child.parentNode == this.getObj()) {
                        if (child.id == fieldId) {
                            obj = child;
                            break;
                        }
                    }
                }
          }
        }
        else{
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
   * Determine if record has alphanumeric unique key field.
   *
   * @return  true if record has alphanumeric unique key field,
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

  Record.prototype.getProfileURI_XmlHTTP = function() {
    if (this.context != null) {
      var sGetXmlHTTPPrfUri = this.context.getParam("R.GetXmlHTTPPrfUri");
      if (sGetXmlHTTPPrfUri != null && sGetXmlHTTPPrfUri == "true") {
        this.bProfileLoaded = true;
        var sURL= "PRFMngProfiles?PRFService=MngDatas"
                + "&Command=GetObjectProfile"
                + "&ObjectURI=esdb:///"
                             +this.getDBName()+"/"
                             +this.getTableName()+"/"
                             +this.getCleanKey();
        var xmlHttp = XmlHttp.create();
        xmlHttp.open('POST', sURL , false);
        xmlHttp.setRequestHeader('charset', 'UTF-8');
        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
        xmlHttp.send('');
        var responseText = xmlHttp.responseText;
        var fctXMLDoc = XmlDocument.create();
        fctXMLDoc.loadXML(responseText);
        var eltRoot = fctXMLDoc.documentElement;
        for(var i=0; i < eltRoot.childNodes.length; i++) {
          if (eltRoot.childNodes[i].nodeName == "Info") {
          } else if (eltRoot.childNodes[i].nodeName == "Profile") {
            var eltPrf = eltRoot.childNodes[i];
            for(var j=0; j < eltPrf.childNodes.length; j++) {
              if (eltPrf.childNodes[j].nodeName == "ProfileURI") {
                this.profileURI = eltPrf.childNodes[j].firstChild.nodeValue;
                break;
              }
            }
            break;
          }
        }
      }
    }
  }

  /**
   * Get the Record profile URI.
   * This profile URI by csProfileURI attribute.
   *
   * @return  the Record profile URI
   * @type String
   */
  Record.prototype.getProfileURI = function() {
    if (this.profileURI == null || this.profileURI == "")  {
      if (!this.bProfileLoaded) {
        this.getProfileURI_XmlHTTP();
      }
    }
    return this.profileURI;
  }
  /**
   * Get the Record profile context.
   * This profile URI by csProfileContext attribute.
   *
   * @return  the Record profile Context
   * @type String
   */
  Record.prototype.getProfileContext = function() {
    return this.profileContext;
  }
  /**
   * Get the Record DBMS table name.
   * This DBMS table name is defined by csDBTable attribute.
   * If this attribute is not defined, return the table name
   *
   * @return  the Record DBMS table name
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
   * A record is considered to be selected if record_isSelected attribute equals "true"
   *
   * @return  true if record is selected
   * @type boolean
   */
  Record.prototype.isSelected = function() {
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
   * Get the record identifier.
   *
   * @return  the record identifier
   * @type String
   */
  Record.prototype.getId = function () {
    return this.id;
  }

  /**
   * Get the record last identifier.
   * A record Identifier looks like Record.Rindex or RecordSEt.RSindex.Rindex (index between 1 to n)
   *
   * @return  the record last identifier (Rindex)
   * @type String
   */
  Record.prototype.getSimpleId = function() {
    var idx = this.id.lastIndexOf('.');
    return this.id.substring(idx+1);
  }


  /**
   * Get the HTML Element which represents the record Object.
   *
   * @return  a DOM Element
   * @type DOM Element
   */
  Record.prototype.getObj = function () {
    return this.obj;
  }


  /**
   * This method has been created for use with getKey or getCleanKey
   * It uses escape standard js method to encode record key to put in one URL
   *
   * @return  record key for URL
   * @type String
   */
  Record.escapeURL  = function(key) {
      return escape(key);
  }


  /**
   * This method has been created for use with getKey or getCleanKey
   * It replaces all '&' by '&amp;'
   *
   * @return  record key for xml
   * @type String
   */
  Record.escapeXML  = function(key) {
      return key.replace(/&/g, '&amp;').replace(/>/g, '&gt;').replace(/</g, '&lt;');
  }


  /**
   * Get the record key.
   * This key is defined by csCode attribute.
   * @param   escapeUtil  escape method. you can use Record.escapeURL for encoding url or Record.escapeXML for encoding xml
   *
   * @return  the record key
   * @type String
   */
  Record.prototype.getKey = function (escapeUtil) {
      var key = this.key;
      if (escapeUtil) {
          key = escapeUtil(key);
      }
      return key;
  }

  /**
   * Get the record key without "'"
   * @param   escapeUtil  escape method. you can use Record.escapeURL for encoding url or Record.escapeXML for encoding xml

   * @return  the record clean key
   * @type String
   */
  Record.prototype.getCleanKey = function (escapeUtil) {
    var key = this.getKey();
    if (key && this.isUkFieldAlpha()) {
      key = key.substr(1, key.length-2);
    }
    if (escapeUtil) {
        key= escapeUtil(key);
    }
    return key;
  }

  /**
   * Get the record ESDB uri.
   *
   * @param   {boolean} dbtable  true/false if you wan't/don't want URI with SQL table name
   * @return  the record clean key
   * @type String
   */
  Record.prototype.getURI = function (dbtable) {
    var tableName = this.getTableName();
    if (dbtable) {
      tableName = this.getDBTable();
    }
    return "esdb:///" + this.getDBName() + "/" + tableName + "/" + this.getCleanKey() ;
  }

  /**
   * Set the record key.
   *
   * @param {String}  the record key
   */
  Record.prototype.setKey = function (key) {
    if (this.isUkFieldAlpha()) {
        if (key[0] != "'" && key[key.length-1] != "'") {
            key = "'" + key + "'";
        }
    }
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
   * Each record field must have an id which looks like 'RECORDID.F<b>fieldIndex</b>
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
   * @param {boolean} isExpressionMode  true if you want to enclose all values with
   *                                    double quotes, false otherwise
   * @param {boolean} selectedOnly      set the value from selected Records only
   *
   */
  Record.prototype.setValueFromRecordSet = function(fieldNameDest, recordSetSrc, fieldNameSrc, isExpressionMode,selectedOnly) {
    var fieldDest = this.getField(fieldNameDest);
    fieldDest.setValueFromRecordSet(recordSetSrc, fieldNameSrc, isExpressionMode,selectedOnly);
  }

  /**
   * Set the fieldNameDest real value from fieldNameSrc real value.
   * Concat the fieldNameSrc real value with
   * record separator
   *
   * @param {String} fieldNameDest      the destination field name
   * @param {RecordSet} recordSetSrc    the source recordSet
   * @param {String} fieldNameSrc       the source field name
   * @param {boolean} isExpressionMode  true if you want to enclose real value with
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
   * if you want to do processing after selecting one record
   *
   * @param {boolean} selected      true, false to select/unselect the record
   * @param {boolean} IsSelection   true, false for global/specific selection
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
   * You must implement record_scan(record,mode,force).
   * @param {String} mode  Scan tool (OCX or JAVA)
   * @param {boolean} force  force mode
   */
  Record.prototype.scan = function(mode,force) {
    try {
      record_scan(this,mode,force);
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
   * Display the template for list URI.
   * You must implement record_listURILinks(record).
   *
   */
  Record.prototype.listURILinks = function() {
    try {
      record_listURILinks(this);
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
   * You must implement record_printPDF(record, printable, printAnnots).
   *
   */
  Record.prototype.printPDF = function( printable, printAnnots) {
    try {
      record_printPDF(this, printable, printAnnots);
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
   * Search all non null fields, and run an FT search query or a SQL search query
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
   * Make search criteria from one record and a couple of fields.<br/>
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
        searchCriteria += searchCriteria?" OR  ":"";
        searchCriteria+=searchCriterion;
      }
    }
    return searchCriteria;

  }


  /**
   * Save modifications of one record if necessary.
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
   * @return  true/false if the modification is effective or not
   * @type boolean
   */
  Record.prototype.update = function(doAfterUpdateOK, doAfterUpdateKO) {
    try {
      if (this.inprocessing == false) {
        this.inprocessing = true;
        var obj = this;
        window.parent.confirmMessage("${tr.Confirm}", "${tr.PleaseConfirmToContinue}", "${tr.Yes}", true, function(){
        	return obj.sendModify(doAfterUpdateOK, doAfterUpdateKO);
        });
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
   * @return  true/false if the modification is effective or not
   * @type boolean
   */
  Record.prototype.insert = function(doAfterInsertOK, doAfterInsertKO) {
    try {
      if (this.inprocessing == false) {
        this.inprocessing = true;
        var obj = this;
        window.parent.confirmMessage("${tr.Confirm}", "${tr.PleaseConfirmToContinue}", "${tr.Yes}", true, function(){
        	return obj.sendModify(doAfterInsertOK, doAfterInsertKO);
        });
      }
    }
    finally {
      this.inprocessing = false;
    }
  }
  
  Record.prototype.insertSeparator = function(doAfterInsertOK, doAfterInsertKO) {
	    try {debugger;
	      if (this.inprocessing == false) {
	        this.inprocessing = true;
	        var obj = this;
        	return obj.sendModify(doAfterInsertOK, doAfterInsertKO);
	      }
	    }
	    finally {
	      this.inprocessing = false;
	    }
	  }
  /**
   * Remove spaces and carriage returns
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
    var useXmlHttp = this.getAttribute('useXmlHttpForUpdate');
    if (useXmlHttp == 'no') {
      return this.sendModifyUsingPost(doAfterOK, doAfterKO);
    }
    var bRet = false;
    var key = null;

    var bContinue=true
    try {
        var xmlModify = this.getXMLModify();
    }
    catch(e) {
        if (this.alertError) {
            bContinue =  false;
            alert(e);
        }
        else {
        	window.parent.alertMessage("${tr.warning}",e,"${tr.OK}");
            throw e;
        }
    }

    if (bContinue) {
        var doBeforeSendModify = "${sd.doBeforeSendModify}";
        if (doBeforeSendModify == "yes") {
//            bContinue = record_beforeSendModify(this);
        	bContinue = true;
        }
    }

    var checkUnicity = true;
    while (bContinue) {
        var xmlHttp = XmlHttp.create();

        var url = "Modify?" + 'DBName='+ this.getDBName() + '&Mode=' + this.getMode() +'&TableName=' + this.getTableName()+'&VersionType=' + this.getVersion();
        url += "&CheckUnicity=" + (checkUnicity?"yes":"no");
        xmlHttp.open('POST', url, false);

        xmlHttp.setRequestHeader('charset', 'UTF-8');
        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
        xmlHttp.send(xmlModify);

        var responseText = xmlHttp.responseText;
        if (responseText.substr(0, 2) == 'OK' || responseText.substr(0, 6) == 'NewKey') {
          bContinue = false;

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

        else if (responseText.indexOf("RecordUnicityException") >0 || responseText.indexOf("RecordContentAlreadyexists") >0) {
            try {
                bContinue =  doAfterKO(responseText, "RECORD_UNICITY");
                checkUnicity = !bContinue;
            }
            catch (e) {bContinue = false;}
        }
        else if (responseText.indexOf("ProfileObjectException") >0) {
            bContinue = false;
            bRet = true;
            var iNewKeyPos = responseText.indexOf("NewKey=");
            if (iNewKeyPos > 0) {
              responseText = trim(responseText.substr(0,iNewKeyPos));
            }
            doAfterKO(responseText, "PROFILE_ERROR");
        }
        else
        {
          try {
              bContinue = doAfterKO(responseText);
          }
          catch (e) {bContinue = false;}
        }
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
  sendForm.VersionType.value= this.getVersion();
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
    sendForm.appendChild(this.createHiddenInput('VersionType', 'VersionType'));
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
        key =  this.getCleanKey(Record.escapeXML);
        fields =  this.getModifiedFields(true);
      }
      else {
        fields =  this.getNonEmptyFields(true);
      }

      if(self.record_onSave) {
        record_onSave(this);
      }

      xml += this.getXmlPrcHeader(this.getMode()+ "DATA")
      xml += '  <record UniqueKeyValue="' + key + '">\n';

      for (var i=0; i<fields.length; i++) {
        var field =  fields[i];
        xml+= '    <' + field.getName() + '>' + field.getXMLValue() + '</' + field.getName() + '>\n';
      }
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
   * A record is considered as 'modified' if there is at least one modified field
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
    xml += '            <value><string>' + this.getTableName() + '</string></value>\n';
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
    xml += '        </value>\n';
    xml += '    </param>\n';
    xml += '  </params>\n';
    xml += '</methodCall>';

    return xml;
  }


Record.prototype.reset = function(){
 var fields=this.getAllFields();
 for (var i=0; i<fields.length; i++) {
       fields[i].setRealValue('');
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
  this.initialLabelValue = null;
    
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
   * Constant for Date type
   * @type String
   */
  ESField.TYPE_TIME = "Time";
  
  /**
   * private
   */
  ESField.prototype.init = function(record, obj) {
    this.id =  obj.id;
    if (obj) {
      this.record = record;
      this.obj = obj;
      this.doBeforeInitValue();

      var realObj = this.getRealObj();
      var  mode   = record.getMode();
      if(realObj.tagName == "SELECT" && mode == Record.MODE_UPDATE) {
        this.initialValue = realObj.getAttribute("csValue");
      } else {
        this.initialValue = this.getRealValue();
      }
      this.initialLabelValue = this.getVisibleValue();
      if(this.getSqlSize() <=0 || this.getSqlType() == "CLOB") {
          realObj.removeAttribute("maxlength");
      }


    }
  }


  /*
   * Clear field real value and visible value
   *
   * @see ESField#setRealValue
   * @see ESField#setVisibleValue
   */
  ESField.prototype.clear = function(){
      this.setRealValue('');
      this.setVisibleValue('');
      this.changeField();
  }


  /**
   * Determine if field needs UPPER in WHERE SQL
   *
   * @return true/false if field needs UPPER in WHERE SQL
   * @type boolean
   * @see ControlGeneric#isUpper
   *
   */
  ESField.prototype.isUpper = function() {
    var isUpper = true;

    if("${sd.IsUpper}" == "no"){
      isUpper = false;
      var controllist = this.getControlList();
      for(var i=0; i<controllist.length && !isUpper; i++) {
        isUpper = controllist[i].isUpper();
      }
    } else {
      var controllist = this.getControlList();
      for(var i=0; i<controllist.length && isUpper; i++) {
        isUpper = controllist[i].isUpper();
      }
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
   * @param {boolean}isEnabled true/false to enable/disable field
   * @see #isEnabled
   */
  ESField.prototype.setEnabled = function(isEnabled) {
     this.enabled = isEnabled;
     var obj =  this.getObj();
     var children = obj.childNodes;
     ESField.recurseParsing(obj, function(child) {
         try {child.disabled = !isEnabled}catch(e) {};
     });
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
   * @param {boolean}isReadOnly true/false if you want to set field as read only or not
   * @see #isReadOnly
   */
  ESField.prototype.setReadOnly = function(isReadOnly) {
     this.readOnly = isReadOnly;
     var obj =  this.getObj();
     var children = obj.childNodes;
     ESField.recurseParsing(obj, function(child) {
         try {
             if (child.tagName == "SELECT" || (child.tagName == "INPUT" && child.type == "checkbox")) {
                child.disabled = isReadOnly;
             }
             child.readOnly = isReadOnly;
         }catch(e) {};
     });
  }

  /**
   * private
   */
  ESField.recurseParsing = function(child, fn) {
      fn(child);
      var children = child.childNodes;
      for (var i=0; i<children.length; i++) {
         ESField.recurseParsing(children[i], fn);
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
          if (firstOption && firstOption.value != "") {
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
   * Get the field identifier.
   * A field Identifier looks like RecordID.Findex (index between 1 to n)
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
    var searchCriterion = fieldSearch.getSearchCriterion();
  searchCriterion = searchCriterion.replace('>','&gt;');
  searchCriterion = searchCriterion.replace('<','&lt;');

    var xml = "<Update>\n";
    xml += "  <Field>" + fieldSearch.getName() + "</Field>\n";
    xml += "  <Command>" + command + "</Command>\n";
    xml += "  <WhereValue><![CDATA[" + searchCriterion + "]]></WhereValue>\n";
    xml += "  <SearchValue><![CDATA[" + fieldSearch.getRealValue() + "]]></SearchValue>\n";
    xml += "  <ReplaceValue><![CDATA[" + fieldReplace.getRealValue() + "]]></ReplaceValue>\n";
    xml += "</Update>\n";
    return xml;
  }

  /**
   * Get an ESField object from id.
   *
   * @param {String} fieldId    a field identifier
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
   * Get an non existent field. This field has been added after the record was loaded.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) which represents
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
   * This is a recursive method which searches field from parent Node.
   *
   * @param {DOM Element} obj   a HTML Element (or a child node) which represents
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
    
    var parent=obj.parentNode;
    
    if (parent && !field) {
      field = this.getFromObj(parent);
    }
    return field;
  }


  /**
   * Get the field visible date format.
   * This format is defined by <b>VisibleFormat</b> control parameter.
   * If this visible date format is not overloaded, return the record visible date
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
   * Get the field search date format.
   * This format is defined by <b>SearchFormat</b> control parameter.
   * If this search date format is not overloaded, return the record visible date
   * format.
   * @see Record#getVisibleDateFormat
   *
   * @return    the field search date format
   * @type String
   */
  ESField.prototype.getSearchDateFormat = function() {
    var searchFormat = null;
    var control = this.getControl();

    if (control && control instanceof ControlDate) {
        searchFormat = control.getParam("SearchFormat");
    }
    if (!searchFormat) {
        searchFormat = this.getRecord().getVisibleDateFormat();
    }
    return searchFormat;
  }
  


  /**
   * Get the field internal date format.
   * This format is defined by <b>InternalFormat</b> control parameter.
   * If this internal date format is not overloaded, return the record internal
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
   * Get the HTML Element which represents the field.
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
      if (multi == "checked" || multi == "true") {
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
     if (this.type == null && this.getObj() != null) {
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
   * This group is defined by <b>csSep</b> attribute; by default '/'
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
    var found = false;  
      
    var searchCriterion = "";
    var mode = field.getMode();
    if (mode == Record.MODE_SEARCH_FT) {
       if (operator == "[]" || operator == "{}") {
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
           found = true;
       }
       //operator EQ
       else if (field.isDateType()) {
           var value = field.getRealValue();
           if (value) {
               searchCriterion = field.getName()
                 + ":[" 
                 + field.getSearchValue(value, Record.MODE_SEARCH_FT, ">=")
                 + " TO " + field.getSearchValue(value, Record.MODE_SEARCH_FT, "<=") + "]";
           }
           found = true;
       }
    }
    
    if (!found) {
        if (mode == Record.MODE_SEARCH_SQL && operator == "[]") {
            searchCriterion = field.getSQLCriterion(intraOperator, ">=");
            var searchCriterionTo = fieldTo.getSQLCriterion(intraOperator, "<=");
            if ((searchCriterionTo && searchCriterion)) {
                searchCriterion += " AND ";
            }
            searchCriterion +=  searchCriterionTo;
        }
        else if (mode == Record.MODE_SEARCH_SQL && operator == "[[") {
            searchCriterion = field.getSQLCriterion(intraOperator, ">=");
            var searchCriterionTo = fieldTo.getSQLCriterion(intraOperator, "<");
            if ((searchCriterionTo && searchCriterion)) {
                searchCriterion += " AND ";
            }
            searchCriterion +=  searchCriterionTo;
        }
        else if (mode == Record.MODE_SEARCH_SQL && operator == "][") {
            searchCriterion = field.getSQLCriterion(intraOperator, ">");
            var searchCriterionTo = fieldTo.getSQLCriterion(intraOperator, "<");
            if ((searchCriterionTo && searchCriterion)) {
                searchCriterion += " AND ";
            }
            searchCriterion +=  searchCriterionTo;
        }
        else if (mode == Record.MODE_SEARCH_SQL && operator == "]]") {
            searchCriterion = field.getSQLCriterion(intraOperator, ">");
            var searchCriterionTo = fieldTo.getSQLCriterion(intraOperator, "<=");
            if ((searchCriterionTo && searchCriterion)) {
                searchCriterion += " AND ";
            }
            searchCriterion +=  searchCriterionTo;
        }
        else {
            searchCriterion = field.getSearchCriterion(intraOperator , operator);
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


  /**
   * return true if value is one of these types:
   * 1.11111e+10
   * 1.11111E10
   * +1028,58
   * -1028.25
   */
 ESField.prototype.isNumeric = function(value) {
   value = value.replace(/%/g,'');
   return (!isNaN(parseFloat(value)) && isFinite(value));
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

          //we just ignore date fields for numeric queries
          //if ( !((fieldType == ESField.TYPE_DATE) && (this.isNumeric(value)))) {
            //we do not ignore numeric fields
            if (fieldType != ESField.TYPE_NUMERIC || this.isNumeric(value)) {
              var searchOneCriterion = this.getOneSQLCriterion(operator, value);
              if (searchOneCriterion) {
                searchCriterion += searchCriterion?" " + intraOperator + " ":"";
                searchCriterion += searchOneCriterion;
              }
            }
            else {
              //we try to extract numeric value from query
              // ex "3%" ==> query numeric field with "3"
              var searchOneCriterion = this.getOneSQLCriterion4Integer(operator, value);
              if (searchOneCriterion) {
                searchCriterion += searchCriterion?" " + intraOperator + " ":"";
                searchCriterion += searchOneCriterion;
              }
            }
          //}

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

      else if (this.getType() == "Boolean") {
          if (  value.indexOf('%')<0 ) {
              searchOneCriterion += this.getName() +  operator + "'" +  value + "'";
          }
      }


      else if (this.isDateType()) {
          var visibleFormat=this.getVisibleDateFormat();
          var format = this.getSearchDateFormat();
         
          var date = getDateFromFormat(value , format);
          if (!date) {
              format = visibleFormat;
              date = getDateFromFormat(value , format);
          }
          if (date) {
              var dateFrom = new Date(date);
              if (operator == "=") {
                  searchOneCriterion += this.buildDateCriterion(">=", dateFrom, false, format);
                  searchOneCriterion += " AND ";
                  searchOneCriterion += this.buildDateCriterion("<", dateFrom, true, format);
              }
              else if (operator == "!=") {
                  searchOneCriterion += this.buildDateCriterion("<", dateFrom, false, format);
                  searchOneCriterion += " OR ";
                  searchOneCriterion += this.buildDateCriterion(">=", dateFrom, true, format);
              }
              else if (operator == ">") {
                  searchOneCriterion += this.buildDateCriterion(">=", dateFrom, true, format);
              }
              else if (operator == "<=") {
                  searchOneCriterion += this.buildDateCriterion("<", dateFrom, true, format);
              }
              else {
                  searchOneCriterion += this.buildDateCriterion(operator, dateFrom, false, format);
              }
          }
          /*else {
              searchOneCriterion += this.getName();
              searchOneCriterion += " LIKE ";
              searchOneCriterion += "'" + value + "'";
          }*/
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
              searchOneCriterion += this.getSQLCrit(operator , value);
        }
      }

      // General case
      else {
        value = this.getSearchValue(value, Record.MODE_SEARCH_SQL,operator);

        if (this.isMulti() && this.getType() != ESField.TYPE_NUMERIC && value && value != "%") {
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
  ESField.prototype.getOneSQLCriterion4Integer = function(operator, value, isGroup) {
    var searchOneCriterion = null;

    var valClean = trim(value).replace(/%/g,"");
    if ( ! isNaN(valClean) && valClean != "") {
       searchOneCriterion = this.getSQLCrit(operator , valClean.toString());
    }

    return searchOneCriterion;
  }

  
  
  

  
  /**
   * private
   */
  ESField.prototype.buildDateCriterion = function (operator, date, inc, format) {


      if (format.indexOf("ss")>-1) {
          if (inc) {
              date.setSeconds(date.getSeconds()+1)
          }
      }
      else if  (format.indexOf("mm")>-1) {
          date.setSeconds(0);
          if (inc) {
              date.setMinutes(date.getMinutes() + 1);
          }
      }
      else if  (format.indexOf("HH")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          if (inc) {
              date.setHours(date.getHours() + 1);
          }
      }
      else if  (format.indexOf("dd")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          if (inc) {
              date.setDate(date.getDate() + 1);
          }
      }
      else if  (format.indexOf("MM")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          date.setDate(1);
          if (inc) {
              date.setMonth(date.getMonth() + 1);
          }
      }
      else if  (format.indexOf("yy")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          date.setDate(1);
          date.setMonth(0);
          if (inc) {
              date.setFullYear(date.getFullYear() + 1);
          }
      }
      //by default take an interval of one day
      else {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          if (inc) {
              date.setDate(date.getDate() + 1);
          }
      }

      var escapeDate;
      var escapeSequence; 
      var type = this.getType();
      if (type == ESField.TYPE_DATE) {
          escapeDate = formatDate(date,"yyyy-MM-dd");
          escapeSequence = this.getName() + " " + operator + " {d '" + escapeDate + "'}";
      }
      else if (type == ESField.TYPE_TIME){
          escapeDate = formatDate(date,"HH:mm:ss");
          escapeSequence = this.getName() + " " + operator + " {t '" + escapeDate + "'}";
      }
      
      else if (type == ESField.TYPE_DATETIME){
          escapeDate = formatDate(date,"yyyy-MM-dd HH:mm:ss");
          escapeSequence = this.getName() + " " + operator + " {ts '" + escapeDate + "'}";
      }


      return escapeSequence;
  }
  
  /**
   * private
   */
  ESField.prototype.computeDateCriterion = function (date, inc, format) {
      
      
     
      if  (format.indexOf("dd")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          if (inc) {
              date.setDate(date.getDate() + 1);
          }
      }
      else if  (format.indexOf("MM")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          date.setDate(1);
          if (inc) {
              date.setMonth(date.getMonth() + 1);
          }
      }
      else if  (format.indexOf("yy")>-1) {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          date.setDate(1);
          date.setMonth(0);
          if (inc) {
              date.setFullYear(date.getFullYear() + 1);
          }
      }
      //by default take an interval of one day
      else {
          date.setSeconds(0);
          date.setMinutes(0);
          date.setHours(0);
          if (inc) {
              date.setDate(date.getDate() + 1);
          }
      }

      
      
      
      
      
      return date;
  }
  /**
   * private
   */
  ESField.prototype.getSQLCrit = function (operator, value, operation) {
    var criteria = "";
    var isLike =false;
    var sqlType = this.getSqlType();
    if (value.indexOf('%')>-1 || sqlType == "TEXT" || sqlType == "NTEXT" || sqlType == "CLOB") {
      if(operator == "=") {
        operator = "LIKE"
      }
      else if(operator == "!="){
        operator = "NOT LIKE"
      }
      isLike = true;
    }

    if(this.getType() == "Numeric") {
      if (isLike) {
          value = "'" + value + "'";
      }
      <if "${sd.${DBName}-DBType}"=="PostgreSQL">
      if (isLike) {
        criteria += "cast("+this.getName() + " as char) " + operator + " " + value;
      } else {
        criteria += this.getName() +  " " + operator + " " + value;
      }
    <else>
      criteria += this.getName() +  " " + operator + " " + value;
    </if>
    }
    else {
      var isupper = this.isUpper();
      if (isupper)  {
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
    //  if (this.mandatory==null) {
        var mandatory = this.getObj().getAttribute('csMandatory');
        if (mandatory == "checked" || mandatory == "true") {
          this.mandatory = true;
        }
        else {
          this.mandatory = false;
        }
     // }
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

    var obj =  this.getObj();

    ESField.recurseParsing(obj, function(child) {
        try {ESField.setMandatoryClass(child, mandatory)}catch(e) {};
    });

  }


  ESField.setMandatoryClass = function(obj, mandatory) {
      var prefixClassName;
      var className;

      if (obj && obj.tagName == "TEXTAREA") {
          prefixClassName = "tam";
      }
      else if (obj &&obj.tagName == "INPUT") {
          prefixClassName = "tbm";
      }
      else if (obj && obj.tagName == "SELECT") {
          prefixClassName = "tbm";
      }
      else if (obj && obj.tagName == "DIV" && obj.className.indexOf("divm") != -1) {
          prefixClassName = "divm";
      }

      if (prefixClassName) {
          var classname = obj.className;
          classname = classname.replace(prefixClassName + (mandatory?"unchecked":"checked"), "");

          classname += " " + prefixClassName + (mandatory?"checked":"unchecked");
          obj.className = classname;
      }
  }

  /**
   * Determine if field represents a date.
   * A field is considered as 'date' if its type is 'Date/Time' or it has date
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
    if (this.getType() == ESField.TYPE_DATE || this.getType() == ESField.TYPE_DATETIME  || this.getType() == ESField.TYPE_TIME) {
      bRet = true;
    }
    return bRet;
  }



    ESField.prototype.isCtrDetails = function() {
    var bRet = false;
    var control = this.getControl();
    if (control  && control instanceof ControlDetails) {
     var multi = this.getObj().getAttribute('csCtrDetails');

    if (multi == "checked" || multi == "true") {
      bRet=true;
      }
    }

    return bRet;
  }


  /**
   * Determine if field is modified.
   * A field is considered as 'modified' if initial value is different from real value.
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
   * Update HTML Element which represents the field real value.
   *
   * @param {String}newValue  the new value to update
   */
  ESField.prototype.setRealValue = function(newValue) {
    var realObj = this.getRealObj();
    if (this.getRealValue() != newValue) {
        this.setValue(realObj, newValue);
        var controlList = this.getControlList();
        for (var j=0; j<controlList.length; j++) {
           controlList[j].onSetValueField(this);
        }
    }
  }
  
  
  

  /**
   * Retrieve visible value from real value.
   * Call computeVisibleValue for each control
   *
   */
  ESField.prototype.computeVisibleValue = function() {
      var realObj = this.getRealObj();
      var controlList = this.getControlList();
      for (var j=0; j<controlList.length; j++) {
         controlList[j].computeVisibleValue(this);
      }
  }

  /**
   * Set visible value.
   * Update HTML Element which represents the field visible value.
   *
   * @param {String}newValue  the new value to update
   */
  ESField.prototype.setVisibleValue = function(newValue) {
    var bControl = false;
    var controlList = this.getControlList();
    for (var j=0; j<controlList.length; j++) {
      bControl = bControl || controlList[j].onSetVisibleValue(this, newValue);
    }
    if(!bControl){
      var visibleObj = this.getVisibleObj();
      this.setValue(visibleObj, newValue);
    }
  }

  /**
   * Get the real value.
   * Get the value of HTML Element which represents the field real value.
   *
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
   *                                    with double quotes, false otherwise
   * @return the real value
   * @type String
   * @see #getRealValues
   */
  ESField.prototype.getRealValue = function(isExpressionMode) {
    var realValues = this.getRealValues(isExpressionMode);
    var realValue = this.getValueFromArray(realValues, false)
    return realValue;
  }
  
  
  /**
   * Get the stored value.
   * Get the value of HTML Element which represents the field real value.
   * If the real object is an input checkbox, use value attribute to get the stored value.
   * 
   * @return the stored value
   * @type String
   * @see #getRealValue
   */
  ESField.prototype.getStoredValue = function() {
      var obj = this.getRealObj();
      var storedValue;
      if (obj.tagName == "INPUT" && obj.type == "checkbox") {
          storedValue = obj.value;
      }
      else {
          storedValue = this.getRealValue();
      }
      return storedValue;
  }    

  /**
   * Get an array of real values.
   *
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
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
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible values
   * @type Array of String
   * @see #getVisbleValue
   */
  ESField.prototype.getVisibleValues = function(isExpressionMode) {
    var obj = this.getVisibleObj();
    if (obj == null) {
        obj = this.getRealObj();
    }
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
   * Get the value of HTML Element which represents the field visble value.
   *
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible value
   * @type String
   * @see #getVisbleValues
   */
  ESField.prototype.getVisibleValue = function(isExpressionMode) {
    var visibleValues = this.getVisibleValues(isExpressionMode);
    var visibleValue = this.getValueFromArray(visibleValues, false);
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
  ESField.prototype.setValueFromRecordSet = function(recordSetSrc, fieldNameSrc, isExpressionMode,selectedOnly) {
    var isLabel = false;
  if(!selectedOnly){
    selectedOnly=false;
  }
    var fieldValues = null;
    var realValues = new Array();
    var visibleValues = new Array();
    var recordSrc = recordSetSrc.getNextRecordFromStartRecord(null, selectedOnly);
    var i=0;
    while (recordSrc) {

      var fieldSrc = recordSrc.getField(fieldNameSrc);
      if (i==0) {isLabel = fieldSrc.isLabel;}
      realValues[i] = fieldSrc.getRealValue();
      visibleValues[i] = fieldSrc.getVisibleValue();
      recordSrc = recordSetSrc.getNextRecordFromStartRecord(recordSrc, selectedOnly);
      i++;
    }

    if(isLabel){
        fieldValues = visibleValues;
    }
    else {
        fieldValues = realValues;
    }
    this.setValueFromArray(fieldValues)
    if (!this.isLabel) {
        this.setVisibleValue(this.getValueFromArray(visibleValues, isExpressionMode));
    }
  }
 /**
  * set field value from the xml returned by the GetRecords.
  * @public
  */
 ESField.prototype.setValueFromGetRecordsXML = function(records, fieldNameSrc) {
    var realValues = new Array();
    var i=0;
    for (i=0;i<records.length;i++) {
      try{
        var valsrc = records[i].getElementsByTagName(fieldNameSrc)[0].firstChild.nodeValue;
        realValues[i] =valsrc;
      }catch(e){
         realValues[i]="";
      }
    }
    this.setValueFromArray(realValues);

  }

  /**
   * @private
  */
  ESField.prototype.setValueFromRecord = function(recordSrc, fieldNameSrc, isExpressionMode) {
    var fieldValues = [];
    var fieldSrc = recordSrc.getField(fieldNameSrc);

    var visibleValues = fieldSrc.getVisibleValues(isExpressionMode);
    var realValues = fieldSrc.getRealValues(isExpressionMode);

    
    
    if(fieldSrc.isLabel){
        fieldValues = visibleValues;
    }
    else {
        fieldValues = realValues;
    }
    this.setValueFromArray(fieldValues, isExpressionMode)

    if (!this.isLabel) {
        this.setVisibleValue(this.getValueFromArray(visibleValues, isExpressionMode));
    }
  }
  /**
   * @private
  */
  ESField.prototype.getValueFromArray = function(values, isExpressionMode) {
    var value = "";
    var separator = this.getSeparator();
    for (i=0; i<values.length; i++) {
      value+=value?separator:"";
      value += this.getValueFromString(values[i], isExpressionMode);
      if (!this.isMulti()) {
          break;
      }
    }
   
    return value;
  }


  /**
   * @private
  */
  ESField.prototype.getValueFromString = function(value, isExpressionMode) {
    if (isExpressionMode) {
      value =  '"' + value + '"';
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
        var rvalue = values[i].replace(/'/g, "''")  ;
        if (!(this.getType()==ESField.TYPE_NUMERIC)) {
            sqlValue+= "'" +  rvalue + "'" ;
        } else{
          sqlValue+= rvalue;
        }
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
    if (this.isEnabled() && obj) {
      switch (obj.tagName)
      {
        case "DIV":
        case "PRE":
          if(obj.innerText !== undefined) {
            value =  obj.innerText; // IE
          } else {
            value = obj.textContent; // FF
          }
          value = trim(value);
          break;
        case "SPAN":
          if(obj.innerText !== undefined) {
            value =  obj.innerText; // IE
          } else {
            value = obj.textContent; // FF
          }
          value = trim(value);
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
      case "SPAN":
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
   * Copy field from fieldSrc.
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
    var paramValue = defaultValue;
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
   * Get the HTML Element which represents the field real value.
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
    return this.realObj;
  }

  /**
   * Get the HTML Element which represents the field visible value.
   *
   * @return the real HTML Element
   * @type DOM Element
   * @see #getVisibleValue
   */
  ESField.prototype.getVisibleObj = function() {
    if (!this.visibleObj && !this.realObj) {
      this.searchObj(this.getObj());
    }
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

      if (child.id == this.getName() + "_lbl") {
        this.visibleObj = child;
      }
      else if (child.id == this.getName() + "_real") {
        if (!this.realObj || !this.visibleObj) {
            if (this.realObj) {
                this.visibleObj = this.realObj;
            }
            this.realObj = child;
        }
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
   * Get the HTML Element which represents the field visible value. If it doesn't
   * exist get the HTML Element which represents the field real value.
   *
   * @return the assistant HTLM Element
   * @type DOM Element
   */
  ESField.prototype.getAssistObj = function() {
    var obj = this.getVisibleObj();
    if (!obj) {
      obj = this.getRealObj();
    }
    return obj;
  }



  /**
   * Set values from its control.
   * Calls control.setValue and sends event to all fields to flag this change.
   *
   * @param obj   object which is used by control.setValue(field, obj)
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
   * Send event to all fields to flag this change.
   * Calls control.onChangeField for each record field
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
    
    var record = this.getRecord();
    if (record) {
        record.applyConfiguration(this);
    }
    
  }


  /**
   * Display control assistant.
   * Calls control.display
   *
   * @see ControlGeneric#display
   */
  ESField.prototype.assist = function(controlClass, index) {
    try {
    field_setCurrent(this);
    }
    catch  (e) {}
    var control = this.getControl(controlClass, index);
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
                control.help(this);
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
  ESField.prototype.getControl = function(controlClass, index) {
    var control = null;
    if (!index) { index =0;}


    var founded =0;
    var controlList = this.getControlList();
    for (var i=0; i<controlList.length; i++) {
        if (!controlClass || controlList[i] instanceof controlClass) {
           if(index == founded) {
               control = controlList[i];
               control.setIndex(index);
               break;
           }
           founded++;

        }
    }
    return control;
  }



  /**
   * Get control list.
   * Analyse csControl attribute and create control instances
   *
   * @see ControlFactory#getControl
   */
  ESField.prototype.getControlList = function() {
    if (!this.controlList) {
      if (this.obj!=null) {
        var control = this.obj.getAttribute('csControl');
        this.controlList = ControlFactory.getControls(control, this);
      }
      else {
        this.controlList = [];
      }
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
      if (realValue.length != 0 && !this.isNumeric(realValue)){
        throw "${tr.FieldMustBeNumeric}" + " (" + this.getDesc() + ")";
      }
    }
  }


  /**
   * @private
  */
  ESField.prototype.checkSize = function() {
    var mode = this.getMode();
    var check = true;
    if((mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) && this.isMulti()){
      check = false;
    }
    if (check) {
        if(this.getSqlSize() > 0 && this.getSqlType() != "CLOB" && this.getType() != "Boolean"){ //pour palier au probleme JDBC/HSQLDB SQL Size null
          if (this.getSqlSize() < this.getRealValue().length){
            throw "${tr.MaxLengthDescription} [" + this.getSqlSize() + "]" + " (" + this.getDesc() + ")";
          }
        }
      }
  }

  /**
   * Check field.
   * First check if field is mandatory, and if it's non null.
   * Second Call control.check.
   * If checking is not OK, calls  record_ErrorOnCheckField(field) which can be
   * implemented.
   *
   * @see ControlGeneric#check
   */
  ESField.prototype.check = function() {
    if (this && this.isEnabled()) {
      try {
        this.checkControl();
        //aaa - issue m72 ->
        var isSaveMode=sessionStorage.getItem('isDraftSave');
        if(isSaveMode != "true"){
          this.checkMandatory();
        }
        //aaa - issue m72 <-
        
        //this.checkMandatory();
        this.checkSize();
        this.checkNumeric();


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
   if (this.initialLabelValue!=null){
       this.setVisibleValue(this.initialLabelValue);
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
 
 /**
  * get field initial value
  *
 **/
  ESField.prototype.getInitialValue=function(fieldValue){
        return  this.initialValue;
   }
/**
 * test if the field must be copied
 *
**/
ESField.prototype.mustbecopied =function(){
   control=this.getControl(HtmlElement)
   var cscopy
   if(control){
       cscopy=control.getParam("csCopy");
   }else{
      cscopy = this.getRealObj().getAttribute('csCopy');

   }
   var b=true;
  if(!cscopy){
      b=true;
  }else{
      switch (cscopy.toLowerCase()) {
              case "yes":
                b=true;
                break;
              case "no":
                b=false;
                break;
              case "ifempty":
                if(this.getRealValue()&&this.getRealValue().length>0){
                  b=false;
                }else{
                   b=true;
                }
                break;
             case "ifnotempty":
                if(this.getRealValue()&&this.getRealValue().length>0){
                  b=true;
                }else{
                   b=false;
                }
               break;
            default:b=true;break;

       }
  }
   return b;
  }
/**
 * test if the field must be copied
 *
**/
ESField.prototype.mustbepasted =function(){
   var control=this.getControl(HtmlElement);
   var cscopy;
   if(control){
       cscopy=control.getParam("csPaste");
   }else{
      cscopy = this.getRealObj().getAttribute('csPaste');

   }
   var b=true;
  if(!cscopy){
      b=true;
  }else{
      switch (cscopy.toLowerCase()) {
              case "yes":
                b=true;
                break;
              case "no":
                b=false;
                break;
              case "ifempty":
                if(this.getRealValue()&&this.getRealValue().length>0){
                  b=false;
                }else{
                   b=true;
                }
                break;
             case "ifnotempty":
                if(this.getRealValue()&&this.getRealValue().length>0){
                  b=true;
                }else{
                   b=false;
                }
               break;
            default:b=true;break;

       }
  }
   return b;
  }
/**
 * refresh un ESField
 *
**/
ESField.prototype.refresh = function(queryString){
    if (window.jQuery) {
       var rec=this.getRecord();
       var dbname=rec.getDBName();
       var tableName=rec.getTableName();
       var vUrl="ControlManager?command=getHtmlElement";
       var mode = this.getMode();
       if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
           mode = "search";
       }
       mode = mode.toLowerCase();
       var data = { 
           "Mode" : mode,
           "fieldName" : this.getName(),
           "DBName" : dbname,
           "TableName" : tableName,
           "value" : this.getRealValue(),
           "label" : this.getVisibleValue()
       }
      
       if(queryString){
           jQuery.extend(data, queryString);
       }
       
       var self= this;
       $.ajax({
           type : 'POST',
           url : vUrl,
           data : data,
           contentType : "application/x-www-form-urlencoded;  charset=UTF-8",
           dataType : "html",
           async  : false,
           success : function(data, textStatus, jqXHR) {
               if(mode != "search" && self.obj.firstChild){
                   var firstEl = ESField.getFirstChild(self.obj);
                   firstEl.innerHTML=data;
               }
               else{
                   self.obj.innerHTML=data;
               }
               self.realObj=null;
               self.visibleObj=null;
               self.getRealObj();
               self.getVisibleObj();
               
           }
       });
    }
}


ESField.getFirstChild = function(obj) {
    return fgetFirstChild(obj);
}
function fgetFirstChild(el){
    var firstChild = el.firstChild;
     while(firstChild != null && firstChild.nodeType == 3){ // skip TextNodes
        firstChild = firstChild.nextSibling;
     }
     return firstChild;
}




//* ---------------------------------------------------------------------- */
/**
 * Setup ESFieldXML inheritance
 */


ESFieldXML.prototype = new ESField;
ESFieldXML.prototype.constructor = ESFieldXML;
ESFieldXML.superclass = ESField.prototype;

function ESFieldXML() {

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
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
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
      if (this.realValue == null && this.record.getKey() != null){
      var url = "GetRecords?DBName=" + this.record.getDBName();
      url+="&TableName=" + this.record.getTableName();
      url+="&FieldList=" + this.getName();
      url+="&Keys="+this.record.getKey(Record.escapeURL);
      url+="&Indicator=FieldList";
      url+="&LinkType=both";

      var xmlHttp = XmlHttp.create();
      xmlHttp.open('POST', url, false);
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.send(null);
      var doc = xmlHttp.responseXML;
      if (doc && doc.documentElement) {
          var name = this.getName();
          var lbl = doc.getElementsByTagName("FieldList").item(0).getAttribute("label");
          if(lbl == name){
              name= doc.getElementsByTagName("FieldList").item(0).getAttribute("plain_label");
          }
        var elts = doc.getElementsByTagName(name);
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

//* ---------------------------------------------------------------------- */
  /**
   * Setup ESFieldPojo inheritance
   */


  ESFieldPojo.prototype = new ESField;
  ESFieldPojo.prototype.constructor = ESField;
  ESFieldPojo.superclass = ESField.prototype;

  function ESFieldPojo(record, fieldName) {
    this.record = record;
    this.name = fieldName;
    this.realValues = null;
    this.visibleValues = null;
  }


  /**
   * Get an array of real values.
   *                                    with double quotes, false otherwise
   * @return the real values
   * @type Array of String
   * @see #getRealValue
   */
  ESFieldPojo.prototype.getRealValues = function() {
    return this.realValues;
  }

  /**
   * Get an array of visible values.
   *
   * @return the visible values
   * @type Array of String
   * @see #getVisbleValue
   */
  ESFieldPojo.prototype.getVisibleValues = function() {
    return this.visibleValues;
  }

  /**
   * Get an array of real values.
   *
   * @return the real values
   * @type Array of String
   * @see #getRealValue
   */
  ESFieldPojo.prototype.setRealValues = function(values) {
    this.realValues = values;
  }

  /**
   * Get an array of visible values.
   *
   * @param {boolean} isExpressionMode  true if you want to enclose all real values
   *                                    with double quotes, false otherwise
   * @return the visible values
   * @type Array of String
   * @see #getVisbleValue
   */
  ESFieldPojo.prototype.setVisibleValues = function(values) {
    this.visibleValues = values;
  }



/**
 * Creates a new instance of ControlGeneric.
 *
 * @class This class is the control class reference.
 * All other control classes must extend ControlGeneric.
 *
 * @param {String} controlValue  a string representing control parameters
 * @constructor
 */


function ControlGeneric(controlValue) {
   this.init(controlValue);
   this.params = null;
   this.controlType = null;
   this.index = 0;
   this.field = null;
}

/**
 * Constant for javascript function in control parameters
 * @type String
 */
ControlGeneric.JAVASCRIPT_PREFIX='javascript.';

/**
 * Constant for field evaluate in control parameters
 * @type String
 */
ControlGeneric.FIELD_PREFIX='$F.';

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
 * This method is called when a record is created.
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlGeneric.prototype.onInitField = function(field) {

}


/**
 * This method is called when a field is modified.
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field         the associated field control
 * @param {ESField} changedField  the field which has been modified
 * @see ESField#setControlValue
 */
ControlGeneric.prototype.onChangeField = function(field, changedField) {
}


/**
 * This method is called when a field value is updated.
 * This method can be extended.
 *
 * @param {ESField} field  the field which is updated
 */
ControlGeneric.prototype.onSetValueField = function(field) {
}

/**
 * This method is called when setting a visible value.
 * This method can be extended.
 *
 * @param {ESField} field the field which will be set
 * @param {String} newValue the new value to be set
 *
 * @return true/false if method is extended
 * @see ESField#setVisibleValue
 */
ControlGeneric.prototype.onSetVisibleValue = function(field, newValue) {
    return false;
}


/**
 * This method is called by ESField#setVisibleValue.
 * It is used to retrieve visible value from realvalue.
 * This method can be extended.
 *
 * @param {ESField} field the field which will be set
 *
 * @see ESField#setVisibleValue
 */
ControlGeneric.prototype.computeVisibleValue= function(field) {
}


/**
 * @private
 */
ControlGeneric.prototype.loadParams = function(paramName) {

  if (this.params == null) {
    this.params = new Array();
    if(this.controlValue) {
      var params=this.controlValue.split(';')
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
 * @param {String} paramName      parameter name
 * @param {String} defaultValue   default value, null by default
 *
 * @return the pameter value if it exits, otherwise return defaultValue
 * @type String
 */
ControlGeneric.prototype.getParam = function(paramName, defaultValue) {
  var paramValue = this.parseParameter(paramName);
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
 * @param {String} paramName      parameter name
 *
 * @return an array containing all parameter values
 * @type Array
 */
ControlGeneric.prototype.getParamList = function(paramName) {
  var paramList = null;
  var paramValue = this.parseParameter(paramName);
  if (paramValue) {
    paramList = paramValue.split(",");
  }
  return paramList;
}

/**
 * Set value from obj. This method is generally used by assistant.
 * This method set field real value by default, but can be extended.
 *
 * @param {ESField} field  the field to process
 * @param {String} obj   the value to set
 *
 * @see ESField#setRealValue
 */
ControlGeneric.prototype.setValue = function(field, obj) {
  field.setRealValue(obj);
}

/**
 * This method is called when a field needs assistance
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field  the field which needs assistance
 * @see ESField#assist
 */
ControlGeneric.prototype.display = function(field) {
}

/**
 * This method is called when a field needs control configuration
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field  the field which need control configuration
 */
ControlGeneric.prototype.configure = function(field) {
}


/**
 * This method is called when a record is updated or inserted
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field  the field to check its control
 * @see ESField#check
 */
ControlGeneric.prototype.check = function(field) {
}

/**
 * This method is called when a field need light control assistance
 * This method does nothing, but can be extended.
 *
 * @param {ESField} field  the field which need light assistance
 * @see ESField#help
 */
ControlGeneric.prototype.help = function(field) {
    this.display(field);
}


/**
 * This method there is a record search
 * This method returns value by default, but can be extended.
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
 * Determine if control contains IsUpper parameter
 *
 * @return true/false if control contain IsUpper
 * @type boolean
 * @see ControlGeneric#isUpper
 *
 */
ControlGeneric.prototype.isUpper = function() {
  var isUpper = true;
  if("${sd.IsUpper}" == "no"){
    isUpper = false; // default false
    if(this.getParam("IsUpper", "${sd.IsUpper}") == "yes")  {
      isUpper = true;
    }
  } else {
    isUpper = true; // default true
    if(this.getParam("IsUpper", "${sd.IsUpper}") == "no")  {
      isUpper = false;
    }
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
 * Get parameter value from its name. Analyze the parameter and replace by its evaluation.
 * Replace all javascript.xxxx and $F.xxxx$ expressions
 *
 * example 1:
 * SearchField = javascript.ControlLink.getFilterCriterion('APPNAME','EQ', 'APPNAME', 'AND');
 * parseParameter("SearchField") = AND APPNAME = 'admin'
 *
 * SearchField = APPNAME = $F.EXTRAITDE$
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
  this.loadParams();
  var paramValue=this.params[paramName];

  if(paramValue!= null && paramValue.length>0){
    result = this.parseJS(paramValue);
    result = this.parseFields(result);
  }
  return result;
}

/**
 * Replace all javascript.xxxx
 *
 * @param {String} paramValue   a non evaluated expression
 *
 * @return the evaluated expression
 * @type String
 *
 */
ControlGeneric.prototype.parseJS=function(paramValue){
    var  result = '';
    var pointPos=0;
    var strLeft=paramValue;
    while(true){
      pointPos=strLeft.indexOf(ControlGeneric.JAVASCRIPT_PREFIX);
        if(pointPos<0){
        result+=strLeft;
        strLeft='';
          break;
        }
      var endPos=strLeft.indexOf(')');
      var functionName=strLeft.substring(pointPos+ControlGeneric.JAVASCRIPT_PREFIX.length,endPos+1);
        var functionValue=this.evalJS(functionName);
      result+=strLeft.substr(0,pointPos);
        result+=functionValue;
      strLeft=strLeft.substring(endPos+1,strLeft.length);
    }
    return result;
}
 
/**
 * @private
 */
ControlGeneric.prototype.evalJS=function(paramValue){
    var result = null;
    var patFunc = /\s*([^\(]*)\s*\(?([^\)]*)\)?;?(.*)/i;
    // we expect something like 'myfunction(param1,...);'
    var res = patFunc.exec(paramValue);
    var backwardCompatibility = true;
    if (res.length>0) {
        var thereIsMore = res[3];
        if (!thereIsMore || thereIsMore=="") { // i.e we just have myfunction(arg1,...)
            var func = res[1];
            var args = res[2];
            fn = (typeof func == "function") ? func : ControlGeneric.getFunction(window, func);
            if (fn) {
                var array = eval("[" + args + "]")
                result = fn.apply({field:this.field, control:this}, array);
                backwardCompatibility = false;
            }
        }
    }
    if (backwardCompatibility) { //for backward compatibility
        result =eval(js);
    }
    return result;
}

/**
 * @private
 */
ControlGeneric.getFunction=function(object, string){
   var explodedString = string.split('.');
   for (i = 0, l = explodedString.length; i<l; i++){
      object = object[explodedString[i]];
   }
   return object;
}

/**
 * Replace all $F.xxxx$
 *
 * @param {String} paramValue   a non evaluated expression
 *
 * @return the evaluated expression
 * @type String
 *
 */
ControlGeneric.prototype.parseFields=function(paramValue){
    var  result = '';
    var pointPos=0;
    while(true){
        pointPos=paramValue.indexOf(ControlGeneric.FIELD_PREFIX, pointPos);
        if(pointPos<0){
          result+=paramValue;
          paramValue='';
          break;
        }
        var endPos=paramValue.indexOf('$', pointPos+1);
        var fieldname=paramValue.substring(pointPos+ControlGeneric.FIELD_PREFIX.length,endPos);
        var functionValue=this.getField(fieldname).getRealValue();
        result+=paramValue.substr(0,pointPos);
        result+=functionValue;
        paramValue=paramValue.substring(endPos+1,paramValue.length);
        pointPos = endPos;
    }
    return result;
}




/**
 * Set the control index.
 *
 * @param {String} index   an index to identify a control
 *
 * @return the control value
 * @type String
 * @see ESField#getControl
 *
 */
ControlGeneric.prototype.setIndex=function(index){
    this.index = index;
}



ControlGeneric.prototype.getIndex=function(){
    return this.index;
}

/**
 * Attach a field object to the current control.
 *
 * @param {ESField} field
 *
 */
ControlGeneric.prototype.setField = function(field) {
    this.field = field;
}

/**
 * Return the field object attached to the current control.
 *
 * @return a field
 * @type ESField
 *
 */
ControlGeneric.prototype.getField=function(name){
    return this.field.getRecord().getField(name);
}


/**
 * Return the record object attached to the current control.
 *
 * @return a record
 * @return {Record}
 *
 */
ControlGeneric.prototype.getRecord=function(){
    return this.field.getRecord();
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
 * @class This class manages only parameters. There are no constants to define it.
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
 * @class This class manages the default control.<br/>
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
 * Verify if the current field is empty (real value). If so,
 * set the default value defined by the control.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlDefault.prototype.onInitField = function(field) {
  var mode = field.getMode();

  if (mode == Record.MODE_UPDATE || mode == Record.MODE_INSERT) {
    var realValue =  null;
    storedValue = field.getStoredValue();
    
    if (!storedValue) {
      field.setRealValue(this.defaulValue);
      field.changeField();
    }
    field.computeVisibleValue();
    var visibleValue = field.getVisibleValue();
    if (!visibleValue) {
        field.setVisibleValue(field.getRealValue());
    }
  }
}

/**
 * Setup ControlUri inheritance
 */

ControlUri.prototype = new ControlGeneric;
ControlUri.prototype.constructor = ControlUri;
/**
 * @private
 */
ControlUri.superclass = ControlGeneric.prototype;


ControlUri.CONTROLTYPE = "uri";

function ControlUri(controlValue) {
    this.init(controlValue);
}
ControlUri.prototype.getRank = function() { return 0 };

/**
 * Setup ControlEncryption inheritance
 */

ControlEncryption.prototype = new ControlGeneric;
ControlEncryption.prototype.constructor = ControlEncryption;
/**
 * @private
 */
ControlEncryption.superclass = ControlGeneric.prototype;


ControlEncryption.CONTROLTYPE = "encryption";

/**
 * Creates a new instance of ControlEncryption.
 *
 * @class This class manages the encryption control. <br/>
 * <u>sample</u><br/>
 * encryption:webapp<br/>
 * <br/>
 *
 * @param {String} controlValue  a string representing default value;
 * @constructor
 *
 * @see ControlFactory#TYPE_ENCRYPTION
 */
function ControlEncryption(controlValue) {
    this.init(controlValue);
}

ControlEncryption.prototype.getRank = function() { return 1 };

/**
 * @private
 */
ControlEncryption.prototype.init = function(controlValue) {
    // Call superclass method
    ControlEncryption.superclass.init.call(this, controlValue);

    // init properties
    var encryption = controlValue;
    var idx = encryption.indexOf(';');
    if (idx>-1) {
      encryption = encryption.substr(0,idx);
    }
    this.encryption = encryption;
}


/**
 * @private
 */
ControlEncryption.prototype.getEncryptionValue = function(controlValue) {
   return this.encryption;
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlMailFolder inheritance
 */

ControlMailFolder.prototype = new ControlGeneric;
ControlMailFolder.prototype.constructor = ControlMailFolder
/**
 * @private
 */
ControlMailFolder.superclass = ControlGeneric.prototype;


ControlMailFolder.CONTROLTYPE = "mailfolder";

/**
 * Creates a new instance of ControlMailFolder.
 *
 * @class This class manages the MailFolder control. <br/>
 * <u>sample</u><br/>
 * mailfolder:<br/>
 * <br/>
 *
 * @param {String} controlValue  a string representing default value;
 * @constructor
 *
 * @see ControlFactory#TYPE_DEFAULT
 */
function ControlMailFolder(controlValue) {
    this.init(controlValue);
    this.serverF=null;
    this.portF=null;
    this.userF=null;
    this.pwdF=null;
    this.protocolF=null;
}

ControlMailFolder.prototype.getRank = function() { return 1 };

/**
 * @private
 */
ControlMailFolder.prototype.init = function(controlValue) {
    // Call superclass method
    ControlMailFolder.superclass.init.call(this, controlValue);

}
ControlMailFolder.prototype.getProtocolField = function() {
    if (this.protocolF == null) {
      this.protocolF = this.getParam("ProtocolField", "");
    }
    return this.protocolF;
}
ControlMailFolder.prototype.getServerField = function() {
    if (this.serverF == null) {
      this.serverF = this.getParam("ServerField", "");
    }
    return this.serverF;
}
ControlMailFolder.prototype.getPortField = function() {
    if (this.portF == null) {
      this.portF = this.getParam("PortField", "");
    }
    return this.portF;
}
ControlMailFolder.prototype.getUserField = function() {
    if (this.userF == null) {
      this.userF = this.getParam("UserField", "");
    }
    return this.userF;
}
ControlMailFolder.prototype.getPwdField = function() {
    if (this.pwdF == null) {
      this.pwdF = this.getParam("PasswordField", "");
    }
    return this.pwdF;
}

ControlMailFolder.prototype.getProtocol = function(field) {
     var sfield= this.getProtocolField();
  var val;
  if(sfield){
    oField=field.getRecord().getField(sfield);
    oField.check();
    val=oField.getRealValue();

   }
      return val;
}
ControlMailFolder.prototype.getServer = function(field) {
   var sfield= this.getServerField();
  var val;
  if(sfield){
    oField=field.getRecord().getField(sfield);
    oField.check();
    val=oField.getRealValue();

   }
      return val;
}
ControlMailFolder.prototype.getPort = function(field) {
     var sfield= this.getPortField();
  var val;
  if(sfield){
    oField=field.getRecord().getField(sfield);
    oField.check();
    val=oField.getRealValue();

   }
      return val;
}
ControlMailFolder.prototype.getUser = function(field) {
    var sfield= this.getUserField();
  var val;
  if(sfield){
    oField=field.getRecord().getField(sfield);
    oField.check();
    val=oField.getRealValue();

   }
      return val;
}

ControlMailFolder.prototype.getPwd = function(field) {
     var sfield= this.getPwdField();
  var pwd;
  if(sfield){
    oField=field.getRecord().getField(sfield);
    oField.check();
    pwd=oField.getRealValue();

   }
      return pwd;
}

/**
 * This method displays MailFolder assistance via assistants/mailfolder/folderList.htm template
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlMailFolder.prototype.display = function(field) {
    try{
        var mode = field.getMode();
        var url = "MMSAPI?Action=getFolderList";
            var fields = field.getRecord().getModifiedFields(false);
            var psswdUpdated = false;
            for (var i=0; i<fields.length; i++){
                  if(fields[i].name == this.getPwdField()){
                     psswdUpdated = true;
                     break;
                   }
             }
        if (mode == Record.MODE_UPDATE && !psswdUpdated){
             url += "&Dkey="+field.getRecord().key;
        }else{
             url += "&Password=" + escape(this.getPwd(field));
        }
        url += "&Protocol="+this.getProtocol(field);
        url += "&Server=" + this.getServer(field);
        url += "&Port=" + this.getPort(field);
        url += "&User=" + this.getUser(field);
        url += "&Template=assistants/mailfolder/folderList.htm"
        showAssistant(url, "Mail Folders", field.getAssistObj(), 200, 300);
     }catch(e){
       alert(e);
     }
}

/* ---------------------------------------------------------------------- */
/**
 * Setup ControlReplace inheritance
 */

ControlReplace.prototype = new ControlGeneric;
ControlReplace.prototype.constructor = ControlReplace;
/**
 * @private
 */
ControlReplace.superclass = ControlGeneric.prototype;


ControlReplace.CONTROLTYPE = "replace";

/**
 * Creates a new instance of ControlReplace.
 *
 * @class This class manages the replace control. <br/>
 * <u>sample</u><br/>
 * default:tes1<br/>
 * <br/>
 *
 * @param {String} controlValue  a string representing default value;
 * @constructor
 *
 * @see ControlFactory#TYPE_DEFAULT
 */
function ControlReplace(controlValue) {
    this.init(controlValue);

}

ControlReplace.prototype.getRank = function() { return 1 };
ControlReplace.prototype.doReplace = function(val) {
  strVal=this.getParam('what');
  strWith=this.getParam('with');
  var regex = new RegExp(strVal, "gi");
  return val.replace( regex, strWith);;
};
/**
 * @private
 */
ControlReplace.prototype.init = function(controlValue) {
    // Call superclass method
    ControlReplace.superclass.init.call(this, controlValue);

   }

ControlReplace.prototype.onInitField = function(field) {
  var obj=field.getRealObj();
  if(obj){
     obj.onchange=function(){
     var val=field.getRealValue();
     if(val&&val.length>0){
         var cont=field.getControl(ControlReplace)
         val=cont.doReplace(val);
        field.setRealValue(val);
     }
     };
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
 * @class This class manages the date control.<br/>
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
 * @param {ESField} field  the field to process.
 * @param {String} obj   the value to set
 *
 * @see ESField#setValueFromString
 */
ControlDate.prototype.setValue = function(field, obj) {
  field.setValueFromString(obj);
}

/**
 * This method displays date assistance via assistants/date/date.htm template
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlDate.prototype.display = function(field) {
    var url = "ShowPage?UseFM=yes&Template=assistants/date/date.htm&FieldName="+field.getName();
    url += "&FieldDesc=" + encodeURIComponent(field.getDesc());
    showAssistant(url, "Date", field.getAssistObj(), 350, 310);
}
/**
 * This returns a Date Object from a param (like default,GTE,LTE,LT,GT)
 * If the date format is invalid, it return 01/01/1970. You can include in the
 * param value an expression that contains TODAY. for example TODAY-4
 *
 * @param {ESField} field  the field which needs assistance
 * @param {String} paramName the param name(default,GTE,LTE,LT,GT)
 */
ControlDate.prototype.getDateValueFromParam = function(field,paramName) {
  var str = this.getParam(paramName);

  if(str){

     str=unescape(str)
     var dt;


    if(str.indexOf("#TODAY#")>=0){
      dt=new Date();
      var days=dt.getDate();
      str=str.replace("#TODAY#",days)
      dt.setDate(eval(str));
    }else if(str.indexOf("$TODAY")>=0){
      dt=new Date();
      var days=dt.getDate();
      str=str.replace("$TODAY",days)
      dt.setDate(eval(str));
    }else{
        var compareField = field.getRecord().getField(str);
        var realValue,visibleFormat;
        var obj = compareField.getObj();
        if (obj) {
            realValue =  compareField.getRealValue()
            visibleFormat=compareField.getVisibleDateFormat();
        }
        else {
            realValue = str;
            visibleFormat=field.getVisibleDateFormat();
        }
        var datetime=getDateFromFormat(realValue , visibleFormat);
      if (!datetime) {
            if (obj) {
               field_setError(compareField, true);
            }
            throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'";

      }
      dt=new Date(datetime);
    }
  }
  return dt;
}
/**
 * Verify if field value is in accordance with GTE,LTE,GT,LT dates.
 *
 * @param {ESField} field  the field to check
 * @param {Date} date of the field to check
 * @param {String} paramName GTE or LTE or GT or LT
 */
ControlDate.prototype.checkDateInteval = function(field,date,paramName) {
  var dt=this.getDateValueFromParam(field,paramName);
  if(dt){
    var visibleFormat=field.getVisibleDateFormat();
    var strdt=formatDate(dt,visibleFormat);
    switch(paramName){
      case "GT" :if(date <= dt){ throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'" + " > " + strdt; }; break;
      case "GTE":if(date < dt){  throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'" + " >= " + strdt; }; break;
      case "LT" :if(date >= dt){ throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'" + " < " + strdt; }; break;
      case "LTE":if(date > dt){  throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'" + " <= " + strdt; }; break;
    }
  }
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
//patch for timestamp//
    if (field.sqlType.toUpperCase() == "TIMESTAMP") {
        var csctrl = field.obj.getAttribute("cscontrol");
        var pos = csctrl.indexOf("VisibleFormat=");
        if (pos >= 0) {
            csctrl = csctrl.substring(pos+14);
            pos = csctrl.indexOf(";");
            if (pos >= 0) {
                csctrl = csctrl.substring(0, pos);
            }
            visibleFormat = csctrl;
        }
    }


    var date = getDateFromFormat(realValue , visibleFormat);
    if (!date) {
      throw "${tr.PleaseEnterADateIntheFormat}" + " '" + visibleFormat + "'";
    }
    this.checkDateInteval(field, date, "GT");
    this.checkDateInteval(field, date, "GTE");
    this.checkDateInteval(field, date, "LT");
    this.checkDateInteval(field, date, "LTE");
  }



}

/**
 * Tansform value into internal date format
 *
 * @param {ESField} field  the field to process
 * @param {String} value  the value to transform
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
    var date = getDateFromFormat(value , visibleFormat);
    
    var format=field.getSearchDateFormat();
    var date = getDateFromFormat(value , format);
    if (!date) {
        format = visibleFormat;
        date = getDateFromFormat(value , format);
    }
    
    
    if (date) {
      date = new  Date(date)  
      if(operator == ">=" || operator == "<") {
          field.computeDateCriterion(date, false, format)
      }
      else if (operator == ">" || operator == "<=") {
          field.computeDateCriterion(date, true, format);
      }

      searchValue = formatDate(date, internalFormat);
    }
    if (!searchValue) {
      searchValue = value;
    }
    return searchValue;
  }

/**
 * Use the 'default' parameter to store the insert value.
 * If default value equals 'TODAY', store the date in the visible format else
 * store parameter value directly.
 *
 * @param {ESField} field  the field which is initialized
 * @see Record#initFields
 */
ControlDate.prototype.onInitField = function(field) {
  var mode = field.getMode();
  var visibleFormat=field.getVisibleDateFormat();
  if ((mode == Record.MODE_INSERT) ||(mode == Record.MODE_UPDATE)) {
    var obj = field.getRealObj();
    var fieldMaxlength = obj.maxLength;

    if (visibleFormat.length != fieldMaxlength) {
        var value = obj.value;
        obj.maxLength = visibleFormat.length;
        obj.value = value;
    }
  }

  if (mode == Record.MODE_INSERT) {
    var realValue = field.getRealValue();
    if (!realValue) {
      var defaultDateValue = this.getDateValueFromParam(field,"default");
      if(defaultDateValue){
        var defaultValue=formatDate(defaultDateValue,visibleFormat);
        field.setInitialValue(defaultValue);
      }
    }
  }
}
/**
 * Determine if control contains IsUpper parameter
 *
 * @return true/false if control contains IsUpper
 * @type boolean
 * @see ControlGeneric#isUpper
 *
 */
ControlDate.prototype.isUpper = function() {
  return false;
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlHijriDate inheritance
 */

ControlHijriDate.prototype = new ControlGeneric;
ControlHijriDate.prototype.constructor = ControlHijriDate;
/**
 * @private
 */
ControlHijriDate.superclass = ControlGeneric.prototype;

ControlHijriDate.CONTROLTYPE = "hijridate";

function ControlHijriDate() {
	// init properties
	this.dbName = null;
	this.tableName = null;
	this.field = null;
	this.fieldName = null;
	this.relatedField = null;
	this.format = null;
	this.defVal = null;
}

function ControlHijriDate(controlValue) {
	this.init(controlValue);
}

/**
 * @private
 */
ControlHijriDate.prototype.init = function(controlValue) {
	// Call superclass method
	ControlHijriDate.superclass.init.call(this, controlValue);
}

ControlHijriDate.prototype.CONSTANTS = {
	HIJRI : "hijri",
	GREGORIAN : "gregorian"
}

ControlHijriDate.prototype.initFromField = function(field) {

	var record = field.getRecord();
	this.field = field;
	this.dbName = record.getDBName();
	this.fieldName = field.getName();
	this.tableName = record.getTableName();
	var mode = field.getMode();

	if (mode != Record.MODE_VIEW) {
		var idField = document.getElementById(field.name);
		idField.readOnly = true;
	}
	this.loadDefaultValue(field);
}

/**
 * Load the default Value if exist for the field
 * 
 * @param field
 */
ControlHijriDate.prototype.loadDefaultValue = function(field) {
	var defVal = this.getDefaultValue();

	if (defVal == null || defVal == "")
		return;

	var data = {
		isSysdate : false
	};

	if (defVal.indexOf("sysdate") >= 0) {
		data.oper = defVal.match(/[-*+]/g) != null ? defVal.match(/[-*+]/g)
				.join("") : null;
		data.num = defVal.match(/\d/g) != null ? defVal.match(/\d/g).join("")
				: null;
		data.isSysdate = true;
	} else {
		data.defaultValue = new Date(defVal);
	}

	field.setValueFromString(this.evalDate(data));
}

/**
 * Convert Object Data to String date with format
 * 
 * @param data
 * @returns
 */
ControlHijriDate.prototype.evalDate = function(data) {
	var result = {};
	var dateValue = null;

	if (data.isSysdate) {
		dateValue = new Date();

		if (data.oper != null && data.num != null) {
			var value = this.mathExpr({
				leftOperand : dateValue.getDate(),
				rightOperand : data.num,
				oper : data.oper
			});
			dateValue.setDate(value);
		}
	} else {
		dateValue = data.defaultValue;
	}

	return this.formatDate(this.gregorianToHijri(dateValue.getDate(),
			(dateValue.getMonth() + 1), dateValue.getFullYear()));
}

/**
 * Simple Mathimatical operation
 * 
 * @param :
 *            data
 */
ControlHijriDate.prototype.mathExpr = function(data) {
	var result = null;
	switch (data.oper) {
	case "+":
		result = parseFloat(data.leftOperand) + parseFloat(data.rightOperand);
		break;
	case "-":
		result = parseFloat(data.leftOperand) - parseFloat(data.rightOperand);
		break;
	case "*":
		result = parseFloat(data.leftOperand) * parseFloat(data.rightOperand);
		break;
	case "/":
		result = parseFloat(data.leftOperand) / parseFloat(data.rightOperand);
		break;
	}

	return result;
}

/**
 * Get the related fields. These fields have dependencies to current field.
 * 
 * @return the RelatedFields parameter value content
 * @type String
 * 
 * @see ControlHijriDate#clearField
 */
ControlHijriDate.prototype.getRelatedField = function() {

	if (this.relatedField == null) {
		// initiate related Field
		this.relatedField = this.getParam("relatedField", '');
	}

	return (this.relatedField);
}

/**
 * Get the visible Date format .
 * 
 * @return the date format parameter value content
 * @type String
 * 
 * @see ControlHijriDate
 */
ControlHijriDate.prototype.getDateFormat = function() {

	if (this.format == null) {
		this.format = this.getParam("visibleFormat", 'dd/MM/yyyy');
	}

	return (this.format);
}

/**
 * Return the default value .
 * 
 * @return default value
 * @type String
 * 
 * @see ControlHijriDate
 */
ControlHijriDate.prototype.getDefaultValue = function() {

	if (this.defVal == null) {
		this.defVal = this.getParam("default", '');
	}
	return (this.defVal);
}

/**
 * This method display date assistance via assistants/date/date.htm template
 * 
 * @param {ESField}
 *            field the field which need assistance
 */
ControlHijriDate.prototype.display = function(field) {

	var url = "ShowPage?UseFM=yes&Template=assistants/calendar/calendar.htm&FieldName="
			+ field.getName();
	url += "&FieldDesc=" + field.getDesc() + "&isHijri=true&dateFormat="
			+ this.getDateFormat();

	showAssistant(url, "Date", field.getAssistObj(), 336, 197);
}

ControlHijriDate.prototype.getDateValue = function(field, isHijri) {

	var realValue, dateFormat, dt;

	realValue = field.getRealValue();
	dateFormat = this.getDateFormat();

	if (!isHijri) {
		var datetime = getDateFromFormat(realValue, dateFormat);

		if (datetime == null) {
			field_setError(field, true);
			throw "${tr.PleaseEnterADateIntheFormat}" + " '" + dateFormat + "'";
		}

		dt = new Date(datetime);

	} else /*
			 * handling the hijri date manually because date reference in
			 * javascript is (1 1 1970) and hijri date is lower than the
			 * reference date
			 */
	{
		formatArr = dateFormat.split("/");
		realValueArr = realValue.split("/");
		var day = null;
		var month = null;
		var year = null;

		for (var i = 0; i < formatArr.length; i++) {
			if (formatArr[i].indexOf("d") >= 0) {
				if (parseInt(realValueArr[i]) < 10) {
					day = "0" + parseInt(realValueArr[i]);
				} else {
					day = realValueArr[i];
				}
			} else if (formatArr[i].indexOf("M") >= 0) {
				if (parseInt(realValueArr[i]) < 10) {
					month = "0" + parseInt(realValueArr[i]);
				} else {
					month = realValueArr[i];
				}
			} else {
				year = realValueArr[i];
			}
		}

		dt = {
			getDate : function() {
				return day;
			},
			getMonth : function() {
				return (month - 1);
			},
			getFullYear : function() {
				return year;
			}
		};

	}

	return dt;

}

ControlHijriDate.prototype.isRelatedField = function(fieldName) {
	return (this.getRelatedField() == fieldName);
}

ControlHijriDate.prototype.onChangeField = function(field, changedField) {

	var mode = field.getMode();
	var result = null;
	var toModifyField = null;

	if (this.isRelatedField(changedField.getName())
			&& changedField.isModified()) {
		result = this.handleDateConversion(changedField, this.CONSTANTS.HIJRI);
		toModifyField = field;
	} else if (field.isModified()) {
		result = this.handleDateConversion(field, this.CONSTANTS.GREGORIAN);
		toModifyField = field.getRecord().getField(this.getRelatedField());
	}

	if (result != null && toModifyField != null)
		toModifyField.setValueFromString(this.formatDate(result));

}

ControlHijriDate.prototype.formatDate = function(result) {
	var dtFArr = this.getDateFormat().split("/");
	var formattedDate = [];

	for (var i = 0; i < dtFArr.length; i++) {
		if (dtFArr[i].toLowerCase().indexOf("d") >= 0) {
			formattedDate.push(result.day);
		} else if (dtFArr[i].toLowerCase().indexOf("m") >= 0) {
			formattedDate.push(result.month);
		} else {
			formattedDate.push(result.year);
		}
	}

	return formattedDate.join("/");
}

ControlHijriDate.prototype.handleDateConversion = function(field, type) {
	var isHijri = (type == this.CONSTANTS.GREGORIAN);
	var dateValue = this.getDateValue(field, isHijri);
	var result = null;

	switch (type) {
	case this.CONSTANTS.HIJRI:
		result = this.gregorianToHijri(dateValue.getDate(), (dateValue
				.getMonth() + 1), dateValue.getFullYear(), true);
		break;
	case this.CONSTANTS.GREGORIAN:
		result = this.hijriToGregorian(dateValue.getDate(), (dateValue
				.getMonth() + 1), dateValue.getFullYear(), true);
		break;
	}

	if (result != null) {
		if (parseInt(result.month) < 10) {
			result.month = "0" + parseInt(result.month);
		}

		if (parseInt(result.day) < 10) {
			result.day = "0" + parseInt(result.day);
		}
	}

	return result;
}

ControlHijriDate.prototype.onInitField = function(field) {
	this.initFromField(field);
}

// hijri and gregorian calculation
ControlHijriDate.prototype.intPart = function(floatNum) {
	if (floatNum < -0.0000001) {
		return Math.ceil(floatNum - 0.0000001);
	}

	return Math.floor(floatNum + 0.0000001);
}

var cdays = new Array(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31);
var hdays = new Array(30, 29, 30, 29, 30, 29, 30, 29, 30, 29, 30, 29);

ControlHijriDate.prototype.validateInput = function(day, month, year,
		isGregorian) {
	var isValid = true;

	if (day == null || day == "" || isNaN(day)) {
		isValid = false;
		console.log("day can't be null or empty");
	}

	if (month == null || month == "" || isNaN(month)) {
		isValid = false;
		console.log("month can't be null or empty");
	}

	if (year == null || year == "" || isNaN(year)) {
		isValid = false;
		console.log("year can't be null or empty");
	}

	var leap;
	if (isGregorian) {
		var m1 = year % 4;
		var m2 = year % 100;
		var m3 = year % 400;

		leap = ((month == 2) && ((m3 == 0) || ((m1 == 0) && (m2 != 0)))) ? 1
				: 0;

		if (day > (cdays[month - 1] + leap)) {
			console.log(month + "/" + day + "/" + year
					+ " is not a valid Gregorian date.");
			isValid = false;
		}

	} else {
		var m1h = year % 30;

		// the 2nd, 5th, 7th, 10th, 13th, 16th, 18th, 21st, 24th, 26th, and 29th
		// years are leap years.
		leap = ((month == 12) && (m1h == 2 || m1h == 5 || m1h == 7 || m1h == 10
				|| m1h == 13 || m1h == 16 || m1h == 18 || m1h == 21
				|| m1h == 24 || m1h == 26 || m1h == 29)) ? 1 : 0;
		if (day > (hdays[month - 1] + leap)) {
			console.log(month + "/" + day + "/" + year
					+ " is not a valid Hijri date.");
			return false;
		}

	}

	return isValid;
}

//ControlHijriDate.prototype.gregorianToHijri = function(day, month, year) {
//if (this.validateInput(day, month, year, true)) {
//	var d = parseInt(day)
//	var m = parseInt(month)
//	var y = parseInt(year)
//	var delta = 0
//
//	var result = {};
//
//	if ((y > 1582) || ((y == 1582) && (m > 10))
//			|| ((y == 1582) && (m == 10) && (d > 14))) {
//		// added delta=1 on jd to comply isna rulling 2007
//		jd = this
//				.intPart((1461 * (y + 4800 + this.intPart((m - 14) / 12))) / 4)
//				+ this.intPart((367 * (m - 2 - 12 * (this
//						.intPart((m - 14) / 12)))) / 12)
//				- this.intPart((3 * (this.intPart((y + 4900 + this
//						.intPart((m - 14) / 12)) / 100))) / 4)
//				+ d
//				- 32075
//				+ delta;
//	} else {
//		// added +1 on jd to comply isna rulling
//		jd = 367
//				* y
//				- this
//						.intPart((7 * (y + 5001 + this.intPart((m - 9) / 7))) / 4)
//				+ this.intPart((275 * m) / 9) + d + 1729777 + delta
//	}
//
//	result.jd = jd;
//
//	// added -1 on jd1 to comply isna rulling
//	jd1 = jd - delta;
//
//	// result.weekDay = weekDay(jd1%7);
//	l = jd - 1948440 + 10632;
//	n = this.intPart((l - 1) / 10631);
//	l = l - 10631 * n + 354;
//	j = (this.intPart((10985 - l) / 5316))
//			* (this.intPart((50 * l) / 17719)) + (this.intPart(l / 5670))
//			* (this.intPart((43 * l) / 15238));
//	l = l - (this.intPart((30 - j) / 15))
//			* (this.intPart((17719 * j) / 50)) - (this.intPart(j / 16))
//			* (this.intPart((15238 * j) / 43)) + 29;
//	m = this.intPart((24 * l) / 709);
//	d = l - this.intPart((709 * m) / 24);
//	y = 30 * n + j - 30;
//
//	result.month = parseInt(m) < 10 ? "0" + m : m;
//	result.day = parseInt(d) < 10 ? "0" + d : d;
//	result.year = y;
//
//	return result;
//} else {
//	return null;
//}
//}

ControlHijriDate.prototype.gregorianToHijri = function(day, month, year) {
  var d = parseInt(day);
  var m = parseInt(month);
  var y = parseInt(year);
  var delta = 0;
  
  var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
  var convertedDate = $.calendars.instance("UmmAlQura").fromJD(JD);

  var result = {};
  result.month = pad(convertedDate.month());
  result.day = pad(convertedDate.day());
  result.year = convertedDate.formatYear();
  return result;
}

function pad(n) {
return (n < 10) ? ("0" + n) : n;
}

//ControlHijriDate.prototype.hijriToGregorian = function(day, month, year) {
//if (this.validateInput(day, month, year, false)) {
//	var d = parseInt(day)
//	var m = parseInt(month)
//	var y = parseInt(year)
//
//	var result = {};
//	var delta = 0;
//	// added - delta=1 on jd to comply isna rulling
//	jd = this.intPart((11 * y + 3) / 30) + 354 * y + 30 * m
//			- this.intPart((m - 1) / 2) + d + 1948440 - 385 - delta;
//
//	result.jd = jd;
//
//	if (jd > 2299160) {
//		l = jd + 68569
//		n = this.intPart((4 * l) / 146097)
//		l = l - this.intPart((146097 * n + 3) / 4)
//		i = this.intPart((4000 * (l + 1)) / 1461001)
//		l = l - this.intPart((1461 * i) / 4) + 31
//		j = this.intPart((80 * l) / 2447)
//		d = l - this.intPart((2447 * j) / 80)
//		l = this.intPart(j / 11)
//		m = j + 2 - 12 * l
//		y = 100 * (n - 49) + i + l
//	} else {
//		j = jd + 1402
//		k = this.intPart((j - 1) / 1461)
//		l = j - 1461 * k
//		n = this.intPart((l - 1) / 365) - this.intPart(l / 1461)
//		i = l - 365 * n + 30
//		j = this.intPart((80 * i) / 2447)
//		d = i - this.intPart((2447 * j) / 80)
//		i = this.intPart(j / 11)
//		m = j + 2 - 12 * i
//		y = 4 * k + n + i - 4716
//	}
//
//	result.day = d;
//	result.month = m;
//	result.year = y;
//	return result;
//} else {
//	return null;
//}
//
//}

ControlHijriDate.prototype.hijriToGregorian = function(day, month, year) {
  var d = parseInt(day);
  var m = parseInt(month);
  var y = parseInt(year);
  var delta = 0;
  
  var JD = $.calendars.instance("UmmAlQura").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
  var convertedDate = $.calendars.instance("gregorian").fromJD(JD);

  var result = {};
  result.month = pad(convertedDate.month());
  result.day = pad(convertedDate.day());
  result.year = convertedDate.formatYear();
  return result;
}
/* ---------------------------------------------------------------------- */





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
 * @class This class manages the list control <br/>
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


ControlList.prototype.onInitField = function(field) {
    var readonly;
    if (field.getMode() == Record.MODE_SEARCH_FT || field.getMode() == Record.MODE_SEARCH_SQL) {
        readonly = this.isReadOnly(field);
    }
    else {
        readonly = this.isReadOnly(field) || this.isCheck(field);
    }

    if (!readonly) {
        var visibleOj = field.getVisibleObj();
        if (visibleOj) {
            visibleOj.readOnly = false;
            visibleOj.onblur = function() {
                var field = ESField.getFromObj(this);
                field.setRealValue(field.getVisibleValue());
            };
        }
    }
}

ControlList.prototype.isReadOnly = function(field) {
    return (this.getParam("Readonly") == "yes");
}

ControlList.prototype.isCheck = function(field) {
    return (this.getParam("Check") != "no");

}


/**
 * Set value from string if field is mono-valued.
 * Set value from one array if field is multi-valued.
 *
 * @param {ESField} field  the field to process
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
    field.setValueFromArray(obj.values, isExpressionMode);
    field.setVisibleValue(field.getValueFromArray(obj.labels, isExpressionMode))
  }
  else {

   field.setValueFromString(obj.value,isExpressionMode);
   field.setVisibleValue(obj.label);

  }
}


/**
 * This method displays list assistance via assistants/list/list.htm template
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlList.prototype.display = function(field) {
  var url = 'ControlManager?command=getList&Template=assistants/list/list.htm'
  url += '&ListName=' + this.getParam('ListName');
  var dbName = this.getParam('DBName');
  if (dbName) {
    url += '&DBName=' + dbName;
  }
  url += '&Multi=' + (field.isMulti()?'yes':'no');
  url += '&Sep=' + field.getSeparator();
  url += '&values=' + field.getRealValue();
  url += '&FieldName=' + field.getName();
  url += "&FieldDesc=" + encodeURIComponent(field.getDesc())
  showAssistant(url, "List", field.getAssistObj(), 500, 400);
}



ControlList.prototype.onSetValueField = function(field) {
    try{
        if(this.getParam("TemplateInclude")) {
            eval(this.getPrefixMethodId()+ "_selectValues(field)");
        }
    }catch(e){
    }
}

/**
 * @private
 */
ControlList.prototype.getPrefixMethodId = function() {
    var templateInclude = this.getParam("TemplateInclude");

    var idx = templateInclude.lastIndexOf('/');
    var idx2 = templateInclude.lastIndexOf('.');

    var id = templateInclude.substring(idx+1, idx2);
    return id.toLowerCase();
}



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
 * @class This class manages the js: control.<br/>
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
 * This method executes the javascript control.
 *
 * @param {ESField} field  the field which requested javascript execution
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
 * @class This class manages the xml control.<br/>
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

 * @param {ESField} field  the field to process
 * @param {String} obj   the value to set
 *
 */
ControlXML.prototype.setValue = function(field, obj) {
}


/**
 * This method displays xml assistance via xml/gredac template or TemplateControl
 * parameter value if it exists.
 *
 * @param {ESField} field  the field which needs assistance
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
  var  url = '';

  var val = this.getParam('EditorV2');

  if( val == "yes") {
      url = 'ShowPage?UseFM=yes&Template=apps/xes/templates/XmlEditor';
      url += '&DBName=' + record.getDBName();
      url += '&TableName=' + record.getTableName();

      var recordKey = record.getKey(Record.escapeURL);
      var action = "Insert"
      if (recordKey) {
        action="Update";
      }
      url += '&Key=' + recordKey;
      url += '&Action=' + action;
      url += '&Root=' + this.getParam('Root');
      url += '&FieldName=' + field.getName();
      url += '&Format=' + this.getParam('Format', 'normal');
      url += '&IsDesigner=true';

      var mode = this.getParam('Mode');
      if (mode == "ReturnXML") {
        url += '&Store=local';
        url += '&DocTitle=' + this.getParam('Title');
      }
      else {
        url += '&Store=db';
        //url += '&Code=' + field.getRealValue();
      }
  }
  else {
      url = 'GetRecords?Template=';
      url+= this.getParam("TemplateControl", "xml/gredac");
      url += '&DBName=' + record.getDBName();
      url += '&TableName=' + record.getTableName();

      var recordKey = record.getKey(Record.escapeURL);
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
  }

  return url;


}
/* ---------------------------------------------------------------------- */
/**
 * Setup ControlPRF inheritance
 */

ControlPRF.prototype = new ControlGeneric;
ControlPRF.prototype.constructor = ControlPRF;
/**
 * @private
 */
ControlPRF.superclass = ControlGeneric.prototype;

ControlPRF.CONTROLTYPE = "prf";

/**
 * Creates a new instance of ControlPRF.
 *
 * @class This class manages the xml control.<br/>
 * <u>sample</u><br/>
 * xml:TemplateControl=mytemplate
 * <br/>
 *
 * @param {String} controlValue prf control parameters
 * @constructor
 *
 * @see ControlFactory#TYPE_XML
 */
function ControlPRF(controlValue) {
    this.init(controlValue);
}

/**
 * @private
 */
ControlPRF.prototype.init = function(controlValue) {
    // Call superclass method
    ControlPRF.superclass.init.call(this, controlValue);

    // init properties

}


/**
 * Do nothing for the moment

 * @param {ESField} field  the field to process
 * @param {String} obj   the value to set
 *
 */
ControlPRF.prototype.setValue = function(field, obj) {
}


/**
 * This method displays xml assistance via xml/gredac template or TemplateControl
 * parameter value if it exists.
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlPRF.prototype.display = function(field) {
  var  url = this.getUrl(field);
  window.open(url, '_blank');
}


/**
 * @private
 */
ControlPRF.prototype.getUrl = function(field) {
  var record = field.getRecord();

  var  url = 'GetRecords?Template=';
  url+= this.getParam("TemplateControl", "xml/gredac");
  url += '&DBName=' + record.getDBName();
  url += '&TableName=' + record.getTableName();

  var recordKey = record.getKey(Record.escapeURL);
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
 * @class This class manages the html control.<br/>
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

 * @param {ESField} field  the field to process
 * @param {Object} obj   the value to set
 *
 */
ControlHTML.prototype.setValue = function(field, obj) {
}

/**
 * Do nothing for the moment

 * @param {ESField} field  the field to process
 *
 */
ControlHTML.prototype.display = function(field) {
}


/**
 * if Editor parameter value equals 'yes', replace the textarea (field HTML element)
 * by an HTMLArea object.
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
 * Before the update/insert operation, copy HTMLArea contents into field HTML element.
 *
 * @param {ESField} field  the field which is checked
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
 * This class manages a dynamic counter.
 *
 * @class This class manages the ctr control.<br/>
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
 * @param {ESField} field  the field to process
 * @param {String} obj   the value to set
 *
 * @see ESField#setValueFromString
 */
ControlCTR.prototype.setValue = function(field, obj) {
  field.setValueFromString(obj);
}

/**
 * This method sets a dynamic counter value for field.
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlCTR.prototype.display = function(field) {
  var record = field.getRecord();
  var coutername = this.getParam('CounterName', '');
  var url = 'DynCounter?Template=assistants/ctr/counter.htm&DBName=' + record.getDBName()
       + '&TableName=' + record.getTableName() + '&FieldName=' + field.getName()
       + '&CounterName=' +  coutername  + '&Attribute=' + this.getParam('Attribute', '');
  var cp = this.getParam('CounterPrefix');
  if (cp == null) {
      cp = coutername;
  }
  if (cp!= null) {
    url += '&CounterPrefix=' + cp;
  }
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
 * This class allows the filesystem to be displayed as a tree view.
 *
 * @class This class manages the idir control.<br/>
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
    // init properties
    this.path = null;
    this.init(controlValue);
}

/**
 * @private
 */
ControlIDIR.prototype.init = function(controlValue) {
    // Call superclass method
    ControlIDIR.superclass.init.call(this, controlValue);
}
/**
 * Get the DBName parameter value
 *
 * @return the DBName parameter value
 * @type String
 */
ControlIDIR.prototype.getPath = function() {
    if (this.path == null) {
      this.path = this.getParam("Path","icons");
    }
    return this.path;
}

/**
 * Set value from string.
 *
 * @param {ESField} field  the field to process
 * @param {String} obj   the value to set
 *
 * @see ESField#setRealValue
 */
ControlIDIR.prototype.setValue = function(field, obj) {
  field.setRealValue(obj);
}

/**
 * This method displays idir assistance via assistants/idir/FileSel.htm template
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlIDIR.prototype.display = function(field) {

  var url = 'ShowPage?UseFM=yes&Template=assistants/idir/FileSel.htm&path='+this.getPath()+'&View=list&AccessMode=open&FieldName=' + field.getName()
  url += "&FieldDesc=" + encodeURIComponent(field.getDesc());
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
 * This class allows the link between two tables.
 *
 * @class This class manages the link control. <br/>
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
    this.styleKeys=null;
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
 * Get the StyleKeys parameter value
 *
 * @return the StyleKeys parameter value
 * @type String
 */
ControlLink.prototype.getStyleKeys = function() {
    if (this.styleKeys == null) {
        if (this.getControlType() == "link") {
            this.styleKeys = this.getParam("StyleKeys", "hide");
        }
    }
    return this.styleKeys;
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
        destFields = fFieldToUpperCase(destFields);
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
        srcFields = fFieldToUpperCase(srcFields);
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
        searchFields = fFieldToUpperCase(searchFields);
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
 * Get the related fields. These fields have dependencies on the current field.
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
 * @param {ESField} field  the field to process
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
  if (field.isMulti()) {
    this.setLinkMultiValue(field, obj);
  }
  else {
    this.setLinkValue(field, obj);
  }

}

ControlLink.prototype.onSetVisibleValue = function(field, newValue) {
    var isAutoComplete = this.isAutoComplete();
    if(isAutoComplete){
        try{
            eval(this.getPrefixMethodId()+ "_setVisibleValue(field, newValue)");
        }catch(e){
        }
    }
    return isAutoComplete;
}

/**
 * @private
 */
ControlLink.prototype.isAutoComplete = function() {
    var isAutoComplete = false;
    var templateType = this.getParam("TemplateType");
    if(!templateType){
        var templateInclude = this.getParam("TemplateInclude");
        if(templateInclude && templateInclude.indexOf("link_autoComplete") != -1) {
            isAutoComplete = true;
        }
    } else {
        if(templateType == "autocomplete"){
            isAutoComplete = true;
        }
    }
    return isAutoComplete;
}

/**
 * @private
 */
ControlLink.prototype.setLinkValue = function(field, recordSrc) {
    field.isLabel = false;
    var isExpressionMode = false;
    var mode = field.getMode();
    if (mode == Record.MODE_SEARCH_FT) {
      isExpressionMode = true;
    }
    if(recordSrc){
        field.setValueFromRecord(recordSrc, this.getReturnField(), isExpressionMode);
    }else{
        field.setRealValue("");
        field.setVisibleValue("");
    }


    try {
      var destFields = this.getDestFields();
      var srcFields = this.getSrcFields();
      var isLabelUpdated = false;
      if (destFields && srcFields) {
        var recordDest = field.getRecord();

        for (var i=0; i<destFields.length; i++) {
            var destField = recordDest.getField(destFields[i]);

            var islabel = false;
            if (destField.getName() == field.getName() && destField.isLabel) {
                islabel = true;
            }

            //Put only source fields to destination fields in update/insert mode
            if (islabel || (mode != Record.MODE_SEARCH_FT && mode != Record.MODE_SEARCH_SQL)) {
                if(recordSrc) {
                    recordDest.setValueFromRecord(destFields[i], recordSrc, srcFields[i], isExpressionMode);

                    var rvs = destField.getRealValues(isExpressionMode);
                                        
                    if (!islabel && rvs.length<2) {
                        var cl = destField.getControl(ControlLink);
                        var loop = ControlLink.isRecurseLinked(field, destField);
                        if (loop) {
                            alert("${tr.InfiniteLoopModifyControlLinksSettings}");
                        }
                        else if (cl ) {
                            var recordSrc2 = cl.getRecord(destField);
                            cl.setLinkValue(destField, recordSrc2);
                        }
                    }
                }
                //if record is null, empty all destination fields
                else {
                    if(!this.isRelatedField(destFields[i])) {
                        var fieldDest = recordDest.getField(destFields[i]);
                        fieldDest.setRealValue("");
                        fieldDest.setVisibleValue("");
                    }
                }
                if (islabel) {
                    isLabelUpdated = true;
                }
            }
        }
      }

      //if label field is not updated, put visible value return field
      if (!isLabelUpdated) {
          field.setVisibleValue(this.getReturnField().getVisibleValue());
      }

    }
    catch (e) {}
}


/**
 * @private
 *
 * Verify if destField has link with field recursively
 */
ControlLink.isRecurseLinked = function(field, destField) {
    bret = false;
    var recordDest = field.getRecord();
    var cl = destField.getControl(ControlLink);

    if (cl) {
        var destFields = cl.getDestFields();
        for (var i=0; i<destFields.length; i++) {
            var df = recordDest.getField(destFields[i]);

            if (df.getName() != destField.getName() || !df.isLabel) {
                if (field == df) {
                    bret = true;
                }
                else {
                    bret = ControlLink.isRecurseLinked(field, df);
                }
                if (bret) {
                    break;
                }
            }
        }
    }
    return bret;

}


/**
 * @private
 *
 * Build record from controlLink and current field
 */
ControlLink.prototype.getRecord = function(field) {
    var record = new Record();
    record.dbName = this.getDBName();
    record.tableName = this.getTableName();
    record.key = field.getRealValue();
    return record;
}



ControlLink.prototype.isRelatedField = function(fieldName) {
    var isRelated = false;
    var relatedFields=this.getRelatedFields();
    for(var i=0;i<relatedFields.length;i++){
        if(fieldName.toUpperCase()==relatedFields[i].toUpperCase()){
            isRelated = true;
            break;
        }
    }
    return isRelated;
}
/**
 * @private
 */
ControlLink.prototype.setLinkMultiValue = function(field, recordSetSrc) {
    field.isLabel = false;
    var isExpressionMode = false;
    var mode = field.getMode();
    if (mode == Record.MODE_SEARCH_FT) {
      isExpressionMode = true;
    }

    if(recordSetSrc) {
        field.setValueFromRecordSet(recordSetSrc, this.getReturnField(), isExpressionMode,true);
    }
    else{
        field.setRealValue("");
        field.setVisibleValue("");
    }
    try {
      var destFields = this.getDestFields();
      var srcFields = this.getSrcFields();
      var isLabelUpdated = false;
      if (destFields && srcFields) {
        for (var i=0; i<destFields.length; i++) {
            var recordDest = field.getRecord();
            var destField = recordDest.getField(destFields[i]);

            var islabel = false;
            if (destField.getName() == field.getName() && destField.isLabel) {
                islabel = true;
            }

            //Put only source fields to destination fields in update/insert mode
            if (islabel || (mode != Record.MODE_SEARCH_FT && mode != Record.MODE_SEARCH_SQL) || this.isFilterActivateOnSearch()) {
                if(recordSetSrc) {
                    recordDest.setValueFromRecordSet(destFields[i], recordSetSrc, srcFields[i], isExpressionMode, true);
                }
                //if record is null, empty all destination fields
                else {
                    if(!this.isRelatedField(destFields[i])) {
                        var fieldDest = recordDest.getField(destFields[i]);
                        fieldDest.setRealValue("");
                        fieldDest.setVisibleValue("");
                    }
                }
                if (islabel) {
                    isLabelUpdated = true;
                }
            }
        }
      }
      //if label field is not updated, put visible value return field
      if (!isLabelUpdated) {
          field.setVisibleValue(this.getReturnField().getVisibleValue());
      }
    }
    catch (e) {}
}



/**
 * This method displays link assistance via assistants/link/frmLink.htm template
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlLink.prototype.display = function(field) {
  var url = "ShowPage?UseFM=yes&Template="
  url+= this.getParam("TemplateControl", "assistants/link/frmLink.htm");
  url += "&DBName=" + this.getDBName();
  url += "&TableName=" + this.getTableName();
  url += "&IsMulti=" + field.isMulti();
  url += "&FieldDesc=" + encodeURIComponent(field.getDesc());
  url += "&FilterQuery=" + this.getFilterQuery(field);
  url += "&ContextParams=R.ProfileURI="+this.getProfileURI(field)+";R.ProfileContext="+field.getRecord().getProfileContext();
  url += "&InstantSearch=" + this.getInstantSearch(field);;
  showAssistant(url, "Link", field.getAssistObj(), 800, 500);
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
  url += "&FieldDesc=" + encodeURIComponent(field.getDesc())
  url += "&FilterQuery=" + this.getFilterQuery(field);
  url += "&ContextParams=R.ProfileURI="+field.getRecord().getProfileURI()+";R.ProfileContext="+field.getRecord().getProfileContext();
  showAssistant(url, "Link", field.getAssistObj(), null, null);
}


/**
 * Get the additional filter for link assistant.
 * This filter is made from SearchFilter parameter.
 *
 * @return the filter query
 * @type String
 *
 * @see ControlGeneric#parseParameter
 */
ControlLink.prototype.getFilterQuery = function(field) {
    var mode = field.getMode();
    var filterQuery="";
    if (this.isFilterActivateOnSearch() || mode == Record.MODE_UPDATE || mode == Record.MODE_INSERT) {
        filterQuery = this.parseParameter("SearchFilter");
    }
    return filterQuery;
}


/**
 * Get the status of the instant search
 * This filter is made from InstantSearch parameter.
 *
 * @return status of instant search
 * @type String
 *
 * @see ControlGeneric#parseParameter
 */
ControlLink.prototype.getInstantSearch = function(field) {
    var mode = field.getMode();
    var instantSearch="";
    if (mode == Record.MODE_UPDATE || mode == Record.MODE_INSERT) {
        instantSearch = this.parseParameter("InstantSearch");
    }
    return instantSearch;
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
    var result = "";
    var record = this.control.field.getRecord();

    if (record) {
        var sqlValues = record.getField(fieldValue).getSQLValue();

        if (sqlValues.length > 0) {
            if (fieldOperator == "IN") {
                result += fieldName + " " + fieldOperator + " (" + sqlValues + ")";
            }

            if (fieldOperator == "LIKE") {
                if (sqlValues.length > 2) {
                     sqlValues = sqlValues.substr(0,sqlValues.length-1)+"%25'";
                }
                result += fieldName + " " + fieldOperator + " " + sqlValues;
            }

            if (fieldOperator == "EQ") {
                result += fieldName + " = " + sqlValues;
            }

            if (!interOperator) {
                interOperator = "";
            }
            if (result != "") {

                result = interOperator + " ( " + result + " )";
            }
        }
    }
    return result;
}


ControlLink.prototype.isFilterActivateOnSearch = function(){
    return (this.getParam("FilterActivateOnSearch", "no") == "yes");
}

ControlLink.getFilterMaxValue = function(fieldName,dbMaxName, tableMaxName,fieldMaxName){
    var result = "";


    if (fieldName && dbMaxName && tableMaxName && fieldMaxName) {

      var maxFilterValue = "%";
      var maxFilterSql = "select+max("+fieldMaxName+")+as+maxval+from+"+tableMaxName/*+"+group+by+"+fieldMaxName*/;

      // Get max value
        var urlFilterMax = "ESAUtilities?ESAService=Search&Command=SQLSearch&SimpleMode=false&CheckQuery=false"+
                     "&DBName="+dbMaxName+"&TableName="+tableMaxName+
                     "&Query="+maxFilterSql;

        var xmlHttp = XmlHttp.create();
        var fctXMLDoc = XmlDocument.create();
      xmlHttp.open('POST', urlFilterMax, false);
        xmlHttp.setRequestHeader('charset', 'UTF-8');
        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
        xmlHttp.send('');
        fctXMLDoc.loadXML(xmlHttp.responseText);
        var doc = fctXMLDoc.documentElement;

        if (doc) {

            var  root = doc.documentElement;

            // Error on query
            var exp = doc.getElementsByTagName("exception");
            if(exp.length > 0){
              alert(exp[0].firstChild.nodeValue);
            }

            // Return value
            var r = doc.getElementsByTagName("Record");
            if (r.length > 0) {
              if(doc.getElementsByTagName("FieldValue")[0].firstChild != null)
              {
                maxFilterValue = doc.getElementsByTagName("FieldValue")[0].firstChild.nodeValue;
              }
            }

        }

        //Add filter
        result = " " + fieldName + " = " + maxFilterValue + " ";

    }

    return result;

}


/*
 * If one of the related fields sends onChangeField event, all destination fields are cleared.
 *
 *
 * @param {ESField} field: field which has link control
 * @param {ESField} changedField: field which has changed
 *
 * @see #clearField
 */
ControlLink.prototype.onChangeField = function(field,changedField){
    var relatedFields=this.getRelatedFields();
    var mode = field.getMode();
    if (this.isFilterActivateOnSearch() || mode == Record.MODE_UPDATE || mode == Record.MODE_INSERT) {
    for(var i=0;i<relatedFields.length;i++){
      //Only related fields are processed
      if(changedField.getName().toUpperCase()==relatedFields[i].toUpperCase()){
        var record=field.getRecord();
        var templateInclude = this.getParam("TemplateInclude");
        field.clear();

        var destFields=this.getDestFields();
        if (destFields) {
            for(var j=0;j<destFields.length;j++){
              //The field which sends change event must not be deleted
              if (changedField.getName().toUpperCase()!=destFields[j].toUpperCase()) {
                var fld=record.getField(destFields[j]);
                if(fld!=null){
                    fld.clear()
                }
              }
            }
        }
        //if there is a default value, clear principal after destfields to avoid empty field
        
        //No refresh in expert mode. We must have all value even there is a search Filter
        var searchMode = (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT);
        var applySearchFilter;
        if (searchMode) {
            applySearchFilter = record.getObj().getAttribute("csLinkSearchFilter");
        }
        if (applySearchFilter != "false" && templateInclude && !this.isAutoComplete()) {
            //erase all destnation field
            var filter = this.getFilterQuery(field);
            if(filter){
                filter =({where : filter});
            }
            field.refresh(filter);
            this.updateRealObjFromStyleKeys(field);
            try{
                eval(this.getPrefixMethodId()+"_onchange(field)");
            }catch(ex){
            }
        }
        
      break;
      }
    }
    }
  }

ControlLink.prototype.onInitField = function(field) {
    var mode = field.getMode();
    if (mode != Record.MODE_VIEW) {

      var filter = this.getFilterQuery(field);
      var templateInclude = this.getParam("TemplateInclude");
        if (filter && templateInclude && !this.isAutoComplete()){
            field.refresh({where : filter});
        }
        this.updateRealObjFromStyleKeys(field);
        try{
            eval(this.getPrefixMethodId()+"_oninit(field)");
        }catch(ex){
        }
    }
}




ControlLink.prototype.onSetValueField = function(field) {
    try {
        var prefixMethod = this.getPrefixMethodId();
        if (prefixMethod) {
            eval(this.getPrefixMethodId()+ "_selectValues(field)");
        }

    }
    catch(e){}
}


ControlLink.prototype.computeVisibleValue = function(field) {
    try {
        var visibleObj = field.getVisibleObj();
        if (visibleObj) {
            visiblevalue = field.getRealValue()
            var srcfields = this.getSrcFields();
            if (srcfields && srcfields.length>0) {
                var r = this.getRecord(field)
                var labelField = srcfields[0];
                visiblevalue = r.getField(labelField).getRealValue();
            }
            field.setVisibleValue(visiblevalue);
            var prefixMethod = this.getPrefixMethodId();
            if (prefixMethod) {
                eval(this.getPrefixMethodId()+ "_computeVisibleValue(field, visiblevalue)");
            }
        }
    }
    catch(e){}
}

/**
 * @private
 */
ControlLink.prototype.getPrefixMethodId = function() {
    var templateInclude = this.getParam("TemplateInclude", "");

    var idx = templateInclude.lastIndexOf('/');
    var idx2 = templateInclude.lastIndexOf('.');

    var id = templateInclude.substring(idx+1, idx2);
    return id.toLowerCase();
}



ControlLink.prototype.updateRealObjFromStyleKeys = function(field) {
    var mode = field.getMode();
    if (mode != Record.MODE_VIEW) {
        var styleForKeys=this.getStyleKeys()
        switch(styleForKeys){
            case "readonly":field.getRealObj().style.display="";field.getRealObj().readOnly=true;break;
            case "show":field.getRealObj().style.display="";break;
            case "hide":
                var visibleObj = field.getVisibleObj()
                if (visibleObj) {
                  field.getRealObj().style.display="none";
                }
                break;
            default:
        }
    }

}



/* ---------------------------------------------------------------------- */
/**
 * Setup ControlPriorityList inheritance
 */

function ControlPriorityList(controlValue) {
	  this.init(controlValue);
}

ControlPriorityList.prototype = new ControlLink;
ControlPriorityList.prototype.constructor = ControlPriorityList;
/**
 * @private
 */
ControlPriorityList.prototype.superclass = ControlLink.prototype;

ControlPriorityList.CONTROLTYPE = "cts_prioritylist";

/**
 * @private
*/
ControlPriorityList.prototype.init = function(controlValue) {
    // Call superclass method
	if(!this.superclass.init)
	{
		new ControlLink();
	}
	this.superclass.init.call(this, controlValue);
    // init properties
}


ControlPriorityList.prototype.onInitField = function(field) 
{	
	var mode = field.getMode();
	var control = field.getControl(ControlPriorityList);
	if(mode == Record.MODE_UPDATE)
	{
		 var combo = field.getObj().getElementsByTagName("SELECT")[0];
		 var valueToSelect = field.getRealObj().value;
		 if(combo && valueToSelect)
		 {
		 	combo.value = valueToSelect;
		 }
	}	
}

ControlPriorityList.prototype.setValue = function(field, obj) {
  var isExpressionMode=false;
  if (field.getMode() == Record.MODE_SEARCH_FT) {
  }
   field.setValueFromString(obj.value,isExpressionMode);
   field.setVisibleValue(obj.label);
}


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlTypo inheritance
 */
ControlTypo.prototype = new ControlGeneric;
ControlTypo.prototype.constructor = ControlTypo;

/**
 * @private
 */
ControlTypo.superclass = ControlGeneric.prototype;




ControlTypo.CONTROLTYPE = "typo";

function ControlTypo(controlValue) {
    this.init(controlValue);
    this.inputs=[];
    this.outputs=[];

}

ControlTypo.prototype.addInput=function(alias, field){
    this.inputs.push({"alias":alias, "field" : field});
}

ControlTypo.prototype.addOutput=function(alias, field){
    this.outputs.push({"alias":alias, "field" : field});
}


ControlTypo.prototype.getInputs=function(){
    return this.inputs;
}

ControlTypo.prototype.getOutputs=function(){
    return this.outputs;
}

ControlTypo.prototype.getField=function(alias){
    var field = null;
    var attributes = [];
    attributes.push.apply(attributes, this.inputs);
    attributes.push.apply(attributes, this.outputs);

    for (var i=0; i<attributes.length;i++) {
        if (attributes[i].alias == alias) {
            field = attributes[i].field;
            break;
        }
    }
    return field;

}


ControlTypo.prototype.buildAutocomplete = function(field, typoAttField) {
    var f = typoAttField;
    //init field
    var fObj = f.getObj();
    fObj.data = {};
    fObj.data.typoControl = this;
    fObj.data.typoField = field;
    f.setEnabled(true);
    f.setReadOnly(false);

    var controlTypoAtt = f.getControl(ControlTypoAtt);
    if (controlTypoAtt) {
        var alias = controlTypoAtt.getAlias();
        this.addInput(alias, f);
    }
    var fObj = f.getAssistObj();
    if (window.jQuery  && window.jQuery.ui ) {
      if ($(fObj)) {
          $(fObj).autocomplete({
              minLength: 0,
              source: ControlTypo.getSource,
              select: ControlTypo.onSelect
          })
          .change(function(){
              var val = $(this).val();
              //if empty one input, clear outputs
              if (!val) {
                  var field  = ESField.getFromObj(this);
                  field.clear();
                  var fObj = field.getObj();
                  var controlTypo = fObj.data.typoControl;
                  controlTypo.clearOutputs();
                  fObj.data.typoField.clear();
              }
          })
          .attr("maxlength", $(fObj).attr("size"));
      }
    }

}



ControlTypo.prototype.onInitField = function(field) {
    var tempInputs = [];


    var inputs=this.getParamList("Inputs");
    var record = field.getRecord();
    var mode = record.getMode();
    for (var i=0; i<inputs.length; i++ ) {
        var f = record.getField(inputs[i]);
        this.buildAutocomplete(field, f);
        tempInputs[f.getName()] = f;
    }

    //outputs parameter is not mandatory
    var outputs = this.getParamList("Outputs");
    if (!outputs) {
        outputs = [];
        var fields = record.getAllFields();
        for (var i=0; i<fields.length; i++ ) {
            var f = fields[i];

            if (!tempInputs[f.getName()]) {
                var controlTypoAtt = f.getControl(ControlTypoAtt);
                if (controlTypoAtt) {
                    outputs.push(f.getName());
                }
            }
        }
    }

    for (var i=0; i<outputs.length; i++ ) {
        var f = record.getField(outputs[i]);
        var controlTypoAtt = f.getControl(ControlTypoAtt);
        if (controlTypoAtt) {
            //In search mode consider outputs as inputs to allow them to be searched
            /*if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {
                this.buildAutocomplete(field, f);
            }
            else {*/
                this.addOutput(controlTypoAtt.getAlias(), f);
            //}
        }
    }

}

ControlTypo.prototype.clearOutputs = function(eventObj) {
    var outputs = this.getOutputs();
    for (var i=0; i<outputs.length; i++ ) {
        outputs[i].field.clear();
    }
}



ControlTypo.getSource = function(request, response) {

        var field  = ESField.getFromObj($(this.element).get(0));
        //var record  = field.getRecord();


        var mode = field.getMode();
        var searchOnObsolete = (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT);
        var params = {"inputs":[], "searchInObsolete":searchOnObsolete};

        var fObj = field.getObj();
        var inputs = fObj.data.typoControl.getInputs();
        for (var i=0; i<inputs.length; i++ ) {
            var f = inputs[i].field;
            var inputId = f.getRealValue();
            if (field.getName().toUpperCase()==f.getName().toUpperCase() ) {
                params.search = {"name":inputs[i].alias, "value" : request.term}
            }
            else if (inputId) {
                params.inputs.push({"name":inputs[i].alias, "id" : inputId});
            }

        }
        $.ajax({
            type : 'POST',
            url : 'Archives',
            data : {
              "Action" : "DescTypologiesFuzzySearch",
              "Params" : $.toJSON(params)
            },
            dataType : "xml",
            success : function(xml, textStatus, jqXHR) {
                var data = [];
                $(xml).find("Attribute").each(function(){
                    data.push({
                        label: $(this).text(),
                        id: $(this).attr("id")
                     });
                });
                response(data);
            },
            error : function(jqXHR, textStatus, errorThrown) {

            }
        });
        //alert($.toJSON(params));

}



ControlTypo.onSelect = function( event, ui ) {
      if (ui.item) {
        var field  = ESField.getFromObj(event.target);
        //init current field
        field.setRealValue(ui.item.id);
        field.changeField();
        
        var fObj = field.getObj();
        var record  = field.getRecord();
        var inputs = fObj.data.typoControl.getInputs();
        var outputs = fObj.data.typoControl.getOutputs();

        var mode = field.getMode();
        var searchOnObsolete = (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT);
        var params = {"inputs":[], "outputs":[], "sources":[], "searchInObsolete":searchOnObsolete};

        for (var i=0; i<inputs.length; i++ ) {
            var f = inputs[i].field;
            var inputId = f.getRealValue();
            if (inputId) {
                params.inputs.push({"name":inputs[i].alias, "id" : inputId});
            }
            else {
                params.outputs.push({"name":inputs[i].alias})
            }
        }


        for (var i=0; i<outputs.length; i++ ) {
            params.sources.push({"name":outputs[i].alias})
        }

       //alert($.toJSON(params));

        $.ajax({
            type : 'POST',
            url : 'Archives',
            data : {
              "Action" : "DescTypologiesSearchByCriteria",
              "Params" : $.toJSON(params)
            },
            dataType : "xml",
            success : function(data, textStatus, jqXHR) {
                var fObj = field.getObj();
                var typologyId = $( "TypoSearchResult", data).attr("typologyId");
                if (typologyId) {
                    fObj.data.typoField.setRealValue(typologyId);
                }

                    $( "Output", data ).each(function(){
                       var count = $(this).attr("count");
                       var alias = $(this).attr("name");
                       var f = fObj.data.typoControl.getField(alias)
                       if (typologyId) {
                           var values =[];
                           var ids =[];
                           $(this).find("Attribute").each(function(){
                               values.push($(this).text());
                               ids.push($(this).attr("id"));
                           });
                           var sValues =  f.getValueFromArray(values, false);
                           f.setVisibleValue(sValues);

                           var sIds =  f.getValueFromArray(ids, false);
                           f.setRealValue(sIds);
                           
                           f.changeField();
                       }
                       else {

                           if (count == "1") {
                               var att = $(this).find("Attribute");
                               f.setVisibleValue(att.text());
                               f.setRealValue(att.attr("id"));
                               f.changeField();
                           }

                       }
                    })




            },
            error : function(jqXHR, textStatus, errorThrown) {

            }
        });
    }
//    event.stopPropagation();
}



/* ---------------------------------------------------------------------- */
/**
 * Setup ControlTypo inheritance
 */
ControlTypoAtt.prototype = new ControlGeneric;
ControlTypoAtt.prototype.constructor = ControlTypoAtt;

/**
 * @private
 */
ControlTypoAtt.superclass = ControlGeneric.prototype;




ControlTypoAtt.CONTROLTYPE = "typoatt";

function ControlTypoAtt(controlValue) {
    this.init(controlValue);
    this.alias=null;
}

ControlTypoAtt.prototype.getAlias = function() {
    if (this.alias==null) {
        this.alias = this.getParam("Alias",'');
    }
    return this.alias;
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
 * This class manages a topicmap for one field.
 *
 * @class This class manages tm.<br/>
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
 * This method displays topic map assistance via apps/ads/templates/assistant/tm.htm template
 *
 * @param {ESField} field  the field which needs assistance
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
  url += "&FieldDesc=" + encodeURIComponent(field.getDesc());
  url += "&OccDBName=" + rec.getDBName();
  url += "&OccTableName=" + rec.getTableName();
  showAssistant(url, "Thesaurus", field.getAssistObj(), 860,530);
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
 * This class manages a catagorization for one field.
 *
 * @class This class manages the cats control.<br/>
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
          + "&RecordKey="+record.getKey(Record.escapeURL)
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
 * @param {ESField} field  the field to process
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
    this.mandatory=null;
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
    this.js =  javascript;
}

ControlMandatory.prototype.setMode = function(mode) {
     this.mode = mode;
}

ControlMandatory.prototype.getFieldName = function() {
    if (this.fieldName == null) {
      this.fieldName = this.getParam("fieldName","");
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
      this.fieldOperator = this.getParam("fieldOper","");
    }
    return this.fieldOperator;
}

ControlMandatory.prototype.getJavascript = function() {
    if (this.js == null) {
      this.js = this.getParam("js","");
    }
    return this.js;
}

ControlMandatory.prototype.getMode = function() {
    if (this.mode == null) {
      this.mode = this.getParam("mode","");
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


        if (controlfieldOper == "ISNULL") {
            isConditionTrue = (values.length == 0);
        }
        else if (controlfieldOper == "ISNOTNULL") {
            isConditionTrue = (values.length != 0);
        }
        else {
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
  if (valueToCompare == "#TODAY#"||valueToCompare == "$TODAY") {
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
      condition = this.evalJS(js)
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


  field.setMandatory(isMandatory);





}



ControlMandatory.prototype.getDefaultControlType = function() {
  return ControlMandatory.CONTROLTYPE;
}

ControlMandatory.prototype.getConditionType = function(){
  var ret="none";
  if (this.getJavascript()) {
    ret = "js";
  }else if(this.getMode()) {
    ret = "mode";
  } else if(this.getFieldName() &&  this.getFieldOperator())  {
    ret = "condition";
  }
  return ret;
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
    else if(this.getFieldName() &&  this.getFieldOperator())  {
      ret += "fieldName=" + this.getFieldName();
      ret += ";fieldOper="  + this.getFieldOperator();
      if (this.getFieldOperator() != "ISNULL" && this.getFieldOperator() != "ISNOTNULL") {
        ret += ";fieldValues=";
        var fieldValues = this.getFieldValues();
        if(fieldValues) {
          ret += fieldValues;
        }
      }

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
  this.emptyField=null;
  this.mandatory = null;
  this.onHide = null;
}


ControlDisplay.prototype.setMandatory = function(mandatory) {
    this.mandatory = mandatory;
}

ControlDisplay.prototype.getMandatory = function() {
   if (this.mandatory == null) {
     this.mandatory = this.getParam("mandatory","");
   }
   return this.mandatory;
}


ControlDisplay.prototype.isMandatory= function() {
    var strMan=this.getMandatory();
    var isMandatory = false;
    if(strMan=="yes"){
      isMandatory=true;
    }
    return isMandatory;
}


ControlDisplay.prototype.getOnHide = function() {
    if (this.onHide == null) {
      this.onHide = this.getParam("onHide","");
    }
    return this.onHide;
 }

ControlDisplay.prototype.setDisabledOnHide= function(disabled) {
    if (disabled == true || disabled == "true") {
        this.onHide = "disabled";
    }
    else {
        this.onHide = null;
    }
}


ControlDisplay.prototype.isDisabledOnHide= function() {
    return this.getOnHide() == "disabled";
}


ControlDisplay.prototype.onInitField = function(field) {
  this.enableField(field);
}

ControlDisplay.prototype.onChangeField = function(field, changedField) {
  this.onInitField(field);
}


ControlDisplay.prototype.enableField = function(field) {

  var isEnabled = true;
  isEnabled = this.isDisplay(field);


  if (this.isDisabledOnHide()) {
    field.setEnabled(isEnabled);
  }



  var styleDisplay = '';
  if (!isEnabled) {
    styleDisplay = 'none';
  }
  if (this.isMandatory()) {
    this.setMandatoryField (field, isEnabled);
  }
  var parentObj = ControlDisplay.getParentObj(field);
  parentObj.style.display = styleDisplay;
}


ControlDisplay.prototype.isDisplay = function(field) {
  var mode = field.getMode();

  var display;
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT || mode == Record.MODE_REPLACE) {
    display = true;
  }
  else {
    display = this.evaluateCondition(field);
  }
  return display;
}


ControlDisplay.getParentObj = function(field) {
  var parentObj = document.getElementById(field.getName() + "_div");
  if (!parentObj) {
      var sId = "div_lib_" + field.getRecord().getDBName() + "_" + field.getRecord().getTableName() + "_" + field.getName();
      parentObj = document.getElementById(sId);
      if (parentObj) {
        parentObj = parentObj.parentNode.parentNode;
      } else {
        parentObj = field.getObj().parentNode;
      }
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
  ret+=";"
  if (this.getMandatory()) {
      ret += "mandatory="+this.getMandatory()+";";
  }
  if (this.isDisabledOnHide()) {
      ret += "onHide=disabled;";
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


ControlDetails.prototype.getInsertTableName=function(){
    var tableName = this.getTableName();
    return this.getParam('InsertTableName', tableName);
}

//For assistant link
ControlDetails.prototype.getReturnField=function(){
  return(this.getParam('LinkChildField'));
}


ControlDetails.prototype.getSrcFields=function(){
  return(this.getParamList('LabelField'));
}

ControlDetails.prototype.getLinkField=function(){
    return(this.getParam('LinkField'));
}


ControlDetails.prototype.getSearchFields=function(){
  return(this.getParamList('SearchField'));
}

ControlDetails.prototype.getViewMode=function(){
  return(this.getParamList('Mode'));
}

ControlDetails.prototype.getLinkTableName=function(){
    return(this.getParam('LinkTableName'));
}

ControlDetails.prototype.getLinkParentField=function(){
    return(this.getParam('LinkParentField'));
}

ControlDetails.prototype.getLinkChildField=function(){
    return(this.getParam('LinkChildField'));
}

ControlDetails.prototype.getUnicityFields=function(){
    return(this.getParamList('UnicityFields'));
}


ControlDetails.prototype.getDeleteMode=function(){
    return(this.getParam('DeleteMode'));
}


ControlDetails.prototype.isViewMode=function(){
    return(this.getParam('ViewMode') != "no");
}

ControlDetails.prototype.isUpdateMode=function(){
    return(this.getParam('UpdateMode') != "no");
}

ControlDetails.prototype.isIdentMode=function(){
    return(this.getParam('IdentMode') != "no");
}


ControlDetails.prototype.showLink=function(field, linkCode) {
  if (field.isEnabled()) {
      var h=this.getParam('Width','1000');
      var w=this.getParam('Height','800');

      var record = field.getRecord();
      try {field_setCurrent(field);} catch  (e) {}
      field.setCurrentControl(this);

      var url = "ShowPage?UseFM=yes&Template=Records/details/frmDetails.htm";
      url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
      url += "&Code=" + record.getCleanKey()
      url += "&DetailIndex=" + this.getIndex();
      url += "&LinkCode=" + linkCode;
      url += "&Mode=" + field.getMode();
      url += "&FieldName=" + field.getName();
      url += "&ContextParams=R.ProfileContext=" + record.getProfileContext();

      showAssistant(url, "Details", field.getAssistObj(), h, w);
  }
}


ControlDetails.prototype.showLinkInsert = function(field, subRecord) {
    if (field.isEnabled()) {
        var h=this.getParam('Width','800');
        var w=this.getParam('Height','600');

        var record = field.getRecord();
        try {field_setCurrent(field);} catch  (e) {}
        field.setCurrentControl(this);

        var url = "ShowPage?UseFM=yes&Template=Records/details/frmDetails.htm";
        url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
        url += "&Code=" + record.getCleanKey()
        url += "&DetailIndex=" + this.getIndex();
        url += "&Mode=insert";
        if (subRecord) {
            url += "&SubCode=" +  subRecord.getCleanKey();
        }
        url += "&RecordId=ALL";
        url += "&FieldName=" + field.getName();
        url += "&ContextParams=R.ProfileContext=" + record.getProfileContext();


        showAssistant(url, "Details", field.getAssistObj(), h, w);
    }
}

ControlDetails.prototype.deleteLink=function(field, linkCode) {

    if (field.isEnabled()) {
        if (confirm ("${tr.DoYouReallyWantToDeleteSelectedLink}")) {
            var record = field.getRecord();

            var url = "DetailsUtils?Action=RemoveLink"
            url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
            url += "&DetailIndex=" + this.getIndex();
            url += "&LinkCode=" + linkCode;
            url += "&Mode=show"
            url += "&FieldName=" + field.getName();
            url += "&ContextParams=R.ProfileContext=" + record.getProfileContext();


            var xmlHttp = XmlHttp.create();
            var bAsync = false;
            xmlHttp.open('POST', url, bAsync);
            xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
            xmlHttp.setRequestHeader('charset', 'UTF-8');
            xmlHttp.send(null);

            this.refresh(field);
        }
    }
}

ControlDetails.prototype.getFieldList=function(){
  return(this.getParam('FieldList'));
}

ControlDetails.prototype.refresh=function(field, page) {
    if (field.isEnabled()) {
        var record = field.getRecord();

        var url = "DetailsUtils?Action=GetDetail";
        url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
        url += "&DetailIndex=" + this.getIndex();
        url += "&FieldName=" + field.getName();
        url += "&Code=" + record.getCleanKey();
        url += "&Template=Records/details/include/details.htm";
        url += "&Root=Details.Detail";
        url += "&Mode=" + field.getMode().toLowerCase();
        if (page) {
            url += "&Page=" + page;
        }

        var divId = "div_" + record.getDBName()
                 + "_" + record.getTableName()
                 + "_" + field.getName()
                 + "_detail" + this.getIndex();

        var xmlHttp = XmlHttp.create();
        var bAsync = true;
        xmlHttp.open('POST', url, bAsync);
        xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xmlHttp.setRequestHeader('charset', 'UTF-8');
        if (bAsync) {
          xmlHttp.onreadystatechange = function () {
              if (xmlHttp.readyState == 4) {
                  var div = document.getElementById(divId);
                  div.innerHTML = xmlHttp.responseText;
              }
          };
        }
        xmlHttp.send(null);

     }
  }


ControlDetails.prototype.search = function(field) {
  if (field.isEnabled()) {
    var h=this.getParam('Width','900');
    var w=this.getParam('Height','600');


    var record = field.getRecord();
    try {field_setCurrent(field);} catch  (e) {}
    field.setCurrentControl(this);

    var url = "DetailsUtils?Action=GetLinkSearch";
    url += "&DBName=" + record.getDBName() + "&TableName=" + record.getTableName();
    url += "&DetailIndex=" + this.getIndex();
    url += "&FieldName=" + field.getName();
    url += "&Code=" + record.getCleanKey();
    url+=  "&Template=" + this.getParam("TemplateControl", "assistants/details/frmDetails.htm");
    url += "&Root=Details.Detail";
    

    var filter = "";
    var linkField = this.getLinkField();
    if (linkField) {
        filter = linkField + " is null"
    }
    var customfilter = this.getFilterQuery();
    if (customfilter) {
        if (filter) {
            filter == " and ";
        }
        filter += customfilter;
    }


    url += "&FilterQuery=" + filter;
    showAssistant(url, "Link", field.getAssistObj(), h, w);
  }
}


ControlDetails.prototype.getProfileURI = function(field) {
    var profileURI = this.getParam('ProfileURI');

    if (profileURI != null && profileURI.length>0) {
        var idx = profileURI.indexOf("/");
        if (idx == -1) {
            profileURI =  this.getDBName() + "/" + profileURI;
        }
        if (profileURI.indexOf("esprf:///") == -1) {
          profileURI = "esprf:///"+profileURI+"/";
        }
    }
    return profileURI;
}


ControlDetails.prototype.getFilterQuery = function() {
    return this.parseParameter("SearchFilter");
}


ControlDetails.prototype.storeLink = function (field, sub, link, onComplete, onError) {
    var store= false;
    var bContinue=true
    var checkUnicity = true;
    while (bContinue) {
        var xmlHttp = XmlHttp.create();
        try {
            var xml = this.getXmlRpcHeader();
            xml += this.getXMLDetails(sub);
            if (link) {
                xml += this.getXMLDetails(link);
            }
            xml += this.getXmlRpcFooter(field);
            xmlHttp.open('POST', 'DetailsUtils?Action=StoreLink&CheckUnicity=' + (checkUnicity?"yes":"no"), false);
            xmlHttp.setRequestHeader('charset', 'UTF-8');
            xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
        
            xmlHttp.send(xml);
            var doc = xmlHttp.responseXML;
            var responseText = xmlHttp.responseText;
            if (doc && doc.documentElement) {
                var  root = doc.documentElement;
                var linkCode = root.getAttribute("code");
                if (linkCode) {
                    
                    store = true;
                    onComplete(linkCode);
                    this.refresh(field);
                    bContinue = false;
                }
        
                if (!store) {
                    bContinue= false;
                    var  messages = doc.getElementsByTagName("message");
                    if (messages) {
                        var message = messages.item(0).firstChild.nodeValue;
                        var typeError =  "";
                        if (responseText.indexOf("RecordUnicityException") >0 || responseText.indexOf("RecordContentAlreadyexists") >0) {
                            typeError = "RECORD_UNICITY";
                            bContinue =  onError(responseText, typeError);
                            checkUnicity = !bContinue;
                        }
                        
                        else {
                            onError(message, typeError);
                        }
                    }
                }
            }
        }
        catch(e) {
            bContinue= false;
            alert(e);
        }
    }

}






/**
 * @private
 */
ControlDetails.prototype.getXMLDetails = function(record) {
    var key = "";

        var fields;
        if (record.getMode() == Record.MODE_INSERT) {
            fields =  record.getNonEmptyFields(true);
        }
        else {
            fields =  record.getModifiedFields(true);
        }
        key =  record.getCleanKey();
        if (!key) {key ="";}


        var xml = '  <record dbname="' + record.getDBName() + '"'
            +   ' tablename ="' + record.getTableName() + '"'
            +   ' code ="' + key + '"'
            +   ' profileURI ="' + record.getProfileURI() + '">\n';

        if (fields) {
            for (var i=0; i<fields.length; i++) {
              var field =  fields[i];
              xml+= '    <' + field.getName() + '>' + field.getXMLValue() + '</' + field.getName() + '>\n';
            }
            xml += '   </record>';
        }

    return xml;
}


/**
 * @private
 */
ControlDetails.prototype.getXmlRpcHeader = function() {
  var xml = '<?xml version="1.0"?>\n';
  xml += '<methodCall>\n';
  xml += '<methodName>Details</methodName>\n';
  xml += '  <' + 'params>\n';
  xml += '    <param>\n';
  xml += '      <value>\n';
  xml += '      <struct>\n';
  xml += '        <member>\n';
  xml += '          <name>Data</name>\n';
  xml += '          <value><string><![CDATA[\n';
  xml += '<records>\n'

  return xml;
}


/**
 * @private
 */
 ControlDetails.prototype.getXmlRpcFooter = function(field)  {
  var record = field.getRecord();

  var xml = '\n</records>\n'
  xml += '          ]]></string></value>\n';
  xml += '        </member>\n';
  xml += '        <member>\n';
  xml += '          <name>DBName</name>\n';
  xml += '          <value><string>' + record.getDBName() + '</string></value>\n';
  xml += '        </member>\n';

  xml += '        <member>\n';
  xml += '          <name>TableName</name>\n';
  xml += '          <value><string>' + record.getTableName() + '</string></value>\n';
  xml += '        </member>\n';

  xml += '        <member>\n';
  xml += '          <name>Code</name>\n';
  xml += '          <value><string>' + record.getCleanKey() + '</string></value>\n';
  xml += '        </member>\n';

    xml += '        <member>\n';
    xml += '          <name>FieldName</name>\n';
    xml += '          <value><string>' + field.getName() + '</string></value>\n';
    xml += '        </member>\n';

    xml += '        <member>\n';
    xml += '          <name>DetailIndex</name>\n';
    xml += '          <value><string>' + this.getIndex() + '</string></value>\n';
    xml += '        </member>\n';

  xml += '      </struct>\n';
  xml += '      </value>\n';
  xml += '    </param>\n';
  xml += '  </params>\n';
  xml += '</methodCall>';

  return xml;
}


/* ------------------------------------------- */
/* session Control */

try {

    ControlSession.prototype = new ControlGeneric;
    ControlSession.prototype.constructor = ControlSession;
    ControlSession.superclass = ControlGeneric.prototype;

}

catch(e) {}

ControlSession.CONTROLTYPE = "session";

function ControlSession(controlValue) {
    this.init(controlValue);
}

/* ------------------------------------------- */
/* sessupd Control */

try {

    ControlSessionUpdate.prototype = new ControlSession;
    ControlSessionUpdate.prototype.constructor = ControlSession;
    ControlSessionUpdate.superclass = ControlSession.prototype;

}

catch(e) {}

ControlSessionUpdate.CONTROLTYPE = "sessupd";

function ControlSessionUpdate(controlValue) {
    this.init(controlValue);
}


/* ------------------------------------------- */
/* sessins Control */

try {

    ControlSessionInsert.prototype = new ControlSession;
    ControlSessionInsert.prototype.constructor = ControlSession;
    ControlSessionInsert.superclass = ControlSession.prototype;

}

catch(e) {}

ControlSessionInsert.CONTROLTYPE = "sessins";

function ControlSessionInsert(controlValue) {
    this.init(controlValue);
}

/* ------------------------------------------- */
/* force Control */

try {

    ControlForce.prototype = new ControlGeneric;
    ControlForce.prototype.constructor = ControlForce;
    ControlForce.superclass = ControlGeneric.prototype;

}

catch(e) {}

ControlForce.CONTROLTYPE = "force";

function ControlForce(controlValue) {
    this.init(controlValue);
}
/* ---------------------------------------------------------------------- */
/* htmlElement Control */

try {

  HtmlElement.prototype = new ControlGeneric;
  HtmlElement.prototype.constructor = HtmlElement;
  HtmlElement.superclass = ControlGeneric.prototype;

}

catch(e) {}

HtmlElement.CONTROLTYPE = "HtmlElement";
/**
 * Creates a new instance of ControlMoss.
 *
 *
 */
function HtmlElement(controlValue) {
this.init(controlValue);
  this.stringValue =controlValue;

}




/**
 * Set value from string.
 *
 * @param {ESField}
 *            field the field to process
 * @param {String}
 *            obj the value to set
 *
 * @see ESField#setValueFromString
 */
HtmlElement.prototype.setValue = function(field, obj) {



}
HtmlElement.prototype.init = function(controlValue) {
    HtmlElement.superclass.init.call(this, controlValue);
    }
/**
 *
 *
 * @param {ESField}
 *            field the field which needs assistance
 */
HtmlElement.prototype.display = function(field) {

}
HtmlElement.prototype.getRank = function() { return 1 };

/* ---------------------------------------------------------------------- */
/*  Control URL*/

try {

    ControlURL.prototype = new ControlGeneric;
    ControlURL.prototype.constructor = ControlURL;
    ControlURL.superclass = ControlGeneric.prototype;

}

catch(e) {}

ControlURL.CONTROLTYPE = "url";
/**
 * Creates a new instance of ControlMoss.
 *
 *
 */
function ControlURL(controlValue) {
  this.init(controlValue);
  this.stringValue =controlValue;
}


ControlURL.prototype.getRank = function() { return 0 };



/* ---------------------------------------------------------------------- */
/*  Control Raw*/

try {

    ControlRaw.prototype = new ControlGeneric;
    ControlRaw.prototype.constructor = ControlRaw;
    ControlRaw.superclass = ControlGeneric.prototype;

}

catch(e) {}

ControlRaw.CONTROLTYPE = "raw";
/**
 * Creates a new instance of ControlMoss.
 *
 *
 */
function ControlRaw(controlValue) {
  this.init(controlValue);
  this.stringValue =controlValue;
}


ControlRaw.prototype.getRank = function() { return 1};


/* ---------------------------------------------------------------------- */
/**
 * Setup ControlTypologieXml
 */

ControlXmlForm.prototype = new ControlGeneric;
ControlXmlForm.prototype.constructor = ControlXmlForm;
ControlXmlForm.superclass = ControlGeneric.prototype;

ControlXmlForm.CONTROLTYPE = "xmlForm";

/**
 * Creates a new instance of ControlLink.
 */
function ControlXmlForm(controlValue) {
  this.init(controlValue);
  this.type = null;
}

/**
 * @private
 */
ControlXmlForm.prototype.init = function(controlValue) {
  ControlXmlForm.superclass.init.call(this, controlValue);
}

/**
 * Get the Type parameter value
 *
 * @return the Type parameter value
 * @type String
 */
ControlXmlForm.prototype.getType = function() {
    if (this.type == null) {
      this.type = this.getParam("Type", "");
    }
    return this.type;
}

/**
 * This method displays the xml edit form.
 *
 * @param {ESField} field  the field which needs assistance
 */
ControlXmlForm.prototype.display = function(field) {
  var url = "ShowPage?UseFM=yes&Template="
  url+=  "assistants/xmlForm/frmXmlForm.htm";
  url += "&Type=" + this.getType();
  showAssistant(url, "XML Form", field.getAssistObj(), 480, 350);
}

/**
 * Return a document for a xml string
 */
ControlXmlForm.prototype.getXMLObj = function(xmlstr) {
  var fctXMLDoc = XmlDocument.create();
  fctXMLDoc.loadXML(xmlstr);
  return fctXMLDoc.documentElement;
}

/**
 * Change the value of the field (xml string)
 */
ControlXmlForm.prototype.setValue = function(field, xmlstr) {
  field.setRealValue(xmlstr);
}

/**
 * Init
 */
ControlXmlForm.prototype.onInitField = function(field) {
  field.getRealObj().readOnly=true;
}


/* ---------------------------------------------------------------------- */


/**
 * Constant for  mailfolder control
 * @type String
 */
ControlFactory.TYPE_MAILFOLDER = ControlMailFolder.CONTROLTYPE.toUpperCase();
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
 * Constant for prf control
 * @type String
 */
ControlFactory.TYPE_PRF = ControlPRF.CONTROLTYPE.toUpperCase();
/**
 * Constant for link control
 * @type String
 */
ControlFactory.TYPE_LINK = ControlLink.CONTROLTYPE.toUpperCase();

/**
 * Constant for  prioritylist control
 * @type String
 */
ControlFactory.TYPE_PRIORITY_LIST = ControlPriorityList.CONTROLTYPE.toUpperCase();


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
 * Constant for browsing files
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
 * Constant for uri control
 * @type String
 */
ControlFactory.TYPE_URI = ControlUri.CONTROLTYPE.toUpperCase();

/**
 * Constant for  encryption control
 * @type String
 */
ControlFactory.TYPE_ENCRYPTION = ControlEncryption.CONTROLTYPE.toUpperCase();

/**
 * Constant for  replace control
 * @type String
 */
ControlFactory.TYPE_REPLACE = ControlReplace.CONTROLTYPE.toUpperCase();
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
 * Constant for readonly control
 * @type String
 */
ControlFactory.TYPE_HTMLELEMENT = HtmlElement.CONTROLTYPE.toUpperCase();


/**
 * Constant for URL control
 * @type String
 */
ControlFactory.TYPE_URL = ControlURL.CONTROLTYPE.toUpperCase();


/**
 * Constant for raw control
 * @type String
 */
ControlFactory.TYPE_RAW = ControlRaw.CONTROLTYPE.toUpperCase();

/**
 * Constant for xmlForm control
 * @type String
 */
ControlFactory.TYPE_XMLFORM = ControlXmlForm.CONTROLTYPE.toUpperCase();


/**
 * Constant for typo control
 * @type String
 */
ControlFactory.TYPE_TYPO = ControlTypo.CONTROLTYPE.toUpperCase();


/**
 * Constant for typoatt control
 * @type String
 */
ControlFactory.TYPE_TYPOATT = ControlTypoAtt.CONTROLTYPE.toUpperCase();


/**
 * Constant for hijri control
 * 
 * @type String
 */
ControlFactory.TYPE_HIJRIDATE = ControlHijriDate.CONTROLTYPE.toUpperCase();



/**
* Constant for standard controls list
* @type String
*/
ControlFactory.CONTROL_LIST = [ControlDate,
                                ControlHTML,
                                ControlXML,
                                ControlXmlForm,
                                ControlPRF,
                                ControlLink,
                                ControlMailFolder,
                                ControlTM,
                                ControlCTR,
                                ControlIDIR,
                                ControlList,
								ControlPriorityList,  
                                ControlDefault,
                                ControlUri,
                                ControlEncryption,
                                ControlReplace,
                                ControlJS,
                                ControlCats,
                                ControlDisplay,
                                ControlReadOnly,
                                ControlMandatory,
                                ControlDisabled,
                                ControlSession,
                                ControlSessionUpdate,
                                ControlSessionInsert,
                                HtmlElement,
                                ControlURL,
                                ControlRaw,
                                ControlForce,
                                ControlHijriDate
                                ]

/**
* @class This class is a {@link ControlGeneric} factory
* @constructor
*/

function ControlFactory() {
}

ControlFactory.getControls = function(control, field) {
  var controlList = new Array();

  if (control) {
    if (control.indexOf("http://")>=0) {

        var controls = control.split("�");
        for (var i=0; i<controls.length; i++) {
            var controlObj = null;
            var controlValue = controls[i];

            controlList.push(ControlFactory.getControl(controlValue, field));
        }
    }
    else {
        var cleaned = new Array();
        var controls = control.split(";");

        if (controls.length == 1) {
            controlList.push(ControlFactory.getControl(controls[0], field));
        }
        else {
            var cur = -1;
            for (var i=0; i<controls.length; i++) {
                var controlValue = controls[i];
                if (controlValue.length > 0) {
                    var possep = controlValue.indexOf(":");
                    var posega = controlValue.indexOf("=");
                    if (posega >= 0) {
                        if (possep >= 0) {
                            // le : avant le =
                            if (possep < posega) {
                                cur++;
                                cleaned[cur] = controlValue;
                            }
                            else {
                                // le : avant le =
                                cleaned[cur] = cleaned[cur] +";" +controlValue;
                            }
                        }
                        else {
                            cleaned[cur] = cleaned[cur] +";" +controlValue;
                        }
                    }
                    else if (possep > 0) {
                        cur++;
                        cleaned[cur] = controlValue;
                    }
                    else {
                        cleaned[cur] = cleaned[cur] +";" +controlValue;
                    }
                }
                else if (i == (controls.length - 1)) {
                    cleaned[cur] = cleaned[cur] +";";
                }
            }

            for (var i=0; i<=cur; i++) {
                controlList.push(ControlFactory.getControl(cleaned[i], field));
            }
        }
    }
  }
  return controlList;
}



/**
 * Creates a new Control instance. The class of this object must inherit from
 * {@link ControlGeneric}.<br/>
 * You can implement <b>ControlFactory_getSpecificControl (controlType, controlParams) </b>
 * if you want to manage new controls or extend an existing one.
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
ControlFactory.getControl = function(controlValue, field) {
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
        case ControlFactory.TYPE_PRF:
              control = new ControlPRF(controlParams);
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
		    case ControlFactory.TYPE_PRIORITY_LIST:
              control = new ControlPriorityList(controlParams);
              break;   
            case ControlFactory.TYPE_DEFAULT:
              control = new ControlDefault(controlParams);
              break;
            case ControlFactory.TYPE_URI:
                control = new ControlUri(controlParams);
                break;
            case ControlFactory.TYPE_ENCRYPTION:
              control = new ControlEncryption(controlParams);
              break;
            case ControlFactory.TYPE_MAILFOLDER:
              control = new ControlMailFolder(controlParams);
              break;
              case ControlFactory.TYPE_REPLACE:
              control = new ControlReplace(controlParams);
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
            case ControlFactory.TYPE_HTMLELEMENT:
              control = new HtmlElement(controlParams);
              break;
            case ControlFactory.TYPE_URL:
                control = new ControlURL(controlParams);
                break;
            case ControlFactory.TYPE_RAW:
                control = new ControlRaw(controlParams);
                break;
            case ControlFactory.TYPE_XMLFORM:
                control = new ControlXmlForm(controlParams);
                break;
            case ControlFactory.TYPE_TYPO:
                control = new ControlTypo(controlParams);
                break;
            case ControlFactory.TYPE_TYPOATT:
                control = new ControlTypoAtt(controlParams);
                break;
			case ControlFactory.TYPE_HIJRIDATE:
				control = new ControlHijriDate(controlParams);
				break;
        }
        if (!control) {
          if (controlTypeUpper.length > 3 && controlTypeUpper.substring (0,4) == ControlFactory.TYPE_LINK) {
              control = new ControlLink();
              control.init(controlParams);
          }
        }
     if (!control) {
          if (controlTypeUpper.length > 3 && controlTypeUpper.substring (0,4) == ControlFactory.TYPE_LIST) {
              control = new ControlList();
              control.init(controlParams);
          }
        }
     if (!control) {
         if (controlTypeUpper.length > 3 && controlTypeUpper.substring (0,4) == ControlFactory.TYPE_PRIORITY_LIST) {
             control = new ControlPriorityList();
             control.init(controlParams);
        }
    }
        if (!control) {
            control = new ControlGeneric(controlParams);
        }

      }
      control.setControlType(controlType);

    }
    //No control but parameters
    else {
      control = new ControlPhantom(controlValue);
      control.setControlType("phantom");
    }
    control.setField(field);

  }
  return control;
}

function specificOnLoad() {
  //Used to launch specific JS for includes
}


