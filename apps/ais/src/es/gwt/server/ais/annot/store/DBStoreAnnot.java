package es.gwt.server.ais.annot.store;

import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import es.cls.core.clsStaticData;
import es.cls.core.db.Connections;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;


/**
 *  Storage for documents annotations
 *
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:12:17 $
 */
public class DBStoreAnnot {
        
    //------ Static variables

    static ConcurrentHashMap<String, DBStoreAnnot> s_InstancesMap = new ConcurrentHashMap<>();


    //------ Factory


//    static public DBStoreAnnot getInstance() {
//        return getInstance( clsStaticData.dPortalDBName );
//    }
    
    static public DBStoreAnnot getInstance( String dbname ) {
        DBStoreAnnot instance;
        
        instance = s_InstancesMap.get( dbname );
        if (instance == null) {

            synchronized (DBStoreAnnot.class) {

                instance = s_InstancesMap.get( dbname );
                if (instance == null) {
                    
                    instance = new DBStoreAnnot( dbname );
                    s_InstancesMap.put( dbname, instance );
                }
            }
        }
        
        return instance;
    }

    
    //========================== Instance
    
    TableAnnotDoc _TableAnnotDoc;
    
    
    
    public DBStoreAnnot() {
        
        this( clsStaticData.dPortalDBName );
    }
    
    public DBStoreAnnot( String dbname ) {

        try {
            _TableAnnotDoc = new TableAnnotDoc( dbname );
            if (! _TableAnnotDoc.exists()) {
                
                _TableAnnotDoc.create();
                _TableAnnotDoc.createAllIndices();
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
    }

    
    //**************************************************************
    //
    //      Public API methods
    //
    //**************************************************************
    
    //------ READ
    
    /**
     * @param id
     * @return
     * @throws Exception
     */
    public Annotation queryAnnotId( String id ) throws Exception {
        Annotation result = null;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.query( conn, id );
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }
    
    /**
     * @param document
     * @return
     * @throws Exception
     */
    public Vector<Annotation> queryDocAnnots( Document document ) throws Exception {
        return queryDocAnnotsWithType(document, null);
    }
    
    public Vector<Annotation> queryDocAnnotsWithType(Document document, Type annotType) throws Exception {
        Vector<Annotation> result = null;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.query( conn, document.getUri(), -1, annotType );
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }
    
    /**
     * @param document
     * @param pageindex
     * @return
     * @throws Exception
     */
    public Vector<Annotation> queryPageAnnots( Document document, int pageindex ) throws Exception {
        Vector<Annotation> result = null;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.query( conn, document.getUri(), pageindex, null );
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }
    
    
    /**
     * @param document
     * @param pageindex
     * @return
     * @throws Exception
     */
    public Annotation queryPageTransform( Document document, int pageindex ) throws Exception {
        Annotation result = null;
        
        Connections conn = new Connections();
        try {
            Vector<Annotation> ret = _TableAnnotDoc.query( conn, document.getUri(), pageindex, Type.PAGE_TRANSFORM );
            if ((ret != null) && (ret.size() > 0)) {
                result = ret.firstElement();
            }
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }

    
    
    
    
    
    
    
    
    
    //------ WRITE

    /**
     * @param document
     * @param annot
     * @return
     * @throws Exception
     */
    public int update( Document document, Annotation annot ) throws Exception {
        int result = -1;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.update( conn, document.getUri(), annot );
            // Annotation.ModifyDate was set by update()
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }

    /**
     * @param document
     * @param annot
     * @return
     * @throws Exception
     */
    public int insert( Document document, Annotation annot ) throws Exception {
        int result = -1;
        
        Connections conn = new Connections();
        try {
            // Execute delete+insert in same transaction
            if (annot.getType().equals( Type.BOOKMARK ) || annot.getType().equals( Type.RULER ) ) {
                _TableAnnotDoc.delete( conn, document.getUri(), annot.getUsercode(), Type.BOOKMARK );
                _TableAnnotDoc.delete( conn, document.getUri(), annot.getUsercode(), Type.RULER );
            }
            result = _TableAnnotDoc.insert( conn, document.getUri(), annot );
            // Annotation.Id was set by insert()
            // Annotation.CreateDate was set by insert()
            // Annotation.ModifyDate was set by insert()
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }

    //------ DELETE

    /**
     * @param annot
     * @return
     * @throws Exception
     */
    public int deleteAnnot( Annotation annot ) throws Exception {
        int result = -1;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.delete( conn, annot );
            // Annotation.Id was set by delete()
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }

    /**
     * @param document
     * @return
     * @throws Exception
     */
    public int deleteDocAnnots( Document document ) throws Exception {
        int result = -1;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.delete( conn, document.getUri(), -1 );
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }

    /**
     * @param document
     * @param pageindex
     * @return
     * @throws Exception
     */
    public int deletePageAnnots( Document document, int pageindex ) throws Exception {
        int result = -1;
        
        Connections conn = new Connections();
        try {
            result = _TableAnnotDoc.delete( conn, document.getUri(), pageindex );
            conn.commit();
        }
        catch (Exception e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.close();
        }

        return result;
    }
}
