-- remplacer "?DATABASE ARCHIVE?" par le DBName de la base ou est installée EsArchives
-- exemple : es_archivesdata

update PRET_ELEM set PEL_ELEM_DB = '?DATABASE ARCHIVE?', 
                     PEL_ELEM_TABLE = 'BOITE',
                     PEL_ELEM_KEY = BT_KEY
where BT_KEY > 0;

update PRET_ELEM set PEL_ELEM_DB = '?DATABASE ARCHIVE?', 
                     PEL_ELEM_TABLE = 'DOCUMENT',
                     PEL_ELEM_KEY = BT_KEY
where DC_KEY > 0;


update PRET_ELEM_LOG set PLOG_ELEM_DB = '?DATABASE ARCHIVE?', 
                     PLOG_ELEM_TABLE = 'BOITE',
                     PLOG_ELEM_KEY = BT_KEY
where BT_KEY > 0;

update PRET_ELEM_LOG set PLOG_ELEM_DB = '?DATABASE ARCHIVE?', 
                     PLOG_ELEM_TABLE = 'DOCUMENT',
                     PLOG_ELEM_KEY = BT_KEY
where DC_KEY > 0;



