package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ais.ui.viewer.main.annotations.canvas.BookmarkWidget;
import es.gwt.shared.ais.Annotation;

public class AnnotationBookmark extends AbstractAnnotation {

    @UiField
    BookmarkWidget bw;
    
    private static AnnotationBookmarkUiBinder uiBinder = GWT
            .create(AnnotationBookmarkUiBinder.class);

    interface AnnotationBookmarkUiBinder extends
            UiBinder<Widget, AnnotationBookmark> {
    }

    public AnnotationBookmark() {
        super(false, false);
        initWidget(uiBinder.createAndBindUi(this));
    }

    @Override
    public void load(Annotation annot) {
        super.load(annot);
        bw.setWidth(new Double(getWidth()).intValue());
        bw.setHeight(new Double(getHeight()).intValue());
        bw.setColor(getOwnerColor());
    }

    @Override
    public double getWidth() {
        return 750 * getRatioX();
    }

    @Override
    public double getHeight() {
        return 1500 * getRatioX();
    }
    
    @Override
    public double getLeft() {
        return 9250 * getRatioX();
    }

    @Override
    public double getTop() {
        return 0;
    }

    @Override
    public void select(boolean b) {
        super.select(b);
    }

}
