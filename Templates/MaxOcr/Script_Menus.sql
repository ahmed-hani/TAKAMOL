/*------ Parent menu ------*/
DELETE FROM CSMENU WHERE Name='WebServices';
INSERT INTO CSMENU (Name,Caption,Title,Rank,ParentMenu,Action,Target) VALUES('WebServices','MenuWebServicesCaption','MenuWebServicesTitle',500,'top','','');
/*------ OCR menu ------*/
DELETE FROM CSMENU WHERE Name='OCR';
INSERT INTO CSMENU (Name,Caption,Title,Rank,ParentMenu,Action,Target) VALUES('OCR','MenuOCRCaption','MenuOCRTitle',20,'WebServices','url:OCR?Action=GetIdsList&Template=MaxOcr/GetIdsList','main');
