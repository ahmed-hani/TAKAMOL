package es.gwt.client.ais.ui.viewer.main;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ChangeEvent;
import com.google.gwt.event.dom.client.ChangeHandler;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Anchor;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Font;
import es.gwt.shared.ais.Annotation.FontStyle;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Stamp;

public abstract class Toolbar extends Composite {

    private static ToolbarUiBinder uiBinder = GWT.create(ToolbarUiBinder.class);

    interface ToolbarUiBinder extends UiBinder<Widget, Toolbar> {
    }

    interface ToolbarStyle extends CssResource {
        
        String editionBold();
        
        String editionBoldActive();
        
        
        String editionItalic();
        
        String editionItalicActive();
        
        String editionUnderline();
        
        String editionUnderlineActive();

        String editionColor();

        String editionColorActive();
        
        String editionInfos();
        
        String editionInfosActive();
        
        String disabled();
        
        String editionStamp();
        
        String editionStampActive();

    }
    
    @UiField
    Anchor imgBold;
    

    @UiField
    Anchor imgItalic;
    
    @UiField
    Anchor imgUnderline;
    

    @UiField
    Anchor imgColorPicker;


    @UiField
    Anchor imgAnnotInfos;
    
    @UiField
    Anchor imgAnnotDelete;
    
    @UiField
    Anchor imgStamp;

    @UiField
    ListBox typo;
    
    @UiField
    ListBox fontsize;
    
    
    Annotation annotation;
    
    @UiField
    ToolbarStyle style;
    
    @UiField
    FlowPanel panel;
    
    
    
   

   
    
    public Toolbar() {
        initWidget(uiBinder.createAndBindUi(this));
        
        
        

     
     

        
        imgBold.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                if (imgBold.isEnabled()) {
                    toggleFontStyle(annotation, FontStyle.BOLD);
                }
            }
        });
        
        imgItalic.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                if (imgItalic.isEnabled()) {
                    toggleFontStyle(annotation, FontStyle.ITALIC);
                }
            }
        });
        
        imgUnderline.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                if (imgUnderline.isEnabled()) {
                    toggleFontStyle(annotation, FontStyle.UNDERLINE);
                }
            }
        });
        
        
        imgColorPicker.addClickHandler(new ClickHandler() {
            @Override   
            public void onClick(ClickEvent event) {
                if (imgColorPicker.isEnabled()) {
                    toggleColorPicker();
                }
            }
        });
        
        imgStamp.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                if (imgStamp.isEnabled()) {
                    toggleStamp(); 
                }
            }

           
        });
        
        

        imgAnnotInfos.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                if (imgAnnotInfos.isEnabled()) {
                    toggleInfos(); 
                }
            }
        });
        
        
        
        imgAnnotDelete.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                if (imgAnnotDelete.isEnabled()) {
                    onDeleteAnnotation(annotation);
                }
                
            }
        });
        
        
        typo.addChangeHandler(new ChangeHandler() {
            @Override
            public void onChange(ChangeEvent event) {
                int idx = typo.getSelectedIndex();
                Font font = Font.valueOf(typo.getValue(idx));
                onChangeFontAnnotation(annotation, font);
            }
        });
        for (Font f: Font.values()) {
            typo.addItem(f.getLabel(), f.name());
        }   
        
        
        fontsize.addChangeHandler(new ChangeHandler() {
            @Override
            public void onChange(ChangeEvent event) {
                int idx = fontsize.getSelectedIndex();
                String fs = fontsize.getValue(idx);
                onChangeFontSizeAnnotation(annotation, fs);
            }
        });
        
        reset();

    }
    
    
    public static void setActiveIcon(Anchor img, String styleActive, boolean active) {
        if (active) {
            img.addStyleName(styleActive);
        }
        else {
            img.removeStyleName(styleActive);
        }
   }
    
    public void setColorPickerActive(boolean active) {
        setActiveIcon(imgColorPicker, style.editionColorActive(), active);
       
    }
    
    public void setStampActive(boolean active) {
        setActiveIcon(imgStamp, style.editionStampActive(), active);
    }
    
    public void setInfosActive(boolean active) {
        setActiveIcon(imgAnnotInfos, style.editionInfosActive(), active);
    }
    
    
   
    
    
    
    public abstract void toggleColorPicker();
    
    public abstract void toggleStamp();
    
    public abstract void toggleInfos();
    
    
    public abstract void toggleFontStyle(Annotation annotation, FontStyle style);
    
    
 
    public abstract void onSelectStamp(Annotation annotation, Stamp stamp);
    
    public abstract void onDeleteAnnotation(Annotation annotation);
    
    public abstract void onChangeFontAnnotation(Annotation annotation, Font font);
    
    public abstract void onChangeFontSizeAnnotation(Annotation annotation, String size);
    
    

    public void init(Annotation annotation) {
        this.annotation = annotation;
        Type type = annotation.getType();
        
        //manage text buttons
        if (type == Type.SIMPLE || type == Type.BUBBLE) {
            setIconStatus(imgBold, annotation, Annotation.FontStyle.BOLD, style.editionBoldActive());
            setIconStatus(imgItalic, annotation, Annotation.FontStyle.ITALIC, style.editionItalicActive());
            setIconStatus(imgUnderline, annotation, Annotation.FontStyle.UNDERLINE, style.editionUnderlineActive());
            
            typo.setEnabled(true);
            typo.removeStyleName(style.disabled());
            Font annotFont = annotation.getFont();
            String sFont = null;
            if (annotFont!= null) {
                sFont = annotFont.name();
            }
            
            for (int i=0; i<typo.getItemCount(); i++) {
                String font = typo.getValue(i);
                boolean selected = false;
                if (font.equals(sFont)) {
                    selected = true;
                }
                typo.setItemSelected(i, selected);
            }
            
            fontsize.setEnabled(true);
            fontsize.removeStyleName(style.disabled());
            for (int i=0; i<fontsize.getItemCount(); i++) {
                String fs = fontsize.getValue(i);
                boolean selected = false;
                if (fs.equals(Integer.toString(annotation.getFontSize()))) {
                    selected = true;
                }
                fontsize.setItemSelected(i, selected);
            }
            
        }
        else {
            disabledTextButtons();
        }
        
        //manage color button
        if (type == Type.SIMPLE || type == Type.BUBBLE || type  == Type.UNDERLINE) {
            setEnabledIcon(imgColorPicker, style.editionColorActive(), true);
        }
        else {
            disabledColorButtons();
        }
        
        if (type == Type.STAMP) {
            setEnabledIcon(imgStamp, style.editionStampActive(), true);
        }
        else {
            disabledStampButtons();
        }
        setEnabledIcon(imgAnnotInfos, style.editionInfosActive(), true);
        setEnabledIcon(imgAnnotDelete, null, true);
        
        
    }

    private void disabledColorButtons() {
        setEnabledIcon(imgColorPicker, style.editionColorActive(), false);
    }
    
    private void disabledStampButtons() {
        setEnabledIcon(imgStamp, style.editionStampActive(), false);
    }

    private void disabledTextButtons() {
        setEnabledIcon(imgBold, style.editionBoldActive(), false);
        setEnabledIcon(imgItalic, style.editionItalicActive(), false);
        setEnabledIcon(imgUnderline, style.editionUnderlineActive(), false);
        
        typo.setEnabled(false);
        typo.addStyleName(style.disabled());
        
        fontsize.setEnabled(false);
        fontsize.addStyleName(style.disabled());
    }
    
    private void setEnabledIcon(Anchor icon, String styleActive, boolean enabled) {
        icon.setEnabled(enabled);
        if (styleActive!= null) {
            icon.removeStyleName(styleActive);
        }
        if (enabled) {
            icon.removeStyleName(style.disabled());
        }
        else {
            icon.addStyleName(style.disabled());
        }
        
    }

    private void setIconStatus(Anchor icon, Annotation annot, FontStyle fs, String styleActive) {
        setEnabledIcon(icon, styleActive, true);
        
        boolean hasStyle = annot.hasFontStyle(fs);
        icon.setEnabled(true);
        icon.removeStyleName(style.disabled());
        
        if (hasStyle) {
            icon.addStyleName(styleActive);
        }
        else {
            icon.removeStyleName(styleActive);
        }
    }

    public void reset() {
        this.annotation = null;
        disabledTextButtons();
        disabledColorButtons();
        setEnabledIcon(imgStamp, style.editionStampActive(), false);
        setEnabledIcon(imgAnnotInfos, style.editionInfosActive(), false);
        setEnabledIcon(imgAnnotDelete, null, false);
    }

    /*public void selectAnnotType(Type selectedType, boolean selected) {
        if (selectedType.equals(Annotation.Type.STAMP)) {
            setStampIcon(selected);
        }
        else {
            disabledStampButtons();
        }
    }*/
    
    /*public void setStampIcon(boolean selected) {
        if (selected) {
            setEnabledIcon(imgStamp, null, false);
            imgStamp.addStyleName(style.editionStampActive());
        }
        else {
            disabledStampButtons();
        }
        stp.setVisible(selected);
    }*/

    


    

    

}
