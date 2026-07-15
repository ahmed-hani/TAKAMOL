package es.gwt.server.ais.annot;

import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.gwt.server.ais.annot.store.DBStoreAnnot;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;


/**
 *  <br/>$Revision: 1.1 $
 *  <br/>$Date: 2017/06/21 08:12:11 $
 */
public class APIAnnot {


    DBStoreAnnot _Store;


    public APIAnnot() {
        this( clsStaticData.dPortalDBName );
    }

    public APIAnnot( String dbname ) {
        _Store = DBStoreAnnot.getInstance( dbname );
    }

    //----------------------------------------------------------
    // 
    
    
    //----------------------------------------------------------
    // 
    
    
    //----------------------------------------------------------
    // DB Store access
    public Document insert( Document document, Annotation annot ) throws Exception {
        annot.setUsercode(CurrentESSession.getUserCode());
        _Store.insert( document, annot );
        
       
        List<Annotation> annots = list(document);
        List<Annotation> annotsFiltered = new ArrayList<>();
        if (annots != null) {
            for (Annotation ann : annots) {
                if (ann.getType() != Type.PAGE_TRANSFORM) {
                    //alls annot EXCEPT PAGE_TRANSFORM are send to client
                    annotsFiltered.add(ann);
                }
            }
        }
        
        document.addAllAnnotations(annotsFiltered, "admin");
        return document;
    }
    
    public Annotation update( Document document, Annotation annot ) throws Exception {
        _Store.update( document, annot );
        return annot;
    }
    
    public Annotation getAnnot( String id ) {
        Annotation result = null;
        
        try {
            result = _Store.queryAnnotId( id );
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }
    
    public Annotation getPageTransform( Document document, int pageindex ) {
        Annotation result = null;
        
        try {
            result = _Store.queryPageTransform( document, pageindex );
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }


    public List<Annotation> list( Document document ) {
        List<Annotation> result = null;
        
        try {
            result = _Store.queryDocAnnots( document );
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }
    
    public List<Annotation> list( Document document, int pageindex ) {
        List<Annotation> result = null;
        
        try {
            result = _Store.queryPageAnnots( document, pageindex );
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }

    public boolean delete( Annotation annot ) {
        boolean result = false;

        try {
            if (_Store.deleteAnnot( annot ) > 0) {
                result = true;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }

    public boolean deleteDocAnnots( Document document ) {
        boolean result = false;

        try {
            if (_Store.deleteDocAnnots( document ) > 0) {
                result = true;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        return result;
    }
    
    static public void test() {
        /*
        Document document = new Document( "/params.xml" );
        
        APIAnnot aa = new APIAnnot( clsStaticData.dPortalDBName );
        aa.save( document, new Annotation( 0, "Alain RUSSIER", Type.BUBBLE, "Mon infobulle", 1000, 0, 50, 20 ) );
        aa.save( document, new Annotation( 0, "Stéphane SERRE", Type.UNDERLINE, "Mon surlignage", 1000, 1000, 50, 20 ) );
        aa.save( document, new Annotation( 0, "Elie Francis", Type.SIMPLE, "Mon annotation", 1000, 2000, 50, 20 ) );
        aa.save( document, new Annotation( 0, "David Charentus", Type.BOOKMARK, "Marque-Page", 1000, 3000, 50, 20 ) );
        aa.save( document, new Annotation( 0, "Annie THIEULENT", Type.SIMPLE, "Mon annotation", 1000, 4000, 50, 20 ) );
        aa.save( document, new Annotation( 0, "Antoine HRAOUI", Type.UNDERLINE, "Mon surlignage", 1000, 5000, 50, 20 ) );

        aa.save( document, new Annotation( 2, "Alain RUSSIER", Type.BUBBLE, "Mon infobulle", 2000, 0, 50, 20 ) );
        aa.save( document, new Annotation( 2, "Stéphane SERRE", Type.UNDERLINE, "Mon surlignage", 2000, 1000, 50, 20 ) );

        aa.save( document, new Annotation( 3, "Alain RUSSIER", Type.BUBBLE, "Mon infobulle", 4000, 0, 50, 20 ) );
        aa.save( document, new Annotation( 3, "Stéphane SERRE", Type.UNDERLINE, "Mon surlignage", 4000, 1000, 50, 20 ) );
        
        List<Annotation> annots = aa.listDocAnnots( document );
        Annotation a = annots.get( 3 );
        a.setClientX( 5 );
        a.addFontStyle( FontStyle.BOLD );
        a.addFontStyle( FontStyle.ITALIC );
        a.addFontStyle( FontStyle.UNDERLINE );
        aa.save( document, a );

        a = aa.getAnnot( a.getId() );
        
        aa.save( document, new Annotation( 0, "jmf", Type.BOOKMARK, "Marque-Page", 1000, 3000, 50, 20 ) );
        
        int i=0;
        for (Annotation b : annots) {
            aa.delete( b );
            if (i++ == 3)
                break;
        }
        
        aa.deleteDocAnnots( document );
        */
    }
}
