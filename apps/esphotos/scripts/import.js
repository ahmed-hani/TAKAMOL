function refuse() {
  var win = window.parent['ep_main'];
  var keys = getSelKeys();
  var url = '../../flows/changeToRefused.dfl?ImageId=' + keys + '&redirect=' + win.location.pathname
          + '?MaxRows=' + win.vMaxRows + ';Page=' + win.vPage + ';Where=' + win.vWhere;
  window.open(url, 'ep_main');
}