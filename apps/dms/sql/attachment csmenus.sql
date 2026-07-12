-- add dms attachment tree context parent
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'DMS_WORKSPACE_ATTACHMENT', 'DMS_WORKSPACE_ATTACHMENT', 'DMS_WORKSPACE_ATTACHMENT', null, null, 'DMS_APP', null, 'DMS_APP', 'DMS', null, null, 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT'));

-- add download option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-Download', 'Download', 'Download', 'Refresh.svg', 1, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'Download(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-Download'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-Download'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-Download'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-Download'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-Download'));

-- add openFullMode option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-OpenFullMode', 'openFullMode', 'openFullMode', 'Refresh.svg', 2, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'openFullMode(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OpenFullMode'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OpenFullMode'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OpenFullMode'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OpenFullMode'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OpenFullMode'));

-- add downloadOriginal option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-DownloadOriginal', 'downloadOriginal', 'downloadOriginal', 'Refresh.svg', 3, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'downloadOriginal(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DownloadOriginal'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DownloadOriginal'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DownloadOriginal'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DownloadOriginal'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DownloadOriginal'));

-- add UploadNewVersion option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-UploadNewVersion', 'UploadNewVersion', 'UploadNewVersion', 'Refresh.svg', 4, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'UploadNewVersion(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UploadNewVersion'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UploadNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UploadNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UploadNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UploadNewVersion'));

-- add OCR option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-OCR', 'OCR', 'OCR', 'Refresh.svg', 4, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'OCR(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OCR'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OCR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OCR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OCR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-OCR'));

-- add FileVersionHistory option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-FileVersionHistory', 'FileVersionHistory', 'FileVersionHistory', 'Refresh.svg', 5, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'FileVersionHistory(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-FileVersionHistory'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-FileVersionHistory'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-FileVersionHistory'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-FileVersionHistory'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-FileVersionHistory'));

-- add RenameLink option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-RenameLink', 'RenameLink', 'RenameLink', 'Refresh.svg', 6, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'RenameLink(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-RenameLink'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-RenameLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-RenameLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-RenameLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-RenameLink'));

-- add UpdateAttachName option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-UpdateAttachName', 'AttachmentType', 'AttachmentType', 'Refresh.svg', 7, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'UpdateAttachName(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UpdateAttachName'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UpdateAttachName'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UpdateAttachName'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UpdateAttachName'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-UpdateAttachName'));

-- add DeleteLink option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-DeleteLink', 'DeleteLink', 'DeleteLink', 'Refresh.svg', 8, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'DeleteLink(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DeleteLink'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DeleteLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DeleteLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DeleteLink'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-DeleteLink'));

-- add EditInViewer option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-EditInViewer', 'EditInViewer', 'EditInViewer', 'Refresh.svg', 9, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'EditInViewer(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-EditInViewer'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-EditInViewer'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-EditInViewer'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-EditInViewer'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-EditInViewer'));

-- add ScanNewVersion option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-ScanNewVersion', 'ScanNewVersion', 'ScanNewVersion', 'Refresh.svg', 9, null, null, 'DMS_WORKSPACE_ATTACHMENT', 'DMS', 'ScanNewVersion(#{ListContextMenu}.node);', 'ContextMenu', 'DMS_WORKSPACE_ATTACHMENT');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-ScanNewVersion'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-ScanNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-ScanNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-ScanNewVersion'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-ScanNewVersion'));

-- 03-05-2020
-- add dms workspace attachment toolbar parent
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR', 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR', 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR', null, null, 'DMS_APP', null, 'DMS_APP', 'DMS', null, null, 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR'));

-- add dms workspace properties toolbar parent
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'DMS_WORKSPACE_PROPERTIES_TOOLBAR', 'DMS_WORKSPACE_PROPERTIES_TOOLBAR', 'DMS_WORKSPACE_PROPERTIES_TOOLBAR', null, null, 'DMS_APP', null, 'DMS_APP', 'DMS', null, null, 'DMS_WORKSPACE_PROPERTIES_TOOLBAR');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR'));

-- add UploadMultiple option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-A-T-UploadMultiple', 'UploadMultiOnRecord', 'UploadMultiOnRecord', 'Refresh.svg', 1, null, null, 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR', 'DMS', 'UploadMultiOnRecordMenu();', 'WorkspaceAttachmentToolbar', 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple'));

-- add ScanMultiple option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-A-T-ScanMultiple', 'ScanMultiOnRecordMenu', 'ScanMultiOnRecordMenu', 'Refresh.svg', 2, null, null, 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR', 'DMS', 'UploadMultiOnRecordMenu();', 'WorkspaceAttachmentToolbar', 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-ScanMultiple'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-ScanMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-ScanMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-ScanMultiple'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-A-T-ScanMultiple'));

-- add EditPropertiesWorkspace option
insert into es52blank.csmenu (DKEY, NAME, CAPTION, TITLE, ICON, RANK, PARENTMENU, ACTION, TARGET, APPLIC, JSBLOC, EXMODE, SECTION)
values ((select max(dkey)+1 from es52blank.csmenu), 'ES-DMS-W-P-T-EditPropertiesWorkspace', 'Edit', 'Edit', 'EditProperties.svg', 1, null, null, 'DMS_WORKSPACE_PROPERTIES_TOOLBAR', 'DMS', 'window.parent.EditPropertiesWorkspace();', 'WorkspacePropertiesToolbar', 'DMS_WORKSPACE_PROPERTIES_TOOLBAR');
insert into es52blank.csappmenus (DKEY, APPKEY, MENUKEY, PERM) 
values ((select max(dkey)+1 from es52blank.csappmenus), 765, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-P-T-EditPropertiesWorkspace'), 'yes');
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 1, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-P-T-EditPropertiesWorkspace'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 2, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-P-T-EditPropertiesWorkspace'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 3, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-P-T-EditPropertiesWorkspace'));
insert into dmsblank.PERMISSION_MENUS (DKEY, PERMISSION_LEVEL, MENU) 
values ((select max(dkey)+1 from dmsblank.PERMISSION_MENUS), 4, (select dkey from es52blank.csmenu where name = 'ES-DMS-W-P-T-EditPropertiesWorkspace'));

update ES52BLANK.csmenu set JSBLOC = 'ScanMultiOnRecordMenu();', caption = 'ScanMultiOnRecord', title = 'ScanMultiOnRecord'
, icon = 'ScanFile.svg' where name = 'ES-DMS-W-A-T-ScanMultiple';
update ES52BLANK.csmenu set icon = 'UploadSingle.svg' where name = 'ES-DMS-W-A-T-UploadMultiple';