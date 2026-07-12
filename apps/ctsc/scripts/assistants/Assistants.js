/* Fonction des assistants nouvelle version */
/* <!-- version : $Revision: 1.1 $  --> */

/* -------------------------------------------------- */



Assistants.getCurrentField = function(target) {
  var field = null;
  //Modal window
  var opener =  target.parent.dialogArguments;
  if (!opener) {
    //Standard window (Mozilla)
    opener = target.opener;
  }
  //div
  if (!opener) {
	  opener = target.parent.opener;
  }
  field = opener.getCurrentField();
  return field;
};


Assistants.closeAssistant = function(target) {
  var field = null;
  //Modal window
  var opener =  target.parent.dialogArguments;
  if (!opener) {
    //Standard window (Mozilla)
    opener = target.opener;
  }
  if (opener) {
    target.close();
  }
  //div
  else {
    target.parent.closeAssistant();
  }
};




//* Object Assistants */
function Assistants (doc){
var assistDiv  = null;
var assitView  = null;
var urlDefault = "about:blank"; // "ShowPage?Template=blank.htm";
var HTMLobject = null;

  var Doc = null;
  if(doc == null){
    Doc = document;
  }else{
    Doc = doc;
  }

  this.savePosition  = false;
  this.saveCookies   = true;
  this.modal=false;
  this.window = null;
  

  //Initialisation Method --------------------
  Assistants.prototype.init = function(HTMLobj) {
    assistDiv = Doc.getElementById("assistDiv");
    /*if(!assistDiv ){
      alert("[Object Assistants.init()] ERROR : ${tr.AssistDivNotExist}");
      return null;
    }*/
    assitView = Doc.getElementById("assitView");
    /*if(!assitView){
      alert("[Object Assistants.init()] ERROR : ${tr.AssistDivNotExist}");
      return null;
    }*/
    this.img_pos = Doc.getElementById("img_assist_pos");
    this.img_cookie = Doc.getElementById("img_assist_cookie");

    //valeurs par defaut
    this.title      = "";
    this.url        = urlDefault;
    this.status     = ASSIST_CLOSE;
    this.top        = 0;
    this.left       = 0;
    this.height     = 400;
    this.width      = 500;
    this.sizeType   = ASSIST_SIZE_AUTO_MIN;

    if(HTMLobj != null){
      HTMLobject = HTMLobj;
    }
    return assistDiv;
  };
  
  Assistants.prototype.isModal = function() {
    return this.modal;
  };
  
  Assistants.prototype.setModal = function(modal) {
    this.modal = modal;
  };
  
  // mapping HTML object Methods --------------------
  Assistants.prototype.getHTMLobject = function() {
    return HTMLobject;
  };
  Assistants.prototype.setHTMLobject = function(obj) {
    HTMLobject = obj;
  };

  // Title Methods --------------------
  Assistants.prototype.getTitle = function() {
    try {
      return this.title;
    }catch (e) {
      alert("[Object Assistants.getTitle] ERROR : ${tr.TitleNotSet}");
    }
  };
  Assistants.prototype.setTitle = function(title) {
    try {
      this.title = title;
      Doc.getElementById("assist_title").innerHTML = this.title ;
    }catch (e) {
    	//bea - issue m126
      //alert("[Object Assistants.setTitle] ERROR : ${tr.TitleCanNotBeSet}");
    }
  };

  // URL Method --------------------
  Assistants.prototype.getUrl = function() {
    return this.url;
  };
  Assistants.prototype.setUrl = function(url) {
    this.url = url;
  };

  // show, hide, close, refresh Methods --------------------
  Assistants.prototype.show = function() {
    if (this.isModal()) {
      this.window = this.openModal();
    }
    else { 
      var vWind = this.open();
      if(!this.isLock()){ //Le postionnement n'est pas bloquer
        //Positionnement par defaut sous le champ appelant
        if(!Assistant.isCookieSaved()){
          this.moveToObject(HTMLobject);
        }else{
  //        this.moveTo(this.left, this.top);
          Assistant.getCookiesInfos();
        }
      }
      assistDiv.style.display = "block";
      fSwapSelect('assistDiv'); // contournement BUG IE 
      this.status = ASSIST_OPEN;
      return vWind; //renvoie l'objet window
    } 
  };
  
  
  
  

  Assistants.prototype.hide = function() {
    assistDiv.style.display = "none";
    forceVisibleSelect(); // contournement BUG IE 
    this.status = ASSIST_HIDE;
    return null;
  };

  Assistants.prototype.close = function() { //hide + refresh url blank
    if (this.isModal()) {
       var wd = this.window;
       if (wd) {
          wd.close();
       } 
    }
    else {
      this.hide();
      this.open(urlDefault);
      this.status = ASSIST_CLOSE;
      return null;
    }
  };

  Assistants.prototype.refresh = function() {
    var blRet = false;
    vWind = this.open(this.url); //Reload url
    if(vWind){ blRet = true; }
    this.status = ASSIST_OPEN;
    if(Assistant.isCookieSaved()){ //cookies
      Assistant.getCookiesInfos();
    }

    return blRet;
  };

  // Status Method --------------------
  Assistants.prototype.getStatus = function() {
    return this.status;
  };

  // Position and size Methods --------------------
  Assistants.prototype.getX = function() {
    var retVal = assistDiv.style.left;
//    if(retVal == null){ retVal = "0"; }else if(this.left != ""){ retVal = this.left; }
    if(retVal == null)  retVal = 0;
    this.left = retVal;
    return retVal;
  };
  Assistants.prototype.getY = function() {
    var retVal = assistDiv.style.top;
//    if(retVal == null){  retVal = "0";  }else if(this.top != ""){ retVal = this.top; }
    if(retVal == null)  retVal = 0;
    this.top = retVal;
    return retVal;
  };
  
  Assistants.prototype.getHeight = function() {
    var retVal = assistDiv.style.height;
    if(retVal == null){ retVal = 0; }else if(this.height != ""){ retVal = this.height; }
    return retVal;
  };
  Assistants.prototype.getWidth = function() {
    var retVal = assistDiv.style.width;
    if(retVal == null){ retVal = 0; }else if(this.width != ""){ retVal = this.width; }
    return retVal;
  };

  Assistants.prototype.moveToObject = function(obj) {
    if(obj == null){
      obj = HTMLobject;
    }
    this.moveTo(findPosX(obj) - 3, findPosY(obj) + obj.offsetHeight + 3);
  };
  
  Assistants.prototype.moveTo = function(X, Y) {
    assistDiv.style.left     = X;
    assistDiv.style.top      = Y;
    this.left = X;
    this.top  = Y;
  };
    
  Assistants.prototype.resizeTo = function(H, W) {
    var bl = false;
    if(this.sizeType == ASSIST_SIZE_AUTO_MIN){
      if(eval(H) >= this.height){
        assistDiv.style.height = H;
        this.height  = H;
      }else{
        bl = true;
      }
      if(eval(W) >= this.width){
        assistDiv.style.width  = W;
        this.width   = W;
      }else{
        bl = true;
      }
      if(bl) this.resize();
    }else{
      assistDiv.style.height = H;
      this.height  = H;
      assistDiv.style.width  = W;
      this.width   = W;
    }
  };
  
  Assistants.prototype.resize = function() {
    assistDiv.style.height   = this.height;
    assistDiv.style.width    = this.width;
  };
  
  Assistants.prototype.resizeToObject = function(obj) {
    if(obj == null){
      obj = HTMLobject;
    }
    var H = 350;
    var W = obj.offsetWidth - (n?2*2:0);
    this.resizeTo(H, W);
  };

  Assistants.prototype.getSizeType = function(){
    return this.sizeType;
  };
  Assistants.prototype.setSizeType = function(val){
    val = val.toUpperCase();
    if(val != ASSIST_SIZE_AUTO && val != ASSIST_SIZE_AUTO_MIN && val != ASSIST_SIZE_FIXE ){
      alert("[Object Assistants.setSizeType] ERROR : ${tr.BadArgument}");
    }else{
      this.sizeType = val;
    }
  };

  Assistants.prototype.setMinSize = function(H,W){
    if(H == null) H = "";
    if(W == null) W = "";
    if(H != "" && W != ""){
      this.height   = H;
      this.width    = W;
      this.sizeType = ASSIST_SIZE_AUTO_MIN;
    }else{
      alert("[Object Assistants.setMinSize] ERROR : ${tr.MissingArgument}");
    }
  };

  // Lock/Unlock position Methods --------------------
  Assistants.prototype.posLock = function(){
    this.img_pos.src = "images/assist_savePosition_on.gif";
    this.savePosition = true;
  };
  Assistants.prototype.posUnLock = function(){
    this.img_pos.src = "images/assist_savePosition_off.gif";
    this.savePosition = false;
  };
  Assistants.prototype.isLock = function(){
    return this.savePosition;
  };
  
  // moving Method --------------------
  Assistants.prototype.move = function(evt){
    dragStart(evt, 'assistDiv');
  };

  // Cookies Methods --------------------
  Assistants.prototype.getCookiesInfos = function(){
    if(this.saveCookies){
      var x = 0;
      var y = 0;
      var AssistantInfos = '';
      var cookies = Doc.cookie.split(';');
      for (var i = 0; i < cookies.length; i++) {
        var str = cookies[i];
        if (str.indexOf('Assistant=') > -1) {
          var p = str.indexOf('=');
          AssistantInfos = str.substr(p + 1);
          break;
        }
      }
      if (AssistantInfos) {
        var infos = AssistantInfos.split(',');
        for (var i = 0; i < infos.length; i++) {
          var str = infos[i];
          var p = str.indexOf('=');
          if (str.indexOf('Status=') > -1) {
            this.status = str.substr(p + 1);
          }
          if (str.indexOf('Lock=') > -1) {
            this.savePosition = eval(str.substr(p + 1));
            if(this.savePosition)
              this.posLock();
            else
              this.posUnLock();
          }
          if (str.indexOf('X=') > -1) {
            str = str.substr(p + 1);
            str = str.substr(0, str.indexOf("px"));
            x = eval(str);
          }
          if (str.indexOf('Y=') > -1) {
            str = str.substr(p + 1);
            str = str.substr(0, str.indexOf("px"));
            y = eval(str);
          }

          if(this.isLock()){
            this.moveTo(x,y);
          }else{
            this.moveToObject(HTMLobject);
          }
        }
      }
  	}
  };
  Assistants.prototype.setCookiesInfos = function(){
    if(this.saveCookies){
      var strCookie = "Status=" + this.getStatus();
      strCookie    += ",Lock=" + this.isLock();
      strCookie    += ",X=" + this.getX();
      strCookie    += ",Y=" + this.getY();
      Doc.cookie = 'Assistant=' + strCookie;
      this.img_cookie.src = "images/assist_saveCookie_off.gif";
    }
  };
  Assistants.prototype.eraseCookiesInfos = function(){
    Doc.cookie = 'Assistant=' ;
    this.img_cookie.src = "images/assist_saveCookie_on.gif";
  },
  Assistants.prototype.isCookieSaved = function(){
    var retVal = false;
    this.img_cookie.src = "images/assist_saveCookie_on.gif";
    var cookies = Doc.cookie.split(';');
    for (var i = 0; i < cookies.length; i++) {
      var str = cookies[i];
      if (str.indexOf('Assistant=') > -1) {
        var p = str.indexOf('=');
        AssistantInfos = str.substr(p + 1);
        if(AssistantInfos.length > 0){
          retVal = true;
          this.img_cookie.src = "images/assist_saveCookie_off.gif";
        }
        break;
      }
    }
    return retVal;
  };
  
  Assistants.prototype.openModal = function() {
    var url = this.url;
    var title = this.title;
    var width = this.width;
    var height =  this.height;
  
    var left =(screen.width - width)/2;
    var top  = (screen.height - height)/2; 
    var wd;
    
    var zNav = navigator.appName;
    var zVer = navigator.appVersion;
    var isIE11 = zVer.indexOf('Trident/7.0; rv:11') == -1;
    
    if (zNav.indexOf('Netscape') != -1 && zVer.indexOf('Chrome') == -1 && isIE11 == false) {
      var features = 'dialogHeight:' + height + 'px';
      features += ';dialogLeft:' + left + 'px';
      features += ';dialogTop:' + top + 'px';
      features += ';dialogWidth:' + width + 'px';
      features += ';status:no';
      features += ';resizable:yes';  
      features += ';help:no'; 
      window.showModalDialog(url, window, features);
    } else {
      var features = 'left=' +left+ ',top='+ top;
      features+= ',width=' + width + ',height=' + height;
      features+= ',toolbar=no,menubar=no,status=no,resizable=yes,modal=yes';
      window.onclick = checkFocus;
      wd =  window.open(url, title, features);
    }
    return wd;
  };



  
  Assistants.prototype.open = function(){
    var vWind = null;
    if(this.url != ""){
      assitView.src = this.url;
    }
    return vWind;
  };
  
  
  //------------------------------------------------
}


function checkFocus() {
	  if (Assistant) {
	    var modalWin = Assistant.window;
        if (modalWin!=null && !modalWin.closed) {
            window.status=self;
            //self.blur();
            modalWin.focus();
        }
      }
}

function doAfterDragStop(){
  fSwapSelect('assistDiv'); // contournement BUG IE 
}

// constantes 
var ASSIST_OPEN  = "open";
var ASSIST_CLOSE = "close";
var ASSIST_HIDE  = "hide";

var ASSIST_SIZE_AUTO     = "auto";
var ASSIST_SIZE_AUTO_MIN = "min";
var ASSIST_SIZE_FIXE     = "fixe";

/* -------------------------------------------------- */


