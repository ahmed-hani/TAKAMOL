-- remove tree permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-AddBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-AddFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Copy') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Cut') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteCabinet') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteFolder') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DownloadZip') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-EditCabinet') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-EditProperties') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-ManageContentTypesCabinet') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-NamingConvention') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-NewFolder') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-NewRecord') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Others') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Paste') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Permission') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Publish') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-RenameCabinet') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-RenameFolder') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-ScanFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-ScanFileBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-ScanWithSeperatorBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-SelectPattern') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-SendByEmail') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-UploadMultipleBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-UploadMultipleFiles') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-UploadSingleFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-G-Seprator') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-G-Seprator2') and permission_level = 4;
-- remove workspace properties permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_PROPERTIES_TOOLBAR' and NAME like 'ES-DMS-W-P-T-EditPropertiesWorkspace') and permission_level = 4;
-- remove workspace attachment toolbar permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR' and NAME like 'ES-DMS-W-A-T-ScanMultiple') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT_TOOLBAR' and NAME like 'ES-DMS-W-A-T-UploadMultiple') and permission_level = 4;
-- remove workspace attachment context permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-DeleteLink') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-Download') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-DownloadOriginal') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-EditInViewer') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-FileVersionHistory') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-OCR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-RenameLink') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-ScanNewVersion') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-UpdateAttachName') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_WORKSPACE_ATTACHMENT' and NAME like 'ES-DMS-W-UploadNewVersion') and permission_level = 4;
-- remove grid permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-AddBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-AddFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-AddFileRecord') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-AddRoutes') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-AddRoutes_Content') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-G-CheckIn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-G-Checkout') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-G-DiscardCheckout') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Copy') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-CopyR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Cut') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-CutR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Delete') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-DeleteR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-DocumentActions') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ExportExcel') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ExportPdf') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-ExportToExcel') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-GridPrint') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Link') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-MultipleCheckIn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-MultipleEdit') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-MultipleEditR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-MultipleFiles') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-MultipleUploadOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-NewDocument') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-NewRecord') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-Paste') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'section' and NAME like 'ES-DMS-G-PasteR') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Permission') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-Refresh') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ScanFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ScanFileBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ScanFileOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-ScanWithSeperatorBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-SendByEmail') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-SendByEmail_Content') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-SingleFile') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-UploadMultipleBatch') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-VersionHistory') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-G-exportXML') and permission_level = 4;
-- remove context permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-AddRoutes') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-AddToLink') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-CheckIn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-CheckManage') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Checkout') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Copy') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-CopySingle') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Cut') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-CutOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Delete') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-DeleteSingle') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-DiscardCheckout') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Download') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-DownloadAction') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-DownloadDocumentsZip') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-EditProperties') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-EditPropertiesRecord') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_GRID' and NAME like 'ES-DMS-C-MultipleUploadOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Permissions') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-ScanOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-SendByMail') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-UploadOn') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Paste') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Link') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-GoToLocation') and permission_level = 4;

-- remove tree permission for write mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteCabinet') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteFolder') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-EditCabinet') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-EditProperties') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-ManageContentTypesCabinet') and permission_level = 4;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Others') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Permission') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-Publish') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-G-Seprator') and permission_level = 3;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-G-Seprator2') and permission_level = 3;
-- remove context permission for read mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_CONTEXT' and NAME like 'ES-DMS-C-Permissions') and permission_level = 3;

-- remove tree permission for full control mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteCabinet') and permission_level = 2;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteFolder') and permission_level = 2;

-- remove tree permission for default control mode
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteCabinet') and permission_level = 1;
delete from dmsblank.PERMISSION_MENUS where menu = (select dkey from es52blank.csmenu where section = 'DMS_TREE' and NAME like 'ES-DMS-T-DeleteFolder') and permission_level = 1;



--samir menu rights after adding the permissions
select * from DMSHDS_PERMLVL; --1 22 21  / 2 24 23 / 4 28 27 / 3 26 25

select PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 1;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 21 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 1;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 22 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 1;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 23 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 2;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 24 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 2;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 25 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 3;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 26 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 3;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 27 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 4;

insert into PERMISSION_MENUS(PERMISSION_LEVEL, MENU )
select 28 PERMISSION_LEVEL, MENU from PERMISSION_MENUS where PERMISSION_LEVEL = 4;