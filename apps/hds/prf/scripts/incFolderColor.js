function getFolderColor(sProfileId) {
  var sColor = "";
  if (sProfileId == '-1') {
    sColor = "";
  }
  <list HDSDOM.Colors.Color as color>
    else if (sProfileId == '${color.PrfSrvId._text}') {
      sColor = "${color.ColorName._text}";
    }
  </list>
  return sColor;
}
