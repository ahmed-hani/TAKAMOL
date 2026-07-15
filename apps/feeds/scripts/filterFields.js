function init() {
  if ($F("criteria") != "") {
    $("IT_TRANS_ID").value = IT_TRANS_ID;
    $("IT_SUBJECT").value = IT_SUBJECT;
    $("IT_TITLE").value = IT_TITLE;
    $("IT_CONTENT").value = IT_CONTENT;
    $("IT_CREATED").value = IT_CREATED;
    $("IT_CREATED2").value = IT_CREATED2;
    $("IT_PRIORITY").value = IT_PRIORITY;
    $("NameLabel").value = NameLabel;
    $("radio-advanced").checked = true;
  } else {
    $("radio-simple").checked = true;
  }
  toggleSearchType();
  var temp = new Ajax.ESAutocompleter('IT_CHANNEL_lbl','channel_ac','Feeds?FeedsService=ServiceChannels&action=channelAC', {paramName: 'channel', minChars: 0, updateElement: updateChannelField});
}

function updateFilter() {
  var crit = '';
  if (Element.visible('advanced')) {
    crit += 'IT_TRANS_ID = "' + $F('IT_TRANS_ID') + '";\n';
    crit += 'IT_SUBJECT = "' + $F('IT_SUBJECT') + '";\n';
    crit += 'IT_TITLE = "' + $F('IT_TITLE') + '";\n';
    crit += 'IT_CONTENT = "' + $F('IT_CONTENT') + '";\n';
    crit += 'IT_CREATED = "' + $F('IT_CREATED') + '";\n';
    crit += 'IT_CREATED2 = "' + $F('IT_CREATED2') + '";\n';
    crit += 'IT_PRIORITY = "' + $F('IT_PRIORITY') + '";\n';
    crit += 'NameLabel = "' + $F('NameLabel') + '";\n';
  }
  $("criteria").innerHTML = crit;  
  if ($("isPrivate").checked) {
    $("isPrivate").value = "1";
  } else {
    $("isPrivate").value = "0";
  }
  document.forms["send"].submit();
  window.parent.doUpdateAction = true;
  window.setTimeout(function() {window.parent.Windows.close("filterFields");}, 500);
}

function toggleSearchType() {
  if ($("radio-simple").checked) {
    Element.show("simple");
    Element.hide("advanced");
  } else {
    Element.show("advanced");
    Element.hide("simple");
  }
}

function updateChannelField(li) {
  $("IT_CHANNEL_lbl").value = li.innerHTML;
  $("IT_CHANNEL").value = li.getAttribute("code");
}