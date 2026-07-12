/*------ Parent menu ------*/
DELETE FROM CSMENU WHERE Name='WebServices';
INSERT INTO CSMENU (Name,Caption,Title,Rank,ParentMenu,Action,Target) VALUES('WebServices','MenuWebServicesCaption','MenuWebServicesTitle',500,'top','','');
/*------ OCR menu ------*/
DELETE FROM CSMENU WHERE Name='Conv';
INSERT INTO CSMENU (Name,Caption,Title,Rank,ParentMenu,Action,Target) VALUES('Conv','MenuConvCaption','MenuConvTitle',20,'WebServices','url:Conv?Action=GetIdsList&Template=MaxConv/GetIdsList','main');
