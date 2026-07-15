function OpenExtWindow(windowId, title, url, width, height, isMaximized, isMaximisable, isClosable, isDragable) {
	var calendarType = 'gregorian';
	var calendarLanguage = 'en';
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, title, false, false);
}