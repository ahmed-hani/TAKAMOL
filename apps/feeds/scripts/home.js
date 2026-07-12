  var intUpdater;
  function init() {
    var divs = $('channels').childNodes;
    var channels = '';
    for (var i = 0; i < divs.length; i++) {
      var elt = divs[i];
      if (i > 0) channels += ',';
      var id = elt.getAttribute('channelId');
      if (id != null && id != undefined) {
        channels += id;
      }
    }
    if (channels != '') {
      new Ajax.PeriodicalUpdater("newItems", "newItems.vm", {method: "get", parameters: "class=im&cond=where channelId in(" + channels + ")", frequency: 60});
      intUpdater = new Ajax.PeriodicalUpdater("intItems", "itemsByInt.vm", {method: "get", parameters: "class=im&cond=where channelId in(" + channels + ")", frequency: 60});
    }
  }
  
  function showHide(elt, cn) {
    var status = elt.getAttribute('csStatus');
    var target = elt.id.substr(4);
    if (status == null || status == undefined || status == 'minus') {
	  $(target).style.display = 'none';
	  elt.setAttribute('csStatus', 'plus');      
	  elt.src = cn + '/images/other/plus.gif';
    } else {
	  $(target).style.display = '';
	  elt.setAttribute('csStatus', 'minus');      
	  elt.src = cn + '/images/other/minus.gif';
    }
  }
  
  function addInterest(elt) {
    var url = 'addInterest.jsp?Item=' + elt.getAttribute('itemKey');
	new Ajax.Updater("info", "addInterest.jsp", {method: "get", parameters: "Item=" + elt.getAttribute('itemKey'), onComplete: showInfo});    
  }
  
  var posX = 0;
  var posY = 0;

  function showInfo() {
    //new Effect.Move('info', {x: posX + 10, y: posY + 10, mode: 'absolute', duration: 0.0});
    $('info').style.left = (posX + 10) + 'px';
    $('info').style.top  = (posY + 10) + 'px';
    Effect.toggle('info','appear');
    // new Effect.Scale('info', {scaleFrom: 1.0, scaleTo: 100.0,  scaleFromCenter: true});
    // new Effect.Opacity('info', {duration: 0.1, transition: Effect.Transitions.linear, from: 0.0, to: 1.0 });
    window.setTimeout("hideInfo()", 2000);
  }
  
  function hideInfo() {
    // new Effect.Opacity('info', {duration: 1.5, transition: Effect.Transitions.linear, from: 1.0, to: 0.0 });
    Effect.toggle('info','appear');
    //new Effect.Scale('info', {scaleFrom: 100.0, scaleTo: 0.1,  scaleFromCenter: true});
    //new Effect.Move('info', {x: -200, y: -60, mode: 'absolute', duration: 1.0});
    intUpdater.onTimerEvent();
  }
  
  function markAsRead(elt) {
    elt.className = "read1";
	new Ajax.Updater("info", "markAsRead.jsp", {method: "get", parameters: "Item=" + elt.getAttribute('itemKey'), onComplete: showInfo});    
  }
  
  function doClick(event) {
    var elt = Event.element(event);
    if (elt.className == 'star') { 
      posX = Event.pointerX(event);
      posY = Event.pointerY(event);
      addInterest(elt);
    } else if (elt.tagName == 'A') {
      var itemKey = elt.getAttribute('itemKey');
      if (itemKey != null && itemKey != undefined) {
        markAsRead(elt);
      }
    }
  }
  
  function getUserInfo() {
    new Ajax.Request("getUserInfo.jsp", {method: 'get', onComplete: initChannels});
  }
  
  function initChannels(ajax) {
    var doc = XmlDocument.create();
    doc.loadXML(ajax.responseText);
    
    var cols = doc.childNodes;
    for (var i = 0; i < cols.length; i++) {
      var elt = document.createElement('DIV');
      elt.className = 'column';
      $('channels').appendChild(elt);
      var col = cols[i];
      var channels = col.childNodes;
      for (var j = 0; j < channels.length; j++) {
        var channel = channels[j];
        var channelId = channel.getAttribute('channelId');
        var ch = document.createElement('SPAN');
        ch.className = 'channel';
        ch.setAttribute('channelId', channelId);
        var str = $('channelTemplate').innerHTML;
        str = str.replace(/\$channel.id/g, channelId);
        str = str.replace(/\$channel.url/g, channel.getAttribute('channelUrl'));
        str = str.replace(/\$channel.title/g, channel.getAttribute('channelUrl'));
      }
    }
  }
