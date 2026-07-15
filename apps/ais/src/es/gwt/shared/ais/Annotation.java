package es.gwt.shared.ais;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;


/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:08:03 $
 */
public class Annotation implements Serializable {

    static public final String NO_ID = "-1";
        
    
    //--- Nameds of properties
    
    static public final String TRANSFORM      = "transform";
    
   

    static public class Properties extends HashMap<String,String> {
        
        protected Properties _Defaults;

        public Properties() {
            this( null );
        }

        protected Properties( Properties defaults ) {
            _Defaults = defaults;
        }

        public synchronized Object setProperty(String key, String value) {
            return put( key, value );
        }

        protected synchronized String getProperty( String key ) {
            Object oval = super.get( key );
            String sval = (oval instanceof String) ? (String) oval : null;
            return ((sval == null) && (_Defaults != null)) ? _Defaults.getProperty( key ) : sval;
        }

        protected synchronized String getProperty( String key, String defaultValue ) {
            String val = getProperty( key );
            return (val == null) ? defaultValue : val;
        }
    }
        
        
    
    public enum Type implements Serializable {
        BUBBLE, SIMPLE, UNDERLINE, BOOKMARK, STAMP, RULER, PAGE_TRANSFORM, SKETCH;
    }

    public enum Font implements Serializable {
        CALIBRI("Calibri"), TIMES_NEW_ROMAN("Times New Roman"), ARIAL("Arial"), VERDANA("Verdana");
        
        private final String label;
        
        Font(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public enum FontStyle implements Serializable {
        BOLD, UNDERLINE, ITALIC
    }

    int pageIndex;

    String usercode;
    
    String fullname;

    String text;

    Font font;

    List<FontStyle> styles;

    int fontSize;

    Date createDate;

    Date modifyDate;

    Type type;

    int clientY;

    int clientX;

    int width;

    int height;

    String color;

    String id;
    Properties _Properties;
    

    // HashMap<String, String> extras;

    public Annotation() {
        super();
        styles = new ArrayList<FontStyle>();
    }

    /**
     * @param pageIndex
     * @param author
     * @param type
     * @param text
     * @param x
     * @param y
     * @param width
     * @param height
     */
    public Annotation( int pageIndex, String author, Type type,
            String text, int x, int y, int width, int height) {
        
        this( NO_ID, pageIndex, author, text,
              Font.CALIBRI, null,  12, 
              null, null,
              type, x, y, width, height, 
              null, null );
    }
    
    /**
     * @param pageIndex
     * @param author
     * @param type
     * @param text
     * @param x
     * @param y
     * @param width
     * @param height
     */
    public Annotation( int pageIndex, String author, Type type) {
        
        this( NO_ID, pageIndex, author, "",
              Font.CALIBRI, null,  12, 
              null, null,
              type, 0, 0, 0, 0, 
              null, null );
    }
    
    /**
     * Used to to create a new annotation.
     * @param pageindex The index of the page : 0 to n-1
     * @param text
     * @param font      Must be a name from the "enum Font" declaration
     * @param styles    Must be a name from the "enum FontStyle" declaration
     * @param fontsize
     * @param type      Must be a name from the "enum Type" declaration
     * @param x
     * @param y
     * @param width
     * @param height
     * @param color
     */
    /*public Annotation( int pageindex, String text,
                      Font font, List<FontStyle> styles, int fontsize, 
                      Type type, int x, int y, int width, int height,
                      String color ) {
        
        this.id = NO_ID;
        this.pageIndex = pageindex;
        this.author = CurrentESSession.getUserCode();
        this.text = text;
    
        this.font = font;
        this.styles = (styles != null) ? styles : new ArrayList<FontStyle>();
        this.fontSize = fontsize;
        
        this.createDate = null;
        this.modifyDate = null;
    
        this.type = type;
        this.clientX = x;
        this.clientY = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }*/
    
    /**
     * Used to exchange info with the store of annotations.
     * @param id        The unique id into the store, null for a new record (set by insert() method), or the dkey of the record to be updated
     * @param pageindex The index of the page : 0 to n-1
     * @param author
     * @param text
     * @param font      Must be a name from the "enum Font" declaration
     * @param styles    Must be a name from the "enum FontStyle" declaration
     * @param fontsize
     * @param createdate
     * @param modifydate
     * @param type      Must be a name from the "enum Type" declaration
     * @param x
     * @param y
     * @param width
     * @param height
     * @param color
     */
    public Annotation( String id, int pageindex, String usercode, String text,
                      Font font, List<FontStyle> styles, int fontsize, 
                      Date createdate, Date modifydate,
                      Type type, int x, int y, int width, int height, 
                      String color, Properties props ) {
        
        this.id = id;
        this.pageIndex = pageindex;
        this.usercode = usercode;
        this.text = text;
    
        this.font = font;
        this.styles = (styles != null) ? styles : new ArrayList<FontStyle>();
        this.fontSize = fontsize;
        
        this.createDate = createdate;
        this.modifyDate = modifydate;
    
        this.type = type;
        this.clientX = x;
        this.clientY = y;
        this.width = width;
        this.height = height;
        this.color = color;
        
        _Properties = props;
    }


    public int getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public String getUsercode() {
        return usercode;
    }

    public void setUsercode(String author) {
        this.usercode = author;
    }
    
    
    public String getFullname() {
        String fn = fullname;
        if (fn == null) {
            fn = usercode;
        }
        return fn;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public void setModifyDate(Date modifyDate) {
        this.modifyDate = modifyDate;
    }

    public Date getModifyDate() {
        return modifyDate;
    }

    public Font getFont() {
        return font;
    }

    public Font getFont(Font defaultFont) {
        return font!=null?font:defaultFont;
    }

    public void setFont(Font font) {
        this.font = font;
    }

    public List<FontStyle> getStyles() {
        return styles;
    }

    public void addFontStyle(FontStyle style) {
        styles.add(style);
    }

    public boolean hasFontStyle(FontStyle style) {
        return  styles.contains(style);
    }

    public void toggleFontStyle(FontStyle style) {
        boolean found = styles.remove(style);
        if (!found) {
            styles.add(style);
        }

    }

    public void setStyles(List<FontStyle> styles) {
        this.styles = styles;
    }

    public int getFontSize(int defaultSize) {
        return fontSize!=0?fontSize:defaultSize;
    }
    
    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public int getClientY() {
        return clientY;
    }

    public void setClientY(int clientY) {
        this.clientY = clientY;
    }

    public int getClientX() {
        return clientX;
    }

    public void setClientX(int clientX) {
        this.clientX = clientX;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    /*
     * public HashMap<String, String> getExtras() { return extras; }
     * 
     * public void setExtras(HashMap<String, String> extras) { this.extras =
     * extras; }
     */

    public Double forceRange(Double val, int minV, int maxV) {
        if (val >= maxV) {
            return (double) (maxV - 1);
        }
        if (val < minV) {
            return (double) minV;
        }
        return val;

    }

    public boolean isEdit() {
        //
        return false;
    }



    public void setProperties(Properties properties) {
        this._Properties = properties;
    }

    /**
     * Calls the <tt>Hashtable</tt> method <code>put</code>. Provided for
     * parallelism with the <tt>getProperty</tt> method. Enforces use of
     * strings for property keys and values. The value returned is the
     * result of the <tt>Hashtable</tt> call to <code>put</code>.
     *
     * @param key the key to be placed into this property list.
     * @param value the value corresponding to <tt>key</tt>.
     * @return     the previous value of the specified key in this property
     *             list, or <code>null</code> if it did not have one.
     * @see #getProperty
     */
    public String setProperty( String key, String value ) {
        if (_Properties == null) {
            _Properties = new Properties(  );
        }
        return (String) _Properties.setProperty( key, value );
    }

    /**
     * Searches for the property with the specified key in this property list.</br>
     * If the key is not found in this property list, the default property list,
     * and its defaults, recursively, are then checked. The method returns
     * <code>null</code> if the property is not found.
     *
     * @param   key   the property key.
     * @return  the value in this property list with the specified key value.
     * @see     #setProperty
     */
    public String getProperty( String key ) {
        String propertyValue =  null; 
        if (_Properties != null) {
            propertyValue = _Properties.getProperty( key );
        }
        return propertyValue;
    }

    /**
     * Searches for the property with the specified key in this property list.</br>
     * If the key is not found in this property list, the default property list,
     * and its defaults, recursively, are then checked. The method returns the
     * default value argument if the property is not found.
     *
     * @param   key            the hashtable key.
     * @param   defaultValue   a default value.
     *
     * @return  the value in this property list with the specified key value.
     * @see     #setProperty
     */
    public String getProperty( String key, String defaultValue ) {
        String propertyValue =   getProperty( key ) ;
        if (propertyValue == null) {
            propertyValue = defaultValue;
        }
        return propertyValue;
    }
    
    /**
     * @return The internal instance to allow to list the properties in several ways
     */
    public Properties getProperties() {
        return _Properties;//(_Properties != null) ? _Properties : s_DefaultProperties;
    }


    public boolean setPropertyBool( String key, boolean newvalue ) {
        String prev = setProperty( key, Boolean.toString( newvalue ) );
        return (prev == null) ? false : Boolean.parseBoolean( prev );
    }

    public boolean getPropertyBool( String key, boolean default_value ) {
        String string_value = getProperty( key, Boolean.toString( default_value ) );
        return Boolean.parseBoolean( string_value );
    }

    public int setPropertyInt( String key, int newvalue ) {
        String prev = setProperty( key, Integer.toString( newvalue ) );
        return (prev == null) ? 0 : Integer.parseInt( prev );
    }

    public int getPropertyInt( String key, int default_value ) {
        String string_value = getProperty( key, Integer.toString( default_value ) );
        return Integer.parseInt( string_value );
    }

    public int setPropertyAngle( String key, int newvalue ) {
        return setPropertyInt( key, newvalue % 360 );
    }

    public int getPropertyAngle( String key, int default_value ) {
        return getPropertyInt( key, default_value );
    }
    
    public void addAllProperties(Properties annotProperties) {
        if (_Properties==null) {
            _Properties = new Properties();
        }
        _Properties.putAll(annotProperties);
    }

    public List<String> setPropertyList( String key, List<String> values ) {
        StringBuilder sb = new StringBuilder();
        for(String d : values) {
            sb.append(d).append(" ");
        }
        setProperty( key, sb.toString().trim() );
        return values;
    }

    public List<String> getPropertyList( String key) {
        String values = getProperty( key, "");
        Vector<String> ret = new Vector<String>();
        if (values.length() > 0) {
            String[] vals = values.split(" ");
            for(String val : vals) {
                ret.add(val);
            }
        }
        return ret;
    }
    
}
