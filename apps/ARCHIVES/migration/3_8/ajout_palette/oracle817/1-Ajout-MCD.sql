ALTER TABLE DOCUMENT add (
        PA_KEY NUMBER,
        DC_PA_ORDER_FLAG     VARCHAR2(50)
)
/


ALTER TABLE DOCUMENT_ELIM add (
        PA_KEY NUMBER,
        DC_PA_ORDER_FLAG     VARCHAR2(50)
)
/


ALTER TABLE BOITE add (
        PA_KEY NUMBER,
        BT_PA_ORDER_FLAG     VARCHAR2(50)
)
/


ALTER TABLE BOITE_ELIM add (
        PA_KEY NUMBER,
        BT_PA_ORDER_FLAG     VARCHAR2(50)
)
/


ALTER TABLE PRET_ELEM add
        PEL_ELEM_DB VARCHAR2(50),
        PEL_ELEM_TABLE VARCHAR2(50),
        PEL_ELEM_KEY NUMBER,
        PEL_FLAG VARCHAR2(50)
/


ALTER TABLE PRET_ELEM_LOG add (
        PLOG_ELEM_DB VARCHAR2(50),
        PLOG_ELEM_TABLE VARCHAR2(50),
        PLOG_ELEM_KEY NUMBER
)
/


ALTER TABLE PRT_ETAPE_TRANS add (
        PTR_KEY NUMBER
)
/
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents


ALTER TABLE TYPOLOGIE add (
        TY_ELIM_JOUR    NUMBER,
        TY_EXTE_JOUR    NUMBER,
        TY_COMMU_JOUR   NUMBER
)
/



ALTER TABLE VERSEMENT      add (
        VE_NB_PALETTES NUMBER
)
/


ALTER TABLE VERSEMENT_ELIM add (
        VE_NB_PALETTES NUMBER
)
/



create table PALETTE  (
   PA_KEY               NUMBER                           not null,
   VE_KEY               NUMBER,
   CE_KEY               NUMBER,
   XT_KEY               NUMBER,
   SER_KEY              NUMBER,
   SER_SER_KEY          NUMBER,
   PA_CODE              VARCHAR2(50),
   PA_LOCAT             VARCHAR2(50),
   PA_SITE              NUMBER,
   PA_SIZE              VARCHAR2(50),
   PA_CONTTYPE          NUMBER,
   PA_SECURITY          NUMBER,
   PA_CREDATE           VARCHAR2(14),
   PA_VALDATE           VARCHAR2(14),
   PA_MODDATE           VARCHAR2(14),
   PA_CREUSER           VARCHAR2(50),
   PA_VALUSER           VARCHAR2(50),
   PA_MODUSER           VARCHAR2(50),
   PA_NATURE            VARCHAR2(50),
   PA_STATUS            NUMBER,
   PA_DATEDEBUT         VARCHAR2(8),
   PA_DATEFIN           VARCHAR2(8),
   PA_ELIM_ETAT         NUMBER,
   PA_ELIM_DATE         VARCHAR2(14),
   PA_PRET_ETAT         NUMBER,
   PA_PRET_DATE         VARCHAR2(14),
   PA_EXTERNE_CODE      VARCHAR2(50),
   PA_EXTERNE_ETAT      NUMBER,
   PA_EXTERNE_DATE      VARCHAR2(8),
   PA_COMMU_DATE        VARCHAR2(8),
   PA_NB_DOCS           NUMBER,
   PA_NB_BOITES         NUMBER,
   PA_LIBELLE           VARCHAR2(500),
   PA_NOTE              VARCHAR2(2000),
   PA_ELIM_DATE_DESI    VARCHAR2(8),
   PA_SER_ORIG          NUMBER,
   constraint PK_PALETTE primary key (PA_KEY)
)
/




create table PALETTE_ELIM  (
   PA_KEY               NUMBER                           not null,
   VE_KEY               NUMBER,
   CE_KEY               NUMBER,
   XT_KEY               NUMBER,
   SER_KEY              NUMBER,
   SER_SER_KEY          NUMBER,
   PA_CODE              VARCHAR2(50),
   PA_LOCAT             VARCHAR2(50),
   PA_SITE              NUMBER,
   PA_SIZE              VARCHAR2(50),
   PA_CONTTYPE          NUMBER,
   PA_SECURITY          NUMBER,
   PA_CREDATE           VARCHAR2(14),
   PA_VALDATE           VARCHAR2(14),
   PA_MODDATE           VARCHAR2(14),
   PA_CREUSER           VARCHAR2(50),
   PA_VALUSER           VARCHAR2(50),
   PA_MODUSER           VARCHAR2(50),
   PA_NATURE            VARCHAR2(50),
   PA_STATUS            NUMBER,
   PA_DATEDEBUT         VARCHAR2(8),
   PA_DATEFIN           VARCHAR2(8),
   PA_ELIM_ETAT         NUMBER,
   PA_ELIM_DATE         VARCHAR2(14),
   PA_PRET_ETAT         NUMBER,
   PA_PRET_DATE         VARCHAR2(14),
   PA_EXTERNE_CODE      VARCHAR2(50),
   PA_EXTERNE_ETAT      NUMBER,
   PA_EXTERNE_DATE      VARCHAR2(8),
   PA_COMMU_DATE        VARCHAR2(8),
   PA_NB_DOCS           NUMBER,
   PA_NB_BOITES         NUMBER,
   PA_LIBELLE           VARCHAR2(500),
   PA_NOTE              VARCHAR2(2000),
   PA_ELIM_DATE_DESI    VARCHAR2(8),
   PA_SER_ORIG          NUMBER
)
/


